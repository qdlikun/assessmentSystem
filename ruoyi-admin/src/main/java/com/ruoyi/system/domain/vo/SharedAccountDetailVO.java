package com.ruoyi.system.domain.vo;

import java.util.Date;

public class SharedAccountDetailVO {
    // 共享账户
    private String userAccount;
    // 账户类型
    private String accountType;
    // 登录次数
    private Integer loginCount;

    public String getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(String userAccount) {
        this.userAccount = userAccount;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Integer getLoginCount() {
        return loginCount;
    }

    public void setLoginCount(Integer loginCount) {
        this.loginCount = loginCount;
    }

    public Date getFirstLoginTime() {
        return firstLoginTime;
    }

    public void setFirstLoginTime(Date firstLoginTime) {
        this.firstLoginTime = firstLoginTime;
    }

    // 首次登录时间
    private Date firstLoginTime;
}
