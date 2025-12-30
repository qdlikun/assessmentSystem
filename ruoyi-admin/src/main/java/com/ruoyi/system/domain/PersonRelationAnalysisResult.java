package com.ruoyi.system.domain;



import java.util.List;

public class PersonRelationAnalysisResult {
    private List<MarriageAnalysisResult> marriageRelations;
    private List<VehicleAnalysisResult> vehicleRelations;
    private List<AccommodationAnalysisResult> accommodationRelations;
    private List<TravelAnalysisResult> travelRelations;
    private AnalysisSummary summary;

    // 分析摘要信息
    public static class AnalysisSummary {
        private Integer totalPersonCount;
        private Integer marriageRelationCount;
        private Integer vehicleRelationCount;
        private Integer accommodationRelationCount;
        private Integer travelRelationCount;
        private Long analysisTime;

        // getters and setters
        public Integer getTotalPersonCount() {
            return totalPersonCount;
        }

        public void setTotalPersonCount(Integer totalPersonCount) {
            this.totalPersonCount = totalPersonCount;
        }

        public Integer getMarriageRelationCount() {
            return marriageRelationCount;
        }

        public void setMarriageRelationCount(Integer marriageRelationCount) {
            this.marriageRelationCount = marriageRelationCount;
        }

        public Integer getVehicleRelationCount() {
            return vehicleRelationCount;
        }

        public void setVehicleRelationCount(Integer vehicleRelationCount) {
            this.vehicleRelationCount = vehicleRelationCount;
        }

        public Integer getAccommodationRelationCount() {
            return accommodationRelationCount;
        }

        public void setAccommodationRelationCount(Integer accommodationRelationCount) {
            this.accommodationRelationCount = accommodationRelationCount;
        }

        public Integer getTravelRelationCount() {
            return travelRelationCount;
        }

        public void setTravelRelationCount(Integer travelRelationCount) {
            this.travelRelationCount = travelRelationCount;
        }

        public Long getAnalysisTime() {
            return analysisTime;
        }

        public void setAnalysisTime(Long analysisTime) {
            this.analysisTime = analysisTime;
        }
    }

    // getters and setters
    public List<MarriageAnalysisResult> getMarriageRelations() {
        return marriageRelations;
    }

    public void setMarriageRelations(List<MarriageAnalysisResult> marriageRelations) {
        this.marriageRelations = marriageRelations;
    }

    public List<VehicleAnalysisResult> getVehicleRelations() {
        return vehicleRelations;
    }

    public void setVehicleRelations(List<VehicleAnalysisResult> vehicleRelations) {
        this.vehicleRelations = vehicleRelations;
    }

    public List<AccommodationAnalysisResult> getAccommodationRelations() {
        return accommodationRelations;
    }

    public void setAccommodationRelations(List<AccommodationAnalysisResult> accommodationRelations) {
        this.accommodationRelations = accommodationRelations;
    }

    public List<TravelAnalysisResult> getTravelRelations() {
        return travelRelations;
    }

    public void setTravelRelations(List<TravelAnalysisResult> travelRelations) {
        this.travelRelations = travelRelations;
    }

    public AnalysisSummary getSummary() {
        return summary;
    }

    public void setSummary(AnalysisSummary summary) {
        this.summary = summary;
    }
}