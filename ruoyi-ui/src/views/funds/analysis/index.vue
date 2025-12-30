<template>
  <div class="app-container">
    <div class="layout-container">
      <!-- 左侧树形面板 -->
      <div class="left-panel" :style="{ width: leftPanelWidth + 'px' }">
        <div class="panel-content">
          <div class="panel-header">
            <span class="title">待分析对象</span>
            <el-button type="text" class="split-btn" @click="handleSplitData"
              >数据拆分</el-button
            >
          </div>

          <div class="case-info">
            <el-tag type="success" size="small">案件ID: {{ caseId }}</el-tag>
          </div>

          <div class="search-box">
            <el-input
              v-model="filterText"
              placeholder="搜索用户或账号"
              prefix-icon="el-icon-search"
              size="small"
              clearable
              @input="handleFilter"
            />
          </div>

          <div class="tree-container">
            <el-tree
              ref="treeRef"
              :data="treeData"
              :props="treeProps"
              :filter-node-method="filterNode"
              show-checkbox
              node-key="id"
              highlight-current
              @check="handleCheckChange"
              v-loading="loading"
              :empty-text="emptyText"
            >
              <template #default="{ node, data }">
                <span class="custom-tree-node">
                  <i
                    v-if="data.type === 'user'"
                    class="el-icon-user user-icon"
                  ></i>
                  <i v-else class="el-icon-bank-card account-icon"></i>
                  <span class="node-label">
                    <!-- 直接使用API返回的displayName -->
                    {{ data.displayName || data.name }}
                  </span>
                </span>
              </template>
            </el-tree>
          </div>

          <div class="tree-actions">
            <el-button size="mini" @click="selectAll">全选</el-button>
            <el-button size="mini" @click="clearSelection">清空</el-button>
          </div>
        </div>
      </div>

      <!-- 分割条 -->
      <div class="splitter" @mousedown="startDrag">
        <div class="splitter-handle" @click="toggleLeftPanel">
          <i class="el-icon-d-arrow-left" v-if="!isLeftPanelHidden"></i>
          <i class="el-icon-d-arrow-right" v-else></i>
        </div>
      </div>

      <!-- 右侧分析面板 -->
      <div class="right-panel">
        <div class="panel-content">
          <div class="panel-header">
            <span class="title">资金分析</span>
            <span class="selected-info">
              已选择 {{ userCount }} 个用户，{{ accountCount }} 个账号
            </span>
          </div>

          <div class="tabs-container">
            <div class="tabs-header">
              <div
                v-for="tab in tabs"
                :key="tab.name"
                :class="['tab', { active: activeTab === tab.name }]"
                @click="activeTab = tab.name"
              >
                {{ tab.label }}
              </div>
            </div>

            <!-- 动态组件区域 -->
            <div class="tab-content">
              <!-- 概览分析组件 -->
              <OverviewAnalysis
                v-if="activeTab === 'overview'"
                :selected-users="selectedUsers"
                :selected-accounts="selectedAccounts"
                :user-count="userCount"
                :account-count="accountCount"
                :case-id="caseId"
              />
              <InflowAnalysis
                v-if="activeTab === 'inflow'"
                :selected-users="selectedUsers"
                :selected-accounts="selectedAccounts"
                :user-count="userCount"
                :account-count="accountCount"
                :case-id="Number(caseId)"
              />
              <OutflowAnalysis
                v-if="activeTab === 'outflow'"
                :selected-users="selectedUsers"
                :selected-accounts="selectedAccounts"
                :user-count="userCount"
                :account-count="accountCount"
                :case-id="Number(caseId)"
              />
              <IpAnalysis
                v-if="activeTab === 'ipanalysis'"
                :selected-users="selectedUsers"
                :selected-accounts="selectedAccounts"
                :user-count="userCount"
                :account-count="accountCount"
                :case-id="Number(caseId)"
              />
              <FullFieldQuery
                v-if="activeTab === 'ffquery'"
                ref="fullFieldQueryRef"
                :selected-users="selectedUsers"
                :selected-accounts="selectedAccounts"
                :user-count="userCount"
                :account-count="accountCount"
                :case-id="Number(caseId)"
              />
              <AccountRiskRating
                v-if="activeTab === 'accrisk'"
                ref="accountRiskRatingRef"
                :accounts="selectedAccounts"
                :case-id="Number(caseId)"
              />
              <RiskReport
                v-if="activeTab === 'report'"
                :selected-users="selectedUsers"
                :accounts="selectedAccounts"
                :case-id="Number(caseId)"
                ref="riskReportRef"
              />

              <!-- 其他标签页内容 -->
              <!-- <div v-if="activeTab !== 'overview'" class="empty-state">
                <i :class="getTabIcon(activeTab)"></i>
                <p>{{ getTabLabel(activeTab) }}功能开发中</p>
              </div> -->
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getAccountTree, splitData as apiSplitData } from "@/api/fund/analysis";
import { Message, MessageBox } from "element-ui";
import OverviewAnalysis from "./components/OverviewAnalysis.vue";
import InflowAnalysis from "./components/InflowAnalysis.vue";
import OutflowAnalysis from "./components/OutflowAnalysis.vue";
import FullFieldQuery from "./components/flowQurey.vue";
import AccountRiskRating from "./components/AccountRiskRating.vue";
import RiskReport from "./components/RiskReport.vue";
import IpAnalysis from "./components/IpAnalysis.vue";

