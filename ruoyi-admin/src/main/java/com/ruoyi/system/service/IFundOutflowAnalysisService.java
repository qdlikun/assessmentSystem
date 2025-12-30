package com.ruoyi.system.service;

import com.ruoyi.system.controller.FundOutflowAnalysisController;

import java.util.Map;
import java.util.List;

/**
 * 资金流出分析服务接口
 */
public interface IFundOutflowAnalysisService {

    /**
     * 获取资金流出分析数据
     */
    Map<String, Object> getOutflowAnalysis(Long caseId, List<String> userIds, List<String> accountIds,
                                           String startDate, String endDate, Integer countThreshold,
                                           Integer amountThreshold, Integer daysThreshold);

    /**
     * 获取风险等级统计
     */
    Map<String, Object> getRiskLevelStatistics(Long caseId, List<String> userIds,
                                               List<String> accountIds, String startDate, String endDate);

    /**
     * 获取交易时间分布
     */
    Map<String, Object> getTransactionTimeDistribution(Long caseId, List<String> userIds,
                                                       List<String> accountIds, String startDate, String endDate);

    /**
     * 导出资金流出数据
     */
    String exportOutflowData(Long caseId, List<String> userIds, List<String> accountIds,
                             String startDate, String endDate, Integer countThreshold,
                             Integer amountThreshold, Integer daysThreshold);

    /**
     * 标记可疑交易
     */
    void markSuspiciousTransaction(String transactionId, String markType, String remark);
}