package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.DriverArchive;
import com.ruoyi.system.domain.VehicleArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全国机动车 Mapper接口
 */
public interface VehicleArchiveMapper {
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
     * 通过号牌号码查询机动车信息
     *
     * @param plateNumber 号牌号码
     * @return 机动车信息
     */
    VehicleArchive selectVehicleArchiveByPlate(String plateNumber);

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
     * @param ids 需要删除的机动车ID数组
     * @return 结果
     */
    int deleteVehicleArchiveByIds(Long[] ids);
    int insertBatch(List<VehicleArchive> list);
    int deleteByPersonId(Long personId);

    List<VehicleArchive> selectByPersonId(@Param("personId") Long personId);
}