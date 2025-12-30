package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.VehicleArchive;
import com.ruoyi.system.domain.VehicleViolation;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 机动车违章 Mapper接口
 */
public interface VehicleViolationMapper {
    /**
     * 查询机动车违章信息
     *
     * @param id 违章ID
     * @return 机动车违章信息
     */
    VehicleViolation selectVehicleViolationById(Long id);

    /**
     * 查询机动车违章信息列表
     *
     * @param personId 人员ID
     * @return 机动车违章信息集合
     */
    List<VehicleViolation> selectVehicleViolationByPersonId(Long personId);

    /**
     * 通过唯一键查询机动车违章信息
     *
     * @param plateNumber 号牌号码
     * @param violationTime 违章时间
     * @return 机动车违章信息
     */
    VehicleViolation selectVehicleViolationByUniqueKey(String plateNumber, Date violationTime);

    /**
     * 新增机动车违章信息
     *
     * @param vehicleViolation 机动车违章信息
     * @return 结果
     */
    int insertVehicleViolation(VehicleViolation vehicleViolation);

    /**
     * 修改机动车违章信息
     *
     * @param vehicleViolation 机动车违章信息
     * @return 结果
     */
    int updateVehicleViolation(VehicleViolation vehicleViolation);

    /**
     * 批量删除机动车违章信息
     *
     * @param ids 需要删除的违章ID数组
     * @return 结果
     */
    int deleteVehicleViolationByIds(Long[] ids);
    int insertBatch(@Param("list") List<VehicleViolation> list);
    int deleteByPersonId(Long personId);
    List<VehicleViolation> selectByPersonId(@Param("personId") Long personId);
}