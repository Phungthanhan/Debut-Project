<!-- frontend/src/modules/class_preparation/pages/components/AIPsychologistCard.vue -->
<template>
  <el-card class="h-full flex flex-col shadow-md border-l-4 border-l-purple-500">
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <div class="p-2 bg-purple-100 rounded-full">
             <el-icon class="text-purple-600 text-lg"><MagicStick /></el-icon>
          </div>
          <h3 class="font-bold text-gray-800">Góc nhìn chuyên gia AI</h3>
        </div>
        
        <el-button 
            v-if="authStore.hasPermission('CLASS_PREP_ACTION') || authStore.hasPermission('COACHING_PREP_ACTION')"
            circle 
            size="small" 
            @click="$emit('refresh')" 
            :loading="loading"
            :disabled="cooldown > 0"
        >
            <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </template>

    <div class="flex-1 min-h-[200px]">
        <div v-if="loading && !content" class="h-full flex flex-col items-center justify-center text-gray-400">
            <el-icon class="is-loading text-3xl mb-2"><Loading /></el-icon>
            <span>Đang phân tích tâm lý học viên...</span>
        </div>

        <div v-else-if="content">
            <AIJsonRenderer :content="content" />
        </div>

        <div v-else class="h-full flex flex-col items-center justify-center text-gray-300">
            <el-icon class="text-5xl mb-2"><ChatLineSquare /></el-icon>
            <span>Chưa có dữ liệu phân tích</span>
        </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { MagicStick, Refresh, Loading, ChatLineSquare } from '@element-plus/icons-vue';
import AIJsonRenderer from './AIJsonRenderer.vue'; 
import { useAuthStore } from '@/modules/auth/stores/auth.store'; 

const authStore = useAuthStore();

defineProps<{
  content: string,
  loading: boolean,
  cooldown: number
}>();

defineEmits(['refresh']);
</script>