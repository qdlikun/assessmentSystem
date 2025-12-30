<template>
  <div class="app-container">
    <el-card class="box-card">
      <!-- 面包屑导航 -->
      <el-breadcrumb separator-class="el-icon-arrow-right" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/system/case/list' }"
          >案件管理</el-breadcrumb-item
        >
        <el-breadcrumb-item>{{
          isEditMode ? "编辑案件" : "新增案件"
        }}</el-breadcrumb-item>
      </el-breadcrumb>
      <!-- 操作按钮 -->
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            icon="el-icon-check"
            size="mini"
            @click="handleSave"
            >{{ isEditMode ? "保存修改" : "创建案件" }}</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <!-- <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:case:edit']"
          >修改</el-button
        > -->
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="success"
            icon="el-icon-upload"
            size="mini"
            @click="dataimport"
            v-hasPermi="['system:case:remove']"
            >导入数据</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            icon="el-icon-magic-stick"
            size="mini"
            @click="openGovernanceDialog"
            v-hasPermi="['system:case:remove']"
            >数据治理</el-button
          >
        </el-col>
        <el-col :span="1.5">
          <el-tooltip
            effect="dark"
            content="获取IP地址对应的地理位置信息，在导入登录信息后使用该功能，该功能在后台执行，时间很长，请耐心等待！"
            placement="top"
          >
            <el-button
              type="primary"
              icon="el-icon-location"
              size="mini"
              @click="updateIPInfo"
              v-hasPermi="['system:case:remove']"
              class="ip-location-btn"
            >
              获取IP对应地址
            </el-button>
          </el-tooltip>
        </el-col>
        <el-col :span="1.5">
          <el-dropdown
            trigger="click"
            placement="bottom"
            @command="handleAnalysisCommand"
            v-hasPermi="['system:case:export']"
          >
            <el-button type="danger" plain icon="el-icon-chart" size="mini">
              数据分析
              <i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>

            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="fund">资金流水分析</el-dropdown-item>
              <el-dropdown-item command="person">人员信息分析</el-dropdown-item>
              <el-dropdown-item command="call">通话记录分析</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="el-icon-close"
            size="mini"
            @click="goBack"
            v-hasPermi="['system:case:export']"
            >取消</el-button
          >
        </el-col>
        <right-toolbar
          :showSearch.sync="showSearch"
          @queryTable="getCaseInfo"
        ></right-toolbar>
      </el-row>
      <!-- <div class="action-buttons">
        <el-button type="primary" icon="el-icon-check" @click="handleSave">
          {{ isEditMode ? "保存修改" : "创建案件" }}
        </el-button>
        <el-button type="success" icon="el-icon-upload" @click="dataimport"
          >导入数据</el-button
        >
        <el-button icon="el-icon-close" @click="goBack">取消</el-button>
      </div> -->

      <!-- 页面标题 -->
      <!-- <div class="page-title">
        <h2>{{ isEditMode ? "编辑案件信息" : "创建新案件" }}</h2>
        <div class="title-actions">
          <el-button
            v-if="isEditMode"
            type="danger"
            icon="el-icon-delete"
            @click="handleDelete"
            >删除案件</el-button
          >
        </div>
      </div> -->

      <!-- 基本信息表单 -->
      <el-form
        ref="caseForm"
        :model="caseInfo"
        :rules="rules"
        label-width="120px"
        size="small"
      >
        <el-descriptions
          class="margin-top"
          :title="isEditMode ? '案件基本信息' : '请填写案件信息'"
          :column="2"
          border
          size="small"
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
                :placeholder="
                  isEditMode ? '案件编号不可修改' : '请输入案件编号'
                "
                :disabled="isEditMode"
                clearable
              />
            </el-form-item>
          </el-descriptions-item>
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-s-flag"></i>
              案件名称
            </template>
            <el-form-item prop="caseName">
              <el-input
                v-model="caseInfo.caseName"
                placeholder="请输入案件名称"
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
          <el-descriptions-item>
            <template slot="label">
              <i class="el-icon-document"></i>
              案情描述
            </template>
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
          </el-descriptions-item>
        </el-descriptions>
      </el-form>
    </el-card>

    <!-- 保存成功提示 -->
    <el-dialog
      :title="isEditMode ? '修改成功' : '创建成功'"
      :visible.sync="saveSuccessDialog"
      width="30%"
      center
    >
      <span>{{
        isEditMode ? "案件信息已成功修改！" : "新案件已成功创建！"
      }}</span>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="saveSuccessDialog = false"
          >确 定</el-button
        >
      </span>
    </el-dialog>
    <!-- 通用导入对话框 -->
    <el-dialog
      title="通用数据导入"
      :visible.sync="importDialogVisible"
      width="900px"
      :close-on-click-modal="false"
    >
      <generic-import-dialog
        :case-id="caseId"
        @success="handleImportSuccess"
        @close="importDialogVisible = false"
      />
    </el-dialog>
    <!-- 数据治理对话框 -->
    <GovernanceDialog
      v-if="governanceDialogVisible"
      :visible.sync="governanceDialogVisible"
      :case-id="caseId"
      @governance-completed="handleGovernanceCompleted"
    />
  </div>
