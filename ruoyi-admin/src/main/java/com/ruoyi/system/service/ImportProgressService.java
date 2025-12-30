package com.ruoyi.system.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImportProgressService {

    private static final Map<String, ImportProgress> progressMap = new ConcurrentHashMap<>();

    public void startProgress(String sessionId, int totalRecords) {
        ImportProgress progress = new ImportProgress(totalRecords);
        progressMap.put(sessionId, progress);
    }

    public void updateProgress(String sessionId, int percent, String message) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(percent);
            progress.setMessage(message);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }
    public void updateProgress(String sessionId, int percent, String message, int processedRecords, int insertedRecords) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(percent);
            progress.setMessage(message);
            progress.setProcessedRecords(processedRecords);
            progress.setInsertedRecords(insertedRecords);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }

    public void completeProgress(String sessionId, String result) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(100);
            progress.setMessage(result);
            progress.setCompleted(true);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }
    public void completeProgress(String sessionId, String result, int processedRecords, int insertedRecords) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(100);
            progress.setMessage(result);
            progress.setProcessedRecords(processedRecords);
            progress.setInsertedRecords(insertedRecords);
            progress.setCompleted(true);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }

    public void failProgress(String sessionId, String errorMessage) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(100);
            progress.setMessage("导入失败");
            progress.setError(errorMessage);
            progress.setFailed(true);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }
    public void failProgress(String sessionId, String errorMessage, int processedRecords, int insertedRecords) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress != null) {
            progress.setPercent(100);
            progress.setMessage("导入失败");
            progress.setError(errorMessage);
            progress.setProcessedRecords(processedRecords);
            progress.setInsertedRecords(insertedRecords);
            progress.setFailed(true);
            progress.setLastUpdateTime(System.currentTimeMillis());
        }
    }

    public ImportProgress getProgress(String sessionId) {
        ImportProgress progress = progressMap.get(sessionId);
        if (progress == null) {
            // 创建默认进度对象，避免 null
            progress = new ImportProgress();
            progress.setPercent(0);
            progress.setMessage("进度信息未找到或已过期");
            progress.setLastUpdateTime(System.currentTimeMillis());
            progress.setCompleted(false);
            progress.setFailed(true);
            progress.setError("会话可能已过期，请重新开始导入");
        }
        return progress;
        //return progressMap.get(sessionId);
    }

    public static class ImportProgress {
        private int totalRecords;
        private int percent;
        private String message;
        private String error;
        private boolean completed;
        private boolean failed;
        private long lastUpdateTime;
        private int processedRecords;  // 新增
        private int insertedRecords;   // 新增
        // Sheet相关字段（人员导入使用）
        private String currentSheet;
        private int processedSheets;
        private int totalSheets;

        public int getProcessedSheets() {
            return processedSheets;
        }

        public void setProcessedSheets(int processedSheets) {
            this.processedSheets = processedSheets;
        }

        public int getTotalSheets() {
            return totalSheets;
        }

        public void setTotalSheets(int totalSheets) {
            this.totalSheets = totalSheets;
        }

        public String getImportType() {
            return importType;
        }

        public void setImportType(String importType) {
            this.importType = importType;
        }

        // 导入类型
        private String importType;

        public String getCurrentSheet() {
            return currentSheet;
        }

        public void setCurrentSheet(String currentSheet) {
            this.currentSheet = currentSheet;
        }

        // 新增getter/setter
        public int getProcessedRecords() { return processedRecords; }
        public void setProcessedRecords(int processedRecords) { this.processedRecords = processedRecords; }

        public int getInsertedRecords() { return insertedRecords; }
        public void setInsertedRecords(int insertedRecords) { this.insertedRecords = insertedRecords; }

        public ImportProgress() {
            this(0);
        }

        public ImportProgress(int totalRecords) {
            this.totalRecords = totalRecords;
        }

        // Getters and Setters
        public int getTotalRecords() { return totalRecords; }
        public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

        public int getPercent() { return percent; }
        public void setPercent(int percent) { this.percent = percent; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }

        public boolean isFailed() { return failed; }
        public void setFailed(boolean failed) { this.failed = failed; }

        public long getLastUpdateTime() { return lastUpdateTime; }
        public void setLastUpdateTime(long lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
    }
}