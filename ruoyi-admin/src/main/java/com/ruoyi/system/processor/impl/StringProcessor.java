package com.ruoyi.system.processor.impl;

import com.ruoyi.system.processor.FieldValueProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component("String")
public class StringProcessor implements FieldValueProcessor {
    @Override
    public Object process(String value, Map<String, Object> config) {
        if (value == null) {
            return null;
        }

        String processed = value;



        // 处理引号（默认关闭）
        boolean removeQuotes = config != null && config.containsKey("removeQuotes") && (boolean) config.get("removeQuotes");
        if (removeQuotes) {
            processed = removeQuotes(processed);
        }
        // 处理空格（默认开启）
        boolean trim = config == null || !config.containsKey("trim") || (boolean) config.get("trim");
        if (trim) {
            processed = processed.trim();
        }

        return processed;
    }

    /**
     * 去除字符串前后的引号（支持单引号和双引号）
     *
     * @param value 原始字符串
     * @return 去除引号后的字符串
     */
    private String removeQuotes(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // 检查并处理开头引号
        int startIndex = 0;
        if (value.startsWith("\"") || value.startsWith("'")) {
            startIndex = 1;
        }

        // 检查并处理结尾引号
        int endIndex = value.length();
        if (value.endsWith("\"") || value.endsWith("'")) {
            endIndex = value.length() - 1;
        }

        // 确保索引有效
        if (startIndex > endIndex) {
            return value;
        }

        return value.substring(startIndex, endIndex);
    }
}