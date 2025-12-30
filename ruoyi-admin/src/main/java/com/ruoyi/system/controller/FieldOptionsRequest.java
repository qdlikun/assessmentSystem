package com.ruoyi.system.controller;

/**
 * 字段选项请求参数
 */
public class FieldOptionsRequest {
    private Long caseId;
    private String fieldType;

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = fieldType;
    }
}
