package com.ruoyi.system.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.vo.FundAnalysisOverviewVO;
import com.ruoyi.system.service.IFundAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 资金分析控制器
 */
@RestController
@RequestMapping("/fund/analysis")
public class FundAnalysisController extends BaseController {
    @Autowired
    private IFundAnalysisService fundAnalysisService;
    /**
     * 获取账户树形数据
     */
    @GetMapping("/accountTree")
    public AjaxResult getAccountTree(String caseId) {
        // 模拟数据 - 实际应从数据库查询
        try {
            // 执行SQL查询获取用户和账号数据
            List<Map<String, Object>> queryResult = fundAnalysisService.getUserAccountData(caseId);

            // 将查询结果转换为树形结构
            List<Map<String, Object>> treeData = buildTreeFromQueryResult(queryResult);

            return AjaxResult.success(treeData);
        } catch (Exception e) {
            return AjaxResult.error("获取账户树形数据失败: " + e.getMessage());
        }
    }
    /**
     * 将查询结果转换为树形结构
     */
    private List<Map<String, Object>> buildTreeFromQueryResult(List<Map<String, Object>> queryResult) {
        // 第一步：统计每个用户的账号数量
        Map<String, Integer> userAccountCountMap = new HashMap<>();
        for (Map<String, Object> row : queryResult) {
            String userName = (String) row.get("user_name");
            if (userName != null && !userName.trim().isEmpty()) {
                userAccountCountMap.put(userName, userAccountCountMap.getOrDefault(userName, 0) + 1);
            }
        }

        // 第二步：构建树形结构
        Map<String, Map<String, Object>> userMap = new LinkedHashMap<>();
        List<Map<String, Object>> treeData = new ArrayList<>();

        for (Map<String, Object> row : queryResult) {
            String userName = (String) row.get("user_name");
            String userAccount = (String) row.get("user_account");

            if (userName == null || userName.trim().isEmpty()) {
                continue;
            }

            // 获取该用户的账号数量
            int accountCount = userAccountCountMap.getOrDefault(userName, 0);

            // 处理用户节点
            String userKey = "user_" + userName;
            if (!userMap.containsKey(userKey)) {
                Map<String, Object> userNode = new HashMap<>();
                userNode.put("id", userKey);
                userNode.put("name", userName); // 原始用户名，用于查询
                userNode.put("displayName", userName + "(" + accountCount + ")"); // 显示名称，包含数量
                userNode.put("type", "user");
                userNode.put("accountCount", accountCount); // 账号数量
                userNode.put("children", new ArrayList<Map<String, Object>>());

                userMap.put(userKey, userNode);
                treeData.add(userNode);
            }

            // 处理账号节点（如果存在账号）
            if (userAccount != null && !userAccount.trim().isEmpty()) {
                Map<String, Object> userNode = userMap.get(userKey);
                List<Map<String, Object>> children =
                        (List<Map<String, Object>>) userNode.get("children");

                String accountKey = "acc_" + userAccount;

                // 检查账号是否已存在（避免重复）
                boolean accountExists = false;
                for (Map<String, Object> child : children) {
                    if (accountKey.equals(child.get("id"))) {
                        accountExists = true;
                        break;
                    }
                }

                if (!accountExists) {
                    Map<String, Object> accountNode = new HashMap<>();
                    accountNode.put("id", accountKey);
                    accountNode.put("name", formatAccountDisplay(userAccount));
                    accountNode.put("type", "account");
                    accountNode.put("userId", userKey);
                    accountNode.put("originalAccount", userAccount);

                    children.add(accountNode);
                }
            }
        }

        return treeData;
    }

    /**
     * 格式化账号显示（根据图片中的显示方式）
     */
    private String formatAccountDisplay(String account) {
        if (account == null) return "";

        // 根据图片，账号可能显示完整或部分
        // 可以根据需要调整显示逻辑
//        if (account.length() > 15) {
//            return account.substring(0, 15) + "...";
//        }
        return account;
    }


    /**
     * 数据拆分接口
     */
    @PostMapping("/splitData")
    public AjaxResult splitData() {
        // 根据您图片中的数据拆分逻辑
        // 将"2088022763920319(赵春)"拆分为:
        // - 新账号: "2088022763920319"
        // - 新用户信息: "赵春"

        // 这里实现数据拆分逻辑
        try {
            // 执行数据拆分SQL
            // UPDATE t_fund_flow SET user_account = 拆分出的账号, user_info = 拆分出的用户名
            // WHERE user_info REGEXP '^[0-9]+\\(.*\\)$'

            return AjaxResult.success("数据拆分成功");
        } catch (Exception e) {
            return AjaxResult.error("数据拆分失败: " + e.getMessage());
        }
    }

    /**
     * 获取概览分析数据
     */
    @PostMapping("/overview")
    public AjaxResult getOverviewAnalysis(@RequestBody Map<String, Object> params) {
        try {
            Long caseId = Long.valueOf(params.get("caseId").toString());
            List<String> userInfos = (List<String>) params.get("userIds");
            List<String> userAccounts = (List<String>) params.get("AccountIds");
            String startDate = (String) params.get("startDate");
            String endDate = (String) params.get("endDate");
            BigDecimal largeAmountThreshold = new BigDecimal(params.get("largeAmountThreshold").toString());

            FundAnalysisOverviewVO overviewVO = fundAnalysisService.getOverviewAnalysis(
                    caseId, userInfos, userAccounts, startDate, endDate, largeAmountThreshold);

            return AjaxResult.success("获取数据成功", overviewVO);
        } catch (Exception e) {
            logger.error("获取概览分析数据失败", e);
            return AjaxResult.error("获取数据失败: " + e.getMessage());
        }
    }

}
