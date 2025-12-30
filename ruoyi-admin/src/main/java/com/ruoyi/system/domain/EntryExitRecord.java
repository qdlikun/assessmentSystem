package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_entry_exit_record")
public class EntryExitRecord {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String name;
    
    @TableField("nationality")
    private String nationality;
    
    private String gender;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("document_type")
    private String documentType;
    
    @TableField("document_number")
    private String documentNumber;
    
    @TableField("birth_date")
    private Date birthDate;
    
    @TableField("entry_exit_time")
    private Date entryExitTime;
    
    @TableField("entry_exit_port")
    private String entryExitPort;
    
    @TableField("visa_type")
    private String visaType;
    
    @TableField("visa_number")
    private String visaNumber;
    
    @TableField("destination_country")
    private String destinationCountry;
    
    @TableField("entry_exit_type")
    private String entryExitType;
    
    @TableField("transportation_mode")
    private String transportationMode;
    
    private String vehicle;
    
    @TableField("tour_group_number")
    private String tourGroupNumber;
    
    @TableField("update_time")
    private Date updateTime;
}