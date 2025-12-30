package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.PassportInfo;
import com.ruoyi.system.domain.TravelTrajectory;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 全部轨迹 Mapper接口
 */
public interface TravelTrajectoryMapper {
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
     * 通过唯一键查询轨迹信息
     *
     * @param personId 人员ID
     * @param recordTime 记录时间
     * @return 轨迹信息
     */
    TravelTrajectory selectTravelTrajectoryByUniqueKey(Long personId, Date recordTime);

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
     * @param ids 需要删除的轨迹ID数组
     * @return 结果
     */
    int deleteTravelTrajectoryByIds(Long[] ids);
    int insertBatch(@Param("list") List<TravelTrajectory> list);
    int deleteByPersonId(Long personId);
    List<TravelTrajectory> selectByPersonId(@org.apache.ibatis.annotations.Param("personId") Long personId);
}