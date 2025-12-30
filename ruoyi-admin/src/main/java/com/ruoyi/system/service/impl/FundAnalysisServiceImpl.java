package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.*;

import com.ruoyi.system.domain.vo.FundAnalysisOverviewVO;
import com.ruoyi.system.domain.vo.LargeOutflowVO;
import com.ruoyi.system.domain.vo.TopCounterpartyVO;
import com.ruoyi.system.mapper.FundFlowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.FundAnalysisMapper;
import com.ruoyi.system.service.IFundAnalysisService;

@Service
public class FundAnalysisServiceImpl implements IFundAnalysisService {

    @Autowired
    private FundAnalysisMapper fundAnalysisMapper;
    @Autowired
    private FundFlowMapper fundFlowMapper;

    @Override
    public List<Map<String, Object>> getUserAccountData(String caseId) {
        // 执行图片中的SQL查询逻辑
        return fundAnalysisMapper.selectUserAccountData(caseId);
    }

    private static final DecimalFormat AMOUNT_FORMAT = new DecimalFormat("#,##0.00");

    @Override
    public FundAnalysisOverviewVO getOverviewAnalysis(Long caseId, List<String> userInfos, List<String> userAccounts,
                                                      String startDate, String endDate, BigDecimal largeAmountThreshold) {

        // 关键修复：去除前端传递的前缀
        List<String> processedUserInfos = removePrefixFromList(userInfos, "user_");
        List<String> processedUserAccounts = removePrefixFromList(userAccounts, "acc_");

        // 使用处理后的参数进行查询
        Map<String, Object> userStats = fundFlowMapper.selectUserStatistics(caseId, processedUserInfos, processedUserAccounts, startDate, endDate);
        Map<String, Object> fundFlowStats = fundFlowMapper.selectFundFlowStatistics(caseId, processedUserInfos, processedUserAccounts, startDate, endDate);
        List<Map<String, Object>> topInflows = fundFlowMapper.selectTopInflows(caseId, processedUserInfos, processedUserAccounts, startDate, endDate, 10);
        List<Map<String, Object>> topOutflows = fundFlowMapper.selectTopOutflows(caseId, processedUserInfos, processedUserAccounts, startDate, endDate, 10);
        List<Map<String, Object>> largeOutflows = fundFlowMapper.selectLargeOutflows(caseId, processedUserInfos, processedUserAccounts, startDate, endDate, largeAmountThreshold);

        // 构建返回对象
        FundAnalysisOverviewVO overviewVO = new FundAnalysisOverviewVO();

        // 用户统计
        overviewVO.setUserCount(((Number) userStats.get("userCount")).intValue());
        overviewVO.setAccountCount(((Number) userStats.get("accountCount")).intValue());

        // 资金流向统计
        overviewVO.setInflowTotal(formatAmount((BigDecimal) fundFlowStats.get("inflowTotal")));
        overviewVO.setOutflowTotal(formatAmount((BigDecimal) fundFlowStats.get("outflowTotal")));
        overviewVO.setNetInflow(formatAmount((BigDecimal) fundFlowStats.get("netInflow")));

        // 流入前十名
        List<TopCounterpartyVO> inflowList = new ArrayList<>();
        for (Map<String, Object> inflow : topInflows) {
            TopCounterpartyVO vo = new TopCounterpartyVO();
            vo.setName((String) inflow.get("name"));
            vo.setAmount((BigDecimal) inflow.get("amount"));
            inflowList.add(vo);
        }
        overviewVO.setTopInflows(inflowList);

        // 流出前十名
        List<TopCounterpartyVO> outflowList = new ArrayList<>();
        for (Map<String, Object> outflow : topOutflows) {
            TopCounterpartyVO vo = new TopCounterpartyVO();
            vo.setName((String) outflow.get("name"));
            vo.setAmount((BigDecimal) outflow.get("amount"));
            outflowList.add(vo);
        }
        overviewVO.setTopOutflows(outflowList);

        // 大额流出对手统计
        List<LargeOutflowVO> largeOutflowList = new ArrayList<>();
        for (Map<String, Object> outflow : largeOutflows) {
            LargeOutflowVO vo = new LargeOutflowVO();
            vo.setCounterparty((String) outflow.get("counterparty"));
            vo.setAccount((String) outflow.get("account"));
            vo.setTransactionCount(((Number) outflow.get("transactionCount")).intValue());
            vo.setTotalAmount(formatAmount((BigDecimal) outflow.get("totalAmount")));
            vo.setMaxAmount(formatAmount((BigDecimal) outflow.get("maxAmount")));
            vo.setBank((String) outflow.get("bank"));
//            LocalDateTime dateTime = (LocalDateTime) outflow.get("lastDate");
//            vo.setLastDate(dateTime.toLocalDate().toString()); // 格式为 "2023-06-15"
            Object lastDateObj = outflow.get("lastDate");
            if (lastDateObj != null) {
                if (lastDateObj instanceof LocalDateTime) {
                    LocalDateTime dateTime = (LocalDateTime) lastDateObj;
                    vo.setLastDate(dateTime.toLocalDate().toString()); // 格式为 "2023-06-15"
                } else {
                    vo.setLastDate(lastDateObj.toString());
                }
            } else {
                // 处理空值情况
                vo.setLastDate(""); // 或者设置为其他默认值
            }
            largeOutflowList.add(vo);
        }
        overviewVO.setLargeOutflows(largeOutflowList);

        return overviewVO;
    }
    /**
     * 关键修复：去除列表中的前缀
     */
    private List<String> removePrefixFromList(List<String> list, String prefix) {
        if (list == null || list.isEmpty()) {
            return list;
        }

        List<String> result = new ArrayList<>();
        for (String item : list) {
            if (item != null && item.startsWith(prefix)) {
                result.add(item.substring(prefix.length()));
            } else {
                result.add(item);
            }
        }
        return result;
    }
    /**
     * 格式化金额显示
     */
    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return AMOUNT_FORMAT.format(amount);
    }


}