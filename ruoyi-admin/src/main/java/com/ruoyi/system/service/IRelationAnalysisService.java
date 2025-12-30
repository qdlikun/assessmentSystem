package com.ruoyi.system.service;

import com.ruoyi.system.domain.*;

import java.util.List;

public interface IRelationAnalysisService {
    List<MarriageAnalysisResult> analyzeMarriageRelations(List<Long> personIds);
    List<VehicleAnalysisResult> analyzeVehicleRelations(List<Long> personIds);
    List<AccommodationAnalysisResult> analyzeAccommodationRelations(List<Long> personIds);
    List<TravelAnalysisResult> analyzeTravelRelations(List<Long> personIds);
    // 新增统一分析方法
    PersonRelationAnalysisResult unifiedAnalysis(List<Long> personIds, List<String> analysisTypes);
}