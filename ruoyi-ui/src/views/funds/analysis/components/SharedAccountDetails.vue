<template>
  <div class="shared-account-details">
    <div class="details-header">
      <span>IP地址: {{ ipAddress }}</span>
      <span>共享账户数: {{ accounts.length }}</span>
    </div>

    <el-table :data="accounts" size="small" height="300">
      <el-table-column prop="userAccount" label="账户" width="150" />
      <el-table-column prop="accountType" label="账户类型" width="100" />
      <el-table-column prop="loginCount" label="登录次数" width="100" />
      <el-table-column prop="firstLoginTime" label="首次登录时间" />
    </el-table>
  </div>
</template>

<script>
import { getSharedAccountDetails } from "@/api/ipAnalysis";

export default {
  name: "SharedAccountDetails",
  props: {
    ipAddress: {
      type: Array,
      default: () => [], // 提供默认空数组
    },
    startTime: {
      type: String,
      default: "",
    },
    endTime: {
      type: String,
      default: "",
    },
    userId: {
      type: String,
      default: "",
    },
    accountId: {
      type: String,
      default: "",
    },
  },
  data() {
    return {
      accounts: [],
      loading: false,
    };
  },
  watch: {
    // 修复点：添加安全访问
    ipAddress: {
      immediate: true,
      handler(newVal) {
        // 确保newVal是数组且非空
        if (!Array.isArray(newVal) || newVal.length === 0) {
          this.accounts = [];
          return;
        }

        // 确保第一个元素存在
        if (typeof newVal[0] === "undefined") {
          this.accounts = [];
          return;
        }

        this.loadAccountDetails();
      },
    },
    startTime: {
      immediate: true,
      handler() {
        // 确保ipAddress存在且非空
        if (
          Array.isArray(this.ipAddress) &&
          this.ipAddress.length > 0 &&
          typeof this.ipAddress[0] !== "undefined"
        ) {
          this.loadAccountDetails();
        }
      },
    },
    endTime: {
      immediate: true,
      handler() {
        // 确保ipAddress存在且非空
        if (
          Array.isArray(this.ipAddress) &&
          this.ipAddress.length > 0 &&
          typeof this.ipAddress[0] !== "undefined"
        ) {
          this.loadAccountDetails();
        }
      },
    },
    userId: {
      handler() {
        if (
          Array.isArray(this.ipAddress) &&
          this.ipAddress.length > 0 &&
          typeof this.ipAddress[0] !== "undefined"
        ) {
          this.loadAccountDetails();
        }
      },
    },
    accountId: {
      handler() {
        if (
          Array.isArray(this.ipAddress) &&
          this.ipAddress.length > 0 &&
          typeof this.ipAddress[0] !== "undefined"
        ) {
          this.loadAccountDetails();
        }
      },
    },
  },
  methods: {
    // 修复点：添加多层保护
    loadAccountDetails() {
      // 第一层保护：确保ipAddress是数组
      if (!Array.isArray(this.ipAddress)) {
        this.accounts = [];
        return;
      }

      // 第二层保护：确保数组非空
      if (this.ipAddress.length === 0) {
        this.accounts = [];
        return;
      }

      // 第三层保护：确保第一个元素存在
      if (typeof this.ipAddress[0] === "undefined") {
        this.accounts = [];
        return;
      }

      const ip = this.ipAddress[0];

      this.loading = true;

      const params = {
        ipAddress: ip,
        startTime: this.formatDate(this.startTime),
        endTime: this.formatDate(this.endTime),
        userId: this.userId || "",
        accountId: this.accountId || "",
      };

      getSharedAccountDetails(params)
        .then((response) => {
          if (response.code === 200) {
            this.accounts = response.data || [];
          }
        })
        .catch((error) => {
          console.error("加载共享账户失败:", error);
          this.$message.error("加载共享账户失败");
        })
        .finally(() => {
          this.loading = false;
        });
    },

    formatDate(dateString) {
      if (!dateString) return "";
      return dateString;
    },
  },
};
</script>

<style scoped>
.shared-account-details {
  padding: 10px;
}

.details-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-weight: bold;
}
</style>
