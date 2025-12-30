<template>
  <div class="app-container case-analysis-layout">
    <!-- 顶部案件信息栏 -->
    <div class="case-header">
      <div class="case-info">
        <h2>叶子声非柠第三轮支付宝2 (TEMP-653875)</h2>
        <div class="case-meta">
          <span>涉案金额：</span>
          <span>涉嫌人：0名</span>
        </div>
      </div>
      <div class="case-actions">
        <el-button @click="goBack">返回案件列表</el-button>
        <el-button type="primary" @click="addSuspect">添加嫌疑人</el-button>
        <el-button @click="importData">导入数据</el-button>
        <el-button type="warning" @click="generateReport">生成报告</el-button>
      </div>
    </div>

    <!-- 主体布局：左右结构 -->
    <div class="main-layout">
      <!-- 左侧：嫌疑人树 -->
      <div class="left-tree-panel">
        <div class="tree-header">
          <span>涉案人员</span>
          <el-input
            v-model="filterText"
            size="small"
            placeholder="搜索人员"
            prefix-icon="el-icon-search"
            clearable
          />
        </div>

        <el-tree
          ref="suspectTree"
          class="suspect-tree"
          :data="suspectTreeData"
          :props="defaultProps"
          :filter-node-method="filterNode"
          node-key="id"
          show-checkbox
          default-expand-all
          highlight-current
          :expand-on-click-node="false"
          @check-change="handleCheckChange"
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="custom-tree-node">
              <el-avatar :size="24" :src="data.avatar || defaultAvatar" />
              <span class="node-name">{{ node.label }}</span>
              <span class="node-tags">
                <el-tag
                  v-if="data.riskLevel === '高危'"
                  type="danger"
                  size="mini"
                  >高危</el-tag
                >
                <el-tag v-if="data.role" type="info" size="mini">{{
                  data.role
                }}</el-tag>
              </span>
            </span>
          </template>
        </el-tree>

        <div class="tree-actions">
          <el-button size="mini" @click="checkAll">全选</el-button>
          <el-button size="mini" @click="reverseSelect">反选</el-button>
          <el-button size="mini" @click="clearSelect">清除</el-button>
          <el-button
            type="primary"
            size="mini"
            @click="smartAnalysis"
            :disabled="selectedCount === 0"
          >
            智能分析选中人员 ({{ selectedCount }})
          </el-button>
        </div>
      </div>

      <!-- 右侧：分析标签页 -->
      <div class="right-analysis-panel">
        <el-tabs v-model="activeTab" type="border-card">
          <el-tab-pane label="人员信息" name="personDetail">
            <person-detail
              v-if="activeTab === 'personDetail' && selectedPerson"
              :person-id="selectedPersonId"
            />
          </el-tab-pane>
          <el-tab-pane label="人员快速分析" name="quickAnalysis">
            <!-- <quick-analysis
              v-if="activeTab === 'quickAnalysis'"
              :person="selectedPerson"
              :persons="selectedPersons"
            /> -->
            <quick-analysis
              v-if="activeTab === 'quickAnalysis' && selectedPersonId"
              :person-id="Number(selectedPersonId)"
              :key="selectedPersonId"
            />
          </el-tab-pane>
          <el-tab-pane label="人员关系分析" name="personRelation">
            <person-relation
              v-if="activeTab === 'personRelation'"
              :person-ids="selectedPersonIds"
              @navigate-to-person="activeTab = 'personDetail'"
            />
          </el-tab-pane>

          <el-tab-pane label="关系图谱" name="relation">
            <relation-graph
              v-if="activeTab === 'relation'"
              :person-ids="selectedPersonIds"
            />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script>
import { getCase } from "@/api/system/case";
import { getSuspectsByCase } from "@/api/person";
import QuickAnalysis from "./components/QuickAnalysis";
import PersonRelation from "./components/PersonRelation";
import TrajectoryCollision from "./components/TrajectoryCollision";
import RelationGraph from "./components/RelationGraph";
import PersonDetail from "./components/PersonDetail";
import defaultAvatar from "@/assets/images/default-avatar.png";

