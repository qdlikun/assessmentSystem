package com.ruoyi.system.processor.impl;

import com.ruoyi.system.processor.FieldValueProcessor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component("TransactionStatus")
public class TransactionStatusProcessor implements FieldValueProcessor {

    private static final Logger log = LoggerFactory.getLogger(TransactionStatusProcessor.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object process(String value, Map<String, Object> config) {
        if (value == null || value.trim().isEmpty()) {
            return "未知";
        }

        // 1. 获取映射配置
        Map<String, String> mapping = parseMappingConfig(config);

        // 2. 标准化输入值（去除空格）
        String trimmedValue = value.trim();

        // 3. 查找映射（精确匹配）
        if (mapping.containsKey(trimmedValue)) {
            return mapping.get(trimmedValue);
        }

        // 4. 未找到映射时使用回退逻辑
        return fallbackMapping(trimmedValue);
    }

    /**
     * 解析映射配置
     */
    private Map<String, String> parseMappingConfig(Map<String, Object> config) {
        if (config == null || config.isEmpty()) {
            // 默认映射配置
            Map<String, String> defaultMapping = new HashMap<>();
            // 数字代码映射
            defaultMapping.put("01", "成功");
            defaultMapping.put("02", "失败");
            defaultMapping.put("1", "成功");
            defaultMapping.put("2", "失败");
            defaultMapping.put("00", "成功");
            defaultMapping.put("03", "失败");
            // 中文映射
            defaultMapping.put("成功", "成功");
            defaultMapping.put("失败", "失败");
            defaultMapping.put("成功交易", "成功");
            defaultMapping.put("交易成功", "成功");
            defaultMapping.put("交易失败", "失败");
            defaultMapping.put("失败交易", "失败");
            // 英文映射
            defaultMapping.put("success", "成功");
            defaultMapping.put("fail", "失败");
            defaultMapping.put("failed", "失败");
            defaultMapping.put("completed", "成功");
            defaultMapping.put("complete", "成功");
            return defaultMapping;
        }

        try {
            // 尝试从配置中获取映射
            Object mappingObj = config.get("mapping");
            if (mappingObj instanceof Map) {
                return (Map<String, String>) mappingObj;
            }

            // 尝试解析JSON字符串
            if (mappingObj instanceof String) {
                return objectMapper.readValue(
                        (String) mappingObj,
                        new TypeReference<Map<String, String>>() {}
                );
            }
        } catch (Exception e) {
            log.error("解析交易状态映射配置失败", e);
        }

        // 失败时返回空映射
        return Collections.emptyMap();
    }

    /**
     * 默认映射逻辑
     */
    private String fallbackMapping(String value) {
        // 转换为小写进行匹配（不区分大小写）
        String lowerValue = value.toLowerCase();

        // 根据关键字回退
        if (lowerValue.contains("成功") || lowerValue.contains("success") ||
                lowerValue.contains("complete") || lowerValue.contains("完成") ||
                lowerValue.equals("1") || lowerValue.equals("01") || lowerValue.equals("00")) {
            return "成功";
        }

        if (lowerValue.contains("失败") || lowerValue.contains("fail") ||
                lowerValue.contains("error") || lowerValue.contains("错误") ||
                lowerValue.equals("2") || lowerValue.equals("02") || lowerValue.equals("03")) {
            return "失败";
        }

        // 如果无法识别，返回原值
        return value;
    }
}
