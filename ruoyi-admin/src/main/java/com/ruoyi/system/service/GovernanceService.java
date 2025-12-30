package com.ruoyi.system.service;

import com.ruoyi.system.domain.GovernanceTask;
import java.util.Map;
import java.util.List;

public interface GovernanceService {
    /**
     * 执行数据治理
     * @param caseId 案件ID
     * @param options 治理选项列表
     * @return 治理结果
     */
    Map<String, Object> executeGovernance(Long caseId, List<String> options);
}