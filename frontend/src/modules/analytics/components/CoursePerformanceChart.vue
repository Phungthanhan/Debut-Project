<template>
  <div ref="chartRef" style="width: 100%; height: 350px;"></div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted, markRaw } from 'vue';
import * as echarts from 'echarts';

const props = defineProps<{ metrics: any[] }>();
const chartRef = ref<HTMLElement | null>(null);
let myChart: echarts.ECharts | null = null;

const initChart = () => {
  if (!chartRef.value || !props.metrics || props.metrics.length === 0) return;

  // Lấy dữ liệu an toàn (Dù Backend trả chữ hoa hay chữ thường đều bắt được)
  // BỎ dùng .reverse() để tránh lỗi Infinite Loop của Vue Proxy
  const courseNames = props.metrics.map(m => {
    const title = m.courseTitle || m.coursetitle || 'Chưa có tên';
    return title.length > 20 ? title.substring(0, 20) + '...' : title;
  });
  
  const totalUsers = props.metrics.map(m => m.totalActiveUsers || m.totalactiveusers || 0);
  const completedUsers = props.metrics.map(m => m.totalCompleted || m.totalcompleted || 0);
  const pendingUsers = totalUsers.map((total, i) => total - completedUsers[i]);

  if (!myChart) {
    myChart = markRaw(echarts.init(chartRef.value));
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e2e8f0',
      textStyle: { color: '#1e293b' },
      padding: 12,
      formatter: function (params: any) {
        const title = params[0].name;
        const completed = params[0].value;
        const pending = params[1].value;
        const total = completed + pending;
        const percent = total > 0 ? Math.round((completed / total) * 100) : 0;
        
        return `
          <div class="font-bold text-gray-800 border-b border-gray-200 pb-2 mb-2">${title}</div>
          <div class="flex justify-between gap-4 mb-1">
            <span class="text-green-600 font-medium">● Hoàn thành:</span> 
            <span class="font-bold">${completed} người</span>
          </div>
          <div class="flex justify-between gap-4 mb-2">
            <span class="text-gray-400 font-medium">● Đang/Chưa học:</span> 
            <span class="font-bold">${pending} người</span>
          </div>
          <div class="pt-2 border-t border-gray-200 text-sm">
            Tỷ lệ hoàn thành: <span class="font-black text-blue-600">${percent}%</span>
          </div>
        `;
      }
    },
    legend: { data: ['Đã hoàn thành', 'Chưa hoàn thành'], bottom: 0, icon: 'circle' },
    grid: { left: '3%', right: '12%', bottom: '10%', top: '5%', containLabel: true },
    xAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } } },
    yAxis: { 
      type: 'category', 
      data: courseNames,
      inverse: true, // Dùng Echarts để lật ngược thứ tự thay vì mutate mảng
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#334155', fontWeight: '500' }
    },
    series: [
      {
        name: 'Đã hoàn thành',
        type: 'bar',
        stack: 'total',
        barWidth: 24,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#3b82f6' }, { offset: 1, color: '#60a5fa' }])
        },
        label: { show: true, position: 'inside', formatter: '{c}', color: '#fff', fontWeight: 'bold' },
        data: completedUsers
      },
      {
        name: 'Chưa hoàn thành',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#f1f5f9', borderRadius: [0, 4, 4, 0] },
        label: {
          show: true,
          position: 'right',
          formatter: function(params: any) {
             const idx = params.dataIndex;
             const total = totalUsers[idx];
             const comp = completedUsers[idx];
             if(total === 0) return '';
             const percent = Math.round((comp / total) * 100);
             return `{percentStyle|${percent}%}`;
          },
          rich: { percentStyle: { color: '#3b82f6', fontWeight: 'bold', fontSize: 13 } }
        },
        data: pendingUsers
      }
    ]
  };

  myChart.setOption(option);
};

onMounted(() => {
  initChart();
  window.addEventListener('resize', () => myChart?.resize());
});

watch(() => props.metrics, () => {
  setTimeout(() => initChart(), 100);
}, { deep: true });

onUnmounted(() => {
  window.removeEventListener('resize', () => myChart?.resize());
  myChart?.dispose();
});
</script>