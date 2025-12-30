<template>
  <div class="risk-report-container">
    <!-- 筛选器容器 - 添加固定样式 -->
    <div class="filter-container fixed-filter">
      <!-- 账户选择器 -->
      <div class="account-selector">
        <el-select
          v-model="selectedAccountId"
          placeholder="选择账户"
          size="medium"
          @change="handleAccountChange"
        >
          <el-option
            v-for="account in filteredAccounts"
            :key="account.id"
            :label="account.name || account.name"
            :value="account.id"
          >
            <span style="float: left">{{ account.name || account.name }}</span>
            <span style="float: right; color: #8492a6; font-size: 13px">
              {{ account.type === "user" ? "用户" : "账户" }}
            </span>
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
          :picker-options="pickerOptions"
        />
      </div>

      <!-- 生成报告按钮 -->
      <div class="action-buttons">
        <el-button
          type="primary"
          size="medium"
          @click="loadReport"
          :loading="loading"
          :disabled="!selectedAccountId"
        >
          生成报告
        </el-button>
        <el-button
          v-if="reportHtml"
          size="medium"
          @click="downloadPDF"
          :disabled="!reportHtml"
        >
          下载PDF
        </el-button>
      </div>
    </div>

    <!-- 内容区域容器 -->
    <div class="content-wrapper">
      <!-- 空状态提示 -->
      <div v-if="!selectedAccountId" class="empty-tip">
        <el-empty description="请从上方选择一个账户生成报告" />
      </div>

      <!-- 加载状态 -->
      <div v-else-if="loading" class="loading-state">
        <i class="el-icon-loading"></i>
        <span>报告生成中...</span>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-container">
        <el-alert :title="error" type="error" show-icon />
        <el-button @click="loadReport">重新生成</el-button>
      </div>

      <!-- 报告内容 -->
      <div v-else-if="reportHtml" class="report-content">
        <!-- 报告头部信息 -->
        <div class="report-header">
          <h2>账户风险分析报告</h2>
          <div class="report-meta">
            <el-tag type="info" size="small"
              >账户用户: {{ selectedUser }}</el-tag
            >
            <el-tag type="info" size="small"
              >账户: {{ currentAccountName }}</el-tag
            >
            <el-tag type="info" size="small"
              >时间范围: {{ formatDate(this.startTime) }} 至
              {{ formatDate(this.endTime) }}</el-tag
            >
            <el-tag type="info" size="small"
              >案件ID: {{ this.caseId || "所有案件" }}</el-tag
            >
          </div>
        </div>

        <!-- 报告主体内容 -->
        <div
          class="report-body"
          v-html="processedReportHtml"
          ref="reportContent"
        ></div>
      </div>
    </div>
  </div>
</template>

<script>
import { generateRiskReport } from "@/api/fund/analysis";
import html2pdf from "html2pdf.js";

