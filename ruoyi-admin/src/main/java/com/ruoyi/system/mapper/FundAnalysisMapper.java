package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface FundAnalysisMapper {

    /**
     * 执行图片中的SQL查询
     * SELECT COALESCE(NULLIF(TRIM(user_info), ''), '未知用户') AS user_name, user_account
     * FROM t_fund_flow
     * WHERE user_info IS NOT NULL AND user_info != ''
     * GROUP BY user_info, user_account
     * ORDER BY user_info, user_account
     */
    List<Map<String, Object>> selectUserAccountData(@Param("caseId") String caseId);
}