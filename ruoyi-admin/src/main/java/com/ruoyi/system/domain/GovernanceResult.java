package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 数据治理结果记录
 */
public class GovernanceResult {
    private Long id;
    private Long taskId; // 关联的任务ID
    private Long ruleId; // 关联的规则ID
    private String targetTable; // 目标表: fund_flow/fund_account
    private Long targetId; // 目标记录ID
    private String operation; // 操作类型: update/delete/insert
    private String beforeData; // 操作前的数据（JSON格式）
    private String afterData; // 操作后的数据（JSON格式）
    private String status; // 执行状态: success/failed
    private String errorMessage; // 错误信息
    private Date createTime; // 创建时间

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }

    public String getTargetTable() { return targetTable; }
    public void setTargetTable(String targetTable) { this.targetTable = targetTable; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getBeforeData() { return beforeData; }
    public void setBeforeData(String beforeData) { this.beforeData = beforeData; }

    public String getAfterData() { return afterData; }
    public void setAfterData(String afterData) { this.afterData = afterData; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}