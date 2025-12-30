
package com.ruoyi.system.mapper;

import com.ruoyi.system.controller.QueryCondition;
import com.ruoyi.system.domain.FundFlow;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface FundFlowMapper {
    /**
     * 插入单条资金流水
     *
     * @param flow 资金流水对象
     */
    int insertFundFlow(FundFlow flow);
    FundFlow selectByTransactionNo(@Param("transactionNo") String transactionNo, @Param("caseId") Long caseId);
    /**
     * 批量查询已存在的交易单号
     *
     * @param caseId 案件ID
     * @param transactionNos 交易单号集合
     * @return 已存在的交易单号集合
     */
    Set<String> selectExistingTransactionNos(
            @Param("caseId") Long caseId,
            @Param("transactionNos") Set<String> transactionNos
    );

    /**
     * 批量插入资金流水
     *
     * @param flows 资金流水列表
     */
    int batchInsert(List<FundFlow> flows);

    int countByCaseId(@Param("caseId") Long caseId);

    Set<String> selectAllTransactionNosByCaseId(@Param("caseId") Long caseId);

    //以下是资金统计的相关方法
    /**
     * 查询资金流水列表
     */
    List<FundFlow> selectFundFlowList(FundFlow fundFlow);

    /**
     * 根据条件查询资金流水
     */
    List<FundFlow> selectFundFlowsByCondition(@Param("caseId") Long caseId,
                                              @Param("userInfos") List<String> userInfos,
                                              @Param("userAccounts") List<String> userAccounts,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    /**
     * 获取用户统计信息
     */
    Map<String, Object> selectUserStatistics(@Param("caseId") Long caseId,
                                             @Param("userInfos") List<String> userInfos,
                                             @Param("userAccounts") List<String> userAccounts,
                                             @Param("startDate") String startDate,
                                             @Param("endDate") String endDate);

    /**
     * 获取资金流向统计
     */
    Map<String, Object> selectFundFlowStatistics(@Param("caseId") Long caseId,
                                                 @Param("userInfos") List<String> userInfos,
                                                 @Param("userAccounts") List<String> userAccounts,
                                                 @Param("startDate") String startDate,
                                                 @Param("endDate") String endDate);

    /**
     * 获取流入前十名对手方
     */
    List<Map<String, Object>> selectTopInflows(@Param("caseId") Long caseId,
                                               @Param("userInfos") List<String> userInfos,
                                               @Param("userAccounts") List<String> userAccounts,
                                               @Param("startDate") String startDate,
                                               @Param("endDate") String endDate,
                                               @Param("limit") int limit);

    /**
     * 获取流出前十名对手方
     */
    List<Map<String, Object>> selectTopOutflows(@Param("caseId") Long caseId,
                                                @Param("userInfos") List<String> userInfos,
                                                @Param("userAccounts") List<String> userAccounts,
                                                @Param("startDate") String startDate,
                                                @Param("endDate") String endDate,
                                                @Param("limit") int limit);

    /**
     * 获取大额流出对手统计
     */
    List<Map<String, Object>> selectLargeOutflows(@Param("caseId") Long caseId,
                                                  @Param("userInfos") List<String> userInfos,
                                                  @Param("userAccounts") List<String> userAccounts,
                                                  @Param("startDate") String startDate,
                                                  @Param("endDate") String endDate,
                                                  @Param("threshold") BigDecimal threshold);
    /**
     * 全字段查询
     */
    List<Map<String, Object>> selectFullFieldQuery(Map<String, Object> params);
    // 使用 @Param 明确参数
    List<Map<String, Object>> selectFullFieldQuery(
            @Param("caseId") Long caseId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("userIds") List<String> userIds,
            @Param("accountIds") List<String> accountIds,
            @Param("conditions") List<QueryCondition> conditions,
            @Param("sortField") String sortField,
            @Param("sortOrder") String sortOrder,
            @Param("pageNum") int pageNum,
            @Param("pageSize") int pageSize
    );

    /**
     * 获取用户选项
     */
    List<Map<String, Object>> selectUserOptions(@Param("caseId") Long caseId);

    /**
     * 获取账号选项
     */
    List<Map<String, Object>> selectAccountOptions(@Param("caseId") Long caseId);

    /**
     * 获取平台选项
     */
    List<Map<String, Object>> selectPlatformOptions(@Param("caseId") Long caseId);
    /**
     * 根据用户账户、时间范围和案件ID查询流水记录Invalid bound statement (not found): com.ruoyi.system.mapper.FundFlowMapper.selectByUserAccountAndTimeRange
     */
    List<FundFlow> selectByUserAccountAndTimeRange(
            @Param("userAccount") String userAccount,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("caseId") Long caseId);

}