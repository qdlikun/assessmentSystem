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

@Component("Direction")
public class DirectionProcessor implements FieldValueProcessor {

    private static final Logger log = LoggerFactory.getLogger(DirectionProcessor.class);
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
            // 默认映射
            Map<String, String> defaultMapping = new HashMap<>();
            defaultMapping.put("支出", "付");
            defaultMapping.put("收入", "收");
            defaultMapping.put("出", "付");
            defaultMapping.put("入", "收");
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
            log.error("解析方向映射配置失败", e);
        }

        // 失败时返回空映射
        return Collections.emptyMap();
    }

    /**
     * 默认映射逻辑
     */
    private String fallbackMapping(String value) {
        // 根据关键字回退
        if (value.contains("入") || value.contains("收") || value.contains("进")) {
            return "收";
        }

        if (value.contains("出") || value.contains("支") || value.contains("付")) {
            return "付";
        }

        return value;
    }
}