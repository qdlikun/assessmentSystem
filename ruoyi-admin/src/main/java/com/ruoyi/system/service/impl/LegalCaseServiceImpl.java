package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.LegalCaseMapper;
import com.ruoyi.system.domain.LegalCase;
import com.ruoyi.system.service.ILegalCaseService;

/**
 * 案件管理Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-09-22
 */
@Service
public class LegalCaseServiceImpl implements ILegalCaseService 
{
    @Autowired
    private LegalCaseMapper legalCaseMapper;

    /**
     * 查询案件管理
     * 
     * @param caseId 案件管理主键
     * @return 案件管理
     */
    @Override
    public LegalCase selectLegalCaseByCaseId(Long caseId)
    {
        return legalCaseMapper.selectLegalCaseByCaseId(caseId);
    }

    /**
     * 查询案件管理列表
     * 
     * @param legalCase 案件管理
     * @return 案件管理
     */
    @Override
    public List<LegalCase> selectLegalCaseList(LegalCase legalCase)
    {
        return legalCaseMapper.selectLegalCaseList(legalCase);
    }

    /**
     * 新增案件管理
     * 
     * @param legalCase 案件管理
     * @return 结果
     */
    @Override
    public int insertLegalCase(LegalCase legalCase)
    {
        legalCase.setCreateTime(DateUtils.getNowDate());
        return legalCaseMapper.insertLegalCase(legalCase);
    }

    /**
     * 修改案件管理
     * 
     * @param legalCase 案件管理
     * @return 结果
     */
    @Override
    public int updateLegalCase(LegalCase legalCase)
    {
        legalCase.setUpdateTime(DateUtils.getNowDate());
        return legalCaseMapper.updateLegalCase(legalCase);
    }

    /**
     * 批量删除案件管理
     * 
     * @param caseIds 需要删除的案件管理主键
     * @return 结果
     */
    @Override
    public int deleteLegalCaseByCaseIds(Long[] caseIds)
    {
        return legalCaseMapper.deleteLegalCaseByCaseIds(caseIds);
    }

    /**
     * 删除案件管理信息
     * 
     * @param caseId 案件管理主键
     * @return 结果
     */
    @Override
    public int deleteLegalCaseByCaseId(Long caseId)
    {
        return legalCaseMapper.deleteLegalCaseByCaseId(caseId);
    }
    @Override
    public int getTotalCaseCount() {
        return legalCaseMapper.getTotalCaseCount();
    }

    @Override
    public int getInProgressCount() {
        return legalCaseMapper.getInProgressCount();
    }

    @Override
    public int getCompletedCount() {
        return legalCaseMapper.getCompletedCount();
    }

    @Override
    public List<LegalCase> getRecentCases(int limit) {
        return legalCaseMapper.getRecentCases(limit);
    }
}
