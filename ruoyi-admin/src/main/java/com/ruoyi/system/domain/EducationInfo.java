package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_education_info")
public class EducationInfo {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String name;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("highest_education")
    private String highestEducation;
    
    @TableField("highest_degree")
    private String highestDegree;
    
    private String gender;
    private String ethnicity;
    
    @TableField("birth_date")
    private Date birthDate;
}