<template>
  <div class="person-detail-container">
    <!-- 基本信息区 -->
    <div class="basic-info-section">
      <el-card shadow="hover">
        <div class="basic-info-header">
          <el-avatar :size="80" :src="person.avatar || defaultAvatar" />
          <div class="basic-info-title">
            <h2>{{ person.name }}</h2>
            <div class="info-tags">
              <el-tag :type="getRiskTagType(person.riskLevel)" size="medium">
                {{ person.riskLevel || "未评估" }}
              </el-tag>
              <el-tag type="info" size="medium" v-if="person.role">
                {{ person.role }}
              </el-tag>
            </div>
          </div>
        </div>

        <el-descriptions
          :column="3"
          border
          size="medium"
          class="person-descriptions"
        >
          <!-- 第一行 -->
          <el-descriptions-item label="身份证号" :span="1">
            {{ person.idCard || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="性别" :span="1">
            {{ person.gender || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="出生日期" :span="1">
            {{ formatDate(person.birthDate) || "未知" }}
          </el-descriptions-item>

          <!-- 第二行 -->
          <el-descriptions-item label="民族" :span="1">
            {{ person.ethnicity || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="婚姻状况" :span="1">
            {{ person.maritalStatus || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="身高" :span="1">
            {{ person.height ? `${person.height}cm` : "未知" }}
          </el-descriptions-item>

          <!-- 第三行 -->
          <el-descriptions-item label="血型" :span="1">
            {{ person.bloodType || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="最高学历" :span="1">
            {{ person.highestEducation || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="政治面貌" :span="1">
            {{ person.politicalStatus || "未知" }}
          </el-descriptions-item>

          <!-- 第四行 -->
          <el-descriptions-item label="职业" :span="1">
            {{ person.occupation || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="从业单位" :span="1">
            {{ person.employer || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="兵役状况" :span="1">
            {{ person.militaryService || "未知" }}
          </el-descriptions-item>

          <!-- 第五行 -->
          <el-descriptions-item label="出生地区" :span="1">
            {{ person.birthRegion || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="籍贯" :span="1">
            {{ person.nativePlace || "未知" }}
          </el-descriptions-item>
          <el-descriptions-item label="户籍地区" :span="1">
            {{ person.householdRegion || "未知" }}
          </el-descriptions-item>

          <!-- 第六行 - 户籍地址独占一行 -->
          <el-descriptions-item label="户籍地址" :span="3">
            {{ person.householdAddress || "未知" }}
          </el-descriptions-item>

          <!-- 第七行 - 其他地址独占一行 -->
          <el-descriptions-item label="其他地址" :span="3">
            {{ person.otherAddresses || "无" }}
          </el-descriptions-item>

          <!-- 第八行 -->
          <el-descriptions-item label="联系电话" :span="1">
            <span v-for="(phone, index) in phones" :key="index">
              {{ phone.phoneNumber }} ({{ phone.context }})<br />
            </span>
            <span v-if="phones.length === 0">无</span>
          </el-descriptions-item>
          <el-descriptions-item label="体貌特征" :span="2">
            {{ person.physicalDescription || "无" }}
          </el-descriptions-item>
        </el-descriptions>
        <el-tabs
          v-model="activeTab"
          type="border-card"
          style="margin-top: 10px"
        >
          <!-- 驾驶证信息 -->
          <el-tab-pane label="驾驶证信息" name="driver">
            <el-table
              :data="driverLicenses"
              v-loading="loading"
              style="width: 100%"
            >
              <el-table-column
                prop="documentType"
                label="证件种类"
                width="120"
              />
              <el-table-column
                prop="permittedVehicleTypes"
                label="准驾车型"
                width="120"
              />
              <el-table-column
                prop="issuingAuthority"
                label="发证机关"
                min-width="100%"
              />
              <el-table-column
                prop="firstIssueDate"
                label="初次领证"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.firstIssueDate) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="validityStart"
                label="有效期起"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.validityStart) }}
                </template>
              </el-table-column>
              <el-table-column prop="validityEnd" label="有效期止" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.validityEnd) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="licensePeriod"
                label="驾驶证期限"
                width="120"
              />
              <el-table-column
                prop="licenseStatus"
                label="驾驶证状态"
                width="120"
              />
              <el-table-column
                prop="cumulativePoints"
                label="累积记分"
                width="100"
              />
              <el-table-column prop="demeritDate" label="超分日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.demeritDate) }}
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 机动车信息 -->
          <el-tab-pane label="机动车信息" name="vehicles">
            <el-table :data="vehicles" v-loading="loading">
              <el-table-column prop="plateType" label="号牌种类" width="120" />
              <el-table-column
                prop="plateNumber"
                label="号牌号码"
                min-width="100%"
              />
              <el-table-column prop="brand" label="品牌" width="150" />
              <el-table-column
                prop="vehicleType"
                label="车辆类型"
                width="120"
              />
              <el-table-column prop="color" label="车身颜色" width="100" />
              <el-table-column
                prop="firstRegistrationDate"
                label="初次登记"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.firstRegistrationDate) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="vehicleStatus"
                label="机动车状态"
                width="120"
              />
              <el-table-column prop="owner" label="所有人" width="150" />
              <el-table-column
                prop="engineNumber"
                label="发动机号"
                width="150"
              />
            </el-table>
          </el-tab-pane>

          <!-- 出入境证件 -->
          <el-tab-pane label="出入境证件" name="passports">
            <el-table :data="passports" v-loading="loading">
              <el-table-column
                prop="documentType"
                label="证件种类"
                width="150"
              />
              <el-table-column
                prop="documentNumber"
                label="证件号码"
                width="180"
              />
              <el-table-column prop="issueDate" label="签发日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.issueDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="expiryDate" label="截止日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.expiryDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="destination" label="前往地" width="150" />
              <el-table-column
                prop="issuingAuthority"
                label="签发机关"
                min-width="100%"
              />
              <el-table-column prop="exitReason" label="出境事由" width="180" />
            </el-table>
          </el-tab-pane>

          <!-- 婚姻信息 -->
          <el-tab-pane label="婚姻信息" name="marriage">
            <el-table :data="marriages" v-loading="loading">
              <el-table-column
                prop="registrationType"
                label="登记类型"
                min-width="100%"
              />
              <el-table-column
                prop="registrationDate"
                label="登记日期"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.registrationDate) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="registrationUnit"
                label="登记单位"
                width="180"
              />
              <el-table-column prop="maleName" label="男方姓名" width="120" />
              <el-table-column
                prop="maleIdCard"
                label="男方身份证"
                width="180"
              />
              <el-table-column prop="femaleName" label="女方姓名" width="120" />
              <el-table-column
                prop="femaleIdCard"
                label="女方身份证"
                width="180"
              />
            </el-table>
          </el-tab-pane>

          <!-- 机构法人信息 -->
          <el-tab-pane label="机构法人信息" name="companies">
            <el-table :data="companies" v-loading="loading">
              <el-table-column
                prop="companyName"
                label="机构名称"
                width="200"
              />
              <el-table-column
                prop="companyType"
                label="机构类型"
                width="120"
              />
              <el-table-column
                prop="registrationDate"
                label="办证日期"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.registrationDate) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="administrativeDivision"
                label="行政区划"
                width="150"
              />
              <el-table-column
                prop="organizationCode"
                label="机构代码"
                width="150"
              />
              <el-table-column
                prop="registrationDateOrg"
                label="注册日期"
                width="120"
              >
                <template #default="{ row }">
                  {{ formatDate(row.registrationDateOrg) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="businessScope"
                label="经营范围"
                min-width="100%"
              />
            </el-table>
          </el-tab-pane>

          <!-- 学历学位 -->
          <el-tab-pane label="学历学位" name="education">
            <el-table :data="educations" v-loading="loading">
              <el-table-column
                prop="highestEducation"
                label="最高学历"
                min-width="100%"
              />
              <el-table-column
                prop="highestDegree"
                label="最高学位"
                width="120"
              />
              <el-table-column
                prop="institution"
                label="授予机构"
                width="200"
              />
              <el-table-column prop="grantDate" label="授予日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.grantDate) }}
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 机动车违章 -->
          <el-tab-pane label="机动车违章" name="violations">
            <el-table :data="violations" v-loading="loading">
              <el-table-column
                prop="violationTime"
                label="违法时间"
                width="180"
              >
                <template #default="{ row }">
                  {{ formatDateTime(row.violationTime) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="violationAddress"
                label="违法地址"
                width="300"
              />
              <el-table-column
                prop="violationBehavior"
                label="违法行为"
                min-width="100%"
              />
              <el-table-column
                prop="processingTime"
                label="处理时间"
                width="180"
              >
                <template #default="{ row }">
                  {{ formatDateTime(row.processingTime) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="processingAuthority"
                label="处理机关"
                width="180"
              />
              <el-table-column
                prop="plateNumber"
                label="号牌号码"
                width="120"
              />
            </el-table>
          </el-tab-pane>

          <!-- 全部轨迹 -->
          <el-tab-pane label="全部轨迹" name="trajectories">
            <el-table :data="trajectories" v-loading="loading">
              <el-table-column prop="title" label="标题" width="150" />
              <el-table-column prop="content" label="内容" min-width="100%" />
              <!-- <el-table-column prop="recordTime" label="记录时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.recordTime) }}
              </template>
            </el-table-column> -->
            </el-table>
          </el-tab-pane>

          <!-- 出入境记录 -->
          <el-tab-pane label="出入境记录" name="entryExit">
            <el-table :data="entryExitRecords" v-loading="loading">
              <el-table-column
                prop="entryExitTime"
                label="出入时间"
                width="180"
              >
                <template #default="{ row }">
                  {{ formatDateTime(row.entryExitTime) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="entryExitPort"
                label="出入口岸"
                width="150"
              />
              <el-table-column
                prop="destinationCountry"
                label="前往国家"
                min-width="100%"
              />
              <el-table-column
                prop="documentType"
                label="证件类型"
                width="150"
              />
              <el-table-column
                prop="documentNumber"
                label="证件号码"
                width="150"
              />
              <el-table-column prop="visaType" label="签证种类" width="150" />
              <el-table-column prop="visaNumber" label="签证号码" width="150" />
              <el-table-column
                prop="entryExitType"
                label="出入境类别"
                width="120"
              />
              <el-table-column
                prop="transportationMode"
                label="交通方式"
                width="120"
              />
              <el-table-column prop="vehicle" label="交通工具" width="150" />
            </el-table>
          </el-tab-pane>

          <!-- 民航离港记录 -->
          <el-tab-pane label="民航离港记录" name="airline">
            <el-table :data="airlineDepartures" v-loading="loading">
              <el-table-column prop="flightDate" label="航班日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.flightDate) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="departureAirport"
                label="起飞港站"
                width="150"
              />
              <el-table-column
                prop="arrivalAirport"
                label="到达航站"
                width="150"
              />
              <el-table-column
                prop="airlineCompany"
                label="航空公司"
                width="150"
              />
              <el-table-column prop="flightNumber" label="航班号" width="120" />
              <el-table-column
                prop="departureTime"
                label="离港时间"
                width="180"
              >
                <template #default="{ row }">
                  {{ formatDateTime(row.departureTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="arrivalTime" label="进港时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.arrivalTime) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="birthPlace"
                label="旅客出入境标识"
                width="150"
              />
              <el-table-column
                prop="departureCountry"
                label="离港国家/地区"
                width="150"
              />
              <el-table-column
                prop="arrivalCountry"
                label="进港国家/地区"
                width="150"
              />
              <el-table-column
                prop="passengerSeat"
                label="旅客座位"
                width="150"
              />
            </el-table>
          </el-tab-pane>

          <!-- 住宿记录 -->
          <el-tab-pane label="住宿记录" name="accommodation">
            <el-table :data="accommodations" v-loading="loading">
              <el-table-column
                prop="hotelName"
                label="旅店名称"
                min-width="100%"
              />
              <el-table-column prop="checkInTime" label="入住时间" width="300">
                <template #default="{ row }">
                  {{ formatDateTime(row.checkInTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="checkOutTime" label="离店时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.checkOutTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="roomNumber" label="房间号码" width="120" />
              <el-table-column
                prop="hotelAddress"
                label="旅店地址"
                width="250"
              />
              <el-table-column prop="stayDays" label="住宿天数" width="100" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </el-card>
      <!-- </div> -->
      <el-divider></el-divider>
      <!-- 附属信息标签页 -->
      <!-- <div class="detail-tabs-section"> -->
    </div>
  </div>
</template>

<script>
import { getPersonDetail } from "@/api/person";
import defaultAvatar from "@/assets/images/default-avatar.png";

export default {
  name: "PersonDetail",
  props: {
    personId: {
      type: Number,
      required: true,
    },
  },
  data() {
    return {
      person: {
        // 基本信息
        name: "",
        gender: "",
        id_card: "",
        ethnicity: "",
        birth_date: null,
        marital_status: "",
        height: null,
        blood_type: "",
        highest_education: "",
        political_status: "",
        occupation: "",
        employer: "",
        military_service: "",
        physical_description: "",
        birth_region: "",
        native_place: "",
        household_region: "",
        household_address: "",
        other_addresses: "",
        riskLevel: "",
        role: "",
        avatar: "",
      },

      // 附属信息
      phones: [],
      driverLicenses: [],
      vehicles: [],
      passports: [],
      marriages: [],
      companies: [],
      educations: [],
      violations: [],
      trajectories: [],
      entryExitRecords: [],
      airlineDepartures: [],
      accommodations: [],

      activeTab: "driver",
      defaultAvatar: defaultAvatar,
      loading: false,
    };
  },
  watch: {
    personId: {
      immediate: true,
      handler(newVal) {
        if (newVal) {
          this.loadPersonDetail();
        }
      },
    },
  },
  methods: {
    // 加载人员详情
    async loadPersonDetail() {
      this.loading = true;
      try {
        const response = await getPersonDetail(this.personId);
        this.person = response.data.person;
        // 2. 附属信息
        this.phones = response.data.phones || [];
        this.driverLicenses = response.data.driverLicenses || []; // 注意字段名
        this.vehicles = response.data.vehicles || [];
        this.passports = response.data.passports || [];
        this.marriages = response.data.marriages || [];
        this.companies = response.data.companies || [];
        this.educations = response.data.educations || [];
        this.violations = response.data.violations || [];
        this.trajectories = response.data.trajectories || [];
        this.entryExitRecords = response.data.entryExitRecords || [];
        this.airlineDepartures = response.data.airlineDepartures || [];
        this.accommodations = response.data.accommodations || [];
      } catch (error) {
        console.error("加载人员详情失败", error);
        this.$message.error("加载人员详情失败");
      } finally {
        this.loading = false;
      }
    },

    // 格式化日期
    formatDate(date) {
      if (!date) return "";
      return new Date(date).toLocaleDateString();
    },

    // 格式化日期时间
    formatDateTime(datetime) {
      if (!datetime) return "";
      return new Date(datetime).toLocaleString();
    },

    // 获取风险等级标签类型
    getRiskTagType(riskLevel) {
      const map = {
        高危: "danger",
        中危: "warning",
        低危: "success",
      };
      return map[riskLevel] || "info";
    },
  },
};
</script>

<style lang="scss" scoped>
.person-detail-container {
  padding: 20px;
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f7fa; /* 添加背景色 */

  .basic-info-section {
    margin-bottom: 20px;

    .el-card {
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    }

    .basic-info-header {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      padding: 20px 20px 0;

      .el-avatar {
        margin-right: 20px;
        border: 2px solid #e4e7ed;
      }

      .basic-info-title {
        h2 {
          margin: 0;
          font-size: 24px;
          color: #303133;
          font-weight: 600;
        }

        .info-tags {
          margin-top: 10px;

          .el-tag {
            margin-right: 10px;
            font-size: 12px;
          }
        }
      }
    }

    .el-divider {
      margin: 0 20px;
    }

    .basic-info-grid {
      padding: 20px;

      .info-row {
        display: flex;
        flex-wrap: wrap;
        margin-bottom: 16px; /* 增加行间距 */

        .info-item {
          flex: 0 0 50%; /* 强制每行两个，各占50%宽度 */
          display: flex;
          align-items: flex-start;
          min-height: 32px;
          margin-bottom: 8px;

          .info-label {
            font-weight: bold;
            color: #606266;
            min-width: 80px; /* 固定标签宽度 */
            margin-right: 8px;
            line-height: 32px;
          }

          .info-value {
            color: #303133;
            flex: 1;
            line-height: 32px;
            word-break: break-all; /* 允许长文本换行 */
          }
        }

        /* 最后一行如果只有一个项目，让它占满整行 */
        &:last-child {
          .info-item {
            flex: 0 0 100%;
          }
        }
      }
    }
  }

  .detail-tabs-section {
    flex: 1;
    display: flex;
    flex-direction: column;

    /* 深度选择器修改标签页样式 */
    ::v-deep .el-tabs {
      flex: 1;
      display: flex;
      flex-direction: column;
      height: 100%;
      border-radius: 8px;
      overflow: hidden;

      &.el-tabs--border-card {
        border: none;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

        > .el-tabs__content {
          padding: 20px !important; /* 强制添加内边距 */
          background-color: #fff;
          flex: 1;

          .el-tab-pane {
            height: 100%;
            display: flex;
            flex-direction: column;

            .el-table {
              width: 100% !important; /* 强制宽度100% */
              flex: 1;
              border-radius: 6px;
              overflow: hidden;
              border: 1px solid #ebeef5;

              /* 表头样式 */
              .el-table__header-wrapper {
                th {
                  background-color: #f8f9fa !important;
                  color: #606266;
                  font-weight: 600;
                  padding: 12px 0;

                  .cell {
                    padding: 0 12px;
                  }
                }
              }

              /* 表格主体样式 */
              .el-table__body-wrapper {
                td {
                  padding: 10px 0;
                  border-bottom: 1px solid #ebeef5;

                  .cell {
                    padding: 0 12px;
                    line-height: 1.5;
                  }
                }

                tr:hover td {
                  background-color: #f5f7fa;
                }
              }

              /* 空数据样式 */
              .el-table__empty-block {
                min-height: 200px;
                display: flex;
                align-items: center;
                justify-content: center;
              }
            }
          }
        }

        > .el-tabs__header {
          background-color: #fff;
          border-bottom: 1px solid #e4e7ed;
          margin: 5px;

          .el-tabs__nav-wrap {
            padding: 0 20px;

            .el-tabs__item {
              padding: 0 20px;
              height: 40px;
              line-height: 40px;
              border-radius: 4px 4px 0 0;
              margin-right: 4px;

              &.is-active {
                background-color: #409eff;
                color: #fff;
                border: 1px solid #409eff;
              }
            }
          }
        }
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .person-detail-container {
    padding: 15px;

    .basic-info-section {
      .basic-info-grid {
        padding: 15px;

        .info-row {
          .info-item {
            flex: 0 0 100%; /* 小屏幕下改为单列 */
          }
        }
      }
    }

    .detail-tabs-section {
      ::v-deep .el-tabs.el-tabs--border-card {
        > .el-tabs__content {
          padding: 15px !important;
        }

        > .el-tabs__header .el-tabs__nav-wrap {
          padding: 0 15px;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .person-detail-container {
    padding: 10px;

    .basic-info-section {
      margin-bottom: 15px;

      .basic-info-header {
        padding: 15px 15px 0;
        flex-direction: column;
        text-align: center;

        .el-avatar {
          margin-right: 0;
          margin-bottom: 10px;
        }
      }

      .basic-info-grid {
        padding: 15px 10px;
      }
    }

    .detail-tabs-section {
      ::v-deep .el-tabs.el-tabs--border-card {
        > .el-tabs__content {
          padding: 10px !important;
        }

        > .el-tabs__header {
          .el-tabs__nav-wrap {
            padding: 0 10px;
            overflow-x: auto;

            .el-tabs__item {
              padding: 0 15px;
              font-size: 13px;
              white-space: nowrap;
            }
          }
        }
      }
    }
  }
}

/* 滚动条美化 */
::v-deep .el-table__body-wrapper {
  &::-webkit-scrollbar {
    width: 6px;
    height: 6px;
  }

  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
  }
}
</style>
