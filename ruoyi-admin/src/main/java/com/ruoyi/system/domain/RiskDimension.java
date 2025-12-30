package com.ruoyi.system.domain;

public class RiskDimension {
    private String riskFeature;
    private String featureValue;
    private int score;
    private double weight;
    private String riskLevel;
    private String analysisComment;
    
    // Getters and Setters
    public String getRiskFeature() { return riskFeature; }
    public void setRiskFeature(String riskFeature) { this.riskFeature = riskFeature; }
    public String getFeatureValue() { return featureValue; }
    public void setFeatureValue(String featureValue) { this.featureValue = featureValue; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getAnalysisComment() { return analysisComment; }
    public void setAnalysisComment(String analysisComment) { this.analysisComment = analysisComment; }
}