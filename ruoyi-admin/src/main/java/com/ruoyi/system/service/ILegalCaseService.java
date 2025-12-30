package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.LegalCase;

/**
 * 案件管理Service接口
 * 
 * @author ruoyi
 * @date 2025-09-22
 */
public interface ILegalCaseService 
{
    /**
     * 查询案件管理
     * 
     * @param caseId 案件管理主键
     * @return 案件管理
     */
    public LegalCase selectLegalCaseByCaseId(Long caseId);

    /**
     * 查询案件管理列表
     * 
     * @param legalCase 案件管理
     * @return 案件管理集合
     */
    public List<LegalCase> selectLegalCaseList(LegalCase legalCase);

    /**
     * 新增案件管理
     * 
     * @param legalCase 案件管理
     * @return 结果
     */
    public int insertLegalCase(LegalCase legalCase);

    /**
     * 修改案件管理
     * 
     * @param legalCase 案件管理
     * @return 结果
     */
    public int updateLegalCase(LegalCase legalCase);

    /**
     * 批量删除案件管理
     * 
     * @param caseIds 需要删除的案件管理主键集合
     * @return 结果
     */
    public int deleteLegalCaseByCaseIds(Long[] caseIds);

    /**
     * 删除案件管理信息
     * 
     * @param caseId 案件管理主键
     * @return 结果
     */
    public int deleteLegalCaseByCaseId(Long caseId);
    /**
     * 获取案件总数
     */
    int getTotalCaseCount();

    /**
     * 获取进行中案件数量
     */
    int getInProgressCount();

    /**
     * 获取已完成案件数量
     */
    int getCompletedCount();

    /**
     * 获取最近案件列表
     * @param limit 返回的记录数
     */
    List<LegalCase> getRecentCases(int limit);
}
