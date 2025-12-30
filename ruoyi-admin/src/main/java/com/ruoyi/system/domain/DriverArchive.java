package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_driver_archive")
public class DriverArchive {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String name;
    
    @TableField("id_card")
    private String idCard;
    
    private String gender;
    
    @TableField("birth_date")
    private Date birthDate;
    
    @TableField("issuing_authority")
    private String issuingAuthority;
    
    @TableField("first_issue_date")
    private Date firstIssueDate;
    
    @TableField("permitted_vehicle_types")
    private String permittedVehicleTypes;
    
    @TableField("document_type")
    private String documentType;
    
    private String nationality;
    
    @TableField("registered_address")
    private String registeredAddress;
    
    @TableField("contact_address")
    private String contactAddress;
    
    @TableField("temporary_residence_id")
    private String temporaryResidenceId;
    
    @TableField("previous_permitted_types")
    private String previousPermittedTypes;
    
    @TableField("validity_end")
    private Date validityEnd;
    
    @TableField("validity_start")
    private Date validityStart;
    
    @TableField("license_period")
    private String licensePeriod;
    
    @TableField("license_status")
    private String licenseStatus;
    
    @TableField("demerit_date")
    private Date demeritDate;
    
    @TableField("cumulative_points")
    private Integer cumulativePoints;
    
    @TableField("update_time")
    private Date updateTime;
}