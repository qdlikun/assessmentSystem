package com.ruoyi.system.service;

import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.domain.vo.*;

import java.util.Date;
import java.util.List;

public interface IIpAnalysisService {
    /**
     * 获取IP分析概览数据
     */
    IpOverviewVO getIpOverview(String  userId, String accountId, Date startTime, Date endTime);

    /**
     * 获取IP关联分析数据
     */
    List<IpAssociationVO> getIpAssociations(String  userId, String accountId, Date startTime, Date endTime, Integer minSharedAccounts);

    /**
     * 获取共享账户详情
     */
    List<SharedAccountDetailVO> getSharedAccountDetails(String ipAddress, Date startTime, Date endTime);

    /**
     * 获取风险IP列表
     */
    List<RiskIpVO> getRiskIps(String  userId, String accountId, Date startTime, Date endTime);

    /**
     * 获取IP分析明细数据
     */
    List<AccountLoginLog> getIpDetails(String  userId, String accountId, Date startTime, Date endTime);

    // 在IIpAnalysisService接口中添加
    List<GeoDistributionVO> getGeoDistribution(String  userId, String accountId, Date startTime, Date endTime);
}
