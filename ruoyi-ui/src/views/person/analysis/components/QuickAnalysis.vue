<template>
  <div class="person-rating">
    <!-- 添加保护条件 -->
    <template v-if="rating && rating.name">
      <!-- 头部信息 -->
      <div class="header">
        <h2>{{ rating.name }} - {{ rating.idCard || "无身份证信息" }}</h2>
        <div :class="['risk-level', riskLevelClass]">
          {{ rating.riskLevel }}
        </div>
      </div>

      <!-- 评分概览 -->
      <div class="rating-summary">
        <div class="total-score">
          <h3>综合评分</h3>
          <div class="score-circle" :style="scoreCircleStyle">
            <div class="score-value">
              {{ Math.round(rating.totalScore) }}
            </div>
          </div>
        </div>

        <div class="tags">
          <h3>人员标签</h3>
          <div class="tag-list">
            <el-tag
              v-for="tag in tagsArray"
              :key="tag"
              :type="tagType(tag)"
              class="tag-item"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 维度雷达图 -->
      <div class="dimension-chart">
        <h3>风险维度分析</h3>
        <!-- ✅ 增加容器样式，确保雷达图不会溢出 -->
        <div class="radar-container">
          <radar-chart :scores="dimensionScores" :labels="dimensionLabels" />
        </div>
      </div>

      <!-- 详细指标 -->
      <div class="detail-metrics">
        <h3>详细指标</h3>
        <div class="metrics-grid">
          <div class="metric-card">
            <div class="metric-title">身份可信度</div>
            <div class="metric-value">{{ rating.identityScore }}</div>
            <div class="metric-description">基于身份信息一致性评估</div>
          </div>

          <div class="metric-card">
            <div class="metric-title">行为风险</div>
            <div class="metric-value">{{ rating.behaviorScore }}</div>
            <div class="metric-description">违章、出入境等行为评估</div>
          </div>

          <div class="metric-card">
            <div class="metric-title">社会关系</div>
            <div class="metric-value">{{ rating.socialScore }}</div>
            <div class="metric-description">社交网络复杂度评估</div>
          </div>

          <div class="metric-card">
            <div class="metric-title">时空轨迹</div>
            <div class="metric-value">{{ rating.trajectoryScore }}</div>
            <div class="metric-description">活动范围和频率评估</div>
          </div>

          <div class="metric-card">
            <div class="metric-title">经济状况</div>
            <div class="metric-value">{{ rating.economicScore }}</div>
            <div class="metric-description">资产和消费水平评估</div>
          </div>
        </div>
      </div>

      <!-- 具体数据指标 -->
      <div class="data-metrics">
        <h3>具体数据</h3>
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="data-card">
              <div class="data-icon">
                <i class="el-icon-warning-outline"></i>
              </div>
              <div class="data-content">
                <div class="data-value">{{ rating.violationCount }}</div>
                <div class="data-label">交通违章次数</div>
              </div>
            </div>
          </el-col>

          <el-col :span="6">
            <div class="data-card">
              <div class="data-icon">
                <i class="el-icon-s-promotion"></i>
              </div>
              <div class="data-content">
                <div class="data-value">{{ rating.entryExitCount }}</div>
                <div class="data-label">出入境次数</div>
              </div>
            </div>
          </el-col>

          <el-col :span="6">
            <div class="data-card">
              <div class="data-icon">
                <i class="el-icon-office-building"></i>
              </div>
              <div class="data-content">
                <div class="data-value">{{ rating.companyCount }}</div>
                <div class="data-label">关联企业数量</div>
              </div>
            </div>
          </el-col>

          <el-col :span="6">
            <div class="data-card">
              <div class="data-icon">
                <i class="el-icon-truck"></i>
              </div>
              <div class="data-content">
                <div class="data-value">{{ rating.vehicleCount }}</div>
                <div class="data-label">拥有车辆数量</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </template>

    <!-- 加载状态 -->
    <div v-else-if="loading" class="loading-container">
      <el-skeleton :rows="6" animated />
    </div>

    <!-- 空状态 -->
    <div v-else class="no-data">
      <el-alert
        title="未获取到人员数据"
        type="warning"
        description="请检查人员ID是否正确"
        show-icon
      />
    </div>
  </div>
</template>

<script>
import RadarChart from "@/components/RadarChart";
import { getPersonRating } from "@/api/person";

