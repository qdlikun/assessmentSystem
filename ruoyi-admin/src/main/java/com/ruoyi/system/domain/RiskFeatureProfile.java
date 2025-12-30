package com.ruoyi.system.domain;

import java.util.List;

public class RiskFeatureProfile {
    private String transactionFrequency;
    private String timeDistribution;
    private String fundTurnover;
    private String transactionNetwork;
    private String amountCharacteristics;
    private String behaviorPattern;
    private List<String> riskTags;
    
    // Getters and Setters
    public String getTransactionFrequency() { return transactionFrequency; }
    public void setTransactionFrequency(String transactionFrequency) { this.transactionFrequency = transactionFrequency; }
    public String getTimeDistribution() { return timeDistribution; }
    public void setTimeDistribution(String timeDistribution) { this.timeDistribution = timeDistribution; }
    public String getFundTurnover() { return fundTurnover; }
    public void setFundTurnover(String fundTurnover) { this.fundTurnover = fundTurnover; }
    public String getTransactionNetwork() { return transactionNetwork; }
    public void setTransactionNetwork(String transactionNetwork) { this.transactionNetwork = transactionNetwork; }
    public String getAmountCharacteristics() { return amountCharacteristics; }
    public void setAmountCharacteristics(String amountCharacteristics) { this.amountCharacteristics = amountCharacteristics; }
    public String getBehaviorPattern() { return behaviorPattern; }
    public void setBehaviorPattern(String behaviorPattern) { this.behaviorPattern = behaviorPattern; }
    public List<String> getRiskTags() { return riskTags; }
    public void setRiskTags(List<String> riskTags) { this.riskTags = riskTags; }
}