<template>
  <div class="p-6 max-w-[1800px] mx-auto h-[calc(100vh-80px)] flex flex-col">
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-6 shrink-0">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">🎯 Smart Kanban Board</h1>
        <p class="text-slate-500 text-sm mt-1">Kéo thả thẻ khách hàng để cập nhật tiến độ bán hàng</p>
      </div>
      
      <div class="flex gap-3 items-center">
        <el-input 
          v-model="searchKeyword" 
          placeholder="🔍 Tìm tên, SĐT..." 
          class="w-64 !rounded-xl" 
          clearable 
          @change="handleSearch"
        />
        <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none">
          <span class="mr-2">➕</span> Thêm Lead Mới
        </el-button>
      </div>
    </div>

    <div class="flex-1 overflow-x-auto overflow-y-hidden pb-4" v-loading="store.isLoading">
      <div class="flex gap-5 h-full min-w-max px-1" v-if="store.boardData">
        
        <div 
          v-for="col in store.boardData.columns" 
          :key="col.stageId"
          class="w-[340px] max-w-[340px] flex flex-col bg-slate-50/80 border border-slate-200 rounded-2xl shrink-0"
        >
          <div class="p-4 border-b border-slate-200 bg-white rounded-t-2xl">
            <div class="flex justify-between items-center mb-1">
              <h3 class="font-bold text-slate-700 flex items-center gap-2 text-base">
                <span class="w-3 h-3 rounded-full shadow-sm" :style="{ backgroundColor: col.color || '#6366f1' }"></span>
                {{ col.stageName }}
              </h3>
              <span class="text-xs font-bold bg-slate-100 text-slate-600 px-2.5 py-1 rounded-lg">
                {{ col.totalLeadsCount }}
              </span>
            </div>
            <p class="text-xs text-slate-500 font-medium">
              Dự kiến: <span class="text-emerald-600 font-bold">{{ formatCurrency(col.totalExpectedRevenue) }}</span>
            </p>
          </div>

          <div 
            class="flex-1 p-3 overflow-y-auto custom-scrollbar"
            @scroll="handleScroll($event, col.stageId)"
          >
            <draggable 
              v-model="col.leads"
              item-key="id"
              group="leads"
              @change="onDragChange($event, col.stageId)"
              class="min-h-[150px] flex flex-col gap-3 h-full"
              ghost-class="opacity-40"
              animation="200"
            >
              <template #item="{ element }">
                <div 
                  class="bg-white p-4 rounded-xl border border-slate-200 shadow-sm cursor-grab hover:shadow-md hover:border-indigo-400 transition-all group relative"
                  @click="openLeadDetail(element.id)"
                >
                  <div class="flex justify-between items-start mb-2">
                    <span class="font-bold text-sm text-slate-800 line-clamp-1 pr-12" :title="element.studentName">
                      {{ element.studentName || 'Học viên ẩn danh' }}
                    </span>
                    <span class="text-[10px] font-bold text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded border border-indigo-100 absolute top-4 right-4">
                      #{{ element.id }}
                    </span>
                  </div>
                  
                  <div class="text-xs text-slate-500 mb-4 flex items-center gap-1">
                    <span>Nguồn:</span>
                    <span class="font-medium text-slate-700 bg-slate-100 px-1.5 py-0.5 rounded">{{ element.utmSource || 'Direct' }}</span>
                  </div>

                  <div class="flex justify-between items-center pt-3 border-t border-slate-100">
                    <span class="text-xs font-bold text-emerald-600">{{ formatCurrency(element.expectedRevenue) }}</span>
                    <span class="text-slate-400 text-xs font-medium group-hover:text-indigo-600 transition-colors flex items-center gap-1">
                      Chi tiết <span class="text-[10px]">▶</span>
                    </span>
                  </div>
                </div>
              </template>
            </draggable>

            <div v-if="col.isLoadingMore" class="flex justify-center py-3">
              <el-icon class="is-loading text-indigo-500 text-xl"><Loading /></el-icon>
            </div>
          </div>
        </div>
        
      </div>

      <div v-if="!store.isLoading && !store.boardData?.columns?.length" class="h-full flex items-center justify-center">
        <el-empty description="Chưa có cấu hình Pipeline. Vui lòng liên hệ Admin." />
      </div>
    </div>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import draggable from 'vuedraggable';
import { Loading } from '@element-plus/icons-vue';
import { useCrmPipelineStore } from '../stores/crm-pipeline.store';

// 🌟 Import Component Drawer chúng ta vừa tạo
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

const store = useCrmPipelineStore();
const CURRENT_PIPELINE_ID = 1; // ID Pipeline Sale (Có thể tuỳ biến theo Role)

const searchKeyword = ref('');

// 🌟 Khai báo ref để điều khiển Drawer từ xa
const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);

onMounted(() => {
  store.fetchKanbanBoard(CURRENT_PIPELINE_ID);
});

// Xử lý tìm kiếm (Chỉ cần truyền filter xuống store)
const handleSearch = () => {
  store.fetchKanbanBoard(CURRENT_PIPELINE_ID, { keyword: searchKeyword.value });
};

// Bắt sự kiện thẻ rớt vào Cột mới
const onDragChange = (event: any, targetStageId: number) => {
  if (event.added) {
    const leadId = event.added.element.id;
    store.moveLeadToStage(leadId, targetStageId); 
  }
};

// Xử lý cuộn tải thêm
const handleScroll = (event: Event, stageId: number) => {
  const target = event.target as HTMLElement;
  if (target.scrollTop + target.clientHeight >= target.scrollHeight - 20) {
    store.loadMoreLeads(stageId, { keyword: searchKeyword.value });
  }
};

// 🌟 Mở Drawer chi tiết bằng cách gọi hàm open() của component con
const openLeadDetail = (leadId: number) => {
  leadDetailDrawerRef.value?.open(leadId);
};

// Tiện ích format tiền tệ
const formatCurrency = (value: number) => {
  if (!value) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};
</script>

<style scoped>
/* Tuỳ chỉnh thanh cuộn cho thẻ mượt mà, không thô */
.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>