package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 资金流出分析Mapper接口
 */
public interface FundOutflowAnalysisMapper {

    /**
     * 查询流出统计数据
     */
    Map<String, Object> selectOutflowStatistics(@Param("caseId") Long caseId,
                                                @Param("userIds") List<String> userIds,
                                                @Param("accountIds") List<String> accountIds,
                                                @Param("startDate") String startDate,
                                                @Param("endDate") String endDate);

    /**
     * 查询月度趋势
     */
    List<Map<String, Object>> selectMonthlyTrend(@Param("caseId") Long caseId,
                                                 @Param("userIds") List<String> userIds,
                                                 @Param("accountIds") List<String> accountIds,
                                                 @Param("startDate") String startDate,
    @Param("endDate") String endDate);

    /**
     * 查询收款方排名
     */
    List<Map<String, Object>> selectTopOutflows(@Param("caseId") Long caseId,
                                                @Param("userIds") List<String> userIds,
                                                @Param("accountIds") List<String> accountIds,
                                                @Param("startDate") String startDate,
                                                @Param("endDate") String endDate,
                                                @Param("limit") Integer limit);

    /**
     * 查询金额分布
     */
    List<Map<String, Object>> selectAmountDistribution(@Param("caseId") Long caseId,
                                                       @Param("userIds") List<String> userIds,
                                                       @Param("accountIds") List<String> accountIds,
                                                       @Param("startDate") String startDate,
                                                       @Param("endDate") String endDate);

    /**
     * 查询平台分布
     */
    List<Map<String, Object>> selectPlatformDistribution(@Param("caseId") Long caseId,
                                                         @Param("userIds") List<String> userIds,
                                                         @Param("accountIds") List<String> accountIds,
                                                         @Param("startDate") String startDate,
                                                         @Param("endDate") String endDate);

    /**
     * 查询异常流出
     */
    List<Map<String, Object>> selectAnomalyOutflows(@Param("caseId") Long caseId,
                                                    @Param("userIds") List<String> userIds,
                                                    @Param("accountIds") List<String> accountIds,
                                                    @Param("startDate")String startDate,
                                                    @Param("endDate") String endDate,
                                                    @Param("countThreshold") Integer countThreshold,
                                                    @Param("amountThreshold") Integer amountThreshold,
                                                    @Param("daysThreshold") Integer daysThreshold);

    /**
     * 查询风险等级统计
     */
    Map<String, Object> selectRiskLevelStatistics(@Param("caseId") Long caseId,
                                                  @Param("userIds") List<String> userIds,
                                                  @Param("accountIds") List<String> accountIds,
                                                  @Param("startDate") String startDate,
                                                  @Param("endDate") String endDate);

    /**
     * 查询交易时间分布
     */
    Map<String, Object> selectTransactionTimeDistribution(@Param("caseId") Long caseId,
                                                          @Param("userIds") List<String> userIds,
                                                          @Param("accountIds") List<String> accountIds,
                                                          @Param("startDate") String startDate,
                                                          @Param("endDate") String endDate);

    /**
     * 更新交易标记
     */
    void updateTransactionMark(@Param("transactionId") String transactionId,
                               @Param("markType") String markType,
                               @Param("remark") String remark);
}