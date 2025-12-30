package com.ruoyi.system.domain;

import java.util.Date;

public class TravelAnalysisResult {
    private String personA;
    private String personB;
    private String country;
    private Date personADepart;
    private Date personAReturn;
    private Date personBDepart;
    private Date personBReturn;
    private Date overlapStart;
    private Date overlapEnd;
    private Double overlapDays;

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

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Date getPersonADepart() {
        return personADepart;
    }

    public void setPersonADepart(Date personADepart) {
        this.personADepart = personADepart;
    }

    public Date getPersonAReturn() {
        return personAReturn;
    }

    public void setPersonAReturn(Date personAReturn) {
        this.personAReturn = personAReturn;
    }

    public Date getPersonBDepart() {
        return personBDepart;
    }

    public void setPersonBDepart(Date personBDepart) {
        this.personBDepart = personBDepart;
    }

    public Date getPersonBReturn() {
        return personBReturn;
    }

    public void setPersonBReturn(Date personBReturn) {
        this.personBReturn = personBReturn;
    }

    public Date getOverlapStart() {
        return overlapStart;
    }

    public void setOverlapStart(Date overlapStart) {
        this.overlapStart = overlapStart;
    }

    public Date getOverlapEnd() {
        return overlapEnd;
    }

    public void setOverlapEnd(Date overlapEnd) {
        this.overlapEnd = overlapEnd;
    }

    public Double getOverlapDays() {
        return overlapDays;
    }

    public void setOverlapDays(Double overlapDays) {
        this.overlapDays = overlapDays;
    }
}