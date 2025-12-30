package com.ruoyi.system.mapper;


import com.ruoyi.system.domain.AccommodationAnalysisResult;
import com.ruoyi.system.domain.MarriageAnalysisResult;
import com.ruoyi.system.domain.TravelAnalysisResult;
import com.ruoyi.system.domain.VehicleAnalysisResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RelationAnalysisMapper {
    // 婚姻关系分析
    List<MarriageAnalysisResult> analyzeMarriageRelations(@Param("personIds") List<Long> personIds);
    
    // 车辆共享分析
    List<VehicleAnalysisResult> analyzeVehicleRelations(@Param("personIds") List<Long> personIds);
    
    // 同住酒店分析
    List<AccommodationAnalysisResult> analyzeAccommodationRelations(@Param("personIds") List<Long> personIds);
    
    // 出国记录分析
    List<TravelAnalysisResult> analyzeTravelRelations(@Param("personIds") List<Long> personIds);
}