export default {
  name: "RiskReport",
  props: {
    selectedUsers: {
      type: Array,
      default: () => [],
    },
    accounts: {
      type: Array,
      default: () => [],
    },
    caseId: {
      type: Number,
      required: true,
    },
  },
  data() {
    return {
      selectedAccountId: "",
      //selectedUser: "",
      dateRange: [],
      startTime: null,
      endTime: null,
      loading: false,
      error: null,
      reportData: null,
      reportHtml: "",
      processedReportHtml: "",
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
        shortcuts: [
          {
            text: "最近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
    };
  },
  computed: {
    filteredAccounts() {
      return this.accounts.filter((account) => account.type === "account");
    },
    selectedAccount() {
      return (
        this.filteredAccounts.find(
          (acc) => acc.id === this.selectedAccountId
        ) || {}
      );
    },
    currentAccountName() {
      return this.selectedAccount.name || this.selectedAccount.name || "";
    },
    selectedAccountNumber() {
      return this.selectedAccount.name || "";
    },
    selectedUser() {
      console.log("selected users:", this.selectedUsers);

      // 检查数组是否存在且不为空
      if (this.selectedUsers && this.selectedUsers.length > 0) {
        // 返回第一个用户的 name 属性
        return this.selectedUsers[0].name || "";
      }

      // 如果数组为空或不存在，返回空字符串
      return "";
    },
  },
  watch: {
    accounts: {
      immediate: true,
      handler(newVal) {
        if (newVal && newVal.length > 0) {
          const firstAccount = this.filteredAccounts[0];
          if (firstAccount) {
            this.selectedAccountId = firstAccount.id;
          }
        }
      },
    },
    selectedAccountId: {
      immediate: true,
      handler() {
        const end = new Date();
        const start = new Date();
        start.setMonth(end.getMonth() - 3);
        this.dateRange = [start, end];
        this.startTime = start;
        this.endTime = end;
      },
    },
  },
  methods: {
    handleAccountChange() {
      this.reportHtml = "";
      this.processedReportHtml = "";
    },
    handleDateChange(range) {
      if (range && range.length === 2) {
        this.startTime = range[0];
        this.endTime = range[1];
      } else {
        this.startTime = null;
        this.endTime = null;
      }
    },
    formatDate(date) {
      if (!date) return "";
      return new Date(date).toLocaleDateString();
    },
    formatDateForAPI(date) {
      if (!date) return null;
      const d = new Date(date);
      const pad = (num) => num.toString().padStart(2, "0");
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    },
    processReportHtml(html) {
      let processed = html
        .replace(/<!DOCTYPE html>/i, "")
        .replace(/<html[^>]*>/i, "")
        .replace(/<\/html>/i, "")
        .replace(/<head[^>]*>[\s\S]*<\/head>/i, "")
        .replace(/<body[^>]*>/i, "")
        .replace(/<\/body>/i, "");
      return processed;
    },
    async loadReport() {
      this.loading = true;
      this.error = null;

      try {
        const params = {
          accountNumber: this.selectedAccountNumber,
          caseId: this.caseId,
          startTime: this.formatDateForAPI(this.startTime),
          endTime: this.formatDateForAPI(this.endTime),
        };

        const response = await generateRiskReport(params);

        if (typeof response === "string") {
          this.reportHtml = response;
          this.processedReportHtml = this.processReportHtml(response);
          this.reportData = {};
        } else if (response.code === 200) {
          this.reportData = response.data;
          const htmlContent = response.data.htmlContent || response.data;
          this.reportHtml = htmlContent;
          this.processedReportHtml = this.processReportHtml(htmlContent);
        } else {
          throw new Error(response.msg || "生成报告失败");
        }

        this.error = null;
      } catch (error) {
        this.error = error.message || "报告生成失败";
        console.error("报告生成失败:", error);
      } finally {
        this.loading = false;
      }
    },
    async downloadPDF1() {
      if (!this.reportData) return;

      try {
        const params = {
          accountNumber: this.selectedAccountNumber,
          caseId: this.caseId,
          startTime: this.formatDateForAPI(this.startTime),
          endTime: this.formatDateForAPI(this.endTime),
          format: "pdf",
        };

        const response = await generateRiskReport(params);

        if (response.code === 200) {
          const blob = new Blob([response.data], { type: "application/pdf" });
          const url = window.URL.createObjectURL(blob);
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute(
            "download",
            `风险报告_${this.currentAccountName}.pdf`
          );
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);
        } else {
          throw new Error(response.msg || "生成PDF失败");
        }
      } catch (error) {
        this.$message.error(error.message || "下载PDF报告失败");
      }
    },
    // 下载PDF报告
    async downloadPDF() {
      try {
        this.$message.info("正在生成PDF，请稍候...");

        // 确保 DOM 已更新
        await this.$nextTick();

        // 获取报告内容元素
        const element = this.$refs.reportContent;

        if (!element) {
          throw new Error("无法找到报告内容元素");
        }

        // 设置 PDF 选项
        const opt = {
          margin: 10,
          filename: `风险报告_${this.selectedUser}_${
            this.currentAccountName
          }_${this.getCurrentDate()}.pdf`,
          image: {
            type: "jpeg",
            quality: 0.98,
          },
          html2canvas: {
            scale: 2,
            useCORS: true,
            allowTaint: true,
            backgroundColor: "#ffffff",
          },
          jsPDF: {
            unit: "mm",
            format: "a4",
            orientation: "portrait",
          },
        };

        // 使用 Promise 语法
        return new Promise((resolve, reject) => {
          html2pdf()
            .set(opt)
            .from(element)
            .save()
            .then(() => {
              this.$message.success("PDF报告下载成功");
              resolve();
            })
            .catch((error) => {
              console.error("PDF生成失败:", error);
              this.$message.error("PDF生成失败: " + error.message);
              reject(error);
            });
        });
      } catch (error) {
        console.error("PDF生成失败:", error);
        this.$message.error("PDF生成失败: " + error.message);
        throw error;
      }
    },

    // 获取当前日期
    getCurrentDate() {
      const now = new Date();
      return `${now.getFullYear()}${(now.getMonth() + 1)
        .toString()
        .padStart(2, "0")}${now.getDate().toString().padStart(2, "0")}`;
    },
    getRiskLevelTag(level) {
      switch (level) {
        case "极高风险":
          return "danger";
        case "高风险":
          return "warning";
        case "中风险":
          return "primary";
        case "低风险":
          return "success";
        default:
          return "info";
      }
    },
    // 刷新报告
    refreshReport() {
      console.log("清空风险报告内容");

      // 清空所有报告相关数据
      this.reportHtml = "";
      this.processedReportHtml = "";
      this.reportData = null;
      this.error = null;
      this.loading = false;
    },
  },
};
</script>

<style scoped>
.risk-report-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}

/* 固定筛选器样式 */
.fixed-filter {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: white;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

.filter-container {
  display: flex;
  gap: 15px;
  align-items: center;
}

.account-selector {
  flex: 1;
  max-width: 300px;
}

.date-range-selector {
  flex: 1;
  max-width: 350px;
}

.action-buttons {
  margin-left: auto;
}

/* 内容区域容器 */
.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 0 20px 20px 20px;
}

.empty-tip,
.loading-state,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 300px;
}

.loading-state i {
  font-size: 40px;
  margin-bottom: 10px;
  color: #409eff;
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

.error-container {
  text-align: center;
}

.report-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.report-header {
  margin-top: 10px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
}

.report-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.report-meta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.report-body {
  flex: 1;
  overflow-y: auto;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 100%;
  padding: 20px;
}

/* 确保报告内容样式正确 */
.report-body >>> .section-title {
  color: #409eff;
  border-bottom: 2px solid #409eff;
  padding-bottom: 10px;
  margin-bottom: 15px;
}

.report-body >>> .info-item {
  background: #f9f9f9;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 10px;
}

.report-body >>> .risk-dimension-table {
  width: 100%;
  border-collapse: collapse;
}

.report-body >>> .risk-dimension-table th,
.report-body >>> .risk-dimension-table td {
  border: 1px solid #ebeef5;
  padding: 10px;
}

.report-body >>> .risk-dimension-table th {
  background: #f5f7fa;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }

  .account-selector,
  .date-range-selector {
    max-width: 100%;
  }

  .action-buttons {
    margin-left: 0;
    display: flex;
    gap: 10px;
  }
}
</style>