export default {
  name: "FundAnalysis",
  components: {
    OverviewAnalysis,
    InflowAnalysis,
    OutflowAnalysis,
    FullFieldQuery,
    AccountRiskRating,
    RiskReport,
    IpAnalysis,
  },
  props: {
    caseId: {
      type: String,
      default: "3",
    },
  },
  data() {
    return {
      // 分割条控制
      leftPanelWidth: 300,
      minLeftWidth: 200,
      maxLeftWidth: 500,
      isLeftPanelHidden: false,
      isDragging: false,
      startX: 0,
      startWidth: 0,

      // 树形数据
      treeData: [],
      loading: false,
      filterText: "",
      treeProps: {
        children: "children",
        label: "name",
      },
      emptyText: "加载中...",

      // 选中的节点（分开统计）
      selectedNodes: [],
      selectedUsers: [], // 单独存储选中的用户
      selectedAccounts: [], // 单独存储选中的账号
      userCount: 0,
      accountCount: 0,
      selectedCount: 0,
      selectedAccountNumber: "",
      riskReportRef: null, // 用于引用报告组件

      // 标签页
      tabs: [
        { name: "overview", label: "概览" },
        { name: "inflow", label: "流入分析" },
        { name: "outflow", label: "流出分析" },
        { name: "ipanalysis", label: "IP分析" },
        { name: "ffquery", label: "综合查询" },
        { name: "accrisk", label: "账户评级" },
        { name: "report", label: "风险报告" },
      ],
      activeTab: "overview",
    };
  },
  watch: {
    caseId: {
      immediate: true,
      handler(newVal) {
        if (newVal) {
          this.loadTreeData();
        }
      },
    },
  },
  mounted() {
    this.loadTreeData();
    // 添加全局事件监听
    document.addEventListener("mousemove", this.handleDrag);
    document.addEventListener("mouseup", this.stopDrag);
  },
  beforeDestroy() {
    // 移除全局事件监听
    document.removeEventListener("mousemove", this.handleDrag);
    document.removeEventListener("mouseup", this.stopDrag);
  },
  methods: {
    // 加载树形数据
    loadTreeData() {
      this.loading = true;
      this.emptyText = "加载中...";

      getAccountTree({ caseId: this.caseId })
        .then((response) => {
          if (response.code === 200) {
            // 直接使用API返回的数据
            this.treeData = response.data || [];
            this.loading = false;

            if (this.treeData.length === 0) {
              this.emptyText = "暂无数据";
            } else {
              // 确保账号节点正确显示
              this.ensureAccountDisplay();
            }
          } else {
            throw new Error(response.msg || "获取数据失败");
          }
        })
        .catch((error) => {
          console.error("加载树形数据失败:", error);
          this.loading = false;
          this.emptyText = "加载失败";
          Message.error("加载树形数据失败: " + error.message);
        });
    },

    // 确保账号节点正确显示
    ensureAccountDisplay() {
      // 遍历所有用户节点，确保账号节点有正确的显示名称
      this.treeData.forEach((userNode) => {
        if (userNode.children && userNode.children.length > 0) {
          userNode.children.forEach((accountNode) => {
            // 如果账号节点没有displayName，使用name作为显示名称
            if (!accountNode.displayName && accountNode.name) {
              accountNode.displayName = this.formatAccountDisplay(
                accountNode.name
              );
            }
          });
        }
      });
    },

    // 格式化账号显示
    formatAccountDisplay(account) {
      if (!account) return "";
      // 根据图片中的显示方式，可能只需要显示部分账号
      if (account.length > 15) {
        return account.substring(0, 15) + "...";
      }
      return account;
    },

    // 数据拆分
    handleSplitData() {
      MessageBox.confirm("此操作将执行数据拆分，是否继续？", "提示", {
        type: "warning",
      })
        .then(() => {
          apiSplitData()
            .then((response) => {
              Message.success("数据拆分成功");
              this.loadTreeData();
            })
            .catch((error) => {
              Message.error("数据拆分失败");
            });
        })
        .catch(() => {});
    },

    // 树节点过滤
    filterNode(value, data) {
      if (!value) return true;
      return data.name.toLowerCase().includes(value.toLowerCase());
    },

    // 处理搜索过滤
    handleFilter() {
      this.$refs.treeRef.filter(this.filterText);
    },

    // 复选框变化 - 修复：正确获取选中节点并分开统计
    handleCheckChange() {
      // 使用getCheckedNodes()方法获取选中的节点
      const checkedNodes = this.$refs.treeRef.getCheckedNodes();

      // 分开统计用户和账号
      this.selectedUsers = checkedNodes.filter((node) => node.type === "user");
      this.selectedAccounts = checkedNodes.filter(
        (node) => node.type === "account"
      );

      this.userCount = this.selectedUsers.length;
      this.accountCount = this.selectedAccounts.length;
      this.selectedCount = checkedNodes.length;
      this.selectedNodes = checkedNodes;

      console.log("勾选变化:", this.selectedCount, "个节点");
      console.log(
        "其中用户:",
        this.userCount,
        "个，账号:",
        this.accountCount,
        "个"
      );
      if (this.selectedAccounts.length > 0) {
        this.selectedAccountNumber = this.selectedAccounts[0].accountNumber;
      } else {
        this.selectedAccountNumber = "";
      }
      console.log("勾选的用户", this.selectedUsers);
      console.log("勾选的账号", this.selectedAccounts);
      // 更新 selectedUsers 和 selectedAccounts
      this.updateFullFieldSelection(); // 调用新方法
      // 如果当前在报告标签页，刷新报告
      if (this.activeTab === "report" && this.$refs.riskReportRef) {
        this.$refs.riskReportRef.refreshReport();
      }
    },
    updateFullFieldSelection() {
      if (this.$refs.fullFieldQueryRef) {
        this.$refs.fullFieldQueryRef.setSelectedUsersAndAccounts(
          this.selectedUsers.map((user) => user.id),
          this.selectedAccounts.map((account) => account.id)
        );
      }
    },

    // 全选
    selectAll() {
      const allKeys = this.getAllNodeKeys(this.treeData);
      this.$refs.treeRef.setCheckedKeys(allKeys);
    },

    // 清空选择
    clearSelection() {
      this.$refs.treeRef.setCheckedKeys([]);
    },

    // 获取所有节点key
    getAllNodeKeys(nodes) {
      let keys = [];
      nodes.forEach((node) => {
        keys.push(node.id);
        if (node.children && node.children.length > 0) {
          keys = keys.concat(this.getAllNodeKeys(node.children));
        }
      });
      return keys;
    },

    // 开始拖动分割条
    startDrag(event) {
      event.preventDefault();
      this.isDragging = true;
      this.startX = event.clientX;
      this.startWidth = this.leftPanelWidth;

      // 添加拖动样式
      document.body.classList.add("dragging");
    },

    // 处理拖动
    handleDrag(event) {
      if (!this.isDragging) return;

      const deltaX = event.clientX - this.startX;
      let newWidth = this.startWidth + deltaX;

      // 限制宽度范围
      newWidth = Math.max(
        this.minLeftWidth,
        Math.min(this.maxLeftWidth, newWidth)
      );
      this.leftPanelWidth = newWidth;
    },

    // 停止拖动
    stopDrag() {
      if (!this.isDragging) return;

      this.isDragging = false;
      document.body.classList.remove("dragging");
    },

    // 切换左侧面板显示/隐藏
    toggleLeftPanel() {
      this.isLeftPanelHidden = !this.isLeftPanelHidden;
      if (this.isLeftPanelHidden) {
        this.leftPanelWidth = 0;
      } else {
        this.leftPanelWidth = 300;
      }
    },

    // 获取标签页图标
    getTabIcon(tabName) {
      const icons = {
        overview: "el-icon-data-analysis",
        inflow: "el-icon-money",
        outflow: "el-icon-sold-out",
        graph: "el-icon-share",
      };
      return icons[tabName] || "el-icon-question";
    },

    // 获取标签页标签
    getTabLabel(tabName) {
      const labels = {
        overview: "概览",
        inflow: "流入分析",
        outflow: "流出分析",
        graph: "交易图谱",
      };
      return labels[tabName] || "未知";
    },
  },
};
</script>

