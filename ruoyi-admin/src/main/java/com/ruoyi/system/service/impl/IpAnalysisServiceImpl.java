package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.domain.vo.*;
import com.ruoyi.system.mapper.AccountLoginLogMapper;
import com.ruoyi.system.service.IIpAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class IpAnalysisServiceImpl implements IIpAnalysisService {

    @Autowired
    private AccountLoginLogMapper accountLoginLogMapper;

    @Override
    public IpOverviewVO getIpOverview(String  userId, String accountId, Date startTime, Date endTime) {
        return accountLoginLogMapper.selectIpOverview(userId, accountId, startTime, endTime);
    }

    @Override
    public List<IpAssociationVO> getIpAssociations(String  userId, String accountId, Date startTime, Date endTime, Integer minSharedAccounts) {
        if (minSharedAccounts == null) {
            minSharedAccounts = 2; // 默认值
        }
        return accountLoginLogMapper.selectIpAssociations(userId, accountId, startTime, endTime, minSharedAccounts);
    }

    @Override
    public List<SharedAccountDetailVO> getSharedAccountDetails(String ipAddress, Date startTime, Date endTime) {
        return accountLoginLogMapper.selectSharedAccountDetails(ipAddress, startTime, endTime);
    }

    @Override
    public List<RiskIpVO> getRiskIps(String  userId, String accountId, Date startTime, Date endTime) {
        return accountLoginLogMapper.selectRiskIps(userId, accountId, startTime, endTime);
    }

    @Override
    public List<AccountLoginLog> getIpDetails(String  userId, String accountId, Date startTime, Date endTime) {
        return accountLoginLogMapper.selectIpDetails(userId, accountId, startTime, endTime);
    }
    @Override
    public List<GeoDistributionVO> getGeoDistribution(String  userId, String accountId, Date startTime, Date endTime) {
        return accountLoginLogMapper.selectGeoDistribution(userId, accountId, startTime, endTime);
    }
}
