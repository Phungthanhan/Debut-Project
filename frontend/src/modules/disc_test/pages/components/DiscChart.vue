<script setup lang="ts">
import { computed } from 'vue';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js';
import { Line } from 'vue-chartjs';

// Đăng ký các thành phần của Chart.js
ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend);

const props = defineProps<{
  chartScores: Record<string, number>; // Dữ liệu từ API
}>();

// Biến đổi dữ liệu API thành dạng Chart.js hiểu
// API trả về: graph1_D, graph1_I... -> Cần gom lại
const chartData = computed(() => {
  const scores = props.chartScores || {};
  return {
    labels: ['D', 'I', 'S', 'C'], // Trục hoành
    datasets: [
      {
        label: 'Biểu đồ 1 (Hành vi công chúng)', // Graph 1: Most
        data: [scores.graph1_D || 0, scores.graph1_I || 0, scores.graph1_S || 0, scores.graph1_C || 0],
        borderColor: '#3B82F6', // Blue
        backgroundColor: '#3B82F6',
        tension: 0.2
      },
      {
        label: 'Biểu đồ 2 (Hành vi áp lực)', // Graph 2: Least
        data: [scores.graph2_D || 0, scores.graph2_I || 0, scores.graph2_S || 0, scores.graph2_C || 0],
        borderColor: '#EF4444', // Red
        backgroundColor: '#EF4444',
        tension: 0.2
      },
      {
        label: 'Biểu đồ 3 (Hành vi bản năng)', // Graph 3: Diff
        data: [scores.graph3_D || 0, scores.graph3_I || 0, scores.graph3_S || 0, scores.graph3_C || 0],
        borderColor: '#10B981', // Green
        backgroundColor: '#10B981',
        tension: 0.2
      }
    ]
  };
});

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  scales: {
    y: {
      beginAtZero: true,
      //max: 100, // Hoặc max theo thang điểm của bạn (ví dụ 28)
      grid: { color: '#f3f4f6' }
    }
  },
  plugins: {
    legend: { position: 'bottom' as const }
  }
};
</script>

<template>
  <div class="h-[300px] w-full bg-white p-4 rounded-xl border border-gray-100 shadow-sm">
    <Line :data="chartData" :options="chartOptions" />
  </div>
</template>