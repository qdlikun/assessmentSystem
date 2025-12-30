package com.ruoyi.system.service;

import com.ruoyi.system.domain.CompanyInfo;
import java.util.List;

/**
 * 机构法人信息 服务层
 */
public interface ICompanyInfoService {
    /**
     * 查询机构法人信息
     *
     * @param id 机构ID
     * @return 机构法人信息
     */
    CompanyInfo selectCompanyInfoById(Long id);

    /**
     * 查询机构法人信息列表
     *
     * @param personId 人员ID
     * @return 机构法人信息集合
     */
    List<CompanyInfo> selectCompanyInfoByPersonId(Long personId);

    /**
     * 新增机构法人信息
     *
     * @param companyInfo 机构法人信息
     * @return 结果
     */
    int insertCompanyInfo(CompanyInfo companyInfo);

    /**
     * 修改机构法人信息
     *
     * @param companyInfo 机构法人信息
     * @return 结果
     */
    int updateCompanyInfo(CompanyInfo companyInfo);

    /**
     * 批量删除机构法人信息
     *
     * @param ids 需要删除的机构ID
     * @return 结果
     */
    int deleteCompanyInfoByIds(Long[] ids);

    /**
     * 导入机构法人信息
     *
     * @param companyInfoList 机构法人信息列表
     * @return 结果
     */
    String importCompanyInfo(List<CompanyInfo> companyInfoList);
}