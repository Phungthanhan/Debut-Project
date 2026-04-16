<template>
  <Handle type="target" position="top" class="!w-3 !h-3 !bg-slate-300" />
  
  <div 
    class="w-72 bg-white rounded-2xl border-2 border-transparent shadow-md hover:border-blue-400 hover:shadow-lg transition-all cursor-pointer relative group"
    @click="$emit('edit')"
  >
    <div class="p-4 flex items-center gap-3">
      <div class="w-10 h-10 rounded-xl bg-blue-100 text-blue-600 flex items-center justify-center shrink-0">
        <span class="text-xl">📧</span>
      </div>
      <div>
        <h4 class="font-bold text-slate-800 text-sm">Gửi Email</h4>
        <p class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">
          Template ID: {{ data.rawNode.configJson.templateId || 'Chưa chọn' }}
        </p>
      </div>
    </div>

    <div v-if="data.stats" class="border-t border-slate-100 bg-slate-50/80 p-2 rounded-b-xl flex justify-between items-center text-[10px] font-bold text-slate-500">
      <div class="flex flex-col items-center w-1/3 border-r border-slate-200">
        <span class="text-slate-400 font-normal">Gửi thành công</span>
        <span class="text-slate-700 text-xs">{{ data.stats.delivered }}</span>
      </div>
      <div class="flex flex-col items-center w-1/3 border-r border-slate-200">
        <span class="text-slate-400 font-normal">Đã mở</span>
        <span class="text-emerald-600 text-xs">{{ calculateRate(data.stats.opened, data.stats.delivered) }}%</span>
      </div>
      <div class="flex flex-col items-center w-1/3">
        <span class="text-slate-400 font-normal">Đã Click</span>
        <span class="text-blue-600 text-xs">{{ calculateRate(data.stats.clicked, data.stats.opened) }}%</span>
      </div>
    </div>

  </div>

  <Handle type="source" position="bottom" class="!w-3 !h-3 !bg-slate-300" />
</template>

<script setup>
import { Handle } from '@vue-flow/core'

const props = defineProps({
  data: Object // Dữ liệu truyền từ thẻ template #node-emailNode ở page chính
})

defineEmits(['edit'])

// Tính % tỷ lệ
const calculateRate = (part, total) => {
  if (!total || total === 0) return 0
  return Math.round((part / total) * 100)
}
</script>

<style scoped>
/* Ẩn các núm neo nối khi không cần thiết để nhìn sạch sẽ hơn */
.vue-flow__handle {
  border: 2px solid white;
}
</style>