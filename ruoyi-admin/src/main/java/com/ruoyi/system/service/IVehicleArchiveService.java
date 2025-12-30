package com.ruoyi.system.service;

import com.ruoyi.system.domain.VehicleArchive;
import java.util.List;

/**
 * 全国机动车 服务层
 */
public interface IVehicleArchiveService {
    /**
     * 查询机动车信息
     *
     * @param id 机动车ID
     * @return 机动车信息
     */
    VehicleArchive selectVehicleArchiveById(Long id);

    /**
     * 查询机动车信息列表
     *
     * @param personId 人员ID
     * @return 机动车信息集合
     */
    List<VehicleArchive> selectVehicleArchiveByPersonId(Long personId);

    /**
     * 新增机动车信息
     *
     * @param vehicleArchive 机动车信息
     * @return 结果
     */
    int insertVehicleArchive(VehicleArchive vehicleArchive);

    /**
     * 修改机动车信息
     *
     * @param vehicleArchive 机动车信息
     * @return 结果
     */
    int updateVehicleArchive(VehicleArchive vehicleArchive);

    /**
     * 批量删除机动车信息
     *
     * @param ids 需要删除的机动车ID
     * @return 结果
     */
    int deleteVehicleArchiveByIds(Long[] ids);

    /**
     * 导入机动车信息
     *
     * @param vehicleArchiveList 机动车信息列表
     * @return 结果
     */
    String importVehicleArchive(List<VehicleArchive> vehicleArchiveList);
}