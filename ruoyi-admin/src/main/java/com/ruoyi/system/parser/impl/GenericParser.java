package com.ruoyi.system.parser.impl;

import com.ruoyi.system.domain.FieldMapping;
import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.parser.IFileFormatParser;
import com.ruoyi.system.parser.IFileParser;
import com.ruoyi.system.service.ProcessorFactory;
import com.ruoyi.system.util.ReflectionUtil;
import org.mozilla.universalchardet.UniversalDetector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
public class GenericParser implements IFileParser {

    private static final Logger log = LoggerFactory.getLogger(GenericParser.class);

    @Autowired
    private ProcessorFactory processorFactory;

    @Autowired
    private Map<String, IFileFormatParser> formatParsers;

    /**
     * 泛型解析方法（支持多种实体类型）
     */
    public <T> void parseStream(InputStream is, String platform, String fileFormat,
                                List<FieldMapping> mappings, Consumer<T> processor,
                                Class<T> entityClass) {
        log.info("开始解析文件: platform={}, format={}", platform, fileFormat);

        try {
            // 1. 确保输入流支持mark/reset操作
            BufferedInputStream bufferedIs = ensureBuffered(is);

            // 2. 标记输入流位置
            bufferedIs.mark(1000000);

            // 3. 智能检测编码
            String charset = detectCharset(bufferedIs);
            log.info("检测到文件编码: {}", charset);

            // 4. 重置输入流
            bufferedIs.reset();

            // 5. 获取格式解析器
            IFileFormatParser formatParser = getFormatParser(fileFormat);
            if (formatParser == null) {
                throw new RuntimeException("不支持的格式类型: " + fileFormat);
            }

            // 6. 流式解析文件
            parseWithEncoding(
                    bufferedIs,
                    charset,
                    formatParser,
                    mappings,
                    processor,
                    entityClass
            );
        } catch (Exception e) {
            throw new RuntimeException("解析文件失败", e);
        }
    }

