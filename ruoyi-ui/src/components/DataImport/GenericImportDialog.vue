<template>
  <div class="generic-import-dialog compact-layout">
    <!-- 案件信息 -->
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="案件ID">{{ caseId }}</el-descriptions-item>
      <el-descriptions-item label="案件编号">{{
        caseInfo.caseNumber
      }}</el-descriptions-item>
    </el-descriptions>

    <!-- 类型和平台选择区域 -->
    <div class="selection-container">
      <div class="selection-row">
        <!-- 数据类型选择 -->
        <div>
          <h3 class="section-title">选择数据类型</h3>
          <el-radio-group v-model="selectedDataType" size="small">
            <el-radio-button
              v-for="type in dataTypes"
              :key="type.value"
              :label="type.value"
            >
              {{ type.label }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- 平台选择（仅资金类型） -->
        <div
          v-if="
            selectedDataType === 'flow' ||
            selectedDataType === 'account' ||
            selectedDataType === 'login_log'
          "
        >
          <h3 class="section-title">选择平台</h3>
          <el-radio-group v-model="selectedPlatform" size="small">
            <el-radio-button
              v-for="platform in platforms"
              :key="platform.value"
              :label="platform.value"
            >
              {{ platform.label }}
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </div>

    <!-- 文件上传 -->
    <div class="file-upload">
      <h3 class="section-title">上传数据文件</h3>
      <el-upload
        class="upload-area"
        :action="dummyAction"
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :show-file-list="false"
        :accept="fileAccept"
        :limit-size="1024 * 1024 * 100"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将{{ dataTypeLabel }}数据文件拖到此处，或<em>点击选择</em>
        </div>
        <div class="el-upload__tip" slot="tip">
          支持{{ fileTypes }}格式，文件大小不超过100MB
        </div>
      </el-upload>

      <div v-if="selectedFile" class="file-info">
        <span>{{ selectedFile.name }}</span>
        <el-button
          type="danger"
          icon="el-icon-delete"
          circle
          size="mini"
          @click="removeFile"
        ></el-button>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button size="small" @click="$emit('close')">取消</el-button>
      <el-button
        type="primary"
        size="small"
        :disabled="!selectedFile"
        :loading="importing"
        @click="handleImport"
      >
        {{ importing ? "导入中..." : "开始导入" }}
      </el-button>
    </div>

    <!-- 进度对话框 -->
    <el-dialog
      :visible.sync="progressVisible"
      title="导入进度"
      width="40%"
      :modal="false"
      :close-on-click-modal="progressCompleted || progressFailed"
      :close-on-press-escape="progressCompleted || progressFailed"
      :show-close="false"
    >
      <el-progress
        :percentage="progressPercent"
        :status="progressStatus"
        text-inside
        :stroke-width="20"
      ></el-progress>
      <div class="progress-message">{{ progressMessage }}</div>

      <div class="progress-stats">
        已处理: {{ processedRecords }} 条, 导入: {{ insertedRecords }} 条
      </div>
      <div v-if="progressError" class="error-message">{{ progressError }}</div>

      <div slot="footer" class="dialog-footer">
        <el-button
          v-if="progressCompleted || progressFailed"
          type="primary"
          size="small"
          @click="closeProgressDialog"
          >确 定</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  importDataAsync,
  importPersonArchive,
  getImportProgress,
  getPersonImportProgress,
} from "@/api/system/import";
import { getCase } from "@/api/system/case";

