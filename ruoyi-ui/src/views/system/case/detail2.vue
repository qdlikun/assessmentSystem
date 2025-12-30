<template>
  <div class="app-container">
    <el-card class="box-card">
      <!-- 面包屑导航 -->
      <el-breadcrumb separator-class="el-icon-arrow-right" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/system/case/list' }"
          >案件管理</el-breadcrumb-item
        >
        <el-breadcrumb-item>案件编辑</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 基本信息表单 -->
      <el-form
        ref="caseForm"
        :model="caseInfo"
        :rules="rules"
        label-width="120px"
      >
        <el-descriptions
          class="margin-top"
          title="案件基本信息"
          :column="2"
          border
        >
          <!-- 案件编号 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-document"></i>
              案件编号
            </template>
            <el-form-item prop="caseNumber">
              <el-input
                v-model="caseInfo.caseNumber"
                placeholder="请输入案件编号"
                clearable
              />
            </el-form-item>
          </el-descriptions-item>

          <!-- 案件状态 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-s-flag"></i>
              案件状态
            </template>
            <el-form-item prop="caseStatus">
              <el-select
                v-model="caseInfo.caseStatus"
                placeholder="请选择案件状态"
              >
                <el-option label="进行中" value="0"></el-option>
                <el-option label="已结案" value="1"></el-option>
              </el-select>
            </el-form-item>
          </el-descriptions-item>

          <!-- 案件类型 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-s-management"></i>
              案件类型
            </template>
            <el-form-item prop="caseType">
              <el-input
                v-model="caseInfo.caseType"
                placeholder="请输入案件类型"
                clearable
              />
            </el-form-item>
          </el-descriptions-item>

          <!-- 委托人 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-user"></i>
              委托人
            </template>
            <el-form-item prop="clientName">
              <el-input
                v-model="caseInfo.clientName"
                placeholder="请输入委托人"
                clearable
              />
            </el-form-item>
          </el-descriptions-item>

          <!-- 对方当事人 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-user-solid"></i>
              对方当事人
            </template>
            <el-form-item prop="opponentName">
              <el-input
                v-model="caseInfo.opponentName"
                placeholder="请输入对方当事人"
                clearable
              />
            </el-form-item>
          </el-descriptions-item>

          <!-- 立案日期 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-date"></i>
              立案日期
            </template>
            <el-form-item prop="filingDate">
              <el-date-picker
                v-model="caseInfo.filingDate"
                type="datetime"
                placeholder="选择立案日期"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-descriptions-item>

          <!-- 结案日期 -->
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-date"></i>
              结案日期
            </template>
            <el-form-item prop="closingDate">
              <el-date-picker
                v-model="caseInfo.closingDate"
                type="datetime"
                placeholder="选择结案日期"
                :disabled="caseInfo.caseStatus !== '1'"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 案情描述 -->
        <div class="case-section">
          <h3><i class="el-icon-document"></i> 案情描述</h3>
          <el-form-item prop="caseDescription">
            <el-input
              v-model="caseInfo.caseDescription"
              type="textarea"
              :rows="6"
              placeholder="请输入案情描述"
              resize="none"
              show-word-limit
              maxlength="1000"
            />
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button type="primary" icon="el-icon-check" @click="handleSave"
            >保存案件</el-button
          >
          <el-button icon="el-icon-delete" @click="handleDelete"
            >删除案件</el-button
          >
          <el-button icon="el-icon-close" @click="goBack">取消</el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 保存成功提示 -->
    <el-dialog
      title="保存成功"
      :visible.sync="saveSuccessDialog"
      width="30%"
      center
    >
      <span>案件信息已成功保存！</span>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="saveSuccessDialog = false"
          >确 定</el-button
        >
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getCase, updateCase, deleteCase } from "@/api/system/case";

export default {
  name: "CaseEdit",
  data() {
    return {
      caseId: null,
      caseInfo: {
        caseId: null,
        caseNumber: "",
        caseStatus: "0",
        caseType: "",
        clientName: "",
        opponentName: "",
        filingDate: "",
        closingDate: "",
        caseDescription: "",
      },
      // 表单验证规则
      rules: {
        caseNumber: [
          { required: true, message: "案件编号不能为空", trigger: "blur" },
          {
            min: 3,
            max: 50,
            message: "长度在 3 到 50 个字符",
            trigger: "blur",
          },
        ],
        clientName: [
          { required: true, message: "委托人不能为空", trigger: "blur" },
        ],
        filingDate: [
          { required: true, message: "立案日期不能为空", trigger: "change" },
        ],
        closingDate: [
          { validator: this.validateClosingDate, trigger: "change" },
        ],
      },
      saveSuccessDialog: false,
    };
  },
  watch: {
    // 当案件状态变为"已结案"时，自动设置结案日期为当前时间
    "caseInfo.caseStatus": function (newVal) {
      if (newVal === "1" && !this.caseInfo.closingDate) {
        this.caseInfo.closingDate =
          new Date().toISOString().split("T")[0] + " 23:59:59";
      }
    },
  },
  created() {
    this.caseId = this.$route.params.caseId;
    this.getCaseInfo();
  },
  methods: {
    // 获取案件详情
    getCaseInfo() {
      if (!this.caseId) {
        this.$message.warning("未指定案件ID");
        this.goBack();
        return;
      }

      getCase(this.caseId)
        .then((response) => {
          this.caseInfo = response.data;
        })
        .catch((error) => {
          console.error("获取案件详情失败:", error);
          this.$message.error("获取案件信息失败");
          this.goBack();
        });
    },

    // 结案日期验证规则
    validateClosingDate(rule, value, callback) {
      if (this.caseInfo.caseStatus === "1" && !value) {
        callback(new Error("结案日期不能为空"));
      } else {
        callback();
      }
    },

    // 保存案件
    handleSave() {
      this.$refs.caseForm.validate((valid) => {
        if (valid) {
          updateCase(this.caseInfo)
            .then(() => {
              this.saveSuccessDialog = true;

              // 3秒后自动关闭提示
              setTimeout(() => {
                this.saveSuccessDialog = false;
                //this.goBack();
              }, 3000);
            })
            .catch((error) => {
              console.error("保存案件失败:", error);
              this.$message.error("保存案件失败: " + error.message);
            });
        } else {
          this.$message.warning("请检查表单填写是否完整");
          return false;
        }
      });
    },

    // 删除案件
    handleDelete() {
      this.$confirm("确定要删除该案件吗? 删除后无法恢复", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        dangerouslyUseHTMLString: true,
        customClass: "delete-confirm",
      })
        .then(() => {
          deleteCase(this.caseId).then(() => {
            this.$message.success("案件删除成功");
            this.goBack();
          });
        })
        .catch(() => {});
    },

    // 返回列表页
    goBack() {
      this.$router.push("/case/list");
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

.breadcrumb {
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

/* 表单标签样式 */
:deep(.el-descriptions-item__label) {
  width: 100px;
  font-weight: bold;
}

/* 表单输入框样式 */
:deep(.el-input) {
  width: 100%;
}

/* 删除确认对话框样式 */
.delete-confirm {
  max-width: 500px;
}
</style>
