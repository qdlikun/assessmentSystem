package com.ruoyi.system.service;


import com.ruoyi.system.domain.AccountRiskAnalysis;

import java.time.LocalDateTime;

public interface AccountRiskAnalysisService {
    /**
     * 分析账户风险
     * @param accountNumber 账户号码
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param caseId 案件ID
     * @return 风险分析结果
     */
    AccountRiskAnalysis analyzeAccountRisk(
            String accountNumber, 
            LocalDateTime startTime, 
            LocalDateTime endTime, 
            Long caseId);
    /**
     * 获取账户风险阈值参数
     * @param paramName 参数名称
     * @return 参数值
     */
    double getAccountThreshold(String paramName);
}
