<template>
  <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
    
    <el-card shadow="sm" class="rounded-2xl border-none relative overflow-hidden group hover:shadow-md transition-shadow">
      <div class="flex justify-between items-center">
        <div>
          <p class="text-sm font-semibold text-gray-500 mb-1 uppercase tracking-wide">Khóa học bắt buộc</p>
          <p class="text-4xl font-black text-gray-800">{{ data.courseMetrics?.length || 0 }}</p>
        </div>
        <div class="w-14 h-14 rounded-full bg-blue-50 flex items-center justify-center text-blue-500 group-hover:scale-110 transition-transform">
          <el-icon class="text-2xl"><Document /></el-icon>
        </div>
      </div>
    </el-card>

    <el-card shadow="sm" class="rounded-2xl border-none relative overflow-hidden group hover:shadow-md transition-shadow">
      <div class="flex justify-between items-center">
        <div>
          <p class="text-sm font-semibold text-gray-500 mb-1 uppercase tracking-wide">Nhân sự hiện hành</p>
          <p class="text-4xl font-black text-gray-800">
            {{ data.courseMetrics?.[0]?.totalActiveUsers || data.courseMetrics?.[0]?.totalactiveusers || 0 }}
          </p>
        </div>
        <div class="w-14 h-14 rounded-full bg-green-50 flex items-center justify-center text-green-500 group-hover:scale-110 transition-transform">
          <el-icon class="text-2xl"><User /></el-icon>
        </div>
      </div>
    </el-card>

    <el-card shadow="sm" class="rounded-2xl border-none relative overflow-hidden group hover:shadow-md transition-shadow">
      <div class="flex justify-between items-center">
        <div>
          <p class="text-sm font-semibold text-gray-500 mb-1 uppercase tracking-wide">Nhân sự yếu kém</p>
          <div class="flex items-center gap-2">
            <p class="text-4xl font-black text-red-500">{{ data.atRiskUsers?.length || 0 }}</p>
            <el-tag v-if="data.atRiskUsers?.length > 0" type="danger" effect="dark" round size="small" class="animate-pulse">Cần chú ý</el-tag>
          </div>
        </div>
        <div class="w-14 h-14 rounded-full bg-red-50 flex items-center justify-center text-red-500 group-hover:scale-110 transition-transform">
          <el-icon class="text-2xl"><BellFilled /></el-icon>
        </div>
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { Document, User, BellFilled } from '@element-plus/icons-vue';
defineProps<{ data: any }>();
</script>