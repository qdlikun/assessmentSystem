package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.VehicleViolation;
import com.ruoyi.system.mapper.VehicleViolationMapper;
import com.ruoyi.system.service.IVehicleViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 机动车违章 服务层实现
 */
@Service
public class VehicleViolationServiceImpl implements IVehicleViolationService {

    @Autowired
    private VehicleViolationMapper vehicleViolationMapper;

    @Override
    public VehicleViolation selectVehicleViolationById(Long id) {
        return vehicleViolationMapper.selectVehicleViolationById(id);
    }

    @Override
    public List<VehicleViolation> selectVehicleViolationByPersonId(Long personId) {
        return vehicleViolationMapper.selectVehicleViolationByPersonId(personId);
    }

    @Override
    public int insertVehicleViolation(VehicleViolation vehicleViolation) {
        return vehicleViolationMapper.insertVehicleViolation(vehicleViolation);
    }

    @Override
    public int updateVehicleViolation(VehicleViolation vehicleViolation) {
        return vehicleViolationMapper.updateVehicleViolation(vehicleViolation);
    }

    @Override
    public int deleteVehicleViolationByIds(Long[] ids) {
        return vehicleViolationMapper.deleteVehicleViolationByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importVehicleViolation(List<VehicleViolation> vehicleViolationList) {
        if (vehicleViolationList == null || vehicleViolationList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (VehicleViolation violation : vehicleViolationList) {
            try {
                // 验证违章信息是否已存在
                VehicleViolation exist = vehicleViolationMapper.selectVehicleViolationByUniqueKey(
                    violation.getPlateNumber(), violation.getViolationTime());
                if (exist == null) {
                    insertVehicleViolation(violation);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、违章 ").append(violation.getPlateNumber()).append(" 导入成功");
                } else {
                    violation.setId(exist.getId());
                    updateVehicleViolation(violation);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、违章 ").append(violation.getPlateNumber()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、违章 " + violation.getPlateNumber() + " 导入失败：";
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