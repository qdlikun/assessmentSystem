package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 案件管理对象 t_legal_case
 * 
 * @author ruoyi
 * @date 2025-09-22
 */
public class LegalCase extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 案件ID */
    private Long caseId;

    /** 案件编号 */
    @Excel(name = "案件编号")
    private String caseNumber;

    /** 案件名称 */
    @Excel(name = "案件名称")
    private String caseName;

    /** 案件类型 */
    @Excel(name = "案件类型")
    private String caseType;

    /** 案件状态（0进行中 1已结案） */
    @Excel(name = "案件状态", readConverterExp = "0=进行中,1=已结案")
    private String caseStatus;

    /** 立案日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "立案日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date filingDate;

    /** 结案日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结案日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date closingDate;

    /** 委托人 */
    @Excel(name = "委托人")
    private String clientName;

    /** 对方当事人 */
    @Excel(name = "对方当事人")
    private String opponentName;

    /** 案情描述 */
    @Excel(name = "案情描述")
    private String caseDescription;

    public void setCaseId(Long caseId) 
    {
        this.caseId = caseId;
    }

    public Long getCaseId() 
    {
        return caseId;
    }

    public void setCaseNumber(String caseNumber) 
    {
        this.caseNumber = caseNumber;
    }

    public String getCaseNumber() 
    {
        return caseNumber;
    }

    public void setCaseName(String caseName) 
    {
        this.caseName = caseName;
    }

    public String getCaseName() 
    {
        return caseName;
    }

    public void setCaseType(String caseType) 
    {
        this.caseType = caseType;
    }

    public String getCaseType() 
    {
        return caseType;
    }

    public void setCaseStatus(String caseStatus) 
    {
        this.caseStatus = caseStatus;
    }

    public String getCaseStatus() 
    {
        return caseStatus;
    }

    public void setFilingDate(Date filingDate) 
    {
        this.filingDate = filingDate;
    }

    public Date getFilingDate() 
    {
        return filingDate;
    }

    public void setClosingDate(Date closingDate) 
    {
        this.closingDate = closingDate;
    }

    public Date getClosingDate() 
    {
        return closingDate;
    }

    public void setClientName(String clientName) 
    {
        this.clientName = clientName;
    }

    public String getClientName() 
    {
        return clientName;
    }

    public void setOpponentName(String opponentName) 
    {
        this.opponentName = opponentName;
    }

    public String getOpponentName() 
    {
        return opponentName;
    }

    public void setCaseDescription(String caseDescription) 
    {
        this.caseDescription = caseDescription;
    }

    public String getCaseDescription() 
    {
        return caseDescription;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("caseId", getCaseId())
            .append("caseNumber", getCaseNumber())
            .append("caseName", getCaseName())
            .append("caseType", getCaseType())
            .append("caseStatus", getCaseStatus())
            .append("filingDate", getFilingDate())
            .append("closingDate", getClosingDate())
            .append("clientName", getClientName())
            .append("opponentName", getOpponentName())
            .append("caseDescription", getCaseDescription())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
