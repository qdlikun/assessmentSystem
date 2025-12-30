package com.ruoyi.system.service.impl;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.FundOutflowAnalysisMapper;
import com.ruoyi.system.service.IFundOutflowAnalysisService;

@Service
public class FundOutflowAnalysisServiceImpl implements IFundOutflowAnalysisService {

    @Autowired
    private FundOutflowAnalysisMapper fundOutflowAnalysisMapper;

    @Override
    public Map<String, Object> getOutflowAnalysis(Long caseId, List<String> userIds, List<String> accountIds,
                                                  String startDate, String endDate, Integer countThreshold,
                                                  Integer amountThreshold, Integer daysThreshold) {

        // 设置默认阈值
        if (countThreshold == null) countThreshold = 15;
        if (amountThreshold == null) amountThreshold = 500000;
        if (daysThreshold == null) daysThreshold = 7;

        // ========== 在这里添加参数处理逻辑 ==========
        // 处理用户ID参数，移除"user_"前缀
        List<String> processedUserIds = new ArrayList<>();
        if (userIds != null) {
            for (String userId : userIds) {
                if (userId.startsWith("user_")) {
                    processedUserIds.add(userId.substring(5)); // 移除"user_"前缀
                } else {
                    processedUserIds.add(userId);
                }
            }
        }

        // 处理账号参数，移除"acc_"前缀
        List<String> processedAccountIds = new ArrayList<>();
        if (accountIds != null) {
            for (String accountId : accountIds) {
                if (accountId.startsWith("acc_")) {
                    processedAccountIds.add(accountId.substring(4)); // 移除"acc_"前缀
                } else {
                    processedAccountIds.add(accountId);
                }
            }
        }
        // ========== 参数处理结束 ==========

        Map<String, Object> result = new HashMap<>();

        try {
            // 使用处理后的参数调用Mapper方法
            Map<String, Object> stats = fundOutflowAnalysisMapper.selectOutflowStatistics(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate);
            result.put("stats", stats);

            // 其他Mapper调用也要使用处理后的参数
            List<Map<String, Object>> monthlyTrend = fundOutflowAnalysisMapper.selectMonthlyTrend(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate);
            result.put("monthlyTrend", monthlyTrend);

            // 获取收款方排名
            List<Map<String, Object>> topOutflows = fundOutflowAnalysisMapper.selectTopOutflows(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate, 10);
            result.put("topOutflows", topOutflows);

            // 获取金额分布
            List<Map<String, Object>> amountDistribution = fundOutflowAnalysisMapper.selectAmountDistribution(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate);
            result.put("amountDistribution", amountDistribution);

            // 获取平台分布
            List<Map<String, Object>> platformDistribution = fundOutflowAnalysisMapper.selectPlatformDistribution(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate);
            result.put("platformDistribution", platformDistribution);

            // 获取异常流出数据
            List<Map<String, Object>> anomalyOutflows = fundOutflowAnalysisMapper.selectAnomalyOutflows(
                    caseId, processedUserIds, processedAccountIds, startDate, endDate, countThreshold, amountThreshold, daysThreshold);
            result.put("anomalyOutflows", anomalyOutflows);

        } catch (Exception e) {
            throw new RuntimeException("查询资金流出分析数据失败", e);
        }

        return result;
    }

    @Override
    public Map<String, Object> getRiskLevelStatistics(Long caseId, List<String> userIds,
                                                      List<String> accountIds, String startDate, String endDate) {
        return fundOutflowAnalysisMapper.selectRiskLevelStatistics(
                caseId, userIds, accountIds, startDate, endDate);
    }

    @Override
    public Map<String, Object> getTransactionTimeDistribution(Long caseId, List<String> userIds,
                                                              List<String> accountIds, String startDate, String endDate) {
        return fundOutflowAnalysisMapper.selectTransactionTimeDistribution(
                caseId, userIds, accountIds, startDate, endDate);
    }

    @Override
    public String exportOutflowData(Long caseId, List<String> userIds, List<String> accountIds,
                                    String startDate, String endDate, Integer countThreshold,
                                    Integer amountThreshold, Integer daysThreshold) {
        // 实现数据导出逻辑
        // 这里可以生成Excel文件并返回文件路径
        return "/export/outflow_analysis_" + System.currentTimeMillis() + ".xlsx";
    }

    @Override
    public void markSuspiciousTransaction(String transactionId, String markType, String remark) {
        fundOutflowAnalysisMapper.updateTransactionMark(transactionId, markType, remark);
    }
}