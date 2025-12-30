package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_marriage_info")
public class MarriageInfo {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    @TableField("male_name")
    private String maleName;
    
    @TableField("male_id_card")
    private String maleIdCard;
    
    @TableField("female_name")
    private String femaleName;
    
    @TableField("female_id_card")
    private String femaleIdCard;
    
    @TableField("registration_type")
    private String registrationType;
    
    @TableField("registration_date")
    private Date registrationDate;
    
    @TableField("registration_unit")
    private String registrationUnit;
    
    @TableField("male_nationality")
    private String maleNationality;
    
    @TableField("male_ethnicity")
    private String maleEthnicity;
    
    @TableField("female_nationality")
    private String femaleNationality;
    
    @TableField("female_ethnicity")
    private String femaleEthnicity;
}