<template>
  <div class="w-full h-[calc(100vh-80px)] relative min-w-0">
    <div class="absolute inset-0 p-6 flex flex-col bg-slate-50/50 overflow-hidden">
      
      <KanbanHeader 
        :kpiData="kpiData" 
        :isExporting="isExporting" 
        @open-import="openImportModal" 
        @export-excel="exportExcel" 
      />

      <KanbanFilter 
        v-model:activePipelineId="activePipelineId" 
        v-model:filters="filters"
        :myPipelines="store.myPipelines" 
        :activeTags="settingsStore.activeTags"
        @switch-pipeline="switchPipeline" 
        @filter-change="handleFilterChange" 
        @reset-filters="resetFilters" 
      />

      <KanbanBoard 
        :activeColumns="activeColumns" 
        :wonColumn="wonColumn" 
        :lostColumn="lostColumn" 
        :isLoading="store.isLoading"
        @scroll="handleScroll" 
        @drag-start="onDragStart" 
        @drag-change="onDragChange" 
        @open-lead-detail="openLeadDetail" 
        @selection-change="handleSelectionChange" 
        @quick-call="quickCall" 
        @quick-zalo="quickZalo" 
      />

      <KanbanBulkActions 
        :selectedLeadCount="selectedLeadIds.length" 
        v-model:bulkTargetStageId="bulkTargetStageId"
        :activeColumns="activeColumns" 
        :isLoading="store.isLoading" 
        @submit-bulk-move="submitBulkMove" 
        @clear-selection="clearSelection" 
      />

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

          <el-form-item v-if="!isFreeOrder" label="Doanh thu thực thu (VNĐ)" required>
            <el-input-number v-model="verifyForm.actualRevenue" :min="0" :step="500000" class="w-full" />
          </el-form-item>

          <el-form-item v-if="!isFreeOrder" label="Mã đối soát / Chuyển khoản" required>
            <el-input v-model="verifyForm.note" placeholder="VD: VNPAY12345, DH9999..." class="!rounded-xl !font-black text-lg input-txn-custom" clearable />
            <div class="mt-2 text-[11px] text-slate-500 bg-indigo-50 p-2 rounded-lg border border-indigo-100 flex gap-2">
              <span class="text-indigo-500">💡</span> 
              <span>Hệ thống tự động tra cứu mã giao dịch để link với tài khoản Học viên.</span>
            </div>
          </el-form-item>

          <div v-else class="text-center p-4 border-2 border-dashed border-emerald-200 rounded-xl bg-emerald-50">
            <p class="text-emerald-600 font-bold">Doanh thu ghi nhận: 0 VNĐ</p>
          </div>
        </el-form>

        <template #footer>
          <el-button @click="() => revertDragAndCloseModal()" class="!rounded-xl font-bold">Hủy (Chưa chốt)</el-button>
          <el-button 
            type="success" 
            @click="submitWon" 
            :loading="store.isLoading" 
            :disabled=" !isFreeOrder && (!verifyForm.note || verifyForm.note.trim() === '')"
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
          <el-button @click="() => revertDragAndCloseModal()" class="!rounded-xl font-bold">Hủy (Tiếp tục chăm)</el-button>
          <el-button type="danger" @click="submitLost" :loading="store.isLoading" :disabled="!verifyForm.lostReasonId" class="!rounded-xl !bg-rose-500 !border-none font-black shadow-md shadow-rose-200">Đóng Băng Khách</el-button>
        </template>
      </el-dialog>

      <ImportExcelModal ref="importModalRef" :pipelineId="activePipelineId" />
      <CrmLeadDetailDrawer ref="leadDetailDrawerRef" @refresh="triggerFetchWithFilters" />

    </div>
  </div>
</template>

<script setup lang="ts">
// IMPORT COMPONENT MỚI VÀO ĐÂY
import KanbanHeader from './components/kanban/KanbanHeader.vue';
import KanbanFilter from './components/kanban/KanbanFilter.vue';
import KanbanBoard from './components/kanban/KanbanBoard.vue';
import KanbanBulkActions from './components/kanban/KanbanBulkActions.vue';

// ==============================================================
// PHẦN DƯỚI ĐÂY GIỮ NGUYÊN 100% CODE CŨ CỦA BẠN (KHÔNG THIẾU 1 CHỮ)
// ==============================================================
import { ref, computed, onMounted, reactive } from 'vue';
import dayjs from 'dayjs'; 
import { ElMessage, ElNotification } from 'element-plus';
import { crmLeadService } from '../services/crm-lead.service';
import { useCrmPipelineStore } from '../stores/crm-pipeline.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import ImportExcelModal from './components/ImportExcelModal.vue';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const authStore = useAuthStore();
const store = useCrmPipelineStore();
const settingsStore = useCrmSettingsStore();

