package com.ruoyi.system.parser;

import com.ruoyi.system.domain.FieldMapping;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class DefaultValueTransformer implements ValueTransformer {

    @Override
    public Object transform(String rawValue, FieldMapping mapping) {
        if (StringUtils.isBlank(rawValue)) return null;

        // 优先应用自定义转换规则
        if (StringUtils.isNotBlank(mapping.getProcessorType())) {
            return applyCustomRule(rawValue, mapping.getProcessorType());
        }

        // 按数据类型转换
        switch (mapping.getProcessorType()) {
            case "LONG":
                try {
                    return Long.parseLong(rawValue);
                } catch (NumberFormatException e) {
                    return null;
                }
            case "DECIMAL":
                try {
                    return new BigDecimal(rawValue);
                } catch (Exception e) {
                    return null;
                }
            case "DATE":
                return parseDate(rawValue);
            default:
                return rawValue;
        }
    }

    private Object applyCustomRule(String value, String rule) {
        switch (rule) {
            case "yuan_to_fen":
                try {
                    return new BigDecimal(value).multiply(BigDecimal.valueOf(100)).longValue();
                } catch (Exception e) {
                    return null;
                }
            case "支出=>0,收入=>1":
                if ("支出".equals(value)) return 0;
                if ("收入".equals(value)) return 1;
                return null;
            case "入=>1,出=>0":
                if ("入".equals(value)) return 1;
                if ("出".equals(value)) return 0;
                return null;
            default:
                // 处理键值对映射规则
                if (rule.contains("=>")) {
                    String[] mappings = rule.split(",");
                    for (String map : mappings) {
                        String[] kv = map.split("=>");
                        if (kv.length == 2 && kv[0].equals(value)) {
                            return kv[1];
                        }
                    }
                }
                return value;
        }
    }

    private Date parseDate(String value) {
        if (value == null || value.isEmpty()) return null;
        String[] formats = {"yyyy-MM-dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyyMMdd", "yyyy-MM-dd", "yyyy/MM/dd"};
        for (String format : formats) {
            try {
                return new SimpleDateFormat(format).parse(value);
            } catch (ParseException e) {
                // 继续尝试下一种格式
            }
        }
        return null;
    }
}