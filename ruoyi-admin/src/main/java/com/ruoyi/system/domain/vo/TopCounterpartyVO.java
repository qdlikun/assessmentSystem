package com.ruoyi.system.domain.vo;

import java.math.BigDecimal;

/**
 * 前十名对手方视图对象
 */
public class TopCounterpartyVO {
    private String name;
    private BigDecimal amount;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal  getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal  amount) {
        this.amount = amount;
    }
}