package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.Account;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AccountMapper {
    /**
     * 批量插入账户信息
     * @param list 账户列表
     */
    void batchInsert(@Param("list") List<Account> list);
    Account findByAccountNumber(@Param("accountNumber") String accountNumber);
}