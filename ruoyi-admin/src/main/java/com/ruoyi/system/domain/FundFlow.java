package com.ruoyi.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;

public class FundFlow {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 案件ID */
    @Excel(name = "案件ID")
    private Long caseId;

    /** 平台类型（ALIPAY, WECHAT, BANK） */
    @Excel(name = "平台类型")
    private String platform;

    /** 交易号 */
    @Excel(name = "交易号")
    private String transactionNo;

    /** 商户订单号 */
    @Excel(name = "商户订单号")
    private String merchantOrderNo;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 交易时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "交易时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    /** 修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyTime;

    /** 交易来源 */
    @Excel(name = "交易来源")
    private String source;

    /** 交易类型 */
    @Excel(name = "交易类型")
    private String type;

    /** 用户信息 */
    @Excel(name = "用户信息")
    private String userInfo;

    /** 用户账户 */
    @Excel(name = "用户账户")
    private String userAccount;

    /** 用户所属行 */
    @Excel(name = "用户所属行")
    private String userBank;

    /** 交易对方信息 */
    @Excel(name = "交易对方信息")
    private String counterpartyInfo;

    /** 交易对方账户 */
    @Excel(name = "交易对方账户")
    private String counterpartyAccount;

    /** 交易对方所属行 */
    @Excel(name = "交易对方所属行")
    private String counterpartyBank;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 金额 */
    @Excel(name = "金额")
    private BigDecimal amount;

    /** 方向（IN收入, OUT支出） */
    @Excel(name = "方向")
    private String direction;

    /** 交易状态 */
    @Excel(name = "交易状态")
    private String status;

    /** 支付方式 */
    @Excel(name = "支付方式")
    private String paymentMethod;

    /** 结算单号 */
    @Excel(name = "结算单号")
    private String settlementNo;

    /** 消费名称 */
    @Excel(name = "消费名称")
    private String consumptionName;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 参考数据 */
    @Excel(name = "参考数据")
    private String referenceData;

    private String createBy;



    public String getConsumptionName() {
        return consumptionName;
    }

    public void setConsumptionName(String consumptionName) {
        this.consumptionName = consumptionName;
    }



    public String getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(String userAccount) {
        this.userAccount = userAccount;
    }

    public String getUserBank() {
        return userBank;
    }

    public void setUserBank(String userBank) {
        this.userBank = userBank;
    }

    public String getCounterpartyAccount() {
        return counterpartyAccount;
    }

    public void setCounterpartyAccount(String counterpartyAccount) {
        this.counterpartyAccount = counterpartyAccount;
    }

    public String getCounterpartyBank() {
        return counterpartyBank;
    }

    public void setCounterpartyBank(String counterpartyBank) {
        this.counterpartyBank = counterpartyBank;
    }

    ;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getTransactionNo() {
        return transactionNo;
    }

    public void setTransactionNo(String transactionNo) {
        this.transactionNo = transactionNo;
    }

    public String getMerchantOrderNo() {
        return merchantOrderNo;
    }

    public void setMerchantOrderNo(String merchantOrderNo) {
        this.merchantOrderNo = merchantOrderNo;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(Date paymentTime) {
        this.paymentTime = paymentTime;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo;
    }

    public String getCounterpartyInfo() {
        return counterpartyInfo;
    }

    public void setCounterpartyInfo(String counterpartyInfo) {
        this.counterpartyInfo = counterpartyInfo;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getSettlementNo() {
        return settlementNo;
    }

    public void setSettlementNo(String settlementNo) {
        this.settlementNo = settlementNo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getReferenceData() {
        return referenceData;
    }

    public void setReferenceData(String referenceData) {
        this.referenceData = referenceData;
    }
    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }
    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("caseId", getCaseId())
                .append("platform", getPlatform())
                .append("transactionNo", getTransactionNo())
                .append("merchantOrderNo", getMerchantOrderNo())
                .append("createTime", getCreateTime())
                .append("paymentTime", getPaymentTime())
                .append("modifyTime", getModifyTime())
                .append("source", getSource())
                .append("type", getType())
                .append("userInfo", getUserInfo())
                .append("userAccount", getUserAccount())
                .append("userBank", getUserBank())
                .append("counterpartyInfo", getCounterpartyInfo())
                .append("counterpartyAccount", getCounterpartyAccount())
                .append("counterpartyBank", getCounterpartyBank())
                .append("productName", getProductName())
                .append("amount", getAmount())
                .append("direction", getDirection())
                .append("status", getStatus())
                .append("paymentMethod", getPaymentMethod())
                .append("settlementNo", getSettlementNo())
                .append("consumptionName", getConsumptionName())
                .append("remark", getRemark())
                .append("referenceData", getReferenceData())
                .toString();
    }
}