    private <T> void parseWithEncoding(InputStream is, String charset, IFileFormatParser formatParser,
                                       List<FieldMapping> mappings, Consumer<T> processor,
                                       Class<T> entityClass) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, charset))) {
            // 1. 读取标题行
            String headerLine = reader.readLine();
            if (headerLine == null) {
                log.warn("文件为空");
                return;
            }

            log.info("原始标题行: {}", headerLine);

            // 2. 解析标题行
            String[] headers = formatParser.parseLine(headerLine);
            log.info("解析后的标题字段数: {}", headers.length);

            // 3. 创建标题索引映射
            Map<String, Integer> headerIndexMap = createHeaderIndexMap(headers);

            // 4. 处理数据行
//            String line;
//            while ((line = reader.readLine()) != null) {
//                try {
//                    log.debug("原始数据行: {}", line);
//
//                    String[] fields = formatParser.parseLine(line);
//                    log.debug("解析后的字段数: {}", fields.length);
//
//                    T entity = parseLine(fields, headerIndexMap, mappings, entityClass);
//                    processor.accept(entity);
//                } catch (Exception e) {
//                    log.error("解析行数据失败: {}", line, e);
//                }
//            }
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    log.debug("原始数据行: {}", line);

                    // 解析行数据
                    String[] rawFields = formatParser.parseLine(line);
                    log.debug("解析后的字段数: {}", rawFields.length);

                    // +++ 新增：清洗字段值 +++
                    String[] cleanedFields = cleanFields(rawFields);
                    log.debug("清洗后的字段: {}", Arrays.toString(cleanedFields));

                    // 使用清洗后的字段创建实体
                    T entity = parseLine(cleanedFields, headerIndexMap, mappings, entityClass);
                    processor.accept(entity);
                } catch (Exception e) {
                    log.error("解析行数据失败: {}", line, e);
                }
            }
        }
    }
    private <T> T parseLine(String[] line, Map<String, Integer> headerIndexMap,
                            List<FieldMapping> mappings, Class<T> entityClass) {
        log.info("=== 开始解析行 ===");

        try {
            // 1. 创建实体实例
            T entity = entityClass.getDeclaredConstructor().newInstance();

            // 2. 记录所有映射配置
            log.info("处理映射配置，共 {} 条", mappings.size());
            for (int i = 0; i < mappings.size(); i++) {
                FieldMapping mapping = mappings.get(i);
                log.info("映射[{}]: {} → {} (处理器: {})",
                        i, mapping.getSourceField(), mapping.getTargetField(), mapping.getProcessorType());
            }

            // 3. 使用映射配置填充对象
            for (FieldMapping mapping : mappings) {
                String sourceField = mapping.getSourceField();
                String cleanedSourceField = cleanHeader(sourceField);
                String targetField = mapping.getTargetField();
                String processorType = mapping.getProcessorType();

                // 4. 详细匹配日志
                log.info("尝试匹配字段: 配置字段='{}' → 清理后='{}' → 目标字段='{}'",
                        sourceField, cleanedSourceField, targetField);

                if (headerIndexMap.containsKey(cleanedSourceField)) {
                    int index = headerIndexMap.get(cleanedSourceField);
                    String value = safeGetValue(line, index);

                    // 5. 字段值详情
                    log.info("匹配成功: {}[{}] = '{}'", cleanedSourceField, index, value);

                    if (value == null || value.trim().isEmpty()) {
                        log.warn("字段值为空，跳过: {} → {}", cleanedSourceField, targetField);
                        continue;
                    }

                    try {
                        // 6. 处理器调用日志
                        log.info("调用处理器: type={}, value='{}'", processorType, value);

                        Object processedValue = processorFactory.process(processorType, value);
                        ReflectionUtil.setFieldValue(entity, targetField, processedValue);

                        log.info("✅ 设置字段: {} → {}", targetField, processedValue);
                    } catch (Exception e) {
                        log.error("❌ 处理字段失败: {} → {}", cleanedSourceField, targetField, e);
                    }
                } else {
                    log.warn("⚠️ 字段在标题行中不存在: {} (清理后: {})", sourceField, cleanedSourceField);
                }
            }

            return entity;
        } catch (Exception e) {
            throw new RuntimeException("创建或填充实体失败", e);
        }
    }
    private <T> T parseLine_wrong(String[] line, Map<String, Integer> headerIndexMap,
                            List<FieldMapping> mappings, Class<T> entityClass) {
        log.info("=== 开始解析行 ===");

        // 详细的表头匹配诊断
        log.info("=== 表头匹配诊断 ===");
        log.info("映射表字段数量: {}", mappings.size());
        log.info("实际表头数量: {}", headerIndexMap.size());

        // 打印所有映射关系
        for (FieldMapping mapping : mappings) {
            String sourceField = mapping.getSourceField();
            boolean matched = headerIndexMap.containsKey(sourceField);

            log.info("映射检查: '{}' -> {}", sourceField, matched ? "✓ 匹配" : "✗ 不匹配");

            if (!matched) {
                // 查找相似表头
                List<String> similarHeaders = findSimilarHeaders(sourceField, headerIndexMap.keySet());
                if (!similarHeaders.isEmpty()) {
                    log.info("  相似表头: {}", similarHeaders);
                }
            }
        }

        log.info("可用表头: {}", headerIndexMap.keySet());
        log.info("原始数据: {}", Arrays.toString(line));
        try {
            // 1. 创建实体实例
            T entity = entityClass.getDeclaredConstructor().newInstance();

            // 2. 使用映射配置填充对象
            for (FieldMapping mapping : mappings) {
                String sourceField = mapping.getSourceField();
                String cleanedSourceField =sourceField; //cleanHeader(sourceField);
                String targetField = mapping.getTargetField();
                String processorType = mapping.getProcessorType();
                log.info("处理映射: {} -> {} (处理器: {})", sourceField, targetField, processorType);
                if (headerIndexMap.containsKey(cleanedSourceField)) {
                    int index = headerIndexMap.get(cleanedSourceField);
                    String value = safeGetValue(line, index);

                    if (value != null && !value.trim().isEmpty()) {
                        try {
                            Object processedValue = processorFactory.process(processorType, value);
                            ReflectionUtil.setFieldValue(entity, targetField, processedValue);
                        } catch (Exception e) {
                            log.error("处理字段失败: {} → {}", cleanedSourceField, targetField, e);
                        }
                    }
                }
            }

            return entity;
        } catch (Exception e) {
            throw new RuntimeException("创建或填充实体失败", e);
        }
    }
    /**
     * 查找相似表头
     */
    private List<String> findSimilarHeaders(String target, Set<String> headers) {
        return headers.stream()
                .filter(header -> header.contains(target) || target.contains(header))
                .collect(Collectors.toList());
    }

    /**
     * 确保输入流支持mark/reset操作
     */
    private BufferedInputStream ensureBuffered(InputStream is) {
        if (is instanceof BufferedInputStream) {
            return (BufferedInputStream) is;
        }
        log.info("包装输入流为BufferedInputStream");
        return new BufferedInputStream(is);
    }

    /**
     * 使用指定编码解析文件
     */
    private void parseWithEncoding(InputStream is, String charset, IFileFormatParser formatParser,
                                   List<FieldMapping> mappings, Consumer<FundFlow> processor) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, charset))) {
            // 1. 读取标题行
            String headerLine = reader.readLine();
            if (headerLine == null) {
                log.warn("文件为空");
                return;
            }

            log.info("原始标题行: {}", headerLine);

            // 2. 解析标题行
            String[] headers = formatParser.parseLine(headerLine);
            log.info("解析后的标题字段数: {}", headers.length);
            log.info("标题字段: {}", Arrays.toString(headers));

            // 3. 创建标题索引映射
            Map<String, Integer> headerIndexMap = createHeaderIndexMap(headers);

            // 4. 处理数据行
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    log.debug("原始数据行: {}", line);

                    String[] fields = formatParser.parseLine(line);
                    log.debug("解析后的字段数: {}", fields.length);

                    FundFlow flow = parseLine(fields, headerIndexMap, mappings);
                    processor.accept(flow);
                } catch (Exception e) {
                    log.error("解析行数据失败: {}", line, e);
                }
            }
        }
    }

    /**
     * 智能编码检测
     */
    private String detectCharset(InputStream is) throws IOException {
        UniversalDetector detector = new UniversalDetector(null);
        byte[] buf = new byte[4096];
        int nread;
        int totalRead = 0;
        final int MAX_READ = 100000; // 最多读取100KB用于编码检测

        while ((nread = is.read(buf)) > 0 && !detector.isDone() && totalRead < MAX_READ) {
            detector.handleData(buf, 0, nread);
            totalRead += nread;
        }

        detector.dataEnd();
        String encoding = detector.getDetectedCharset();
        detector.reset();

        if (encoding != null) {
            return encoding;
        }

        log.warn("无法检测文件编码，使用UTF-8作为默认编码");
        return "UTF-8";
    }

    @Override
    public List<FundFlow> parse(InputStream is, String platform, String fileFormat, List<FieldMapping> mappings) {
        try {
            // 1. 根据文件格式获取对应的解析器
            IFileFormatParser formatParser = getFormatParser(fileFormat);

            if (formatParser == null) {
                throw new RuntimeException("不支持的格式类型: " + fileFormat);
            }

            // 2. 解析文件为行数据
            List<String[]> rows = formatParser.parse(is);
            if (rows.isEmpty()) {
                throw new RuntimeException("文件内容为空");
            }

            // 3. 创建标题索引映射
            String[] headers = rows.get(0);
            Map<String, Integer> headerIndexMap = createHeaderIndexMap(headers);

            // 4. 处理数据行
            List<FundFlow> flows = new ArrayList<>();
            for (int i = 1; i < rows.size(); i++) {
                try {
                    FundFlow flow = parseLine(rows.get(i), headerIndexMap, mappings);
                    flows.add(flow);
                } catch (Exception e) {
                    log.error("解析行数据失败: {}", String.join(",", rows.get(i)), e);
                }
            }
            return flows;
        } catch (Exception e) {
            throw new RuntimeException("解析文件失败", e);
        }
    }

    /**
     * 获取格式解析器
     */
    private IFileFormatParser getFormatParser(String fileFormat) {
        String formatKey = fileFormat.toLowerCase();

        // 根据文件格式选择解析器
        switch (formatKey) {
            case "txt":
                return formatParsers.get("txtParser");
            case "excel":
                return formatParsers.get("excelParser");
            case "csv":
            default:
                return formatParsers.get("csvParser");
        }
    }

    /**
     * 创建标题索引映射
     */
    private Map<String, Integer> createHeaderIndexMap(String[] headers) {
        log.info("创建标题索引映射，字段数: {}", headers.length);

        Map<String, Integer> headerIndexMap = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            String rawHeader = headers[i];
            String cleanedHeader = cleanHeader(rawHeader);

            log.debug("字段 {}: 原始='{}', 清理后='{}'", i, rawHeader, cleanedHeader);

            headerIndexMap.put(cleanedHeader, i);
        }

        log.info("创建的标题索引映射: {}", headerIndexMap);
        return headerIndexMap;
    }

    /**
     * 清理标题字段
     */
    private String cleanHeader(String header) {
        if (header == null) return "";

        // 移除UTF-8 BOM头
        if (header.startsWith("\uFEFF")) {
            header = header.substring(1);
        }

        // 移除所有空白字符（包括制表符、空格等）
//        String cleaned = header
//                .replaceAll("\\s+", "")  // 移除所有空白字符
//                .replace("\"", "")
//                .replace("'", "")
//                .replace("\uFFFD", "") // 替换字符
//                .replace("\u200B", ""); // 零宽空格


        // 只做绝对必要的清理，保留所有可见字符和格式
        String cleaned = header.trim();  // 仅去除首尾空格

        // 移除不可见字符（最小化）
        cleaned = cleaned.replace("\uFEFF", "")  // UTF-8 BOM头
                .replace("\u200B", "")  // 零宽空格
                .replace("\uFFFD", ""); // 替换字符

        log.debug("清理后字段: '{}' -> '{}'", header, cleaned);
        return cleaned;

        //log.debug("清理后字段: '{}' -> '{}'", header, cleaned);  // 添加调试日志
        //return cleaned;
    }

    /**
     * 解析行数据
     */
    private FundFlow parseLine_old(String[] line, Map<String, Integer> headerIndexMap,
                                   List<FieldMapping> mappings) {
        FundFlow flow = new FundFlow();

        for (FieldMapping mapping : mappings) {
            String sourceField = mapping.getSourceField();
            String targetField = mapping.getTargetField();
            String processorType = mapping.getProcessorType();

            if (headerIndexMap.containsKey(sourceField)) {
                int index = headerIndexMap.get(sourceField);
                String value = safeGetValue(line, index);

                try {
                    // 处理字段值
                    Object processedValue = processorFactory.process(processorType, value);

                    // 设置到资金流水对象
                    ReflectionUtil.setFieldValue(flow, targetField, processedValue);

                    log.debug("设置字段: sourceField={}, value={}, targetField={}",
                            sourceField, value, targetField);
                } catch (Exception e) {
                    log.error("处理字段失败: sourceField={}, targetField={}", sourceField, targetField, e);
                }
            }
        }

        return flow;
    }
    private FundFlow parseLine(String[] line, Map<String, Integer> headerIndexMap,
                               List<FieldMapping> mappings) {
        FundFlow flow = new FundFlow();

        // +++ 新增：记录所有映射配置 +++
        log.info("处理映射配置，共 {} 条", mappings.size());
        for (int i = 0; i < mappings.size(); i++) {
            FieldMapping mapping = mappings.get(i);
            log.info("映射[{}]: {} → {} (处理器: {})",
                    i, mapping.getSourceField(), mapping.getTargetField(), mapping.getProcessorType());
        }

        for (FieldMapping mapping : mappings) {
            String sourceField = mapping.getSourceField();
            String cleanedSourceField = cleanHeader(sourceField);
            String targetField = mapping.getTargetField();
            String processorType = mapping.getProcessorType();

            // +++ 详细匹配日志 +++
            log.info("尝试匹配字段: 配置字段='{}' → 清理后='{}' → 目标字段='{}'",
                    sourceField, cleanedSourceField, targetField);

            if (headerIndexMap.containsKey(cleanedSourceField)) {
                int index = headerIndexMap.get(cleanedSourceField);
                String value = safeGetValue(line, index);

                // +++ 字段值详情 +++
                log.info("匹配成功: {}[{}] = '{}'", cleanedSourceField, index, value);

                if (value == null || value.trim().isEmpty()) {
                    log.warn("字段值为空，跳过: {} → {}", cleanedSourceField, targetField);
                    continue;
                }

                try {
                    // +++ 处理器调用日志 +++
                    log.info("调用处理器: type={}, value='{}'", processorType, value);

                    Object processedValue = processorFactory.process(processorType, value);
                    ReflectionUtil.setFieldValue(flow, targetField, processedValue);

                    log.info("✅ 设置字段: {} → {}", targetField, processedValue);
                } catch (Exception e) {
                    log.error("❌ 处理字段失败: {} → {}", cleanedSourceField, targetField, e);
                }
            } else {
                log.warn("⚠️ 字段在标题行中不存在: {} (清理后: {})", sourceField, cleanedSourceField);
            }
        }
        return flow;
    }

    /**
     * 安全获取字段值
     */
    private String safeGetValue(String[] line, int index) {
        try {
            if (index >= line.length) return "";

            String value = line[index];
            return (value != null) ? value.trim() : "";
        } catch (ArrayIndexOutOfBoundsException e) {
            return "";
        }
    }
    /**
     * 清洗字段值
     */
    private String cleanFieldValue(String value) {
        if (value == null) return "";

        // 1. 移除首尾空白字符（包括制表符、空格等）
        String cleaned = value.trim();

        // 2. 移除首尾引号
        cleaned = cleaned.replaceAll("^[\"']+", "").replaceAll("[\"']+$", "");

        // 3. 移除不可见字符
        cleaned = cleaned.replaceAll("\\p{C}", "");

        // 4. 特殊处理日期字段（移除日期值中的引号）
        if (cleaned.matches("\"?\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\"?")) {
            cleaned = cleaned.replace("\"", "");
        }

        return cleaned;
    }

    /**
     * 清洗所有字段
     */
    private String[] cleanFields(String[] fields) {
        if (fields == null) return new String[0];

        String[] cleanedFields = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            cleanedFields[i] = cleanFieldValue(fields[i]);
        }
        return cleanedFields;
    }
}