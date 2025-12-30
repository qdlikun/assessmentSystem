package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.system.controller.FieldOptionsRequest;
import com.ruoyi.system.controller.FullFieldQueryRequest;
import com.ruoyi.system.controller.QueryCondition;
import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.mapper.FundFlowMapper;
import com.ruoyi.system.service.IFullFieldQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;

/**
 * 全字段查询服务实现
 * 
 * @author ruoyi
 */
@Service
public class FullFieldQueryServiceImpl implements IFullFieldQueryService {
    private static final Logger log = LoggerFactory.getLogger(FullFieldQueryServiceImpl.class);

    @Autowired
    private FundFlowMapper fundFlowMapper;


    @Override
    public PageInfo<Map<String, Object>> queryFundFlow(FullFieldQueryRequest request) {
        List<String> processedUserIds = new ArrayList<>();
        List<String> UserIds = request.getUserIds();
        if (UserIds != null) {
            for (String userId : UserIds) {
                if (userId.startsWith("user_")) {
                    processedUserIds.add(userId.substring(5)); // 移除"user_"前缀
                } else {
                    processedUserIds.add(userId);
                }
            }
        }

        // 处理账号参数，移除"acc_"前缀
        List<String> processedAccountIds = new ArrayList<>();
        List<String> accountIds = request.getAccountIds();
        if (accountIds != null) {
            for (String accountId : accountIds) {
                if (accountId.startsWith("acc_")) {
                    processedAccountIds.add(accountId.substring(4)); // 移除"acc_"前缀
                } else {
                    processedAccountIds.add(accountId);
                }
            }
        }
        // ========== 参数处理结束 ==========
        Map<String, Object> params = new HashMap<>();
        params.put("caseId", request.getCaseId());
        params.put("startDate", request.getStartDate());
        params.put("endDate", request.getEndDate());
        params.put("userIds", processedUserIds);
        params.put("accountIds", processedAccountIds);

        // 转换条件值类型
        List<Map<String, Object>> convertedConditions = new ArrayList<>();
        for (QueryCondition condition : request.getConditions()) {
            Map<String, Object> converted = new HashMap<>();
            converted.put("field", condition.getField());
            converted.put("operator", condition.getOperator());

            // 数值字段转换为BigDecimal
            if ("amount".equals(condition.getField()) || "balance".equals(condition.getField())) {
                try {
                    converted.put("value", new BigDecimal(condition.getValue()));
                } catch (Exception e) {
                    converted.put("value", condition.getValue());
                }
            } else {
                converted.put("value", condition.getValue());
            }
            convertedConditions.add(converted);
        }
        params.put("conditions", convertedConditions);

        params.put("sortField", request.getSortField());
        params.put("sortOrder", request.getSortOrder());
//        params.put("pageNum", request.getPageNum());
//        params.put("pageSize", request.getPageSize());
        // 获取分页参数
        Integer pageNum = request.getPageNum();
        Integer pageSize = request.getPageSize();
        // 处理空值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }

        // 设置分页
        PageHelper.startPage(pageNum, pageSize);
        List<Map<String, Object>> list = fundFlowMapper.selectFullFieldQuery(params);

        // 返回分页信息
        return new PageInfo<>(list);
//        return new PageInfo<>(list);
//        return fundFlowMapper.selectFullFieldQuery(params);
    }



    @Override
    public Map<String, Object> getFieldOptions(FieldOptionsRequest request) {
        Map<String, Object> options = new HashMap<>();
        
        if ("user".equals(request.getFieldType())) {
            options.put("users", fundFlowMapper.selectUserOptions(request.getCaseId()));
        } else if ("account".equals(request.getFieldType())) {
            options.put("accounts", fundFlowMapper.selectAccountOptions(request.getCaseId()));
        } else if ("platform".equals(request.getFieldType())) {
            options.put("platforms", fundFlowMapper.selectPlatformOptions(request.getCaseId()));
        }
        
        return options;
    }

    /**
     * 构建查询参数
     */
    private Map<String, Object> buildQueryParams(FullFieldQueryRequest request) {
        Map<String, Object> params = new HashMap<>();
        
        params.put("caseId", request.getCaseId());
        params.put("startDate", request.getStartDate());
        params.put("endDate", request.getEndDate());
        // ========== 在这里添加参数处理逻辑 ==========
        // 处理用户ID参数，移除"user_"前缀

        List<String> processedUserIds = new ArrayList<>();
        List<String> UserIds = request.getUserIds();
        if (UserIds != null) {
            for (String userId : UserIds) {
                if (userId.startsWith("user_")) {
                    processedUserIds.add(userId.substring(5)); // 移除"user_"前缀
                } else {
                    processedUserIds.add(userId);
                }
            }
        }

        // 处理账号参数，移除"acc_"前缀
        List<String> processedAccountIds = new ArrayList<>();
        List<String> accountIds = request.getAccountIds();
        if (accountIds != null) {
            for (String accountId : accountIds) {
                if (accountId.startsWith("acc_")) {
                    processedAccountIds.add(accountId.substring(4)); // 移除"acc_"前缀
                } else {
                    processedAccountIds.add(accountId);
                }
            }
        }
        // ========== 参数处理结束 ==========
        params.put("userIds", processedUserIds);
        params.put("accountIds", processedAccountIds);
        
        if (request.getConditions() != null && !request.getConditions().isEmpty()) {
            params.put("conditions", request.getConditions());
        }
        
        if (StringUtils.isNotEmpty(request.getSortField())) {
            params.put("sortField", convertFieldName(request.getSortField()));
            params.put("sortOrder", request.getSortOrder());
        }
        
        params.put("pageNum", request.getPageNum());
        params.put("pageSize", request.getPageSize());
        
        return params;
    }

    /**
     * 转换字段名为数据库字段名
     */
    private String convertFieldName(String fieldName) {
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("caseId", "case_id");
        fieldMapping.put("createTime", "create_time");
        fieldMapping.put("modificationTime", "modification_time");
        fieldMapping.put("userInfo", "user_info");
        fieldMapping.put("userAccount", "user_account");
        fieldMapping.put("userBank", "user_bank");
        fieldMapping.put("transactionNo", "transaction_no");
        fieldMapping.put("merchantOrderNo", "merchant_order_no");
        fieldMapping.put("counterpartyInfo", "counterparty_info");
        fieldMapping.put("counterpartyAccount", "counterparty_account");
        fieldMapping.put("counterpartyBank", "counterparty_bank");
        fieldMapping.put("productName", "product_name");
        fieldMapping.put("paymentMethod", "payment_method");
        fieldMapping.put("settlementNo", "settlement_no");
        fieldMapping.put("consumptionName", "consumption_name");
        fieldMapping.put("referenceData", "reference_data");
        
        return fieldMapping.getOrDefault(fieldName, fieldName);
    }
}