export default {
  name: "CaseAnalysis",
  components: {
    QuickAnalysis,
    PersonRelation,
    TrajectoryCollision,
    RelationGraph,
    PersonDetail,
  },
  data() {
    return {
      caseId: null,
      caseInfo: {
        caseName: "",
        caseNumber: "",
        amount: "",
        suspectCount: 0,
      },
      activeTab: "personDetail",
      filterText: "",
      suspectTreeData: [],
      defaultProps: {
        children: "children",
        label: "name", // 修正：使用 name 而不是 label
      },
      selectedPersonIds: [],
      selectedPersons: [],
      selectedPerson: null,
      defaultAvatar: defaultAvatar,
    };
  },
  computed: {
    selectedCount() {
      return this.selectedPersonIds.length;
    },
    selectedPersonId() {
      return this.selectedCount === 1 ? this.selectedPersonIds[0] : null;
    },
  },
  watch: {
    filterText(val) {
      this.$refs.suspectTree && this.$refs.suspectTree.filter(val);
    },
    "$route.query.caseId": {
      immediate: true,
      handler(newVal) {
        if (newVal) {
          this.caseId = newVal;
          this.loadCaseInfo();
          this.loadCaseSuspects();
        }
      },
    },
  },
  created() {
    this.caseId = this.$route.query.caseId;
    if (this.caseId) {
      this.loadCaseInfo();
      this.loadCaseSuspects();
    }
  },
  methods: {
    // 加载案件信息
    async loadCaseInfo() {
      try {
        const response = await getCase(this.caseId);
        this.caseInfo = response.data;
      } catch (error) {
        console.error("加载案件信息失败", error);
        this.$message.error("加载案件信息失败");
      }
    },

    // 加载嫌疑人数据
    async loadCaseSuspects() {
      try {
        const response = await getSuspectsByCase(this.caseId);
        console.log("原始数据:", response);

        // 将平铺数组转换为树形结构
        this.suspectTreeData = this.convertToTreeData(response);
        console.log("转换后数据:", this.suspectTreeData);

        // 强制更新树形控件
        this.$nextTick(() => {
          if (this.$refs.suspectTree) {
            this.$refs.suspectTree.setCurrentKey(null);
          }
        });
        // 自动选中第一个人员
        this.$nextTick(() => {
          if (this.suspectTreeData.length > 0) {
            const firstPerson = this.suspectTreeData[0];
            this.$refs.suspectTree.setChecked(firstPerson, true, true);
            console.log("已自动选中第一个人员:", firstPerson.name);
          }
        });
      } catch (error) {
        console.error("加载嫌疑人数据失败", error);
        this.$message.error("加载嫌疑人数据失败");
      }
    },

    // 将平铺数据转换为树形数据
    convertToTreeData(flatData) {
      if (!flatData || !Array.isArray(flatData)) return [];

      return flatData.map((item) => {
        return {
          id: item.id,
          name: item.name, // 树形控件会使用这个字段显示
          role: item.role,
          riskLevel: item.riskLevel,
          avatar: item.avatar,
          children: [], // 空子节点数组
        };
      });
    },

    // 树节点过滤
    filterNode(value, data) {
      if (!value) return true;
      return data.name && data.name.toLowerCase().includes(value.toLowerCase());
    },

    // 树节点勾选变化
    handleCheckChange() {
      const checkedNodes = this.$refs.suspectTree.getCheckedNodes();
      this.selectedPersonIds = checkedNodes.map((node) => node.id);
      this.selectedPersons = checkedNodes;

      // 更新选中的单个人员
      if (this.selectedPersonIds.length === 1) {
        this.selectedPerson = checkedNodes[0];
      } else {
        this.selectedPerson = null;
      }
    },

    // 树节点点击
    handleNodeClick(data) {
      this.$refs.suspectTree.setChecked(data, true, true);
    },

    // 全选
    checkAll() {
      this.$refs.suspectTree.setCheckedNodes(this.suspectTreeData);
    },

    // 反选
    reverseSelect() {
      const allNodes = this.$refs.suspectTree.getNodes();
      allNodes.forEach((node) => {
        this.$refs.suspectTree.setChecked(node, !node.checked);
      });
    },

    // 清除选择
    clearSelect() {
      this.$refs.suspectTree.setCheckedKeys([]);
    },

    // 智能分析
    smartAnalysis() {
      if (this.selectedCount === 0) {
        this.$message.warning("请先选择人员");
        return;
      }

      if (this.selectedCount === 1) {
        this.activeTab = "quickAnalysis";
      } else if (this.selectedCount === 2) {
        this.activeTab = "trajectory";
      } else {
        this.activeTab = "relation";
      }
    },

    // 返回案件列表
    goBack() {
      this.$router.push("/case/list");
    },

    // 添加嫌疑人
    addSuspect() {
      this.$message.info("打开添加嫌疑人对话框");
    },

    // 导入数据
    importData() {
      this.$message.info("打开导入数据对话框");
    },

    // 生成报告
    generateReport() {
      this.$message.info("生成案件分析报告");
    },
  },
};
</script>

