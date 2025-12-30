package com.ruoyi.system.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IFundOutflowAnalysisService;

/**
 * 资金流出分析控制器
 */
@RestController
@RequestMapping("/system/fundOutflowAnalysis")
public class FundOutflowAnalysisController extends BaseController {

    @Autowired
    private IFundOutflowAnalysisService fundOutflowAnalysisService;

    /**
     * 获取资金流出分析数据
     */

    @PostMapping("/analysis")
    public AjaxResult getOutflowAnalysis(@RequestBody OutflowAnalysisRequest request) {
        try {
            Map<String, Object> result = fundOutflowAnalysisService.getOutflowAnalysis(
                    request.getCaseId(),
                    request.getUserIds(),
                    request.getAccountIds(),
                    request.getStartDate(),
                    request.getEndDate(),
                    request.getCountThreshold(),
                    request.getAmountThreshold(),
                    request.getDaysThreshold()
            );
            return AjaxResult.success("获取数据成功", result);
        } catch (Exception e) {
            logger.error("获取资金流出分析数据失败", e);
            return AjaxResult.error("获取数据失败: " + e.getMessage());
        }
    }

    public static class OutflowAnalysisRequest {
        private Long caseId;
        private List<String> userIds;
        private List<String> accountIds;
        private String startDate;
        private String endDate;
        private Integer countThreshold;
        private Integer amountThreshold;
        private Integer daysThreshold;

        // getter and setter
        public Long getCaseId() { return caseId; }
        public void setCaseId(Long caseId) { this.caseId = caseId; }
        public List<String> getUserIds() { return userIds; }
        public void setUserIds(List<String> userIds) { this.userIds = userIds; }
        public List<String> getAccountIds() { return accountIds; }
        public void setAccountIds(List<String> accountIds) { this.accountIds = accountIds; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public Integer getCountThreshold() { return countThreshold; }
        public void setCountThreshold(Integer countThreshold) { this.countThreshold = countThreshold; }
        public Integer getAmountThreshold() { return amountThreshold; }
        public void setAmountThreshold(Integer amountThreshold) { this.amountThreshold = amountThreshold; }
        public Integer getDaysThreshold() { return daysThreshold; }
        public void setDaysThreshold(Integer daysThreshold) { this.daysThreshold = daysThreshold; }
    }

    /**
     * 导出异常流出数据
     */
    @PostMapping("/export")
    public AjaxResult exportOutflowData(@RequestBody OutflowAnalysisRequest request) {
//        try {
//            String filePath = fundOutflowAnalysisService.exportOutflowData(request);
//            return AjaxResult.success("导出成功", filePath);
//        } catch (Exception e) {
//            logger.error("导出资金流出数据失败", e);
//            return AjaxResult.error("导出失败: " + e.getMessage());
//        }
        return AjaxResult.success("导出成功", "aaa");
    }

    /**
     * 标记可疑交易
     */
    @PostMapping("/markSuspicious")
    public AjaxResult markSuspiciousTransaction(@RequestBody MarkSuspiciousRequest request) {
        try {
            fundOutflowAnalysisService.markSuspiciousTransaction(
                    request.getTransactionId(),
                    request.getMarkType(),
                    request.getRemark()
            );
            return AjaxResult.success("标记成功");
        } catch (Exception e) {
            logger.error("标记可疑交易失败", e);
            return AjaxResult.error("标记失败: " + e.getMessage());
        }
    }




    /**
     * 标记可疑交易请求DTO
     */
    public static class MarkSuspiciousRequest {
        private String transactionId;
        private String markType;
        private String remark;

        // getter and setter
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getMarkType() { return markType; }
        public void setMarkType(String markType) { this.markType = markType; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }
}