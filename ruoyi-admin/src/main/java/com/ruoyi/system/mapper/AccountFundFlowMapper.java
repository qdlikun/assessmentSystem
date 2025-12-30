package com.ruoyi.system.mapper;


import com.ruoyi.system.domain.FundFlow;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AccountFundFlowMapper {
    /**
     * 根据用户账户、时间范围和案件ID查询流水记录
     */
    List<FundFlow> selectByAccountAndTimeRange(
            @Param("accountNumber") String accountNumber,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("caseId") Long caseId);
}