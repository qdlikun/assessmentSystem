package com.ruoyi.system.service;

import com.ruoyi.system.domain.AccountRiskAnalysisReport;
import java.time.LocalDateTime;

/**
 * 账户风险分析报告服务接口
 */
public interface RiskReportService {

    /**
     * 生成账户风险分析报告
     * 
     * @param accountNumber 账户号码
     * @param startTime 分析开始时间
     * @param endTime 分析结束时间
     * @param caseId 相关案件ID
     * @return 完整的风险分析报告
     */
    AccountRiskAnalysisReport generateRiskReport(
        String accountNumber,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Long caseId
    );

    String generateHtmlReport(AccountRiskAnalysisReport report);

    byte[] generatePdfReport(AccountRiskAnalysisReport report);
}