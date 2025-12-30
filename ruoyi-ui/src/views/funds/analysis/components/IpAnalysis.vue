<template>
  <div class="ip-analysis-container">
    <!-- 顶部筛选区域 -->
    <div class="filter-bar">
      <el-form :inline="true" size="small">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            style="width: 300px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="stats-container">
      <div class="stat-card stat-total">
        <div class="stat-value">{{ overview.totalLogins || 0 }}</div>
        <div class="stat-label">总登录次数</div>
      </div>

      <div class="stat-card stat-counterparty">
        <div class="stat-value">{{ overview.distinctCities || 0 }}</div>
        <div class="stat-label">涉及城市数</div>
      </div>

      <div class="stat-card stat-transaction">
        <div class="stat-value">{{ overview.foreignIps || 0 }}</div>
        <div class="stat-label">境外IP数</div>
      </div>

      <div class="stat-card stat-avg">
        <div class="stat-value">{{ overview.crossProvinceLogins || 0 }}</div>
        <div class="stat-label">跨省登录次数</div>
      </div>
    </div>

    <!-- 分析内容Tabs -->
    <div class="analysis-tabs">
      <el-tabs v-model="activeAnalysisTab" @tab-click="handleTabChange">
        <el-tab-pane label="地域分布" name="geo">
          <div class="tab-content">
            <div class="map-container">
              <div id="tencentMap" style="height: 800px; width: 100%"></div>
            </div>
            <div class="top-list">
              <div class="list-header">地域登录TOP10</div>
              <div class="list-content">
                <div
                  v-for="(item, index) in geoDistribution"
                  :key="index"
                  class="list-item"
                >
                  <div class="item-name">
                    {{ item.province }}-{{ item.city }}
                  </div>
                  <div class="item-bar">
                    <div
                      class="bar-fill"
                      :style="{
                        width: (item.loginCount / maxLoginCount) * 100 + '%',
                      }"
                    ></div>
                  </div>
                  <div class="item-count">{{ item.loginCount }}次</div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="IP关联分析" name="association">
          <div class="association-container">
            <div class="filter-row">
              <span>最小共享账户数：</span>
              <el-input-number
                v-model="minSharedAccounts"
                :min="1"
                :max="10"
                size="small"
                style="width: 120px"
              />
              <el-button type="primary" size="small" @click="loadIpAssociations"
                >应用</el-button
              >
            </div>

            <el-table :data="ipAssociations" style="width: 100%" height="400">
              <el-table-column prop="ipAddress" label="IP地址" width="150">
                <template #default="{ row }">
                  <span
                    :class="{ 'foreign-ip': row.location.includes('境外') }"
                  >
                    {{ row.ipAddress }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="location" label="归属地" width="120" />
              <el-table-column prop="loginCount" label="登录次数" width="100" />
              <el-table-column
                prop="sharedAccountCount"
                label="共享账户数"
                width="120"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getSharedAccountTagType(row.sharedAccountCount)"
                  >
                    {{ row.sharedAccountCount }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="sharedAccounts" label="共享账户列表">
                <template #default="{ row }">
                  <el-popover placement="bottom" width="800" trigger="click">
                    <template #reference>
                      <el-link type="primary">{{ row.sharedAccounts }}</el-link>
                    </template>
                    <shared-account-details
                      :ip-address="[row.ipAddress]"
                      :start-time="dateRange[0]"
                      :end-time="dateRange[1]"
                    />
                  </el-popover>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="风险分析" name="risk">
          <el-table :data="riskIps" style="width: 100%" height="400">
            <el-table-column prop="ipAddress" label="IP地址" width="150" />
            <el-table-column prop="location" label="归属地" width="120" />
            <el-table-column prop="riskType" label="风险类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getRiskTagType(row.riskType)" effect="dark">
                  {{ row.riskType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="riskTag" label="风险标签" width="120" />
            <el-table-column prop="loginCount" label="登录次数" width="100" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button
                  size="mini"
                  type="warning"
                  @click="addToMonitor(row)"
                >
                  加入监控
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="明细数据" name="detail">
          <el-table
            :data="ipDetails"
            style="width: 100%"
            height="600"
            v-loading="detailsLoading"
          >
            <el-table-column prop="fundAccount" label="用户" width="300" />
            <el-table-column prop="userAccount" label="账户" width="160" />
            <el-table-column prop="loginTime" label="登录时间" width="300" />
            <el-table-column prop="ipAddress" label="IP地址" width="140" />
            <el-table-column label="归属地" width="280">
              <template #default="{ row }">
                {{ row.country }} {{ row.province }} {{ row.city }}
              </template>
            </el-table-column>
            <el-table-column prop="isp" label="运营商" width="180" />
          </el-table>

          <div class="pagination-container">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="totalDetails"
              :page-size="pageSize"
              :current-page.sync="currentPage"
              @current-change="handlePageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import {
  getIpOverview,
  getGeoDistribution,
  getIpAssociations,
  getRiskIps,
  getIpDetails,
} from "@/api/ipAnalysis";
import SharedAccountDetails from "./SharedAccountDetails.vue";

export default {
  name: "IpAnalysis",
  components: {
    SharedAccountDetails,
  },
  props: {
    selectedUsers: Array,
    selectedAccounts: Array,
    userCount: Number,
    accountCount: Number,
    caseId: Number,
  },
  data() {
    return {
      dateRange: [],
      overview: {},
      activeAnalysisTab: "geo",
      geoDistribution: [],
      maxLoginCount: 0,
      tencentMap: null,
      minSharedAccounts: 2,
      ipAssociations: [],
      riskIps: [],
      ipDetails: [],
      detailsLoading: false,
      totalDetails: 0,
      pageSize: 10,
      currentPage: 1,

      // 腾讯地图相关
      mapMarkers: [],
      mapOverlays: [],
      mapInfoWindow: null,
      mapRetryCount: 0, // 地图重试计数器
      markerLayer: null, // 标记图层
    };
  },
  mounted() {
    this.initDefaultDateRange();
    this.initComponent();
  },
  beforeDestroy() {
    // 清理腾讯地图资源
    this.cleanupMapResources();
  },
  methods: {
    // 初始化组件
    async initComponent() {
      try {
        // 确保地图API已加载
        await this.ensureMapApiLoaded();

        // 初始化腾讯地图
        this.initTencentMap();

        // 加载概览数据
        this.loadOverview();
        this.loadGeoDistribution();
      } catch (error) {
        console.error("组件初始化失败:", error);
      }
    },

    // 确保地图API已加载
    ensureMapApiLoaded() {
      return new Promise((resolve) => {
        const checkApiLoaded = () => {
          if (window.TMap) {
            resolve();
          } else {
            setTimeout(checkApiLoaded, 300);
          }
        };
        checkApiLoaded();
      });
    },

    // 初始化腾讯地图（修复版）
    initTencentMap() {
      if (!window.TMap) {
        console.error("腾讯地图API未加载");
        return;
      }

      const mapDom = document.getElementById("tencentMap");
      if (!mapDom) {
        console.error("地图容器元素未找到");
        return;
      }

      try {
        if (mapDom.clientHeight === 0 || mapDom.clientWidth === 0) {
          console.warn("地图容器尺寸为0，延迟初始化");
          setTimeout(() => this.initTencentMap(), 300);
          return;
        }

        const mapOptions = {
          center: new TMap.LatLng(34.052235, 108.243683),
          zoom: 4,
        };

        this.tencentMap = new TMap.Map(mapDom, mapOptions);

        try {
          if (TMap.NavigationControl) {
            this.tencentMap.addControl(new TMap.NavigationControl());
          } else if (TMap.Control && TMap.Control.Navigation) {
            this.tencentMap.addControl(new TMap.Control.Navigation());
          }
        } catch (e) {
          console.warn("导航控件添加失败:", e);
        }

        try {
          if (TMap.ScaleControl) {
            this.tencentMap.addControl(new TMap.ScaleControl());
          } else if (TMap.Control && TMap.Control.Scale) {
            this.tencentMap.addControl(new TMap.Control.Scale());
          }
        } catch (e) {
          console.warn("比例尺控件添加失败:", e);
        }

        // 初始化信息窗口
        this.mapInfoWindow = new TMap.InfoWindow({
          //map: this.tencentMap,
          position: new TMap.LatLng(34.052235, 108.243683),
          content: " ",
          visible: false,
        });

        window.addEventListener("resize", this.resizeMap);

        console.log("腾讯地图初始化成功");
      } catch (error) {
        console.error("腾讯地图初始化失败:", error);
        if (this.mapRetryCount < 3) {
          this.mapRetryCount++;
          setTimeout(() => this.initTencentMap(), 1000);
        } else {
          console.error("腾讯地图初始化失败，已放弃重试");
        }
      }
    },

    // 清理地图资源
    cleanupMapResources() {
      if (this.tencentMap) {
        window.removeEventListener("resize", this.resizeMap);
        this.clearMapOverlays();
        try {
          this.tencentMap.destroy();
        } catch (e) {
          console.error("地图销毁失败:", e);
        }
        this.tencentMap = null;
      }
    },

    // 地图重绘
    resizeMap() {
      if (this.tencentMap) {
        setTimeout(() => {
          this.tencentMap.resize();
          this.tencentMap.setCenter(new TMap.LatLng(34.052235, 108.243683));
        }, 300);
      }
    },

    // 1️⃣ 渲染腾讯地图
    async renderTencentMap() {
      if (!this.tencentMap) {
        console.warn("地图尚未初始化，延迟渲染...");
        setTimeout(() => this.renderTencentMap(), 500);
        return;
      }

      console.log("开始渲染腾讯地图数据");

      const data = this.geoDistribution || [];
      if (data.length === 0) return;
      if (this.markerLayer) {
        this.markerLayer.setGeometries([]);
      }

      // 初始化 MultiMarker 图层（只建一次）
      if (!this.markerLayer) {
        this.markerLayer = new TMap.MultiMarker({
          map: this.tencentMap,
          geometries: [],
        });

        // 绑定点击事件（只需绑定一次）
        this.markerLayer.on("click", (evt) => {
          const geometry = evt.geometry;
          if (
            geometry &&
            geometry.properties &&
            geometry.properties.locationData
          ) {
            const locationData = geometry.properties.locationData;
            const position = geometry.position;

            this.showInfoWindow(locationData, position);
          }
        });
      } else {
        this.markerLayer.setGeometries([]); // 正确清空
      }

      // 遍历每个城市数据
      for (const item of data) {
        await this.addMarkerWithCity(item);
      }
    },

    // 2️⃣ 添加每个城市 Marker
    async addMarkerWithCity(locationData) {
      let position;

      try {
        // 使用城市名地理编码获取坐标
        // 只用城市名，如果没有城市就用省名
        let cityName = locationData.city + "市" || locationData.province + "省";

        // 直辖市和港澳台直接用省/城市名即可
        const directCities = ["北京", "上海", "天津", "重庆", "香港", "澳门"];
        if (directCities.includes(cityName)) {
          cityName = locationData.province;
        }
        console.log("城市地址", cityName);
        position = await this.geocodeCity(cityName);
      } catch (err) {
        console.log("失败错误：", err);
        console.warn("城市坐标获取失败，使用省中心点:", locationData.province);
        const provinceCenters = {
          福建: { lat: 26.100779, lng: 119.295144 },
          广东: { lat: 23.129163, lng: 113.264435 },
          江苏: { lat: 32.060255, lng: 118.796877 },
          北京: { lat: 39.904202, lng: 116.407394 },
          香港: { lat: 22.319304, lng: 114.169361 },
          台湾: { lat: 25.03746, lng: 121.563698 },
          加利福尼亚州: { lat: 36.778259, lng: -119.417931 },
        };
        const center = provinceCenters[locationData.province] || {
          lat: 39.908823,
          lng: 116.39747,
        };
        position = center;
      }

      // 构建 MultiMarker 数据
      const markerData = {
        id: `marker-${locationData.province}-${
          locationData.city || ""
        }-${Date.now()}`,
        position: new TMap.LatLng(position.lat, position.lng),
        properties: {
          title: `${locationData.province}${
            locationData.city ? "-" + locationData.city : ""
          }`,
          count: locationData.loginCount,
          locationData: locationData, // 添加完整数据对象
        },
      };

      this.markerLayer.add([markerData]);
    },

    // 3️⃣ 城市地理编码方法
    geocodeCity(address) {
      console.log("addr", address);
      return new Promise((resolve, reject) => {
        console.log("window.TMap", window.TMap);
        console.log("TMap.service", TMap.service);
        console.log("TMap.serviceLoader", TMap.serviceLoader);

        if (!window.TMap || !TMap.service || !TMap.service.Geocoder) {
          // 尝试手动加载服务
          if (window.TMap && TMap.serviceLoader) {
            TMap.serviceLoader()
              .load(["Geocoder"])
              .then(() => {
                this.geocodeCity(address).then(resolve).catch(reject);
              })
              .catch((err) => {
                reject(new Error(`地理编码服务加载失败: ${err.message}`));
              });
            return;
          }
          reject(new Error("地理编码服务不可用"));
          return;
        }

        const geocoder = new TMap.service.Geocoder();
        geocoder
          .getLocation({ address })
          .then((result) => {
            console.log(`地理编码结果(${address}):`, result);
            if (result && result.result && result.result.location) {
              resolve(result.result.location); // {lat, lng}
            } else {
              console.error(`地理编码失败(${address}):`, result);
              reject(new Error("地理编码失败"));
            }
          })
          .catch((err) => {
            console.error(`地理编码错误(${address}):`, err);
            reject(err);
          });
      });
    },

    // 显示信息窗口
    showInfoWindow(locationData, position) {
      if (!this.tencentMap || !position) return;

      if (!this.mapInfoWindow) {
        console.warn("信息窗口未初始化，重新创建");
        this.mapInfoWindow = new TMap.InfoWindow({
          map: this.tencentMap,
          visible: false,
        });
      }
      this.mapInfoWindow.setMap(this.tencentMap);
      const content = `
        <div style="padding: 10px; max-width: 250px;">
          <h4 style="margin:0 0 10px 0; color:#333;">${locationData.province}${
        locationData.city ? "-" + locationData.city : ""
      }</h4>
          <p style="margin:5px 0; color:#666;">登录次数: <strong>${
            locationData.loginCount
          }</strong></p>
          <p style="margin:5px 0; color:#666;">IP数量: <strong>${
            locationData.ipCount || 0
          }</strong></p>
        </div>
      `;

      this.mapInfoWindow.setContent(content);
      this.mapInfoWindow.setPosition(position);
      this.mapInfoWindow.open();
    },

    // 清理地图覆盖物
    clearMapOverlays() {
      this.mapMarkers.forEach((marker) => {
        marker.setMap(null);
      });
      this.mapMarkers = [];

      if (this.mapInfoWindow) {
        this.mapInfoWindow.close();
      }
    },

    // 初始化默认日期范围
    initDefaultDateRange() {
      const end = new Date();
      const start = new Date();
      start.setDate(start.getDate() - 730); // 730天 = 2年

      this.dateRange = [
        this.formatDateForPicker(start),
        this.formatDateForPicker(end),
      ];
    },

    // 格式化日期为选择器需要的格式 (yyyy-MM-dd)
    formatDateForPicker(date) {
      if (!(date instanceof Date)) {
        console.error("formatDateForPicker received non-Date object:", date);
        return "";
      }

      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      return `${year}-${month}-${day}`;
    },

    // 格式化日期为后端需要的格式 (yyyy-MM-dd HH:mm:ss)
    formatDateForBackend(dateString, isStart) {
      if (!dateString) return "";

      // 确保日期格式正确
      const date = new Date(dateString);
      if (isNaN(date.getTime())) {
        console.error("无效的日期格式:", dateString);
        return "";
      }

      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");

      if (isStart) {
        return `${year}-${month}-${day} 00:00:00`;
      } else {
        return `${year}-${month}-${day} 23:59:59`;
      }
    },

    // 检查是否有选择
    hasSelection() {
      return this.selectedUsers.length > 0 || this.selectedAccounts.length > 0;
    },

    // 获取日期参数
    getDateParams() {
      let startTime = null;
      let endTime = null;

      if (this.dateRange && this.dateRange.length === 2) {
        // 确保日期格式正确
        startTime = this.formatDateForBackend(this.dateRange[0], true);
        endTime = this.formatDateForBackend(this.dateRange[1], false);
      } else {
        // 默认时间范围：最近2年
        const end = new Date();
        const start = new Date();
        start.setDate(start.getDate() - 730); // 730天 = 2年

        startTime = this.formatDateForBackend(start, true);
        endTime = this.formatDateForBackend(end, false);
      }

      return { startTime, endTime };
    },

    // 加载概览数据
    loadOverview() {
      if (!this.hasSelection()) {
        this.$message.warning("请先选择用户或账户");
        return;
      }

      const { startTime, endTime } = this.getDateParams();

      const params = {
        userId:
          this.selectedUsers.length > 0 ? this.selectedUsers[0].name : null,
        accountId:
          this.selectedAccounts.length > 0
            ? this.selectedAccounts[0].name
            : null,
        startTime,
        endTime,
      };

      getIpOverview(params).then((response) => {
        if (response.code === 200) {
          this.overview = response.data;
        }
      });
    },

    // 加载地域分布数据
    loadGeoDistribution() {
      if (!this.hasSelection()) {
        this.$message.warning("请先选择用户或账户");
        return;
      }

      const { startTime, endTime } = this.getDateParams();

      const params = {
        userId:
          this.selectedUsers.length > 0 ? this.selectedUsers[0].name : null,
        accountId:
          this.selectedAccounts.length > 0
            ? this.selectedAccounts[0].name
            : null,
        startTime,
        endTime,
      };

      getGeoDistribution(params).then((response) => {
        if (response.code === 200) {
          this.geoDistribution = response.data;

          // 计算最大登录次数用于进度条
          if (this.geoDistribution.length > 0) {
            this.maxLoginCount = Math.max(
              ...this.geoDistribution.map((item) => item.loginCount)
            );
          }

          // 渲染腾讯地图
          this.renderTencentMap();
        }
      });
    },

    // 加载IP关联分析数据
    loadIpAssociations() {
      if (!this.hasSelection()) {
        this.$message.warning("请先选择用户或账户");
        return;
      }

      const { startTime, endTime } = this.getDateParams();

      const params = {
        userId:
          this.selectedUsers.length > 0 ? this.selectedUsers[0].name : null,
        accountId:
          this.selectedAccounts.length > 0
            ? this.selectedAccounts[0].name
            : null,
        startTime,
        endTime,
        minSharedAccounts: this.minSharedAccounts,
      };

      getIpAssociations(params).then((response) => {
        if (response.code === 200) {
          this.ipAssociations = response.data;
        }
      });
    },

    // 加载风险IP数据
    loadRiskIps() {
      if (!this.hasSelection()) {
        this.$message.warning("请先选择用户或账户");
        return;
      }

      const { startTime, endTime } = this.getDateParams();

      const params = {
        userId:
          this.selectedUsers.length > 0 ? this.selectedUsers[0].name : null,
        accountId:
          this.selectedAccounts.length > 0
            ? this.selectedAccounts[0].name
            : null,
        startTime,
        endTime,
      };

      getRiskIps(params).then((response) => {
        if (response.code === 200) {
          this.riskIps = response.data;
        }
      });
    },

    // 加载明细数据
    loadIpDetails() {
      this.detailsLoading = true;

      const { startTime, endTime } = this.getDateParams();

      const params = {
        userId:
          this.selectedUsers.length > 0 ? this.selectedUsers[0].name : null,
        accountId:
          this.selectedAccounts.length > 0
            ? this.selectedAccounts[0].name
            : null,
        startTime,
        endTime,
        pageNum: this.currentPage,
        pageSize: this.pageSize,
      };

      getIpDetails(params)
        .then((response) => {
          if (response.code === 200) {
            this.ipDetails = response.rows;
            this.totalDetails = response.total;
          }
          this.detailsLoading = false;
        })
        .catch(() => {
          this.detailsLoading = false;
        });
    },

    // Tab切换事件
    handleTabChange(tab) {
      if (!this.hasSelection()) {
        this.$message.warning("请先选择用户或账户");
        return;
      }

      switch (tab.name) {
        case "geo":
          this.loadGeoDistribution();
          break;
        case "association":
          this.loadIpAssociations();
          break;
        case "risk":
          this.loadRiskIps();
          break;
        case "detail":
          this.loadIpDetails();
          break;
      }
    },

    // 查询按钮
    loadData() {
      this.clearMapMarkers(); // 先清空标记
      this.loadOverview();
      this.handleTabChange({ name: this.activeAnalysisTab });
    },

    // 重置筛选条件
    resetFilters() {
      this.initDefaultDateRange();
      this.minSharedAccounts = 2;
      this.currentPage = 1;
      this.loadData();
    },

    // 分页变化
    handlePageChange(page) {
      this.currentPage = page;
      this.loadIpDetails();
    },

    // 获取共享账户数标签类型
    getSharedAccountTagType(count) {
      if (count >= 5) return "danger";
      if (count >= 3) return "warning";
      return "success";
    },

    // 获取风险标签类型
    getRiskTagType(type) {
      switch (type) {
        case "境外IP":
          return "danger";
        case "代理IP":
          return "warning";
        case "IDC机房IP":
          return "info";
        default:
          return "";
      }
    },
    // 添加清空地图标记的方法
    clearMapMarkers() {
      if (this.markerLayer) {
        // 清除所有标记
        this.markerLayer.setGeometries([]);
        console.log("地图标记已清空");
      }

      // 关闭信息窗口
      if (this.mapInfoWindow) {
        this.mapInfoWindow.close();
      }
    },

    // 加入监控
    addToMonitor(row) {
      this.$confirm(`确定要将IP ${row.ipAddress} 加入监控列表吗?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$message.success(`IP ${row.ipAddress} 已加入监控列表`);
        // 这里调用加入监控的API
      });
    },
  },
};
</script>

<style scoped>
.ip-analysis-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.filter-bar {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 15px;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card.stat-counterparty {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
}

.stat-card.stat-transaction {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
  color: white;
}

.stat-card.stat-total {
  background: linear-gradient(135deg, #e67e22, #d35400);
  color: white;
}

.stat-card.stat-avg {
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
  color: white;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.analysis-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.tab-content {
  display: flex;
  height: 100%;
}

.map-container {
  flex: 1;
  padding: 10px;
}

.top-list {
  width: 30%;
  padding: 10px;
  border-left: 1px solid #ebeef5;
}

.list-header {
  font-weight: bold;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 10px;
}

.list-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.item-name {
  width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-bar {
  flex: 1;
  height: 20px;
  background: #f0f2f5;
  border-radius: 10px;
  margin: 0 10px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(to right, #1890ff, #69c0ff);
  border-radius: 10px;
  transition: width 0.5s ease;
}

.item-count {
  width: 70px;
  text-align: right;
}

.association-container {
  padding: 10px;
}

.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.filter-row > span {
  margin-right: 10px;
}

.foreign-ip {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 15px;
}

/* 腾讯地图容器样式 */
#tencentMap {
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}
</style>
