package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Param;

public interface GovernanceMapper {
    /**
     * 数据补全
     * @param caseId 案件ID
     * @return 影响行数
     */
    int completeData(@Param("caseId") Long caseId);
    /**
     * 支付宝用户信息拆分
     * @param caseId 案件ID
     * @return 影响行数
     */
    int splitAlipayUserInfo1(@Param("caseId") Long caseId);
    int splitAlipayUserInfo2(@Param("caseId") Long caseId);
    /**
     * 数据规范
     * @param caseId 案件ID
     * @return 影响行数
     */
    int standardizeData(@Param("caseId") Long caseId);

    /**
     * 数据去重
     * @param caseId 案件ID
     * @return 删除行数
     */
    int deduplicateData(@Param("caseId") Long caseId);

    /**
     * 异常处理
     * @param caseId 案件ID
     * @return 处理行数
     */
    int handleAnomalies(@Param("caseId") Long caseId);

    /**
     * 数据关联
     * @param caseId 案件ID
     * @return 建立关系数
     */
    int establishRelationships(@Param("caseId") Long caseId);
}