export default {
  name: "GenericImportDialog",
  props: {
    caseId: {
      type: [String, Number],
      required: true,
    },
  },
  data() {
    return {
      caseInfo: {},
      selectedDataType: "fund", // 默认选择资金类型
      selectedPlatform: "ALIPAY", // 默认选择支付宝
      dataTypes: [
        { value: "flow", label: "资金流水" },
        { value: "account", label: "资金账户" }, // 新增账户信息
        { value: "login_log", label: "IP登录日志" }, // IP登录日志
        { value: "person", label: "人员信息" },
        { value: "document", label: "案件文档" },
      ],
      platforms: [
        { value: "ALIPAY", label: "支付宝" },
        { value: "WECHAT", label: "微信支付" },
        { value: "BANK", label: "银行流水" },
      ],
      selectedFile: null,
      importing: false,
      progressVisible: false,
      progressPercent: 0,
      progressMessage: "准备导入...",
      progressError: null,
      progressTimer: null,
      sessionId: null,
      progressCompleted: false,
      progressFailed: false,
      processedRecords: 0,
      insertedRecords: 0,
      dummyAction: "/api/dummy-upload", // 添加虚拟上传地址
    };
  },
  computed: {
    dataTypeLabel() {
      const type = this.dataTypes.find(
        (t) => t.value === this.selectedDataType
      );
      return type ? type.label : "";
    },
    fileAccept() {
      switch (this.selectedDataType) {
        case "flow":
          return this.selectedPlatform === "WECHAT"
            ? ".txt"
            : ".csv,.xlsx,.xls";
        case "account": // 账户信息支持的文件格式
          return ".csv,.xlsx,.xls";
        case "person":
          return ".xlsx,.xls,.csv";
        case "document":
          return ".pdf,.doc,.docx,.xls,.xlsx,.txt";
        default:
          return "";
      }
    },
    fileTypes() {
      switch (this.selectedDataType) {
        case "flow":
          return this.selectedPlatform === "WECHAT" ? "TXT" : "Excel/CSV";
        case "account": // 账户信息支持的文件类型描述
          return "Excel/CSV";
        case "person":
          return "Excel";
        case "document":
          return "PDF, Word, Excel, Text";
        default:
          return "";
      }
    },
    progressStatus() {
      if (this.progressFailed) return "exception";
      if (this.progressCompleted) return "success";
      return null;
    },
  },
  created() {
    this.loadCaseInfo();
  },
  beforeDestroy() {
    // 组件销毁前清除定时器
    if (this.progressTimer) {
      clearInterval(this.progressTimer);
      this.progressTimer = null;
    }
  },
  methods: {
    // 加载案件信息
    loadCaseInfo() {
      getCase(this.caseId).then((response) => {
        this.caseInfo = response.data;
      });
    },

    // 处理文件选择
    handleFileChange(file) {
      this.selectedFile = file.raw;
    },

    // 移除文件
    removeFile() {
      this.selectedFile = null;
    },

    // 处理导入
    handleImport() {
      if (!this.selectedFile) {
        this.$message.warning("请先选择文件");
        return;
      }

      // 生成唯一会话ID
      this.sessionId =
        Date.now() + "-" + Math.random().toString(36).substr(2, 9);

      const formData = new FormData();
      formData.append("file", this.selectedFile);
      formData.append("caseId", this.caseId);
      formData.append("platform", this.selectedPlatform);
      formData.append("sessionId", this.sessionId);
      formData.append("importType", this.selectedDataType); // 添加导入类型参数

      this.importing = true;

      try {
        // 根据数据类型选择不同的API
        if (this.selectedDataType === "person") {
          // 重置进度状态
          this.resetProgress();

          // 显示进度对话框
          this.progressVisible = true;
          // 调用人员档案专用API
          importPersonArchive(formData)
            .then(() => {
              // 开始轮询进度
              this.startProgressPolling(1);
              //this.importing = false;
            })
            .catch((error) => {
              this.progressFailed = true;
              this.progressError = `导入启动失败: ${
                error.message || "未知错误"
              }`;
              this.importing = false;
            });
        } else {
          // 重置进度状态
          this.resetProgress();

          // 显示进度对话框
          this.progressVisible = true;
          // 调用通用导入API
          importDataAsync(formData)
            .then(() => {
              // 开始轮询进度
              this.startProgressPolling(1);
            })
            .catch((error) => {
              this.progressFailed = true;
              this.progressError = `导入启动失败: ${
                error.message || "未知错误"
              }`;
              this.importing = false;
            });
        }
      } catch (error) {
        this.progressFailed = true;
        this.progressError = `导入启动失败: ${error.message || "未知错误"}`;
        this.importing = false;
      }
    },

    // 重置进度状态
    resetProgress() {
      this.progressPercent = 0;
      this.progressMessage = "准备导入...";
      this.progressError = null;
      this.progressCompleted = false;
      this.progressFailed = false;
      this.processedRecords = 0;
      this.insertedRecords = 0;
    },

    // 开始轮询进度
    startProgressPolling(type) {
      // 先清除已有定时器
      if (this.progressTimer) {
        clearInterval(this.progressTimer);
        this.progressTimer = null;
      }

      // 设置定时器，每秒获取一次进度
      this.progressTimer = setInterval(() => {
        this.fetchProgress(type);
      }, 1000);
    },

    // 获取进度信息
    fetchProgress(type) {
      if (type == 1) {
        getImportProgress(this.sessionId)
          .then((response) => {
            const progress = response.data;
            if (progress) {
              this.progressPercent = progress.percent;
              this.progressMessage = progress.message;
              this.processedRecords = progress.processedRecords || 0;
              this.insertedRecords = progress.insertedRecords || 0;

              if (progress.error) {
                this.progressError = progress.error;
              }

              if (progress.completed) {
                clearInterval(this.progressTimer);
                this.progressTimer = null;
                this.progressCompleted = true;
                this.importing = false;

                // 确保完成时显示正确的记录数
                if (progress.processedRecords !== undefined) {
                  this.processedRecords = progress.processedRecords;
                }
                if (progress.insertedRecords !== undefined) {
                  this.insertedRecords = progress.insertedRecords;
                }
              }

              if (progress.failed) {
                clearInterval(this.progressTimer);
                this.progressTimer = null;
                this.progressFailed = true;
                this.importing = false;
              }
            }
          })
          .catch((error) => {
            console.error("获取进度失败", error);
            this.progressError = `获取进度失败: ${error.message || "未知错误"}`;
          });
      } else {
        //getPersonImportProgress
        getPersonImportProgress(this.sessionId)
          .then((response) => {
            const progress = response.data;
            if (progress) {
              this.progressPercent = progress.percent;
              this.progressMessage = progress.message;
              this.processedRecords = progress.processedRecords || 0;
              this.insertedRecords = progress.insertedRecords || 0;

              if (progress.error) {
                this.progressError = progress.error;
              }

              if (progress.completed) {
                clearInterval(this.progressTimer);
                this.progressTimer = null;
                this.progressCompleted = true;
                this.importing = false;

                // 确保完成时显示正确的记录数
                if (progress.processedRecords !== undefined) {
                  this.processedRecords = progress.processedRecords;
                }
                if (progress.insertedRecords !== undefined) {
                  this.insertedRecords = progress.insertedRecords;
                }
              }

              if (progress.failed) {
                clearInterval(this.progressTimer);
                this.progressTimer = null;
                this.progressFailed = true;
                this.importing = false;
              }
            }
          })
          .catch((error) => {
            console.error("获取进度失败", error);
            this.progressError = `获取进度失败: ${error.message || "未知错误"}`;
          });
      }
    },

    // 关闭进度对话框
    closeProgressDialog() {
      this.progressVisible = false;
      this.removeFile();
      if (this.progressCompleted) {
        this.$emit("close");
      }
    },
  },
};
</script>