// KANBAN COLUMNS COMPUTED
const activeColumns = computed(() => store.boardData?.columns.filter((c: any) => !c.isWonStage && !c.isLostStage) || []);
const wonColumn = computed(() => store.boardData?.columns.find((c: any) => c.isWonStage));
const lostColumn = computed(() => store.boardData?.columns.find((c: any) => c.isLostStage));

// COMPONENT REFS
const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);
const importModalRef = ref<InstanceType<typeof ImportExcelModal> | null>(null);

// UI STATES
const activePipelineId = ref<number | null>(null);
const isFreeOrder = ref(false);
const showWonModal = ref(false);
const showLostModal = ref(false);
const isExporting = ref(false);

const pendingDragInfo = ref<{ lead: any, sourceStageId: number, targetStageId: number } | null>(null);

// 🌟 FIX UX: LƯU VẾT VỊ TRÍ GỐC CỦA THẺ
const draggedLeadOriginalIndex = ref<number | null>(null);

// FORM STATES
const verifyForm = reactive({ actualRevenue: 0, note: '', lostReasonId: null as number | null });

// BỘ LỌC NÂNG CAO
const filters = reactive({
  keyword: '',
  tagId: null as number | null,
  utmSource: '',
  dateRange: null as [string, string] | null
});

// KPI STATES
const kpiData = ref<any>(null);

// BULK ACTION STATES
const selectedLeadIds = ref<number[]>([]);
const bulkTargetStageId = ref<number | null>(null);

onMounted(async () => {
  await settingsStore.fetchLostReasons(); 
  await settingsStore.fetchActiveTags(); 
  await store.fetchMyPipelines();
  fetchKpiData(); 
  
  if (store.myPipelines.length > 0) {
    activePipelineId.value = store.myPipelines[0].id;
    triggerFetchWithFilters();
  }
});

const fetchKpiData = async () => {
  try {
    const res: any = await crmLeadService.getCurrentSaleKpi();
    if (res && res.result) {
      kpiData.value = res.result;
    } else if (res && res.data) {
      kpiData.value = res.data;
    }
  } catch (error) {
    console.warn("Không lấy được KPI cá nhân", error);
    kpiData.value = { target: 200000000, actual: 120000000, percentage: 60 };
  }
};

const handleSelectionChange = () => {
  selectedLeadIds.value = [];
  activeColumns.value.forEach((col: any) => {
    col.leads.forEach((l: any) => {
      if (l.selected) selectedLeadIds.value.push(l.id);
    });
  });
};

const clearSelection = () => {
  activeColumns.value.forEach((col: any) => { col.leads.forEach((l: any) => l.selected = false); });
  selectedLeadIds.value = [];
};

const submitBulkMove = async () => {
  if (!bulkTargetStageId.value) return;
  try {
    store.isLoading = true;
    await crmLeadService.bulkUpdateStage({
      leadIds: selectedLeadIds.value,
      targetStageId: bulkTargetStageId.value
    });
    ElMessage.success(`Đã chuyển thành công ${selectedLeadIds.value.length} khách hàng!`);
    clearSelection();
    triggerFetchWithFilters();
  } catch (e) {
    ElMessage.error("Có lỗi xảy ra khi chuyển hàng loạt.");
  } finally {
    store.isLoading = false;
  }
};

const quickCall = (lead: any) => {
  ElNotification({ title: 'Đang gọi điện', message: `Kết nối tổng đài tới ${lead.phone}...`, type: 'info', position: 'bottom-right' });
};

const quickZalo = (lead: any) => {
  if (lead.phone) window.open(`https://zalo.me/${lead.phone.replace(/[^0-9]/g, '')}`, '_blank');
};

const openImportModal = () => {
  if (!activePipelineId.value) { ElMessage.warning('Vui lòng chọn Pipeline trước khi nhập dữ liệu'); return; }
  importModalRef.value?.open();
};

const switchPipeline = () => { if (activePipelineId.value) triggerFetchWithFilters(); };

let searchTimeout: ReturnType<typeof setTimeout> | null = null;
const handleFilterChange = () => {
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => { triggerFetchWithFilters(); }, 500); 
};

