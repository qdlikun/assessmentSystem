<template>
  <div class="app-container">
    <el-card class="box-card">
      <!-- 返回按钮 -->
      <el-page-header @back="goBack" content="案件详情"></el-page-header>

      <!-- 基本信息 -->
      <el-descriptions
        class="margin-top"
        title="案件基本信息"
        :column="2"
        border
      >
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-document"></i>
            案件编号
          </template>
          {{ caseInfo.caseNumber }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-s-flag"></i>
            案件状态
          </template>
          <el-tag :type="caseInfo.caseStatus === '0' ? 'warning' : 'success'">
            {{ caseInfo.caseStatus === "0" ? "进行中" : "已结案" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-s-management"></i>
            案件类型
          </template>
          {{ caseInfo.caseType }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-user"></i>
            委托人
          </template>
          {{ caseInfo.clientName }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-user-solid"></i>
            对方当事人
          </template>
          {{ caseInfo.opponentName }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-date"></i>
            立案日期
          </template>
          {{ parseTime(caseInfo.filingDate) }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template slot="label">
            <i class="el-icon-date"></i>
            结案日期
          </template>
          {{ parseTime(caseInfo.closingDate) || "未结案" }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 案情描述 -->
      <div class="case-section">
        <h3><i class="el-icon-document"></i> 案情描述</h3>
        <div class="case-description">
          {{ caseInfo.caseDescription || "暂无描述" }}
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="primary" icon="el-icon-edit" @click="handleEdit"
          >编辑案件</el-button
        >
        <el-button type="danger" icon="el-icon-delete" @click="handleDelete"
          >删除案件</el-button
        >
        <el-button icon="el-icon-printer" @click="handlePrint"
          >打印案件</el-button
        >
      </div>
    </el-card>
  </div>
</template>

<script>
import { getCase, deleteCase } from "@/api/system/case";

export default {
  name: "CaseDetail",
  data() {
    return {
      caseId: null,
      caseInfo: {},
    };
  },
  created() {
    this.caseId = this.$route.params.caseId;
    this.getCaseInfo();
  },
  methods: {
    // 获取案件详情
    getCaseInfo() {
      getCase(this.caseId)
        .then((response) => {
          this.caseInfo = response.data;
        })
        .catch((error) => {
          console.error("获取案件详情失败:", error);
        });
    },

    // 返回列表页
    goBack() {
      this.$router.push("/case/list");
    },

    // 编辑案件
    handleEdit() {
      this.$router.push(`/system/case/edit/${this.caseId}`);
    },

    // 删除案件
    handleDelete() {
      this.$confirm("确定要删除该案件吗?", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          deleteCase(this.caseId).then(() => {
            this.$message.success("案件删除成功");
            this.goBack();
          });
        })
        .catch(() => {});
    },

    // 打印案件（示例）
    handlePrint() {
      this.$message.info("打印功能待实现");
    },
  },
};
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.box-card {
  margin-bottom: 20px;
}

.case-section {
  margin-top: 30px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.case-description {
  padding: 15px;
  line-height: 1.6;
  background-color: #f8f9fa;
  border-radius: 4px;
  min-height: 100px;
}

.action-buttons {
  margin-top: 30px;
  text-align: center;
}

.margin-top {
  margin-top: 30px;
}
</style>