export default {
  components: { RadarChart },
  props: {
    personId: {
      type: Number,
      required: true,
    },
  },
  data() {
    return {
      rating: null,
      loading: false,
    };
  },
  computed: {
    riskLevelClass() {
      if (!this.rating) return {};
      return {
        "high-risk": this.rating.riskLevel === "高危关注",
        "medium-risk": this.rating.riskLevel === "中度关注",
        "low-risk":
          this.rating.riskLevel.includes("关注") &&
          !["高危关注", "中度关注"].includes(this.rating.riskLevel),
        normal: this.rating.riskLevel === "正常人员",
      };
    },
    tagsArray() {
      return this.rating?.personTags?.split(",") || [];
    },
    dimensionScores() {
      if (!this.rating) return [];
      return [
        this.rating.identityScore,
        this.rating.behaviorScore,
        this.rating.socialScore,
        this.rating.trajectoryScore,
        this.rating.economicScore,
      ];
    },
    dimensionLabels() {
      return ["身份可信度", "行为风险", "社会关系", "时空轨迹", "经济状况"];
    },
    scoreCircleStyle() {
      if (!this.rating) return {};

      const score = Math.round(this.rating.totalScore);
      let color = "#67C23A";

      if (this.rating.riskLevel === "高危关注") {
        color = "#F56C6C";
      } else if (this.rating.riskLevel === "中度关注") {
        color = "#E6A23C";
      } else if (this.rating.riskLevel === "一般关注") {
        color = "#909399";
      }

      return {
        background: `conic-gradient(${color} 0% ${score}%, #eee ${score}% 100%)`,
        color: color,
      };
    },
  },
  watch: {
    personId: {
      immediate: true,
      handler(newVal) {
        if (newVal) {
          this.loadPersonRating();
        } else {
          this.rating = null;
        }
      },
    },
  },
  methods: {
    async loadPersonRating() {
      this.loading = true;
      try {
        const response = await getPersonRating(this.personId);
        this.rating = response;
        console.log(this.rating);

        // ✅ 数据加载完后，等待下一帧再触发雷达图 resize
        this.$nextTick(() => {
          window.dispatchEvent(new Event("resize"));
        });
      } catch (error) {
        console.error("获取人员画像失败", error);
        this.$message.error("获取人员画像失败: " + error.message);
      } finally {
        this.loading = false;
      }
    },
    tagType(tag) {
      if (tag.includes("频繁")) return "danger";
      if (tag.includes("企业") || tag.includes("有车")) return "success";
      return "info";
    },
  },
};
</script>

<style scoped>
.person-rating {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.risk-level {
  padding: 6px 12px;
  border-radius: 4px;
  font-weight: bold;
  font-size: 16px;
}

.high-risk {
  background-color: #fef0f0;
  color: #f56c6c;
}

.medium-risk {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.low-risk {
  background-color: #f4f4f5;
  color: #909399;
}

.normal {
  background-color: #f0f9eb;
  color: #67c23a;
}

.rating-summary {
  display: flex;
  margin-bottom: 30px;
}

.total-score {
  flex: 0 0 200px;
  text-align: center;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: bold;
  margin: 10px auto;
  position: relative;
}

.score-circle::before {
  content: "";
  position: absolute;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background-color: white;
}

.score-value {
  position: relative;
  z-index: 1;
}

.tags {
  flex: 1;
  padding-left: 30px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  margin-top: 10px;
}

.tag-item {
  margin-right: 10px;
  margin-bottom: 10px;
  font-size: 14px;
}

.dimension-chart {
  margin-bottom: 30px;
}

/* ✅ 为雷达图容器增加固定高度，防止溢出 */
.radar-container {
  width: 100%;
  height: 340px;
  margin-top: 10px;
}

.detail-metrics {
  margin-bottom: 30px;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 15px;
}

.metric-card {
  padding: 15px;
  border-radius: 8px;
  background-color: #f5f7fa;
  text-align: center;
}

.metric-title {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.metric-description {
  font-size: 12px;
  color: #909399;
}

.data-metrics {
  margin-top: 30px;
}

.data-card {
  display: flex;
  align-items: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.data-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.data-icon i {
  font-size: 24px;
  color: white;
}

.data-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.data-label {
  font-size: 14px;
  color: #909399;
}

/* 加载状态 */
.loading-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* 空状态 */
.no-data {
  padding: 40px;
  text-align: center;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
</style>