const resetFilters = () => {
  filters.keyword = ''; filters.tagId = null; filters.utmSource = ''; filters.dateRange = null;
  triggerFetchWithFilters();
};

const buildFilterPayload = () => {
  const payload: any = {};
  if (authStore.user?.id) {
    payload.assigneeId = authStore.user.id;
  }
  if (filters.keyword.trim()) payload.keyword = filters.keyword;
  if (filters.tagId) payload.tagId = filters.tagId;
  if (filters.utmSource.trim()) payload.utmSource = filters.utmSource;
  if (filters.dateRange && filters.dateRange.length === 2) {
    payload.fromDate = `${filters.dateRange[0]}T00:00:00`;
    payload.toDate = `${filters.dateRange[1]}T23:59:59`;
  }
  return payload;
};

const triggerFetchWithFilters = () => {
  if (!activePipelineId.value) return;
  store.fetchKanbanBoard(activePipelineId.value, buildFilterPayload());
};

const handleFreeOrderToggle = (val: boolean) => {
  if (val) { verifyForm.actualRevenue = 0; verifyForm.note = ''; }
};

// ==========================================
// 🌟 FIX UX: KÉO THẢ & CHỐT ĐƠN 
// ==========================================

// Bắt sự kiện Start để lưu vị trí gốc (oldIndex)
const onDragStart = (event: any) => {
  draggedLeadOriginalIndex.value = event.oldIndex;
};

const onDragChange = (event: any, targetCol: any) => {
  if (event.added) {
    const lead = event.added.element;
    const sourceStageId = lead.stageId; 
    
    if (targetCol.isWonStage) {
      pendingDragInfo.value = { lead, sourceStageId, targetStageId: targetCol.stageId };
      isFreeOrder.value = false;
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
    
    // 1. Xóa thẻ khỏi cột đích (Cột Won/Lost)
    const targetCol = store.boardData.columns.find((c: any) => c.stageId === targetStageId);
    if (targetCol) {
      targetCol.leads = targetCol.leads.filter((l: any) => l.id !== lead.id);
    }
    
    // 2. Chèn lại thẻ vào ĐÚNG VỊ TRÍ ở cột nguồn bằng Splice
    const sourceCol = store.boardData.columns.find((c: any) => c.stageId === sourceStageId);
    if (sourceCol && draggedLeadOriginalIndex.value !== null) {
      // splice(vị trí bắt đầu, số phần tử xóa, phần tử thêm vào)
      sourceCol.leads.splice(draggedLeadOriginalIndex.value, 0, lead);
    } else if (sourceCol) {
      // Đề phòng nếu lỗi không lấy được oldIndex, đẩy tạm về cuối danh sách (Fallback)
      sourceCol.leads.push(lead);
    }
  }
  
  // Đóng modal và reset trạng thái
  showWonModal.value = false;
  showLostModal.value = false;
  pendingDragInfo.value = null;
  draggedLeadOriginalIndex.value = null;
  
  // Vue Dialog callback
  if (done && typeof done === 'function') done();
};

const submitWon = async () => {
  if (!pendingDragInfo.value) return;
  const payload = { 
    stageId: pendingDragInfo.value.targetStageId,
    actualRevenue: verifyForm.actualRevenue, 
    transactionCode: verifyForm.note 
  };
  await store.moveLeadToStage(pendingDragInfo.value.lead.id, payload);
  showWonModal.value = false;
  pendingDragInfo.value = null;
  
  import('canvas-confetti').then((module) => {
    const confetti = module.default;
    confetti({ particleCount: 150, spread: 80, origin: { y: 0.6 } });
  }).catch(() => {});
  
  fetchKpiData(); 
};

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
    store.loadMoreLeads(stageId, buildFilterPayload());
  }
};

const exportExcel = async () => {
  if (!activePipelineId.value) return;
  isExporting.value = true;
  try {
    const payload: any = { pipelineId: activePipelineId.value, ...buildFilterPayload() };
    const res = await crmLeadService.exportLeadsToExcel(payload);
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `Leads_Report_${dayjs().format('DDMMYYYY')}.xlsx`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    ElMessage.success("Đã tải file Excel thành công!");
  } catch (error) {
    ElMessage.error("Lỗi xuất file Excel, vui lòng thử lại sau.");
  } finally {
    isExporting.value = false;
  }
};

const openLeadDetail = (leadId: number) => { leadDetailDrawerRef.value?.open(leadId); };
</script>