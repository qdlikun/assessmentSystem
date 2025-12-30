package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MarriageInfo;
import com.ruoyi.system.domain.VehicleArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 婚姻信息 Mapper接口
 */
public interface MarriageInfoMapper {
    /**
     * 查询婚姻信息
     *
     * @param id 婚姻信息ID
     * @return 婚姻信息
     */
    MarriageInfo selectMarriageInfoById(Long id);

    /**
     * 查询婚姻信息列表
     *
     * @param personId 人员ID
     * @return 婚姻信息集合
     */
    List<MarriageInfo> selectMarriageInfoByPersonId(Long personId);

    /**
     * 通过夫妻身份证号查询婚姻信息
     *
     * @param maleIdCard 男方身份证号
     * @param femaleIdCard 女方身份证号
     * @return 婚姻信息
     */
    MarriageInfo selectMarriageInfoByCouple(String maleIdCard, String femaleIdCard);

    /**
     * 新增婚姻信息
     *
     * @param marriageInfo 婚姻信息
     * @return 结果
     */
    int insertMarriageInfo(MarriageInfo marriageInfo);

    /**
     * 修改婚姻信息
     *
     * @param marriageInfo 婚姻信息
     *
     * @return 结果
     */
    int updateMarriageInfo(MarriageInfo marriageInfo);

    /**
     * 批量删除婚姻信息
     *
     * @param ids 需要删除的婚姻信息ID数组
     * @return 结果
     */
    int deleteMarriageInfoByIds(Long[] ids);
    int insertBatch(List<MarriageInfo> list);
    int deleteByPersonId(Long personId);
    List<MarriageInfo> selectByPersonId(@Param("personId") Long personId);
}