<style scoped>
.app-container {
  height: 100vh;
  padding: 0;
  overflow: hidden;
  background: #f0f2f5;
}

.layout-container {
  display: flex;
  height: 100%;
  width: 100%;
  position: relative;
}

/* 左侧面板样式 */
.left-panel {
  height: 100%;
  background: white;
  border-right: 1px solid #e6e8eb;
  transition: width 0.3s ease;
  overflow: hidden;
  flex-shrink: 0;
}

.panel-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 16px;
  width: 100%;
  box-sizing: border-box;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.title {
  font-weight: 600;
  font-size: 16px;
  color: #1f2d3d;
}

.split-btn {
  color: #409eff;
  font-size: 14px;
  padding: 4px 8px;
}

.case-info {
  margin-bottom: 16px;
  text-align: center;
}

.search-box {
  margin-bottom: 16px;
}

.tree-container {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 16px;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  width: 100%;
}

.user-icon {
  color: #409eff;
  margin-right: 8px;
  font-size: 14px;
}

.account-icon {
  color: #67c23a;
  margin-right: 8px;
  font-size: 14px;
}

.node-label {
  font-size: 14px;
}

.tree-actions {
  display: flex;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* 分割条样式 */
.splitter {
  width: 8px;
  background: #f0f0f0;
  cursor: col-resize;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 10;
  transition: background-color 0.2s;
  flex-shrink: 0;
}

.splitter:hover {
  background: #e0e0e0;
}

.splitter-handle {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #909399;
  font-size: 12px;
}

.splitter-handle:hover {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

/* 右侧面板样式 */
.right-panel {
  flex: 1;
  height: 100%;
  background: white;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.right-panel .panel-content {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.selected-info {
  font-size: 14px;
  color: #909399;
}

.tabs-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.tabs-header {
  display: flex;
  border-bottom: 1px solid #e6e8eb;
  margin-bottom: 20px;
}

.tab {
  padding: 8px 16px;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  font-size: 14px;
  color: #606266;
  transition: all 0.3s;
}

.tab.active {
  color: #409eff;
  border-bottom-color: #409eff;
}

.tab:hover {
  color: #409eff;
}

.tab-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.empty-state {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 14px;
}

/* 拖动时的全局样式 */
body.dragging {
  cursor: col-resize !important;
  user-select: none;
}

body.dragging * {
  cursor: col-resize !important;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .layout-container {
    flex-direction: column;
  }

  .left-panel {
    width: 100% !important;
    height: 40vh;
  }

  .splitter {
    width: 100%;
    height: 8px;
    cursor: row-resize;
  }

  .right-panel {
    width: 100% !important;
    height: calc(60vh - 8px);
  }
}
/* 保持原有样式，只添加滚动修复 */
.right-panel {
  flex: 1;
  height: 100%;
  background: white;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-width: 0; /* 新增：防止flex溢出 */
}

.right-panel .panel-content {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 新增：关键修复 */
}

.tabs-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 新增：关键修复 */
}

.tab-content {
  flex: 1;
  min-height: 0; /* 新增：关键修复 */
  overflow-y: auto; /* 新增：启用滚动 */
}

/* 响应式修复 */
@media (max-width: 768px) {
  .layout-container {
    flex-direction: column;
  }

  .left-panel {
    width: 100% !important;
    height: 40vh;
  }

  .right-panel {
    width: 100% !important;
    height: calc(60vh - 8px);
  }
}
</style>
