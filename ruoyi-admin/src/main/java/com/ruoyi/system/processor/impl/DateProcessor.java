package com.ruoyi.system.processor.impl;

import com.ruoyi.system.processor.FieldValueProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Component("Date")
public class DateProcessor implements FieldValueProcessor {
    private static final Logger log = LoggerFactory.getLogger(DateProcessor.class);

    // 支持多种日期格式
    private static final String[] DATE_FORMATS = {
            "yyyy-MM-dd",          // 新增：标准日期格式
            "yyyy/MM/dd",          // 新增：斜杠分隔格式
            "yyyyMMdd",            // 新增：纯数字格式
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy/MM/dd HH:mm",
            "yyyyMMddHHmmss",
            "yyyyMMdd",
            "dd-MMM-yyyy",         // 新增：如 16-Apr-2025
            "dd/MMM/yyyy",         // 新增：如 16/Apr/2025
            "MM/dd/yyyy",          // 新增：美式日期格式
            "dd.MM.yyyy"           // 新增：欧洲日期格式
    };

    @Override
    public Object process(String value, Map<String, Object> config) {
        if (value == null || value.trim().isEmpty()) {
            log.debug("日期字段为空，返回null");
            return null;
        }

        String cleaned = cleanDateValue(value);
        log.debug("处理日期值: '{}' -> '{}'", value, cleaned);

        // 尝试多种格式解析
        for (String format : DATE_FORMATS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                sdf.setLenient(false); // 严格模式
                Date date = sdf.parse(cleaned);
                log.debug("日期转换成功: {} → {} (格式: {})", cleaned, date, format);
                return date;
            } catch (ParseException e) {
                // 继续尝试下一种格式
            }
        }

        log.error("无法解析日期: '{}'", cleaned);
        return null;
    }

    private String cleanDateValue(String value) {
        return value.trim()
                .replaceAll("^\"|\"$", "")  // 去除引号
                .replaceAll("^'|'$", "")
                .replaceAll("\\s+$", "");  // 去除尾部空白
    }
}