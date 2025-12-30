package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_person_phones")
public class PersonPhones {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    @TableField("phone_number")
    private String phoneNumber;
    
    private String context;
}