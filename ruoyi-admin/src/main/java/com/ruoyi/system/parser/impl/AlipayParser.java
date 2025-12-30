package com.ruoyi.system.parser.impl;

import com.ruoyi.system.domain.FieldMapping;
import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.parser.IFileParser;
import com.opencsv.CSVReader;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class AlipayParser implements IFileParser {

    private static final Logger log = LoggerFactory.getLogger(AlipayParser.class);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // 添加实例字段
    private String platformName = "ALIPAY";
    private int processedFiles = 0;
    private Date lastProcessedTime;
    private Map<String, String> defaultMappings;

    // 构造函数，初始化默认映射
    public AlipayParser() {
        this.defaultMappings = new HashMap<>();
        this.defaultMappings.put("交易号", "transactionNo");
        this.defaultMappings.put("交易创建时间", "paymentTime");
        this.defaultMappings.put("交易对方", "counterpartyInfo");
        this.defaultMappings.put("商品名称", "productName");
        this.defaultMappings.put("金额", "amount");
        this.defaultMappings.put("收/支", "direction");
        this.defaultMappings.put("交易状态", "status");
    }

    // Getter方法，让调试器可以访问字段
    public String getPlatformName() {
        return platformName;
    }

    public int getProcessedFiles() {
        return processedFiles;
    }

    public Date getLastProcessedTime() {
        return lastProcessedTime;
    }

    public Map<String, String> getDefaultMappings() {
        return new HashMap<>(defaultMappings);
    }

    @Override
    public List<FundFlow> parse(InputStream is, String platform, String fileFormat,List<FieldMapping> mappings) {
        processedFiles++;
        lastProcessedTime = new Date();

        List<FundFlow> flows = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(is, "GBK"))) {
            // 读取标题行
            String[] headers = reader.readNext();
            if (headers == null || headers.length == 0) {
                throw new RuntimeException("文件内容为空");
            }

            // 打印标题行
            log.debug("CSV标题行: {}", Arrays.toString(headers));

            // 创建字段映射索引
            Map<String, String> fieldMap = createFieldMap(mappings);
            Map<String, Integer> headerIndexMap = createHeaderIndexMap(headers, fieldMap);

            // 打印映射关系
            log.debug("字段映射关系: {}", fieldMap);
            log.debug("标题索引映射: {}", headerIndexMap);

            // 处理数据行
            String[] nextLine;
            int lineNum = 0;
            while ((nextLine = reader.readNext()) != null) {
                lineNum++;
                try {
                    // 打印原始数据行
                    log.debug("第{}行数据: {}", lineNum, Arrays.toString(nextLine));

                    FundFlow flow = parseLine(nextLine, headerIndexMap, fieldMap);
                    flows.add(flow);

                    // 打印解析结果
                    log.debug("解析结果 - 交易号: {}, 金额: {}, 时间: {}",
                            flow.getTransactionNo(), flow.getAmount(), flow.getPaymentTime());
                } catch (Exception e) {
                    log.warn("解析行失败，行号: {}, 内容: {}", lineNum, Arrays.toString(nextLine), e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("解析支付宝文件失败", e);
        }

        return flows;
    }

    private Map<String, String> createFieldMap(List<FieldMapping> mappings) {
        Map<String, String> fieldMap = new HashMap<>();
        for (FieldMapping mapping : mappings) {
            fieldMap.put(mapping.getSourceField(), mapping.getTargetField());
        }
        return fieldMap;
    }

    private Map<String, Integer> createHeaderIndexMap(String[] headers, Map<String, String> fieldMap) {
        Map<String, Integer> headerIndexMap = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            String header = headers[i].trim();
            if (fieldMap.containsKey(header)) {
                headerIndexMap.put(header, i);
            }
        }
        return headerIndexMap;
    }

    private FundFlow parseLine(String[] line, Map<String, Integer> headerIndexMap, Map<String, String> fieldMap) {

        FundFlow flow = new FundFlow();

        for (Map.Entry<String, Integer> entry : headerIndexMap.entrySet()) {
            String sourceField = entry.getKey();
            int index = entry.getValue();
            String targetField = fieldMap.get(sourceField);
            String value = index < line.length ? line[index].trim() : "";

            // 添加调试日志
            log.debug("解析字段 - 源字段: {}, 目标字段: {}, 值: {}", sourceField, targetField, value);

            if (StringUtils.isNotBlank(value)) {
                setFieldValue(flow, targetField, value);
            }
        }

        return flow;
    }

    private void setFieldValue(FundFlow flow, String fieldName, String value) {
        try {
            switch (fieldName) {
                case "transactionNo":
                    flow.setTransactionNo(value);
                    break;
                case "paymentTime":
                    //flow.setPaymentTime(DATE_FORMAT.parse(value));
                    parsePaymentTime(flow, value); // 调用新的日期解析方法
                    break;
                case "amount":
                    // 处理金额格式：可能包含逗号分隔符
                    String cleanValue = value.replace(",", "");
                    flow.setAmount(new BigDecimal(cleanValue));
                    break;
                case "direction":
                    flow.setDirection("支出".equals(value) ? "1": "0");
                    break;
                case "counterpartyInfo":
                    flow.setCounterpartyInfo(value);
                    break;
                case "productName":
                    flow.setProductName(value);
                    break;
                case "status":
                    //flow.setStatus("交易成功".equals(value) ? 1 : 0);
                    break;
                // 添加其他字段处理...
            }
        } catch (Exception e) {
            log.warn("设置字段 {} 值失败: {}", fieldName, value, e);
        }
    }
    private void parsePaymentTime(FundFlow flow, String value) {
        // 如果值为空，直接返回
        if (StringUtils.isBlank(value)) {
            return;
        }

        // 支持的日期格式列表（按优先级排序）
        String[] dateFormats = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy/MM/dd HH:mm",
                "yyyy-M-d HH:mm:ss",    // 处理单数字月份和日期
                "yyyy/M/d HH:mm:ss",    // 处理单数字月份和日期
                "yyyy-M-d HH:mm",       // 处理单数字月份和日期
                "yyyy/M/d HH:mm",       // 处理单数字月份和日期
                "yyyy年M月d日 HH:mm:ss", // 处理中文日期格式
                "yyyy年M月d日 HH:mm",    // 处理中文日期格式
                "yyyyMMddHHmmss",       // 处理无分隔符格式
                "yyyyMMdd HH:mm:ss",    // 处理混合格式
                "MM/dd/yyyy HH:mm:ss",  // 美式日期格式
                "dd/MM/yyyy HH:mm:ss"   // 欧式日期格式
        };

        // 尝试每种格式
        for (String format : dateFormats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                sdf.setLenient(false); // 严格模式，避免错误日期被解析
                Date date = sdf.parse(value);
                flow.setPaymentTime(date);
                return; // 解析成功则退出
            } catch (ParseException e) {
                // 继续尝试下一种格式
            }
        }

        // 所有格式都失败时记录警告
        log.warn("无法解析支付时间: {}", value);

        // 尝试使用Java 8的DateTimeFormatter（如果项目支持Java 8+）
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/M/d HH:mm");
            LocalDateTime localDateTime = LocalDateTime.parse(value, formatter);
            flow.setPaymentTime(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
        } catch (Exception e) {
            log.warn("使用Java 8日期API解析失败: {}", value);
        }
    }

    // 添加toString方法，便于调试
    @Override
    public String toString() {
        return "AlipayParser{" +
                "platformName='" + platformName + '\'' +
                ", processedFiles=" + processedFiles +
                ", lastProcessedTime=" + lastProcessedTime +
                '}';
    }


}