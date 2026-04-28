<template>
  <div class="flex-1 flex gap-6 overflow-hidden min-h-0 min-w-0" v-loading="isLoading">
    
    <div class="flex-1 min-w-0 overflow-x-auto overflow-y-hidden custom-scrollbar pb-2 overscroll-x-contain">
      <div class="flex gap-4 h-full w-max px-1" v-if="activeColumns.length > 0">
        <div v-for="col in activeColumns" :key="col.stageId" class="w-[320px] max-w-[320px] flex flex-col bg-slate-200/50 border border-slate-200 rounded-2xl shrink-0 h-full overflow-hidden">
          <div class="p-4 border-b border-slate-200 bg-white rounded-t-2xl shadow-sm z-10 flex justify-between items-center shrink-0">
            <div>
              <h3 class="font-bold text-slate-700 flex items-center gap-2 text-[15px]">
                <span class="w-3 h-3 rounded-full shadow-sm" :style="{ backgroundColor: col.color || '#6366f1' }"></span>
                {{ col.stageName }}
              </h3>
              <p class="text-[11px] text-slate-500 font-medium mt-1">Dự thu: <span class="text-emerald-600 font-bold">{{ formatCurrency(col.totalExpectedRevenue) }}</span></p>
            </div>
            <span class="text-xs font-black bg-slate-100 text-slate-600 px-2.5 py-1 rounded-lg">{{ col.totalLeadsCount }}</span>
          </div>

          <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="$emit('scroll', $event, col.stageId)">
            <draggable v-model="col.leads" item-key="id" group="leads" @start="$emit('drag-start', $event)" @change="$emit('drag-change', $event, col)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
              <template #item="{ element }">
                <div :class="['bg-white p-3.5 rounded-xl border shadow-sm cursor-grab group relative transition-all', element.isSlaViolated ? 'border-rose-400 shadow-rose-100 bg-rose-50/30' : 'border-slate-200 hover:shadow-md hover:border-indigo-400']" @click="$emit('open-lead-detail', element.id)">
                  
                  <div v-if="element.isSlaViolated" class="absolute -top-2 -right-2 z-10">
                    <el-tooltip content="⚠️ Vi phạm SLA 4 giờ! Nhấp vào để gọi khách ngay." placement="top">
                      <span class="flex h-5 w-5">
                        <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-rose-400 opacity-75"></span>
                        <span class="relative inline-flex rounded-full h-5 w-5 bg-rose-50 text-white items-center justify-center text-[10px]">🔥</span>
                      </span>
                    </el-tooltip>
                  </div>
                  <div v-else-if="getDaysStale(element) >= 10" class="absolute -top-2 -right-2 z-10">
                    <el-tooltip :content="`Khách chưa được chăm sóc ${getDaysStale(element)} ngày. Sẽ bị thu hồi sau ${14 - getDaysStale(element)} ngày nữa!`" placement="top">
                      <span class="flex h-5 w-5">
                        <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-orange-400 opacity-75"></span>
                        <span class="relative inline-flex rounded-full h-5 w-5 bg-orange-500 text-white items-center justify-center text-[10px]">⚠️</span>
                      </span>
                    </el-tooltip>
                  </div>

                  <div class="flex justify-between items-start mb-2">
                    <div class="flex items-center gap-2 pr-6">
                      <el-checkbox v-model="element.selected" @click.stop @change="$emit('selection-change')" />
                      <span class="font-bold text-sm text-slate-800 line-clamp-1" :title="element.studentName">{{ element.studentName || 'Khách hàng ẩn danh' }}</span>
                    </div>
                    <span class="text-[10px] font-bold text-indigo-700 bg-indigo-50 px-1.5 py-0.5 rounded absolute top-4 right-4">#{{ element.id }}</span>
                  </div>

                  <div class="text-xs text-slate-500 mb-2 flex items-center gap-1"><span class="font-medium bg-slate-100 px-1.5 py-0.5 rounded">{{ element.utmSource || 'Direct' }}</span></div>

                  <div v-if="element.nextActionAt" class="mb-3 bg-amber-50 p-2 rounded-lg border border-amber-100 flex items-start gap-1.5">
                    <span class="text-amber-500 mt-0.5 text-xs">⏰</span>
                    <div class="flex-1 overflow-hidden">
                      <span class="block text-[10px] font-bold text-amber-700">{{ formatDateTime(element.nextActionAt) }}</span>
                      <span class="block text-[11px] text-amber-600 line-clamp-1 truncate">{{ element.nextActionNote }}</span>
                    </div>
                  </div>
                  
                  <div class="flex justify-between items-end pt-2 border-t border-slate-50/80">
                    <div class="flex flex-col gap-1">
                      <span class="text-xs font-black text-slate-700">{{ formatCurrency(element.expectedRevenue) }}</span>
                      <span v-if="getDaysStale(element) >= 10" class="text-[10px] font-bold text-orange-500 bg-orange-50 px-1.5 py-0.5 rounded w-fit">
                        Sắp thu hồi (Còn {{ 14 - getDaysStale(element) }} ngày)
                      </span>
                      <span v-else class="text-[10px] text-slate-400">
                        Tương tác: {{ getDaysStale(element) === 0 ? 'Hôm nay' : getDaysStale(element) + ' ngày trước' }}
                      </span>
                    </div>
                    
                    <div class="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                      <el-button size="small" circle type="success" plain @click.stop="$emit('quick-call', element)"><span class="text-[10px]">📞</span></el-button>
                      <el-button size="small" circle type="primary" plain @click.stop="$emit('quick-zalo', element)"><span class="font-bold text-[9px]">Zalo</span></el-button>
                    </div>
                  </div>
                </div>
              </template>
            </draggable>
            <div v-if="col.isLoadingMore" class="flex justify-center py-3"><el-icon class="is-loading text-indigo-500 text-xl"><Loading /></el-icon></div>
          </div>
        </div>
      </div>
    </div>

    <div class="w-[360px] shrink-0 border-l-2 border-dashed border-slate-200 pl-6 flex flex-col gap-6 overflow-hidden min-h-0 pr-2">
      <div v-if="wonColumn" class="flex-1 flex flex-col bg-emerald-50/50 border-2 border-emerald-100 rounded-2xl overflow-hidden min-h-0">
        <div class="p-4 bg-emerald-500 rounded-t-xl text-white shadow-md z-10 shrink-0">
          <div class="flex justify-between items-center">
            <h3 class="font-black flex items-center gap-2 text-base">🏆 {{ wonColumn.stageName }}</h3>
            <span class="text-xs font-black bg-white/20 text-white px-2.5 py-1 rounded-lg">{{ wonColumn.totalLeadsCount }}</span>
          </div>
          <p class="text-[11px] font-medium text-emerald-100 mt-1">Tổng chốt: <span class="text-white font-black">{{ formatCurrency(wonColumn.totalExpectedRevenue) }}</span></p>
        </div>
        <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="$emit('scroll', $event, wonColumn.stageId)">
          <draggable v-model="wonColumn.leads" item-key="id" group="leads" @start="$emit('drag-start', $event)" @change="$emit('drag-change', $event, wonColumn)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
            <template #item="{ element }">
              <div class="bg-white p-3 rounded-xl border border-emerald-200 shadow-sm cursor-grab" @click="$emit('open-lead-detail', element.id)">
                <span class="font-bold text-sm text-emerald-900 block mb-1">{{ element.studentName }}</span>
                <span class="text-xs font-black text-emerald-600">{{ formatCurrency(element.expectedRevenue) }}</span>
              </div>
            </template>
          </draggable>
        </div>
      </div>

      <div v-if="lostColumn" class="flex-1 flex flex-col bg-rose-50/50 border-2 border-rose-100 rounded-2xl overflow-hidden min-h-0">
        <div class="p-4 bg-rose-500 rounded-t-xl text-white shadow-md z-10 shrink-0">
          <div class="flex justify-between items-center">
            <h3 class="font-black flex items-center gap-2 text-base">🚫 {{ lostColumn.stageName }}</h3>
            <span class="text-xs font-black bg-white/20 text-white px-2.5 py-1 rounded-lg">{{ lostColumn.totalLeadsCount }}</span>
          </div>
          <p class="text-[11px] font-medium text-rose-100 mt-1">Trị giá rớt: <span class="text-white font-black">{{ formatCurrency(lostColumn.totalExpectedRevenue) }}</span></p>
        </div>
        <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="$emit('scroll', $event, lostColumn.stageId)">
          <draggable v-model="lostColumn.leads" item-key="id" group="leads" @start="$emit('drag-start', $event)" @change="$emit('drag-change', $event, lostColumn)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
            <template #item="{ element }">
              <div class="bg-white p-3 rounded-xl border border-rose-200 shadow-sm cursor-grab opacity-80 hover:opacity-100 transition-opacity" @click="$emit('open-lead-detail', element.id)">
                <span class="font-bold text-sm text-rose-900 line-through block mb-1">{{ element.studentName }}</span>
              </div>
            </template>
          </draggable>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import draggable from 'vuedraggable';
import { Loading } from '@element-plus/icons-vue';
import dayjs from 'dayjs';

defineProps<{
  activeColumns: any[];
  wonColumn: any;
  lostColumn: any;
  isLoading: boolean;
}>();

defineEmits(['scroll', 'drag-start', 'drag-change', 'open-lead-detail', 'selection-change', 'quick-call', 'quick-zalo']);

const getDaysStale = (lead: any) => {
  const lastActive = lead.lastInteractionAt || lead.createdAt;
  if (!lastActive) return 0;
  const diff = dayjs().diff(dayjs(lastActive), 'day');
  return diff > 0 ? diff : 0;
};
const formatCurrency = (value: number) => { if (!value) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value); };
const formatDateTime = (val: string) => dayjs(val).format('HH:mm DD/MM');
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; height: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>