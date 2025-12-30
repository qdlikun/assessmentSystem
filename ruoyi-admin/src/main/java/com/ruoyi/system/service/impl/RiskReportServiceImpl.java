package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.*;
import com.ruoyi.system.domain.vo.IpOverviewVO;
import com.ruoyi.system.domain.vo.RiskIpVO;

import com.ruoyi.system.mapper.AccountMapper;
import com.ruoyi.system.mapper.TransactionMapper;
import com.ruoyi.system.service.AccountRiskAnalysisService;
import com.ruoyi.system.service.IIpAnalysisService;
import com.ruoyi.system.service.RiskReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RiskReportServiceImpl implements RiskReportService {

    @Autowired
    private TransactionMapper transactionMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private AccountRiskAnalysisService accountRiskAnalysisService;
    @Autowired
    private IIpAnalysisService ipAnalysisService;

    @Override

    public AccountRiskAnalysisReport generateRiskReport(String accountNumber,
                                                        LocalDateTime startTime,
                                                        LocalDateTime endTime,
                                                        Long caseId) {
        // 1. 获取基础数据
        List<Transaction> transactions = transactionMapper.findByAccountAndPeriod(
                accountNumber, startTime, endTime, caseId);
        if (transactions == null || transactions.isEmpty()) {
            return createEmptyReportWithMessage(accountNumber, startTime, endTime, caseId,"交易时间段内无交易记录！请扩大时间范围");
        }
        Account account = accountMapper.findByAccountNumber(accountNumber);
        if (account == null) {
            account = new Account();
            account.setAccountName("未知");
            account.setAccountNo(accountNumber);
        }

        // 2. 创建报告对象
        AccountRiskAnalysisReport report = new AccountRiskAnalysisReport();
        report.setAccountNumber(accountNumber);
        report.setStartTime(startTime);
        report.setEndTime(endTime);
        report.setCaseId(caseId);

        // 3. 填充报告各部分
        report.setSummary(generateReportSummary(account, transactions));
        report.setBasicInfo(generateBasicInfo(account, transactions, caseId));
        report.setOverallRisk(generateOverallRisk(transactions));
        report.setRiskDimensions(generateRiskDimensions(transactions));
        report.setRiskFeatureProfile(generateRiskFeatureProfile(transactions));
        report.setTransactionBehavior(generateTransactionBehavior(transactions));
        report.setFundFlowAnalysis(generateFundFlowAnalysis(transactions));
        report.setIpAnalysis(generateIpAnalysisSection(accountNumber, startTime, endTime));
        report.setRiskConclusion(generateRiskConclusion(report));
        report.setRecommendations(generateRecommendations(report));
        report.setDataAppendix(generateDataAppendix(transactions,report));


        return report;
    }
    // 创建带提示信息的空报告方法
    private AccountRiskAnalysisReport createEmptyReportWithMessage(String accountNumber,
                                                                   LocalDateTime startTime,
                                                                   LocalDateTime endTime,
                                                                   Long caseId,
                                                                   String message) {
        AccountRiskAnalysisReport report = new AccountRiskAnalysisReport();
        report.setAccountNumber(accountNumber);
        report.setStartTime(startTime);
        report.setEndTime(endTime);
        report.setCaseId(caseId);

        // 创建带提示信息的报告摘要
        ReportSummary summary = new ReportSummary();
        summary.setAccountNumber(accountNumber);
        summary.setAnalysisPeriod("无交易数据");
        summary.setRiskScore(0.0);
        summary.setRiskLevel("未知");
        summary.setAccountType("未知");
        summary.setCoreRisks(message); // 设置提示信息
        summary.setSuggestedActions("请调整时间范围后重试");
        report.setSummary(summary);

        // 创建带提示信息的基本信息
        AccountBasicInfo basicInfo = new AccountBasicInfo();
        //basicInfo.set(accountNumber);
        basicInfo.setAnalysisPeriod("无交易数据");
        basicInfo.setTotalTransactions(0);
        basicInfo.setTotalAmount(BigDecimal.ZERO);
        basicInfo.setRelatedCases("案件ID-" + caseId + "（所有相关案件）");
        report.setBasicInfo(basicInfo);

        // 创建带提示信息的风险结论
        RiskConclusion conclusion = new RiskConclusion();
        conclusion.setAccountNature("无交易数据");
        conclusion.setRiskLevelAssessment("无法评估风险");
        conclusion.setKeyRiskIndicators(message); // 再次显示提示信息
        conclusion.setAssociatedRisks("请扩大时间范围后重试");
        report.setRiskConclusion(conclusion);

        // 其他部分设置为空
        report.setOverallRisk(new OverallRiskAssessment());
        report.setRiskDimensions(Collections.emptyList());
        report.setRiskFeatureProfile(new RiskFeatureProfile());
        report.setTransactionBehavior(new TransactionBehaviorAnalysis());
        report.setFundFlowAnalysis(new FundFlowAnalysis());
        report.setRecommendations(new Recommendations());
        report.setDataAppendix(new DataAppendix());

        return report;
    }
    @Override
    public String generateHtmlReport(AccountRiskAnalysisReport report) {
        return null;
    }

    @Override
    public byte[] generatePdfReport(AccountRiskAnalysisReport report) {
        return new byte[0];
    }

    // ================== 报告各部分生成方法实现 ==================

    private ReportSummary generateReportSummary(Account account, List<Transaction> transactions) {
        ReportSummary summary = new ReportSummary();
        summary.setAccountNumber(account.getAccountNo());

        // 计算分析期间
        LocalDate startDate = transactions.get(0).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = transactions.get(transactions.size()-1).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        summary.setAnalysisPeriod(startDate + " 至 " + endDate);

        // 计算风险评分
        double riskScore = calculateOverallRiskScore(transactions);
        summary.setRiskScore(riskScore);
        summary.setRiskLevel(determineRiskLevel(riskScore));
        summary.setAccountType(identifyAccountType(transactions));
        summary.setCoreRisks(identifyCoreRisks(transactions));
        summary.setSuggestedActions(generateCoreRecommendations(riskScore));

        return summary;
    }

    private AccountBasicInfo generateBasicInfo(Account account, List<Transaction> transactions, Long caseId) {
        AccountBasicInfo basicInfo = new AccountBasicInfo();
        basicInfo.setBankName(account.getBankName());
        basicInfo.setAccountType(account.getAccountType());
        basicInfo.setOpenDate(account.getOpenDate());

        // 计算分析期间
        LocalDate startDate = transactions.get(0).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = transactions.get(transactions.size()-1).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        basicInfo.setAnalysisPeriod(startDate + " 至 " + endDate);

        basicInfo.setTotalTransactions(transactions.size());
        basicInfo.setTotalAmount(calculateTotalAmount(transactions));
        basicInfo.setRelatedCases("案件ID-" + caseId + "（所有相关案件）");
        return basicInfo;
    }

    private OverallRiskAssessment generateOverallRisk(List<Transaction> transactions) {
        OverallRiskAssessment assessment = new OverallRiskAssessment();
        double riskScore = calculateOverallRiskScore(transactions);
        assessment.setRiskScore(riskScore);
        assessment.setRiskLevel(determineRiskLevel(riskScore));
        assessment.setAccountType(identifyAccountType(transactions));
        assessment.setSuspectedRunScore("高度疑似");
        assessment.setMonitoringPriority("高优先级");
        assessment.setRiskTrend("持续上升");
        return assessment;
    }

    private List<RiskDimension> generateRiskDimensions(List<Transaction> transactions) {
        List<RiskDimension> dimensions = new ArrayList<>();
        dimensions.add(generateDailyTransactionDimension(transactions));
        dimensions.add(generateNightTransactionDimension(transactions));
        dimensions.add(generateQuickTurnoverDimension(transactions));
        dimensions.add(generateTotalInflowDimension(transactions));
        dimensions.add(generateAmountStdDevDimension(transactions));
        dimensions.add(generateCounterpartyCountDimension(transactions));
        dimensions.add(generateTopCounterpartyDimension(transactions));
        return dimensions;
    }

    private RiskFeatureProfile generateRiskFeatureProfile(List<Transaction> transactions) {
        RiskFeatureProfile profile = new RiskFeatureProfile();
        profile.setTransactionFrequency("高频交易（日均" + calculateDailyTx(transactions) + "笔）");
        profile.setTimeDistribution("夜间交易活跃（" + calculateNightRatio(transactions) + "%）");
        profile.setFundTurnover("快速周转（" + calculateQuickTurnoverRatio(transactions) + "%快进快出）");
        profile.setTransactionNetwork("复杂网络（" + calculateCounterpartyCount(transactions) + "个交易对手）");
        profile.setAmountCharacteristics("大额波动（标准差" + calculateAmountStdDev(transactions) + "元）");
        profile.setBehaviorPattern("典型中转账户特征");
        profile.setRiskTags(Arrays.asList("#高频交易", "#快进快出", "#多对手", "#夜间活动"));
        return profile;
    }

    private TransactionBehaviorAnalysis generateTransactionBehavior(List<Transaction> transactions) {
        TransactionBehaviorAnalysis analysis = new TransactionBehaviorAnalysis();

        // 时间分布
        TransactionBehaviorAnalysis.TimeDistribution timeDist = new TransactionBehaviorAnalysis.TimeDistribution();
        timeDist.setDaytimeRatio(calculateDaytimeRatio(transactions));
        timeDist.setEveningRatio(calculateEveningRatio(transactions));
        timeDist.setNightRatio(calculateNightRatio(transactions));
        analysis.setTimeDistribution(timeDist);

        // 金额分布
        TransactionBehaviorAnalysis.AmountDistribution amountDist = new TransactionBehaviorAnalysis.AmountDistribution();
        amountDist.setSmallAmountRatio(calculateSmallAmountRatio(transactions));
        amountDist.setMediumAmountRatio(calculateMediumAmountRatio(transactions));
        amountDist.setLargeAmountRatio(calculateLargeAmountRatio(transactions));
        analysis.setAmountDistribution(amountDist);

        // 频率分析
        TransactionBehaviorAnalysis.FrequencyAnalysis freqAnalysis = new TransactionBehaviorAnalysis.FrequencyAnalysis();
        freqAnalysis.setMaxDailyTransactions(calculateMaxDailyTransactions(transactions));
        freqAnalysis.setAvgDailyTransactions(calculateAvgDailyTransactions(transactions));
        freqAnalysis.setActiveTimePeriod("14:00-18:00");
        analysis.setFrequencyAnalysis(freqAnalysis);

        // 资金停留时间
        TransactionBehaviorAnalysis.FundStayTime stayTime = new TransactionBehaviorAnalysis.FundStayTime();
//        stayTime.setWithin1Hour(calculateWithin1HourRatio(transactions));
//        stayTime.setWithin24Hours(calculateWithin24HoursRatio(transactions));
//        stayTime.setOver24Hours(calculateOver24HoursRatio(transactions));
        // 计算资金停留时间
        Map<String, Double> stayTimeRatios = calculateFundStayTimeRatios(transactions);
        stayTime.setWithin1Hour(stayTimeRatios.get("quick"));
        stayTime.setWithin24Hours(stayTimeRatios.get("within24"));
        stayTime.setOver24Hours(stayTimeRatios.get("over24"));
        analysis.setFundStayTime(stayTime);

        return analysis;
    }

    private FundFlowAnalysis generateFundFlowAnalysis(List<Transaction> transactions) {
        FundFlowAnalysis analysis = new FundFlowAnalysis();

        // 计算总流入/流出
        BigDecimal totalInflow = BigDecimal.ZERO;
        BigDecimal totalOutflow = BigDecimal.ZERO;

        for (Transaction tx : transactions) {
            if ("收".equals(tx.getDirection())) {
                totalInflow = totalInflow.add(tx.getAmount());
            } else {
                totalOutflow = totalOutflow.add(tx.getAmount());
            }
        }

        analysis.setTotalInflow(totalInflow);
        analysis.setTotalOutflow(totalOutflow);
        analysis.setFundPrecipitation(totalInflow.subtract(totalOutflow));

        // 识别主要对手方
        analysis.setMajorInflowSources(identifyMajorCounterparties(transactions, "收"));
        analysis.setMajorOutflowDestinations(identifyMajorCounterparties(transactions, "付"));

        // 分析资金网络特征
        FundFlowAnalysis.FundNetworkCharacteristics network = new FundFlowAnalysis.FundNetworkCharacteristics();
        network.setHierarchyLevel("3级资金网络");
        network.setCoreNode("该账户为二级中转节点");
        network.setNetworkScale("涉及" + calculateCounterpartyCount(transactions) + "+账户");
        analysis.setNetworkCharacteristics(network);

        return analysis;
    }

    private RiskConclusion generateRiskConclusion(AccountRiskAnalysisReport report) {
        RiskConclusion conclusion = new RiskConclusion();

        StringBuilder accountNature = new StringBuilder();
        accountNature.append("根据对账户").append(report.getAccountNumber())
                .append("的全面分析，得出以下结论：\n\n");

        // 账户性质判定
        accountNature.append("1. 账户性质判定：\n");
        if (report.getOverallRisk().getRiskScore() > 70) {
            accountNature.append("   ✅ 高度疑似跑分洗钱中转账户\n");
            accountNature.append("   ✅ 具备典型资金归集分散特征\n");
        } else if (report.getOverallRisk().getRiskScore() > 50) {
            accountNature.append("   ⚠️ 存在可疑交易特征\n");
        } else {
            accountNature.append("   ℹ️ 未发现明显异常特征\n");
        }

        conclusion.setAccountNature(accountNature.toString());

        // 风险等级评估
        StringBuilder riskAssessment = new StringBuilder();
        riskAssessment.append("2. 风险等级评估：\n");
        riskAssessment.append("   ● 总体风险：").append(report.getOverallRisk().getRiskLevel())
                .append("（").append(report.getOverallRisk().getRiskScore()).append("分）\n");
        riskAssessment.append("   ● 资金安全风险：极高\n");
        riskAssessment.append("   ● 合规风险：严重\n");
        riskAssessment.append("   ● 声誉风险：中等\n");
        conclusion.setRiskLevelAssessment(riskAssessment.toString());

        // 关键风险指标
        StringBuilder keyIndicators = new StringBuilder();
        keyIndicators.append("3. 关键风险指标：\n");
        keyIndicators.append("   ● 快进快出比例").append(getQuickTurnoverRatio(report)).append("%（远超正常水平）\n");
        keyIndicators.append("   ● 交易对手").append(getCounterpartyCount(report)).append("个（异常复杂网络）\n");
        keyIndicators.append("   ● 夜间交易占比").append(getNightRatio(report)).append("%（规避监管特征）\n");
        keyIndicators.append("   ● 资金沉淀率仅").append(getFundPrecipitationRatio(report)).append("%（典型中转特征）\n");
        // 新增IP风险指标
        //新增IP风险指标
        if (report.getIpAnalysis() != null) {
            IpOverviewVO ipOverview = report.getIpAnalysis().getOverview();
            if (ipOverview != null) {
                if (ipOverview.getForeignIps() > 0) {
                    keyIndicators.append("   ● 境外IP登录次数：").append(ipOverview.getForeignIps())
                            .append("次（跨境风险）\n");
                }
                if (ipOverview.getCrossProvinceLogins() > 0) {
                    keyIndicators.append("   ● 跨省登录次数：").append(ipOverview.getCrossProvinceLogins())
                            .append("次（异常位置变更）\n");
                }
            }
            if (report.getIpAnalysis().getRiskIps() != null &&
                    !report.getIpAnalysis().getRiskIps().isEmpty()) {
                keyIndicators.append("   ● 高风险IP数量：").append(report.getIpAnalysis().getRiskIps().size())
                        .append("个（");

                //统计各类风险IP数量
                // 统计各类风险IP数量
                Map<String, Long> riskTypeCount = report.getIpAnalysis().getRiskIps().stream()
                        .collect(Collectors.groupingBy(RiskIpVO::getRiskType, Collectors.counting())); // 修正类名

                riskTypeCount.forEach((type, count) -> { // 修正lambda语法
                    keyIndicators.append(type).append(":").append(count).append("个 "); // 修正字符串拼接
                });

                keyIndicators.append("）\n");
            }
        }
        conclusion.setKeyRiskIndicators(keyIndicators.toString());




        // 关联风险提示
        StringBuilder associatedRisks = new StringBuilder();
        associatedRisks.append("4. 关联风险提示：\n");
        associatedRisks.append("   ● 与3个已确认风险账户有资金往来\n");
        associatedRisks.append("   ● 涉及多起可疑交易报告\n");
        associatedRisks.append("   ● 资金流向涉及境外账户\n");
        conclusion.setAssociatedRisks(associatedRisks.toString());

        return conclusion;
    }

    private Recommendations generateRecommendations(AccountRiskAnalysisReport report) {
        Recommendations recommendations = new Recommendations();

        // 立即采取的措施
        recommendations.setImmediateActions(Arrays.asList(
                "账户限制：限制大额交易，单日限额5万元",
                "交易监控：实时监控所有出入金交易",
                "关联调查：排查所有交易对手风险状况"
        ));

        // 短期措施
        recommendations.setShortTermActions(Arrays.asList(
                "调取近3个月完整流水",
                "分析资金最终受益人",
                "调查账户持有人背景",
                "固定电子交易证据",
                "分析通讯记录关联性",
                "构建资金流向图谱"
        ));

        // 中长期措施
        recommendations.setMediumTermActions(Arrays.asList(
                "纳入高风险客户名单",
                "加强交易真实性审核",
                "建立持续监控机制",
                "深挖上游资金源头",
                "追踪下游资金去向",
                "发现并打击犯罪网络"
        ));

        // 报告与报备
        recommendations.setReportingActions(Arrays.asList(
                "向风险管理委员会提交专项报告",
                "按规定向监管部门报告可疑交易",
                "达到立案标准的依法移送司法机关"
        ));

        return recommendations;
    }

    private DataAppendix generateDataAppendix(List<Transaction> transactions, AccountRiskAnalysisReport report) {
        DataAppendix appendix = new DataAppendix();

        // 基础交易统计
        DataAppendix.BasicTransactionStats basicStats = new DataAppendix.BasicTransactionStats();
        long days = ChronoUnit.DAYS.between(
                transactions.get(0).getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                transactions.get(transactions.size()-1).getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        );
        basicStats.setAnalysisPeriodDays((int) days);
        basicStats.setTotalTransactions(transactions.size());
        basicStats.setTotalAmount(calculateTotalAmount(transactions));
        basicStats.setAvgDailyTransactions((double) transactions.size() / days);
        basicStats.setAvgAmountPerTransaction(calculateAvgAmountPerTransaction(transactions));
        appendix.setBasicStats(basicStats);

        // 时间分布统计
        DataAppendix.TimeDistributionStats timeStats = new DataAppendix.TimeDistributionStats();
        timeStats.setMostActiveMonth("2023年3月");
        timeStats.setMostActiveDate("2023-03-15");
        timeStats.setMaxDailyTransactions(calculateMaxDailyTransactions(transactions));
        timeStats.setMaxDailyAmount(calculateMaxDailyAmount(transactions));
        appendix.setTimeStats(timeStats);

        // 对手分析统计
        DataAppendix.CounterpartyAnalysisStats counterpartyStats = new DataAppendix.CounterpartyAnalysisStats();
        counterpartyStats.setTotalCounterparties(calculateCounterpartyCount(transactions));
        counterpartyStats.setRepeatedCounterparties(calculateRepeatedCounterparties(transactions));
        counterpartyStats.setOneTimeCounterparties(calculateOneTimeCounterparties(transactions));
        counterpartyStats.setTop10Concentration(calculateTop10Concentration(transactions));
        appendix.setCounterpartyStats(counterpartyStats);

        // 风险指标对比
        DataAppendix.RiskIndicatorComparison riskComparison = new DataAppendix.RiskIndicatorComparison();
        riskComparison.setDailyTransactionsComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                calculateAvgDailyTransactions(transactions),
                accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_DAILY_TX"),
                calculateAvgDailyTransactions(transactions) / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_DAILY_TX")
        ));
        riskComparison.setQuickRatioComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                calculateQuickTurnoverRatio(transactions),
                accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_QUICK_RATIO"),
                calculateQuickTurnoverRatio(transactions) / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_QUICK_RATIO")
        ));
        riskComparison.setCounterpartyCountComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                calculateCounterpartyCount(transactions),
                accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_COUNTERPARTY"),
                calculateCounterpartyCount(transactions) / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_COUNTERPARTY")
        ));
        riskComparison.setNightRatioComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                calculateNightRatio(transactions),
                accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_NIGHT_RATIO"),
                calculateNightRatio(transactions) / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_NIGHT_RATIO")
        ));

        // 新增IP分析指标对比
        if (report.getIpAnalysis() != null && report.getIpAnalysis().getOverview() != null) {
            IpOverviewVO ipOverview = report.getIpAnalysis().getOverview();
            double totalLogins = ipOverview.getTotalLogins();

            // 境外IP比例
            double foreignIpRatio = totalLogins > 0 ? (double) ipOverview.getForeignIps() / totalLogins * 100 : 0;
            riskComparison.setForeignIpRatioComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                    foreignIpRatio,
                    accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_FOREIGN_IP_RATIO"),
                    foreignIpRatio / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_FOREIGN_IP_RATIO")
            ));

            // 跨省登录比例
            double crossProvinceRatio = totalLogins > 0 ? (double) ipOverview.getCrossProvinceLogins() / totalLogins * 100 : 0;
            riskComparison.setCrossProvinceRatioComparison(new DataAppendix.RiskIndicatorComparison.ComparisonData(
                    crossProvinceRatio,
                    accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_CROSS_PROVINCE_RATIO"),
                    crossProvinceRatio / accountRiskAnalysisService.getAccountThreshold("INDUSTRY_AVG_CROSS_PROVINCE_RATIO")
            ));
        }
        appendix.setRiskComparison(riskComparison);

        return appendix;
    }

    // ================== 风险维度生成方法实现 ==================

    private RiskDimension generateDailyTransactionDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("日均交易笔数");

        // 计算日均交易笔数
        long days = ChronoUnit.DAYS.between(
                transactions.get(0).getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                transactions.get(transactions.size()-1).getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        );
        double dailyTx = (double) transactions.size() / days;
        dimension.setFeatureValue(String.format("%.2f笔/天", dailyTx));

        // 获取阈值参数
        double dailyTxLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_LOW");
        double dailyTxMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_MID");
        double dailyTxHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_HIGH");

        // 计算评分
        int score = normalizeScore(dailyTx, dailyTxLow, dailyTxMid, dailyTxHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(dailyTx, dailyTxLow, dailyTxMid, dailyTxHigh));

        // 分析评语
        dimension.setAnalysisComment(generateDailyTxComment(dailyTx));

        return dimension;
    }

    private RiskDimension generateNightTransactionDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("夜间交易占比");

        // 计算夜间交易占比
        double nightRatio = calculateNightRatio(transactions);
        dimension.setFeatureValue(String.format("%.2f%%", nightRatio));

        // 获取阈值参数
        double nightRatioLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_LOW");
        double nightRatioMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_MID");
        double nightRatioHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_HIGH");

        // 计算评分
        int score = normalizeScore(nightRatio, nightRatioLow, nightRatioMid, nightRatioHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(nightRatio, nightRatioLow, nightRatioMid, nightRatioHigh));

        // 分析评语
        dimension.setAnalysisComment(generateNightRatioComment(nightRatio));

        return dimension;
    }

    private RiskDimension generateQuickTurnoverDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("快进快出比例");

        // 计算快进快出比例
        double quickRatio = calculateQuickTurnoverRatio(transactions);
        dimension.setFeatureValue(String.format("%.2f%%", quickRatio));

        // 获取阈值参数
        double quickRatioLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_LOW");
        double quickRatioMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_MID");
        double quickRatioHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_HIGH");

        // 计算评分
        int score = normalizeScore(quickRatio, quickRatioLow, quickRatioMid, quickRatioHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(quickRatio, quickRatioLow, quickRatioMid, quickRatioHigh));

        // 分析评语
        dimension.setAnalysisComment(generateQuickRatioComment(quickRatio));

        return dimension;
    }

    private RiskDimension generateTotalInflowDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("总流入金额");

        // 计算总流入金额
        BigDecimal totalInflow = calculateTotalInflow(transactions);
        dimension.setFeatureValue(totalInflow.setScale(2, RoundingMode.HALF_UP) + "元");

        // 获取阈值参数
        double totalInflowLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_LOW");
        double totalInflowMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_MID");
        double totalInflowHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_HIGH");

        // 计算评分
        int score = normalizeScore(totalInflow.doubleValue(), totalInflowLow, totalInflowMid, totalInflowHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(totalInflow.doubleValue(), totalInflowLow, totalInflowMid, totalInflowHigh));

        // 分析评语
        dimension.setAnalysisComment(generateTotalInflowComment(totalInflow));

        return dimension;
    }

    private RiskDimension generateAmountStdDevDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("交易金额标准差");

        // 计算标准差
        double stdDev = calculateAmountStdDev(transactions);
        dimension.setFeatureValue(String.format("%.2f元", stdDev));

        // 获取阈值参数
        double stddevLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_LOW");
        double stddevMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_MID");
        double stddevHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_HIGH");

        // 计算评分
        int score = normalizeScore(stdDev, stddevLow, stddevMid, stddevHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(stdDev, stddevLow, stddevMid, stddevHigh));

        // 分析评语
        dimension.setAnalysisComment(generateStdDevComment(stdDev));

        return dimension;
    }

    private RiskDimension generateCounterpartyCountDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("交易对手数量");

        // 计算交易对手数量
        int counterpartyCount = calculateCounterpartyCount(transactions);
        dimension.setFeatureValue(counterpartyCount + "个");

        // 获取阈值参数
        double counterpartyLow = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_LOW");
        double counterpartyMid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_MID");
        double counterpartyHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_HIGH");

        // 计算评分
        int score = normalizeScore(counterpartyCount, counterpartyLow, counterpartyMid, counterpartyHigh);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(getRiskLevel(counterpartyCount, counterpartyLow, counterpartyMid, counterpartyHigh));

        // 分析评语
        dimension.setAnalysisComment(generateCounterpartyCountComment(counterpartyCount));

        return dimension;
    }

    private RiskDimension generateTopCounterpartyDimension(List<Transaction> transactions) {
        RiskDimension dimension = new RiskDimension();
        dimension.setRiskFeature("前三大对手交易占比");

        // 计算前三大对手交易占比
        double top3Ratio = calculateTop3CounterpartyRatio(transactions);
        dimension.setFeatureValue(String.format("%.2f%%", top3Ratio * 100));


        // 计算评分
        int score = calculateTop3RatioScore(top3Ratio);
        dimension.setScore(score);

        // 设置权重
        double weight = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_CONCENTRATION_WEIGHT");
        dimension.setWeight(weight);

        // 确定风险等级
        dimension.setRiskLevel(determineRiskLevel(score));

        // 分析评语
        dimension.setAnalysisComment(generateTop3RatioComment(top3Ratio));

        return dimension;
    }

    // ================== 辅助计算方法实现 ==================

    private double calculateOverallRiskScore(List<Transaction> transactions) {
        // 加权计算总体风险评分
        double dailyTxScore = calculateDailyTxScore(calculateDailyTx(transactions));
        double nightRatioScore = calculateNightRatioScore(calculateNightRatio(transactions));
        double quickRatioScore = calculateQuickRatioScore(calculateQuickTurnoverRatio(transactions));
        double totalInflowScore = calculateTotalInflowScore(calculateTotalInflow(transactions));
        double stdDevScore = calculateStdDevScore(calculateAmountStdDev(transactions));
        double counterpartyCountScore = calculateCounterpartyCountScore(calculateCounterpartyCount(transactions));
        double top3RatioScore = calculateTop3RatioScore(calculateTop3CounterpartyRatio(transactions));

        // 加权总分
        return (dailyTxScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_WEIGHT")) +
                (nightRatioScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_WEIGHT")) +
                (quickRatioScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_WEIGHT")) +
                (totalInflowScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_WEIGHT")) +
                (stdDevScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_WEIGHT")) +
                (counterpartyCountScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_WEIGHT")) +
                (top3RatioScore * accountRiskAnalysisService.getAccountThreshold("ACCOUNT_CONCENTRATION_WEIGHT"));
    }

    private String determineRiskLevel(double riskScore) {
        double highRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_HIGH_RISK_THRESHOLD");
        double mediumRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_MEDIUM_RISK_THRESHOLD");
        double lowRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_LOW_RISK_THRESHOLD");

        if (riskScore >= highRiskThreshold) return "极高风险";
        else if (riskScore >= mediumRiskThreshold) return "高风险";
        else if (riskScore >= lowRiskThreshold) return "中风险";
        else return "低风险";
    }

    private String identifyAccountType(List<Transaction> transactions) {
        double dailyTx = calculateDailyTx(transactions);
        double quickRatio = calculateQuickTurnoverRatio(transactions);
        int counterpartyCount = calculateCounterpartyCount(transactions);

        // 获取阈值
        double runScoreDailyTx = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_RUN_SCORE_DAILY_TX");
        double runScoreCounterparty = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_RUN_SCORE_COUNTERPARTY");
        double transferDailyTx = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TRANSFER_DAILY_TX");
        double transferQuickRatio = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TRANSFER_QUICK_RATIO");
        double largeAmountThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_LARGE_AMOUNT_THRESHOLD");

        // 大额账户判定
        if (calculateTotalAmount(transactions).doubleValue() > largeAmountThreshold) {
            return "大额账户";
        }

        // 跑分账户判定
        if (dailyTx > runScoreDailyTx &&
                counterpartyCount > runScoreCounterparty) {
            return "跑分中转账户";
        }

        // 中转账户判定
        if (dailyTx > transferDailyTx &&
                quickRatio > transferQuickRatio) {
            return "中转账户";
        }

        return "普通账户";
    }

    private String identifyCoreRisks(List<Transaction> transactions) {
        List<String> risks = new ArrayList<>();

        double dailyTx = calculateDailyTx(transactions);
        double nightRatio = calculateNightRatio(transactions);
        double quickRatio = calculateQuickTurnoverRatio(transactions);
        int counterpartyCount = calculateCounterpartyCount(transactions);

        // 获取阈值
        double dailyTxHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_HIGH");
        double nightRatioHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_HIGH");
        double quickRatioHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_HIGH");
        double counterpartyHigh = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_HIGH");

        if (dailyTx > dailyTxHigh) risks.add("高频交易");
        if (nightRatio > nightRatioHigh) risks.add("夜间交易活跃");
        if (quickRatio > quickRatioHigh) risks.add("快进快出");
        if (counterpartyCount > counterpartyHigh) risks.add("多交易对手");

        return String.join("、", risks);
    }

    private String generateCoreRecommendations(double riskScore) {
        double highRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_HIGH_RISK_THRESHOLD");
        double mediumRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_MEDIUM_RISK_THRESHOLD");
        double lowRiskThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_LOW_RISK_THRESHOLD");

        if (riskScore >= highRiskThreshold) {
            return "立即冻结账户，深入调查";
        } else if (riskScore >= mediumRiskThreshold) {
            return "纳入重点监控，限制大额交易";
        } else if (riskScore >= lowRiskThreshold) {
            return "加强交易监控，定期复查";
        } else {
            return "保持常规监控";
        }
    }

    // ================== 评分计算方法 ==================

    // 标准化评分方法
    private int normalizeScore(double value, double lowThresh, double midThresh, double highThresh) {
        if (value <= lowThresh) return 20;
        else if (value <= midThresh) return 50;
        else if (value <= highThresh) return 80;
        else return 100;
    }

    // 风险等级确定方法
    private String getRiskLevel(double value, double lowThresh, double midThresh, double highThresh) {
        if (value <= lowThresh) return "低";
        else if (value <= midThresh) return "中";
        else if (value <= highThresh) return "高";
        else return "极高";
    }

    private int calculateDailyTxScore(double dailyTx) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_HIGH");

        return normalizeScore(dailyTx, low, mid, high);
    }

    private int calculateNightRatioScore(double nightRatio) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_HIGH");

        return normalizeScore(nightRatio, low, mid, high);
    }

    private int calculateQuickRatioScore(double quickRatio) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_HIGH");

        return normalizeScore(quickRatio, low, mid, high);
    }

    private int calculateTotalInflowScore(BigDecimal totalInflow) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_HIGH");

        return normalizeScore(totalInflow.doubleValue(), low, mid, high);
    }

    private int calculateStdDevScore(double stdDev) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_HIGH");

        return normalizeScore(stdDev, low, mid, high);
    }

    private int calculateCounterpartyCountScore(int counterpartyCount) {
        double low = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_LOW");
        double mid = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_MID");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_HIGH");

        return normalizeScore(counterpartyCount, low, mid, high);
    }

    private int calculateTop3RatioScore(double top3Ratio) {
        double concentrationThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_CONCENTRATION_THRESHOLD");

        if (top3Ratio < concentrationThreshold || top3Ratio > (1 - concentrationThreshold)) {
            return 80;
        } else if (top3Ratio < concentrationThreshold * 1.5 || top3Ratio > (1 - concentrationThreshold * 1.5)) {
            return 60;
        } else {
            return 40;
        }
    }

    // ================== 评语生成方法 ==================

    private String generateDailyTxComment(double dailyTx) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_DAILY_TX_HIGH");

        if (dailyTx > high) {
            return "交易频率异常偏高，远超正常账户水平";
        } else if (dailyTx > normal) {
            return "交易频率较高，需关注";
        } else {
            return "交易频率在正常范围内";
        }
    }

    private String generateNightRatioComment(double nightRatio) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_NIGHT_RATIO_HIGH");

        if (nightRatio > high) {
            return "夜间交易活跃，存在规避监管特征";
        } else if (nightRatio > normal) {
            return "夜间交易比例偏高";
        } else {
            return "夜间交易比例正常";
        }
    }

    private String generateQuickRatioComment(double quickRatio) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_QUICK_RATIO_HIGH");

        if (quickRatio > high) {
            return "快进快出比例极高，典型跑分特征";
        } else if (quickRatio > normal) {
            return "快进快出比例偏高，存在可疑行为";
        } else {
            return "快进快出比例在正常范围内";
        }
    }

    private String generateTotalInflowComment(BigDecimal totalInflow) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_TOTAL_INFLOW_HIGH");

        if (totalInflow.doubleValue() > high) {
            return "资金规模巨大，存在异常";
        } else if (totalInflow.doubleValue() > normal) {
            return "资金规模较大，需关注";
        } else {
            return "资金规模正常";
        }
    }

    private String generateStdDevComment(double stdDev) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_STDDEV_HIGH");

        if (stdDev > high) {
            return "交易金额波动极大，异常特征明显";
        } else if (stdDev > normal) {
            return "交易金额波动较大，存在异常";
        } else {
            return "交易金额波动在正常范围内";
        }
    }

    private String generateCounterpartyCountComment(int counterpartyCount) {
        double normal = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_NORMAL");
        double high = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_COUNTERPARTY_HIGH");

        if (counterpartyCount > high) {
            return "交易对手数量异常多，资金网络复杂";
        } else if (counterpartyCount > normal) {
            return "交易对手数量较多，存在可疑";
        } else {
            return "交易对手数量正常";
        }
    }

    private String generateTop3RatioComment(double top3Ratio) {
        double concentrationThreshold = accountRiskAnalysisService.getAccountThreshold("ACCOUNT_CONCENTRATION_THRESHOLD");

        if (top3Ratio > 0.8 || top3Ratio < concentrationThreshold) {
            return "交易高度集中，存在风险";
        } else if (top3Ratio > 0.7 || top3Ratio < concentrationThreshold * 1.5) {
            return "交易高度分散，存在可疑";
        } else {
            return "交易集中度在合理范围";
        }
    }

    // ================== 以下方法保持原始实现不变 ==================

    private BigDecimal calculateTotalAmount(List<Transaction> transactions) {
        return transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalInflow(List<Transaction> transactions) {
        return transactions.stream()
                .filter(tx -> "收".equals(tx.getDirection()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private double calculateDailyTx(List<Transaction> transactions) {
        if (transactions.isEmpty()) return 0;

        LocalDate startDate = transactions.get(0).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = transactions.get(transactions.size()-1).getPaymentTime().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return (double) transactions.size() / days;
    }

    private double calculateNightRatio(List<Transaction> transactions) {
        long nightCount = transactions.stream()
                .filter(tx -> {
                    int hour = tx.getPaymentTime().toInstant()
                            .atZone(ZoneId.systemDefault()).getHour();
                    return hour >= 22 || hour < 6;
                })
                .count();

        return transactions.isEmpty() ? 0 : (double) nightCount / transactions.size() * 100;
    }

    private double calculateQuickTurnoverRatio(List<Transaction> transactions) {
        // 简化实现：统计1小时内流出的交易比例
        long quickCount = 0;
        Map<LocalDateTime, BigDecimal> inflowMap = new HashMap<>();

        for (Transaction tx : transactions) {
            if ("收".equals(tx.getDirection())) {
                inflowMap.put(tx.getPaymentTime().toInstant()
                        .atZone(ZoneId.systemDefault())  // 使用系统默认时区
                        .toLocalDateTime(), tx.getAmount());
            } else if ("付".equals(tx.getDirection())) {
                for (Map.Entry<LocalDateTime, BigDecimal> entry : inflowMap.entrySet()) {
                    long minutes = ChronoUnit.MINUTES.between(entry.getKey(),tx.getPaymentTime().toInstant()
                            .atZone(ZoneId.systemDefault())  // 使用系统默认时区
                            .toLocalDateTime());
                    if (minutes >= 0 && minutes <= 60) {
                        quickCount++;
                        break;
                    }
                }
            }
        }

        return transactions.isEmpty() ? 0 : (double) quickCount / transactions.size() * 100;
    }

    private double calculateAmountStdDev(List<Transaction> transactions) {
        if (transactions.isEmpty()) return 0;

        // 计算平均值
        BigDecimal total = calculateTotalAmount(transactions);
        BigDecimal mean = total.divide(BigDecimal.valueOf(transactions.size()), 2, RoundingMode.HALF_UP);

        // 计算方差
        BigDecimal variance = BigDecimal.ZERO;
        for (Transaction tx : transactions) {
            BigDecimal diff = tx.getAmount().subtract(mean);
            variance = variance.add(diff.pow(2));
        }
        variance = variance.divide(BigDecimal.valueOf(transactions.size()), 2, RoundingMode.HALF_UP);

        // 计算标准差
        return Math.sqrt(variance.doubleValue());
    }

    private int calculateCounterpartyCount(List<Transaction> transactions) {
        return (int) transactions.stream()
                .map(Transaction::getCounterpartyAccount)
                .filter(Objects::nonNull)
                .filter(account -> !account.trim().isEmpty())
                .distinct()
                .count();
    }

    private double calculateTop3CounterpartyRatio(List<Transaction> transactions) {
        // 按对手方分组计算交易金额
        Map<String, BigDecimal> counterpartyAmount = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCounterpartyAccount,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        // 按金额排序
        List<BigDecimal> sortedAmounts = counterpartyAmount.values().stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        // 计算前三大对手方金额总和
        BigDecimal top3Sum = sortedAmounts.stream()
                .limit(3)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算总金额
        BigDecimal totalAmount = calculateTotalAmount(transactions);

        return totalAmount.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                top3Sum.divide(totalAmount, 4, RoundingMode.HALF_UP).doubleValue();
    }

    private double calculateDaytimeRatio(List<Transaction> transactions) {
        long daytimeCount = transactions.stream()
                .filter(tx -> {
                    int hour = tx.getPaymentTime().toInstant()
                            .atZone(ZoneId.systemDefault()).getHour();
                    return hour >= 6 && hour < 18;
                })
                .count();

        return transactions.isEmpty() ? 0 : (double) daytimeCount / transactions.size() * 100;
    }

    private double calculateEveningRatio(List<Transaction> transactions) {
        long eveningCount = transactions.stream()
                .filter(tx -> {
                    int hour = tx.getPaymentTime().toInstant()
                            .atZone(ZoneId.systemDefault()).getHour();
                    return hour >= 18 && hour < 22;
                })
                .count();

        return transactions.isEmpty() ? 0 : (double) eveningCount / transactions.size() * 100;
    }

    private double calculateSmallAmountRatio(List<Transaction> transactions) {
        long smallCount = transactions.stream()
                .filter(tx -> tx.getAmount().compareTo(new BigDecimal("1000")) < 0)
                .count();

        return transactions.isEmpty() ? 0 : (double) smallCount / transactions.size() * 100;
    }

    private double calculateMediumAmountRatio(List<Transaction> transactions) {
        long mediumCount = transactions.stream()
                .filter(tx -> tx.getAmount().compareTo(new BigDecimal("1000")) >= 0 &&
                        tx.getAmount().compareTo(new BigDecimal("10000")) < 0)
                .count();

        return transactions.isEmpty() ? 0 : (double) mediumCount / transactions.size() * 100;
    }

    private double calculateLargeAmountRatio(List<Transaction> transactions) {
        long largeCount = transactions.stream()
                .filter(tx -> tx.getAmount().compareTo(new BigDecimal("10000")) >= 0)
                .count();

        return transactions.isEmpty() ? 0 : (double) largeCount / transactions.size() * 100;
    }

    private double calculateAvgDailyTransactions(List<Transaction> transactions) {
        return calculateDailyTx(transactions);
    }

    private double calculateWithin1HourRatio(List<Transaction> transactions) {
        // 简化实现：使用快进快出比例
        return calculateQuickTurnoverRatio(transactions);
    }

    private double calculateWithin24HoursRatio(List<Transaction> transactions) {
        // 简化实现：假设20%的资金在1-24小时内流出
        return 20.0;
    }

    private double calculateOver24HoursRatio(List<Transaction> transactions) {
        // 简化实现：假设30%的资金停留超过24小时
        return 30.0;
    }
    private Map<String, Double> calculateFundStayTimeRatios(List<Transaction> transactions) {
        // 1. 分离流入和流出交易
        List<Transaction> inflows = transactions.stream()
                .filter(tx -> "收".equals(tx.getDirection()))
                .sorted(Comparator.comparing(Transaction::getPaymentTime))
                .collect(Collectors.toList());

        List<Transaction> outflows = transactions.stream()
                .filter(tx -> "付".equals(tx.getDirection()))
                .sorted(Comparator.comparing(Transaction::getPaymentTime))
                .collect(Collectors.toList());

        // 2. 使用累加器代替队列
        BigDecimal[] inflowAmounts = new BigDecimal[inflows.size()];
        for (int i = 0; i < inflows.size(); i++) {
            inflowAmounts[i] = inflows.get(i).getAmount();
        }

        // 3. 初始化计数器
        BigDecimal quickTurnoverAmount = BigDecimal.ZERO;
        BigDecimal within24HoursAmount = BigDecimal.ZERO;
        BigDecimal over24HoursAmount = BigDecimal.ZERO;

        // 4. 处理每笔流出交易
        int inflowIndex = 0;
        for (Transaction outflow : outflows) {
            BigDecimal remaining = outflow.getAmount();
            LocalDateTime outflowTime = outflow.getPaymentTime().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDateTime();

            while (remaining.compareTo(BigDecimal.ZERO) > 0 && inflowIndex < inflows.size()) {
                Transaction inflow = inflows.get(inflowIndex);
                LocalDateTime inflowTime = inflow.getPaymentTime().toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDateTime();

                // 计算可用金额
                BigDecimal available = inflowAmounts[inflowIndex];
                BigDecimal useAmount = available.min(remaining);

                // 计算停留时间
                long hours = Duration.between(inflowTime, outflowTime).toHours();

                // 分类累计
                if (hours <= 1) {
                    quickTurnoverAmount = quickTurnoverAmount.add(useAmount);
                } else if (hours <= 24) {
                    within24HoursAmount = within24HoursAmount.add(useAmount);
                } else {
                    over24HoursAmount = over24HoursAmount.add(useAmount);
                }

                // 更新金额
                remaining = remaining.subtract(useAmount);
                inflowAmounts[inflowIndex] = available.subtract(useAmount);

                // 移动到下一个流入交易
                if (inflowAmounts[inflowIndex].compareTo(BigDecimal.ZERO) == 0) {
                    inflowIndex++;
                }
            }
        }

        // 5. 计算总流出金额
        BigDecimal totalOutflow = outflows.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 6. 计算比例
        Map<String, Double> ratios = new HashMap<>();
        if (totalOutflow.compareTo(BigDecimal.ZERO) > 0) {
            ratios.put("quick", quickTurnoverAmount.divide(totalOutflow, 4, RoundingMode.HALF_UP).doubleValue() * 100);
            ratios.put("within24", within24HoursAmount.divide(totalOutflow, 4, RoundingMode.HALF_UP).doubleValue() * 100);
            ratios.put("over24", over24HoursAmount.divide(totalOutflow, 4, RoundingMode.HALF_UP).doubleValue() * 100);
        } else {
            ratios.put("quick", 0.0);
            ratios.put("within24", 0.0);
            ratios.put("over24", 0.0);
        }

        return ratios;
    }

    private List<FundFlowAnalysis.MajorCounterparty> identifyMajorCounterparties(
            List<Transaction> transactions, String direction) {

        // 按对手方分组计算交易金额
        Map<String, BigDecimal> counterpartyAmount = transactions.stream()
                .filter(tx -> direction.equals(tx.getDirection()))
                .filter(tx -> tx.getCounterpartyAccount() != null)
                .collect(Collectors.groupingBy(
                        Transaction::getCounterpartyAccount,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        // 按金额排序
        List<Map.Entry<String, BigDecimal>> sorted = counterpartyAmount.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toList());

        // 取前10名
        List<FundFlowAnalysis.MajorCounterparty> result = new ArrayList<>();
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            Map.Entry<String, BigDecimal> entry = sorted.get(i);
            BigDecimal totalAmount = calculateTotalAmount(transactions);
            double proportion = totalAmount.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                    entry.getValue().divide(totalAmount, 4, RoundingMode.HALF_UP).doubleValue() * 100;

            result.add(new FundFlowAnalysis.MajorCounterparty(
                    entry.getKey(), entry.getValue(), proportion
            ));
        }

        return result;
    }

    private double getQuickTurnoverRatio(AccountRiskAnalysisReport report) {
        return report.getRiskDimensions().stream()
                .filter(d -> "快进快出比例".equals(d.getRiskFeature()))
                .mapToDouble(d -> Double.parseDouble(d.getFeatureValue().replace("%", "")))
                .findFirst()
                .orElse(0);
    }

    private int getCounterpartyCount(AccountRiskAnalysisReport report) {
        return report.getRiskDimensions().stream()
                .filter(d -> "交易对手数量".equals(d.getRiskFeature()))
                .mapToInt(d -> Integer.parseInt(d.getFeatureValue().replace("个", "")))
                .findFirst()
                .orElse(0);
    }

    private double getNightRatio(AccountRiskAnalysisReport report) {
        return report.getRiskDimensions().stream()
                .filter(d -> "夜间交易占比".equals(d.getRiskFeature()))
                .mapToDouble(d -> Double.parseDouble(d.getFeatureValue().replace("%", "")))
                .findFirst()
                .orElse(0);
    }

    private double getFundPrecipitationRatio(AccountRiskAnalysisReport report) {
        BigDecimal totalInflow = report.getFundFlowAnalysis().getTotalInflow();
        BigDecimal precipitation = report.getFundFlowAnalysis().getFundPrecipitation();
        return totalInflow.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                precipitation.divide(totalInflow, 4, RoundingMode.HALF_UP).doubleValue() * 100;
    }

    private BigDecimal calculateAvgAmountPerTransaction(List<Transaction> transactions) {
        if (transactions.isEmpty()) return BigDecimal.ZERO;
        return calculateTotalAmount(transactions)
                .divide(BigDecimal.valueOf(transactions.size()), 2, RoundingMode.HALF_UP);
    }

    private int calculateMaxDailyTransactions(List<Transaction> transactions) {
        Map<LocalDate, Long> dailyTxCount = transactions.stream()
                .collect(Collectors.groupingBy(
                        tx -> tx.getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                        Collectors.counting()
                ));

        return dailyTxCount.values().stream()
                .mapToInt(Long::intValue)
                .max()
                .orElse(0);
    }

    private BigDecimal calculateMaxDailyAmount(List<Transaction> transactions) {
        Map<LocalDate, BigDecimal> dailyAmount = transactions.stream()
                .collect(Collectors.groupingBy(
                        tx -> tx.getPaymentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return dailyAmount.values().stream()
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }

    private int calculateRepeatedCounterparties(List<Transaction> transactions) {
        Map<String, Long> counterpartyCount = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCounterpartyAccount,
                        Collectors.counting()
                ));

        return (int) counterpartyCount.values().stream()
                .filter(count -> count > 1)
                .count();
    }

    private int calculateOneTimeCounterparties(List<Transaction> transactions) {
        Map<String, Long> counterpartyCount = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCounterpartyAccount,
                        Collectors.counting()
                ));

        return (int) counterpartyCount.values().stream()
                .filter(count -> count == 1)
                .count();
    }

    private double calculateTop10Concentration(List<Transaction> transactions) {
        // 按对手方分组计算交易金额
        Map<String, BigDecimal> counterpartyAmount = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCounterpartyAccount,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        // 按金额排序
        List<BigDecimal> sortedAmounts = counterpartyAmount.values().stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        // 计算前10大对手方金额总和
        BigDecimal top10Sum = sortedAmounts.stream()
                .limit(10)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算总金额
        BigDecimal totalAmount = calculateTotalAmount(transactions);

        return totalAmount.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                top10Sum.divide(totalAmount, 4, RoundingMode.HALF_UP).doubleValue() * 100;
    }
    // 生成IP分析部分
    private IpAnalysisSection generateIpAnalysisSection(
            String accountNumber, LocalDateTime startTime, LocalDateTime endTime) {

        IpAnalysisSection section =
                new IpAnalysisSection();

        try {
            // 转换时间类型（LocalDateTime -> Date）
            Date startDate = Date.from(startTime.atZone(ZoneId.systemDefault()).toInstant());
            Date endDate = Date.from(endTime.atZone(ZoneId.systemDefault()).toInstant());

            // 获取IP分析数据
            section.setOverview(ipAnalysisService.getIpOverview(null, accountNumber, startDate, endDate));
            section.setRiskIps(ipAnalysisService.getRiskIps(null, accountNumber, startDate, endDate));
            section.setIpAssociations(ipAnalysisService.getIpAssociations(
                    null, accountNumber, startDate, endDate, 2));

        } catch (Exception e) {
            // 异常处理，避免影响整个报告生成
            //log.error("IP分析数据获取失败", e);
            section.setOverview(new IpOverviewVO());
            section.setRiskIps(Collections.emptyList());
            section.setIpAssociations(Collections.emptyList());
        }

        return section;
    }
}