package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.domain.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface AccountLoginLogMapper {
    /**
     * 批量插入登录记录
     * @param logs 登录记录列表
     */
    void batchInsert(List<AccountLoginLog> logs);
    List<String> selectDistinctUnprocessedIps();

    // 根据IP地址批量更新地理位置信息
    int batchUpdateGeoInfoByIp(
            @Param("ipAddress") String ipAddress,
            @Param("country") String country,
            @Param("province") String province,
            @Param("city") String city,
            @Param("isp") String isp
    );
    // 批量更新地理信息
    int batchUpdateGeoInfo(List<AccountLoginLog> logs);
    // 获取未处理的唯一IP及其记录数
    List<Map<String, Object>> selectDistinctUnprocessedIpsWithCount();

    // 按IP更新所有相关记录
    //int updateGeoInfoByIp(String ipAddress, String country, String province, String city, String isp);
    /**
     * 获取IP分析概览数据
     */
    IpOverviewVO selectIpOverview(@Param("userId") String  userId,
                                  @Param("accountId") String accountId,
                                  @Param("startTime") Date startTime,
                                  @Param("endTime") Date endTime);

    /**
     * 获取IP关联分析数据
     */
    List<IpAssociationVO> selectIpAssociations(@Param("userId") String  userId,
                                               @Param("accountId") String accountId,
                                               @Param("startTime") Date startTime,
                                               @Param("endTime") Date endTime,
                                               @Param("minSharedAccounts") Integer minSharedAccounts);

    /**
     * 获取共享账户详情
     */
    List<SharedAccountDetailVO> selectSharedAccountDetails(@Param("ipAddress") String ipAddress,
                                                           @Param("startTime") Date startTime,
                                                           @Param("endTime") Date endTime);

    /**
     * 获取风险IP列表
     */
    List<RiskIpVO> selectRiskIps(@Param("userId") String  userId,
                                 @Param("accountId") String accountId,
                                 @Param("startTime") Date startTime,
                                 @Param("endTime") Date endTime);

    /**
     * 获取IP分析明细数据
     */
    List<AccountLoginLog> selectIpDetails(@Param("userId") String  userId,
                                          @Param("accountId") String accountId,
                                          @Param("startTime") Date startTime,
                                          @Param("endTime") Date endTime);

    List<GeoDistributionVO> selectGeoDistribution(@Param("userId") String  userId,
                                                  @Param("accountId") String accountId,
                                                  @Param("startTime") Date startTime,
                                                  @Param("endTime") Date endTime);
}