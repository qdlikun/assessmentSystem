package com.ruoyi.system.domain;

public class VehicleAnalysisResult {
    private String personA;
    private String personB;
    private Integer sharedVehicleCount;
    private String sharedPlates;

    // Getters and Setters
    public String getPersonA() {
        return personA;
    }

    public void setPersonA(String personA) {
        this.personA = personA;
    }

    public String getPersonB() {
        return personB;
    }

    public void setPersonB(String personB) {
        this.personB = personB;
    }

    public Integer getSharedVehicleCount() {
        return sharedVehicleCount;
    }

    public void setSharedVehicleCount(Integer sharedVehicleCount) {
        this.sharedVehicleCount = sharedVehicleCount;
    }

    public String getSharedPlates() {
        return sharedPlates;
    }

    public void setSharedPlates(String sharedPlates) {
        this.sharedPlates = sharedPlates;
    }
}