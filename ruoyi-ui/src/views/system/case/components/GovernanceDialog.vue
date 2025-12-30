<template>
  <el-dialog
    title="数据治理"
    :visible.sync="visible"
    width="500px"
    @close="handleClose"
  >
    <div class="governance-container">
      <el-alert
        title="请选择要执行的治理项目"
        type="info"
        show-icon
        class="mb-20"
      />

      <div class="case-info">
        <el-tag type="info">案件ID: {{ caseId }}</el-tag>
      </div>

      <div class="governance-options">
        <el-checkbox-group v-model="selectedOptions">
          <el-checkbox label="alipaySplit">支付宝用户信息拆分</el-checkbox>
          <el-checkbox label="completion">数据补全</el-checkbox>
          <el-checkbox label="standardization">数据规范</el-checkbox>
          <el-checkbox label="deduplication">数据去重</el-checkbox>
          <el-checkbox label="anomaly">异常处理</el-checkbox>
          <el-checkbox label="relationship">数据关联</el-checkbox>
        </el-checkbox-group>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="executeGovernance">开始治理</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { executeGovernance } from "@/api/governance";

export default {
  name: "GovernanceDialog",
  props: {
    visible: Boolean,
    caseId: [Number, String],
  },
  data() {
    return {
      selectedOptions: [
        "alipaySplit",
        "completion",
        "standardization",
        "deduplication",
      ],
    };
  },
  methods: {
    handleClose() {
      this.$emit("update:visible", false);
    },

    executeGovernance() {
      if (this.selectedOptions.length === 0) {
        this.$message.warning("请至少选择一个治理项目");
        return;
      }

      executeGovernance({
        caseId: this.caseId,
        options: this.selectedOptions,
      })
        .then((response) => {
          this.$message.success("治理完成");
          this.$emit("governance-completed");
          this.handleClose();
        })
        .catch((error) => {
          this.$message.error("治理失败: " + error.message);
        });
    },
  },
};
</script>

<style scoped>
.governance-container {
  padding: 10px;
}

.mb-20 {
  margin-bottom: 20px;
}

.case-info {
  margin-bottom: 20px;
}

.governance-options .el-checkbox {
  display: block;
  margin-bottom: 10px;
}
</style>
