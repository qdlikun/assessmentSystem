package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.CompanyInfo;
import com.ruoyi.system.domain.MarriageInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 机构法人信息 Mapper接口
 */
public interface CompanyInfoMapper {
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
     * 通过机构代码查询机构法人信息
     *
     * @param organizationCode 机构代码
     * @return 机构法人信息
     */
    CompanyInfo selectCompanyInfoByCode(String organizationCode);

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
     * @param ids 需要删除的机构ID数组
     * @return 结果
     */
    int deleteCompanyInfoByIds(Long[] ids);
    int insertBatch(List<CompanyInfo> list);
    int deleteByPersonId(Long personId);
    List<CompanyInfo> selectByPersonId(@Param("personId") Long personId);
}