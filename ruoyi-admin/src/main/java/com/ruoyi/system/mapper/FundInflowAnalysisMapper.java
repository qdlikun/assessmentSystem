package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.FundInflowAnalysis;

public interface FundInflowAnalysisMapper {
    // 获取流入总额统计
    Map<String, Object> selectInflowStatistics(@Param("caseId") Long caseId, 
                                             @Param("userIds") List<String> userIds,
                                             @Param("accountIds") List<String> accountIds,
                                             @Param("startDate") String startDate,
                                             @Param("endDate") String endDate);
    
    // 获取流入前十名对手方
    List<Map<String, Object>> selectTopInflows(@Param("caseId") Long caseId, 
                                             @Param("userIds") List<String> userIds,
                                             @Param("accountIds") List<String> accountIds,
                                             @Param("startDate") String startDate,
                                             @Param("endDate") String endDate,
                                             @Param("limit") int limit);
    
    // 获取月度流入趋势
    List<Map<String, Object>> selectMonthlyTrend(@Param("caseId") Long caseId, 
                                               @Param("userIds") List<String> userIds,
                                               @Param("accountIds") List<String> accountIds,
                                               @Param("startDate") String startDate,
                                               @Param("endDate") String endDate);
    
    // 获取金额分布
    List<Map<String, Object>> selectAmountDistribution(@Param("caseId") Long caseId, 
                                                    @Param("userIds") List<String> userIds,
                                                    @Param("accountIds") List<String> accountIds,
                                                    @Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);
    
    // 获取平台分布
    List<Map<String, Object>> selectPlatformDistribution(@Param("caseId") Long caseId, 
                                                       @Param("userIds") List<String> userIds,
                                                       @Param("accountIds") List<String> accountIds,
                                                       @Param("startDate") String startDate,
                                                       @Param("endDate") String endDate);
    
    // 获取异常流入检测
    List<Map<String, Object>> selectAnomalyInflows(@Param("caseId") Long caseId, 
                                                 @Param("userIds") List<String> userIds,
                                                 @Param("accountIds") List<String> accountIds,
                                                 @Param("startDate") String startDate,
                                                 @Param("endDate") String endDate,
                                                   @Param("transactionCountThreshold")  Long transactionCountThreshold,@Param("totalAmountThreshold") Long totalAmountThreshold, @Param("denseDaysThreshold") Long denseDaysThreshold
    );
}
