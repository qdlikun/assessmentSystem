package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.*;

import com.ruoyi.system.mapper.RelationAnalysisMapper;
import com.ruoyi.system.service.IRelationAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class RelationAnalysisServiceImpl implements IRelationAnalysisService {
    private static final Logger log = LoggerFactory.getLogger(RelationAnalysisServiceImpl.class);
    @Autowired
    private RelationAnalysisMapper relationAnalysisMapper;

    @Override
    public List<MarriageAnalysisResult> analyzeMarriageRelations(List<Long> personIds) {
        return relationAnalysisMapper.analyzeMarriageRelations(personIds);
    }

    @Override
    public List<VehicleAnalysisResult> analyzeVehicleRelations(List<Long> personIds) {
        return relationAnalysisMapper.analyzeVehicleRelations(personIds);
    }

    @Override
    public List<AccommodationAnalysisResult> analyzeAccommodationRelations(List<Long> personIds) {
        return relationAnalysisMapper.analyzeAccommodationRelations(personIds);
    }

    @Override
    public List<TravelAnalysisResult> analyzeTravelRelations(List<Long> personIds) {
        return relationAnalysisMapper.analyzeTravelRelations(personIds);
    }
    @Override
    public PersonRelationAnalysisResult unifiedAnalysis(List<Long> personIds, List<String> analysisTypes) {
        long startTime = System.currentTimeMillis();

        PersonRelationAnalysisResult result = new PersonRelationAnalysisResult();
        PersonRelationAnalysisResult.AnalysisSummary summary = new PersonRelationAnalysisResult.AnalysisSummary();

        // 设置分析人员总数
        summary.setTotalPersonCount(personIds.size());

        // 根据请求的分析类型执行相应的分析
        if (analysisTypes == null || analysisTypes.contains("marriage")) {
            List<MarriageAnalysisResult> marriageResults = analyzeMarriageRelations(personIds);
            result.setMarriageRelations(marriageResults);
            summary.setMarriageRelationCount(marriageResults.size());
        }

        if (analysisTypes == null || analysisTypes.contains("vehicle")) {
            List<VehicleAnalysisResult> vehicleResults = analyzeVehicleRelations(personIds);
            result.setVehicleRelations(vehicleResults);
            summary.setVehicleRelationCount(vehicleResults.size());
        }

        if (analysisTypes == null || analysisTypes.contains("accommodation")) {
            List<AccommodationAnalysisResult> accommodationResults = analyzeAccommodationRelations(personIds);
            result.setAccommodationRelations(accommodationResults);
            summary.setAccommodationRelationCount(accommodationResults.size());
        }

        if (analysisTypes == null || analysisTypes.contains("travel")) {
            List<TravelAnalysisResult> travelResults = analyzeTravelRelations(personIds);
            result.setTravelRelations(travelResults);
            summary.setTravelRelationCount(travelResults.size());
        }

        // 计算分析耗时
        long endTime = System.currentTimeMillis();
        summary.setAnalysisTime(endTime - startTime);

        result.setSummary(summary);
        return result;
    }

    /**
     * 异步版本（可选，提高性能）
     */
    public PersonRelationAnalysisResult unifiedAnalysisAsync(List<Long> personIds, List<String> analysisTypes) {
        long startTime = System.currentTimeMillis();

        PersonRelationAnalysisResult result = new PersonRelationAnalysisResult();
        PersonRelationAnalysisResult.AnalysisSummary summary = new PersonRelationAnalysisResult.AnalysisSummary();
        summary.setTotalPersonCount(personIds.size());

        // 使用CompletableFuture并行执行分析任务
        CompletableFuture<List<MarriageAnalysisResult>> marriageFuture = null;
        CompletableFuture<List<VehicleAnalysisResult>> vehicleFuture = null;
        CompletableFuture<List<AccommodationAnalysisResult>> accommodationFuture = null;
        CompletableFuture<List<TravelAnalysisResult>> travelFuture = null;

        if (analysisTypes == null || analysisTypes.contains("marriage")) {
            marriageFuture = CompletableFuture.supplyAsync(() -> analyzeMarriageRelations(personIds));
        }

        if (analysisTypes == null || analysisTypes.contains("vehicle")) {
            vehicleFuture = CompletableFuture.supplyAsync(() -> analyzeVehicleRelations(personIds));
        }

        if (analysisTypes == null || analysisTypes.contains("accommodation")) {
            accommodationFuture = CompletableFuture.supplyAsync(() -> analyzeAccommodationRelations(personIds));
        }

        if (analysisTypes == null || analysisTypes.contains("travel")) {
            travelFuture = CompletableFuture.supplyAsync(() -> analyzeTravelRelations(personIds));
        }

        // 等待所有任务完成
        try {
            if (marriageFuture != null) {
                List<MarriageAnalysisResult> marriageResults = marriageFuture.get(30, TimeUnit.SECONDS);
                result.setMarriageRelations(marriageResults);
                summary.setMarriageRelationCount(marriageResults.size());
            }

            if (vehicleFuture != null) {
                List<VehicleAnalysisResult> vehicleResults = vehicleFuture.get(30, TimeUnit.SECONDS);
                result.setVehicleRelations(vehicleResults);
                summary.setVehicleRelationCount(vehicleResults.size());
            }

            if (accommodationFuture != null) {
                List<AccommodationAnalysisResult> accommodationResults = accommodationFuture.get(30, TimeUnit.SECONDS);
                result.setAccommodationRelations(accommodationResults);
                summary.setAccommodationRelationCount(accommodationResults.size());
            }

            if (travelFuture != null) {
                List<TravelAnalysisResult> travelResults = travelFuture.get(30, TimeUnit.SECONDS);
                result.setTravelRelations(travelResults);
                summary.setTravelRelationCount(travelResults.size());
            }
        } catch (Exception e) {
            log.error("异步分析执行失败", e);
            throw new RuntimeException("分析执行超时或失败", e);
        }

        long endTime = System.currentTimeMillis();
        summary.setAnalysisTime(endTime - startTime);
        result.setSummary(summary);

        return result;
    }
}
