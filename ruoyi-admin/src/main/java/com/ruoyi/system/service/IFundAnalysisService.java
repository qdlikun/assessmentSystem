package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.FundAnalysisOverviewVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 资金分析服务接口
 */
public interface IFundAnalysisService {

    /**
     * 执行SQL查询获取用户和账号数据
     * 使用图片中的SQL逻辑
     */
    List<Map<String, Object>> getUserAccountData(String caseId);
    /**
     * 获取概览分析数据
     */
    FundAnalysisOverviewVO getOverviewAnalysis(Long caseId, List<String> userInfos, List<String> userAccounts,
                                               String startDate, String endDate, BigDecimal largeAmountThreshold);
}