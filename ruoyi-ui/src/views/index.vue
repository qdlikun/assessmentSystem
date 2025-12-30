<template>
  <div class="dashboard-container">
    <!-- 顶部标题 -->
    <div class="dashboard-header">
      <h1>XSpeed案件研判管理平台</h1>
      <p>高效管理案件，洞察数据价值</p>
    </div>

    <!-- 统计卡片区 -->
    <el-row :gutter="30" class="stats-row">
      <!-- 案件总数卡片 -->
      <el-col :span="8">
        <el-card class="stat-card total-cases" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <i class="el-icon-folder"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ stats.totalCases }}</div>
              <div class="card-label">案件总数</div>
              <!-- <div class="card-trend">
                <span class="trend-up">↑ 12%</span> 较上月
              </div> -->
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 进行中案件卡片 -->
      <el-col :span="8">
        <el-card class="stat-card in-progress" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <i class="el-icon-refresh"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ stats.inProgress }}</div>
              <div class="card-label">进行中</div>
              <div class="progress-bar">
                <div
                  class="progress"
                  :style="{ width: progressPercentage }"
                ></div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 已完成案件卡片 -->
      <el-col :span="8">
        <el-card class="stat-card completed" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <i class="el-icon-success"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ stats.completed }}</div>
              <div class="card-label">已完成</div>
              <div class="completion-rate">完成率: {{ completionRate }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速操作区 - 优化布局 -->
    <el-card class="quick-actions">
      <div class="actions-container">
        <el-button
          type="primary"
          icon="el-icon-plus"
          @click="createCase"
          class="create-btn"
        >
          创建新案件
        </el-button>

        <el-input
          v-model="searchKeyword"
          placeholder="搜索案件名称、编号..."
          class="search-input"
          prefix-icon="el-icon-search"
          @keyup.enter="handleSearch"
        />
      </div>
    </el-card>

    <!-- 最近案件列表 -->
    <el-card class="recent-cases">
      <div slot="header" class="clearfix">
        <span class="card-title">📋 最近案件</span>
        <el-button type="text" icon="el-icon-refresh" @click="refreshCases">
          刷新
        </el-button>
      </div>

      <el-table :data="recentCases" v-loading="loading" style="width: 100%">
        <el-table-column prop="caseNumber" label="案件编号" width="150">
          <template #default="scope">
            <span class="case-number">{{ scope.row.caseNumber }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="caseName" label="案件名称">
          <template #default="scope">
            <div class="case-name">{{ scope.row.caseName }}</div>
            <div class="case-desc">{{ scope.row.description }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.caseStatus)" effect="dark">
              {{ getStatusText(scope.row.caseStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-tooltip content="查看详情" placement="top">
              <el-button
                size="mini"
                type="primary"
                icon="el-icon-view"
                @click="viewCaseDetail(scope.row.caseId)"
                class="action-btn view-btn"
              ></el-button>
            </el-tooltip>

            <!-- 数据分析按钮 - 绿色 -->
            <el-tooltip content="数据分析" placement="top">
              <el-button
                size="mini"
                type="success"
                icon="el-icon-s-data"
                @click="enterAnalysis(scope.row.caseId)"
                class="action-btn analysis-btn"
              >
              </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getCaseStats, getRecentCases } from "@/api/system/case";

export default {
  name: "Dashboard",
  data() {
    return {
      searchKeyword: "",
      stats: {
        totalCases: 0,
        inProgress: 0,
        completed: 0,
      },
      recentCases: [],
      loading: false,
    };
  },
  computed: {
    // 计算进行中案件占比
    progressPercentage() {
      if (this.stats.totalCases === 0) return "0%";
      const percentage = (this.stats.inProgress / this.stats.totalCases) * 100;
      return Math.min(100, Math.round(percentage)) + "%";
    },

    // 计算完成率
    completionRate() {
      if (this.stats.totalCases === 0) return 0;
      return Math.round((this.stats.completed / this.stats.totalCases) * 100);
    },
  },
  mounted() {
    this.loadDashboardData();
  },
  methods: {
    // 加载首页数据
    async loadDashboardData() {
      this.loading = true;
      try {
        // 获取统计信息
        const statsRes = await getCaseStats();
        this.stats = statsRes.data;

        // 获取最近案件列表
        const casesRes = await getRecentCases(10);
        this.recentCases = casesRes.data;
      } catch (error) {
        console.error("加载数据失败:", error);
        this.$message.error("数据加载失败");
      } finally {
        this.loading = false;
      }
    },

    createCase() {
      this.$router.push("/case/create");
    },

    refreshCases() {
      this.loadDashboardData();
      this.$message.success("案件列表已刷新");
    },

    viewCaseDetail(id) {
      this.$router.push(`/case/detail/${id}`);
    },

    enterAnalysis(caseId) {
      this.$message.success("开始资金流水分析...");

      // 在新标签页打开资金分析页面
      this.$tab.openPage(
        `资金分析-${caseId}`,
        `/fund-analysis/index?caseId=${caseId}`
      );
    },

    // 处理搜索
    handleSearch() {
      if (this.searchKeyword.trim()) {
        this.$router.push({
          path: "/case/list",
          query: { keyword: this.searchKeyword },
        });
      }
    },
    // 获取状态标签类型 - 使用 if-else
    getStatusType(status) {
      console.log(status);
      // 将状态转为字符串，确保比较正确
      const statusStr = String(status);

      if (statusStr === "0") {
        return "warning"; // 进行中 - 黄色
      } else if (statusStr === "1") {
        return "success"; // 已完成 - 绿色
      } else {
        return "info"; // 其他状态 - 蓝色
      }
    },

    // 获取状态文本 - 使用 if-else
    getStatusText(status) {
      // 将状态转为字符串，确保比较正确
      console.log(status);
      const statusStr = String(status);

      if (statusStr === "0") {
        return "进行中";
      } else if (statusStr === "1") {
        return "已完成";
      } else {
        return "未知状态";
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
}

.dashboard-header {
  text-align: center;
  margin-bottom: 30px;

  h1 {
    font-size: 28px;
    color: #2c3e50;
    margin-bottom: 10px;
    font-weight: 600;
  }

  p {
    font-size: 16px;
    color: #7f8c8d;
  }
}

.stats-row {
  margin-bottom: 30px;
}

.stat-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  }

  .card-content {
    display: flex;
    padding: 25px 20px;
  }

  .card-icon {
    width: 70px;
    height: 70px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20px;
    font-size: 32px;
    color: white;
  }

  .card-info {
    flex: 1;
  }

  .card-value {
    font-size: 36px;
    font-weight: bold;
    margin-bottom: 5px;
  }

  .card-label {
    font-size: 16px;
    color: #666;
    margin-bottom: 10px;
  }
}

.total-cases {
  background: linear-gradient(135deg, #3498db, #2c3e50);
  color: white;

  .card-icon {
    background: rgba(255, 255, 255, 0.2);
  }

  .card-trend {
    font-size: 14px;
    opacity: 0.9;

    .trend-up {
      color: #2ecc71;
      font-weight: bold;
    }
  }
}

.in-progress {
  background: linear-gradient(135deg, #f39c12, #e74c3c);
  color: white;

  .card-icon {
    background: rgba(255, 255, 255, 0.2);
  }

  .progress-bar {
    height: 8px;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 4px;
    overflow: hidden;
    margin-top: 10px;

    .progress {
      height: 100%;
      background: white;
      border-radius: 4px;
      transition: width 0.5s ease;
    }
  }
}

.completed {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
  color: white;

  .card-icon {
    background: rgba(255, 255, 255, 0.2);
  }

  .completion-rate {
    font-size: 14px;
    opacity: 0.9;
  }
}

.quick-actions {
  margin-bottom: 30px;
  border-radius: 12px;

  .actions-container {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .create-btn {
    padding: 12px 25px;
    font-size: 16px;
    border-radius: 8px;
    flex-shrink: 0;
  }

  .search-input {
    flex: 1;

    ::v-deep .el-input__inner {
      border-radius: 20px;
      height: 40px;
    }
  }
}

.recent-cases {
  border-radius: 12px;

  .card-title {
    font-size: 18px;
    font-weight: bold;
    color: #2c3e50;
  }

  .case-number {
    font-weight: bold;
    color: #3498db;
  }

  .case-name {
    font-weight: 500;
    margin-bottom: 5px;
  }

  .case-desc {
    font-size: 12px;
    color: #7f8c8d;
  }

  .el-tag {
    border-radius: 12px;
    padding: 0 12px;
    height: 28px;
    line-height: 28px;
  }

  .el-button {
    border-radius: 50%;
    width: 32px;
    height: 32px;
    padding: 0;

    & + .el-button {
      margin-left: 10px;
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-row {
    flex-direction: column;

    .el-col {
      width: 100%;
      margin-bottom: 20px;
    }
  }

  .actions-container {
    flex-direction: column;
    align-items: stretch !important;

    .create-btn {
      margin-bottom: 15px;
    }
  }
}
/* 操作按钮样式 */
.action-btn {
  border-radius: 50%;
  width: 32px;
  height: 32px;
  padding: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  border: none;

  & + .action-btn {
    margin-left: 10px;
  }

  i {
    font-size: 16px;
    color: white;
  }

  &:hover {
    transform: scale(1.1);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  }
}

.view-btn {
  background-color: #409eff;
  background-image: linear-gradient(to bottom, #66b1ff, #409eff);

  &:hover {
    background-color: #66b1ff;
    background-image: linear-gradient(to bottom, #79bbff, #409eff);
  }
}

.analysis-btn {
  background-color: #f56c6c;
  background-image: linear-gradient(to bottom, #f78989, #f56c6c);

  &:hover {
    background-color: #f78989;
    background-image: linear-gradient(to bottom, #f9a7a7, #f56c6c);
  }
}

/* 工具提示样式 */
.el-tooltip {
  margin: 0 5px;
}
</style>
