package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_person_archive")
public class PersonArchive {
    @TableId
    private Long id;
    
    private String name;
    private String gender;
    
    @TableField("id_card")
    private String idCard;
    @TableField("case_id")
    private Long caseId;
    
    private String ethnicity;
    
    @TableField("birth_date")
    private Date birthDate;
    
    @TableField("marital_status")
    private String maritalStatus;
    
    private String zodiac;
    private String constellation;
    private String alias;
    
    @TableField("former_name")
    private String formerName;
    
    private Integer height;
    
    @TableField("blood_type")
    private String bloodType;
    
    @TableField("highest_education")
    private String highestEducation;
    
    @TableField("political_status")
    private String politicalStatus;
    
    private String occupation;
    private String employer;
    
    @TableField("military_service")
    private String militaryService;
    
    @TableField("physical_description")
    private String physicalDescription;
    
    @TableField("birth_region")
    private String birthRegion;
    
    @TableField("native_place")
    private String nativePlace;
    
    @TableField("household_region")
    private String householdRegion;
    
    @TableField("household_address")
    private String householdAddress;
    
    @TableField("other_addresses")
    private String otherAddresses;
    
    @TableField("behavior_tags")
    private String behaviorTags;
    
    @TableField("created_at")
    private Date createdAt;

    @TableField("role")
    private String role ;
    @TableField("risk_level")
    private String riskLevel;
    @TableField("avatar")
    private String avatar;
}