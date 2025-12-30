package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.List;

public class FundFlowAnalysis {
    private BigDecimal totalInflow;
    private BigDecimal totalOutflow;
    private BigDecimal fundPrecipitation;
    private List<MajorCounterparty> majorInflowSources;
    private List<MajorCounterparty> majorOutflowDestinations;
    private FundNetworkCharacteristics networkCharacteristics;
    
    // Getters and Setters
    public BigDecimal getTotalInflow() { return totalInflow; }
    public void setTotalInflow(BigDecimal totalInflow) { this.totalInflow = totalInflow; }
    public BigDecimal getTotalOutflow() { return totalOutflow; }
    public void setTotalOutflow(BigDecimal totalOutflow) { this.totalOutflow = totalOutflow; }
    public BigDecimal getFundPrecipitation() { return fundPrecipitation; }
    public void setFundPrecipitation(BigDecimal fundPrecipitation) { this.fundPrecipitation = fundPrecipitation; }
    public List<MajorCounterparty> getMajorInflowSources() { return majorInflowSources; }
    public void setMajorInflowSources(List<MajorCounterparty> majorInflowSources) { this.majorInflowSources = majorInflowSources; }
    public List<MajorCounterparty> getMajorOutflowDestinations() { return majorOutflowDestinations; }
    public void setMajorOutflowDestinations(List<MajorCounterparty> majorOutflowDestinations) { this.majorOutflowDestinations = majorOutflowDestinations; }
    public FundNetworkCharacteristics getNetworkCharacteristics() { return networkCharacteristics; }
    public void setNetworkCharacteristics(FundNetworkCharacteristics networkCharacteristics) { this.networkCharacteristics = networkCharacteristics; }
    
    // 内部类
    public static class MajorCounterparty {
        private String counterpartyAccount;
        private BigDecimal amount;
        private double proportion;
        
        public MajorCounterparty() {}
        
        public MajorCounterparty(String counterpartyAccount, BigDecimal amount, double proportion) {
            this.counterpartyAccount = counterpartyAccount;
            this.amount = amount;
            this.proportion = proportion;
        }
        
        // Getters and Setters
        public String getCounterpartyAccount() { return counterpartyAccount; }
        public void setCounterpartyAccount(String counterpartyAccount) { this.counterpartyAccount = counterpartyAccount; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public double getProportion() { return proportion; }
        public void setProportion(double proportion) { this.proportion = proportion; }
    }
    
    public static class FundNetworkCharacteristics {
        private String hierarchyLevel; // 层级
        private String coreNode;      // 核心节点
        private String networkScale;   // 网络规模
        
        // Getters and Setters
        public String getHierarchyLevel() { return hierarchyLevel; }
        public void setHierarchyLevel(String hierarchyLevel) { this.hierarchyLevel = hierarchyLevel; }
        public String getCoreNode() { return coreNode; }
        public void setCoreNode(String coreNode) { this.coreNode = coreNode; }
        public String getNetworkScale() { return networkScale; }
        public void setNetworkScale(String networkScale) { this.networkScale = networkScale; }
    }
}