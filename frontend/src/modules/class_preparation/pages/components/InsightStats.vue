<!-- frontend/src/modules/class_preparation/pages/components/InsightStats.vue -->
<template>
  <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6" v-if="stats">
    
    <el-card shadow="hover" class="relative overflow-hidden">
      <template #header>
        <div class="font-bold text-gray-600 flex items-center gap-2">
          <i class="el-icon-user"></i> Phân bố Học viên
        </div>
      </template>
      <div class="h-32 flex items-center justify-center">
        <ul class="w-full text-sm">
           <li v-for="(val, key) in stats.demographics.grade_distribution" :key="key" class="flex justify-between mb-1 border-b pb-1 border-gray-100">
             <span class="text-gray-500">{{ formatGrade(key) }}</span>
             <span class="font-bold text-blue-600">{{ val }}%</span>
           </li>
        </ul>
      </div>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <div class="font-bold text-gray-600">🧠 Tâm lý chủ đạo</div>
      </template>
      <div class="text-center">
        <div class="text-4xl font-extrabold text-purple-600 mb-2">
          Nhóm {{ stats.psychometric_stats.dominant_disc }}
        </div>
        <div class="text-xs text-gray-500">
          Chiếm đa số trong lớp học này.
        </div>
        <div class="flex gap-1 mt-4 h-2">
          <div v-for="(val, key) in stats.psychometric_stats.disc_distribution" :key="key" 
               class="bg-purple-400 first:rounded-l last:rounded-r"
               :style="{ width: val + '%' }" 
               :title="`${key}: ${val}%`">
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="bg-orange-50 border-orange-200">
      <template #header>
        <div class="font-bold text-orange-700">🔥 Cơ hội Sales</div>
      </template>
      <div class="text-center py-2">
        <div class="text-5xl font-black text-orange-600">
          {{ stats.conversion_metrics?.hot_leads_count || 0 }}
        </div>
        <div class="text-orange-800 font-medium mt-1">Hot Leads</div>
        <div class="mt-3 inline-block px-3 py-1 bg-white rounded-full text-xs font-bold text-orange-600 shadow-sm border border-orange-100">
          Tỷ lệ chuyển đổi: {{ stats.conversion_metrics?.conversion_probability }}
        </div>
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import type { ClassInsightResponse } from '../../services/class_preparation.service';

defineProps<{
  stats: ClassInsightResponse | null
}>();

const formatGrade = (key: string | number) => {
  const map: Record<string, string> = {
    'GRADE_12': 'Lớp 12',
    'GRADE_11': 'Lớp 11',
    'UNIVERSITY': 'Đại học',
    'UNKNOWN': 'Chưa rõ'
  };
  return map[key] || key;
}
</script>