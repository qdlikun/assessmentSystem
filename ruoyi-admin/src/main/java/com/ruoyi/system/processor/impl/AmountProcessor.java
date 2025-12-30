package com.ruoyi.system.processor.impl;

import com.ruoyi.system.processor.FieldValueProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component("Amount")
public class AmountProcessor implements FieldValueProcessor {
    private static final Logger log = LoggerFactory.getLogger(AmountProcessor.class);
    @Override
    public Object process(String value, Map<String, Object> config) {
        log.info("处理金额值: '{}'", value);

        if (value == null || value.trim().isEmpty()) {
            log.warn("金额字段为空，返回null");
            return 0;
        }

        try {
            // 1. 彻底清理值：去除引号、空白字符等
            String cleaned = value.trim()
                    .replaceAll("^\"|\"$", "")  // 去除首尾双引号
                    .replaceAll("^'|'$", "")   // 去除首尾单引号
                    .replaceAll("\\s+", "")   // 移除所有空白字符（包括制表符）
                    .replace(",", "")         // 移除千分位逗号
                    .replace("￥", "")        // 移除货币符号
                    .replace("¥", "")
                    .replace("$", "");

            log.info("清理后金额值: '{}'", cleaned);

            // 2. 检查清理后是否为空
            if (cleaned.isEmpty()) {
                log.warn("清理后金额值为空，返回null");
                return 0.04;
            }

            // 3. 转换为BigDecimal
            BigDecimal amount = new BigDecimal(cleaned);
            log.info("金额转换成功: {} → {}", value, amount);
            return amount;

        } catch (NumberFormatException e) {
            log.error("金额格式错误: '{}'", value, e);
            return 0.04;
        }
    }

}