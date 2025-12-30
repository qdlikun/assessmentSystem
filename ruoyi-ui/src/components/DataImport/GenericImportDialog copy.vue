<template>
  <div class="generic-import-dialog">
    <!-- 案件信息 -->
    <el-descriptions :column="2" border>
      <el-descriptions-item label="案件ID">{{ caseId }}</el-descriptions-item>
      <el-descriptions-item label="案件编号">{{
        caseInfo.caseNumber
      }}</el-descriptions-item>
    </el-descriptions>

    <!-- 数据类型选择 -->
    <div class="data-type-select">
      <h3>选择数据类型</h3>
      <el-radio-group v-model="selectedDataType">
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
    <div class="platform-select" v-if="selectedDataType === 'fund'">
      <h3>选择平台</h3>
      <el-radio-group v-model="selectedPlatform">
        <el-radio-button
          v-for="platform in platforms"
          :key="platform.value"
          :label="platform.value"
        >
          {{ platform.label }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <!-- 文件上传 -->
    <div class="file-upload">
      <h3>上传数据文件</h3>
      <el-upload
        class="upload-area"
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
      <el-button @click="$emit('close')">取消</el-button>
      <el-button
        type="primary"
        :disabled="!selectedFile"
        :loading="importing"
        @click="handleImport"
      >
        {{ importing ? "导入中..." : "开始导入" }}
      </el-button>
    </div>
  </div>
</template>

<script>
import { importData } from "@/api/system/import";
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
        { value: "fund", label: "资金流水" },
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
        case "fund":
          return this.selectedPlatform === "WECHAT"
            ? ".txt"
            : ".csv,.xlsx,.xls";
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
        case "fund":
          return this.selectedPlatform === "WECHAT" ? "TXT" : "Excel/CSV";
        case "person":
          return "Excel/CSV";
        case "document":
          return "PDF, Word, Excel, Text";
        default:
          return "";
      }
    },
  },
  created() {
    this.loadCaseInfo();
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

      this.importing = true;

      const formData = new FormData();
      formData.append("file", this.selectedFile);
      formData.append("caseId", this.caseId);
      formData.append("dataType", this.selectedDataType);

      // 资金类型需要平台参数
      if (this.selectedDataType === "fund") {
        formData.append("platform", this.selectedPlatform);
      }

      importData(formData)
        .then((response) => {
          if (response.code === 200) {
            const result = {
              ...response.data,
              dataType: this.selectedDataType,
            };
            this.$emit("success", result);
          } else {
            this.$message.error(response.msg);
          }
        })
        .catch((error) => {
          this.$message.error(`导入失败: ${error.message || "未知错误"}`);
        })
        .finally(() => {
          this.importing = false;
        });
    },
  },
};
</script>

<style scoped>
.generic-import-dialog {
  padding: 10px 20px;
}

.data-type-select,
.platform-select,
.file-upload {
  margin: 20px 0;
}

h3 {
  margin-bottom: 10px;
  color: #606266;
}

.upload-area {
  margin: 10px 0;
}

.file-info {
  margin-top: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
}

.file-info span {
  flex: 1;
  padding: 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.action-buttons {
  margin-top: 30px;
  text-align: right;
}
</style>
