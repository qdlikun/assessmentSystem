package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;

public interface IFundInflowAnalysisService {
    // 获取流入总额统计
    Map<String, Object> getInflowStatistics(Long caseId, List<String> userIds, List<String> accountIds, 
                                           String startDate, String endDate);
    
    // 获取流入前十名对手方
    List<Map<String, Object>> getTopInflows(Long caseId, List<String> userIds, List<String> accountIds, 
                                          String startDate, String endDate, int limit);
    
    // 获取月度流入趋势
    List<Map<String, Object>> getMonthlyTrend(Long caseId, List<String> userIds, List<String> accountIds, 
                                            String startDate, String endDate);
    
    // 获取金额分布
    List<Map<String, Object>> getAmountDistribution(Long caseId, List<String> userIds, List<String> accountIds, 
                                                   String startDate, String endDate);
    
    // 获取平台分布
    List<Map<String, Object>> getPlatformDistribution(Long caseId, List<String> userIds, List<String> accountIds, 
                                                     String startDate, String endDate);
    
    // 获取异常流入检测
    //List<Map<String, Object>> getAnomalyInflows(Long caseId, List<String> userIds, List<String> accountIds, String startDate, String endDate);

    List<Map<String, Object>> getAnomalyInflows(Long caseId, List<String> userIds, List<String> accountIds, String startDate, String endDate, Long transactionCountThreshold, Long totalAmountThreshold, Long denseDaysThreshold);
}
