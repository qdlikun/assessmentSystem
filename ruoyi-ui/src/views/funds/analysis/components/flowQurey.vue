<template>
  <div class="full-field-query">
    <!-- 用户选择提示 -->
    <el-alert
      v-if="showSelectionAlert"
      class="user-selection-alert"
      title="请先选择用户和账号"
      type="warning"
      description="您需要先选择要查询的用户和账号信息，然后才能进行数据查询。"
      show-icon
      closable
      @close="showSelectionAlert = false"
    />

    <!-- 查询条件面板 -->
    <div class="query-panel">
      <el-card>
        <div slot="header" class="panel-header">
          <span>查询条件</span>
          <div class="panel-actions">
            <el-button size="small" @click="addCondition">添加条件</el-button>
            <el-button size="small" @click="resetConditions">重置</el-button>
            <el-button
              type="primary"
              size="small"
              @click="executeQuery"
              :loading="loading"
              :disabled="!canQuery"
            >
              查询
            </el-button>
          </div>
        </div>

        <!-- 基础查询条件 -->
        <div class="basic-conditions">
          <el-form :model="basicQuery" inline size="small">
            <el-form-item label="案件ID">
              <el-input
                v-model="basicQuery.caseId"
                placeholder="请输入案件ID"
                :disabled="true"
              />
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="basicQuery.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd"
              />
            </el-form-item>
            <el-form-item label="用户信息">
              <el-select
                v-model="basicQuery.userInfo"
                multiple
                placeholder="选择用户"
                style="width: 200px"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.value"
                  :label="user.label"
                  :value="user.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="用户账号">
              <el-select
                v-model="basicQuery.userAccount"
                multiple
                placeholder="选择账号"
                style="width: 200px"
              >
                <el-option
                  v-for="account in accountOptions"
                  :key="account.value"
                  :label="account.label"
                  :value="account.value"
                />
              </el-select>
            </el-form-item>
          </el-form>
        </div>

        <!-- 高级查询条件 -->
        <div class="advanced-conditions">
          <div
            class="condition-item"
            v-for="(condition, index) in conditions"
            :key="index"
          >
            <el-select
              v-model="condition.field"
              placeholder="选择字段"
              style="width: 180px"
            >
              <el-option-group
                v-for="group in fieldGroups"
                :key="group.label"
                :label="group.label"
              >
                <el-option
                  v-for="field in group.fields"
                  :key="field.value"
                  :label="field.label"
                  :value="field.value"
                />
              </el-option-group>
            </el-select>

            <el-select
              v-model="condition.operator"
              placeholder="操作符"
              style="width: 120px"
            >
              <el-option label="等于" value="=" />
              <el-option label="不等于" value="!=" />
              <el-option label="包含" value="LIKE" />
              <el-option label="不包含" value="NOT LIKE" />
              <el-option label="大于" value=">" />
              <el-option label="小于" value="<" />
              <el-option label="大于等于" value=">=" />
              <el-option label="小于等于" value="<=" />
              <el-option label="为空" value="IS NULL" />
              <el-option label="不为空" value="IS NOT NULL" />
            </el-select>

            <el-input
              v-model="condition.value"
              placeholder="输入值"
              style="width: 200px"
              :disabled="
                ['IS NULL', 'IS NOT NULL'].includes(condition.operator)
              "
            />

            <el-button
              type="danger"
              icon="el-icon-delete"
              circle
              size="mini"
              @click="removeCondition(index)"
              :disabled="conditions.length <= 1"
            />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 查询结果 -->
    <div class="result-panel">
      <el-card>
        <div slot="header" class="result-header">
          <span>查询结果 ({{ total }} 条记录)</span>
          <div class="result-actions">
            <el-button size="small" @click="exportData">导出数据</el-button>
            <el-button size="small" @click="toggleColumnSelector">
              列设置
            </el-button>
          </div>
        </div>

        <!-- 列选择器 -->
        <el-drawer
          title="列显示设置"
          :visible.sync="columnSelectorVisible"
          direction="rtl"
          size="300px"
        >
          <div class="column-selector">
            <el-checkbox-group v-model="selectedColumns">
              <el-checkbox
                v-for="column in allColumns"
                :key="column.prop"
                :label="column.prop"
              >
                {{ column.label }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
        </el-drawer>

        <!-- 数据表格 -->
        <div class="table-container">
          <el-table
            :data="tableData"
            stripe
            border
            size="small"
            style="width: 100%"
            v-loading="loading"
            @sort-change="handleSortChange"
          >
            <el-table-column
              v-for="column in visibleColumns"
              :key="column.prop"
              :prop="column.prop"
              :label="column.label"
              :width="column.width"
              :sortable="column.sortable"
              :formatter="column.formatter"
            />
          </el-table>
        </div>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pagination.currentPage"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="pagination.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { getFundFlowQuery } from "@/api/fund/analysis";

export default {
  name: "FullFieldQuery",
  props: {
    caseId: {
      type: Number,
      required: true,
    },
    selectedUsers: {
      type: Array,
      default: () => [],
    },
    selectedAccounts: {
      type: Array,
      default: () => [],
    },
  },
  data() {
    return {
      selectedUserIds: [], // 存储用户ID列表
      selectedAccountIds: [], // 存储账号ID列表
      loading: false,
      showSelectionAlert: false,
      basicQuery: {
        caseId: "",
        dateRange: [],
        userInfo: [],
        userAccount: [],
      },
      conditions: [
        {
          field: "",
          operator: "=",
          value: "",
        },
      ],
      fieldGroups: [
        {
          label: "基础信息",
          fields: [
            { value: "case_id", label: "案件ID" },
            { value: "create_time", label: "创建时间" },
            { value: "modification_time", label: "修改时间" },
          ],
        },
        {
          label: "用户信息",
          fields: [
            { value: "user_info", label: "用户信息" },
            { value: "user_account", label: "用户账号" },
            { value: "user_bank", label: "用户银行" },
          ],
        },
        {
          label: "交易信息",
          fields: [
            { value: "platform", label: "平台类型" },
            { value: "transaction_no", label: "交易号" },
            { value: "merchant_order_no", label: "商户订单号" },
            { value: "source", label: "交易来源" },
            { value: "type", label: "交易类型" },
          ],
        },
        {
          label: "对手方信息",
          fields: [
            { value: "counterparty_info", label: "对手方信息" },
            { value: "counterparty_account", label: "对手方账号" },
            { value: "counterparty_bank", label: "对手方银行" },
          ],
        },
        {
          label: "金额信息",
          fields: [
            { value: "amount", label: "金额" },
            { value: "direction", label: "方向" },
            { value: "balance", label: "余额" },
          ],
        },
        {
          label: "其他信息",
          fields: [
            { value: "product_name", label: "商品名称" },
            { value: "payment_method", label: "支付方式" },
            { value: "settlement_no", label: "结算单号" },
            { value: "consumption_name", label: "消费名称" },
            { value: "remark", label: "备注" },
            { value: "reference_data", label: "参考数据" },
          ],
        },
      ],
      allColumns: [
        { prop: "id", label: "ID", width: 80, sortable: true },
        { prop: "caseId", label: "案件ID", width: 100, sortable: true },
        { prop: "platform", label: "平台类型", width: 120 },
        { prop: "transactionNo", label: "交易号", width: 180 },
        { prop: "merchant_orderNo", label: "商户订单号", width: 200 },
        { prop: "createTime", label: "创建时间", width: 150, sortable: true },
        { prop: "payment_time", label: "交易时间", width: 150, sortable: true },
        {
          prop: "modificationTime",
          label: "修改时间",
          width: 150,
          sortable: true,
        },
        { prop: "source", label: "交易来源", width: 120 },
        { prop: "type", label: "交易类型", width: 120 },
        { prop: "userInfo", label: "用户信息", width: 150 },
        { prop: "userAccount", label: "用户账号", width: 150 },
        { prop: "userBank", label: "用户银行", width: 150 },
        { prop: "counterpartyInfo", label: "对手方信息", width: 150 },
        { prop: "counterpartyAccount", label: "对手方账号", width: 150 },
        { prop: "counterpartyBank", label: "对手方银行", width: 150 },
        { prop: "productName", label: "商品名称", width: 200 },
        {
          prop: "amount",
          label: "金额",
          width: 120,
          sortable: true,
          formatter: (row, column, value) => {
            return value ? `¥${parseFloat(value).toLocaleString()}` : "-";
          },
        },
        { prop: "direction", label: "方向", width: 80 },
        { prop: "balance", label: "余额", width: 120 },
        { prop: "paymentMethod", label: "支付方式", width: 120 },
        { prop: "settlementNo", label: "结算单号", width: 150 },
        { prop: "consumptionName", label: "消费名称", width: 150 },
        { prop: "remark", label: "备注", width: 200 },
        { prop: "referenceData", label: "参考数据", width: 200 },
      ],
      selectedColumns: [
        "platform",
        "transactionNo",
        "payment_time",
        "userInfo",
        "userAccount",
        "counterpartyInfo",
        "counterpartyAccount",
        "counterpartyBank",
        "amount",
        "direction",
      ],
      columnSelectorVisible: false,
      tableData: [],
      total: 0,
      pagination: {
        currentPage: 1,
        pageSize: 20,
      },
      sort: {
        prop: "",
        order: "",
      },
    };
  },
  computed: {
    userOptions() {
      return this.selectedUsers.map((user) => ({
        value: user.id,
        label: user.name || user.id,
      }));
    },
    accountOptions() {
      return this.selectedAccounts.map((account) => ({
        value: account.id,
        label: account.name || account.id,
      }));
    },
    visibleColumns() {
      return this.allColumns.filter((column) =>
        this.selectedColumns.includes(column.prop)
      );
    },
    canQuery() {
      return this.selectedUsers.length > 0 && this.selectedAccounts.length > 0;
    },
  },
  watch: {
    caseId: {
      immediate: true,
      handler(newVal) {
        if (newVal) {
          this.initData();
        }
      },
    },
    selectedUsers: {
      immediate: true,
      handler(newVal) {
        this.checkUserSelection();
      },
    },
    selectedAccounts: {
      immediate: true,
      handler(newVal) {
        this.checkUserSelection();
      },
    },
  },
  methods: {
    initData() {
      this.basicQuery.caseId = this.caseId.toString();

      if (this.selectedUsers.length > 0) {
        this.basicQuery.userInfo = this.selectedUsers.map((user) => user.id);
      }

      if (this.selectedAccounts.length > 0) {
        this.basicQuery.userAccount = this.selectedAccounts.map(
          (account) => account.id
        );
      }

      this.checkUserSelection();
    },
    setSelectedUsersAndAccounts(userIds, accountIds) {
      this.selectedUserIds = userIds;
      this.selectedAccountIds = accountIds;

      // 更新表单中的选择
      this.basicQuery.userInfo = userIds;
      this.basicQuery.userAccount = accountIds;
    },
    checkUserSelection() {
      this.showSelectionAlert = !this.canQuery;

      if (this.canQuery) {
        //this.executeQuery();
      }
    },

    addCondition() {
      this.conditions.push({
        field: "",
        operator: "=",
        value: "",
      });
    },

    removeCondition(index) {
      if (this.conditions.length > 1) {
        this.conditions.splice(index, 1);
      }
    },

    resetConditions() {
      this.conditions = [
        {
          field: "",
          operator: "=",
          value: "",
        },
      ];
      this.basicQuery.dateRange = [];
    },

    async executeQuery_old() {
      if (!this.canQuery) {
        this.$message.warning("请先选择用户和账号");
        this.showSelectionAlert = true;
        return;
      }

      this.loading = true;

      try {
        const queryParams = this.buildQueryParams();
        const response = await getFundFlowQuery(queryParams);

        console.log("API响应:", response);

        if (response.code === 200) {
          this.tableData = response.rows || [];
          this.total = response.total || 0;
        } else {
          this.$message.error(response.msg || "查询失败");
        }
      } catch (error) {
        console.error("查询失败", error);
        this.$message.error("查询失败: " + error.message);
      } finally {
        this.loading = false;
      }
    },
    async executeQuery() {
      // 检查是否选择了用户和账号
      if (
        this.selectedUserIds.length === 0 ||
        this.selectedAccountIds.length === 0
      ) {
        this.$message.warning("请先选择用户和账号");
        this.showSelectionAlert = true;
        return;
      }

      this.loading = true;

      try {
        const queryParams = this.buildQueryParams();
        console.log("发送查询参数:", JSON.stringify(queryParams, null, 2)); // 添加调试日志
        const response = await getFundFlowQuery(queryParams);

        console.log("API响应:", response);

        if (response.code === 200) {
          this.tableData = response.data.list || [];
          this.total = response.data.total || 0;
        } else {
          this.$message.error(response.msg || "查询失败");
        }
      } catch (error) {
        console.error("查询失败", error);
        this.$message.error("查询失败: " + error.message);
      } finally {
        this.loading = false;
      }
    },
    buildQueryParams() {
      const params = {
        caseId: this.basicQuery.caseId,
        userIds: this.selectedUserIds,
        accountIds: this.selectedAccountIds,
        pageNum: this.pagination.currentPage,
        pageSize: this.pagination.pageSize,
        conditions: [],
      };

      // 日期范围
      if (this.basicQuery.dateRange && this.basicQuery.dateRange.length === 2) {
        params.startDate = this.basicQuery.dateRange[0];
        params.endDate = this.basicQuery.dateRange[1];
      }

      // 条件参数
      const validConditions = this.conditions.filter(
        (condition) =>
          condition.field &&
          condition.operator &&
          (condition.value ||
            ["IS NULL", "IS NOT NULL"].includes(condition.operator))
      );

      if (validConditions.length > 0) {
        params.conditions = validConditions;
      }

      // 排序
      if (this.sort.prop && this.sort.order) {
        params.sortField = this.sort.prop;
        params.sortOrder = this.sort.order;
      }

      return params;
    },
    buildQueryParams2() {
      const params = {
        caseId: this.basicQuery.caseId,
        userIds: this.selectedUserIds, // 使用 selectedUserIds
        accountIds: this.selectedAccountIds, // 使用 selectedAccountIds
        pageNum: this.pagination.currentPage,
        pageSize: this.pagination.pageSize,

        conditions: [], // 默认空数组
      };

      // 日期范围
      if (this.basicQuery.dateRange && this.basicQuery.dateRange.length === 2) {
        params.startDate = this.basicQuery.dateRange[0];
        params.endDate = this.basicQuery.dateRange[1];
      }

      // 条件参数
      const validConditions = this.conditions.filter(
        (condition) =>
          condition.field &&
          condition.operator &&
          (condition.value ||
            ["IS NULL", "IS NOT NULL"].includes(condition.operator))
      );

      if (validConditions.length > 0) {
        params.conditions = validConditions;
      }

      // 排序
      if (this.sort.prop && this.sort.order) {
        params.sortField = this.sort.prop;
        params.sortOrder = this.sort.order;
      }

      return params;
    },

    buildQueryParams_old() {
      const params = {
        caseId: this.basicQuery.caseId,
        userIds: this.selectedUserIds,
        accountIds: this.selectedAccountIds,
        pageNum: this.pagination.currentPage,
        pageSize: this.pagination.pageSize,
      };

      if (this.basicQuery.dateRange && this.basicQuery.dateRange.length === 2) {
        params.startDate = this.basicQuery.dateRange[0];
        params.endDate = this.basicQuery.dateRange[1];
      }

      if (this.basicQuery.userInfo.length > 0) {
        params.userIds = this.basicQuery.userInfo;
      }

      if (this.basicQuery.userAccount.length > 0) {
        params.accountIds = this.basicQuery.userAccount;
      }

      const validConditions = this.conditions.filter(
        (condition) =>
          condition.field &&
          condition.operator &&
          (condition.value ||
            ["IS NULL", "IS NOT NULL"].includes(condition.operator))
      );

      if (validConditions.length > 0) {
        params.conditions = validConditions;
      }

      if (this.sort.prop && this.sort.order) {
        params.sortField = this.sort.prop;
        params.sortOrder = this.sort.order;
      }

      return params;
    },

    handleSortChange({ prop, order }) {
      this.sort.prop = prop;
      this.sort.order = order === "ascending" ? "ASC" : "DESC";
      this.executeQuery();
    },

    handleSizeChange(size) {
      this.pagination.pageSize = size;
      this.pagination.currentPage = 1;
      this.executeQuery();
    },

    handleCurrentChange(page) {
      this.pagination.currentPage = page;
      this.executeQuery();
    },

    toggleColumnSelector() {
      this.columnSelectorVisible = !this.columnSelectorVisible;
    },

    exportData() {
      this.$message.info("导出功能开发中...");
    },
  },
};
</script>

<style scoped>
.full-field-query {
  padding: 20px;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.user-selection-alert {
  margin-bottom: 20px;
}

.query-panel {
  margin-bottom: 20px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-actions {
  display: flex;
  gap: 10px;
}

.basic-conditions {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.advanced-conditions {
  margin-top: 20px;
}

.condition-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.result-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-container {
  flex: 1;
  overflow: auto;
  height: 500px; /* 添加固定高度 */
  overflow-y: auto; /* 添加纵向滚动条 */
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.column-selector {
  padding: 20px;
}

.column-selector .el-checkbox {
  display: block;
  margin-bottom: 10px;
}

@media (max-width: 768px) {
  .full-field-query {
    padding: 10px;
  }

  .condition-item {
    flex-wrap: wrap;
  }

  .table-container {
    height: 300px; /* 小屏幕减小高度 */
  }
}
</style>