</template>

<script>
import { getCase, addCase, updateCase, deleteCase } from "@/api/system/case";
import { updateIP } from "@/api/ipAnalysis";
import GenericImportDialog from "@/components/DataImport/GenericImportDialog";
import GovernanceDialog from "./components/GovernanceDialog.vue";
export default {
  components: {
    GenericImportDialog,
    GovernanceDialog,
  },
  name: "CaseEdit",
  data() {
    return {
      // 是否为编辑模式
      isEditMode: false,
      // 案件ID（编辑模式使用）
      caseId: null,
      // 案件信息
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
      showSearch: true,
      importDialogVisible: false,
      // 治理对话框显示状态
      governanceDialogVisible: false,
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
  created() {
    this.initPage();
  },
  watch: {
    // 当案件状态变为"已结案"时，自动设置结案日期为当前时间
    "caseInfo.caseStatus": function (newVal) {
      if (newVal === "1" && !this.caseInfo.closingDate) {
        this.caseInfo.closingDate =
          new Date().toISOString().split("T")[0] + " 23:59:59";
      }
    },
    caseInfo: {
      deep: true,
      handler(newVal) {
        if (newVal.caseNumber) {
          this.updateTabTitle(newVal.caseNumber);
        }
      },
    },
  },
  methods: {
    // 初始化页面
    initPage() {
      const path = this.$route.path;

      if (path.includes("/detail/")) {
        // 编辑模式
        this.isEditMode = true;
        this.caseId = this.$route.params.caseId;

        if (!this.caseId) {
          this.$message.warning("未指定案件ID");
          this.goBack();
          return;
        }

        this.getCaseInfo();
      } else if (path.includes("/create")) {
        // 新增模式
        this.isEditMode = false;
        this.initDefaultValues();
      } else {
        // 未知模式，跳回列表页
        this.$router.push("/case/list");
      }

      console.log("当前模式:", this.isEditMode ? "编辑" : "新增");
      // 从路由参数中获取模式
      /*

      this.isEditMode = this.$route.params.mode === "detail";
      console.log("mode", this.$route.params.mode);

      if (this.isEditMode) {
        // 编辑模式：获取案件ID并加载数据
        this.caseId = this.$route.params.caseId;
        if (!this.caseId) {
          this.$message.warning("未指定案件ID");
          this.goBack();
          return;
        }
        this.getCaseInfo();
      } else {
        // 新增模式：初始化默认值
        this.initDefaultValues();
      }
        */
    },
    updateTabTitle(caseNumber) {
      const newTitle = `案件详情 - ${caseNumber}`;

      // 更新路由meta标题
      this.$route.meta.title = newTitle;

      // 使用若依框架的标准方法更新页签标题
      this.$store.dispatch("tagsView/updateVisitedView", this.$route);
    },
    handleAnalysisCommand(command) {
      switch (command) {
        case "fund":
          this.handleFundAnalysis();
          break;
        case "person":
          this.handlePersonAnalysis();
          break;
        case "call":
          this.handleCallAnalysis();
          break;
        default:
          console.log("未知分析类型:", command);
      }
    },
    // 打开治理对话框
    openGovernanceDialog() {
      this.governanceDialogVisible = true;
    },
    // 治理完成回调
    handleGovernanceCompleted() {
      this.$message.success("数据治理完成");
    },
    handleFundAnalysis() {
      // 资金流水分析逻辑
      this.$message.success("开始资金流水分析...");
      const caseId = this.caseId; // 获取案件ID
      // 在新标签页打开资金分析页面，传递caseid
      this.$tab.openPage(
        `资金分析-${caseId}`,
        `/fund-analysis/index?caseId=${caseId}`
      );
      // 调用相关API或打开分析页面
    },

    handlePersonAnalysis() {
      // 人员信息分析逻辑
      this.$message.success("开始人员信息分析...");
      const caseId = this.caseId; // 获取案件ID
      // 在新标签页打开资金分析页面，传递caseid
      this.$tab.openPage(
        `人员分析-${caseId}`,
        `/person-analysis/index?caseId=${caseId}`
      );
      // 调用相关API或打开分析页面
    },

    handleCallAnalysis() {
      // 通话记录分析逻辑
      this.$message.success("开始通话记录分析...");
      // 调用相关API或打开分析页面
    },

    dataimport() {
      console.log("点击了导入！");
      this.importDialogVisible = true;
    },

    // 初始化新增模式的默认值
    initDefaultValues() {
      // 设置默认立案日期为当前时间
      this.caseInfo.filingDate =
        new Date().toISOString().split("T")[0] + " 00:00:00";

      // 生成临时案件编号（实际应由后端生成）
      this.caseInfo.caseNumber = "TEMP-" + Date.now().toString().slice(-6);
    },

    // 获取案件详情（编辑模式）
    getCaseInfo() {
      getCase(this.caseId)
        .then((response) => {
          this.caseInfo = response.data;
          // 立即更新页签标题
          this.updateTabTitle(this.caseInfo.caseNumber);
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
          if (this.isEditMode) {
            // 编辑模式：调用更新接口
            this.updateCase();
          } else {
            // 新增模式：调用创建接口
            this.createCase();
          }
        } else {
          this.$message.warning("请检查表单填写是否完整");
          return false;
        }
      });
    },

    // 更新案件
    updateCase() {
      updateCase(this.caseInfo)
        .then(() => {
          this.showSuccessMessage("修改成功");
        })
        .catch((error) => {
          console.error("保存案件失败:", error);
          this.$message.error("保存案件失败: " + error.message);
        });
    },

    // 创建案件
    createCase() {
      addCase(this.caseInfo)
        .then((response) => {
          // 获取新创建的案件ID
          const newCaseId = response.data;
          this.showSuccessMessage("创建成功");

          // 更新路由为编辑模式
          this.$router.replace({
            path: `/system/case/edit/${newCaseId}`,
            params: { mode: "edit" },
          });

          // 更新页面状态
          this.isEditMode = true;
          this.caseId = newCaseId;
        })
        .catch((error) => {
          console.error("创建案件失败:", error);
          this.$message.error("创建案件失败: " + error.message);
        });
    },

    // 显示成功消息
    showSuccessMessage(message) {
      this.saveSuccessDialog = true;
      this.$message.success(message);

      // 3秒后自动关闭提示
      setTimeout(() => {
        this.saveSuccessDialog = false;
      }, 3000);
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
    // 处理导入成功事件
    handleImportSuccess(result) {
      this.$message.success(`导入成功: ${result.message}`);

      // 根据数据类型刷新数据
      //this.refreshData(result.dataType);

      // 关闭对话框
      this.importDialogVisible = false;
    },
    updateIPInfo() {
      this.$message.success(
        `系统在后台处理IP地址，因为用的免费接口所以时间漫长过几个小时再分析IP`
      );
      updateIP()
        .then((response) => {
          this.showSuccessMessage("开始更新了，耐心等待...");
        })
        .catch((error) => {
          console.error("更新IP信息失败:", error);
          this.$message.error("更新IP信息失败: " + error.message);
        });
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

.page-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.page-title h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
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
  text-align: left;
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
