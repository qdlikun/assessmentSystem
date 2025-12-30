package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_company_info")
public class CompanyInfo {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    private String name;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("company_name")
    private String companyName;
    
    @TableField("company_type")
    private String companyType;
    
    @TableField("registration_date")
    private Date registrationDate;
    
    @TableField("administrative_division")
    private String administrativeDivision;
    
    @TableField("business_scope")
    private String businessScope;
    
    @TableField("organization_code")
    private String organizationCode;
    
    @TableField("registration_date_org")
    private Date registrationDateOrg;
    
    @TableField("new_economic_sector")
    private String newEconomicSector;
    
    @TableField("common_documents")
    private String commonDocuments;
    
    @TableField("cancellation_date")
    private Date cancellationDate;
    
    @TableField("postal_code")
    private String postalCode;
    
    @TableField("company_address")
    private String companyAddress;
    
    @TableField("economic_type")
    private String economicType;
    
    @TableField("inspection_period")
    private Date inspectionPeriod;
    
    @TableField("inspection_date")
    private Date inspectionDate;
    
    @TableField("change_date")
    private Date changeDate;
}