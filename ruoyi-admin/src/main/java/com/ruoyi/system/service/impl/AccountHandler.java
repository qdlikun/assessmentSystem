package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.Account;
import com.ruoyi.system.mapper.AccountMapper;
import com.ruoyi.system.service.DataImportHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service("accountHandler")
public class AccountHandler implements DataImportHandler<Account> {
    @Autowired
    private AccountMapper accountMapper;

    @Override
    public void setCommonFields(Account account, Long caseId, String platform, String username) {
        account.setCaseId(caseId);
        account.setPlatform(platform);
        account.setCreateBy(username);
        account.setCreateTime(new Date());

        // 账户信息特有逻辑
        account.setStatus("ACTIVE");
    }

    @Override
    public void batchInsert(List<Account> entities) {
        accountMapper.batchInsert(entities);
    }

    @Override
    public Class<Account> getEntityClass() {
        return Account.class;
    }
}