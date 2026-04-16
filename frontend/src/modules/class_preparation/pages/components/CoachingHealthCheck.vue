<!-- frontend/src/modules/class_preparation/pages/components/CoachingHealthCheck.vue -->
<template>
  <div class="grid grid-cols-1 md:grid-cols-2 gap-4" v-if="health && classInfo">
    
    <el-card shadow="hover" class="relative overflow-hidden">
      <div class="flex items-center gap-4">
        <el-progress type="circle" :percentage="progressPercent" :width="80" :color="progressColor">
          <template #default>
            <span class="text-xl font-bold">{{ currentSession }}/{{ totalSessions }}</span>
          </template>
        </el-progress>
        <div>
          <div class="text-gray-500 text-sm">Tiến độ lộ trình</div>
          <div class="text-lg font-bold text-gray-800">Buổi thứ {{ currentSession }}</div>
          <div class="text-xs text-gray-400 mt-1">Tổng cộng {{ totalSessions }} buổi</div>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover">
      <div class="flex items-center justify-between">
        <div>
          <div class="text-gray-500 text-sm">Chỉ số cảm xúc (Mood)</div>
          <div class="flex items-baseline gap-2 mt-1">
             <span class="text-3xl font-black" :class="moodColorClass">{{ health.avg_mood_score }}</span>
             <span class="text-gray-400 text-sm">/ 10</span>
          </div>
          <div class="mt-2 inline-flex items-center px-2 py-1 rounded text-xs font-bold" 
               :class="moodBadgeClass">
            {{ health.progress_status }}
          </div>
        </div>
        
        <div class="text-5xl opacity-80 grayscale-0">
           {{ moodIcon }}
        </div>
      </div>
    </el-card>

  </div>
  
  <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
      <el-skeleton animated :rows="3" class="bg-white p-4 rounded-lg" />
      <el-skeleton animated :rows="3" class="bg-white p-4 rounded-lg" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { ClassInsightResponse } from '../../services/class_preparation.service';

// [FIX QUAN TRỌNG] Thêm dấu ? vào health và classInfo
const props = defineProps<{
  health?: ClassInsightResponse['coaching_health'],
  classInfo?: ClassInsightResponse['class_info']
}>();

const currentSession = computed(() => props.classInfo?.current_session || 0);
const totalSessions = computed(() => props.classInfo?.total_sessions || 1);

const progressPercent = computed(() => {
  return Math.min(Math.round((currentSession.value / totalSessions.value) * 100), 100);
});

const progressColor = computed(() => {
  if (progressPercent.value >= 100) return '#67C23A'; 
  return '#409EFF'; 
});

const moodColorClass = computed(() => {
  const score = props.health?.avg_mood_score || 0;
  if (score >= 8) return 'text-green-500';
  if (score >= 5) return 'text-blue-500';
  return 'text-red-500';
});

const moodBadgeClass = computed(() => {
  const status = props.health?.progress_status || '';
  if (status === 'EXCELLENT') return 'bg-green-100 text-green-700';
  if (status === 'NEEDS_ATTENTION') return 'bg-red-100 text-red-700';
  return 'bg-blue-100 text-blue-700';
});

const moodIcon = computed(() => {
  const score = props.health?.avg_mood_score || 0;
  if (score >= 8) return '🤩'; 
  if (score >= 6) return '🙂'; 
  if (score >= 4) return '😐'; 
  return '😟'; 
});
</script>