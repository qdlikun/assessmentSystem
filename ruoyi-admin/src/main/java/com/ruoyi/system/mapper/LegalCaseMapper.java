package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.LegalCase;

/**
 * 案件管理Mapper接口
 * 
 * @author ruoyi
 * @date 2025-09-22
 */
public interface LegalCaseMapper 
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
     * 删除案件管理
     * 
     * @param caseId 案件管理主键
     * @return 结果
     */
    public int deleteLegalCaseByCaseId(Long caseId);

    /**
     * 批量删除案件管理
     * 
     * @param caseIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteLegalCaseByCaseIds(Long[] caseIds);
    int getTotalCaseCount();
    int getInProgressCount();
    int getCompletedCount();
    List<LegalCase> getRecentCases(int limit);
}
