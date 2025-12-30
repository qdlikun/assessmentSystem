package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("t_accommodation_record")
public class AccommodationRecord {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    @TableField("guest_name")
    private String guestName;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("document_number")
    private String documentNumber;
    
    @TableField("check_in_time")
    private Date checkInTime;
    
    @TableField("check_out_time")
    private Date checkOutTime;
    
    @TableField("hotel_name")
    private String hotelName;
    
    @TableField("room_number")
    private String roomNumber;
    
    @TableField("hotel_region")
    private String hotelRegion;
    
    @TableField("hotel_address")
    private String hotelAddress;
    
    @TableField("stay_days")
    private Integer stayDays;
    
    @TableField("room_rate")
    private BigDecimal roomRate;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;
    
    @TableField("payment_method")
    private String paymentMethod;
    
    @TableField("hotel_phone")
    private String hotelPhone;
    
    @TableField("hotel_manager")
    private String hotelManager;
    
    @TableField("registration_staff")
    private String registrationStaff;
    
    @TableField("guest_count")
    private Integer guestCount;
    
    @TableField("guest_nationality")
    private String guestNationality;
    
    @TableField("purpose_of_stay")
    private String purposeOfStay;
    
    private String remark;
    
    private String status;
    
    @TableField("created_at")
    private Date createdAt;
    
    @TableField("update_time")
    private Date updateTime;
}