<style scoped>
/* 添加以下样式修复遮罩层问题 */
.el-dialog__wrapper {
  z-index: 9999 !important;
}

.generic-import-dialog {
  padding: 10px 20px;
}

/* 紧凑布局 */
.compact-layout {
  font-size: 13px; /* 减小整体字体大小 */
}

/* 选择区域容器 */
.selection-container {
  margin: 15px 0;
}

/* 选择区域行布局 */
.selection-row {
  display: flex;
  gap: 15px; /* 间距 */
  flex-wrap: nowrap; /* 确保不换行 */
}

/* 选择组样式 */
.selection-group {
  flex: 1;
  min-width: 200px;
  background: #f8f9fa;
  border-radius: 4px;
  padding: 10px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

/* 紧凑单选按钮组 */
.compact-radio-group {
  display: flex;
  flex-wrap: nowrap; /* 确保按钮不换行 */
  gap: 0; /* 移除按钮间距 */
}

.compact-radio-group .el-radio-button {
  flex: 1;
  min-width: 80px;
  margin-right: -1px; /* 移除按钮间的间隙 */
}

.compact-radio-group .el-radio-button:first-child {
  border-top-left-radius: 3px;
  border-bottom-left-radius: 3px;
}

.compact-radio-group .el-radio-button:last-child {
  border-top-right-radius: 3px;
  border-bottom-right-radius: 3px;
}

.compact-radio-group .el-radio-button :deep(.el-radio-button__inner) {
  padding: 8px 5px;
  font-size: 12px;
  border-radius: 0; /* 移除圆角 */
  border: 1px solid #dcdfe6;
  border-right: none; /* 移除右边框 */
}

.compact-radio-group
  .el-radio-button:last-child
  :deep(.el-radio-button__inner) {
  border-right: 1px solid #dcdfe6; /* 最后一个按钮添加右边框 */
}

.compact-radio-group .el-radio-button.is-active :deep(.el-radio-button__inner) {
  border-color: #409eff;
}

/* 标题样式 */
.section-title {
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
  font-weight: normal;
}

/* 文件上传区域 */
.file-upload {
  margin: 15px 0;
}

.upload-area {
  margin: 8px 0;
}

.el-upload__tip {
  font-size: 12px;
  margin-top: 5px;
}

.file-info {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
  font-size: 12px;
}

.file-info span {
  flex: 1;
  padding: 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 操作按钮 */
.action-buttons {
  margin-top: 20px;
  text-align: right;
}

/* 进度对话框样式 */
.progress-message {
  margin-top: 10px;
  text-align: center;
  font-size: 12px;
  color: #606266;
}

.progress-stats {
  margin-top: 8px;
  text-align: center;
  font-size: 12px;
  color: #606266;
}

.error-message {
  margin-top: 10px;
  padding: 8px;
  background-color: #fef0f0;
  color: #f56c6c;
  border-radius: 4px;
  text-align: center;
  font-size: 12px;
}
</style>
