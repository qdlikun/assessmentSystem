package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.EducationInfo;
import com.ruoyi.system.domain.MarriageInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 最高学历学位 Mapper接口
 */
public interface EducationInfoMapper {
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
     * 通过人员ID查询最高学历学位信息
     *
     * @param personId 人员ID
     * @return 最高学历学位信息
     */
    EducationInfo selectEducationInfoByPerson(Long personId);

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
     * @param ids 需要删除的学历ID数组
     * @return 结果
     */
    int deleteEducationInfoByIds(Long[] ids);
    int insertBatch(@Param("list") List<EducationInfo> list);
    int deleteByPersonId(Long personId);
    List<EducationInfo> selectByPersonId(@Param("personId") Long personId);
}