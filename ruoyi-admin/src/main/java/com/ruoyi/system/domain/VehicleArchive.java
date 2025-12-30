package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_vehicle_archive")
public class VehicleArchive {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    @TableField("plate_type")
    private String plateType;
    
    @TableField("plate_number")
    private String plateNumber;
    
    private String brand;
    private String vin;
    
    @TableField("vehicle_type")
    private String vehicleType;
    
    private String color;
    
    @TableField("issuing_authority")
    private String issuingAuthority;
    
    @TableField("first_registration_date")
    private Date firstRegistrationDate;
    
    @TableField("vehicle_status")
    private String vehicleStatus;
    
    private String owner;
    
    @TableField("document_type")
    private String documentType;
    
    @TableField("document_number")
    private String documentNumber;
    
    private String address;
    
    @TableField("temporary_residence_id")
    private String temporaryResidenceId;
    
    @TableField("temporary_address")
    private String temporaryAddress;
    
    @TableField("mortgage_status")
    private String mortgageStatus;
    
    @TableField("vehicle_file_number")
    private String vehicleFileNumber;
    
    @TableField("engine_number")
    private String engineNumber;
    
    @TableField("engine_model")
    private String engineModel;
    
    @TableField("energy_type")
    private String energyType;
    
    @TableField("engine_displacement")
    private String engineDisplacement;
    
    @TableField("engine_power")
    private String enginePower;
    
    @TableField("total_weight")
    private String totalWeight;
    
    @TableField("approved_load")
    private String approvedLoad;
    
    @TableField("approved_passengers")
    private String approvedPassengers;
    
    @TableField("approved_towing_weight")
    private String approvedTowingWeight;
    
    @TableField("manufacture_date")
    private Date manufactureDate;
    
    @TableField("license_number")
    private String licenseNumber;
    
    @TableField("update_time")
    private Date updateTime;
}