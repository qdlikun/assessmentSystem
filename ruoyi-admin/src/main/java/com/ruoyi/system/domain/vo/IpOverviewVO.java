package com.ruoyi.system.domain.vo;

public class IpOverviewVO {
    // 总登录次数
    private Integer totalLogins;

    public Integer getTotalLogins() {
        return totalLogins;
    }

    public void setTotalLogins(Integer totalLogins) {
        this.totalLogins = totalLogins;
    }

    public Integer getDistinctCities() {
        return distinctCities;
    }

    public void setDistinctCities(Integer distinctCities) {
        this.distinctCities = distinctCities;
    }

    public Integer getForeignIps() {
        return foreignIps;
    }

    public void setForeignIps(Integer foreignIps) {
        this.foreignIps = foreignIps;
    }

    public Integer getCrossProvinceLogins() {
        return crossProvinceLogins;
    }

    public void setCrossProvinceLogins(Integer crossProvinceLogins) {
        this.crossProvinceLogins = crossProvinceLogins;
    }

    // 涉及城市数
    private Integer distinctCities;
    // 境外IP数
    private Integer foreignIps;
    // 跨省登录次数
    private Integer crossProvinceLogins;
}
