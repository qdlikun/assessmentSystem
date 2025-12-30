package com.ruoyi.system.parser.impl;
import com.opencsv.CSVReader;
import com.ruoyi.system.parser.IFileFormatParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
@Component("csvParser")
public class CsvFormatParser implements IFileFormatParser {
    @Override
    public List<String[]> parse(InputStream is) throws Exception {
        List<String[]> rows = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(is, "GBK"))) {
            String[] nextLine;
            while ((nextLine = reader.readNext()) != null) {
                // 跳过空行
                if (StringUtils.isAllBlank(nextLine)) continue;
                rows.add(nextLine);
            }
        }
        return rows;

    }

    @Override
    public String[] parseLine(String line) {
        // 简单的CSV行解析（可根据需要替换为更复杂的解析逻辑）
        if (StringUtils.isBlank(line)) {
            return new String[0];
        }

        // ✅ 使用 OpenCSV 解析单行，保证和 parse(InputStream) 逻辑一致
        try (CSVReader reader = new CSVReader(new StringReader(line))) {
            String[] values = reader.readNext();
            return (values != null) ? values : new String[0];
        } catch (Exception e) {
            throw new RuntimeException("CSV 行解析失败: " + line, e);
        }
    }
}
