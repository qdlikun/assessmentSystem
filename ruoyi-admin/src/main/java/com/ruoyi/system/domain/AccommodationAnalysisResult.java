package com.ruoyi.system.domain;

import java.util.Date;

public class AccommodationAnalysisResult {
    private String personA;
    private String personB;
    private String hotelName;
    private String roomA;
    private String roomB;
    private Date personACheckin;
    private Date personACheckout;
    private Date personBCheckin;
    private Date personBCheckout;
    private Date overlapStart;
    private Date overlapEnd;
    private Double overlapDays;
    private String sameRoom;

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

    public String getHotelName() {
        return hotelName;
    }

    public void setHotelName(String hotelName) {
        this.hotelName = hotelName;
    }

    public String getRoomA() {
        return roomA;
    }

    public void setRoomA(String roomA) {
        this.roomA = roomA;
    }

    public String getRoomB() {
        return roomB;
    }

    public void setRoomB(String roomB) {
        this.roomB = roomB;
    }

    public Date getPersonACheckin() {
        return personACheckin;
    }

    public void setPersonACheckin(Date personACheckin) {
        this.personACheckin = personACheckin;
    }

    public Date getPersonACheckout() {
        return personACheckout;
    }

    public void setPersonACheckout(Date personACheckout) {
        this.personACheckout = personACheckout;
    }

    public Date getPersonBCheckin() {
        return personBCheckin;
    }

    public void setPersonBCheckin(Date personBCheckin) {
        this.personBCheckin = personBCheckin;
    }

    public Date getPersonBCheckout() {
        return personBCheckout;
    }

    public void setPersonBCheckout(Date personBCheckout) {
        this.personBCheckout = personBCheckout;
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

    public String getSameRoom() {
        return sameRoom;
    }

    public void setSameRoom(String sameRoom) {
        this.sameRoom = sameRoom;
    }
}