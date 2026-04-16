<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-end">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 flex items-center gap-2">
          <el-icon class="text-indigo-600"><HomeFilled /></el-icon> Dashboard Tổng Quan
        </h1>
        <p class="text-gray-500 text-sm mt-1">Chào mừng bạn quay trở lại hệ thống quản trị Goalin.</p>
      </div>
      <BaseButton variant="outline" @click="refreshData">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
      <BaseCard class="p-5 border-l-4 border-l-indigo-500 shadow-sm border-gray-200">
        <div class="flex justify-between items-start">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Tổng Học Viên</div>
            <div class="text-3xl font-black text-gray-900">1,284</div>
          </div>
          <div class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 flex items-center justify-center">
            <el-icon class="text-xl"><User /></el-icon>
          </div>
        </div>
      </BaseCard>

      <BaseCard class="p-5 border-l-4 border-l-emerald-500 shadow-sm border-gray-200">
        <div class="flex justify-between items-start">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Doanh thu tháng</div>
            <div class="text-3xl font-black text-gray-900">450M</div>
          </div>
          <div class="w-10 h-10 rounded-full bg-emerald-50 text-emerald-600 flex items-center justify-center">
            <el-icon class="text-xl"><Money /></el-icon>
          </div>
        </div>
      </BaseCard>

      <BaseCard class="p-5 border-l-4 border-l-orange-500 shadow-sm border-gray-200">
        <div class="flex justify-between items-start">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Lớp đang chạy</div>
            <div class="text-3xl font-black text-gray-900">42</div>
          </div>
          <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-600 flex items-center justify-center">
            <el-icon class="text-xl"><VideoCamera /></el-icon>
          </div>
        </div>
      </BaseCard>

      <BaseCard class="p-5 border-l-4 border-l-rose-500 shadow-sm border-gray-200">
        <div class="flex justify-between items-start">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Yêu cầu hỗ trợ</div>
            <div class="text-3xl font-black text-gray-900">18</div>
          </div>
          <div class="w-10 h-10 rounded-full bg-rose-50 text-rose-600 flex items-center justify-center">
            <el-icon class="text-xl"><Bell /></el-icon>
          </div>
        </div>
      </BaseCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <BaseCard class="p-6 shadow-sm border-gray-200 min-h-[400px]">
        <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
          <el-icon class="text-blue-500"><TrendCharts /></el-icon> Biểu đồ tăng trưởng
        </h3>
        <div class="text-center text-gray-400 py-20 italic">
          (Khu vực hiển thị Echarts)
        </div>
      </BaseCard>

      <BaseCard class="p-6 shadow-sm border-gray-200 min-h-[400px]">
        <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
          <el-icon class="text-orange-500"><Document /></el-icon> Hoạt động gần đây
        </h3>
        <div class="text-center text-gray-400 py-20 italic">
          (Khu vực hiển thị Log/Task)
        </div>
      </BaseCard>
    </div>
  </div>
</template>

<script setup lang="ts">
import { HomeFilled, Refresh, User, Money, VideoCamera, Bell, TrendCharts, Document } from '@element-plus/icons-vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const refreshData = () => {
  // Logic gọi API làm mới data sẽ để ở đây
};
</script>