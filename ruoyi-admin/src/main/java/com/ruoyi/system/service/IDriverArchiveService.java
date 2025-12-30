package com.ruoyi.system.service;

import com.ruoyi.system.domain.DriverArchive;
import java.util.List;

/**
 * 全国驾驶人 服务层
 */
public interface IDriverArchiveService {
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
     * @param ids 需要删除的驾驶人ID
     * @return 结果
     */
    int deleteDriverArchiveByIds(Long[] ids);

    /**
     * 导入驾驶人信息
     *
     * @param driverArchiveList 驾驶人信息列表
     * @return 结果
     */
    String importDriverArchive(List<DriverArchive> driverArchiveList);
}