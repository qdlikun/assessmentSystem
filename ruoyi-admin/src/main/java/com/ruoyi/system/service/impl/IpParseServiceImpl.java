package com.ruoyi.system.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.domain.IpGeoInfo;
import com.ruoyi.system.mapper.AccountLoginLogMapper;
import com.ruoyi.system.service.IIpParseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class IpParseServiceImpl implements IIpParseService {

    private static final Logger log = LoggerFactory.getLogger(IpParseServiceImpl.class);
    private static final String API_URL = "https://ip.zhengbingdong.com/v1/get?ip=";
    private static final int MAX_REQUESTS_PER_SECOND = 20; // API限制：10次/秒

    @Autowired
    private AccountLoginLogMapper accountLoginLogMapper;

    @Override
    @Async("ipParseExecutor")
    public void parseIpForNewRecords() {
        log.info("开始处理新导入记录的IP解析（分组优化版）...");

        // 阶段1：获取所有未处理的唯一IP及其对应的记录数
        List<Map<String, Object>> ipGroups = accountLoginLogMapper.selectDistinctUnprocessedIpsWithCount();
        if (ipGroups.isEmpty()) {
            log.info("没有需要解析的新IP地址");
            return;
        }

        log.info("发现 {} 个需要解析的唯一IP地址", ipGroups.size());

        // 过滤IPv6地址（在Java层面再次过滤确保安全）
        List<Map<String, Object>> ipv4Groups = ipGroups.stream()
                .filter(group -> {
                    String ip = (String) group.get("ipAddress");
                    return isValidIPv4(ip);
                })
                .collect(Collectors.toList());

        if (ipv4Groups.size() < ipGroups.size()) {
            log.info("过滤掉 {} 个IPv6地址，剩余 {} 个IPv4地址",
                    ipGroups.size() - ipv4Groups.size(), ipv4Groups.size());
        }

        // 将IP地址分成每组100个
        int batchSize = 30;
        int totalBatches = (int) Math.ceil((double) ipv4Groups.size() / batchSize);

        log.info("开始分批处理，共 {} 批，每批 {} 个IP", totalBatches, batchSize);

        int processedCount = 0;
        for (int batchIndex = 0; batchIndex < totalBatches; batchIndex++) {
            int fromIndex = batchIndex * batchSize;
            int toIndex = Math.min(fromIndex + batchSize, ipv4Groups.size());

            List<Map<String, Object>> currentBatch = ipv4Groups.subList(fromIndex, toIndex);

            log.info("正在处理第 {}/{} 批，本批包含 {} 个IP",
                    batchIndex + 1, totalBatches, currentBatch.size());

            // 提取当前批次的IP列表
            List<String> batchIps = currentBatch.stream()
                    .map(map -> (String) map.get("ipAddress"))
                    .collect(Collectors.toList());

            // 阶段2：调用API获取地理信息（限流）
            Map<String, IpGeoInfo> ipGeoMap = fetchIpGeoInfoWithRateLimit(batchIps);

            // 阶段3：更新当前批次的数据
            updateDatabaseByIpGroups(ipGeoMap, currentBatch);

            processedCount += currentBatch.size();
            log.info("已完成第 {}/{} 批处理，累计处理 {}/{} 个IP",
                    batchIndex + 1, totalBatches, processedCount, ipv4Groups.size());

            // 如果不是最后一批，添加延迟避免接口压力过大
            if (batchIndex < totalBatches - 1) {
                try {
                    // 可以根据需要调整延迟时间
                    Thread.sleep(1000);
                    log.debug("批次间延迟1秒");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("批次延迟被中断");
                    break;
                }
            }
        }

        log.info("IP解析完成，共处理 {} 个IP地址", processedCount);
    }
    // 验证IPv4地址的辅助方法
    private boolean isValidIPv4(String ip) {
        if (ip == null || ip.trim().isEmpty() || ip.contains(":")) {
            return false;
        }

        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {
            try {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) {
                    return false;
                }
                // 检查前导零（如"01"是不合法的）
                if (part.length() > 1 && part.startsWith("0")) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
    }

    // 阶段2：获取IP地理信息（带限流）- 同上
    private Map<String, IpGeoInfo> fetchIpGeoInfoWithRateLimit(List<String> ips) {
        Map<String, IpGeoInfo> ipGeoMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        long lastResetTime = System.currentTimeMillis();
        int requestCount = 0;

        for (String ip : ips) {
            // 限流控制
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastResetTime >= 1000) {
                requestCount = 0;
                lastResetTime = currentTime;
            }

            if (requestCount >= MAX_REQUESTS_PER_SECOND) {
                long sleepTime = 1000 - (currentTime - lastResetTime);
                if (sleepTime > 0) {
                    try {
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                requestCount = 0;
                lastResetTime = System.currentTimeMillis();
            }

            // 调用API
            try {
                String response = HttpUtils.sendGet(API_URL + ip);
                IpGeoInfo geoInfo = parseJsonResponse(response);
                ipGeoMap.put(ip, geoInfo);

                if ("success".equals(geoInfo.getStatus())) {
                    successCount++;
                } else {
                    failCount++;
                    log.warn("IP {} 解析失败: {}", ip, geoInfo.getMessage());
                }
            } catch (Exception e) {
                IpGeoInfo failedInfo = new IpGeoInfo();
                failedInfo.setStatus("failed");
                failedInfo.setMessage(e.getMessage());
                ipGeoMap.put(ip, failedInfo);
                failCount++;
                log.error("IP {} 解析异常: {}", ip, e.getMessage());
            }

            requestCount++;

            if ((successCount + failCount) % 100 == 0) {
                log.info("API调用进度: 已处理 {}/{}", successCount + failCount, ips.size());
            }
        }

        log.info("API调用完成: 成功 {} 个IP, 失败 {} 个IP", successCount, failCount);
        return ipGeoMap;
    }

    // 阶段3：按IP分组批量更新
    private void updateDatabaseByIpGroups(Map<String, IpGeoInfo> ipGeoMap,
                                          List<Map<String, Object>> ipGroups) {
        int totalUpdated = 0;

        // 按IP逐个更新
        for (Map<String, Object> ipGroup : ipGroups) {
            String ipAddress = (String) ipGroup.get("ipAddress");
            Long recordCount = (Long) ipGroup.get("recordCount");

            IpGeoInfo geoInfo = ipGeoMap.get(ipAddress);
            if (geoInfo != null && "success".equals(geoInfo.getStatus())) {
                // 更新这个IP对应的所有记录
                int updated = accountLoginLogMapper.batchUpdateGeoInfoByIp(
                        ipAddress,
                        geoInfo.getCountry(),
                        geoInfo.getProvince(),
                        geoInfo.getCity(),
                        geoInfo.getIsp()
                );

                totalUpdated += updated;
                log.debug("IP {} 更新了 {} 条记录", ipAddress, updated);

                // 每更新1000条记录打印一次进度
                if (totalUpdated % 1000 == 0) {
                    log.info("已更新 {} 条记录", totalUpdated);
                }
            } else {
                log.warn("跳过IP {} 的更新，解析失败", ipAddress);
            }
        }

        log.info("数据库更新完成: 共更新 {} 条记录", totalUpdated);
    }

    // 解析方法保持不变
    private IpGeoInfo parseJsonResponse(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(response);

            if (rootNode.path("ret").asInt() != 200) {
                return createFailedResponse("API返回错误");
            }

            JsonNode dataNode = rootNode.path("data");
            IpGeoInfo ipGeoInfo = new IpGeoInfo();
            ipGeoInfo.setCountry(dataNode.path("country").asText(""));
            ipGeoInfo.setProvince(dataNode.path("prov").asText(""));
            ipGeoInfo.setCity(dataNode.path("city").asText(""));
            ipGeoInfo.setIsp(dataNode.path("isp").asText(""));
            ipGeoInfo.setStatus("success");

            return ipGeoInfo;
        } catch (Exception e) {
            return createFailedResponse("JSON解析失败");
        }
    }

    private IpGeoInfo createFailedResponse(String message) {
        IpGeoInfo geoInfo = new IpGeoInfo();
        geoInfo.setStatus("failed");
        geoInfo.setMessage(message);
        return geoInfo;
    }
}