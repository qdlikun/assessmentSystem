package com.ruoyi.system.domain;

/**
 * 导入错误详情
 */
public class ImportError {
    private int rowNumber; // 错误行号
    private String field; // 错误字段
    private String value; // 错误值
    private String errorMessage; // 错误信息

    // 构造函数
    public ImportError() {
    }

    public ImportError(int rowNumber, String field, String value, String errorMessage) {
        this.rowNumber = rowNumber;
        this.field = field;
        this.value = value;
        this.errorMessage = errorMessage;
    }

    // Getters and Setters
    public int getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}