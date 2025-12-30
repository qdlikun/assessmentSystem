package com.ruoyi.system.mapper;


import com.ruoyi.system.domain.AccountRiskThreshold;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AccountRiskThresholdMapper {
    /**
     * 查询所有风险阈值配置
     */
    List<AccountRiskThreshold> findAllAccountThresholds();
    
    /**
     * 根据参数名查询配置
     */
    AccountRiskThreshold findByAccountParamName(@Param("paramName") String paramName);
    
    /**
     * 更新阈值配置
     */
    int updateAccountThreshold(@Param("paramName") String paramName, @Param("paramValue") Double paramValue);
}