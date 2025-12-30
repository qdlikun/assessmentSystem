package com.ruoyi.system.domain;

public class RiskConclusion {
    private String accountNature;         // 账户性质判定
    private String riskLevelAssessment;    // 风险等级评估
    private String keyRiskIndicators;      // 关键风险指标
    private String associatedRisks;       // 关联风险提示
    
    // Getters and Setters
    public String getAccountNature() { return accountNature; }
    public void setAccountNature(String accountNature) { this.accountNature = accountNature; }
    public String getRiskLevelAssessment() { return riskLevelAssessment; }
    public void setRiskLevelAssessment(String riskLevelAssessment) { this.riskLevelAssessment = riskLevelAssessment; }
    public String getKeyRiskIndicators() { return keyRiskIndicators; }
    public void setKeyRiskIndicators(String keyRiskIndicators) { this.keyRiskIndicators = keyRiskIndicators; }
    public String getAssociatedRisks() { return associatedRisks; }
    public void setAssociatedRisks(String associatedRisks) { this.associatedRisks = associatedRisks; }
}