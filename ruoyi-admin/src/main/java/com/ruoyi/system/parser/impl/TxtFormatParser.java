package com.ruoyi.system.parser.impl;

import com.ruoyi.system.parser.IFileFormatParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component("txtParser")
public class TxtFormatParser implements IFileFormatParser {
    private static final Logger log = LoggerFactory.getLogger(TxtFormatParser.class);
    @Override
    public List<String[]> parse(InputStream is) throws Exception {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            String delimiter = null;
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isBlank(line)) continue;
                // 去掉 UTF-8 BOM
                if (line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                if (delimiter == null) {
                    delimiter = detectDelimiter(line); // 只检测第一行
                    log.info("检测到分隔符: {}", delimiter.replace("\t", "\\t"));
                }
                String[] fields = line.split(delimiter, -1); // 保留空字段

                for (int i = 0; i < fields.length; i++) {
                    if (fields[i] != null) {
                        fields[i] = fields[i].trim();
                        if (fields[i].isEmpty()) {
                            fields[i] = null;
                        }
                    }
                }
                rows.add(fields);
            }
        }
        return rows;
    }

    @Override
    public String[] parseLine(String line) {
        try {
            // 自动检测分隔符
            String delimiter = detectDelimiter(line);
            log.debug("检测到分隔符: {}", delimiter.replace("\t", "\\t"));

            // 分割行
            String[] fields = line.split(delimiter,-1);

            // 修剪每个字段
            for (int i = 0; i < fields.length; i++) {
                if (fields[i] != null) {
                    fields[i] = fields[i].trim();
                    if (fields[i].isEmpty()) {
                        fields[i] = null;
                    }
                }
            }

            log.debug("解析行: 原始='{}', 分割后={}", line, Arrays.toString(fields));
            return fields;
        } catch (Exception e) {
            log.error("解析行失败: {}", line, e);
            return new String[]{line}; // 返回整行作为单个字段
        }
    }

    /**
     * 检测行中的分隔符
     */
    private String detectDelimiter(String line) {
        // 统计各种分隔符的出现次数
        int tabCount = countOccurrences(line, "\t");
        int commaCount = countOccurrences(line, ",");
        int pipeCount = countOccurrences(line, "|");
        int semicolonCount = countOccurrences(line, ";");

        // 选择出现次数最多的分隔符
        if (tabCount > 0 && tabCount >= commaCount && tabCount >= pipeCount && tabCount >= semicolonCount) {
            return "\t";
        } else if (commaCount > 0 && commaCount >= tabCount && commaCount >= pipeCount && commaCount >= semicolonCount) {
            return ",";
        } else if (pipeCount > 0 && pipeCount >= tabCount && pipeCount >= commaCount && pipeCount >= semicolonCount) {
            return "|";
        } else if (semicolonCount > 0 && semicolonCount >= tabCount && semicolonCount >= commaCount && semicolonCount >= pipeCount) {
            return ";";
        }

        // 默认使用制表符
        return "\t";
    }

    /**
     * 统计字符出现次数
     */
    private int countOccurrences(String str, String sub) {
        if (str == null || str.isEmpty() || sub == null || sub.isEmpty()) {
            return 0;
        }
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }


}