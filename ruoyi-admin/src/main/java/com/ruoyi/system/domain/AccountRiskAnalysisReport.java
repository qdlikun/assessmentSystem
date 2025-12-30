package com.ruoyi.system.domain;

import com.ruoyi.system.domain.vo.IpAssociationVO;
import com.ruoyi.system.domain.vo.IpOverviewVO;
import com.ruoyi.system.domain.vo.RiskIpVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AccountRiskAnalysisReport {
    private Long id;
    private String accountNumber;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long caseId;
    
    // 报告摘要
    private ReportSummary summary;
    
    // 账户基本信息
    private AccountBasicInfo basicInfo;
    
    // 总体风险评估
    private OverallRiskAssessment overallRisk;
    
    // 风险维度详细分析
    private List<RiskDimension> riskDimensions;
    
    // 风险特征画像
    private RiskFeatureProfile riskFeatureProfile;
    
    // 交易行为分析
    private TransactionBehaviorAnalysis transactionBehavior;
    
    // 资金流向分析
    private FundFlowAnalysis fundFlowAnalysis;
    //ip分析
    private IpAnalysisSection ipAnalysis;
    
    // 风险研判结论
    private RiskConclusion riskConclusion;
    
    // 工作建议与措施
    private Recommendations recommendations;
    
    // 附录与数据统计
    private DataAppendix dataAppendix;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }
    public ReportSummary getSummary() { return summary; }
    public void setSummary(ReportSummary summary) { this.summary = summary; }
    public AccountBasicInfo getBasicInfo() { return basicInfo; }
    public void setBasicInfo(AccountBasicInfo basicInfo) { this.basicInfo = basicInfo; }
    public OverallRiskAssessment getOverallRisk() { return overallRisk; }
    public void setOverallRisk(OverallRiskAssessment overallRisk) { this.overallRisk = overallRisk; }
    public List<RiskDimension> getRiskDimensions() { return riskDimensions; }
    public void setRiskDimensions(List<RiskDimension> riskDimensions) { this.riskDimensions = riskDimensions; }
    public RiskFeatureProfile getRiskFeatureProfile() { return riskFeatureProfile; }
    public void setRiskFeatureProfile(RiskFeatureProfile riskFeatureProfile) { this.riskFeatureProfile = riskFeatureProfile; }
    public TransactionBehaviorAnalysis getTransactionBehavior() { return transactionBehavior; }
    public void setTransactionBehavior(TransactionBehaviorAnalysis transactionBehavior) { this.transactionBehavior = transactionBehavior; }
    public FundFlowAnalysis getFundFlowAnalysis() { return fundFlowAnalysis; }
    public void setFundFlowAnalysis(FundFlowAnalysis fundFlowAnalysis) { this.fundFlowAnalysis = fundFlowAnalysis; }
    public RiskConclusion getRiskConclusion() { return riskConclusion; }
    public void setRiskConclusion(RiskConclusion riskConclusion) { this.riskConclusion = riskConclusion; }
    public Recommendations getRecommendations() { return recommendations; }
    public void setRecommendations(Recommendations recommendations) { this.recommendations = recommendations; }
    public DataAppendix getDataAppendix() { return dataAppendix; }
    public void setDataAppendix(DataAppendix dataAppendix) { this.dataAppendix = dataAppendix; }
    // 新增IP分析部分


    // Getters and Setters
    public IpAnalysisSection getIpAnalysis() { return ipAnalysis; }
    public void setIpAnalysis(IpAnalysisSection ipAnalysis) { this.ipAnalysis = ipAnalysis; }


}
