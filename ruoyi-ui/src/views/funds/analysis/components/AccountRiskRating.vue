<template>
  <div class="account-risk-rating-container">
    <!-- 筛选器容器 - 将账户选择器和时间选择器放在同一行 -->
    <div class="filter-container">
      <!-- 账户选择器 -->
      <div class="account-selector">
        <el-select 
          v-model="currentAccount" 
          placeholder="选择账户"
          size="medium"
          @change="loadAccountRisk"
        >
          <el-option
            v-for="account in accounts"
            :key="account.name"
            :label="account.name"
            :value="account.name"
          >
            <span style="float: left">{{ account.name }}</span>
          </el-option>
        </el-select>
      </div>
      
      <!-- 时间范围选择器 -->
      <div class="date-range-selector">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
          @change="handleDateChange"
          :clearable="true"
        />
      </div>
    </div>
    
    <!-- 空状态提示 -->
    <div v-if="!currentAccount" class="empty-tip">
      <el-empty description="请从上方选择一个账户查看风险评级" />
    </div>
    
    <!-- 加载状态 -->
    <div v-else-if="loading" class="loading-state">
      <i class="el-icon-loading"></i>
      <span>加载中...</span>
    </div>
    
    <!-- 分析报告 -->
    <div v-else-if="analysisData">
      <!-- 账户头部信息 -->
      <div class="account-header">
        <div class="account-title">
          <span class="account-number">{{ currentAccount }}</span>
          <el-tag v-if="analysisData.accountType" :type="getAccountTypeTag(analysisData.accountType)" size="medium">
            {{ analysisData.accountType || '未知类型' }}
          </el-tag>
        </div>
        <div class="risk-summary">
          <div class="risk-score">
            <div class="score-value">
              {{ analysisData.accountRiskScore ? analysisData.accountRiskScore.toFixed(1) : '0.0' }}
            </div>
            <div class="score-label">风险评分</div>
          </div>
          <div class="risk-level">
            <el-tag :type="getRiskLevelTag(analysisData.accountRiskLevel)" size="medium">
              {{ analysisData.accountRiskLevel || '未知风险' }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <!-- 时间范围信息 -->
      <div class="time-range-info">
        <el-tag type="info" size="small">
          分析时间范围: {{ formatDate(analysisData.startTime) }} 至 {{ formatDate(analysisData.endTime) }}
        </el-tag>
        <el-tag type="info" size="small">
          案件ID: {{ analysisData.caseId || '所有案件' }}
        </el-tag>
      </div>
      
      <!-- 风险维度分析 -->
      <div class="risk-details">
        <div class="section-title">风险维度分析</div>
        
        <!-- 雷达图 -->
        <div class="radar-chart-container">
          <radar-chart 
            :scores="radarChartScores"
            :labels="radarChartLabels"
          />
        </div>
        
        <!-- 完整的三列特征分析表 -->
        <div class="feature-analysis-table">
          <el-table 
            :data="analysisData.accountFeatureAnalyses" 
            stripe
            size="medium"
            class="feature-table"
          >
            <el-table-column label="风险特征" width="180" fixed>
              <template #default="{ row }">
                <div class="feature-name-cell">
                  <div class="feature-name">{{ row.featureName }}</div>
                  <div class="feature-desc">{{ row.featureDesc }}</div>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column label="特征值" width="120" align="center">
              <template #default="{ row }">
                <div class="feature-value-cell">
                  <span class="value">{{ formatFeatureValue(row.featureValue) }}</span>
                  <span class="unit">{{ row.valueUnit }}</span>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column label="比例/占比" width="120" align="center">
              <template #default="{ row }">
                <div class="feature-ratio-cell">
                  <span class="ratio">{{ formatRatio(row.featureRatio) }}</span>
                  <span class="unit">%</span>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column label="评分" width="100" align="center">
              <template #default="{ row }">
                <div class="feature-score-cell">
                  <el-progress 
                    :percentage="row.featureScore" 
                    :status="getFeatureScoreStatus(row.featureScore)"
                    :stroke-width="8"
                    :show-text="false"
                  />
                  <span class="score-text">{{ row.featureScore ? row.featureScore.toFixed(0) : '0' }}</span>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column label="权重" width="80" align="center">
              <template #default="{ row }">
                <span class="weight-value">{{ (row.weight * 100).toFixed(0) }}%</span>
              </template>
            </el-table-column>
            
            <el-table-column label="风险指示" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getRiskIndicatorTag(row.riskIndicator)" size="small">
                  {{ row.riskIndicator || '未知' }}
                </el-tag>
              </template>
            </el-table-column>
            
            <el-table-column label="分析评语">
              <template #default="{ row }">
                <div class="comment-cell">
                  {{ row.comment || '无评语' }}
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      
      <!-- 关键风险指标卡片 -->
      <div class="risk-summary-cards">
        <div class="section-title">关键风险指标汇总</div>
        <div class="cards-container">
          <div class="summary-card" v-for="(feature, index) in keyFeatures" :key="index">
            <div class="card-header">
              <span class="feature-name">{{ feature.name }}</span>
              <el-tag :type="getRiskIndicatorTag(feature.riskIndicator)" size="mini">
                {{ feature.riskIndicator || '未知' }}
              </el-tag>
            </div>
            <div class="card-content">
              <div class="value-display">
                <span class="main-value">{{ feature.value }}</span>
                <span class="value-unit">{{ feature.unit }}</span>
              </div>
              <div class="ratio-display">
                <span class="ratio-label">占比:</span>
                <span class="ratio-value">{{ feature.ratio }}%</span>
              </div>
              <div class="score-display">
                <el-progress 
                  :percentage="feature.score" 
                  :status="getFeatureScoreStatus(feature.score)"
                  :stroke-width="6"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 风险分析报告 -->
      <div class="risk-report">
        <div class="section-title">风险分析报告</div>
        <div class="report-content">
          <div class="report-section">
            <h4>总体风险评估</h4>
            <p>账户 <strong>{{ currentAccount }}</strong> 的风险评分为 
              <strong>{{ analysisData.accountRiskScore ? analysisData.accountRiskScore.toFixed(1) : '0.0' }}</strong>，风险等级为 
              <strong :style="{color: getRiskLevelColor(analysisData.accountRiskLevel)}">
                {{ analysisData.accountRiskLevel || '未知' }}
              </strong>。
            </p>
          </div>
          
          <div class="report-section">
            <h4>主要风险特征</h4>
            <ul>
              <li v-for="(feature, index) in topRiskFeatures" :key="index">
                <strong>{{ feature.featureName }}</strong>: 
                特征值 {{ formatFeatureValue(feature.featureValue) }}{{ feature.valueUnit }}，
                占比 {{ formatRatio(feature.featureRatio) }}%，
                评分 {{ feature.featureScore }}分（{{ feature.riskIndicator }}风险）
              </li>
            </ul>
          </div>
          
          <div class="report-section">
            <h4>风险权重分布</h4>
            <div class="weight-distribution">
              <div v-for="(feature, index) in analysisData.accountFeatureAnalyses" 
                   :key="feature.featureName"
                   class="weight-item">
                <div class="weight-header">
                  <span class="feature-name">{{ feature.featureName }}</span>
                  <div class="weight-value">{{ (feature.weight * 100).toFixed(1) }}%</div>
                </div>
                
                <div class="progress-container">
                  <div class="progress-custom">
                    <div 
                      class="custom-progress-fill" 
                      :style="{width: `${feature.weight * 100}%`, backgroundColor: getWeightColor(index)}">
                    </div>
                  </div>
                  <span class="custom-percentage">{{ (feature.weight * 100).toFixed(1) }}%</span>
                </div>
              </div>
            </div>
          </div>
          
          <div class="report-section">
            <h4>风险研判结论</h4>
            <div class="conclusion">
              <p v-if="analysisData.accountRiskLevel === '极高风险'">
                该账户存在<strong>极高风险</strong>，高度疑似参与非法资金转移活动。建议立即采取以下措施：
                <ol>
                  <li>立即冻结账户，防止资金进一步转移</li>
                  <li>深入调查账户持有人社会关系</li>
                  <li>追踪近7天所有交易对手资金流向</li>
                  <li>申请通讯监控许可，调取相关通讯记录</li>
                </ol>
              </p>
              <p v-else-if="analysisData.accountRiskLevel === '高风险'">
                该账户存在<strong>高风险</strong>，具备明显的跑分账户特征。建议采取以下措施：
                <ol>
                  <li>纳入重点监控名单，持续观察账户活动</li>
                  <li>调取近3个月完整流水记录</li>
                  <li>构建资金交易网络图谱</li>
                  <li>重点关注夜间交易活动</li>
                </ol>
              </p>
              <p v-else>
                该账户风险等级为<strong>{{ analysisData.accountRiskLevel || '未知' }}</strong>，未发现明显异常。建议保持常规监控，定期复查。
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 数据为空状态 -->
    <div v-else class="empty-data">
      <el-empty description="未找到该账户的风险评级数据" />
    </div>
  </div>
</template>

<script>
import RadarChart from '@/components/RadarChart.vue';
import { getAccountRiskDetail } from '@/api/system/accountRisk';

export default {
  name: 'AccountRiskRating',
  components: {
    RadarChart
  },
  props: {
    accounts: {
      type: Array,
      default: () => []
    },
    caseId: {
      type: Number,
      default: 0
    }
  },
  data() {
    return {
      currentAccount: '',
      analysisData: null,
      loading: false,
      dateRange: [], // [startDate, endDate]
      startTime: null,
      endTime: null
    };
  },
  created() {
    // 设置默认时间范围（最近5年）
    const endDate = new Date();
  const startDate = new Date();
  startDate.setMonth(endDate.getMonth() - 6); // 改为减去6个月
  
  this.dateRange = [startDate, endDate];
  this.startTime = startDate;
  this.endTime = endDate;
  },
  computed: {
    radarChartScores() {
      if (!this.analysisData || !this.analysisData.accountFeatureAnalyses) return [];
      return this.analysisData.accountFeatureAnalyses.map(f => f.featureScore);
    },
    
    radarChartLabels() {
      if (!this.analysisData || !this.analysisData.accountFeatureAnalyses) return [];
      return this.analysisData.accountFeatureAnalyses.map(f => f.featureName);
    },
    
    keyFeatures() {
      if (!this.analysisData) return [];
      return this.analysisData.accountFeatureAnalyses.map(feature => ({
        name: feature.featureName,
        value: this.formatFeatureValue(feature.featureValue),
        unit: feature.valueUnit,
        ratio: this.formatRatio(feature.featureRatio),
        score: feature.featureScore,
        riskIndicator: feature.riskIndicator
      }));
    },
    
    topRiskFeatures() {
      if (!this.analysisData) return [];
      return this.analysisData.accountFeatureAnalyses
        .filter(f => f.featureScore >= 80)
        .sort((a, b) => b.featureScore - a.featureScore);
    }
  },
  watch: {
    accounts: {
      immediate: true,
      handler(newVal) {
        if (newVal && newVal.length > 0) {
          this.currentAccount = newVal[0].accountNumber;
          this.loadAccountRisk();
        } else {
          this.currentAccount = '';
          this.analysisData = null;
        }
      }
    }
  },
  methods: {
    async loadAccountRisk() {
      if (!this.currentAccount) return;
      
      this.loading = true;
      this.analysisData = null;
      
      try {
        const params = {
          accountNumber: this.currentAccount,
          caseId: this.caseId
        };
        
        // 添加时间范围参数
        if (this.startTime && this.endTime) {
          params.startTime = this.formatDateForAPI(this.startTime);
          params.endTime = this.formatDateForAPI(this.endTime);
        }
        
        const response = await getAccountRiskDetail(params);
        this.analysisData = response;
      } catch (error) {
        console.error('获取账户风险详情失败', error);
        this.$message.error('获取账户风险详情失败');
      } finally {
        this.loading = false;
      }
    },
    
    handleDateChange(range) {
      if (range && range.length === 2) {
        this.startTime = range[0];
        this.endTime = range[1];
      } else {
        // 当清空时间范围时，重置时间变量
        this.startTime = null;
        this.endTime = null;
      }
      
      if (this.currentAccount) {
        this.loadAccountRisk();
      }
    },
    
    formatDate(date) {
      if (!date) return '';
      return new Date(date).toLocaleDateString();
    },
    
    formatDateForAPI(date) {
      if (!date) return '';
      
      // 格式化为 YYYY-MM-DDTHH:mm:ss
      const d = new Date(date);
      const pad = (num) => num.toString().padStart(2, '0');
      
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
    },
    
    getRiskStatus(score) {
      if (score >= 80) return 'exception';
      if (score >= 60) return 'warning';
      return 'success';
    },
    
    getRiskLevelTag(level) {
      switch(level) {
        case '极高风险': return 'danger';
        case '高风险': return 'warning';
        case '中风险': return 'primary';
        case '低风险': return 'success';
        default: return 'info';
      }
    },
    
    getAccountTypeTag(type) {
      switch(type) {
        case '卡农账户': return 'danger';
        case '中转账户': return 'warning';
        case '核心成员账户': return 'primary';
        default: return 'info';
      }
    },
    
    getFeatureScoreStatus(score) {
      if (score >= 80) return 'exception';
      if (score >= 60) return 'warning';
      return 'success';
    },
    
    getRiskIndicatorTag(indicator) {
      switch(indicator) {
        case '极高': return 'danger';
        case '高': return 'warning';
        case '中': return 'primary';
        case '低': return 'success';
        default: return 'info';
      }
    },
    
    getRiskLevelColor(level) {
      switch(level) {
        case '极高风险': return '#f56c6c';
        case '高风险': return '#e6a23c';
        case '中风险': return '#409eff';
        case '低风险': return '#67c23a';
        default: return '#909399';
      }
    },
    
    getWeightColor(index) {
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB', '#FF85C0'];
      return colors[index % colors.length];
    },
    
    formatFeatureValue(value) {
      if (value === null || value === undefined) return '0.00';
      if (value >= 1000000) {
        return (value / 10000).toFixed(1) + '万';
      } else if (value >= 10000) {
        return (value / 10000).toFixed(2) + '万';
      } else {
        return value.toFixed(1);
      }
    },
    
    formatRatio(ratio) {
      if (ratio === null || ratio === undefined) return '0.0';
      return ratio.toFixed(1);
    }
  }
};
</script>

<style scoped>
.account-risk-rating-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 新增：筛选器容器样式 */
.filter-container {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 10px;
}

.account-selector {
  flex: 0 0 300px; /* 固定宽度 */
}

.date-range-selector {
  flex: 1; /* 占据剩余空间 */
  max-width: 400px;
}

.empty-tip {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-state {
  height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #606266;
}

.loading-state i {
  font-size: 40px;
  margin-bottom: 10px;
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.account-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.account-title {
  display: flex;
  align-items: center;
  
  .account-number {
    font-size: 20px;
    font-weight: bold;
    margin-right: 15px;
  }
}

.risk-summary {
  display: flex;
  align-items: center;
}

.risk-score {
  text-align: center;
  margin-right: 20px;
  
  .score-value {
    font-size: 36px;
    font-weight: bold;
    color: #f56c6c;
  }
  
  .score-label {
    font-size: 14px;
    color: #909399;
  }
}

.time-range-info {
  margin-top: 10px;
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #303133;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.radar-chart-container {
  position: relative;
  width: 100%;
  max-width: 800px;
  height: 500px;
  margin-bottom: 30px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 15px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  z-index: 1;
}

.feature-analysis-table {
  margin-top: 20px;
}

.risk-summary-cards {
  margin-top: 30px;
}

.cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  margin-top: 15px;
}

.summary-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.summary-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.feature-name {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.value-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
  
  .main-value {
    font-size: 24px;
    font-weight: bold;
    color: #409eff;
  }
  
  .value-unit {
    font-size: 12px;
    color: #909399;
  }
}

.ratio-display {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  
  .ratio-label {
    color: #909399;
  }
  
  .ratio-value {
    font-weight: 600;
    color: #e6a23c;
  }
}

.score-display {
  margin-top: 5px;
}

.risk-report {
  margin-top: 30px;
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
}

.report-content {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.report-section {
  background: #fff;
  border-radius: 6px;
  padding: 15px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  
  h4 {
    margin-bottom: 10px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
    color: #303133;
    font-size: 16px;
  }
  
  p,
  li {
    line-height: 1.6;
    color: #606266;
    font-size: 14px;
  }
  
  ol,
  ul {
    padding-left: 20px;
    margin-top: 8px;
  }
  
  li {
    margin-bottom: 6px;
  }
}

.weight-distribution {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.weight-item {
  background: white;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  border: 1px solid #eaeaea;
}

.weight-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.feature-name {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.weight-value {
  font-size: 16px;
  color: #409EFF;
  font-weight: bold;
}

.progress-container {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 12px 0;
}

.progress-custom {
  flex: 1;
  height: 16px;
  background: #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.custom-progress-fill {
  height: 100%;
  border-radius: 8px;
  transition: width 0.5s ease;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.custom-percentage {
  width: 60px;
  text-align: right;
  font-size: 14px;
  color: #409EFF;
  font-weight: bold;
}

.conclusion {
  background: #fff;
  border-left: 4px solid #f56c6c;
  padding: 10px 15px;
  border-radius: 4px;
  
  ol {
    margin-top: 10px;
  }
  
  li {
    margin-bottom: 8px;
  }
}

.empty-data {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>