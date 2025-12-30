<template>
  <div class="person-relation">
    <!-- 控制面板 -->
    <div class="control-panel">
      <el-card shadow="hover">
        <div class="controls">
          <!-- 布局选择 -->
          <el-select v-model="layoutType" size="small" placeholder="选择布局">
            <el-option label="力导向布局" value="force" />
            <el-option label="圆形布局" value="circular" />
            <el-option label="径向布局" value="radial" />
          </el-select>

          <!-- 筛选条件 -->
          <el-select
            v-model="relationFilter"
            multiple
            size="small"
            placeholder="筛选关系类型"
          >
            <el-option label="婚姻关系" value="marriage" />
            <el-option label="车辆共享" value="vehicle" />
            <el-option label="同住记录" value="accommodation" />
            <el-option label="出国重叠" value="travel" />
          </el-select>

          <!-- 分析工具 -->
          <el-button-group size="small">
            <el-button @click="applyLayout">应用布局</el-button>
            <el-button @click="resetView">重置视图</el-button>
            <el-button @click="exportImage">导出图片</el-button>
          </el-button-group>
        </div>
      </el-card>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-progress
        type="circle"
        :percentage="progress"
        :status="progressStatus"
      />
      <p class="loading-text">{{ loadingText }}</p>
    </div>

    <!-- 人员不足提示 -->
    <div v-else-if="personIds.length < 2" class="empty-container">
      <el-empty description="请至少选择两个人进行关系分析">
        <el-button type="primary" @click="navigateToPersonSelection"
          >去选择人员</el-button
        >
      </el-empty>
    </div>

    <!-- 分析结果展示 -->
    <div v-else>
      <!-- 摘要信息 -->
      <el-alert
        :title="`分析完成，共发现 ${summary.marriageCount} 条婚姻关系，${summary.vehicleCount} 条车辆共享，${summary.accommodationCount} 条同住记录，${summary.travelCount} 条出国重叠记录`"
        type="success"
        show-icon
        :closable="false"
        class="summary-alert"
      />

      <!-- 标签页展示 -->
      <el-tabs
        v-model="activeTab"
        type="border-card"
        class="analysis-tabs"
        :lazy="false"
      >
        <!-- 婚姻关系 -->
        <el-tab-pane label="婚姻关系" name="marriage">
          <h3 class="tab-title">婚姻关系分析</h3>
          <div
            class="graph-view-container"
            ref="marriageGraphContainer"
            style="width: 100%; height: 600px"
          ></div>
        </el-tab-pane>

        <!-- 车辆共享 -->
        <el-tab-pane label="车辆共享" name="vehicle">
          <h3 class="tab-title">车辆共享分析</h3>
          <div
            class="graph-view-container"
            ref="vehicleGraphContainer"
            style="width: 100%; height: 600px"
          ></div>
        </el-tab-pane>

        <!-- 同住酒店 -->
        <el-tab-pane label="同住酒店" name="accommodation">
          <h3 class="tab-title">同住酒店分析</h3>
          <div
            class="graph-view-container"
            ref="accommodationGraphContainer"
            style="width: 100%; height: 600px"
          ></div>
        </el-tab-pane>

        <!-- 出国记录 -->
        <el-tab-pane label="出国记录" name="travel">
          <h3 class="tab-title">出国记录分析</h3>
          <div
            class="graph-view-container"
            ref="travelGraphContainer"
            style="width: 100%; height: 600px"
          ></div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 详情面板 -->
    <el-drawer
      v-model="detailVisible"
      title="关系详情"
      :size="400"
      append-to-body
    >
      <div v-if="selectedNode" class="node-detail">
        <h3>{{ selectedNode.label }}</h3>
        <el-divider />
        <div class="detail-item">
          <span class="label">人员ID:</span>
          <span>{{ selectedNode.id }}</span>
        </div>
        <div class="detail-item">
          <span class="label">风险等级:</span>
          <el-tag :type="getRiskTagType(selectedNode.riskLevel)">
            {{ selectedNode.riskLevel || "未知" }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">关联人数:</span>
          <span>{{ selectedNode.degree }}</span>
        </div>
        <div class="detail-item">
          <span class="label">关联关系:</span>
          <div class="relations">
            <el-tag
              v-for="rel in selectedNodeRelations"
              :key="rel.id"
              :type="getRelationTagType(rel.type)"
              class="relation-tag"
            >
              {{ getRelationLabel(rel.type) }}: {{ rel.target }}
            </el-tag>
          </div>
        </div>
      </div>

      <div v-else-if="selectedRelation" class="relation-detail">
        <h3>{{ getRelationLabel(selectedRelation.type) }}</h3>
        <el-divider />
        <div class="detail-item">
          <span class="label">关系类型:</span>
          <el-tag :type="getRelationTagType(selectedRelation.type)">
            {{ getRelationLabel(selectedRelation.type) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">关联人员:</span>
          <span
            >{{ selectedRelation.source }} ↔ {{ selectedRelation.target }}</span
          >
        </div>
        <div class="detail-item">
          <span class="label">关系强度:</span>
          <el-rate
            v-model="selectedRelation.strength"
            disabled
            :max="5"
            show-score
            text-color="#ff9900"
          />
        </div>
        <div v-if="selectedRelation.duration" class="detail-item">
          <span class="label">持续时间:</span>
          <span>{{ selectedRelation.duration }}天</span>
        </div>
        <div v-if="selectedRelation.startDate" class="detail-item">
          <span class="label">开始时间:</span>
          <span>{{ selectedRelation.startDate | dateFormat }}</span>
        </div>
        <div v-if="selectedRelation.endDate" class="detail-item">
          <span class="label">结束时间:</span>
          <span>{{ selectedRelation.endDate | dateFormat }}</span>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import G6 from "@antv/g6";
import { unifiedRelationAnalysis } from "@/api/person";

export default {
  name: "RelationGraph",
  props: {
    personIds: {
      type: Array,
      required: true,
      default: () => [],
    },
  },
  data() {
    return {
      marriageGraph: null,
      vehicleGraph: null,
      accommodationGraph: null,
      travelGraph: null,
      layoutType: "force",
      relationFilter: ["marriage", "vehicle", "accommodation", "travel"],
      detailVisible: false,
      selectedNode: null,
      selectedRelation: null,
      selectedNodeRelations: [],
      loading: false,
      progress: 0,
      progressStatus: "success",
      loadingText: "正在分析人员关系...",
      graphData: {
        marriageRelations: [],
        vehicleRelations: [],
        accommodationRelations: [],
        travelRelations: [],
      },
      summary: {
        marriageCount: 0,
        vehicleCount: 0,
        accommodationCount: 0,
        travelCount: 0,
      },
      activeTab: "marriage",
    };
  },
  watch: {
    personIds: {
      immediate: true,
      handler(newVal) {
        if (newVal.length >= 2) {
          this.handleAnalysis();
        }
      },
    },
    layoutType() {
      this.applyLayout();
    },
    relationFilter() {
      // 如果你有全局 renderGraph 方法，可以调用；保留原名调用以兼容你其他逻辑
      if (typeof this.renderGraph === "function") {
        try {
          this.renderGraph();
        } catch (e) {
          // ignore if not applicable
        }
      }
    },
    // 保留你原有的 activeTab watcher（会在页面切换时初始化并渲染）
    activeTab(newTab) {
      console.log("切换标签页:", newTab);
      this.$nextTick(() => {
        const graph = this[`${newTab}Graph`];
        if (!graph) {
          console.log(`${newTab} 图未初始化，开始初始化`);
          this.initGraphForTab(newTab);
        }
        this.renderGraphForTab(newTab);
      });
    },
  },
  methods: {
    // 初始化图谱（只在 tab 激活后且容器可见时执行）
    initGraphForTab(tabName) {
      console.log(`初始化图谱: ${tabName}`);
      if (this[`${tabName}Graph`]) return;

      const container = this.$refs[`${tabName}GraphContainer`];
      if (!container) {
        console.warn(`${tabName} 容器未找到，稍后重试`);
        setTimeout(() => this.initGraphForTab(tabName), 300);
        return;
      }

      // 等待容器显示后再初始化（ElementUI tab 初始是 display:none）
      const waitUntilVisible = () => {
        const rect = container.getBoundingClientRect();
        if (
          rect.width > 0 &&
          rect.height > 0 &&
          container.offsetParent !== null
        ) {
          // 创建图
          this[`${tabName}Graph`] = new G6.Graph({
            container,
            width: rect.width,
            height: rect.height,
            layout: {
              type: this.layoutType,
              preventOverlap: true,
              linkDistance: 150,
              ...this.getLayoutConfig(),
            },
            defaultNode: {
              type: "circle",
              size: 30,
              style: { fill: "#f0f2f5", stroke: "#ccc" },
              labelCfg: { position: "center", style: { fontSize: 12 } },
            },
            defaultEdge: {
              type: "line",
              style: { stroke: "#aaa", lineWidth: 2 },
              labelCfg: {
                autoRotate: true,
                refY: 15,
                style: {
                  fontSize: 10,
                  background: { fill: "#fff", padding: [2, 4] },
                },
              },
            },
            modes: { default: ["drag-canvas", "zoom-canvas", "drag-node"] },
          });

          this[`${tabName}Graph`].on("node:click", this.handleNodeClick);
          this[`${tabName}Graph`].on("edge:click", this.handleEdgeClick);

          console.log(`${tabName} 图谱实例创建成功`);
          this.renderGraphForTab(tabName);
        } else {
          // 每 200ms 检查一次容器是否显示
          setTimeout(waitUntilVisible, 200);
        }
      };

      waitUntilVisible();
    },
    getRandomColor() {
      const colors = [
        "#FF6B6B",
        "#6BCB77",
        "#4D96FF",
        "#FFD93D",
        "#FF8C00",
        "#9B59B6",
        "#1ABC9C",
        "#E74C3C",
        "#2ECC71",
        "#3498DB",
        "#F1C40F",
      ];
      return colors[Math.floor(Math.random() * colors.length)];
    },
    // 初始化图谱
    initGraphForTab_old(tabName) {
      console.log(`初始化图谱: ${tabName}`);
      // 如果已经初始化，则跳过
      if (this[`${tabName}Graph`]) return;

      const container = this.$refs[`${tabName}GraphContainer`];
      if (!container) {
        console.warn(`未找到${tabName}的图谱容器，延迟重试...`);
        // 如果容器暂未挂载，稍后重试
        setTimeout(() => {
          const retry = this.$refs[`${tabName}GraphContainer`];
          if (retry) {
            this.initGraphForTab(tabName);
          } else {
            console.error(`${tabName} 图表容器仍未找到`);
          }
        }, 500);
        return;
      }

      // 确保容器有尺寸
      container.style.width = "100%";
      container.style.height = container.style.height || "600px";
      container.style.display = "block";
      container.style.minHeight = "300px";

      // 强制 reflow（帮助浏览器计算尺寸）
      // eslint-disable-next-line
      const _ = container.offsetHeight;

      const width = container.clientWidth || 800;
      const height = container.clientHeight || 500;

      console.log(`${tabName} 图容器尺寸:`, width, height);

      // 初始化G6图谱
      this[`${tabName}Graph`] = new G6.Graph({
        container: container,
        width: width,
        height: height,
        modes: {
          default: ["drag-canvas", "zoom-canvas", "drag-node"],
        },
        defaultNode: {
          type: "circle",
          size: 30,
          style: {
            fill: "#f0f2f5",
            stroke: "#ccc",
          },
          labelCfg: {
            position: "bottom",
            style: {
              fontSize: 12,
            },
          },
        },
        defaultEdge: {
          type: "line",
          style: {
            stroke: "#aaa",
            lineWidth: 2,
          },
          labelCfg: {
            autoRotate: true,
            style: {
              fontSize: 10,
              background: {
                fill: "#ffffff",
                padding: [2, 4, 2, 4],
                radius: 2,
              },
            },
          },
        },
        layout: {
          type: this.layoutType,
          preventOverlap: true,
          linkDistance: 150,
          ...this.getLayoutConfig(),
        },
      });

      // 添加事件监听
      this[`${tabName}Graph`].on("node:click", this.handleNodeClick);
      this[`${tabName}Graph`].on("edge:click", this.handleEdgeClick);

      console.log(`${tabName} 图谱实例创建完成`);
    },

    // 执行分析
    async handleAnalysis() {
      if (this.personIds.length < 2) return;

      this.loading = true;
      this.progress = 0;
      this.progressStatus = "success";
      this.loadingText = "正在分析人员关系...";

      console.log("开始分析:", this.personIds);

      try {
        // 调用统一分析接口
        const response = await unifiedRelationAnalysis(this.personIds);
        this.graphData = response.data;

        // 更新摘要信息
        this.summary = {
          marriageCount: this.graphData.marriageRelations.length,
          vehicleCount: this.graphData.vehicleRelations.length,
          accommodationCount: this.graphData.accommodationRelations.length,
          travelCount: this.graphData.travelRelations.length,
        };

        console.log("分析结果:", this.summary);

        // 初始化当前激活标签页的图谱
        this.$nextTick(() => {
          // 等待 DOM 挂载后再执行
          setTimeout(() => {
            console.log(
              "分析完成，开始初始化并渲染当前标签页:",
              this.activeTab
            );
            this.initGraphForTab(this.activeTab);
            this.renderGraphForTab(this.activeTab);
          }, 500); // 初次延迟
        });

        console.log("graphData:", this.graphData);
        console.log("refs:", this.$refs);
        console.log("activeTab:", this.activeTab);
      } catch (error) {
        console.error("分析失败", error);
        this.progressStatus = "exception";
        this.loadingText = "分析失败: " + (error.message || error);
      } finally {
        this.progress = 100;
        setTimeout(() => {
          this.loading = false;
        }, 500);
      }
    },
    /**
     * 等待容器尺寸稳定（连续两次读到相同非 0 宽高），最多尝试 maxRetries 次
     * 返回 Promise< { width, height } >
     */
    waitForStableSize(container, maxRetries = 20, interval = 80) {
      return new Promise((resolve, reject) => {
        if (!container) return reject(new Error("container not found"));
        let lastW = 0,
          lastH = 0;
        let tries = 0;

        const check = () => {
          const rect = container.getBoundingClientRect();
          const w = Math.round(rect.width);
          const h = Math.round(rect.height);

          // 如果宽高都大于0且和上次相等，认为稳定
          if (w > 0 && h > 0 && w === lastW && h === lastH) {
            return resolve({ width: w, height: h });
          }

          lastW = w;
          lastH = h;
          tries += 1;
          if (tries > maxRetries) {
            // 超时也返回当前读数（尽量不要拒绝）
            if (w > 0 && h > 0) return resolve({ width: w, height: h });
            return reject(new Error("container size not stable"));
          }
          setTimeout(check, interval);
        };

        // 立即开始检查两次以建立基线
        check();
      });
    },

    // 渲染图谱数据（切换 tab 时也会调用）
    renderGraphForTab(tabName) {
      console.log("渲染图谱:", tabName);
      const graph = this[`${tabName}Graph`];
      if (!graph) {
        console.warn(`${tabName} 图谱未初始化`);
        return;
      }

      const data = this.convertToGraphData(
        this.graphData[`${tabName}Relations`] || [],
        tabName
      );
      if (!data.nodes.length) {
        console.warn(`${tabName} 没有可渲染数据`);
        graph.clear();
        return;
      }

      graph.changeData(data);
      // 强制刷新尺寸（容器可见时）
      this.$nextTick(() => {
        const container = this.$refs[`${tabName}GraphContainer`];
        if (container && container.offsetParent !== null) {
          const rect = container.getBoundingClientRect();
          if (rect.width > 0 && rect.height > 0) {
            graph.changeSize(rect.width, rect.height);
          }
        }

        // 稳定显示 + 居中
        setTimeout(() => {
          graph.refresh();
          graph.fitView(20);
        }, 100);
      });
    },
    renderGraphForTab_old(tabName) {
      console.log("开始渲染图谱:", tabName);
      const graph = this[`${tabName}Graph`];
      if (!graph) {
        console.warn(`${tabName}的图谱未初始化`);
        return;
      }

      const data = this.convertToGraphData(
        this.graphData[`${tabName}Relations`],
        tabName
      );
      console.log("转换后的数据:", data);

      if (!data.nodes.length) {
        console.warn(`没有${tabName}数据可渲染`);
        return;
      }

      graph.data(data);
      graph.render();
      graph.fitView();

      // 确认容器尺寸并调整
      this.$nextTick(() => {
        const container = this.$refs[`${tabName}GraphContainer`];
        if (container) {
          const rect = container.getBoundingClientRect();
          if (rect.width && rect.height) {
            // 调整图大小
            try {
              graph.changeSize(rect.width, rect.height);
              console.log(`${tabName} 图尺寸调整为:`, rect.width, rect.height);
              setTimeout(() => {
                if (this.graphInstances[tabKey]) {
                  console.log(`${tabKey} 执行 fitView() 调整居中`);
                  this.graphInstances[tabKey].fitView(20); // 保留一点边距，数字越大边距越宽
                }
              }, 500);
            } catch (e) {
              console.warn(`${tabName} changeSize 调用失败:`, e);
            }
          } else {
            console.warn(`${tabName} 容器尺寸为 0，等待重绘`);
            // 如果容器仍然为 0，延后重试
            setTimeout(() => {
              this.renderGraphForTab(tabName);
            }, 1000);
          }
        } else {
          console.warn(`${tabName} 容器未找到 (render 后)`);
        }
      });
    },

    // 转换数据为图谱格式
    convertToGraphData(relations, type) {
      const nodesMap = new Map();
      const edges = [];

      relations.forEach((rel) => {
        // 添加节点
        if (!nodesMap.has(rel.personA)) {
          nodesMap.set(rel.personA, {
            id: rel.personA,
            label: rel.personA,
            riskLevel: this.getRandomRiskLevel(),
          });
        }

        if (!nodesMap.has(rel.personB)) {
          nodesMap.set(rel.personB, {
            id: rel.personB,
            label: rel.personB,
            riskLevel: this.getRandomRiskLevel(),
          });
        }

        // 添加边
        edges.push({
          source: rel.personA,
          target: rel.personB,
          label: this.getRelationLabel(type),
          type: type,
          // 根据不同类型添加特定属性
          ...(type === "marriage"
            ? {
                registrationDate: rel.registrationDate,
                registrationUnit: rel.registrationUnit,
              }
            : {}),
          ...(type === "vehicle"
            ? {
                sharedVehicleCount: rel.sharedVehicleCount,
                sharedPlates: rel.sharedPlates,
              }
            : {}),
          ...(type === "accommodation"
            ? {
                hotelName: rel.hotelName,
                roomA: rel.roomA,
                roomB: rel.roomB,
                personACheckin: rel.personACheckin,
                personACheckout: rel.personACheckout,
                personBCheckin: rel.personBCheckin,
                personBCheckout: rel.personBCheckout,
                overlapStart: rel.overlapStart,
                overlapEnd: rel.overlapEnd,
                overlapDays: rel.overlapDays,
                sameRoom: rel.sameRoom,
              }
            : {}),
          ...(type === "travel"
            ? {
                country: rel.country,
                personADepart: rel.personADepart,
                personAReturn: rel.personAReturn,
                personBDepart: rel.personBDepart,
                personBReturn: rel.personBReturn,
                overlapStart: rel.overlapStart,
                overlapEnd: rel.overlapEnd,
                overlapDays: rel.overlapDays,
              }
            : {}),
        });
      });

      // 计算节点度数
      const nodes = Array.from(nodesMap.values());
      nodes.forEach((node) => {
        node.degree = edges.filter(
          (e) => e.source === node.id || e.target === node.id
        ).length;

        // 根据度数调整节点大小
        node.size = 30 + Math.min(30, node.degree * 5);
      });
      // // 为节点和边添加随机颜色
      // nodes.forEach((node) => {
      //   node.style = {
      //     fill: getRandomColor(),
      //     stroke: "#999",
      //     lineWidth: 2,
      //   };
      // });

      // edges.forEach((edge) => {
      //   edge.style = {
      //     stroke: getRandomColor(),
      //     lineWidth: 2,
      //   };
      // });

      return { nodes, edges };
    },

    // 应用布局
    applyLayout() {
      // 更新所有图谱的布局
      ["marriage", "vehicle", "accommodation", "travel"].forEach((tabName) => {
        const graph = this[`${tabName}Graph`];
        if (graph) {
          graph.updateLayout({
            type: this.layoutType,
            preventOverlap: true,
            linkDistance: 150,
            nodeSpacing: 30,
            ...this.getLayoutConfig(),
          });
        }
      });
    },

    // 获取布局配置
    getLayoutConfig() {
      switch (this.layoutType) {
        case "circular":
          return { radius: 200, divisions: 1, ordering: "degree" };
        case "radial":
          return { focusNode: "node1", unitRadius: 50 };
        default:
          return {};
      }
    },

    // 重置视图
    resetView() {
      // 重置所有图谱的视图
      ["marriage", "vehicle", "accommodation", "travel"].forEach((tabName) => {
        const graph = this[`${tabName}Graph`];
        if (graph) {
          graph.fitView();
          graph.translate(0, 0);
          graph.zoom(1);
        }
      });
    },

    // 导出图片
    exportImage() {
      const graph = this[`${this.activeTab}Graph`];
      if (!graph) return;

      graph.downloadFullImage("关系图谱", "image/png", {
        backgroundColor: "#fff",
        padding: 20,
      });
    },

    // 节点点击事件
    handleNodeClick(e) {
      const node = e.item;
      this.selectedNode = node.getModel();
      this.selectedRelation = null;

      // 收集与节点相关的边
      const graph = this[`${this.activeTab}Graph`];
      if (!graph) return;

      this.selectedNodeRelations = graph
        .getEdges()
        .filter((edge) => {
          const model = edge.getModel();
          return (
            model.source === this.selectedNode.id ||
            model.target === this.selectedNode.id
          );
        })
        .map((edge) => {
          const model = edge.getModel();
          return {
            id: model.id,
            type: model.type,
            target:
              model.source === this.selectedNode.id
                ? model.target
                : model.source,
          };
        });

      // 显示详情面板
      this.detailVisible = true;
    },

    // 边点击事件
    handleEdgeClick(e) {
      const edge = e.item;
      this.selectedRelation = edge.getModel();
      this.selectedNode = null;

      // 显示详情面板
      this.detailVisible = true;
    },

    // 导航到人员选择
    navigateToPersonSelection() {
      this.$emit("navigate-to-person");
    },

    // 获取随机风险等级
    getRandomRiskLevel() {
      const levels = ["高危", "中危", "低危"];
      return levels[Math.floor(Math.random() * levels.length)];
    },

    // 获取关系标签
    getRelationLabel(type) {
      const labels = {
        marriage: "婚姻关系",
        vehicle: "车辆共享",
        accommodation: "同住记录",
        travel: "出国重叠",
      };
      return labels[type] || type;
    },

    // 获取关系标签类型
    getRelationTagType(type) {
      const types = {
        marriage: "danger",
        vehicle: "primary",
        accommodation: "success",
        travel: "warning",
      };
      return types[type] || "info";
    },

    // 获取风险标签类型
    getRiskTagType(level) {
      const types = {
        高危: "danger",
        中危: "warning",
        低危: "success",
      };
      return types[level] || "info";
    },
  },
  filters: {
    dateFormat(value) {
      if (!value) return "";
      return new Date(value).toLocaleDateString();
    },
    datetimeFormat(value) {
      if (!value) return "";
      return new Date(value).toLocaleString();
    },
  },
  beforeDestroy() {
    // 销毁所有图谱实例
    ["marriage", "vehicle", "accommodation", "travel"].forEach((tabName) => {
      const graph = this[`${tabName}Graph`];
      if (graph) {
        graph.destroy();
      }
    });
  },
  // 新增：watch activeTab，tab 切换可见后强制刷新图谱（放在组件选项末尾以确保方法存在）
  created() {
    // 这里不直接 watch，因为我们需要在实例方法可用后处理；Vue 的 watch 已在 data/watch 中处理 activeTab 切换逻辑
    // 但为了确保当外部强制修改 activeTab 时也能刷新，我们在 mounted 中也额外添加一次监听器（见下）
  },
  mounted() {
    // 为保证在 tab 从 display:none -> display:block 后图能显示，额外监听 activeTab 变更（双重保险）
    this.$watch(
      "activeTab",
      (newVal) => {
        // 等 DOM 更新完成
        this.$nextTick(() => {
          setTimeout(() => {
            const container = this.$refs[`${newVal}GraphContainer`];
            const graph = this[`${newVal}Graph`];
            console.log(`🔄 watch activeTab: ${newVal}`, { container, graph });
            if (container && graph) {
              const w = container.clientWidth;
              const h = container.clientHeight;
              console.log(`${newVal} 容器尺寸（watch）:`, w, h);
              try {
                graph.changeSize(w || 800, h || 600);
              } catch (e) {
                console.warn("graph.changeSize 异常:", e);
              }
              try {
                graph.refresh();
                graph.fitView();
                console.log(`${newVal} 强制刷新完成 (watch)`);
              } catch (e) {
                console.warn("graph.refresh/fitView 异常:", e);
              }
            } else {
              console.warn(
                `${newVal} watch: container 或 graph 不存在，延迟重试`
              );
              setTimeout(() => {
                const retryContainer = this.$refs[`${newVal}GraphContainer`];
                const retryGraph = this[`${newVal}Graph`];
                if (retryContainer && retryGraph) {
                  const w2 = retryContainer.clientWidth;
                  const h2 = retryContainer.clientHeight;
                  try {
                    retryGraph.changeSize(w2 || 800, h2 || 600);
                    retryGraph.refresh();
                    retryGraph.fitView();
                    console.log(`${newVal} 强制刷新完成 (watch retry)`);
                  } catch (e) {
                    console.warn("retry graph 操作异常:", e);
                  }
                } else {
                  console.warn(
                    `${newVal} watch retry: 仍未找到 container 或 graph`
                  );
                }
              }, 300);
            }
          }, 300);
        });
      },
      { immediate: false }
    );
  },
};
</script>

<style scoped>
.person-relation {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.control-panel {
  margin-bottom: 15px;
}

.controls {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.loading-text {
  margin-top: 20px;
  font-size: 16px;
  color: #606266;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.summary-alert {
  margin-bottom: 20px;
}

.analysis-tabs {
  margin-top: 20px;
}

.tab-title {
  margin-bottom: 15px;
  color: #409eff;
  padding-left: 15px;
  border-left: 4px solid #409eff;
}

.graph-view-container {
  position: relative !important;
  width: 100% !important;
  height: 600px !important;
  min-height: 300px !important;
  background-color: #ffffff !important;
  border: 1px solid #e0e0e0 !important;
  overflow: visible !important;
  display: block !important;
  z-index: 5 !important;
}

/* 确保 G6 的 canvas 在上层 */
.graph-view-container canvas {
  position: relative !important;
  z-index: 99 !important;
  background-color: #ffffff !important;
  display: block !important;
}

/* 强制让当前激活的 tab-pane 可见 */
.el-tab-pane[aria-hidden="false"] {
  display: block !important;
  opacity: 1 !important;
  visibility: visible !important;
}

/* 防止 tab 内容裁剪掉图 */
.el-tabs__content {
  overflow: visible !important;
}

/* 避免 ElementPlus 默认阴影遮盖 canvas */
.el-card,
.el-tabs__content {
  background-color: #ffffff !important;
}
.node-detail,
.relation-detail {
  padding: 0 20px;
}

.detail-item {
  margin-bottom: 15px;
}

.label {
  display: inline-block;
  width: 80px;
  color: #606266;
  font-weight: bold;
}

.relations {
  margin-top: 10px;
}

.relation-tag {
  margin-right: 5px;
  margin-bottom: 5px;
}
.relation-graph-container {
  position: relative;
  width: 100%;
  height: 600px;
  min-height: 300px;
  background-color: #ffffff; /* 背景改为白色，确保节点线条可见 */
  overflow: hidden;
}

.relation-graph-container canvas {
  background-color: #ffffff !important;
  display: block;
}

/* 如果图谱在暗色区域内 */
.el-tab-pane {
  background-color: #ffffff;
}

/* 确保 G6 节点层级显示在最上层 */
canvas {
  z-index: 10;
  position: relative;
}
/* 图谱容器必须有背景色和高度，否则 G6 渲染透明 */
.relation-graph-container {
  position: relative;
  width: 100%;
  height: 600px;
  background-color: #ffffff !important;
  overflow: hidden;
  border: 1px solid #e0e0e0;
}

/* canvas 必须显示在上层，否则会被 el-tabs 的样式遮住 */
.relation-graph-container canvas {
  position: relative !important;
  z-index: 99 !important;
  background-color: #ffffff !important;
  display: block !important;
}

/* 强制让当前激活的 tab-pane 显示 */
.el-tab-pane[aria-hidden="false"] {
  display: block !important;
  opacity: 1 !important;
  visibility: visible !important;
}

/* 防止 el-tab-content 设置 overflow 导致 canvas 裁剪 */
.el-tabs__content {
  overflow: visible !important;
}
</style>
