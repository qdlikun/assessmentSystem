package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.FundInflowAnalysisMapper;
import com.ruoyi.system.service.IFundInflowAnalysisService;

@Service
public class FundInflowAnalysisServiceImpl implements IFundInflowAnalysisService {

    @Autowired
    private FundInflowAnalysisMapper fundInflowAnalysisMapper;

    @Override
    public Map<String, Object> getInflowStatistics(Long caseId, List<String> userIds, List<String> accountIds, 
                                                  String startDate, String endDate) {
        // 关键修复：去除前端传递的前缀
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectInflowStatistics(caseId, userIds, accountIds, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getTopInflows(Long caseId, List<String> userIds, List<String> accountIds, 
                                                 String startDate, String endDate, int limit) {
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectTopInflows(caseId, userIds, accountIds, startDate, endDate, limit);
    }

    @Override
    public List<Map<String, Object>> getMonthlyTrend(Long caseId, List<String> userIds, List<String> accountIds, 
                                                   String startDate, String endDate) {
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectMonthlyTrend(caseId, userIds, accountIds, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getAmountDistribution(Long caseId, List<String> userIds, List<String> accountIds, 
                                                          String startDate, String endDate) {
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectAmountDistribution(caseId, userIds, accountIds, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getPlatformDistribution(Long caseId, List<String> userIds, List<String> accountIds, 
                                                            String startDate, String endDate) {
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectPlatformDistribution(caseId, userIds, accountIds, startDate, endDate);
    }

    //@Override
//    public List<Map<String, Object>> getAnomalyInflows(Long caseId, List<String> userIds, List<String> accountIds,
//                                                     String startDate, String endDate) {
//        userIds = removePrefixFromList(userIds, "user_");
//        accountIds = removePrefixFromList(accountIds, "acc_");
//        return fundInflowAnalysisMapper.selectAnomalyInflows(caseId, userIds, accountIds, startDate, endDate);
//        //return null;
//    }

    @Override
    public List<Map<String, Object>> getAnomalyInflows(Long caseId, List<String> userIds, List<String> accountIds, String startDate, String endDate, Long transactionCountThreshold, Long totalAmountThreshold, Long denseDaysThreshold) {
        userIds = removePrefixFromList(userIds, "user_");
        accountIds = removePrefixFromList(accountIds, "acc_");
        return fundInflowAnalysisMapper.selectAnomalyInflows(caseId, userIds, accountIds, startDate, endDate,transactionCountThreshold,totalAmountThreshold,denseDaysThreshold);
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
}
