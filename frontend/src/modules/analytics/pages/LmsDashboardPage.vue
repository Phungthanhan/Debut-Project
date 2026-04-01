<template>
  <div class="p-4 md:p-8 bg-slate-50 min-h-screen">
    
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
      <div>
        <h1 class="text-2xl font-black text-gray-900 tracking-tight">Báo Cáo & Phân Tích Đào Tạo</h1>
        <p class="text-gray-500 text-sm mt-1">Theo dõi tiến độ học tập nội bộ và phát hiện các lỗ hổng kỹ năng.</p>
      </div>
      <el-button type="primary" size="large" @click="store.fetchDashboard" :loading="store.loading" class="font-bold rounded-xl shadow-md shadow-blue-200">
        <el-icon class="mr-2"><Refresh /></el-icon> ĐỒNG BỘ DỮ LIỆU
      </el-button>
    </div>

    <div v-if="store.loading && !store.data" class="py-20 flex flex-col items-center justify-center text-gray-400">
      <el-icon class="is-loading text-4xl mb-4 text-blue-500"><Loading /></el-icon>
      <p class="font-medium">Đang tổng hợp dữ liệu từ hệ thống...</p>
    </div>

    <div v-else-if="store.data" class="flex flex-col gap-6">
      <KpiCards :data="store.data" />

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2">
          <el-card shadow="sm" class="rounded-2xl border-none h-[480px] flex flex-col custom-card">
            <template #header>
              <div class="flex items-center justify-between">
                <div class="font-bold text-gray-800 text-base flex items-center gap-2">
                  <el-icon class="text-blue-500"><DataLine /></el-icon> Tiến độ Khóa học
                </div>
              </div>
            </template>
            <div class="flex-1 w-full min-h-0">
              <CoursePerformanceChart :metrics="store.data.courseMetrics" />
            </div>
          </el-card>
        </div>

        <div class="lg:col-span-1">
          <el-card shadow="sm" class="rounded-2xl border-none h-[480px] flex flex-col custom-card">
            <template #header>
              <div class="font-bold text-red-600 text-base flex items-center gap-2">
                <el-icon><WarningFilled /></el-icon> Cảnh Báo Kỹ Năng
              </div>
            </template>
            <div class="flex-1 w-full overflow-hidden">
              <SkillGapAlertTable :users="store.data.atRiskUsers" />
            </div>
          </el-card>
        </div>
      </div>
    </div>

    <div v-else class="py-20 flex flex-col items-center justify-center text-red-500">
      <el-icon class="text-5xl mb-4"><CircleCloseFilled /></el-icon>
      <h3 class="font-bold text-lg text-gray-800 mb-2">Không có dữ liệu</h3>
      <el-button type="primary" plain @click="store.fetchDashboard">Thử lại</el-button>
    </div>

  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { Refresh, Loading, DataLine, WarningFilled, CircleCloseFilled } from '@element-plus/icons-vue';
import { useAnalyticsStore } from '../stores/analytics.store';
import KpiCards from '../components/KpiCards.vue';
import CoursePerformanceChart from '../components/CoursePerformanceChart.vue';
import SkillGapAlertTable from '../components/SkillGapAlertTable.vue';

const store = useAnalyticsStore();

onMounted(async () => {
  await store.fetchDashboard();
});
</script>

<style scoped>
:deep(.custom-card .el-card__header) { border-bottom: 1px solid #f1f5f9; padding: 16px 20px; }
:deep(.custom-card .el-card__body) { padding: 16px 20px; flex: 1; display: flex; flex-direction: column; }
</style>