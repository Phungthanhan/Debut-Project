<template>
  <div class="chart-card">
    <h4>{{ title }}</h4>
    <canvas ref="canvas"></canvas>
  </div>
</template>
<script setup>
import { onMounted, ref } from "vue";
import Chart from "chart.js/auto";
const props = defineProps({
  title: { type: String, default: "Tỷ lệ học viên" },
  data: { type: Object, default: () => ({ labels: [], datasets: [] }) },
});
const canvas = ref(null);
let chart = null;
onMounted(() => {
  if (canvas.value) {
    chart = new Chart(canvas.value.getContext("2d"), {
      type: "doughnut",
      data: props.data,
      options: {
        responsive: true,
        plugins: { legend: { position: "bottom" } },
      },
    });
  }
});
</script>

<style scoped>
.chart-card {
  padding: var(--space-md);
  background: white;
  border-radius: 12px;
  box-shadow: var(--card-shadow);
}
</style>
