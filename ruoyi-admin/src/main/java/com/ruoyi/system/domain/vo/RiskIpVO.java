package com.ruoyi.system.domain.vo;

public class RiskIpVO {
    // IP地址
    private String ipAddress;
    // 归属地
    private String location;

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRiskType() {
        return riskType;
    }

    public void setRiskType(String riskType) {
        this.riskType = riskType;
    }

    public String getRiskTag() {
        return riskTag;
    }

    public void setRiskTag(String riskTag) {
        this.riskTag = riskTag;
    }

    public Integer getLoginCount() {
        return loginCount;
    }

    public void setLoginCount(Integer loginCount) {
        this.loginCount = loginCount;
    }

    // 风险类型
    private String riskType;
    // 风险标签
    private String riskTag;
    // 登录次数
    private Integer loginCount;
}
