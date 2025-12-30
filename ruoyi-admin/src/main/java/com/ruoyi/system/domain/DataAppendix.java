package com.ruoyi.system.domain;

import java.math.BigDecimal;

public class DataAppendix {
    private BasicTransactionStats basicStats;
    private TimeDistributionStats timeStats;
    private CounterpartyAnalysisStats counterpartyStats;
    private RiskIndicatorComparison riskComparison;
    
    // Getters and Setters
    public BasicTransactionStats getBasicStats() { return basicStats; }
    public void setBasicStats(BasicTransactionStats basicStats) { this.basicStats = basicStats; }
    public TimeDistributionStats getTimeStats() { return timeStats; }
    public void setTimeStats(TimeDistributionStats timeStats) { this.timeStats = timeStats; }
    public CounterpartyAnalysisStats getCounterpartyStats() { return counterpartyStats; }
    public void setCounterpartyStats(CounterpartyAnalysisStats counterpartyStats) { this.counterpartyStats = counterpartyStats; }
    public RiskIndicatorComparison getRiskComparison() { return riskComparison; }
    public void setRiskComparison(RiskIndicatorComparison riskComparison) { this.riskComparison = riskComparison; }
    
    // 内部类
    public static class BasicTransactionStats {
        private int analysisPeriodDays;     // 分析期间天数
        private int totalTransactions;      // 总交易笔数
        private BigDecimal totalAmount;    // 总交易金额
        private double avgDailyTransactions; // 日均交易笔数
        private BigDecimal avgAmountPerTransaction; // 笔均交易金额
        
        // Getters and Setters
        public int getAnalysisPeriodDays() { return analysisPeriodDays; }
        public void setAnalysisPeriodDays(int analysisPeriodDays) { this.analysisPeriodDays = analysisPeriodDays; }
        public int getTotalTransactions() { return totalTransactions; }
        public void setTotalTransactions(int totalTransactions) { this.totalTransactions = totalTransactions; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public double getAvgDailyTransactions() { return avgDailyTransactions; }
        public void setAvgDailyTransactions(double avgDailyTransactions) { this.avgDailyTransactions = avgDailyTransactions; }
        public BigDecimal getAvgAmountPerTransaction() { return avgAmountPerTransaction; }
        public void setAvgAmountPerTransaction(BigDecimal avgAmountPerTransaction) { this.avgAmountPerTransaction = avgAmountPerTransaction; }
    }
    
    public static class TimeDistributionStats {
        private String mostActiveMonth;      // 交易最活跃月份
        private String mostActiveDate;       // 交易最活跃日期
        private int maxDailyTransactions;   // 单日最高交易笔数
        private BigDecimal maxDailyAmount; // 单日最高交易金额
        
        // Getters and Setters
        public String getMostActiveMonth() { return mostActiveMonth; }
        public void setMostActiveMonth(String mostActiveMonth) { this.mostActiveMonth = mostActiveMonth; }
        public String getMostActiveDate() { return mostActiveDate; }
        public void setMostActiveDate(String mostActiveDate) { this.mostActiveDate = mostActiveDate; }
        public int getMaxDailyTransactions() { return maxDailyTransactions; }
        public void setMaxDailyTransactions(int maxDailyTransactions) { this.maxDailyTransactions = maxDailyTransactions; }
        public BigDecimal getMaxDailyAmount() { return maxDailyAmount; }
        public void setMaxDailyAmount(BigDecimal maxDailyAmount) { this.maxDailyAmount = maxDailyAmount; }
    }
    
    public static class CounterpartyAnalysisStats {
        private int totalCounterparties;     // 总交易对手
        private int repeatedCounterparties; // 重复交易对手
        private int oneTimeCounterparties;   // 单次交易对手
        private double top10Concentration;   // 前10大对手占比
        
        // Getters and Setters
        public int getTotalCounterparties() { return totalCounterparties; }
        public void setTotalCounterparties(int totalCounterparties) { this.totalCounterparties = totalCounterparties; }
        public int getRepeatedCounterparties() { return repeatedCounterparties; }
        public void setRepeatedCounterparties(int repeatedCounterparties) { this.repeatedCounterparties = repeatedCounterparties; }
        public int getOneTimeCounterparties() { return oneTimeCounterparties; }
        public void setOneTimeCounterparties(int oneTimeCounterparties) { this.oneTimeCounterparties = oneTimeCounterparties; }
        public double getTop10Concentration() { return top10Concentration; }
        public void setTop10Concentration(double top10Concentration) { this.top10Concentration = top10Concentration; }
    }
    
    public static class RiskIndicatorComparison {
        private ComparisonData dailyTransactionsComparison; // 日均交易笔数对比
        private ComparisonData quickRatioComparison;       // 快进快出比例对比
        private ComparisonData counterpartyCountComparison; // 交易对手数量对比
        private ComparisonData nightRatioComparison;        // 夜间交易占比对比
        // 新增字段
        private ComparisonData foreignIpRatioComparison;

        public ComparisonData getForeignIpRatioComparison() {
            return foreignIpRatioComparison;
        }

        public void setForeignIpRatioComparison(ComparisonData foreignIpRatioComparison) {
            this.foreignIpRatioComparison = foreignIpRatioComparison;
        }

        public ComparisonData getCrossProvinceRatioComparison() {
            return crossProvinceRatioComparison;
        }

        public void setCrossProvinceRatioComparison(ComparisonData crossProvinceRatioComparison) {
            this.crossProvinceRatioComparison = crossProvinceRatioComparison;
        }

        private ComparisonData crossProvinceRatioComparison;
        
        // Getters and Setters
        public ComparisonData getDailyTransactionsComparison() { return dailyTransactionsComparison; }
        public void setDailyTransactionsComparison(ComparisonData dailyTransactionsComparison) { this.dailyTransactionsComparison = dailyTransactionsComparison; }
        public ComparisonData getQuickRatioComparison() { return quickRatioComparison; }
        public void setQuickRatioComparison(ComparisonData quickRatioComparison) { this.quickRatioComparison = quickRatioComparison; }
        public ComparisonData getCounterpartyCountComparison() { return counterpartyCountComparison; }
        public void setCounterpartyCountComparison(ComparisonData counterpartyCountComparison) { this.counterpartyCountComparison = counterpartyCountComparison; }
        public ComparisonData getNightRatioComparison() { return nightRatioComparison; }
        public void setNightRatioComparison(ComparisonData nightRatioComparison) { this.nightRatioComparison = nightRatioComparison; }
        
        // 内部类
        public static class ComparisonData {
            private double currentValue;      // 该账户值
            private double industryAverage;   // 行业平均值
            private double riskMultiple;      // 风险倍数
            
            public ComparisonData() {}
            
            public ComparisonData(double currentValue, double industryAverage, double riskMultiple) {
                this.currentValue = currentValue;
                this.industryAverage = industryAverage;
                this.riskMultiple = riskMultiple;
            }
            
            // Getters and Setters
            public double getCurrentValue() { return currentValue; }
            public void setCurrentValue(double currentValue) { this.currentValue = currentValue; }
            public double getIndustryAverage() { return industryAverage; }
            public void setIndustryAverage(double industryAverage) { this.industryAverage = industryAverage; }
            public double getRiskMultiple() { return riskMultiple; }
            public void setRiskMultiple(double riskMultiple) { this.riskMultiple = riskMultiple; }
        }
    }
}