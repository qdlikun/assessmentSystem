package com.ruoyi.system.domain;

public class TransactionBehaviorAnalysis {
    private TimeDistribution timeDistribution;
    private AmountDistribution amountDistribution;
    private FrequencyAnalysis frequencyAnalysis;
    private FundStayTime fundStayTime;
    
    // Getters and Setters
    public TimeDistribution getTimeDistribution() { return timeDistribution; }
    public void setTimeDistribution(TimeDistribution timeDistribution) { this.timeDistribution = timeDistribution; }
    public AmountDistribution getAmountDistribution() { return amountDistribution; }
    public void setAmountDistribution(AmountDistribution amountDistribution) { this.amountDistribution = amountDistribution; }
    public FrequencyAnalysis getFrequencyAnalysis() { return frequencyAnalysis; }
    public void setFrequencyAnalysis(FrequencyAnalysis frequencyAnalysis) { this.frequencyAnalysis = frequencyAnalysis; }
    public FundStayTime getFundStayTime() { return fundStayTime; }
    public void setFundStayTime(FundStayTime fundStayTime) { this.fundStayTime = fundStayTime; }
    
    // 内部类
    public static class TimeDistribution {
        private double daytimeRatio; // 白天交易占比
        private double eveningRatio; // 傍晚交易占比
        private double nightRatio;   // 夜间交易占比
        
        // Getters and Setters
        public double getDaytimeRatio() { return daytimeRatio; }
        public void setDaytimeRatio(double daytimeRatio) { this.daytimeRatio = daytimeRatio; }
        public double getEveningRatio() { return eveningRatio; }
        public void setEveningRatio(double eveningRatio) { this.eveningRatio = eveningRatio; }
        public double getNightRatio() { return nightRatio; }
        public void setNightRatio(double nightRatio) { this.nightRatio = nightRatio; }
    }
    
    public static class AmountDistribution {
        private double smallAmountRatio;   // 小额交易占比
        private double mediumAmountRatio;  // 中等金额交易占比
        private double largeAmountRatio;   // 大额交易占比
        
        // Getters and Setters
        public double getSmallAmountRatio() { return smallAmountRatio; }
        public void setSmallAmountRatio(double smallAmountRatio) { this.smallAmountRatio = smallAmountRatio; }
        public double getMediumAmountRatio() { return mediumAmountRatio; }
        public void setMediumAmountRatio(double mediumAmountRatio) { this.mediumAmountRatio = mediumAmountRatio; }
        public double getLargeAmountRatio() { return largeAmountRatio; }
        public void setLargeAmountRatio(double largeAmountRatio) { this.largeAmountRatio = largeAmountRatio; }
    }
    
    public static class FrequencyAnalysis {
        private int maxDailyTransactions; // 最高单日交易笔数
        private double avgDailyTransactions; // 平均每日交易笔数
        private String activeTimePeriod;   // 交易活跃时段
        
        // Getters and Setters
        public int getMaxDailyTransactions() { return maxDailyTransactions; }
        public void setMaxDailyTransactions(int maxDailyTransactions) { this.maxDailyTransactions = maxDailyTransactions; }
        public double getAvgDailyTransactions() { return avgDailyTransactions; }
        public void setAvgDailyTransactions(double avgDailyTransactions) { this.avgDailyTransactions = avgDailyTransactions; }
        public String getActiveTimePeriod() { return activeTimePeriod; }
        public void setActiveTimePeriod(String activeTimePeriod) { this.activeTimePeriod = activeTimePeriod; }
    }
    
    public static class FundStayTime {
        private double within1Hour;    // 1小时内流出占比
        private double within24Hours;  // 1-24小时内流出占比
        private double over24Hours;    // 超过24小时占比
        
        // Getters and Setters
        public double getWithin1Hour() { return within1Hour; }
        public void setWithin1Hour(double within1Hour) { this.within1Hour = within1Hour; }
        public double getWithin24Hours() { return within24Hours; }
        public void setWithin24Hours(double within24Hours) { this.within24Hours = within24Hours; }
        public double getOver24Hours() { return over24Hours; }
        public void setOver24Hours(double over24Hours) { this.over24Hours = over24Hours; }
    }
}