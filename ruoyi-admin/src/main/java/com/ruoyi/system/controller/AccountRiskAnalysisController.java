package com.ruoyi.system.controller;



import com.ruoyi.system.domain.AccountRiskAnalysis;
import com.ruoyi.system.service.AccountRiskAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/system/accountRisk")
public class AccountRiskAnalysisController {
    @Autowired
    private AccountRiskAnalysisService accountRiskAnalysisService;



    /**
     * 分析账户风险
     * @param accountNumber 账户号码
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param caseId 案件ID（可选）
     * @return 风险分析结果
     */
    @GetMapping("/analyze")
    public AccountRiskAnalysis analyzeAccountRisk(
            @RequestParam String accountNumber,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) Long caseId) {
        
        // 设置默认时间范围（最近30天）
        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(30);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }
        
        // 设置默认案件ID
        if (caseId == null) {
            caseId = 0L; // 0表示所有案件
        }
        
        return accountRiskAnalysisService.analyzeAccountRisk(accountNumber, startTime, endTime, caseId);
    }
}