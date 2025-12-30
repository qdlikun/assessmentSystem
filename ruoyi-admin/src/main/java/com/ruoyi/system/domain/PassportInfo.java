package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_passport_info")
public class PassportInfo {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String name;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("document_type")
    private String documentType;
    
    @TableField("document_number")
    private String documentNumber;
    
    @TableField("issue_date")
    private Date issueDate;
    
    @TableField("expiry_date")
    private Date expiryDate;
    
    private String destination;
    
    @TableField("issuing_authority")
    private String issuingAuthority;
    
    private String gender;
    private String ethnicity;
    
    @TableField("birth_date")
    private Date birthDate;
    
    @TableField("birth_place")
    private String birthPlace;
    
    @TableField("household_location")
    private String householdLocation;
    
    @TableField("police_station")
    private String policeStation;
    
    @TableField("exit_reason")
    private String exitReason;
    
    @TableField("entry_time")
    private Date entryTime;
    
    @TableField("update_time")
    private Date updateTime;
}