package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.DriverArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全国驾驶人 Mapper接口
 */
public interface DriverArchiveMapper {
    /**
     * 查询驾驶人信息
     *
     * @param id 驾驶人ID
     * @return 驾驶人信息
     */
    DriverArchive selectDriverArchiveById(Long id);

    /**
     * 查询驾驶人信息列表
     *
     * @param personId 人员ID
     * @return 驾驶人信息集合
     */
    List<DriverArchive> selectDriverArchiveByPersonId(Long personId);

    /**
     * 通过驾驶证号查询驾驶人信息
     *
     * @param driverLicense 驾驶证号
     * @return 驾驶人信息
     */
    DriverArchive selectDriverArchiveByLicense(String driverLicense);

    /**
     * 新增驾驶人信息
     *
     * @param driverArchive 驾驶人信息
     * @return 结果
     */
    int insertDriverArchive(DriverArchive driverArchive);

    /**
     * 修改驾驶人信息
     *
     * @param driverArchive 驾驶人信息
     * @return 结果
     */
    int updateDriverArchive(DriverArchive driverArchive);

    /**
     * 批量删除驾驶人信息
     *
     * @param ids 需要删除的驾驶人ID数组
     * @return 结果
     */
    int deleteDriverArchiveByIds(Long[] ids);
    int insertBatch(List<DriverArchive> list);
    int deleteByPersonId(Long personId);
    List<DriverArchive> selectByPersonId(@Param("personId") Long personId);

}