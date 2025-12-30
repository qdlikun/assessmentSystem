package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.Account;
import com.ruoyi.system.domain.Transaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Mapper
public interface TransactionMapper {
    List<Transaction> findByAccountAndPeriod(
        @Param("accountNumber") String accountNumber,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("caseId") Long caseId
    );
}

