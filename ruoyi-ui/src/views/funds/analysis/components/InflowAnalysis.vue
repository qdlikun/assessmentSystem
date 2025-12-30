<template>
  <div class="fund-inflow-analysis">
    <!-- 控制面板 -->
    <div class="control-panel">
      <el-form :inline="true" size="small">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>
        <el-form-item label="异常交易阈值">
          <div class="threshold-controls">
            <el-tooltip content="交易频繁阈值" placement="top">
              <el-input-number
                v-model="queryParams.transactionCountThreshold"
                :min="1"
                :max="100"
                size="small"
                controls-position="right"
              >
                <template slot="prepend">笔数</template>
              </el-input-number>
            </el-tooltip>

            <el-tooltip content="总金额阈值" placement="top">
              <el-input-number
                v-model="queryParams.totalAmountThreshold"
                :min="1000"
                :step="5000"
                size="small"
                controls-position="right"
              >
                <template slot="prepend">金额</template>
              </el-input-number>
            </el-tooltip>

            <el-tooltip content="密集交易天数" placement="top">
              <el-input-number
                v-model="queryParams.denseDaysThreshold"
                :min="1"
                :max="30"
                size="small"
                controls-position="right"
              >
                <template slot="prepend">天数</template>
              </el-input-number>
            </el-tooltip>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData" :loading="loading"
            >分析数据</el-button
          >
        </el-form-item>
      </el-form>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-container">
      <div
        class="stat-card"
        v-for="(stat, index) in stats"
        :key="index"
        :class="'stat-' + stat.type"
      >
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-label">{{ stat.label }}</div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <!-- 流入趋势图 -->
      <div class="chart-card">
        <div class="chart-title">月度流入趋势</div>
        <div class="chart-container">
          <div ref="trendChart" style="height: 300px"></div>
        </div>
      </div>

      <!-- 付款方排名 -->
      <div class="chart-card">
        <div class="chart-title">付款方排名（前10）</div>
        <div class="chart-container">
          <div ref="counterpartyChart" style="height: 300px"></div>
        </div>
      </div>

      <!-- 金额分布 -->
      <div class="chart-card">
        <div class="chart-title">金额分布</div>
        <div class="chart-container">
          <div ref="amountDistributionChart" style="height: 300px"></div>
        </div>
      </div>

      <!-- 平台分布 -->
      <div class="chart-card">
        <div class="chart-title">支付平台分布</div>
        <div class="chart-container">
          <div ref="platformDistributionChart" style="height: 300px"></div>
        </div>
      </div>
    </div>

    <!-- 异常流入检测 -->
    <div class="anomaly-section">
      <div class="section-title">异常流入检测</div>
      <el-table
        :data="anomalyInflows"
        stripe
        border
        size="small"
        style="width: 100%"
      >
        <el-table-column
          prop="counterparty"
          label="对手方"
          min-width="150"
        ></el-table-column>
        <el-table-column
          prop="account"
          label="账号"
          min-width="120"
        ></el-table-column>
        <el-table-column
          prop="bank"
          label="银行"
          min-width="120"
        ></el-table-column>
        <el-table-column
          prop="transactionCount"
          label="交易笔数"
          width="100"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="totalAmount"
          label="总金额"
          width="150"
          align="right"
        >
          <template slot-scope="scope">
            ¥{{ scope.row.totalAmount.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column
          prop="maxAmount"
          label="最大单笔"
          width="150"
          align="right"
        >
          <template slot-scope="scope">
            ¥{{ scope.row.maxAmount.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column
          prop="lastDate"
          label="最近交易"
          width="120"
          align="center"
        ></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import * as echarts from "echarts";
import {
  getInflowStatistics,
  getTopInflows,
  getMonthlyTrend,
  getAmountDistribution,
  getPlatformDistribution,
  getAnomalyInflows,
} from "@/api/fund/analysis";

export default {
  name: "InflowAnalysis",
  props: {
    caseId: {
      type: Number,
      required: true,
    },
    selectedUsers: {
      type: Array,
      default: () => [],
    },
    selectedAccounts: {
      type: Array,
      default: () => [],
    },
  },
  data() {
    return {
      dateRange: [],
      loading: false,
      stats: [
        { type: "counterparty", label: "付款方数量", value: 0 },
        { type: "transaction", label: "流入笔数", value: 0 },
        { type: "total", label: "流入总额", value: "¥0" },
        { type: "avg", label: "平均金额", value: "¥0" },
      ],
      monthlyTrend: [],
      topInflows: [],
      amountDistribution: [],
      platformDistribution: [],
      anomalyInflows: [],
      trendChart: null,
      counterpartyChart: null,
      amountDistributionChart: null,
      platformDistributionChart: null,
      // 查询参数
      queryParams: {
        dateRange: [],
        transactionCountThreshold: 10, // 交易频繁阈值
        totalAmountThreshold: 100000, // 总金额阈值
        denseDaysThreshold: 7, // 密集交易天数阈值
      },
    };
  },
  computed: {
    canAnalyze() {
      return (
        this.caseId &&
        (this.selectedUsers.length > 0 || this.selectedAccounts.length > 0)
      );
    },
  },
  mounted() {
    this.initCharts();
    this.loadData();
  },
  beforeDestroy() {
    if (this.trendChart) this.trendChart.dispose();
    if (this.counterpartyChart) this.counterpartyChart.dispose();
    if (this.amountDistributionChart) this.amountDistributionChart.dispose();
    if (this.platformDistributionChart)
      this.platformDistributionChart.dispose();
  },
  methods: {
    initCharts() {
      this.trendChart = echarts.init(this.$refs.trendChart);
      this.counterpartyChart = echarts.init(this.$refs.counterpartyChart);
      this.amountDistributionChart = echarts.init(
        this.$refs.amountDistributionChart
      );
      this.platformDistributionChart = echarts.init(
        this.$refs.platformDistributionChart
      );
    },

    async loadData() {
      if (!this.canAnalyze) {
        this.$message.warning("请先选择分析对象");
        return;
      }
      this.loading = true;
      const userIds = this.selectedUsers.map((user) => user.id);
      const accountIds = this.selectedAccounts.map((account) => account.id);

      try {
        const params = {
          caseId: this.caseId,
          userIds,
          accountIds,
          startDate: this.dateRange[0],
          endDate: this.dateRange[1],
          transactionCountThreshold: this.queryParams.transactionCountThreshold, // 交易频繁阈值
          totalAmountThreshold: this.queryParams.totalAmountThreshold, // 总金额阈值
          denseDaysThreshold: this.queryParams.denseDaysThreshold, // 密集交易天数阈值
        };

        // 获取统计数据
        const statsRes = await getInflowStatistics(params);
        this.updateStats(statsRes.data);

        // 获取月度趋势
        const trendRes = await getMonthlyTrend(params);
        this.monthlyTrend = trendRes.data;
        this.renderTrendChart();

        // 获取付款方排名
        const topRes = await getTopInflows(params);
        this.topInflows = topRes.data;
        this.renderCounterpartyChart();

        // 获取金额分布
        const amountRes = await getAmountDistribution(params);
        this.amountDistribution = amountRes.data;
        this.renderAmountDistributionChart();

        // 获取平台分布
        const platformRes = await getPlatformDistribution(params);
        this.platformDistribution = platformRes.data;
        this.renderPlatformDistributionChart();

        // 获取异常流入
        const anomalyRes = await getAnomalyInflows(params);
        this.anomalyInflows = anomalyRes.data;
      } catch (error) {
        console.error("加载数据失败", error);
      } finally {
        this.loading = false;
      }
    },

    updateStats(data) {
      this.stats[0].value = data.counterpartyCount || 0;
      this.stats[1].value = data.transactionCount || 0;
      this.stats[2].value = "¥" + (data.totalAmount || 0).toLocaleString();
      this.stats[3].value = "¥" + (data.avgAmount || 0).toLocaleString();
    },

    renderTrendChart() {
      const option = {
        tooltip: {
          trigger: "axis",
          formatter: function (params) {
            return `${
              params[0].name
            }<br/>金额: ¥${params[0].value.toLocaleString()}`;
          },
        },
        xAxis: {
          type: "category",
          data: this.monthlyTrend.map((item) => item.month),
        },
        yAxis: {
          type: "value",
          name: "金额(元)",
          axisLabel: {
            formatter: "¥{value}",
          },
        },
        series: [
          {
            name: "流入金额",
            type: "line",
            data: this.monthlyTrend.map((item) => item.totalAmount),
            smooth: true,
            lineStyle: {
              width: 3,
            },
            itemStyle: {
              color: "#3498db",
            },
          },
        ],
      };

      this.trendChart.setOption(option);
    },

    renderCounterpartyChart() {
      const option = {
        tooltip: {
          trigger: "axis",
          formatter: function (params) {
            return `${
              params[0].name
            }<br/>金额: ¥${params[0].value.toLocaleString()}`;
          },
        },
        xAxis: {
          type: "category",
          data: this.topInflows.map((item) => item.name),
          axisLabel: {
            interval: 0,
            rotate: 45,
          },
        },
        yAxis: {
          type: "value",
          name: "金额(元)",
          axisLabel: {
            formatter: "¥{value}",
          },
        },
        series: [
          {
            name: "流入金额",
            type: "bar",
            data: this.topInflows.map((item) => item.amount),
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "#83bff6" },
                { offset: 1, color: "#188df0" },
              ]),
            },
          },
        ],
      };

      this.counterpartyChart.setOption(option);
    },

    renderAmountDistributionChart() {
      const option = {
        tooltip: {
          trigger: "item",
          formatter: "{b}: ¥{c} ({d}%)",
        },
        legend: {
          orient: "vertical",
          right: 10,
          top: "center",
        },
        series: [
          {
            name: "金额分布",
            type: "pie",
            radius: ["40%", "70%"],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: "#fff",
              borderWidth: 2,
            },
            label: {
              show: false,
              position: "center",
            },
            emphasis: {
              label: {
                show: true,
                fontSize: "18",
                fontWeight: "bold",
              },
            },
            labelLine: {
              show: false,
            },
            data: this.amountDistribution.map((item) => ({
              name: item.amountRange,
              value: item.totalAmount,
            })),
          },
        ],
      };

      this.amountDistributionChart.setOption(option);
    },

    renderPlatformDistributionChart() {
      const option = {
        tooltip: {
          trigger: "item",
          formatter: "{b}: ¥{c} ({d}%)",
        },
        series: [
          {
            name: "平台分布",
            type: "pie",
            radius: "55%",
            center: ["50%", "50%"],
            data: this.platformDistribution.map((item) => ({
              name: item.platform,
              value: item.totalAmount,
            })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: "rgba(0, 0, 0, 0.5)",
              },
            },
          },
        ],
      };

      this.platformDistributionChart.setOption(option);
    },
  },
};
</script>

<style scoped>
.fund-inflow-analysis {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.control-panel {
  background: white;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card.stat-counterparty {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
}

.stat-card.stat-transaction {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
  color: white;
}

.stat-card.stat-total {
  background: linear-gradient(135deg, #e67e22, #d35400);
  color: white;
}

.stat-card.stat-avg {
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
  color: white;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: white;
  border-radius: 4px;
  padding: 16px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1f2d3d;
}

.chart-container {
  height: 300px;
}

.anomaly-section {
  background: white;
  border-radius: 4px;
  padding: 16px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1f2d3d;
  padding-bottom: 8px;
  border-bottom: 1px solid #e6e8eb;
}
</style>
