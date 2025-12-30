package com.risk.analysis.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RiskThreshold {
    private Long id;
    private String paramName;
    private Double paramValue;
    private String description;
    private Double weight;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}