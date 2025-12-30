package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_vehicle_violation")
public class VehicleViolation {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String party;
    
    @TableField("license_number")
    private String licenseNumber;
    
    @TableField("plate_number")
    private String plateNumber;
    
    @TableField("violation_time")
    private Date violationTime;
    
    @TableField("violation_address")
    private String violationAddress;
    
    @TableField("violation_behavior")
    private String violationBehavior;
    
    @TableField("processing_time")
    private Date processingTime;
    
    @TableField("processing_authority")
    private String processingAuthority;
    
    @TableField("plate_type")
    private String plateType;
    
    @TableField("update_time")
    private Date updateTime;
}