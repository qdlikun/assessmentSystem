package com.ruoyi.system.service.impl;

import com.ruoyi.system.mapper.GovernanceMapper;
import com.ruoyi.system.service.GovernanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GovernanceServiceImpl implements GovernanceService {

    @Autowired
    private GovernanceMapper governanceMapper;

    @Override
    public Map<String, Object> executeGovernance(Long caseId, List<String> options) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> completionResult = new HashMap<>();
        Map<String, Object> standardizationResult = new HashMap<>();
        Map<String, Object> deduplicationResult = new HashMap<>();
        Map<String, Object> anomalyResult = new HashMap<>();
        Map<String, Object> relationshipResult = new HashMap<>();

        try {
            if (options.contains("completion")) {
                int affectedRows = governanceMapper.completeData(caseId);
                completionResult.put("affectedRows", affectedRows);
                completionResult.put("success", true);
            }
            // 执行支付宝用户信息拆分
            if (options.contains("alipaySplit")) {
                int affectedRows1 = governanceMapper.splitAlipayUserInfo1(caseId);
                int affectedRows2 = governanceMapper.splitAlipayUserInfo2(caseId);
                result.put("alipaySplit", affectedRows2);
            }

            if (options.contains("standardization")) {
                int affectedRows = governanceMapper.standardizeData(caseId);
                standardizationResult.put("affectedRows", affectedRows);
                standardizationResult.put("success", true);
            }

            if (options.contains("deduplication")) {
                int deletedRows = governanceMapper.deduplicateData(caseId);
                deduplicationResult.put("deletedRows", deletedRows);
                deduplicationResult.put("success", true);
            }

            if (options.contains("anomaly")) {
                int handledRows = governanceMapper.handleAnomalies(caseId);
                anomalyResult.put("handledRows", handledRows);
                anomalyResult.put("success", true);
            }

            if (options.contains("relationship")) {
                int establishedRelations = governanceMapper.establishRelationships(caseId);
                relationshipResult.put("establishedRelations", establishedRelations);
                relationshipResult.put("success", true);
            }

            result.put("success", true);
            result.put("message", "数据治理完成");
            result.put("completion", completionResult);
            result.put("standardization", standardizationResult);
            result.put("deduplication", deduplicationResult);
            result.put("anomalyHandling", anomalyResult);
            result.put("relationshipEstablishment", relationshipResult);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据治理失败: " + e.getMessage());
        }

        return result;
    }
}