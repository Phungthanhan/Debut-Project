<template>
  <div class="p-6 max-w-[1800px] mx-auto h-[calc(100vh-80px)] flex flex-col bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-4 shrink-0">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">🎯 Smart Kanban Board</h1>
        <p class="text-slate-500 text-sm mt-1 font-medium">Khu vực làm việc chuyên sâu dành cho chiến thần Sale</p>
      </div>
      
      <div class="flex gap-3 items-center">
        <el-input v-model="searchKeyword" placeholder="🔍 Tìm tên, SĐT..." class="w-64 !rounded-xl shadow-sm" clearable @change="handleSearch" />
        <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-md shadow-indigo-200 font-bold">
          <span class="mr-2">➕</span> Thêm Lead Nhanh
        </el-button>
      </div>
    </div>

    <div class="mb-6 shrink-0" v-if="store.myPipelines.length > 0">
      <el-radio-group v-model="activePipelineId" size="large" @change="switchPipeline" class="pipeline-tabs shadow-sm">
        <el-radio-button v-for="p in store.myPipelines" :key="p.id" :label="p.id">
          <span class="px-2">{{ p.name }}</span>
        </el-radio-button>
      </el-radio-group>
    </div>

    <div class="flex-1 flex gap-6 overflow-hidden" v-loading="store.isLoading">
      
      <div class="flex-1 overflow-x-auto overflow-y-hidden custom-scrollbar pb-2">
        <div class="flex gap-4 h-full min-w-max px-1" v-if="activeColumns.length > 0">
          
          <div v-for="col in activeColumns" :key="col.stageId" class="w-[320px] max-w-[320px] flex flex-col bg-slate-200/50 border border-slate-200 rounded-2xl shrink-0">
            <div class="p-4 border-b border-slate-200 bg-white rounded-t-2xl shadow-sm z-10">
              <div class="flex justify-between items-center mb-1">
                <h3 class="font-bold text-slate-700 flex items-center gap-2 text-[15px]">
                  <span class="w-3 h-3 rounded-full shadow-sm" :style="{ backgroundColor: col.color || '#6366f1' }"></span>
                  {{ col.stageName }}
                </h3>
                <span class="text-xs font-black bg-slate-100 text-slate-600 px-2.5 py-1 rounded-lg">{{ col.totalLeadsCount }}</span>
              </div>
              <p class="text-[11px] text-slate-500 font-medium">Dự thu: <span class="text-emerald-600 font-bold">{{ formatCurrency(col.totalExpectedRevenue) }}</span></p>
            </div>

            <div class="flex-1 p-3 overflow-y-auto custom-scrollbar" @scroll="handleScroll($event, col.stageId)">
              <draggable v-model="col.leads" item-key="id" group="leads" @change="onDragChange($event, col)" class="min-h-[100px] flex flex-col gap-3 h-full" ghost-class="opacity-40" animation="200">
                <template #item="{ element }">
                  <div class="bg-white p-4 rounded-xl border border-slate-200 shadow-sm cursor-grab hover:shadow-md hover:border-indigo-400 transition-all group relative" @click="openLeadDetail(element.id)">
                    <div class="flex justify-between items-start mb-2">
                      <span class="font-bold text-sm text-slate-800 line-clamp-1 pr-10" :title="element.studentName">{{ element.studentName || 'Học viên ẩn danh' }}</span>
                      <span class="text-[10px] font-bold text-indigo-700 bg-indigo-50 px-1.5 py-0.5 rounded absolute top-4 right-4">#{{ element.id }}</span>
                    </div>
                    <div class="text-xs text-slate-500 mb-3 flex items-center gap-1"><span class="font-medium bg-slate-100 px-1.5 py-0.5 rounded">{{ element.utmSource || 'Direct' }}</span></div>
                    <div class="flex justify-between items-center pt-3 border-t border-slate-50">
                      <span class="text-xs font-black text-slate-700">{{ formatCurrency(element.expectedRevenue) }}</span>
                    </div>
                  </div>
                </template>
              </draggable>
              <div v-if="col.isLoadingMore" class="flex justify-center py-3"><el-icon class="is-loading text-indigo-500 text-xl"><Loading /></el-icon></div>
            </div>
          </div>

        </div>
      </div>

      <div class="w-[360px] shrink-0 border-l-2 border-dashed border-slate-200 pl-6 flex flex-col gap-6 h-full overflow-y-auto custom-scrollbar pr-2">
        
        <div v-if="wonColumn" class="flex-1 flex flex-col bg-emerald-50/50 border-2 border-emerald-100 rounded-2xl shrink-0 min-h-[300px]">
          <div class="p-4 bg-emerald-500 rounded-t-xl text-white shadow-md z-10">
            <div class="flex justify-between items-center">
              <h3 class="font-black flex items-center gap-2 text-base">🏆 {{ wonColumn.stageName }}</h3>
              <span class="text-xs font-black bg-white/20 text-white px-2.5 py-1 rounded-lg">{{ wonColumn.totalLeadsCount }}</span>
            </div>
            <p class="text-[11px] font-medium text-emerald-100 mt-1">Tổng chốt: <span class="text-white font-black">{{ formatCurrency(wonColumn.totalExpectedRevenue) }}</span></p>
          </div>

          <div class="flex-1 p-3 overflow-y-auto custom-scrollbar" @scroll="handleScroll($event, wonColumn.stageId)">
            <draggable v-model="wonColumn.leads" item-key="id" group="leads" @change="onDragChange($event, wonColumn)" class="min-h-[100px] flex flex-col gap-3 h-full" ghost-class="opacity-40" animation="200">
              <template #item="{ element }">
                <div class="bg-white p-3 rounded-xl border border-emerald-200 shadow-sm cursor-grab" @click="openLeadDetail(element.id)">
                  <span class="font-bold text-sm text-emerald-900 block mb-1">{{ element.studentName }}</span>
                  <span class="text-xs font-black text-emerald-600">{{ formatCurrency(element.expectedRevenue) }}</span>
                </div>
              </template>
            </draggable>
          </div>
        </div>

        <div v-if="lostColumn" class="flex-1 flex flex-col bg-rose-50/50 border-2 border-rose-100 rounded-2xl shrink-0 min-h-[300px]">
          <div class="p-4 bg-rose-500 rounded-t-xl text-white shadow-md z-10">
            <div class="flex justify-between items-center">
              <h3 class="font-black flex items-center gap-2 text-base">🚫 {{ lostColumn.stageName }}</h3>
              <span class="text-xs font-black bg-white/20 text-white px-2.5 py-1 rounded-lg">{{ lostColumn.totalLeadsCount }}</span>
            </div>
            <p class="text-[11px] font-medium text-rose-100 mt-1">Trị giá rớt: <span class="text-white font-black">{{ formatCurrency(lostColumn.totalExpectedRevenue) }}</span></p>
          </div>

          <div class="flex-1 p-3 overflow-y-auto custom-scrollbar" @scroll="handleScroll($event, lostColumn.stageId)">
            <draggable v-model="lostColumn.leads" item-key="id" group="leads" @change="onDragChange($event, lostColumn)" class="min-h-[100px] flex flex-col gap-3 h-full" ghost-class="opacity-40" animation="200">
              <template #item="{ element }">
                <div class="bg-white p-3 rounded-xl border border-rose-200 shadow-sm cursor-grab opacity-80 hover:opacity-100 transition-opacity" @click="openLeadDetail(element.id)">
                  <span class="font-bold text-sm text-rose-900 line-through block mb-1">{{ element.studentName }}</span>
                </div>
              </template>
            </draggable>
          </div>
        </div>

      </div>
    </div>

    <el-dialog v-model="showWonModal" title="🏆 Xác Nhận Chốt Hợp Đồng" width="450px" class="!rounded-3xl" :before-close="revertDragAndCloseModal">
      <div class="text-center mb-4">
        <span class="text-5xl">🎉</span>
        <p class="font-bold text-slate-700 mt-2">Chúc mừng bạn đã chốt thành công!</p>
      </div>
      
      <el-form label-position="top">
        
        <div class="p-4 bg-slate-50 rounded-2xl border border-slate-200 flex justify-between items-center mb-4">
          <div>
            <span class="text-sm font-bold text-slate-700 block">Đây là đơn 0đ / Hỗ trợ?</span>
            <span class="text-[10px] text-slate-500">Khách được tặng, bảo lưu, học bổng 100%</span>
          </div>
          <el-switch v-model="isFreeOrder" active-color="#10b981" inactive-color="#cbd5e1" @change="handleFreeOrderToggle" />
        </div>

        <el-form-item v-if="!isFreeOrder" label="Mã đối soát (TxnRef hoặc VNPAY No)" required>
          <el-input v-model="verifyForm.note" placeholder="VD: VNPAY12345, DH9999..." class="!rounded-xl !font-black text-lg input-txn-custom" clearable />
          <div class="mt-2 text-[11px] text-slate-500 bg-indigo-50 p-2 rounded-lg border border-indigo-100 flex gap-2">
            <span class="text-indigo-500">💡</span> 
            <span>Hệ thống tự động tra cứu mã giao dịch và cộng <b>Doanh thu sau Voucher</b> vào KPI.</span>
          </div>
        </el-form-item>

        <div v-else class="text-center p-4 border-2 border-dashed border-emerald-200 rounded-xl bg-emerald-50">
          <p class="text-emerald-600 font-bold">Doanh thu ghi nhận: 0 VNĐ</p>
        </div>

      </el-form>

      <template #footer>
        <el-button @click="revertDragAndCloseModal" class="!rounded-xl font-bold">Hủy (Chưa chốt)</el-button>
        <el-button 
          type="success" 
          @click="submitWon" 
          :loading="store.isLoading" 
          :disabled="!isFreeOrder && (!verifyForm.note || verifyForm.note.trim() === '')"
          class="!rounded-xl !bg-emerald-500 !border-none font-black shadow-md shadow-emerald-200"
        >
          {{ isFreeOrder ? 'Xác Nhận Đơn Hỗ Trợ' : 'Kiểm Tra Mã & Chốt' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showLostModal" title="🚫 Xác Nhận Báo Rớt" width="400px" class="!rounded-3xl" :before-close="revertDragAndCloseModal">
      <div class="mb-4 bg-rose-50 p-3 rounded-xl border border-rose-100 text-sm text-rose-700 font-medium">Khách hàng sẽ bị đóng băng. Vui lòng chọn lý do thất bại chuẩn xác để hệ thống phân tích.</div>
      <el-form label-position="top">
        <el-form-item label="Nguyên nhân từ chối chính" required>
          <el-select v-model="verifyForm.lostReasonId" class="w-full" placeholder="Chọn lý do...">
            <el-option v-for="r in settingsStore.lostReasons" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Ghi chú thêm (Tùy chọn)">
          <el-input type="textarea" v-model="verifyForm.note" placeholder="Sale ghi chú chi tiết sự việc..." rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="revertDragAndCloseModal" class="!rounded-xl font-bold">Hủy (Tiếp tục chăm)</el-button>
        <el-button type="danger" @click="submitLost" :loading="store.isLoading" :disabled="!verifyForm.lostReasonId" class="!rounded-xl !bg-rose-500 !border-none font-black shadow-md shadow-rose-200">Đóng Băng Khách</el-button>
      </template>
    </el-dialog>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue';
import draggable from 'vuedraggable';
import { Loading } from '@element-plus/icons-vue';
import { useCrmPipelineStore } from '../stores/crm-pipeline.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

const store = useCrmPipelineStore();
const settingsStore = useCrmSettingsStore();

// PHÂN LOẠI CÁC CỘT TRÊN GIAO DIỆN
const activeColumns = computed(() => store.boardData?.columns.filter(c => !c.isWonStage && !c.isLostStage) || []);
const wonColumn = computed(() => store.boardData?.columns.find(c => c.isWonStage));
const lostColumn = computed(() => store.boardData?.columns.find(c => c.isLostStage));
const isFreeOrder = ref(false);

const activePipelineId = ref<number | null>(null);
const searchKeyword = ref('');
const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);

const showWonModal = ref(false);
const showLostModal = ref(false);
const verifyForm = reactive({ actualRevenue: 0, note: '', lostReasonId: null as number | null });

const pendingDragInfo = ref<{ lead: any, sourceStageId: number, targetStageId: number } | null>(null);

onMounted(async () => {
  await settingsStore.fetchLostReasons(); 
  await store.fetchMyPipelines();
  if (store.myPipelines.length > 0) {
    activePipelineId.value = store.myPipelines[0].id;
    store.fetchKanbanBoard(activePipelineId.value!);
  }
});

const switchPipeline = () => {
  if (activePipelineId.value) {
    searchKeyword.value = '';
    store.fetchKanbanBoard(activePipelineId.value);
  }
};

const handleSearch = () => {
  if (activePipelineId.value) store.fetchKanbanBoard(activePipelineId.value, { keyword: searchKeyword.value });
};

const handleFreeOrderToggle = (val: boolean) => {
  if (val) {
    verifyForm.actualRevenue = 0;
    verifyForm.note = ''; 
  }
};

// 🌟 LOGIC KÉO THẢ ĐÃ CẬP NHẬT
// 🌟 SỬA LẠI HÀM KÉO THẢ ĐỂ RESET NÚT GẠT
const onDragChange = (event: any, targetCol: any) => {
  if (event.added) {
    const lead = event.added.element;
    const sourceStageId = lead.stageId; 
    
    if (targetCol.isWonStage) {
      pendingDragInfo.value = { lead, sourceStageId, targetStageId: targetCol.stageId };
      isFreeOrder.value = false; // Reset nút gạt
      verifyForm.actualRevenue = 0; 
      verifyForm.note = '';
      showWonModal.value = true;
    } 
    else if (targetCol.isLostStage) {
      pendingDragInfo.value = { lead, sourceStageId, targetStageId: targetCol.stageId };
      verifyForm.lostReasonId = null;
      verifyForm.note = '';
      showLostModal.value = true;
    } 
    else {
      store.moveLeadToStage(lead.id, { stageId: targetCol.stageId }); 
    }
  }
};

const revertDragAndCloseModal = (done?: () => void) => {
  if (pendingDragInfo.value && store.boardData) {
    const { lead, sourceStageId, targetStageId } = pendingDragInfo.value;
    
    const targetCol = store.boardData.columns.find(c => c.stageId === targetStageId);
    if (targetCol) targetCol.leads = targetCol.leads.filter((l: any) => l.id !== lead.id);
    
    const sourceCol = store.boardData.columns.find(c => c.stageId === sourceStageId);
    if (sourceCol) sourceCol.leads.push(lead);
  }
  
  showWonModal.value = false;
  showLostModal.value = false;
  pendingDragInfo.value = null;
  if (done && typeof done === 'function') done();
};

// 🌟 API CHỐT (Truyền tiền thực tế)
const submitWon = async () => {
  if (!pendingDragInfo.value) return;
  const payload = { 
    stageId: pendingDragInfo.value.targetStageId, 
    actualRevenue: verifyForm.actualRevenue, 
    transactionCode: verifyForm.note // ✅ CHUẨN RỒI: Map vào đúng biến transactionCode
  };
  await store.moveLeadToStage(pendingDragInfo.value.lead.id, payload);
  showWonModal.value = false;
  pendingDragInfo.value = null;
};

// 🌟 API BÁO RỚT (Truyền lý do rớt)
const submitLost = async () => {
  if (!pendingDragInfo.value || !verifyForm.lostReasonId) return;
  const payload = { 
    stageId: pendingDragInfo.value.targetStageId, 
    lostReasonId: verifyForm.lostReasonId, 
    note: verifyForm.note 
  };
  await store.moveLeadToStage(pendingDragInfo.value.lead.id, payload);
  showLostModal.value = false;
  pendingDragInfo.value = null;
};

const handleScroll = (event: Event, stageId: number) => {
  const target = event.target as HTMLElement;
  if (target.scrollTop + target.clientHeight >= target.scrollHeight - 20) {
    store.loadMoreLeads(stageId, { keyword: searchKeyword.value });
  }
};

const openLeadDetail = (leadId: number) => { leadDetailDrawerRef.value?.open(leadId); };
const formatCurrency = (value: number) => { if (!value) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value); };
</script>

<style scoped>
:deep(.pipeline-tabs .el-radio-button__inner) {
  border-radius: 12px; border: 1px solid #e2e8f0; margin-right: 8px; font-weight: 800; color: #64748b; background-color: white;
}
:deep(.pipeline-tabs .el-radio-button.is-active .el-radio-button__inner) {
  background-color: #4f46e5; color: white; border-color: #4f46e5; box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2);
}
.custom-scrollbar::-webkit-scrollbar { width: 5px; height: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>