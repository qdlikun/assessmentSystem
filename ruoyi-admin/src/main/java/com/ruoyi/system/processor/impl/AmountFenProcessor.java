package com.ruoyi.system.processor.impl;

import com.ruoyi.system.processor.FieldValueProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * 金额分转元处理器
 *
 * 用于处理微信支付等金额单位为分的场景
 */
@Component("AmountFen")
public class AmountFenProcessor implements FieldValueProcessor {

    /**
     * 处理金额值（分转元）
     *
     * @param value 原始值（单位：分）
     * @param config 处理器配置
     * @return 转换后的金额（单位：元）
     */
    @Override
    public Object process(String value, Map<String, Object> config) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            // 1. 清理原始值
            String cleanValue = cleanAmountValue(value);

            // 2. 转换为BigDecimal
            BigDecimal amountInFen = new BigDecimal(cleanValue);

            // 3. 分转元（除以100）
            BigDecimal amountInYuan = amountInFen.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

            return amountInYuan;
        } catch (NumberFormatException e) {
            // 记录错误日志
            return BigDecimal.ZERO;
        }
    }

    /**
     * 清理金额值
     *
     * @param value 原始金额字符串
     * @return 清理后的金额字符串
     */
    private String cleanAmountValue(String value) {
        // 移除所有非数字字符（除小数点和负号）
        return value.replaceAll("[^\\d.-]", "");
    }
}