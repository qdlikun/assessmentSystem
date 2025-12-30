package com.ruoyi.system.domain.vo;

import java.util.List;

/**
 * 资金分析概览视图对象
 */
public class FundAnalysisOverviewVO {
    private Integer userCount;
    private Integer accountCount;
    private String inflowTotal;
    private String outflowTotal;
    private String netInflow;
    private List<TopCounterpartyVO> topInflows;
    private List<TopCounterpartyVO> topOutflows;
    private List<LargeOutflowVO> largeOutflows;

    // getter和setter方法
    public Integer getUserCount() {
        return userCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }

    public Integer getAccountCount() {
        return accountCount;
    }

    public void setAccountCount(Integer accountCount) {
        this.accountCount = accountCount;
    }

    public String getInflowTotal() {
        return inflowTotal;
    }

    public void setInflowTotal(String inflowTotal) {
        this.inflowTotal = inflowTotal;
    }

    public String getOutflowTotal() {
        return outflowTotal;
    }

    public void setOutflowTotal(String outflowTotal) {
        this.outflowTotal = outflowTotal;
    }

    public String getNetInflow() {
        return netInflow;
    }

    public void setNetInflow(String netInflow) {
        this.netInflow = netInflow;
    }

    public List<TopCounterpartyVO> getTopInflows() {
        return topInflows;
    }

    public void setTopInflows(List<TopCounterpartyVO> topInflows) {
        this.topInflows = topInflows;
    }

    public List<TopCounterpartyVO> getTopOutflows() {
        return topOutflows;
    }

    public void setTopOutflows(List<TopCounterpartyVO> topOutflows) {
        this.topOutflows = topOutflows;
    }

    public List<LargeOutflowVO> getLargeOutflows() {
        return largeOutflows;
    }

    public void setLargeOutflows(List<LargeOutflowVO> largeOutflows) {
        this.largeOutflows = largeOutflows;
    }
}