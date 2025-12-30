<template>
  <div class="radar-chart">
    <canvas ref="radarCanvas"></canvas>
  </div>
</template>

<script>
import Chart from "chart.js/auto";

export default {
  props: {
    scores: {
      type: Array,
      required: true,
    },
    labels: {
      type: Array,
      required: true,
    },
  },
  data() {
    return {
      chart: null,
    };
  },
  mounted() {
    this.renderChart();
  },
  watch: {
    scores() {
      this.renderChart();
    },
  },
  methods: {
    renderChart() {
      if (this.chart) {
        this.chart.destroy();
      }

      const ctx = this.$refs.radarCanvas.getContext("2d");

      this.chart = new Chart(ctx, {
        type: "radar",
        data: {
          labels: this.labels,
          datasets: [
            {
              label: "风险维度",
              data: this.scores,
              fill: true,
              backgroundColor: "rgba(64, 158, 255, 0.2)",
              borderColor: "rgba(64, 158, 255, 0.8)",
              pointBackgroundColor: "rgba(64, 158, 255, 1)",
              pointBorderColor: "#fff",
              pointHoverBackgroundColor: "#fff",
              pointHoverBorderColor: "rgba(64, 158, 255, 1)",
            },
          ],
        },
        options: {
          maintainAspectRatio: false,
          responsive: true,
          scales: {
            r: {
              min: 0,
              max: 100,
              ticks: {
                stepSize: 20,
              },
              pointLabels: {
                font: {
                  size: 12,
                },
              },
            },
          },
          plugins: {
            legend: {
              display: false,
            },
            tooltip: {
              callbacks: {
                label: function (context) {
                  return `${context.dataset.label}: ${context.raw}分`;
                },
              },
            },
          },
        },
      });
    },
  },
  beforeUnmount() {
    if (this.chart) {
      this.chart.destroy();
    }
  },
};
</script>

<style scoped>
.radar-chart {
  position: relative;
  width: 100%;
  max-width: 800px; /* ✅ 放大尺寸 */
  height: 400px; /* ✅ 放大高度 */
  /* 去掉 margin: 0 auto; ✅ 改为左对齐 */
}

.radar-chart canvas {
  width: 100% !important;
  height: 100% !important;
  display: block;
}
</style>
