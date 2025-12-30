package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.mapper.AccountLoginLogMapper;
import com.ruoyi.system.service.DataImportHandler;
import com.ruoyi.system.util.QQWryUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 登录记录导入处理器
 */
@Service("login_logHandler")
public class LoginLogHandler implements DataImportHandler<AccountLoginLog> {
    private static final Logger logger = LoggerFactory.getLogger(AsyncImportService.class);


    @Autowired
    private AccountLoginLogMapper loginLogMapper;

    @Autowired
    private QQWryUtils qqWryUtils; // 纯真IP库工具

    @Override
    public void setCommonFields(AccountLoginLog log, Long caseId, String platform, String username) {
        // 设置公共字段
        log.setCaseId(caseId);
        log.setPlatform(platform);
        log.setCreateBy(username);
        log.setCreateTime(new Date());

        // 解析IP地址并设置地理位置
        //resolveIpLocation(log);
    }

    /**
     * 解析IP地址并设置地理位置信息
     */
    private void resolveIpLocation(AccountLoginLog log) {
        if (log.getIpAddress() == null || log.getIpAddress().isEmpty()) {
            logger.warn("IP地址为空: 记录ID={}", log.getLogId()); // 添加日志
            return;
        }

        // 清理IP地址
        String cleanIp = log.getIpAddress().trim().replace("\"", "");
        log.setIpAddress(cleanIp); // 更新清理后的IP

        try {
            // 检查是否为内网IP
            if (isPrivateIp(cleanIp)) {
                logger.warn("内网IP无法解析: {}", cleanIp);
                setUnknownLocation(log);
                return;
            }

            Map<String, String> location = qqWryUtils.parseIP(cleanIp);

            // 检查解析结果
            if (location == null || location.get("country") == null) {
                logger.warn("IP库解析返回空结果: {}", cleanIp);
                setUnknownLocation(log);
                return;
            }

            log.setCountry(location.get("country"));
            log.setProvince(location.get("province"));
            log.setCity(location.get("city"));
            log.setIsp(location.get("isp"));

            logger.info("IP解析成功: {} -> {}/{}/{}", cleanIp, location.get("country"),
                    location.get("province"), location.get("city"));

        } catch (Exception e) {
            logger.error("IP解析异常: {}, 错误: {}", cleanIp, e.getMessage());
            setUnknownLocation(log);
        }
    }

    // 判断内网IP的方法
    private boolean isPrivateIp(String ip) {
        return ip.startsWith("192.168.") || ip.startsWith("10.") ||
                ip.startsWith("172.16.") || ip.startsWith("172.17.") ||
                ip.startsWith("172.18.") || ip.startsWith("172.19.") ||
                ip.startsWith("172.20.") || ip.startsWith("172.21.") ||
                ip.startsWith("172.22.") || ip.startsWith("172.23.") ||
                ip.startsWith("172.24.") || ip.startsWith("172.25.") ||
                ip.startsWith("172.26.") || ip.startsWith("172.27.") ||
                ip.startsWith("172.28.") || ip.startsWith("172.29.") ||
                ip.startsWith("172.30.") || ip.startsWith("172.31.") ||
                ip.startsWith("127.0.0.1") || ip.equals("localhost");
    }

    private void setUnknownLocation(AccountLoginLog log) {
        log.setCountry("未知");
        log.setProvince("未知");
        log.setCity("未知");
        log.setIsp("未知");
    }

    @Override
    public void batchInsert(List<AccountLoginLog> entities) {
        // 批量插入登录记录
        loginLogMapper.batchInsert(entities);
    }

    @Override
    public Class<AccountLoginLog> getEntityClass() {
        return AccountLoginLog.class;
    }
}