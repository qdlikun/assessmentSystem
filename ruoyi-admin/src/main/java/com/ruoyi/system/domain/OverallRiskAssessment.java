package com.ruoyi.system.domain;

public class OverallRiskAssessment {
    private double riskScore;
    private String riskLevel;
    private String accountType;
    private String suspectedRunScore;
    private String monitoringPriority;
    private String riskTrend;
    
    // Getters and Setters
    public double getRiskScore() { return riskScore; }
    public void setRiskScore(double riskScore) { this.riskScore = riskScore; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getSuspectedRunScore() { return suspectedRunScore; }
    public void setSuspectedRunScore(String suspectedRunScore) { this.suspectedRunScore = suspectedRunScore; }
    public String getMonitoringPriority() { return monitoringPriority; }
    public void setMonitoringPriority(String monitoringPriority) { this.monitoringPriority = monitoringPriority; }
    public String getRiskTrend() { return riskTrend; }
    public void setRiskTrend(String riskTrend) { this.riskTrend = riskTrend; }
}