package com.ruoyi.system.service;

import com.ruoyi.system.domain.TravelTrajectory;
import java.util.List;

/**
 * 全部轨迹 服务层
 */
public interface ITravelTrajectoryService {
    /**
     * 查询轨迹信息
     *
     * @param id 轨迹ID
     * @return 轨迹信息
     */
    TravelTrajectory selectTravelTrajectoryById(Long id);

    /**
     * 查询轨迹信息列表
     *
     * @param personId 人员ID
     * @return 轨迹信息集合
     */
    List<TravelTrajectory> selectTravelTrajectoryByPersonId(Long personId);

    /**
     * 新增轨迹信息
     *
     * @param travelTrajectory 轨迹信息
     * @return 结果
     */
    int insertTravelTrajectory(TravelTrajectory travelTrajectory);

    /**
     * 修改轨迹信息
     *
     * @param travelTrajectory 轨迹信息
     * @return 结果
     */
    int updateTravelTrajectory(TravelTrajectory travelTrajectory);

    /**
     * 批量删除轨迹信息
     *
     * @param ids 需要删除的轨迹ID
     * @return 结果
     */
    int deleteTravelTrajectoryByIds(Long[] ids);

    /**
     * 导入轨迹信息
     *
     * @param travelTrajectoryList 轨迹信息列表
     * @return 结果
     */
    String importTravelTrajectory(List<TravelTrajectory> travelTrajectoryList);
}