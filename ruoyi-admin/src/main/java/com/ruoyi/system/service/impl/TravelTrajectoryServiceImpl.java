package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.TravelTrajectory;
import com.ruoyi.system.mapper.TravelTrajectoryMapper;
import com.ruoyi.system.service.ITravelTrajectoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 全部轨迹 服务层实现
 */
@Service
public class TravelTrajectoryServiceImpl implements ITravelTrajectoryService {

    @Autowired
    private TravelTrajectoryMapper travelTrajectoryMapper;

    @Override
    public TravelTrajectory selectTravelTrajectoryById(Long id) {
        return travelTrajectoryMapper.selectTravelTrajectoryById(id);
    }

    @Override
    public List<TravelTrajectory> selectTravelTrajectoryByPersonId(Long personId) {
        return travelTrajectoryMapper.selectTravelTrajectoryByPersonId(personId);
    }

    @Override
    public int insertTravelTrajectory(TravelTrajectory travelTrajectory) {
        return travelTrajectoryMapper.insertTravelTrajectory(travelTrajectory);
    }

    @Override
    public int updateTravelTrajectory(TravelTrajectory travelTrajectory) {
        return travelTrajectoryMapper.updateTravelTrajectory(travelTrajectory);
    }

    @Override
    public int deleteTravelTrajectoryByIds(Long[] ids) {
        return travelTrajectoryMapper.deleteTravelTrajectoryByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importTravelTrajectory(List<TravelTrajectory> travelTrajectoryList) {
        if (travelTrajectoryList == null || travelTrajectoryList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (TravelTrajectory trajectory : travelTrajectoryList) {
            try {
                // 验证轨迹信息是否已存在
                TravelTrajectory exist = travelTrajectoryMapper.selectTravelTrajectoryByUniqueKey(
                    trajectory.getPersonId(), trajectory.getRecordTime());
                if (exist == null) {
                    insertTravelTrajectory(trajectory);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、轨迹 ").append(trajectory.getTitle()).append(" 导入成功");
                } else {
                    trajectory.setId(exist.getId());
                    updateTravelTrajectory(trajectory);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、轨迹 ").append(trajectory.getTitle()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、轨迹 " + trajectory.getTitle() + " 导入失败：";
                failureMsg.append(msg).append(e.getMessage());
            }
        }
        
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
            return successMsg.toString();
        }
    }
}