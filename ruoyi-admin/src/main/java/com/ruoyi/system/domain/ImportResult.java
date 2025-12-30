package com.ruoyi.system.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * 导入结果对象
 */
public class ImportResult {
    private int totalCount; // 总记录数
    private int successCount; // 成功记录数
    private int failCount; // 失败记录数
    private String message; // 结果消息
    private List<ImportError> errors; // 错误详情（可选）

    // 构造函数
    public ImportResult() {
    }

    public ImportResult(int totalCount, int successCount, int failCount, String message) {
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failCount = failCount;
        this.message = message;
    }

    public ImportResult(int successCount, int failCount, String message) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.totalCount = successCount + failCount;
        this.message = message;
    }

    // Getters and Setters
    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<ImportError> getErrors() {
        return errors;
    }

    public void setErrors(List<ImportError> errors) {
        this.errors = errors;
    }

    // 添加错误详情
    public void addError(ImportError error) {
        if (this.errors == null) {
            this.errors = new ArrayList<>();
        }
        this.errors.add(error);
    }

    // 辅助方法：创建成功结果
    public static ImportResult success(int successCount) {
        return new ImportResult(successCount, 0, "导入成功");
    }

    // 辅助方法：创建失败结果
    public static ImportResult failure(String message) {
        return new ImportResult(0, 0, message);
    }

    // 辅助方法：创建部分成功结果
    public static ImportResult partialSuccess(int successCount, int failCount) {
        return new ImportResult(successCount, failCount,
                String.format("导入完成，成功%d条，失败%d条", successCount, failCount));
    }
}