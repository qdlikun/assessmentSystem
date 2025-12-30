package com.ruoyi.system.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AccountRiskAnalysis {
    // 基本信息
    private String accountNumber;
    private LocalDateTime analysisTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long caseId;
    private int transactionCount;
    
    // 总体评分结果
    private double accountRiskScore;
    private String accountRiskLevel;
    private String accountType;
    private boolean accountSuspectedRunScore;
    private String accountAnalysisSuggestion;
    
    // 详细特征分析
    private List<AccountFeatureAnalysis> accountFeatureAnalyses;
    
    @Data
    public static class AccountFeatureAnalysis {
        private String featureName;       // 特征名称
        private String featureDesc;      // 特征描述
        private double featureValue;     // 特征值
        private String valueUnit;        // 值单位
        private double featureRatio;     // 特征比例（百分比）
        private double featureScore;      // 特征评分（0-100）
        private double weight;            // 权重
        private String riskIndicator;    // 风险指示（高/中/低）
        private String comment;           // 特征分析评语
    }
}