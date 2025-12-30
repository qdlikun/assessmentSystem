package com.ruoyi.system.controller;


import com.ruoyi.system.domain.AccountRiskThreshold;
import com.ruoyi.system.mapper.AccountRiskThresholdMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/account/risk/threshold")
public class AccountRiskThresholdController {

    private final AccountRiskThresholdMapper accountRiskThresholdMapper;

    @Autowired
    public AccountRiskThresholdController(AccountRiskThresholdMapper accountRiskThresholdMapper) {
        this.accountRiskThresholdMapper = accountRiskThresholdMapper;
    }

    /**
     * 获取所有阈值配置
     */
    @GetMapping
    public List<AccountRiskThreshold> getAllAccountThresholds() {
        return accountRiskThresholdMapper.findAllAccountThresholds();
    }

    /**
     * 根据参数名获取阈值配置
     */
    @GetMapping("/{paramName}")
    public AccountRiskThreshold getAccountThreshold(@PathVariable String paramName) {
        return accountRiskThresholdMapper.findByAccountParamName(paramName);
    }

    /**
     * 更新阈值配置
     */
    @PutMapping("/{paramName}")
    public void updateAccountThreshold(
            @PathVariable String paramName,
            @RequestParam Double paramValue) {
        accountRiskThresholdMapper.updateAccountThreshold(paramName, paramValue);
    }
}