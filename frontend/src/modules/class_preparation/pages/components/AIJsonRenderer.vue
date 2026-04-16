<!-- frontend/src/modules/class_preparation/pages/components/AIJsonRenderer.vue -->
<template>
  <div class="p-1">
    <div v-if="parsedData" class="space-y-3">
        <div class="bg-blue-50 border-l-4 border-blue-500 p-3 rounded-r-md">
            <div class="font-bold text-blue-800 text-xs uppercase mb-1">Nhận định</div>
            <p class="text-gray-700 text-sm leading-relaxed">{{ parsedData.insight }}</p>
        </div>

        <div class="p-3 bg-gray-50 rounded-lg border border-gray-100">
            <div class="font-bold text-purple-800 text-xs uppercase mb-2">Chiến thuật</div>
            <ul class="space-y-2">
                <li v-for="(item, idx) in parsedData.strategy" :key="idx" class="flex gap-2 text-sm text-gray-600">
                    <span class="text-green-500 font-bold">•</span> 
                    <span>{{ item }}</span>
                </li>
            </ul>
        </div>

        <div class="bg-orange-50 p-3 rounded-lg border border-orange-100">
            <div class="font-bold text-orange-800 text-xs uppercase mb-1">Hành động</div>
            <p class="text-gray-700 text-sm font-medium">{{ parsedData.action }}</p>
        </div>
    </div>
    
    <div v-else class="text-red-400 text-xs p-2 text-center">
       Lỗi hiển thị dữ liệu (Invalid JSON)
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{ content: string }>();

const parsedData = computed(() => {
    try {
        let clean = props.content;
        // Xử lý markdown ```json
        if (clean.includes('```json')) {
            clean = clean.replace(/```json/g, '').replace(/```/g, '');
        }
        return JSON.parse(clean);
    } catch { 
        return null; 
    }
});
</script>