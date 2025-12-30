package com.ruoyi.system.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AccountRiskThreshold {
    private Long id;
    private String paramName;
    private Double paramValue;
    private String description;
    private Double weight;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}