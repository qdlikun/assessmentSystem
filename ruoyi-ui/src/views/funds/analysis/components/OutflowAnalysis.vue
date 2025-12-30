<template>
  <div class="app-container">
    <!-- 控制面板 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" size="small">
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="queryParams.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
        />
      </el-form-item>

      <!-- 异常交易阈值参数 -->
      <el-form-item label="异常交易阈值">
        <div class="threshold-controls">
          <el-tooltip content="交易频繁阈值" placement="top">
            <el-input-number
              v-model="queryParams.countThreshold"
              :min="1"
              :max="100"
              size="mini"
              controls-position="right"
            >
              <template slot="prepend">笔数</template>
            </el-input-number>
          </el-tooltip>

          <el-tooltip content="总金额阈值" placement="top">
            <el-input-number
              v-model="queryParams.amountThreshold"
              :min="1000"
              :step="5000"
              size="mini"
              controls-position="right"
            >
              <template slot="prepend">金额</template>
            </el-input-number>
          </el-tooltip>

          <el-tooltip content="密集交易天数" placement="top">
            <el-input-number
              v-model="queryParams.daysThreshold"
              :min="1"
              :max="30"
              size="mini"
              controls-position="right"
            >
              <template slot="prepend">天数</template>
            </el-input-number>
          </el-tooltip>
        </div>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleQuery" :loading="loading"
          >分析数据</el-button
        >
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 可滚动的内容区域 -->
    <div class="scrollable-content">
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
        <!-- 流出趋势图 -->
        <div class="chart-card">
          <div class="chart-title">月度流出趋势</div>
          <div class="chart-container">
            <div ref="trendChart" style="height: 300px"></div>
          </div>
        </div>

        <!-- 收款方排名 -->
        <div class="chart-card">
          <div class="chart-title">收款方排名（前10）</div>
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

      <!-- 异常流出检测 -->
      <div class="anomaly-section">
        <div class="section-title">
          异常流出检测
          <span class="threshold-info">
            (阈值: {{ queryParams.countThreshold }}笔 / ¥{{
              formatAmount(queryParams.amountThreshold)
            }}
            / {{ queryParams.daysThreshold }}天)
          </span>
        </div>
        <!-- 表格滚动容器 -->
        <div class="table-container">
          <el-table
            :data="anomalyOutflows"
            stripe
            border
            size="small"
            style="width: 100%"
            v-loading="loading"
          >
            <el-table-column prop="payee" label="收款方" min-width="150">
              <template slot-scope="scope">
                <div class="counterparty-info">
                  <i class="el-icon-user"></i>
                  <span>{{ scope.row.payee }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="account" label="账号" min-width="120">
              <template slot-scope="scope">
                <div class="account-info">
                  <i class="el-icon-bank-card"></i>
                  <span>{{ scope.row.account }}</span>
                </div>
              </template>
            </el-table-column>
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
            >
              <template slot-scope="scope">
                <el-tag
                  :type="getTransactionCountType(scope.row.transactionCount)"
                >
                  {{ scope.row.transactionCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="totalAmount"
              label="总金额"
              width="150"
              align="right"
            >
              <template slot-scope="scope">
                <span
                  :class="{
                    'amount-highlight':
                      scope.row.totalAmount > queryParams.amountThreshold,
                  }"
                >
                  ¥{{ formatAmount(scope.row.totalAmount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column
              prop="maxAmount"
              label="最大单笔"
              width="150"
              align="right"
            >
              <template slot-scope="scope">
                ¥{{ formatAmount(scope.row.maxAmount) }}
              </template>
            </el-table-column>
            <el-table-column
              prop="lastDate"
              label="最近交易"
              width="120"
              align="center"
            >
              <template slot-scope="scope">
                {{ scope.row.lastDate }}
              </template>
            </el-table-column>
            <el-table-column
              prop="activityDays"
              label="活跃天数"
              width="100"
              align="center"
            >
              <template slot-scope="scope">
                <el-tag :type="getActivityDaysType(scope.row.activityDays)">
                  {{ scope.row.activityDays }}天
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from "echarts";
import { getOutflowAnalysis } from "@/api/fund/analysis";

export default {
  name: "OutflowAnalysis",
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
      queryParams: {
        dateRange: [],
        countThreshold: 15,
        amountThreshold: 500000,
        daysThreshold: 7,
      },
      loading: false,
      stats: [
        { type: "counterparty", label: "收款方数量", value: 0 },
        { type: "transaction", label: "流出笔数", value: 0 },
        { type: "total", label: "流出总额", value: "¥0" },
        { type: "avg", label: "平均金额", value: "¥0" },
      ],
      monthlyTrend: [],
      topOutflows: [],
      amountDistribution: [],
      platformDistribution: [],
      anomalyOutflows: [],
      trendChart: null,
      counterpartyChart: null,
      amountDistributionChart: null,
      platformDistributionChart: null,
    };
  },
  mounted() {
    this.initCharts();
    if (this.canAnalyze) {
      this.getList();
    }
  },
  beforeDestroy() {
    this.disposeCharts();
  },
  computed: {
    canAnalyze() {
      return (
        this.caseId &&
        (this.selectedUsers.length > 0 || this.selectedAccounts.length > 0)
      );
    },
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

    disposeCharts() {
      if (this.trendChart) this.trendChart.dispose();
      if (this.counterpartyChart) this.counterpartyChart.dispose();
      if (this.amountDistributionChart) this.amountDistributionChart.dispose();
      if (this.platformDistributionChart)
        this.platformDistributionChart.dispose();
    },

    async getList() {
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
          userIds: userIds,
          accountIds: accountIds,
          startDate: this.queryParams.dateRange[0],
          endDate: this.queryParams.dateRange[1],
          countThreshold: this.queryParams.countThreshold,
          amountThreshold: this.queryParams.amountThreshold,
          daysThreshold: this.queryParams.daysThreshold,
        };

        const response = await getOutflowAnalysis(params);

        if (response.code === 200) {
          this.updateStats(response.data.stats);
          this.monthlyTrend = response.data.monthlyTrend || [];
          this.topOutflows = response.data.topOutflows || [];
          this.amountDistribution = response.data.amountDistribution || [];
          this.platformDistribution = response.data.platformDistribution || [];
          this.anomalyOutflows = response.data.anomalyOutflows || [];

          this.$nextTick(() => {
            this.renderTrendChart();
            this.renderCounterpartyChart();
            this.renderAmountDistributionChart();
            this.renderPlatformDistributionChart();
          });
        } else {
          throw new Error(response.msg || "获取数据失败");
        }
      } catch (error) {
        console.error("获取数据失败", error);
        this.$message.error("获取数据失败: " + error.message);
      } finally {
        this.loading = false;
      }
    },

    handleQuery() {
      this.getList();
    },

    resetQuery() {
      this.queryParams = {
        dateRange: [],
        countThreshold: 15,
        amountThreshold: 500000,
        daysThreshold: 7,
      };
      this.$nextTick(() => {
        this.getList();
      });
    },

    updateStats(data) {
      this.stats[0].value = data.payeeCount || 0;
      this.stats[1].value = data.transactionCount || 0;
      this.stats[2].value = "¥" + this.formatAmount(data.totalAmount || 0);
      this.stats[3].value = "¥" + this.formatAmount(data.avgAmount || 0);
    },

    formatAmount(amount) {
      if (!amount) return "0";
      return amount.toLocaleString();
    },

    getTransactionCountType(count) {
      return count > this.queryParams.countThreshold ? "danger" : "info";
    },

    getActivityDaysType(days) {
      return days < this.queryParams.daysThreshold ? "danger" : "info";
    },

    renderTrendChart() {
      const option = {
        tooltip: {
          trigger: "axis",
          formatter: (params) => {
            return `${params[0].name}<br/>金额: ¥${this.formatAmount(
              params[0].value
            )}`;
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
            name: "流出金额",
            type: "line",
            data: this.monthlyTrend.map((item) => item.totalAmount),
            smooth: true,
            lineStyle: {
              width: 3,
            },
            itemStyle: {
              color: "#e74c3c",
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
          formatter: (params) => {
            return `${params[0].name}<br/>金额: ¥${this.formatAmount(
              params[0].value
            )}`;
          },
        },
        xAxis: {
          type: "category",
          data: this.topOutflows.map((item) => {
            const name = item.name;
            return name.length > 8 ? name.substring(0, 6) + "..." : name;
          }),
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
            name: "流出金额",
            type: "bar",
            data: this.topOutflows.map((item) => item.amount),
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "#ff6b6b" },
                { offset: 1, color: "#c0392b" },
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
.app-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 20px;
}

.scrollable-content {
  flex: 1;
  overflow-y: auto;
  padding: 0 16px 16px 16px;
}

.control-panel {
  background: white;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.threshold-controls {
  display: flex;
  gap: 8px;
  align-items: center;
}

.threshold-controls .el-input-number {
  width: 120px;
}

.threshold-controls .el-input-group__prepend {
  padding: 0 8px;
  background-color: #f5f7fa;
  color: #606266;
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
  margin-top: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1f2d3d;
  padding-bottom: 8px;
  border-bottom: 1px solid #e6e8eb;
}

.threshold-info {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
}

.counterparty-info,
.account-info {
  display: flex;
  align-items: center;
}

.counterparty-info i,
.account-info i {
  margin-right: 8px;
  color: #409eff;
}

.amount-highlight {
  font-weight: 600;
  color: #f56c6c;
}

.table-container {
  max-height: 400px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .scrollable-content {
    padding: 0 8px 8px 8px;
  }

  .charts-container {
    grid-template-columns: 1fr;
  }

  .threshold-controls {
    flex-direction: column;
    gap: 4px;
  }

  .threshold-controls .el-input-number {
    width: 100%;
  }

  .table-container {
    max-height: 300px;
  }
}
</style>
