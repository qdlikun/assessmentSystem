package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.MarriageInfo;
import com.ruoyi.system.mapper.MarriageInfoMapper;
import com.ruoyi.system.service.IMarriageInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 婚姻信息 服务层实现
 */
@Service
public class MarriageInfoServiceImpl implements IMarriageInfoService {

    @Autowired
    private MarriageInfoMapper marriageInfoMapper;

    @Override
    public MarriageInfo selectMarriageInfoById(Long id) {
        return marriageInfoMapper.selectMarriageInfoById(id);
    }

    @Override
    public List<MarriageInfo> selectMarriageInfoByPersonId(Long personId) {
        return marriageInfoMapper.selectMarriageInfoByPersonId(personId);
    }

    @Override
    public int insertMarriageInfo(MarriageInfo marriageInfo) {
        return marriageInfoMapper.insertMarriageInfo(marriageInfo);
    }

    @Override
    public int updateMarriageInfo(MarriageInfo marriageInfo) {
        return marriageInfoMapper.updateMarriageInfo(marriageInfo);
    }

    @Override
    public int deleteMarriageInfoByIds(Long[] ids) {
        return marriageInfoMapper.deleteMarriageInfoByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importMarriageInfo(List<MarriageInfo> marriageInfoList) {
        if (marriageInfoList == null || marriageInfoList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (MarriageInfo marriageInfo : marriageInfoList) {
            try {
                // 验证婚姻信息是否已存在
                MarriageInfo exist = marriageInfoMapper.selectMarriageInfoByCouple(
                    marriageInfo.getMaleIdCard(), marriageInfo.getFemaleIdCard());
                if (exist == null) {
                    insertMarriageInfo(marriageInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、婚姻 ").append(marriageInfo.getMaleName()).append(" & ").append(marriageInfo.getFemaleName()).append(" 导入成功");
                } else {
                    marriageInfo.setId(exist.getId());
                    updateMarriageInfo(marriageInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、婚姻 ").append(marriageInfo.getMaleName()).append(" & ").append(marriageInfo.getFemaleName()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、婚姻 " + marriageInfo.getMaleName() + " & " + marriageInfo.getFemaleName() + " 导入失败：";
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