<style lang="scss" scoped>
.case-analysis-layout {
  height: 100%;
  display: flex;
  flex-direction: column;

  .case-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 15px 20px;
    background: #f8f9fa;
    border-bottom: 1px solid #e9ecef;
    margin-bottom: 0;

    .case-info {
      h2 {
        margin: 0 0 8px 0;
        font-size: 18px;
        color: #303133;
      }

      .case-meta {
        font-size: 14px;
        color: #606266;

        span {
          margin-right: 20px;
        }
      }
    }

    .case-actions {
      .el-button {
        margin-left: 10px;
      }
    }
  }

  .main-layout {
    flex: 1;
    display: flex;
    overflow: hidden;
    margin-top: 0;

    .left-tree-panel {
      width: 320px;
      border-right: 1px solid #e9ecef;
      display: flex;
      flex-direction: column;
      background: #fff;

      .tree-header {
        padding: 15px;
        border-bottom: 1px solid #e9ecef;
        display: flex;
        align-items: center;

        span {
          font-weight: bold;
          margin-right: 10px;
          min-width: 60px;
        }

        .el-input {
          flex: 1;
        }
      }

      .suspect-tree {
        flex: 1;
        padding: 10px;
        overflow-y: auto;

        .custom-tree-node {
          display: flex;
          align-items: center;
          width: 100%;

          .el-avatar {
            margin-right: 8px;
          }

          .node-name {
            flex: 1;
            margin-right: 8px;
            font-size: 14px; /* 修改这个值 */
          }

          .node-tags {
            .el-tag {
              margin-left: 4px;
            }
          }
        }
      }

      .tree-actions {
        padding: 15px;
        border-top: 1px solid #e9ecef;
        display: flex;
        flex-wrap: wrap;
        gap: 8px;

        .el-button {
          flex: 1;
          min-width: 60px;
        }
      }
    }

    .right-analysis-panel {
      flex: 1;
      display: flex;
      flex-direction: column;
      overflow: hidden;

      ::v-deep .el-tabs {
        flex: 1;
        display: flex;
        flex-direction: column;

        .el-tabs__content {
          flex: 1;
          padding: 0;
          overflow: auto;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 1200px) {
  .main-layout {
    flex-direction: column !important;

    .left-tree-panel {
      width: 100% !important;
      height: 300px;
      border-right: none !important;
      border-bottom: 1px solid #e9ecef;
    }

    .right-analysis-panel {
      height: calc(100% - 300px);
    }
  }
}
</style>
