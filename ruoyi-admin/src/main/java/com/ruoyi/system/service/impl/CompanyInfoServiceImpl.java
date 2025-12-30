package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.CompanyInfo;
import com.ruoyi.system.mapper.CompanyInfoMapper;
import com.ruoyi.system.service.ICompanyInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 机构法人信息 服务层实现
 */
@Service
public class CompanyInfoServiceImpl implements ICompanyInfoService {

    @Autowired
    private CompanyInfoMapper companyInfoMapper;

    @Override
    public CompanyInfo selectCompanyInfoById(Long id) {
        return companyInfoMapper.selectCompanyInfoById(id);
    }

    @Override
    public List<CompanyInfo> selectCompanyInfoByPersonId(Long personId) {
        return companyInfoMapper.selectCompanyInfoByPersonId(personId);
    }

    @Override
    public int insertCompanyInfo(CompanyInfo companyInfo) {
        return companyInfoMapper.insertCompanyInfo(companyInfo);
    }

    @Override
    public int updateCompanyInfo(CompanyInfo companyInfo) {
        return companyInfoMapper.updateCompanyInfo(companyInfo);
    }

    @Override
    public int deleteCompanyInfoByIds(Long[] ids) {
        return companyInfoMapper.deleteCompanyInfoByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importCompanyInfo(List<CompanyInfo> companyInfoList) {
        if (companyInfoList == null || companyInfoList.isEmpty()) {
            throw new ServiceException("导入数据为空！");
        }
        
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (CompanyInfo companyInfo : companyInfoList) {
            try {
                // 验证机构法人信息是否已存在
                CompanyInfo exist = companyInfoMapper.selectCompanyInfoByCode(companyInfo.getOrganizationCode());
                if (exist == null) {
                    insertCompanyInfo(companyInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、机构 ").append(companyInfo.getCompanyName()).append(" 导入成功");
                } else {
                    companyInfo.setId(exist.getId());
                    updateCompanyInfo(companyInfo);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、机构 ").append(companyInfo.getCompanyName()).append(" 更新成功");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、机构 " + companyInfo.getCompanyName() + " 导入失败：";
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