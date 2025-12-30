<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="案件编号" prop="caseNumber">
        <el-input
          v-model="queryParams.caseNumber"
          placeholder="请输入案件编号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="案件名称" prop="caseName">
        <el-input
          v-model="queryParams.caseName"
          placeholder="请输入案件名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="案件状态" prop="caseStatus">
        <el-select
          v-model="queryParams.caseStatus"
          placeholder="请选择案件状态"
          clearable
        >
          <el-option
            v-for="dict in dict.type.sys_case_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="立案日期" prop="filingDate">
        <el-date-picker
          clearable
          v-model="queryParams.filingDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择立案日期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="结案日期" prop="closingDate">
        <el-date-picker
          clearable
          v-model="queryParams.closingDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择结案日期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="委托人" prop="clientName">
        <el-input
          v-model="queryParams.clientName"
          placeholder="请输入委托人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="对方当事人" prop="opponentName">
        <el-input
          v-model="queryParams.opponentName"
          placeholder="请输入对方当事人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >搜索</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >重置</el-button
        >
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <!-- <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:case:add']"
          >新增</el-button 
        >-->
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleCreate"
          >新增案件</el-button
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
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:case:remove']"
          >删除</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:case:export']"
          >导出</el-button
        >
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="caseList"
      @selection-change="handleSelectionChange"
      resizable
      border
    >
      <el-table-column type="selection" width="55" align="center" />

      <el-table-column label="案件编号" align="center" prop="caseNumber">
        <template slot-scope="scope">
          <!-- 添加案件编号链接 -->
          <router-link
            :to="`/case/detail/${scope.row.caseId}`"
            class="link-type"
          >
            <span>{{ scope.row.caseNumber }}</span>
          </router-link>
        </template>
      </el-table-column>
      <el-table-column label="案件名称" align="center" prop="caseName" />
      <el-table-column label="案件类型" align="center" prop="caseType" />
      <el-table-column label="案件状态" align="center" prop="caseStatus">
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.sys_case_status"
            :value="scope.row.caseStatus"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="立案日期"
        align="center"
        prop="filingDate"
        width="180"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.filingDate, "{y}-{m}-{d}") }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="结案日期"
        align="center"
        prop="closingDate"
        width="180"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.closingDate, "{y}-{m}-{d}") }}</span>
        </template>
      </el-table-column>
      <el-table-column label="委托人" align="center" prop="clientName" />
      <el-table-column label="对方当事人" align="center" prop="opponentName" />
      <el-table-column label="案情描述" align="center" prop="caseDescription" />
      <!-- <el-table-column
        label="操作"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:case:edit']"
            >修改</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:case:remove']"
            >删除</el-button
          >
        </template>
      </el-table-column> -->
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改案件管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="案件编号" prop="caseNumber">
          <el-input v-model="form.caseNumber" placeholder="请输入案件编号" />
        </el-form-item>
        <el-form-item label="案件名称" prop="caseName">
          <el-input v-model="form.caseName" placeholder="请输入案件名称" />
        </el-form-item>
        <el-form-item label="案件状态" prop="caseStatus">
          <el-radio-group v-model="form.caseStatus">
            <el-radio
              v-for="dict in dict.type.sys_case_status"
              :key="dict.value"
              :label="dict.value"
              >{{ dict.label }}</el-radio
            >
          </el-radio-group>
        </el-form-item>
        <el-form-item label="立案日期" prop="filingDate">
          <el-date-picker
            clearable
            v-model="form.filingDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择立案日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结案日期" prop="closingDate">
          <el-date-picker
            clearable
            v-model="form.closingDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择结案日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="委托人" prop="clientName">
          <el-input v-model="form.clientName" placeholder="请输入委托人" />
        </el-form-item>
        <el-form-item label="对方当事人" prop="opponentName">
          <el-input
            v-model="form.opponentName"
            placeholder="请输入对方当事人"
          />
        </el-form-item>
        <el-form-item label="案情描述" prop="caseDescription">
          <el-input
            v-model="form.caseDescription"
            type="textarea"
            placeholder="请输入内容"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listCase,
  getCase,
  delCase,
  addCase,
  updateCase,
} from "@/api/system/case";

export default {
  name: "Case",
  dicts: ["sys_case_status"],
  data() {
    return {
      linkStyle: {
        color: "#1890ff",
        cursor: "pointer",
        "&:hover": {
          textDecoration: "underline",
        },
      },
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 案件管理表格数据
      caseList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        caseNumber: null,
        caseName: null,
        caseType: null,
        caseStatus: null,
        filingDate: null,
        closingDate: null,
        clientName: null,
        opponentName: null,
        caseDescription: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        caseNumber: [
          { required: true, message: "案件编号不能为空", trigger: "blur" },
        ],
        caseName: [
          { required: true, message: "案件名称不能为空", trigger: "blur" },
        ],
      },
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询案件管理列表 */
    getList() {
      this.loading = true;
      listCase(this.queryParams).then((response) => {
        this.caseList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        caseId: null,
        caseNumber: null,
        caseName: null,
        caseType: null,
        caseStatus: null,
        filingDate: null,
        closingDate: null,
        clientName: null,
        opponentName: null,
        caseDescription: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.caseId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加案件管理";
    },
    // 新增案件
    handleCreate() {
      this.$router.push("/case/create");
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const caseId = row.caseId || this.ids;
      getCase(caseId).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = "修改案件管理";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.caseId != null) {
            updateCase(this.form).then((response) => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addCase(this.form).then((response) => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const caseIds = row.caseId || this.ids;
      this.$modal
        .confirm('是否确认删除案件管理编号为"' + caseIds + '"的数据项？')
        .then(function () {
          return delCase(caseIds);
        })
        .then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        })
        .catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download(
        "system/case/export",
        {
          ...this.queryParams,
        },
        `case_${new Date().getTime()}.xlsx`
      );
    },
  },
};
</script>
<style scoped>
/* 添加链接样式 */
.link-type {
  color: #1890ff;
  cursor: pointer;
}
.link-type:hover {
  text-decoration: underline;
}
</style>
