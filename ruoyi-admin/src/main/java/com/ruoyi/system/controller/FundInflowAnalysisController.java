package com.ruoyi.system.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IFundInflowAnalysisService;

@RestController
@RequestMapping("/system/fundInflowAnalysis")
public class FundInflowAnalysisController extends BaseController {

    @Autowired
    private IFundInflowAnalysisService fundInflowAnalysisService;

    @PostMapping("/statistics")
    public AjaxResult getInflowStatistics(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        //BigDecimal largeAmountThreshold = new BigDecimal(params.get("largeAmountThreshold").toString());
        Map<String, Object> result = fundInflowAnalysisService.getInflowStatistics(
                caseId, userIds, accountIds, startDate, endDate);
        return AjaxResult.success(result);
    }

    @PostMapping("/topInflows")
    public AjaxResult getTopInflows(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");

        int limit=(int)params.get("limit");
        List<Map<String, Object>> result = fundInflowAnalysisService.getTopInflows(
                caseId, userIds, accountIds, startDate, endDate, limit);
        return AjaxResult.success(result);
    }

    @PostMapping("/monthlyTrend")
    public AjaxResult getMonthlyTrend(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        List<Map<String, Object>> result = fundInflowAnalysisService.getMonthlyTrend(
                caseId, userIds, accountIds, startDate, endDate);
        return AjaxResult.success(result);
    }

    @PostMapping("/amountDistribution")
    public AjaxResult getAmountDistribution(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        List<Map<String, Object>> result = fundInflowAnalysisService.getAmountDistribution(
                caseId, userIds, accountIds, startDate, endDate);
        return AjaxResult.success(result);
    }

    @PostMapping("/platformDistribution")
    public AjaxResult getPlatformDistribution(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        List<Map<String, Object>> result = fundInflowAnalysisService.getPlatformDistribution(
                caseId, userIds, accountIds, startDate, endDate);
        return AjaxResult.success(result);
    }

    @PostMapping("/anomalyInflows")
    public AjaxResult getAnomalyInflows(@RequestBody Map<String, Object> params){
        Long caseId = Long.valueOf(params.get("caseId").toString());
        List<String> userIds = (List<String>) params.get("userIds");
        List<String> accountIds = (List<String>) params.get("AccountIds");
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        Long transactionCountThreshold=Long.valueOf(params.get("transactionCountThreshold").toString()); // 交易频繁阈值
        Long totalAmountThreshold= Long.valueOf(params.get("totalAmountThreshold").toString()); // 总金额阈值
        Long denseDaysThreshold=Long.valueOf(params.get("denseDaysThreshold").toString()); // 总金额阈值
        List<Map<String, Object>> result = fundInflowAnalysisService.getAnomalyInflows(
                caseId, userIds, accountIds, startDate, endDate,transactionCountThreshold,totalAmountThreshold,denseDaysThreshold);
        return AjaxResult.success(result);
    }
}