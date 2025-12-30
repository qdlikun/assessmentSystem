package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.EducationInfo;
import com.ruoyi.system.mapper.EducationInfoMapper;
import com.ruoyi.system.service.IEducationInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 最高学历学位 服务层实现
 */
@Service
public class EducationInfoServiceImpl implements IEducationInfoService {

    @Autowired
    private EducationInfoMapper educationInfoMapper;

    @Override
    public EducationInfo selectEducationInfoById(Long id) {
        return educationInfoMapper.selectEducationInfoById(id);
    }

    @Override
    public List<EducationInfo> selectEducationInfoByPersonId(Long personId) {
        return educationInfoMapper.selectEducationInfoByPersonId(personId);
    }

    @Override
    public int insertEducationInfo(EducationInfo educationInfo) {
        return educationInfoMapper.insertEducationInfo(educationInfo);
    }

    @Override
    public int updateEducationInfo(EducationInfo educationInfo) {
        return educationInfoMapper.updateEducationInfo(educationInfo);
    }

    @Override
    public int deleteEducationInfoByIds(Long[] ids) {
        return educationInfoMapper.deleteEducationInfoByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importEducationInfo(List<EducationInfo> educationInfoList) {
        if (educationInfoList == null || educationInfoList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (EducationInfo educationInfo : educationInfoList) {
            try {
                // 验证学历信息是否已存在
                EducationInfo exist = educationInfoMapper.selectEducationInfoByPerson(educationInfo.getPersonId());
                if (exist == null) {
                    insertEducationInfo(educationInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、学历 ").append(educationInfo.getName()).append(" 导入成功");
                } else {
                    educationInfo.setId(exist.getId());
                    updateEducationInfo(educationInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、学历 ").append(educationInfo.getName()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、学历 " + educationInfo.getName() + " 导入失败：";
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