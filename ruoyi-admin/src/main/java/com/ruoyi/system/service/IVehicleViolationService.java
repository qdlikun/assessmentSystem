package com.ruoyi.system.service;

import com.ruoyi.system.domain.VehicleViolation;
import java.util.List;

/**
 * 机动车违章 服务层
 */
public interface IVehicleViolationService {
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
     * @param ids 需要删除的违章ID
     * @return 结果
     */
    int deleteVehicleViolationByIds(Long[] ids);

    /**
     * 导入机动车违章信息
     *
     * @param vehicleViolationList 机动车违章信息列表
     * @return 结果
     */
    String importVehicleViolation(List<VehicleViolation> vehicleViolationList);
}