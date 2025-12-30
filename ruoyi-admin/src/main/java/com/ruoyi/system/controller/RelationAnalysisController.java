package com.ruoyi.system.controller;


import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.service.IRelationAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/personrelation")
public class RelationAnalysisController extends BaseController {

    @Autowired
    private IRelationAnalysisService relationAnalysisService;

    @PostMapping("/marriage")
    public AjaxResult analyzeMarriage(@RequestBody Map<String, Object> params) {
        List<Long> personIds = (List<Long>) params.get("personIds");
        List<MarriageAnalysisResult> results = relationAnalysisService.analyzeMarriageRelations(personIds);
        return AjaxResult.success("婚姻关系分析成功", results);
    }

    @PostMapping("/vehicle")
    public AjaxResult analyzeVehicle(@RequestBody Map<String, Object> params) {
        List<Long> personIds = (List<Long>) params.get("personIds");
        List<VehicleAnalysisResult> results = relationAnalysisService.analyzeVehicleRelations(personIds);
        return AjaxResult.success("车辆共享分析成功", results);
    }

    @PostMapping("/accommodation")
    public AjaxResult analyzeAccommodation(@RequestBody Map<String, Object> params) {
        List<Long> personIds = (List<Long>) params.get("personIds");
        List<AccommodationAnalysisResult> results = relationAnalysisService.analyzeAccommodationRelations(personIds);
        return AjaxResult.success("同住酒店分析成功", results);
    }

    @PostMapping("/travel")
    public AjaxResult analyzeTravel(@RequestBody Map<String, Object> params) {
        List<Long> personIds = (List<Long>) params.get("personIds");
        List<TravelAnalysisResult> results = relationAnalysisService.analyzeTravelRelations(personIds);
        return AjaxResult.success("出国记录分析成功", results);
    }
    /**
     * 统一关联分析接口
     * 一次性返回所有类型的关联分析结果
     */
    @PostMapping("/peronrelation-analysis")
    public AjaxResult unifiedAnalysis(@RequestBody Map<String, Object> params) {
        try {
            // 解析请求参数
            List<Long> personIds = (List<Long>) params.get("personIds");
            List<String> analysisTypes = (List<String>) params.get("analysisTypes");

            // 参数校验
            if (personIds == null || personIds.size() < 2) {
                return AjaxResult.error("请至少选择两个人进行分析");
            }

            // 执行统一分析
            PersonRelationAnalysisResult result = relationAnalysisService.unifiedAnalysis(personIds, analysisTypes);

            return AjaxResult.success("关联分析完成", result);

        } catch (Exception e) {
            logger.error("统一关联分析失败", e);
            return AjaxResult.error("关联分析失败: " + e.getMessage());
        }
    }
}