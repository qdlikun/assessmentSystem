package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.PassportInfo;
import com.ruoyi.system.mapper.PassportInfoMapper;
import com.ruoyi.system.service.IPassportInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 出入境证件 服务层实现
 */
@Service
public class PassportInfoServiceImpl implements IPassportInfoService {

    @Autowired
    private PassportInfoMapper passportInfoMapper;

    @Override
    public PassportInfo selectPassportInfoById(Long id) {
        return passportInfoMapper.selectPassportInfoById(id);
    }

    @Override
    public List<PassportInfo> selectPassportInfoByPersonId(Long personId) {
        return passportInfoMapper.selectPassportInfoByPersonId(personId);
    }

    @Override
    public int insertPassportInfo(PassportInfo passportInfo) {
        return passportInfoMapper.insertPassportInfo(passportInfo);
    }

    @Override
    public int updatePassportInfo(PassportInfo passportInfo) {
        return passportInfoMapper.updatePassportInfo(passportInfo);
    }

    @Override
    public int deletePassportInfoByIds(Long[] ids) {
        return passportInfoMapper.deletePassportInfoByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importPassportInfo(List<PassportInfo> passportInfoList) {
        if (passportInfoList == null || passportInfoList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (PassportInfo passportInfo : passportInfoList) {
            try {
                // 验证出入境证件信息是否已存在
                PassportInfo exist = passportInfoMapper.selectPassportInfoByNumber(passportInfo.getDocumentNumber());
                if (exist == null) {
                    insertPassportInfo(passportInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、证件 ").append(passportInfo.getDocumentNumber()).append(" 导入成功");
                } else {
                    passportInfo.setId(exist.getId());
                    updatePassportInfo(passportInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、证件 ").append(passportInfo.getDocumentNumber()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、证件 " + passportInfo.getDocumentNumber() + " 导入失败：";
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