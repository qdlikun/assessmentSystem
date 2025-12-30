<template>
  <div class="person-relation">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-progress
        type="circle"
        :percentage="progress"
        :status="progressStatus"
      />
      <p class="loading-text">{{ loadingText }}</p>
    </div>

    <!-- 人员不足提示 -->
    <div v-else-if="personIds.length < 2" class="empty-container">
      <el-empty description="请至少选择两个人进行关系分析">
        <el-button type="primary" @click="navigateToPersonSelection"
          >去选择人员</el-button
        >
      </el-empty>
    </div>

    <!-- 分析结果展示 -->
    <div v-else>
      <!-- 摘要信息 -->
      <el-alert
        :title="`分析完成，共发现 ${summary.marriageCount} 条婚姻关系，${summary.vehicleCount} 条车辆共享，${summary.accommodationCount} 条同住记录，${summary.travelCount} 条出国重叠记录`"
        type="success"
        show-icon
        :closable="false"
        class="summary-alert"
      />

      <!-- 标签页展示 -->
      <el-tabs v-model="activeTab" type="border-card" class="analysis-tabs">
        <!-- 婚姻关系 -->
        <el-tab-pane label="婚姻关系" name="marriage">
          <h3 class="tab-title">婚姻关系分析</h3>
          <el-table
            :data="results.marriageRelations"
            border
            stripe
            empty-text="未发现婚姻关系"
          >
            <el-table-column prop="personA" label="人员A" width="120" />
            <el-table-column prop="personB" label="人员B" width="120" />
            <el-table-column
              prop="registrationDate"
              label="登记日期"
              width="150"
            >
              <template slot-scope="{ row }">
                {{ row.registrationDate | dateFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="registrationUnit" label="登记单位" />
          </el-table>
        </el-tab-pane>

        <!-- 车辆共享 -->
        <el-tab-pane label="车辆共享" name="vehicle">
          <h3 class="tab-title">车辆共享分析</h3>
          <el-table
            :data="results.vehicleRelations"
            border
            stripe
            empty-text="未发现车辆共享关系"
          >
            <el-table-column prop="personA" label="人员A" width="120" />
            <el-table-column prop="personB" label="人员B" width="120" />
            <el-table-column
              prop="sharedVehicleCount"
              label="共享车辆数"
              width="100"
            />
            <el-table-column prop="sharedPlates" label="共享车牌号">
              <template slot-scope="{ row }">
                <el-tag
                  v-for="plate in row.sharedPlates.split(',')"
                  :key="plate"
                  type="info"
                  style="margin-right: 5px"
                >
                  {{ plate }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 同住酒店 -->
        <el-tab-pane label="同住酒店" name="accommodation">
          <h3 class="tab-title">同住酒店分析</h3>
          <el-table
            :data="results.accommodationRelations"
            border
            stripe
            empty-text="未发现同住酒店记录"
          >
            <el-table-column prop="personA" label="人员A" width="120" />
            <el-table-column prop="personB" label="人员B" width="120" />
            <el-table-column prop="hotelName" label="酒店名称" width="180" />
            <el-table-column prop="roomA" label="房间A" width="100" />
            <el-table-column prop="roomB" label="房间B" width="100" />
            <el-table-column
              prop="personACheckin"
              label="A入住时间"
              width="150"
            >
              <template slot-scope="{ row }">
                {{ row.personACheckin | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column
              prop="personACheckout"
              label="A离店时间"
              width="150"
            >
              <template slot-scope="{ row }">
                {{ row.personACheckout | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column
              prop="personBCheckin"
              label="B入住时间"
              width="150"
            >
              <template slot-scope="{ row }">
                {{ row.personBCheckin | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column
              prop="personBCheckout"
              label="B离店时间"
              width="150"
            >
              <template slot-scope="{ row }">
                {{ row.personBCheckout | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapStart" label="重叠开始" width="150">
              <template slot-scope="{ row }">
                {{ row.overlapStart | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapEnd" label="重叠结束" width="150">
              <template slot-scope="{ row }">
                {{ row.overlapEnd | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapDays" label="重叠天数" width="100" />
            <el-table-column prop="sameRoom" label="是否同房" width="100">
              <template slot-scope="{ row }">
                <el-tag :type="row.sameRoom === '是' ? 'success' : 'info'">
                  {{ row.sameRoom }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 出国记录 -->
        <el-tab-pane label="出国记录" name="travel">
          <h3 class="tab-title">出国记录分析</h3>
          <el-table
            :data="results.travelRelations"
            border
            stripe
            empty-text="未发现出国重叠记录"
          >
            <el-table-column prop="personA" label="人员A" width="120" />
            <el-table-column prop="personB" label="人员B" width="120" />
            <el-table-column prop="country" label="国家" width="120" />
            <el-table-column prop="personADepart" label="A出发时间" width="150">
              <template slot-scope="{ row }">
                {{ row.personADepart | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="personAReturn" label="A返回时间" width="150">
              <template slot-scope="{ row }">
                {{ row.personAReturn | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="personBDepart" label="B出发时间" width="150">
              <template slot-scope="{ row }">
                {{ row.personBDepart | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="personBReturn" label="B返回时间" width="150">
              <template slot-scope="{ row }">
                {{ row.personBReturn | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapStart" label="重叠开始" width="150">
              <template slot-scope="{ row }">
                {{ row.overlapStart | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapEnd" label="重叠结束" width="150">
              <template slot-scope="{ row }">
                {{ row.overlapEnd | datetimeFormat }}
              </template>
            </el-table-column>
            <el-table-column prop="overlapDays" label="重叠天数" width="100" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { unifiedRelationAnalysis } from "@/api/person";

export default {
  name: "PersonRelation",
  props: {
    personIds: {
      type: Array,
      required: true,
      default: () => [],
    },
  },
  data() {
    return {
      loading: false,
      progress: 0,
      progressStatus: "success",
      loadingText: "正在分析人员关系...",
      activeTab: "marriage",
      results: {
        marriageRelations: [],
        vehicleRelations: [],
        accommodationRelations: [],
        travelRelations: [],
      },
      summary: {
        marriageCount: 0,
        vehicleCount: 0,
        accommodationCount: 0,
        travelCount: 0,
      },
    };
  },
  watch: {
    personIds: {
      immediate: true,
      handler(newVal) {
        if (newVal.length >= 2) {
          this.handleAnalysis();
        }
      },
    },
  },
  methods: {
    // 执行分析
    async handleAnalysis() {
      if (this.personIds.length < 2) return;

      this.loading = true;
      this.progress = 0;
      this.progressStatus = "success";
      this.loadingText = "正在分析人员关系...";

      try {
        // 调用统一分析接口
        const response = await unifiedRelationAnalysis(this.personIds);
        this.results = response.data;
        console.log("api结果", this.results);

        // 更新摘要信息
        this.summary = {
          marriageCount: this.results.marriageRelations.length,
          vehicleCount: this.results.vehicleRelations.length,
          accommodationCount: this.results.accommodationRelations.length,
          travelCount: this.results.travelRelations.length,
        };

        // 自动跳转到第一个有结果的标签页
        if (this.results.marriageRelations.length > 0) {
          this.activeTab = "marriage";
        } else if (this.results.data.vehicleRelations.length > 0) {
          this.activeTab = "vehicle";
        } else if (this.results.accommodationRelations.length > 0) {
          this.activeTab = "accommodation";
        } else if (this.results.travelRelations.length > 0) {
          this.activeTab = "travel";
        }
      } catch (error) {
        console.error("分析失败", error);
        this.progressStatus = "exception";
        this.loadingText = "分析失败: " + error.message;
        setTimeout(() => {
          this.loading = false;
        }, 2000);
      } finally {
        // 确保进度条完成
        this.progress = 100;
        setTimeout(() => {
          this.loading = false;
        }, 500);
      }
    },

    // 导航到人员选择
    navigateToPersonSelection() {
      this.$emit("navigate-to-person");
    },
  },
  filters: {
    dateFormat(value) {
      if (!value) return "";
      return new Date(value).toLocaleDateString();
    },
    datetimeFormat(value) {
      if (!value) return "";
      return new Date(value).toLocaleString();
    },
  },
};
</script>
<style scoped>
/* 添加左侧边距 */
.tab-title {
  margin-left: 15px; /* 添加左侧外边距 */
}

/* 为所有表格添加左侧边距 */
.el-table {
  margin-left: 15px; /* 添加左侧外边距 */
  margin-right: 15px; /* 添加右侧外边距保持平衡 */
  margin-bottom: 15px; /* 添加底部外边距 */
}

/* 响应式设计 - 在小屏幕上减小边距 */
@media (max-width: 768px) {
  .tab-title {
    margin-left: 10px;
  }

  .el-table {
    margin-left: 10px;
    margin-right: 10px;
  }
}

/* 以下是原有样式保持不变 */
.person-relation {
  padding: 20px;
  min-height: 500px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.loading-text {
  margin-top: 20px;
  font-size: 16px;
  color: #606266;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.summary-alert {
  margin-bottom: 20px;
}

.analysis-tabs {
  margin-top: 20px;
}

.tab-title {
  margin-bottom: 15px;
  color: #409eff;
  padding-left: 15px;
  border-left: 4px solid #409eff;
}

.el-table {
  margin-top: 10px;
}

.el-table th {
  background-color: #f5f7fa;
  font-weight: bold;
}

.el-table__body-wrapper {
  max-height: 500px;
  overflow-y: auto;
}

.el-tabs__content {
  padding: 15px;
}

.el-tabs--border-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.el-empty {
  padding: 40px 0;
}

@media (max-width: 768px) {
  .el-table {
    overflow-x: auto;
    display: block;
  }

  .el-table__body-wrapper {
    overflow-x: auto;
  }
}
</style>
