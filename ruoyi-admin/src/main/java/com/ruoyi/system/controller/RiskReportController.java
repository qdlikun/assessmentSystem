package com.ruoyi.system.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.system.domain.AccountRiskAnalysisReport;
import com.ruoyi.system.service.RiskReportService;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

@RestController
@RequestMapping("/fund/risk-reports")
public class RiskReportController extends BaseController {

    @Autowired
    private RiskReportService riskReportService;
    @Autowired
    private Configuration freemarkerConfig;

    @PostMapping("/generate")
    public AjaxResult generateReport(
        @RequestParam String accountNumber,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
        @RequestParam(required = false) Long caseId,
        @RequestParam(required = false) String format
    ) {
        try {
            AccountRiskAnalysisReport report = riskReportService.generateRiskReport(
                accountNumber, startTime, endTime, caseId);

            return AjaxResult.success(report);
        } catch (Exception e) {
            return AjaxResult.error("生成报告失败: " + e.getMessage());
        }
    }
    @PostMapping("/generateRiskReport")

    public ResponseEntity<?> generateRiskReport(
            @RequestParam String accountNumber,
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String format
    ) {
        try {
            // 转换日期参数
            LocalDateTime startDateTime = startTime != null ?
                    LocalDateTime.parse(startTime + "T00:00:00") : null;
            LocalDateTime endDateTime = endTime != null ?
                    LocalDateTime.parse(endTime + "T23:59:59") : null;

            // 生成报告数据
            AccountRiskAnalysisReport report = riskReportService.generateRiskReport(
                    accountNumber, startDateTime, endDateTime, caseId);

            if ("pdf".equalsIgnoreCase(format)) {
                // 生成PDF
                byte[] pdfBytes = generatePdfReport(report);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", "risk-report.pdf");

                return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
            } else {
                // 生成HTML
                Template template = freemarkerConfig.getTemplate("risk-report.html.ftl");
                Map<String, Object> model = new HashMap<>();
                model.put("report", report);

                String htmlContent = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
                return ResponseEntity.ok(htmlContent);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("报告生成失败: " + e.getMessage());
        }
    }

    private byte[] generatePdfReport(AccountRiskAnalysisReport report) throws Exception {
        // 实现PDF生成逻辑
        // 可以使用iText、Flying Saucer等库
        // ...
        return null;
    }

    @GetMapping("/html")
    public AjaxResult getHtmlReport(@RequestBody AccountRiskAnalysisReport report) {
        try {
            String html = riskReportService.generateHtmlReport(report);
            return AjaxResult.success(html);
        } catch (Exception e) {
            return AjaxResult.error("生成HTML报告失败: " + e.getMessage());
        }
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> downloadPdfReport(@RequestBody AccountRiskAnalysisReport report) {
        try {
            byte[] pdfBytes = riskReportService.generatePdfReport(report);
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=risk-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
        } catch (Exception e) {
            throw new RuntimeException("生成PDF报告失败", e);
        }
    }

}