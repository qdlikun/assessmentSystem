<template>
  <div class="overview-analysis">
    <!-- 紧凑的控制面板 -->
    <div class="compact-controls">
      <div class="controls-container">
        <!-- 单行布局 -->
        <div class="form-row">
          <!-- 时间范围 -->
          <div class="form-item">
            <span class="item-label">时间范围</span>
            <el-date-picker
              v-model="formData.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="yyyy-MM-dd"
              size="small"
              class="compact-date-picker"
            />
          </div>

          <!-- 大额阈值 -->
          <div class="form-item">
            <span class="item-label">大额阈值</span>
            <el-input-number
              v-model="formData.largeAmountThreshold"
              :min="10000"
              :step="5000"
              controls-position="right"
              size="small"
              class="compact-input-number"
            >
              <template slot="append">元</template>
            </el-input-number>
          </div>

          <!-- 分析选项 -->
          <div class="form-item">
            <span class="item-label">分析选项</span>
            <el-checkbox-group
              v-model="formData.options"
              size="small"
              class="compact-checkbox-group"
            >
              <el-checkbox label="showTrend">显示趋势图</el-checkbox>
              <el-checkbox label="showLarge">显示大额交易</el-checkbox>
            </el-checkbox-group>
          </div>

          <!-- 分析按钮 -->
          <div class="form-item button-item">
            <el-button
              type="primary"
              size="small"
              @click="handleAnalyze"
              :loading="loading"
              :disabled="!canAnalyze"
              class="analyze-btn"
            >
              <i class="el-icon-data-analysis"></i> 分析概览数据
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分析结果 -->
    <div class="analysis-results">
      <!-- 关键修复：使用正确的props名称 -->
      <div v-if="!canAnalyze" class="empty-state">
        <i class="el-icon-info"></i>
        <p>请先勾选左侧的分析对象</p>
        <div class="selection-status">
          当前已选择: {{ totalSelectedCount }} 个节点 ({{ userCount }}个用户,
          {{ accountCount }}个账号)
        </div>
      </div>

      <div v-else-if="!analysisResult" class="empty-state">
        <i class="el-icon-data-analysis"></i>
        <p>已选择 {{ userCount }} 个用户, {{ accountCount }} 个账号</p>
        <p>点击"分析概览数据"按钮查看结果</p>
      </div>

      <div v-else class="results-content">
        <!-- 资金概览部分 -->
        <div class="summary-section">
          <div class="section-title">资金概览</div>
          <div class="stats-container">
            <div class="stat-item stat-user">
              <div class="stat-value">{{ analysisResult.userCount }}</div>
              <div class="stat-label">用户数</div>
            </div>
            <div class="stat-item stat-account">
              <div class="stat-value">{{ analysisResult.accountCount }}</div>
              <div class="stat-label">账号数</div>
            </div>
            <div class="stat-item stat-inflow">
              <div class="stat-value">¥{{ analysisResult.inflowTotal }}</div>
              <div class="stat-label">流入总额</div>
            </div>
            <div class="stat-item stat-outflow">
              <div class="stat-value">¥{{ analysisResult.outflowTotal }}</div>
              <div class="stat-label">流出总额</div>
            </div>
            <div class="stat-item stat-net">
              <div class="stat-value">¥{{ analysisResult.netInflow }}</div>
              <div class="stat-label">净流入</div>
            </div>
          </div>
        </div>

        <!-- 资金流向分析部分 -->
        <div class="chart-section">
          <div class="section-title">资金流向分析</div>
          <div class="charts-container">
            <div class="chart-container">
              <div class="chart-title">流入金额前十名</div>
              <!-- 关键修复：添加v-if确保DOM渲染完成 -->
              <div
                v-if="analysisResult && analysisResult.topInflows"
                ref="inflowChart"
                class="chart"
                style="height: 300px"
              ></div>
              <div v-else class="chart-placeholder">
                <i class="el-icon-data-line"></i>
                <p>暂无流入数据</p>
              </div>
            </div>
            <div class="chart-container">
              <div class="chart-title">流出金额前十名</div>
              <!-- 关键修复：添加v-if确保DOM渲染完成 -->
              <div
                v-if="analysisResult && analysisResult.topOutflows"
                ref="outflowChart"
                class="chart"
                style="height: 300px"
              ></div>
              <div v-else class="chart-placeholder">
                <i class="el-icon-data-line"></i>
                <p>暂无流出数据</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 大额流出对手统计部分 -->
        <div class="large-outflow-section">
          <div class="section-header">
            <div class="section-title">大额流出对手统计</div>
            <div class="threshold-info">
              阈值: ¥{{ formData.largeAmountThreshold.toLocaleString() }}
            </div>
          </div>

          <el-table
            :data="analysisResult.largeOutflows"
            stripe
            border
            size="small"
            style="width: 100%"
            v-loading="loading"
            :empty-text="emptyTableText"
          >
            <el-table-column prop="counterparty" label="对手方" min-width="150">
              <template #default="scope">
                <div class="counterparty-info">
                  <i class="el-icon-user"></i>
                  <span>{{ scope.row.counterparty }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="account" label="账号" min-width="120">
              <template #default="scope">
                <div class="account-info">
                  <i class="el-icon-bank-card"></i>
                  <span>{{ scope.row.account }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="bank" label="所属行" min-width="120">
              <template #default="scope">
                <div class="account-info">
                  <i class="el-icon-bank-card"></i>
                  <span>{{ scope.row.bank }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="transactionCount"
              label="交易笔数"
              width="100"
              align="center"
            >
              <template #default="scope">
                <el-tag type="info">{{ scope.row.transactionCount }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="totalAmount"
              label="总金额"
              width="150"
              align="right"
            >
              <template #default="scope">
                <span class="amount-value"
                  >¥{{ scope.row.totalAmount.toLocaleString() }}</span
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="maxAmount"
              label="最大单笔"
              width="150"
              align="right"
            >
              <template #default="scope">
                <span class="amount-value"
                  >¥{{ scope.row.maxAmount.toLocaleString() }}</span
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="lastDate"
              label="最近交易"
              width="120"
              align="center"
            >
              <template #default="scope">
                <el-tag type="info">{{ scope.row.lastDate }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getOverviewData } from "@/api/fund/analysis";
import { Message } from "element-ui";
import * as echarts from "echarts";

export default {
  name: "OverviewAnalysis",
  props: {
    selectedUsers: {
      type: Array,
      default: () => [],
    },
    selectedAccounts: {
      type: Array,
      default: () => [],
    },
    userCount: {
      type: Number,
      default: 0,
    },
    accountCount: {
      type: Number,
      default: 0,
    },
    caseId: {
      type: String,
      default: "",
    },
  },
  data() {
    return {
      formData: {
        dateRange: [],
        largeAmountThreshold: 50000,
        options: ["showTrend", "showLarge"],
      },
      analysisResult: null,
      loading: false,
      emptyTableText: "暂无数据",
    };
  },
  computed: {
    // 关键修复：使用正确的props名称
    canAnalyze() {
      return this.userCount > 0 || this.accountCount > 0;
    },
    totalSelectedCount() {
      return this.userCount + this.accountCount;
    },
  },
  watch: {
    analysisResult: {
      handler(newVal) {
        if (newVal) {
          // 使用$nextTick确保DOM更新完成
          this.$nextTick(() => {
            // 使用setTimeout确保浏览器完成渲染
            setTimeout(() => {
              this.renderCharts();
            }, 100);
          });
        }
      },
      deep: true,
      immediate: false,
    },
  },
  mounted() {
    // 关键修复：监听窗口大小变化，重新渲染图表
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    // 关键修复：销毁图表实例和事件监听
    if (this.inflowChart) {
      this.inflowChart.dispose();
    }
    if (this.outflowChart) {
      this.outflowChart.dispose();
    }
    window.removeEventListener("resize", this.handleResize);
  },
  methods: {
    async handleAnalyze() {
      if (!this.canAnalyze) {
        Message.warning("请先选择要分析的对象");
        return;
      }

      this.loading = true;

      try {
        console.log("开始分析，选中的用户:", this.selectedUsers);
        console.log("选中的账号:", this.selectedAccounts);

        // 关键修复：使用正确的props名称
        const userIds = this.selectedUsers.map((user) => user.id);
        const accountIds = this.selectedAccounts.map((account) => account.id);

        const response = await getOverviewData({
          caseId: this.caseId,
          userIds,
          accountIds,
          dateRange: this.formData.dateRange,
          largeAmountThreshold: this.formData.largeAmountThreshold,
        });

        if (response.code === 200) {
          console.log("response.data", response.data);
          this.analysisResult = response.data || this.getMockData();
          console.log("analysisResult", this.analysisResult);

          Message.success("分析完成");
        } else {
          throw new Error(response.msg || "分析失败");
        }
      } catch (error) {
        Message.error("分析失败: " + error.message);
      } finally {
        this.loading = false;
      }
    },
    // 添加柱状图渲染方法
    renderCharts() {
      if (!this.analysisResult) return;

      // 渲染流入柱状图
      this.renderInflowChart();
      // 渲染流出柱状图
      this.renderOutflowChart();
    },

    renderInflowChart() {
      const chartDom = this.$refs.inflowChart;
      if (!chartDom) return;

      const chart = echarts.init(chartDom);
      const option = {
        title: {
          text: "流入金额前十名",
          left: "center",
        },
        tooltip: {
          trigger: "axis",
          formatter: "{b}: ¥{c}",
        },
        xAxis: {
          type: "category",
          data: this.analysisResult.topInflows.map((item) => item.name),
          axisLabel: {
            rotate: 45,
          },
        },
        yAxis: {
          type: "value",
          name: "金额(元)",
        },
        series: [
          {
            data: this.analysisResult.topInflows.map((item) => item.amount),
            type: "bar",
            itemStyle: {
              color: "#5470c6",
            },
          },
        ],
      };

      chart.setOption(option);
    },
    renderOutflowChart() {
      const chartDom = this.$refs.outflowChart;
      if (!chartDom) return;

      const chart = echarts.init(chartDom);
      const option = {
        title: {
          text: "流出金额前十名",
          left: "center",
        },
        tooltip: {
          trigger: "axis",
          formatter: "{b}: ¥{c}",
        },
        xAxis: {
          type: "category",
          data: this.analysisResult.topOutflows.map((item) => item.name),
          axisLabel: {
            rotate: 45,
          },
        },
        yAxis: {
          type: "value",
          name: "金额(元)",
        },
        series: [
          {
            data: this.analysisResult.topOutflows.map((item) => item.amount),
            type: "bar",
            itemStyle: {
              color: "#5470c6",
            },
          },
        ],
      };

      chart.setOption(option);
    },

    getMockData() {
      return {
        userCount: this.userCount,
        accountCount: this.accountCount,
        inflowTotal: "1,234,567",
        outflowTotal: "987,654",
        netInflow: "246,913",
        topInflows: [
          { name: "对手方A", amount: 123456 },
          { name: "对手方B", amount: 118765 },
          { name: "对手方C", amount: 107654 },
          { name: "对手方D", amount: 98765 },
          { name: "对手方E", amount: 87654 },
          { name: "对手方F", amount: 76543 },
          { name: "对手方G", amount: 65432 },
          { name: "对手方H", amount: 54321 },
          { name: "对手方I", amount: 43210 },
          { name: "对手方J", amount: 32109 },
        ],
        topOutflows: [
          { name: "对手方K", amount: 112345 },
          { name: "对手方L", amount: 105678 },
          { name: "对手方M", amount: 98765 },
          { name: "对手方N", amount: 87654 },
          { name: "对手方O", amount: 76543 },
          { name: "对手方P", amount: 65432 },
          { name: "对手方Q", amount: 54321 },
          { name: "对手方R", amount: 43210 },
          { name: "对手方S", amount: 32109 },
          { name: "对手方T", amount: 21098 },
        ],
        largeOutflows: [
          {
            counterparty: "大额收款方1",
            account: "6225881234567890",
            transactionCount: 3,
            totalAmount: 156000,
            maxAmount: 78000,
            lastDate: "2023-06-20",
          },
          {
            counterparty: "大额收款方2",
            account: "6225882345678901",
            transactionCount: 5,
            totalAmount: 234567,
            maxAmount: 120000,
            lastDate: "2023-06-18",
          },
        ],
      };
    },
  },
};
</script>

<style scoped>
/* 紧凑控制面板样式 */
.compact-controls {
  background: #f8f9fa;
  padding: 12px 16px;
  border-radius: 4px;
  margin-bottom: 16px;
  border: 1px solid #e6e8eb;
}

.controls-container {
  width: 100%;
}

/* 关键修改：改为水平排列 */
.form-row {
  display: flex;
  align-items: center;
  gap: 16px; /* 控制元素间距 */
  flex-wrap: nowrap; /* 不换行 */
}

.form-item {
  display: flex;
  align-items: center;
  white-space: nowrap; /* 防止标签换行 */
}

.item-label {
  font-size: 14px;
  color: #606266;
  margin-right: 8px;
  white-space: nowrap;
}

/* 按钮项特殊处理 */
.button-item {
  margin-left: auto; /* 按钮靠右对齐 */
}

/* 紧凑样式调整 */
.compact-date-picker {
  width: 240px !important;
}

.compact-input-number {
  width: 130px !important;
}

.compact-checkbox-group {
  display: flex;
  gap: 12px;
}

/* 响应式设计：小屏幕下换行 */
@media (max-width: 1200px) {
  .form-row {
    flex-wrap: wrap;
    gap: 12px;
  }

  .form-item {
    flex: 1;
    min-width: calc(33% - 12px);
  }

  .button-item {
    margin-left: 0;
    flex-basis: 100%;
    text-align: center;
    margin-top: 8px;
  }
}

@media (max-width: 768px) {
  .compact-controls {
    padding: 10px 12px;
  }

  .form-item {
    flex-basis: 100%;
    min-width: 100%;
    margin-bottom: 8px;
  }

  .form-item:last-child {
    margin-bottom: 0;
  }

  .item-label {
    min-width: 80px;
    text-align: right;
  }
}
.overview-analysis {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.analysis-controls {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.form-section {
  display: flex;
  flex-direction: column;
}

.analysis-action {
  text-align: center;
  margin-top: 16px;
}

.analysis-results {
  flex: 1;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 4px;
  overflow-y: auto;
}

.empty-state {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  text-align: center;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 14px;
  margin: 4px 0;
}

.selection-status {
  margin-top: 16px;
  padding: 8px 16px;
  background: #e6f7ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  color: #1890ff;
  font-size: 14px;
}

.results-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.summary-section {
  background: white;
  padding: 16px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e6e8eb;
}

.stats-container {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}

/* 关键修改：为统计方块添加彩色样式 */
.stat-item {
  flex: 1;
  min-width: 150px;
  text-align: center;
  padding: 16px;
  border-radius: 8px;
  color: white;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}

/* 用户数 - 蓝色渐变 */
.stat-user {
  background: linear-gradient(135deg, #3498db, #2980b9);
}

/* 账号数 - 绿色渐变 */
.stat-account {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
}

/* 流入总额 - 橙色渐变 */
.stat-inflow {
  background: linear-gradient(135deg, #e67e22, #d35400);
}

/* 流出总额 - 红色渐变 */
.stat-outflow {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
}

/* 净流入 - 紫色渐变 */
.stat-net {
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.chart-section {
  background: white;
  padding: 16px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.charts-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-container {
  display: flex;
  flex-direction: column;
}

.chart-title {
  font-weight: 600;
  margin-bottom: 12px;
  color: #1f2d3d;
}

.chart-placeholder {
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  background: #f5f7fa;
  border-radius: 4px;
}

.chart-placeholder i {
  font-size: 48px;
  margin-bottom: 8px;
  opacity: 0.5;
}

.chart-placeholder p {
  font-size: 14px;
}

.large-outflow-section {
  background: white;
  padding: 16px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.threshold-info {
  background: #f0f2f5;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.counterparty-info {
  display: flex;
  align-items: center;
}

.counterparty-info i {
  margin-right: 8px;
  color: #409eff;
}

.account-info {
  display: flex;
  align-items: center;
}

.account-info i {
  margin-right: 8px;
  color: #67c23a;
}

.amount-value {
  font-weight: 600;
  color: #f56c6c;
}

@media (max-width: 1200px) {
  .charts-container {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-container {
    flex-direction: column;
  }

  .stat-item {
    min-width: 100%;
  }
}
/* 保持原有视觉样式，只修复滚动 */
.overview-analysis {
  height: 100%;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 新增：关键修复 */
}

.analysis-results {
  flex: 1;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 4px;
  overflow-y: auto; /* 新增：启用滚动 */
  min-height: 0; /* 新增：关键修复 */
}

.results-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 确保内容模块不被压缩 */
.summary-section,
.chart-section,
.large-outflow-section {
  flex-shrink: 0;
}
</style>
