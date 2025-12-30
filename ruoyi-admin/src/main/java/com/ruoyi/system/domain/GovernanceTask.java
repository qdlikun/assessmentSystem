package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 数据治理任务记录
 */
public class GovernanceTask {
    private Long id;
    private String taskName;
    private String taskType; // 任务类型: manual(手动), scheduled(定时)
    private Long caseId; // 关联的案件ID
    private String importType; // 导入类型: flow(流水), account(账户)
    private String status; // 任务状态: pending(等待中), running(执行中), completed(已完成), failed(失败)
    private Integer totalRecords; // 总记录数
    private Integer processedRecords; // 已处理记录数
    private Integer successRecords; // 成功记录数
    private Integer failedRecords; // 失败记录数
    private Date startTime; // 开始时间
    private Date endTime; // 结束时间
    private String resultSummary; // 结果摘要
    private String errorMessage; // 错误信息
    private String createBy; // 创建人
    private Date createTime; // 创建时间

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getImportType() { return importType; }
    public void setImportType(String importType) { this.importType = importType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }

    public Integer getProcessedRecords() { return processedRecords; }
    public void setProcessedRecords(Integer processedRecords) { this.processedRecords = processedRecords; }

    public Integer getSuccessRecords() { return successRecords; }
    public void setSuccessRecords(Integer successRecords) { this.successRecords = successRecords; }

    public Integer getFailedRecords() { return failedRecords; }
    public void setFailedRecords(Integer failedRecords) { this.failedRecords = failedRecords; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}