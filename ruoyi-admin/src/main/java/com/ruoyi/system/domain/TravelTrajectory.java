package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_travel_trajectory")
public class TravelTrajectory {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String title;
    private String content;
    
    @TableField("record_time")
    private Date recordTime;
}