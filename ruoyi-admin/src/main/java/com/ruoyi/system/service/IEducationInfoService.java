package com.ruoyi.system.service;

import com.ruoyi.system.domain.EducationInfo;
import java.util.List;

/**
 * 最高学历学位 服务层
 */
public interface IEducationInfoService {
    /**
     * 查询最高学历学位信息
     *
     * @param id 学历ID
     * @return 最高学历学位信息
     */
    EducationInfo selectEducationInfoById(Long id);

    /**
     * 查询最高学历学位信息列表
     *
     * @param personId 人员ID
     * @return 最高学历学位信息集合
     */
    List<EducationInfo> selectEducationInfoByPersonId(Long personId);

    /**
     * 新增最高学历学位信息
     *
     * @param educationInfo 最高学历学位信息
     * @return 结果
     */
    int insertEducationInfo(EducationInfo educationInfo);

    /**
     * 修改最高学历学位信息
     *
     * @param educationInfo 最高学历学位信息
     * @return 结果
     */
    int updateEducationInfo(EducationInfo educationInfo);

    /**
     * 批量删除最高学历学位信息
     *
     * @param ids 需要删除的学历ID
     * @return 结果
     */
    int deleteEducationInfoByIds(Long[] ids);

    /**
     * 导入最高学历学位信息
     *
     * @param educationInfoList 最高学历学位信息列表
     * @return 结果
     */
    String importEducationInfo(List<EducationInfo> educationInfoList);
}