package com.ruoyi.system.domain;

public class PersonRating {
    private Long personId;
    private String name;
    private String idCard;
    private String riskLevel;
    private String personTags;
    private int identityScore;
    private int behaviorScore;
    private int socialScore;
    private int trajectoryScore;
    private int economicScore;
    private double totalScore;

    // 详细指标
    private int violationCount;
    private int entryExitCount;
    private int companyCount;
    private int vehicleCount;

    public Long getPersonId() {
        return personId;
    }

    public void setPersonId(Long personId) {
        this.personId = personId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getPersonTags() {
        return personTags;
    }

    public void setPersonTags(String personTags) {
        this.personTags = personTags;
    }

    public int getIdentityScore() {
        return identityScore;
    }

    public void setIdentityScore(int identityScore) {
        this.identityScore = identityScore;
    }

    public int getBehaviorScore() {
        return behaviorScore;
    }

    public void setBehaviorScore(int behaviorScore) {
        this.behaviorScore = behaviorScore;
    }

    public int getSocialScore() {
        return socialScore;
    }

    public void setSocialScore(int socialScore) {
        this.socialScore = socialScore;
    }

    public int getTrajectoryScore() {
        return trajectoryScore;
    }

    public void setTrajectoryScore(int trajectoryScore) {
        this.trajectoryScore = trajectoryScore;
    }

    public int getEconomicScore() {
        return economicScore;
    }

    public void setEconomicScore(int economicScore) {
        this.economicScore = economicScore;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public int getViolationCount() {
        return violationCount;
    }

    public void setViolationCount(int violationCount) {
        this.violationCount = violationCount;
    }

    public int getEntryExitCount() {
        return entryExitCount;
    }

    public void setEntryExitCount(int entryExitCount) {
        this.entryExitCount = entryExitCount;
    }

    public int getCompanyCount() {
        return companyCount;
    }

    public void setCompanyCount(int companyCount) {
        this.companyCount = companyCount;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
    }
}
