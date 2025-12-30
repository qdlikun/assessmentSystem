<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>账户风险分析报告</title>
    <style>
        /* 添加缺失的样式定义 */
        .section-title {
            font-size: 18px;
            font-weight: bold;
            margin-bottom: 15px;
            padding-bottom: 10px;
            border-bottom: 2px solid #409EFF;
            color: #303133;
        }

        .basic-info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 15px;
            margin: 15px 0;
        }

        /* 其他样式保持不变 */
        body {
            font-family: "Microsoft YaHei", sans-serif;
            line-height: 1.6;
            color: #333;
            max-width: 1000px;
            margin: 0 auto;
            padding: 20px;
        }

        .report-section {
            margin-bottom: 30px;
            page-break-inside: avoid;
        }

        .subsection-title {
            font-size: 16px;
            font-weight: bold;
            margin: 20px 0 10px;
            color: #606266;
        }

        .executive-summary {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
            border-left: 4px solid #409EFF;
            margin-bottom: 25px;
        }

        .info-item {
            padding: 10px;
            border: 1px solid #ebeef5;
            border-radius: 4px;
            background: #fafafa;
        }

        .risk-dimension-table {
            width: 100%;
            border-collapse: collapse;
            margin: 15px 0;
        }

        .risk-dimension-table th,
        .risk-dimension-table td {
            padding: 12px 15px;
            border: 1px solid #ebeef5;
            text-align: left;
        }

        .risk-dimension-table th {
            background: #f5f7fa;
            font-weight: bold;
        }

        .feature-profile {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 15px;
            margin: 15px 0;
        }

        .feature-item {
            padding: 15px;
            border: 1px solid #ebeef5;
            border-radius: 6px;
            background: #fff;
        }

        .conclusion-box {
            background: #fff3cd;
            border: 1px solid #ffeaa7;
            border-radius: 6px;
            padding: 20px;
            margin: 20px 0;
        }

        .recommendations-list {
            margin: 15px 0;
        }

        .recommendation-item {
            margin-bottom: 10px;
            padding-left: 20px;
        }

        .appendix-table {
            width: 100%;
            border-collapse: collapse;
            margin: 15px 0;
        }

        .appendix-table th,
        .appendix-table td {
            padding: 10px 15px;
            border: 1px solid #ebeef5;
            text-align: center;
        }

        /* 长文本自动换行 */
        .analysis-comment {
            white-space: pre-wrap;
            word-break: break-word;
        }

        /* 响应式设计 */
        @media (max-width: 768px) {
            .risk-dimension-table {
                display: block;
                overflow-x: auto;
            }

            .feature-profile {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
<!-- 报告头 -->
<div class="report-header" style="text-align: center; margin-bottom: 30px;">
    <h1 style="color: #303133; margin-bottom: 10px;">账户风险分析报告</h1>
    <div style="color: #606266; font-size: 14px;">
        生成时间：${.now?string("yyyy-MM-dd HH:mm:ss")}
    </div>
</div>

<!-- 1. 报告摘要 -->
<div class="report-section">
    <h2 class="section-title">报告摘要（执行摘要）</h2>
    <div class="executive-summary">
        <pre style="margin: 0; white-space: pre-wrap; font-family: inherit; font-weight: bold; color: red;" >
            <#if report?? && report.summary?? && report.summary.coreRisks??>
                ${report.summary.coreRisks}
            <#else>
                报告摘要生成失败，请联系管理员
            </#if>
        </pre>
    </div>
</div>

<!-- 2. 账户基本信息 -->
<div class="report-section">
    <h2 class="section-title">账户基本信息</h2>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>账户号码：</strong>
            <#if report?? && report.accountNumber??>
                ${report.accountNumber}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>开户银行：</strong>
            <#if report?? && report.basicInfo?? && report.basicInfo.bankName??>
                ${report.basicInfo.bankName}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>账户类型：</strong>
            <#if report?? && report.basicInfo?? && report.basicInfo.accountType??>
                ${report.basicInfo.accountType}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>开户时间：</strong>
            <#if report?? && report.basicInfo?? && report.basicInfo.openDate??>
                ${report.basicInfo.openDate?string("yyyy-MM-dd")}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>分析期间：</strong>
            <#if report.startTime?? && report.endTime??>
                <#if report.startTime?is_string>
                    <!-- 使用 ISO 解析器处理字符串 -->
                    ${report.startTime?datetime.iso?string("yyyy-MM-dd")} 至
                    ${report.endTime?datetime.iso?string("yyyy-MM-dd")}
                <#else>
                    <!-- 处理日期对象 -->
                    ${report.startTime?string("yyyy-MM-dd")} 至
                    ${report.endTime?string("yyyy-MM-dd")}
                </#if>
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>总交易笔数：</strong>
            <#if report?? && report.basicInfo?? && report.basicInfo.totalTransactions??>
                ${report.basicInfo.totalTransactions?string(",##0")}笔
            <#else>
                0笔
            </#if>
        </div>
        <div class="info-item">
            <strong>总交易金额：</strong>
            <#if report?? && report.basicInfo?? && report.basicInfo.totalAmount??>
                ${report.basicInfo.totalAmount?string(",##0.00")}元
            <#else>
                0.00元
            </#if>
        </div>
        <div class="info-item">
            <strong>涉及案件：</strong>
            <#if report?? && report.caseId??>
                案件ID-${report.caseId}（所有相关案件）
            <#else>
                未知案件
            </#if>
        </div>
    </div>
</div>

<!-- 3. 总体风险评估 -->
<div class="report-section">
    <h2 class="section-title">总体风险评估</h2>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>风险评分：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.riskScore??>
                ${report.overallRisk.riskScore?string("0.0")}/100分
            <#else>
                0.0/100分
            </#if>
        </div>
        <div class="info-item">
            <strong>风险等级：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.riskLevel??>
                ${report.overallRisk.riskLevel}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>账户类型：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.accountType??>
                ${report.overallRisk.accountType}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>跑分嫌疑：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.suspectedRunScore??>
                ${report.overallRisk.suspectedRunScore}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>监控优先级：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.monitoringPriority??>
                ${report.overallRisk.monitoringPriority}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>风险趋势：</strong>
            <#if report?? && report.overallRisk?? && report.overallRisk.riskTrend??>
                ${report.overallRisk.riskTrend}
            <#else>
                未知
            </#if>
        </div>
    </div>
</div>

<!-- 4. 风险维度详细分析 -->
<div class="report-section">
    <h2 class="section-title">风险维度详细分析</h2>
    <table class="risk-dimension-table">
        <thead>
        <tr>
            <th>风险特征</th>
            <th>特征值</th>
            <th>评分</th>
            <th>权重</th>
            <th>风险等级</th>
            <th>分析评语</th>
        </tr>
        </thead>
        <tbody>
        <#if report?? && report.riskDimensions??>
            <#list report.riskDimensions as dimension>
                <tr>
                    <td>${dimension.riskFeature!"未知"}</td>
                    <td>${dimension.featureValue!"未知"}</td>
                    <td>${dimension.score!"0"}</td>
                    <td>${(dimension.weight * 100)?string("0")!"0"}%</td>
                    <td>${dimension.riskLevel!"未知"}</td>
                    <td class="analysis-comment">${dimension.analysisComment!"无评语"}</td>
                </tr>
            </#list>
        <#else>
            <tr>
                <td colspan="6">无风险维度数据</td>
            </tr>
        </#if>
        </tbody>
    </table>
</div>

<!-- 5. 风险特征画像 -->
<div class="report-section">
    <h2 class="section-title">风险特征画像</h2>
    <div class="feature-profile">
        <div class="feature-item">
            <strong>交易频率特征：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.transactionFrequency??>
                ${report.riskFeatureProfile.transactionFrequency}
            <#else>
                无数据
            </#if>
        </div>
        <div class="feature-item">
            <strong>时间分布特征：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.timeDistribution??>
                ${report.riskFeatureProfile.timeDistribution}
            <#else>
                无数据
            </#if>
        </div>
        <div class="feature-item">
            <strong>资金周转特征：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.fundTurnover??>
                ${report.riskFeatureProfile.fundTurnover}
            <#else>
                无数据
            </#if>
        </div>
        <div class="feature-item">
            <strong>交易网络特征：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.transactionNetwork??>
                ${report.riskFeatureProfile.transactionNetwork}
            <#else>
                无数据
            </#if>
        </div>
        <div class="feature-item">
            <strong>金额特征：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.amountCharacteristics??>
                ${report.riskFeatureProfile.amountCharacteristics}
            <#else>
                无数据
            </#if>
        </div>
        <div class="feature-item">
            <strong>行为模式：</strong><br>
            <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.behaviorPattern??>
                ${report.riskFeatureProfile.behaviorPattern}
            <#else>
                无数据
            </#if>
        </div>
    </div>
    <div style="margin-top: 15px;">
        <strong>风险标签：</strong>
        <#if report?? && report.riskFeatureProfile?? && report.riskFeatureProfile.riskTags??>
            <#list report.riskFeatureProfile.riskTags as tag>
                <span style="background: #ecf5ff; color: #409eff; padding: 4px 8px; border-radius: 4px; margin-right: 5px;">${tag}</span>
            </#list>
        <#else>
            无风险标签
        </#if>
    </div>
</div>

<!-- 6. 交易行为分析 -->
<div class="report-section">
    <h2 class="section-title">交易行为分析</h2>

    <h3 class="subsection-title">交易时间分布</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>白天（6:00-18:00）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.timeDistribution?? && report.transactionBehavior.timeDistribution.daytimeRatio??>
                ${report.transactionBehavior.timeDistribution.daytimeRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>傍晚（18:00-22:00）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.timeDistribution?? && report.transactionBehavior.timeDistribution.eveningRatio??>
                ${report.transactionBehavior.timeDistribution.eveningRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>夜间（22:00-6:00）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.timeDistribution?? && report.transactionBehavior.timeDistribution.nightRatio??>
                ${report.transactionBehavior.timeDistribution.nightRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">交易金额分布</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>小额交易（&lt;1,000元）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.amountDistribution?? && report.transactionBehavior.amountDistribution.smallAmountRatio??>
                ${report.transactionBehavior.amountDistribution.smallAmountRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>中等金额（1,000-10,000元）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.amountDistribution?? && report.transactionBehavior.amountDistribution.mediumAmountRatio??>
                ${report.transactionBehavior.amountDistribution.mediumAmountRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>大额交易（&gt;10,000元）：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.amountDistribution?? && report.transactionBehavior.amountDistribution.largeAmountRatio??>
                ${report.transactionBehavior.amountDistribution.largeAmountRatio?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">交易频率分析</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>最高单日交易：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.frequencyAnalysis?? && report.transactionBehavior.frequencyAnalysis.maxDailyTransactions??>
                ${report.transactionBehavior.frequencyAnalysis.maxDailyTransactions}笔
            <#else>
                0笔
            </#if>
        </div>
        <div class="info-item">
            <strong>平均每日交易：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.frequencyAnalysis?? && report.transactionBehavior.frequencyAnalysis.avgDailyTransactions??>
                ${report.transactionBehavior.frequencyAnalysis.avgDailyTransactions?string("0.00")}笔
            <#else>
                0.00笔
            </#if>
        </div>
        <div class="info-item">
            <strong>交易活跃时段：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.frequencyAnalysis?? && report.transactionBehavior.frequencyAnalysis.activeTimePeriod??>
                ${report.transactionBehavior.frequencyAnalysis.activeTimePeriod}
            <#else>
                未知
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">资金停留时间</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>1小时内流出：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.fundStayTime?? && report.transactionBehavior.fundStayTime.within1Hour??>
                ${report.transactionBehavior.fundStayTime.within1Hour?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>1-24小时内流出：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.fundStayTime?? && report.transactionBehavior.fundStayTime.within24Hours??>
                ${report.transactionBehavior.fundStayTime.within24Hours?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
        <div class="info-item">
            <strong>超过24小时：</strong>
            <#if report?? && report.transactionBehavior?? && report.transactionBehavior.fundStayTime?? && report.transactionBehavior.fundStayTime.over24Hours??>
                ${report.transactionBehavior.fundStayTime.over24Hours?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
    </div>
</div>

<!-- 7. 资金流向分析 -->
<div class="report-section">
    <h2 class="section-title">资金流向分析</h2>

    <div class="basic-info-grid">
        <div class="info-item">
            <strong>总流入资金：</strong>
            <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.totalInflow??>
                ${report.fundFlowAnalysis.totalInflow?string(",##0.00")}元
            <#else>
                0.00元
            </#if>
        </div>
        <div class="info-item">
            <strong>总流出资金：</strong>
            <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.totalOutflow??>
                ${report.fundFlowAnalysis.totalOutflow?string(",##0.00")}元
            <#else>
                0.00元
            </#if>
        </div>
        <div class="info-item">
            <strong>资金沉淀：</strong>
            <#if report?? && report.fundFlowAnalysis??>
                <#assign fundPrecipitation = report.fundFlowAnalysis.fundPrecipitation!0>
                <#assign totalInflow = report.fundFlowAnalysis.totalInflow!0>

                ${fundPrecipitation?string(",##0.00")}元
                <#if totalInflow != 0>
                    <#assign precipitationPercentage = (fundPrecipitation / totalInflow) * 100>
                    (${precipitationPercentage?string("0.0")}%)
                <#else>
                    (0%)
                </#if>
            <#else>
                0元 (0%)
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">主要流入来源</h3>
    <table class="appendix-table">
        <thead>
        <tr>
            <th>对手方账户</th>
            <th>金额</th>
            <th>占比</th>
        </tr>
        </thead>
        <tbody>
        <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.majorInflowSources??>
            <#list report.fundFlowAnalysis.majorInflowSources as source>
                <tr>
                    <td>${source.counterpartyAccount!"未知"}</td>
                    <td>${source.amount?string(",##0.00")!"0.00"}元</td>
                    <td>${source.proportion?string("0.0")!"0.0"}%</td>
                </tr>
            </#list>
        <#else>
            <tr>
                <td colspan="3">无流入来源数据</td>
            </tr>
        </#if>
        </tbody>
    </table>

    <h3 class="subsection-title">主要流出去向</h3>
    <table class="appendix-table">
        <thead>
        <tr>
            <th>对手方账户</th>
            <th>金额</th>
            <th>占比</th>
        </tr>
        </thead>
        <tbody>
        <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.majorOutflowDestinations??>
            <#list report.fundFlowAnalysis.majorOutflowDestinations as destination>
                <tr>
                    <td>${destination.counterpartyAccount!"未知"}</td>
                    <td>${destination.amount?string(",##0.00")!"0.00"}元</td>
                    <td>${destination.proportion?string("0.0")!"0.0"}%</td>
                </tr>
            </#list>
        <#else>
            <tr>
                <td colspan="3">无流出去向数据</td>
            </tr>
        </#if>
        </tbody>
    </table>

    <h3 class="subsection-title">资金网络特征</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>层级：</strong>
            <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.networkCharacteristics?? && report.fundFlowAnalysis.networkCharacteristics.hierarchyLevel??>
                ${report.fundFlowAnalysis.networkCharacteristics.hierarchyLevel}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>核心节点：</strong>
            <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.networkCharacteristics?? && report.fundFlowAnalysis.networkCharacteristics.coreNode??>
                ${report.fundFlowAnalysis.networkCharacteristics.coreNode}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>网络规模：</strong>
            <#if report?? && report.fundFlowAnalysis?? && report.fundFlowAnalysis.networkCharacteristics?? && report.fundFlowAnalysis.networkCharacteristics.networkScale??>
                ${report.fundFlowAnalysis.networkCharacteristics.networkScale}
            <#else>
                未知
            </#if>
        </div>
    </div>
</div>
<!-- 新增：8. IP登录行为分析 -->
<div class="report-section">
    <h2 class="section-title">IP登录行为分析</h2>

    <!-- IP概览卡片 -->
    <div class="ip-overview-cards">
        <div class="basic-info-grid">
            <div class="info-item">
                <strong>总登录次数：</strong>
                <#if report?? && report.ipAnalysis?? && report.ipAnalysis.overview?? && report.ipAnalysis.overview.totalLogins??>
                    ${report.ipAnalysis.overview.totalLogins}
                <#else>
                    0
                </#if>
            </div>
            <div class="info-item">
                <strong>涉及城市数：</strong>
                <#if report?? && report.ipAnalysis?? && report.ipAnalysis.overview?? && report.ipAnalysis.overview.distinctCities??>
                    ${report.ipAnalysis.overview.distinctCities}
                <#else>
                    0
                </#if>
            </div>
            <div class="info-item">
                <strong>境外IP登录：</strong>
                <#if report?? && report.ipAnalysis?? && report.ipAnalysis.overview?? && report.ipAnalysis.overview.foreignIps??>
                    ${report.ipAnalysis.overview.foreignIps}
                <#else>
                    0
                </#if>
            </div>
            <div class="info-item">
                <strong>跨省登录次数：</strong>
                <#if report?? && report.ipAnalysis?? && report.ipAnalysis.overview?? && report.ipAnalysis.overview.crossProvinceLogins??>
                    ${report.ipAnalysis.overview.crossProvinceLogins}
                <#else>
                    0
                </#if>
            </div>
        </div>
    </div>

    <!-- 高风险IP表格 -->
    <div class="risk-ip-section">
        <h3 class="subsection-title">高风险IP列表</h3>
        <table class="appendix-table">
            <thead>
            <tr>
                <th>IP地址</th>
                <th>归属地</th>
                <th>风险类型</th>
                <th>风险标签</th>
                <th>登录次数</th>
            </tr>
            </thead>
            <tbody>
            <#if report?? && report.ipAnalysis?? && report.ipAnalysis.riskIps?? && report.ipAnalysis.riskIps?size gt 0>
                <#list report.ipAnalysis.riskIps as ip>
                    <tr>
                        <td>${ip.ipAddress!"未知"}</td>
                        <td>${ip.location!"未知"}</td>
                        <td>
                            <#if ip.riskType??>
                                <#if ip.riskType == "境外IP">
                                    <span style="color: #f56c6c;">${ip.riskType}</span>
                                <#else>
                                    <span style="color: #e6a23c;">${ip.riskType}</span>
                                </#if>
                            <#else>
                                未知
                            </#if>
                        </td>
                        <td>${ip.riskTag!"无"}</td>
                        <td>${ip.loginCount!0}</td>
                    </tr>
                </#list>
            <#else>
                <tr>
                    <td colspan="5">未检测到高风险IP</td>
                </tr>
            </#if>
            </tbody>
        </table>
    </div>

    <!-- IP关联分析 -->
    <div class="ip-association-section">
        <h3 class="subsection-title">IP共享分析</h3>
        <div class="basic-info-grid">
            <#if report?? && report.ipAnalysis?? && report.ipAnalysis.ipAssociations?? && report.ipAnalysis.ipAssociations?size gt 0>
                <#list report.ipAnalysis.ipAssociations as assoc>
                    <div class="info-item">
                        <strong>IP地址：</strong>${assoc.ipAddress!"未知"}<br>
                        <strong>归属地：</strong>${assoc.location!"未知"}<br>
                        <strong>登录次数：</strong>${assoc.loginCount!0}<br>
                        <strong>共享账户数：</strong>${assoc.sharedAccountCount!0}<br>
                        <strong>共享账户：</strong>${assoc.sharedAccounts!"无"}
                    </div>
                </#list>
            <#else>
                <div class="info-item">
                    未检测到IP共享风险
                </div>
            </#if>
        </div>
    </div>
</div>

<!-- 9. 风险研判结论 -->
<div class="report-section">
    <h2 class="section-title">风险研判结论</h2>
    <div class="conclusion-box">
        <pre style="margin: 0; white-space: pre-wrap; font-family: inherit;">
            <#if report?? && report.riskConclusion?? && report.riskConclusion.accountNature??>
                ${report.riskConclusion.accountNature}
            <#else>
                无风险研判结论
            </#if>
        </pre>
    </div>
</div>

<!-- 10. 工作建议与措施 -->
<div class="report-section">
    <h2 class="section-title">工作建议与措施</h2>
    <div class="recommendations-list">
        <#if report?? && report.recommendations??>
            <#if report.recommendations.immediateActions??>
                <h3>立即行动：</h3>
                <ul>
                    <#list report.recommendations.immediateActions as action>
                        <li class="recommendation-item">${action}</li>
                    </#list>
                </ul>
            </#if>

            <#if report.recommendations.shortTermActions??>
                <h3>短期行动：</h3>
                <ul>
                    <#list report.recommendations.shortTermActions as action>
                        <li class="recommendation-item">${action}</li>
                    </#list>
                </ul>
            </#if>

            <#if report.recommendations.mediumTermActions??>
                <h3>中期行动：</h3>
                <ul>
                    <#list report.recommendations.mediumTermActions as action>
                        <li class="recommendation-item">${action}</li>
                    </#list>
                </ul>
            </#if>

            <#if report.recommendations.reportingActions??>
                <h3>报告行动：</h3>
                <ul>
                    <#list report.recommendations.reportingActions as action>
                        <li class="recommendation-item">${action}</li>
                    </#list>
                </ul>
            </#if>
        <#else>
            无工作建议
        </#if>
    </div>
</div>

<!-- 11. 附录与数据统计 -->
<div class="report-section">
    <h2 class="section-title">附录与数据统计</h2>

    <h3 class="subsection-title">基础交易统计</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>分析期间：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.basicStats?? && report.dataAppendix.basicStats.analysisPeriodDays??>
                ${report.dataAppendix.basicStats.analysisPeriodDays}天
            <#else>
                0天
            </#if>
        </div>
        <div class="info-item">
            <strong>总交易笔数：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.basicStats?? && report.dataAppendix.basicStats.totalTransactions??>
                ${report.dataAppendix.basicStats.totalTransactions?string(",##0")}笔
            <#else>
                0笔
            </#if>
        </div>
        <div class="info-item">
            <strong>总交易金额：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.basicStats?? && report.dataAppendix.basicStats.totalAmount??>
                ${report.dataAppendix.basicStats.totalAmount?string(",##0.00")}元
            <#else>
                0.00元
            </#if>
        </div>
        <div class="info-item">
            <strong>日均交易笔数：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.basicStats?? && report.dataAppendix.basicStats.avgDailyTransactions??>
                ${report.dataAppendix.basicStats.avgDailyTransactions?string("0.00")}笔
            <#else>
                0.00笔
            </#if>
        </div>
        <div class="info-item">
            <strong>笔均交易金额：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.basicStats?? && report.dataAppendix.basicStats.avgAmountPerTransaction??>
                ${report.dataAppendix.basicStats.avgAmountPerTransaction?string("0")}元
            <#else>
                0元
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">时间分布统计</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>交易最活跃月份：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.timeStats?? && report.dataAppendix.timeStats.mostActiveMonth??>
                ${report.dataAppendix.timeStats.mostActiveMonth}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>交易最活跃日期：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.timeStats?? && report.dataAppendix.timeStats.mostActiveDate??>
                ${report.dataAppendix.timeStats.mostActiveDate}
            <#else>
                未知
            </#if>
        </div>
        <div class="info-item">
            <strong>单日最高交易额：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.timeStats?? && report.dataAppendix.timeStats.maxDailyAmount??>
                ${report.dataAppendix.timeStats.maxDailyAmount?string(",##0.00")}元
            <#else>
                0.00元
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">对手分析统计</h3>
    <div class="basic-info-grid">
        <div class="info-item">
            <strong>总交易对手：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.counterpartyStats?? && report.dataAppendix.counterpartyStats.totalCounterparties??>
                ${report.dataAppendix.counterpartyStats.totalCounterparties}个
            <#else>
                0个
            </#if>
        </div>
        <div class="info-item">
            <strong>重复交易对手：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.counterpartyStats?? && report.dataAppendix.counterpartyStats.repeatedCounterparties??>
                ${report.dataAppendix.counterpartyStats.repeatedCounterparties}个
            <#else>
                0个
            </#if>
        </div>
        <div class="info-item">
            <strong>单次交易对手：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.counterpartyStats?? && report.dataAppendix.counterpartyStats.oneTimeCounterparties??>
                ${report.dataAppendix.counterpartyStats.oneTimeCounterparties}个
            <#else>
                0个
            </#if>
        </div>
        <div class="info-item">
            <strong>对手集中度：</strong>
            <#if report?? && report.dataAppendix?? && report.dataAppendix.counterpartyStats?? && report.dataAppendix.counterpartyStats.top10Concentration??>
                ${report.dataAppendix.counterpartyStats.top10Concentration?string("0.0")}%
            <#else>
                0.0%
            </#if>
        </div>
    </div>

    <h3 class="subsection-title">风险指标对比</h3>
    <table class="appendix-table">
        <thead>
        <tr>
            <th>指标</th>
            <th>该账户</th>
            <th>行业平均</th>
            <th>风险倍数</th>
        </tr>
        </thead>
        <tbody>
        <tr>
            <td>日均交易笔数</td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison.currentValue??>
                    ${report.dataAppendix.riskComparison.dailyTransactionsComparison.currentValue?string("0.00")}
                <#else>
                    0.00
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison.industryAverage??>
                    ${report.dataAppendix.riskComparison.dailyTransactionsComparison.industryAverage?string("0.00")}
                <#else>
                    0.00
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison?? && report.dataAppendix.riskComparison.dailyTransactionsComparison.riskMultiple??>
                    ${report.dataAppendix.riskComparison.dailyTransactionsComparison.riskMultiple?string("0.0")}倍
                <#else>
                    0.0倍
                </#if>
            </td>
        </tr>
        <tr>
            <td>快进快出比例</td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.quickRatioComparison?? && report.dataAppendix.riskComparison.quickRatioComparison.currentValue??>
                    ${report.dataAppendix.riskComparison.quickRatioComparison.currentValue?string("0.0")}%
                <#else>
                    0.0%
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.quickRatioComparison?? && report.dataAppendix.riskComparison.quickRatioComparison.industryAverage??>
                    ${report.dataAppendix.riskComparison.quickRatioComparison.industryAverage?string("0.0")}%
                <#else>
                    0.0%
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.quickRatioComparison?? && report.dataAppendix.riskComparison.quickRatioComparison.riskMultiple??>
                    ${report.dataAppendix.riskComparison.quickRatioComparison.riskMultiple?string("0.0")}倍
                <#else>
                    0.0倍
                </#if>
            </td>
        </tr>
        <tr>
            <td>交易对手数量</td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison.currentValue??>
                    ${report.dataAppendix.riskComparison.counterpartyCountComparison.currentValue?string("0")}
                <#else>
                    0
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison.industryAverage??>
                    ${report.dataAppendix.riskComparison.counterpartyCountComparison.industryAverage?string("0")}
                <#else>
                    0
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison?? && report.dataAppendix.riskComparison.counterpartyCountComparison.riskMultiple??>
                    ${report.dataAppendix.riskComparison.counterpartyCountComparison.riskMultiple?string("0.0")}倍
                <#else>
                    0.0倍
                </#if>
            </td>
        </tr>
        <tr>
            <td>夜间交易占比</td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.nightRatioComparison?? && report.dataAppendix.riskComparison.nightRatioComparison.currentValue??>
                    ${report.dataAppendix.riskComparison.nightRatioComparison.currentValue?string("0.0")}%
                <#else>
                    0.0%
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.nightRatioComparison?? && report.dataAppendix.riskComparison.nightRatioComparison.industryAverage??>
                    ${report.dataAppendix.riskComparison.nightRatioComparison.industryAverage?string("0.0")}%
                <#else>
                    0.0%
                </#if>
            </td>
            <td>
                <#if report?? && report.dataAppendix?? && report.dataAppendix.riskComparison?? && report.dataAppendix.riskComparison.nightRatioComparison?? && report.dataAppendix.riskComparison.nightRatioComparison.riskMultiple??>
                    ${report.dataAppendix.riskComparison.nightRatioComparison.riskMultiple?string("0.0")}倍
                <#else>
                    0.0倍
                </#if>
            </td>
        </tr>
        </tbody>
    </table>
</div>

<!-- 报告页脚 -->
<div style="text-align: center; margin-top: 50px; padding-top: 20px; border-top: 1px solid #ebeef5; color: #909399; font-size: 14px;">
    本报告由XSpeed研判分析系统自动生成 &copy; ${.now?string("yyyy")}
</div>
</body>
</html>