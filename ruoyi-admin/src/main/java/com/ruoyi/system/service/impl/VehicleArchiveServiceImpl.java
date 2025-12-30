package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.VehicleArchive;
import com.ruoyi.system.mapper.VehicleArchiveMapper;
import com.ruoyi.system.service.IVehicleArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 全国机动车 服务层实现
 */
@Service
public class VehicleArchiveServiceImpl implements IVehicleArchiveService {

    @Autowired
    private VehicleArchiveMapper vehicleArchiveMapper;

    @Override
    public VehicleArchive selectVehicleArchiveById(Long id) {
        return vehicleArchiveMapper.selectVehicleArchiveById(id);
    }

    @Override
    public List<VehicleArchive> selectVehicleArchiveByPersonId(Long personId) {
        return vehicleArchiveMapper.selectVehicleArchiveByPersonId(personId);
    }

    @Override
    public int insertVehicleArchive(VehicleArchive vehicleArchive) {
        return vehicleArchiveMapper.insertVehicleArchive(vehicleArchive);
    }

    @Override
    public int updateVehicleArchive(VehicleArchive vehicleArchive) {
        return vehicleArchiveMapper.updateVehicleArchive(vehicleArchive);
    }

    @Override
    public int deleteVehicleArchiveByIds(Long[] ids) {
        return vehicleArchiveMapper.deleteVehicleArchiveByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importVehicleArchive(List<VehicleArchive> vehicleArchiveList) {
        if (vehicleArchiveList == null || vehicleArchiveList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (VehicleArchive vehicleArchive : vehicleArchiveList) {
            try {
                // 验证机动车信息是否已存在
                VehicleArchive exist = vehicleArchiveMapper.selectVehicleArchiveByPlate(vehicleArchive.getPlateNumber());
                if (exist == null) {
                    insertVehicleArchive(vehicleArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、机动车 ").append(vehicleArchive.getPlateNumber()).append(" 导入成功");
                } else {
                    vehicleArchive.setId(exist.getId());
                    updateVehicleArchive(vehicleArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、机动车 ").append(vehicleArchive.getPlateNumber()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、机动车 " + vehicleArchive.getPlateNumber() + " 导入失败：";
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