package com.ruoyi.system.domain.vo;

public class IpAssociationVO {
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

    public Integer getLoginCount() {
        return loginCount;
    }

    public void setLoginCount(Integer loginCount) {
        this.loginCount = loginCount;
    }

    public Integer getSharedAccountCount() {
        return sharedAccountCount;
    }

    public void setSharedAccountCount(Integer sharedAccountCount) {
        this.sharedAccountCount = sharedAccountCount;
    }

    public String getSharedAccounts() {
        return sharedAccounts;
    }

    public void setSharedAccounts(String sharedAccounts) {
        this.sharedAccounts = sharedAccounts;
    }

    // 登录次数
    private Integer loginCount;
    // 共享账户数
    private Integer sharedAccountCount;
    // 共享账户列表（逗号分隔）
    private String sharedAccounts;
}
