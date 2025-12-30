package com.ruoyi.system.service.impl;


import com.ruoyi.system.domain.AccountRiskAnalysis;
import com.ruoyi.system.domain.AccountRiskThreshold;
import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.mapper.AccountRiskThresholdMapper;
import com.ruoyi.system.mapper.FundFlowMapper;
import com.ruoyi.system.service.AccountRiskAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AccountRiskAnalysisServiceImpl implements AccountRiskAnalysisService {

    private final FundFlowMapper accountFundFlowMapper;
    private final AccountRiskThresholdMapper accountRiskThresholdMapper;

    // 阈值缓存
    private Map<String, Double> accountThresholdCache = new HashMap<>();
    private LocalDateTime lastCacheUpdate = LocalDateTime.MIN;

    @Autowired
    public AccountRiskAnalysisServiceImpl(FundFlowMapper accountFundFlowMapper,
                                          AccountRiskThresholdMapper accountRiskThresholdMapper) {
        this.accountFundFlowMapper = accountFundFlowMapper;
        this.accountRiskThresholdMapper = accountRiskThresholdMapper;
        refreshAccountThresholdCache();
    }

    // 刷新阈值缓存
    private synchronized void refreshAccountThresholdCache() {
        List<AccountRiskThreshold> thresholds = accountRiskThresholdMapper.findAllAccountThresholds();
        accountThresholdCache = thresholds.stream()
                .collect(Collectors.toMap(
                        AccountRiskThreshold::getParamName,
                        AccountRiskThreshold::getParamValue
                ));
        lastCacheUpdate = LocalDateTime.now();
        log.info("账户风险阈值缓存已刷新，共加载{}条配置", thresholds.size());
    }

    // 获取阈值参数值
    public double getAccountThreshold(String paramName) {
        // 每10分钟刷新一次缓存
        if (Duration.between(lastCacheUpdate, LocalDateTime.now()).toMinutes() > 10) {
            refreshAccountThresholdCache();
        }
        return accountThresholdCache.getOrDefault(paramName, 0.0);
    }

    @Override
    public AccountRiskAnalysis analyzeAccountRisk(String accountNumber,
                                                  LocalDateTime startTime,
                                                  LocalDateTime endTime,
                                                  Long caseId) {
        // 1. 获取账户流水数据
        List<FundFlow> transactions = accountFundFlowMapper.selectByUserAccountAndTimeRange(
                accountNumber, startTime, endTime, caseId);

        // 2. 计算特征值
        AccountFeatures features = calculateAccountFeatures(transactions);

        // 3. 计算风险评分
        AccountRiskScoreResult scoreResult = calculateAccountRiskScore(features);

        // 4. 识别账户类型
        String accountType = identifyAccountType(features);

        // 5. 生成分析报告
        return generateAccountAnalysisReport(accountNumber, startTime, endTime, caseId,
                transactions.size(), features, scoreResult, accountType);
    }

    private AccountFeatures calculateAccountFeatures(List<FundFlow> transactions) {
        AccountFeatures features = new AccountFeatures();

        if (transactions == null || transactions.isEmpty()) {
            return features;
        }

        // 基本交易统计
        int totalTx = transactions.size();
        features.setTotalTransactions(totalTx);

        // 1. 交易频率特征
        Map<LocalDate, Long> dailyTxCount = transactions.stream()
                .collect(Collectors.groupingBy(
                        tx -> {
                            // 将Date转换为LocalDate
                            return tx.getPaymentTime().toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate();
                        },
                        Collectors.counting()
                ));
        features.setDailyTxCount(dailyTxCount.values().stream()
                .mapToLong(Long::longValue).average().orElse(0));

        // 2. 交易时间分布
        long nightTxCount = transactions.stream()
                .filter(tx -> {
                    // 将Date转换为LocalDateTime
                    LocalDateTime paymentTime = tx.getPaymentTime().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    int hour = paymentTime.getHour();
                    return hour >= 22 || hour < 6; // 22:00-6:00定义为夜间
                })
                .count();
        features.setNightTxRatio((double) nightTxCount / totalTx);

        // 3. 快进快出比例（核心特征）
        List<FundFlow> sortedTx = transactions.stream()
                .sorted(Comparator.comparing(FundFlow::getPaymentTime))
                .collect(Collectors.toList());

        long quickTurnoverCount = 0;
        BigDecimal currentBalance = BigDecimal.ZERO;
        LocalDateTime lastInflowTime = null;

        for (FundFlow tx : sortedTx) {
            // 将Date转换为LocalDateTime
            LocalDateTime paymentTime = tx.getPaymentTime().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            if ("收".equals(tx.getDirection())) {
                // 流入交易
                currentBalance = currentBalance.add(tx.getAmount());
                lastInflowTime = paymentTime;
            } else if ("付".equals(tx.getDirection())) {
                // 流出交易
                currentBalance = currentBalance.subtract(tx.getAmount());

                // 检查是否在流入后1小时内流出
                if (lastInflowTime != null) {
                    long minutesDiff = Duration.between(lastInflowTime, paymentTime).toMinutes();
                    if (minutesDiff <= 60) {
                        quickTurnoverCount++;
                    }
                }
            }
        }
        features.setQuickTurnoverRatio((double) quickTurnoverCount / totalTx);

        // 4. 资金规模特征
        BigDecimal totalInflow = transactions.stream()
                .filter(tx -> "收".equals(tx.getDirection()))
                .map(FundFlow::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        features.setTotalInflow(totalInflow);

        // 计算交易金额标准差（所有交易，取绝对值）
        List<Double> amounts = transactions.stream()
                .map(tx -> tx.getAmount().abs().doubleValue())
                .collect(Collectors.toList());
        features.setAmountStddev(calculateStdDev(amounts));

        // 5. 交易网络特征
        Set<String> counterparties = transactions.stream()
                .map(FundFlow::getCounterpartyInfo)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        features.setCounterpartyCount(counterparties.size());

        // 计算交易对手集中度（Top3占比）
        Map<String, BigDecimal> counterpartySum = transactions.stream()
                .filter(tx -> tx.getCounterpartyInfo() != null)
                .collect(Collectors.groupingBy(
                        FundFlow::getCounterpartyInfo,
                        Collectors.reducing(BigDecimal.ZERO,
                                tx -> tx.getAmount().abs(),
                                BigDecimal::add)
                ));

        List<BigDecimal> sortedSums = counterpartySum.values().stream()
                .sorted((a, b) -> b.compareTo(a)) // 降序排序
                .collect(Collectors.toList());

        BigDecimal top3Sum = sortedSums.stream()
                .limit(3)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSum = sortedSums.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        features.setTopCounterpartyRatio(totalSum.compareTo(BigDecimal.ZERO) == 0 ?
                0 : top3Sum.divide(totalSum, 4, BigDecimal.ROUND_HALF_UP).doubleValue());

        return features;
    }

    private double calculateStdDev(List<Double> values) {
        if (values.isEmpty()) return 0.0;

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average().orElse(0);

        return Math.sqrt(variance);
    }

    private AccountRiskScoreResult calculateAccountRiskScore(AccountFeatures features) {
        AccountRiskScoreResult result = new AccountRiskScoreResult();
        List<AccountRiskAnalysis.AccountFeatureAnalysis> featureAnalyses = new ArrayList<>();

        // 1. 从阈值表获取各维度参数
        double dailyTxLow = getAccountThreshold("ACCOUNT_DAILY_TX_LOW");
        double dailyTxMid = getAccountThreshold("ACCOUNT_DAILY_TX_MID");
        double dailyTxHigh = getAccountThreshold("ACCOUNT_DAILY_TX_HIGH");
        double dailyTxWeight = getAccountThreshold("ACCOUNT_DAILY_TX_WEIGHT");

        double nightRatioLow = getAccountThreshold("ACCOUNT_NIGHT_RATIO_LOW");
        double nightRatioMid = getAccountThreshold("ACCOUNT_NIGHT_RATIO_MID");
        double nightRatioHigh = getAccountThreshold("ACCOUNT_NIGHT_RATIO_HIGH");
        double nightRatioWeight = getAccountThreshold("ACCOUNT_NIGHT_RATIO_WEIGHT");

        double quickRatioLow = getAccountThreshold("ACCOUNT_QUICK_RATIO_LOW");
        double quickRatioMid = getAccountThreshold("ACCOUNT_QUICK_RATIO_MID");
        double quickRatioHigh = getAccountThreshold("ACCOUNT_QUICK_RATIO_HIGH");
        double quickRatioWeight = getAccountThreshold("ACCOUNT_QUICK_RATIO_WEIGHT");

        double totalInflowLow = getAccountThreshold("ACCOUNT_TOTAL_INFLOW_LOW");
        double totalInflowMid = getAccountThreshold("ACCOUNT_TOTAL_INFLOW_MID");
        double totalInflowHigh = getAccountThreshold("ACCOUNT_TOTAL_INFLOW_HIGH");
        double totalInflowWeight = getAccountThreshold("ACCOUNT_TOTAL_INFLOW_WEIGHT");

        double stddevLow = getAccountThreshold("ACCOUNT_STDDEV_LOW");
        double stddevMid = getAccountThreshold("ACCOUNT_STDDEV_MID");
        double stddevHigh = getAccountThreshold("ACCOUNT_STDDEV_HIGH");
        double stddevWeight = getAccountThreshold("ACCOUNT_STDDEV_WEIGHT");

        double counterpartyLow = getAccountThreshold("ACCOUNT_COUNTERPARTY_LOW");
        double counterpartyMid = getAccountThreshold("ACCOUNT_COUNTERPARTY_MID");
        double counterpartyHigh = getAccountThreshold("ACCOUNT_COUNTERPARTY_HIGH");
        double counterpartyWeight = getAccountThreshold("ACCOUNT_COUNTERPARTY_WEIGHT");

        double concentrationThreshold = getAccountThreshold("ACCOUNT_CONCENTRATION_THRESHOLD");
        double concentrationWeight = getAccountThreshold("ACCOUNT_CONCENTRATION_WEIGHT");

        // 2. 各维度评分（0-100分）
        // 日均交易笔数分析
        AccountRiskAnalysis.AccountFeatureAnalysis dailyTxAnalysis = createAccountFeatureAnalysis(
                "日均交易笔数",
                "统计每日平均交易次数",
                features.getDailyTxCount(),
                "笔/天",
                features.getDailyTxCount(),
                normalizeScore(features.getDailyTxCount(), dailyTxLow, dailyTxMid, dailyTxHigh),
                dailyTxWeight,
                getRiskLevel(features.getDailyTxCount(), dailyTxLow, dailyTxMid, dailyTxHigh)
        );
        featureAnalyses.add(dailyTxAnalysis);

        // 夜间交易占比分析
        double nightRatioValue = features.getNightTxRatio() * 100;
        AccountRiskAnalysis.AccountFeatureAnalysis nightRatioAnalysis = createAccountFeatureAnalysis(
                "夜间交易占比",
                "22:00-6:00期间交易占比",
                nightRatioValue,
                "%",
                nightRatioValue,
                normalizeScore(nightRatioValue, nightRatioLow, nightRatioMid, nightRatioHigh),
                nightRatioWeight,
                getRiskLevel(nightRatioValue, nightRatioLow, nightRatioMid, nightRatioHigh)
        );
        featureAnalyses.add(nightRatioAnalysis);

        // 快进快出比例分析
        double quickRatioValue = features.getQuickTurnoverRatio() * 100;
        AccountRiskAnalysis.AccountFeatureAnalysis quickRatioAnalysis = createAccountFeatureAnalysis(
                "快进快出比例",
                "资金流入后1小时内流出的比例",
                quickRatioValue,
                "%",
                quickRatioValue,
                normalizeScore(quickRatioValue, quickRatioLow, quickRatioMid, quickRatioHigh),
                quickRatioWeight,
                getRiskLevel(quickRatioValue, quickRatioLow, quickRatioMid, quickRatioHigh)
        );
        featureAnalyses.add(quickRatioAnalysis);

        // 总流入金额分析
        double totalInflowValue = features.getTotalInflow().doubleValue();
        AccountRiskAnalysis.AccountFeatureAnalysis inflowAnalysis = createAccountFeatureAnalysis(
                "总流入金额",
                "分析期间总流入资金量",
                totalInflowValue,
                "元",
                totalInflowValue,
                normalizeScore(totalInflowValue, totalInflowLow, totalInflowMid, totalInflowHigh),
                totalInflowWeight,
                getRiskLevel(totalInflowValue, totalInflowLow, totalInflowMid, totalInflowHigh)
        );
        featureAnalyses.add(inflowAnalysis);

        // 交易金额标准差分析
        AccountRiskAnalysis.AccountFeatureAnalysis stddevAnalysis = createAccountFeatureAnalysis(
                "交易金额标准差",
                "交易金额的离散程度",
                features.getAmountStddev(),
                "",
                features.getAmountStddev(),
                normalizeScore(features.getAmountStddev(), stddevLow, stddevMid, stddevHigh),
                stddevWeight,
                getRiskLevel(features.getAmountStddev(), stddevLow, stddevMid, stddevHigh)
        );
        featureAnalyses.add(stddevAnalysis);

        // 交易对手数量分析
        AccountRiskAnalysis.AccountFeatureAnalysis counterpartyAnalysis = createAccountFeatureAnalysis(
                "交易对手数量",
                "分析期间交易对手总数",
                features.getCounterpartyCount(),
                "个",
                features.getCounterpartyCount(),
                normalizeScore(features.getCounterpartyCount(), counterpartyLow, counterpartyMid, counterpartyHigh),
                counterpartyWeight,
                getRiskLevel(features.getCounterpartyCount(), counterpartyLow, counterpartyMid, counterpartyHigh)
        );
        featureAnalyses.add(counterpartyAnalysis);

        // 前三大对手交易占比分析
        double concentrationValue = features.getTopCounterpartyRatio() * 100;
        double concentrationScore = features.getTopCounterpartyRatio() < concentrationThreshold ||
                features.getTopCounterpartyRatio() > (1 - concentrationThreshold) ? 80 : 20;
        String concentrationRiskLevel = features.getTopCounterpartyRatio() < concentrationThreshold ||
                features.getTopCounterpartyRatio() > (1 - concentrationThreshold) ? "高" : "低";

        AccountRiskAnalysis.AccountFeatureAnalysis concentrationAnalysis = createAccountFeatureAnalysis(
                "前三大对手交易占比",
                "交易金额最大的三个对手方占总交易额比例",
                concentrationValue,
                "%",
                concentrationValue,
                concentrationScore,
                concentrationWeight,
                concentrationRiskLevel
        );
        featureAnalyses.add(concentrationAnalysis);

        // 3. 加权总分
        double totalScore = featureAnalyses.stream()
                .mapToDouble(fa -> fa.getFeatureScore() * fa.getWeight())
                .sum();

        result.setAccountRiskScore(totalScore);

        // 4. 风险等级判定
        if (totalScore >= 80) {
            result.setAccountRiskLevel("极高风险");
        } else if (totalScore >= 60) {
            result.setAccountRiskLevel("高风险");
        } else if (totalScore >= 40) {
            result.setAccountRiskLevel("中风险");
        } else {
            result.setAccountRiskLevel("低风险");
        }

        // 5. 跑分账户判定
        boolean isRunScore = features.getDailyTxCount() > getAccountThreshold("ACCOUNT_RUN_SCORE_DAILY_TX") &&
                features.getQuickTurnoverRatio() > getAccountThreshold("ACCOUNT_RUN_SCORE_QUICK_RATIO") &&
                features.getCounterpartyCount() > getAccountThreshold("ACCOUNT_RUN_SCORE_COUNTERPARTY");
        result.setAccountSuspectedRunScore(isRunScore);

        result.setAccountFeatureAnalyses(featureAnalyses);
        return result;
    }

    private AccountRiskAnalysis.AccountFeatureAnalysis createAccountFeatureAnalysis(
            String name, String desc, double value, String unit,
            double ratio, double score, double weight, String riskLevel) {

        AccountRiskAnalysis.AccountFeatureAnalysis analysis = new AccountRiskAnalysis.AccountFeatureAnalysis();
        analysis.setFeatureName(name);
        analysis.setFeatureDesc(desc);
        analysis.setFeatureValue(value);
        analysis.setValueUnit(unit);
        analysis.setFeatureRatio(ratio);
        analysis.setFeatureScore(score);
        analysis.setWeight(weight);
        analysis.setRiskIndicator(riskLevel);

        // 根据风险等级生成评语
        String comment = "";
        if ("高".equals(riskLevel) || "极高".equals(riskLevel)) {
            comment = "该特征值异常偏高，符合跑分账户行为特征";
        } else if ("中".equals(riskLevel)) {
            comment = "该特征值偏高，需关注";
        } else {
            comment = "该特征值在正常范围内";
        }
        analysis.setComment(comment);

        return analysis;
    }

    private double normalizeScore(double value, double lowThresh, double midThresh, double highThresh) {
        if (value <= lowThresh) return 20;
        else if (value <= midThresh) return 50;
        else if (value <= highThresh) return 80;
        else return 100;
    }

    private String getRiskLevel(double value, double lowThresh, double midThresh, double highThresh) {
        if (value <= lowThresh) return "低";
        else if (value <= midThresh) return "中";
        else if (value <= highThresh) return "高";
        else return "极高";
    }

    private String identifyAccountType(AccountFeatures features) {
        // 卡农账户判定
        // 获取阈值
        double runScoreDailyTx = getAccountThreshold("ACCOUNT_RUN_SCORE_DAILY_TX");
        double runScoreCounterparty = getAccountThreshold("ACCOUNT_RUN_SCORE_COUNTERPARTY");
        double cardFarmerInflow = getAccountThreshold("ACCOUNT_CARD_FARMER_INFLOW");
        double transferDailyTx = getAccountThreshold("ACCOUNT_TRANSFER_DAILY_TX");
        double transferQuickRatio = getAccountThreshold("ACCOUNT_TRANSFER_QUICK_RATIO");
        double coreMemberInflow = getAccountThreshold("ACCOUNT_CORE_MEMBER_INFLOW");
        double coreMemberConcentration = getAccountThreshold("ACCOUNT_CORE_MEMBER_CONCENTRATION");
        // 大额账户判定
        double largeAmountThreshold = getAccountThreshold("ACCOUNT_LARGE_AMOUNT_THRESHOLD");
        if (features.getTotalInflow().compareTo(BigDecimal.valueOf(largeAmountThreshold)) > 0) {
            log.info("识别为大额账户");
            return "大额账户";
        }

        log.info("账户类型识别阈值: runScoreDailyTx={}, runScoreCounterparty={}, cardFarmerInflow={}, transferDailyTx={}, transferQuickRatio={}, coreMemberInflow={}, coreMemberConcentration={}",
                runScoreDailyTx, runScoreCounterparty, cardFarmerInflow, transferDailyTx, transferQuickRatio, coreMemberInflow, coreMemberConcentration);

        log.info("账户特征值: dailyTxCount={}, counterpartyCount={}, totalInflow={}, quickTurnoverRatio={}, topCounterpartyRatio={}",
                features.getDailyTxCount(), features.getCounterpartyCount(), features.getTotalInflow(), features.getQuickTurnoverRatio(), features.getTopCounterpartyRatio());

        // 卡农账户判定
        if (features.getDailyTxCount() > runScoreDailyTx &&
                features.getCounterpartyCount() > runScoreCounterparty &&
                features.getTotalInflow().compareTo(BigDecimal.valueOf(cardFarmerInflow)) < 0) {
            log.info("识别为卡农账户");
            return "卡农账户";
        }

        // 中转账户判定
        if (features.getDailyTxCount() > transferDailyTx &&
                features.getQuickTurnoverRatio() > transferQuickRatio) {
            log.info("识别为中转账户");
            return "中转账户";
        }

        // 核心成员账户判定
        if (features.getTotalInflow().compareTo(BigDecimal.valueOf(coreMemberInflow)) > 0 &&
                features.getTopCounterpartyRatio() > coreMemberConcentration) {
            log.info("识别为核心成员账户");
            return "核心成员账户";
        }

        log.info("未识别到账户类型");
        return "未知类型";
    }

    private AccountRiskAnalysis generateAccountAnalysisReport(String accountNumber,
                                                              LocalDateTime startTime,
                                                              LocalDateTime endTime,
                                                              Long caseId,
                                                              int transactionCount,
                                                              AccountFeatures features,
                                                              AccountRiskScoreResult scoreResult,
                                                              String accountType) {
        AccountRiskAnalysis analysis = new AccountRiskAnalysis();
        analysis.setAccountNumber(accountNumber);
        analysis.setStartTime(startTime);
        analysis.setEndTime(endTime);
        analysis.setCaseId(caseId);
        analysis.setTransactionCount(transactionCount);
        analysis.setAnalysisTime(LocalDateTime.now());

        analysis.setAccountRiskScore(scoreResult.getAccountRiskScore());
        analysis.setAccountRiskLevel(scoreResult.getAccountRiskLevel());
        analysis.setAccountType(accountType);
        analysis.setAccountSuspectedRunScore(scoreResult.isAccountSuspectedRunScore());
        analysis.setAccountFeatureAnalyses(scoreResult.getAccountFeatureAnalyses());

        // 生成详细建议
        StringBuilder suggestion = new StringBuilder();
        suggestion.append("【账户风险分析报告】\n");
        suggestion.append("账户类型：").append(accountType).append("\n");
        suggestion.append("风险评分：").append(String.format("%.1f", scoreResult.getAccountRiskScore()))
                .append("（").append(scoreResult.getAccountRiskLevel()).append("）\n");

        if ("卡农账户".equals(accountType)) {
            suggestion.append("【研判结论】该账户高度疑似'卡农'账户（被利用的跑分工具账户）\n\n");
            suggestion.append("【侦查价值评估】\n");
            suggestion.append("✓ 直接资金追查价值：低（非最终受益人）\n");
            suggestion.append("✓ 线索挖掘价值：高（可深挖上游组织）\n");
            suggestion.append("✓ 证据固定价值：中（完善资金链条）\n\n");

            suggestion.append("【针对性工作建议】\n");
            suggestion.append("1. **控制账户持有人**：立即抓捕审讯，防止串供\n");
            suggestion.append("2. **重点审讯方向**：\n");
            suggestion.append("   - 账户被谁使用？如何对接？\n");
            suggestion.append("   - 上线联系方式（微信、QQ、Telegram等）\n");
            suggestion.append("   - 是否认识其他'卡农'？团伙组织结构\n");
            suggestion.append("   - 获利方式及金额\n");
            suggestion.append("3. **电子数据取证**：\n");
            suggestion.append("   - 扣押手机、电脑，恢复通讯记录\n");
            suggestion.append("   - 调取社交软件聊天记录\n");
            suggestion.append("   - 查找跑分平台登录信息\n");
            suggestion.append("4. **关联侦查**：\n");
            suggestion.append("   - 碰撞账户持有人社会关系\n");
            suggestion.append("   - 分析活动轨迹，发现线下见面点\n");
            suggestion.append("5. **深挖上线**：通过该突破口向上追查组织者");
        }
        else if ("中转账户".equals(accountType)) {
            suggestion.append("【研判结论】该账户为跑分中转账户\n\n");
            suggestion.append("【侦查价值评估】\n");
            suggestion.append("✓ 资金通道价值：高（关键中转节点）\n");
            suggestion.append("✓ 网络结构价值：高（连接上下游）\n");
            suggestion.append("✓ 证据固定价值：高（洗钱直接证据）\n\n");

            suggestion.append("【针对性工作建议】\n");
            suggestion.append("1. **资金流向分析**：\n");
            suggestion.append("   - 追溯上游资金来源\n");
            suggestion.append("   - 追踪下游资金去向\n");
            suggestion.append("2. **网络结构分析**：\n");
            suggestion.append("   - 构建完整的资金网络图谱\n");
            suggestion.append("   - 识别关键节点和核心成员\n");
            suggestion.append("3. **账户监控**：\n");
            suggestion.append("   - 持续监控账户活动\n");
            suggestion.append("   - 记录所有交易对手信息\n");
            suggestion.append("4. **适时冻结**：在掌握足够证据后冻结账户");
        }
        else if ("核心成员账户".equals(accountType)) {
            suggestion.append("【研判结论】该账户疑似跑分团伙核心成员账户\n\n");
            suggestion.append("【侦查价值评估】\n");
            suggestion.append("✓ 犯罪组织价值：极高（组织核心）\n");
            suggestion.append("✓ 资金归集价值：高（最终受益人）\n");
            suggestion.append("✓ 证据链价值：极高（主犯证据）\n\n");

            suggestion.append("【针对性工作建议】\n");
            suggestion.append("1. **长期监控**：\n");
            suggestion.append("   - 监控账户所有交易活动\n");
            suggestion.append("   - 记录关联人员信息\n");
            suggestion.append("2. **资金溯源**：\n");
            suggestion.append("   - 追溯所有资金流向\n");
            suggestion.append("   - 分析资金沉淀情况\n");
            suggestion.append("3. **通讯监控**：\n");
            suggestion.append("   - 申请通讯监控许可\n");
            suggestion.append("   - 分析通讯网络结构\n");
            suggestion.append("4. **收网准备**：\n");
            suggestion.append("   - 收集完整证据链\n");
            suggestion.append("   - 制定收网行动计划");
        }
        else {
            suggestion.append("【研判结论】账户类型未明确\n\n");
            suggestion.append("【工作建议】\n");
            suggestion.append("1. 继续收集交易数据\n");
            suggestion.append("2. 扩大时间范围分析\n");
            suggestion.append("3. 结合其他案件信息综合判断");
        }

        analysis.setAccountAnalysisSuggestion(suggestion.toString());
        return analysis;
    }

    // ========== 内部辅助类 ==========

    private static class AccountFeatures {
        private double dailyTxCount;          // 日均交易笔数
        private double nightTxRatio;          // 夜间交易占比
        private double quickTurnoverRatio;    // 快进快出比例
        private BigDecimal totalInflow= BigDecimal.ZERO;       // 总流入金额
        private double amountStddev;          // 交易金额标准差
        private int counterpartyCount;        // 交易对手数量
        private double topCounterpartyRatio;  // 前三大对手交易占比
        private int totalTransactions;        // 总交易笔数

        // Getters and Setters
        public double getDailyTxCount() {
            return dailyTxCount;
        }

        public void setDailyTxCount(double dailyTxCount) {
            this.dailyTxCount = dailyTxCount;
        }

        public double getNightTxRatio() {
            return nightTxRatio;
        }

        public void setNightTxRatio(double nightTxRatio) {
            this.nightTxRatio = nightTxRatio;
        }

        public double getQuickTurnoverRatio() {
            return quickTurnoverRatio;
        }

        public void setQuickTurnoverRatio(double quickTurnoverRatio) {
            this.quickTurnoverRatio = quickTurnoverRatio;
        }

        public BigDecimal getTotalInflow() {
            return totalInflow;
        }

        public void setTotalInflow(BigDecimal totalInflow) {
            this.totalInflow = totalInflow;
        }

        public double getAmountStddev() {
            return amountStddev;
        }

        public void setAmountStddev(double amountStddev) {
            this.amountStddev = amountStddev;
        }

        public int getCounterpartyCount() {
            return counterpartyCount;
        }

        public void setCounterpartyCount(int counterpartyCount) {
            this.counterpartyCount = counterpartyCount;
        }

        public double getTopCounterpartyRatio() {
            return topCounterpartyRatio;
        }

        public void setTopCounterpartyRatio(double topCounterpartyRatio) {
            this.topCounterpartyRatio = topCounterpartyRatio;
        }

        public int getTotalTransactions() {
            return totalTransactions;
        }

        public void setTotalTransactions(int totalTransactions) {
            this.totalTransactions = totalTransactions;
        }
    }

    private static class AccountRiskScoreResult {
        private double accountRiskScore;            // 风险总分（0-100）
        private String accountRiskLevel;             // 风险等级
        private boolean accountSuspectedRunScore;    // 是否疑似跑分账户
        private List<AccountRiskAnalysis.AccountFeatureAnalysis> accountFeatureAnalyses;

        // Getters and Setters
        public double getAccountRiskScore() {
            return accountRiskScore;
        }

        public void setAccountRiskScore(double accountRiskScore) {
            this.accountRiskScore = accountRiskScore;
        }

        public String getAccountRiskLevel() {
            return accountRiskLevel;
        }

        public void setAccountRiskLevel(String accountRiskLevel) {
            this.accountRiskLevel = accountRiskLevel;
        }

        public boolean isAccountSuspectedRunScore() {
            return accountSuspectedRunScore;
        }

        public void setAccountSuspectedRunScore(boolean accountSuspectedRunScore) {
            this.accountSuspectedRunScore = accountSuspectedRunScore;
        }

        public List<AccountRiskAnalysis.AccountFeatureAnalysis> getAccountFeatureAnalyses() {
            return accountFeatureAnalyses;
        }

        public void setAccountFeatureAnalyses(List<AccountRiskAnalysis.AccountFeatureAnalysis> accountFeatureAnalyses) {
            this.accountFeatureAnalyses = accountFeatureAnalyses;
        }
    }
}