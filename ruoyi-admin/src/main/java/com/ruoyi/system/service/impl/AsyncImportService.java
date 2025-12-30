package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.FieldMapping;
import com.ruoyi.system.mapper.FieldMappingMapper;
import com.ruoyi.system.parser.impl.GenericParser;
import com.ruoyi.system.service.DataImportHandler;
import com.ruoyi.system.service.ImportProgressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@Service
public class AsyncImportService {
    private static final Logger log = LoggerFactory.getLogger(AsyncImportService.class);

    @Autowired
    private GenericParser genericParser;

    @Autowired
    private FieldMappingMapper fieldMappingMapper;

    @Autowired
    private ImportProgressService importProgressService;

    // 注入所有处理器
    @Autowired
    private Map<String, DataImportHandler<?>> handlers;

    // 批次大小
    private static final int BATCH_SIZE = 1000;

    // 是否保留导入文件
    @Value("${ruoyi.upload.keep-import-files:false}")
    private boolean keepImportFiles;

    /**
     * 异步导入数据（支持多种类型）
     */
    @Async("importTaskExecutor")
    public void importFileAsync(Path filePath, String importType, String platform,
                                Long caseId, String username, String sessionId) {
        importProgressService.startProgress(sessionId, 0);

        try (InputStream is = Files.newInputStream(filePath)) {
            // 1. 获取处理器
            DataImportHandler<?> handler = handlers.get(importType + "Handler");
            if (handler == null) {
                throw new RuntimeException("不支持的导入类型: " + importType);
            }

            // 2. 获取映射配置
            List<FieldMapping> mappings = fieldMappingMapper.selectByTypeAndPlatform(importType, platform);
            log.info("获取到{}条字段映射配置", mappings.size());

            // 3. 检测文件格式
            String fileName = filePath.getFileName().toString();
            String fileFormat = detectFileFormat(fileName);
            log.info("检测到文件格式: {}", fileFormat);

            // 4. 使用泛型处理
            processImport(is, filePath, importType, platform, caseId, username, sessionId, handler, mappings);
        } catch (Exception e) {
            log.error("异步导入失败", e);
            importProgressService.failProgress(sessionId, "导入失败: " + e.getMessage());
        } finally {
            // 清理文件
            if (!keepImportFiles) {
                try {
                    Files.deleteIfExists(filePath);
                    log.info("已删除导入文件: {}", filePath);
                } catch (Exception e) {
                    log.warn("删除文件失败: {}", filePath, e);
                }
            }
        }
    }

    private <T> void processImport(InputStream is, Path filePath, String importType, String platform,
                                   Long caseId, String username, String sessionId,
                                   DataImportHandler<T> handler, List<FieldMapping> mappings) {
        try {
            // 1. 更新进度
            importProgressService.updateProgress(
                    sessionId,
                    5,
                    "开始解析文件",
                    0, // 初始已处理记录数为0
                    0  // 初始已插入记录数为0
            );

            // 2. 初始化计数器
            AtomicInteger totalRecords = new AtomicInteger(0);
            AtomicInteger processedRecords = new AtomicInteger(0);
            AtomicInteger insertedRecords = new AtomicInteger(0);

            // 3. 准备批次缓存
            List<T> batch = new ArrayList<>(BATCH_SIZE);

            // 4. 定义消费者
            Consumer<T> entityHandler = entity -> {
                try {
                    // 4.1 更新总记录数
                    int currentTotal = totalRecords.incrementAndGet();

                    // 4.2 设置公共字段
                    handler.setCommonFields(entity, caseId, platform, username);

                    // 4.3 添加到批次
                    synchronized (batch) {
                        batch.add(entity);

                        // 4.4 当批次达到大小时插入数据库
                        if (batch.size() >= BATCH_SIZE) {
                            processBatch(batch, handler, sessionId, processedRecords, insertedRecords);
                            batch.clear();
                        }
                    }

                    // 4.5 更新进度（每100条更新一次）
                    int processed = processedRecords.incrementAndGet();
                    if (processed % 100 == 0 || processed == currentTotal) {
                        int percent = 10 + (int)(80.0 * processed / currentTotal);
                        importProgressService.updateProgress(sessionId, percent,
                                String.format("已处理 %d 条，成功导入 %d 条", processed, insertedRecords.get()),
                                processed,
                                insertedRecords.get());
                    }
                } catch (Exception e) {
                    log.error("处理记录失败", e);
                    importProgressService.updateProgress(sessionId, 90,
                            "处理记录失败: " + e.getMessage(),
                            processedRecords.get(),
                            insertedRecords.get());
                }
            };

            // 5. 解析文件
            genericParser.parseStream(
                    is,
                    platform,
                    detectFileFormat(filePath.getFileName().toString()),
                    mappings,
                    entityHandler,
                    handler.getEntityClass()
            );

            // 6. 处理剩余批次
            synchronized (batch) {
                if (!batch.isEmpty()) {
                    processBatch(batch, handler, sessionId, processedRecords, insertedRecords);
                }
            }

            // 7. 标记完成
            int finalProcessed = processedRecords.get();
            int finalInserted = insertedRecords.get();
            log.info("导入完成: 共处理 {} 条记录, 导入 {} 条新记录", finalProcessed, finalInserted);
            importProgressService.completeProgress(sessionId,
                    String.format("导入完成: 共处理 %d 条记录, 导入 %d 条新记录",
                            finalProcessed, finalInserted),
                    finalProcessed,
                    finalInserted);
        } catch (Exception e) {
            log.error("导入处理失败", e);
            importProgressService.failProgress(sessionId, "导入处理失败: " + e.getMessage());
        }
    }

    private <T> void processBatch(List<T> batch, DataImportHandler<T> handler,
                                  String sessionId, AtomicInteger processedRecords,
                                  AtomicInteger insertedRecords) {
        try {
            // 1. 批量插入
            handler.batchInsert(new ArrayList<>(batch));

            // 2. 更新计数
            int insertedCount = batch.size();
            insertedRecords.addAndGet(insertedCount);

            // 3. 更新进度
            int processed = processedRecords.get();
            importProgressService.updateProgress(sessionId, 90,
                    String.format("已导入 %d 条记录", insertedRecords.get()),
                    processed,
                    insertedRecords.get());

            log.info("成功导入 {} 条记录", insertedCount);
        } catch (Exception e) {
            log.error("批量插入失败，批次大小：{}", batch.size(), e);
            importProgressService.updateProgress(sessionId, 90,
                    "批量插入失败: " + e.getMessage(),
                    processedRecords.get(),
                    insertedRecords.get());
        }
    }

    /**
     * 检测文件格式
     */
    private String detectFileFormat(String fileName) {
        if (fileName == null) return "csv";

        fileName = fileName.toLowerCase();
        if (fileName.endsWith(".csv")) return "csv";
        if (fileName.endsWith(".txt")) return "txt";
        if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) return "excel";
        return "csv"; // 默认格式
    }
}