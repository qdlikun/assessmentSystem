package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.DriverArchive;
import com.ruoyi.system.mapper.DriverArchiveMapper;
import com.ruoyi.system.service.IDriverArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 全国驾驶人 服务层实现
 */
@Service
public class DriverArchiveServiceImpl implements IDriverArchiveService {

    @Autowired
    private DriverArchiveMapper driverArchiveMapper;

    @Override
    public DriverArchive selectDriverArchiveById(Long id) {
        return driverArchiveMapper.selectDriverArchiveById(id);
    }

    @Override
    public List<DriverArchive> selectDriverArchiveByPersonId(Long personId) {
        return driverArchiveMapper.selectDriverArchiveByPersonId(personId);
    }

    @Override
    public int insertDriverArchive(DriverArchive driverArchive) {
        return driverArchiveMapper.insertDriverArchive(driverArchive);
    }

    @Override
    public int updateDriverArchive(DriverArchive driverArchive) {
        return driverArchiveMapper.updateDriverArchive(driverArchive);
    }

    @Override
    public int deleteDriverArchiveByIds(Long[] ids) {
        return driverArchiveMapper.deleteDriverArchiveByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importDriverArchive(List<DriverArchive> driverArchiveList) {
        if (driverArchiveList == null || driverArchiveList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (DriverArchive driverArchive : driverArchiveList) {
            try {
                // 验证驾驶人信息是否已存在
                DriverArchive exist = driverArchiveMapper.selectDriverArchiveByLicense(driverArchive.getIdCard());
                if (exist == null) {
                    insertDriverArchive(driverArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、驾驶人 ").append(driverArchive.getName()).append(" 导入成功");
                } else {
                    driverArchive.setId(exist.getId());
                    updateDriverArchive(driverArchive);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、驾驶人 ").append(driverArchive.getName()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、驾驶人 " + driverArchive.getName() + " 导入失败：";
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