<template>
  <div :class="['chart-card', { compact }]">
    <div class="header">
      <h4 class="title">{{ title }}</h4>
    </div>

    <canvas ref="canvas"></canvas>

    <div v-if="isEmpty" class="empty">
      Không có dữ liệu
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import Chart from 'chart.js/auto'

const props = defineProps({
  title: {
    type: String,
    default: 'Doanh thu theo tháng'
  },
  data: {
    type: Object,
    required: true
  },
  compact: {
    type: Boolean,
    default: false
  }
})

const canvas = ref(null)
let chartInstance = null

const isEmpty = computed(() => {
  return !props.data?.labels || props.data.labels.length === 0
})

onMounted(() => {
  if (!canvas.value || isEmpty.value) return

  chartInstance = new Chart(canvas.value.getContext('2d'), {
    type: 'line',
    data: props.data,
    options: {
      responsive: true,
      plugins: {
        legend: {
          position: 'bottom'
        },
        tooltip: {
          mode: 'index',
          intersect: false
        }
      },
      scales: {
        y: {
          beginAtZero: true
        }
      }
    }
  })
})

watch(
  () => props.data,
  (newData) => {
    if (chartInstance && newData) {
      chartInstance.data = newData
      chartInstance.update()
    }
  },
  { deep: true }
)
</script>

<style scoped>
.chart-card{
  background:var(--color-surface);
  padding:14px;
  border-radius:12px;
  box-shadow:var(--card-shadow);
  width:100%;
}
canvas{ width:100% !important; height:320px !important; }


.chart-card.compact {
  padding: var(--space-sm);
}

.title {
  font-size: var(--fs-md);
  font-weight: var(--fw-semibold);
  margin-bottom: 8px;
}

.empty {
  text-align: center;
  color: var(--color-neutral-500);
  font-size: var(--fs-sm);
  padding: 16px 0;
}
</style>
