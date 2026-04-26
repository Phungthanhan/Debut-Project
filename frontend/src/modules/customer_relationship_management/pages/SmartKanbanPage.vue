// frontend/src/modules/customer_relationship_management/pages/SmartKanbanPage.vue
<template>
  <div class="w-full h-[calc(100vh-80px)] relative min-w-0">
    
    <div class="absolute inset-0 p-6 flex flex-col bg-slate-50/50 overflow-hidden">
      
      <div class="flex flex-col sm:flex-row justify-between gap-6 mb-4 shrink-0">
        <div class="flex-1 flex gap-6 items-center">
          <div>
            <h1 class="text-3xl font-black text-slate-800 tracking-tight">🎯 Smart Kanban Board</h1>
            <p class="text-slate-500 text-sm mt-1 font-medium">Khu vực làm việc chuyên sâu dành cho chiến thần Sale</p>
          </div>
          
          <div v-if="kpiData" class="flex-1 max-w-md bg-white p-3 rounded-xl shadow-sm border border-slate-200 ml-4">
            <div class="flex justify-between items-end mb-1.5">
              <span class="text-[11px] font-bold text-slate-500 uppercase tracking-wider">Tiến độ Tháng {{ currentMonth }}</span>
              <div class="text-right leading-none">
                <span class="text-lg font-black text-indigo-600">{{ formatCurrency(kpiData.actual) }}</span>
                <span class="text-[10px] font-bold text-slate-400"> / {{ formatCurrencyShort(kpiData.target) }}</span>
              </div>
            </div>
            <el-progress :percentage="kpiData.percentage" :stroke-width="10" :color="kpiColors" :show-text="false" />
          </div>
        </div>
        
        <div class="flex gap-3 items-center shrink-0">
          <el-button type="success" plain @click="openImportModal" class="!rounded-lg !font-bold">📥 Nhập Excel</el-button>
          <el-button type="warning" plain @click="exportExcel" class="!rounded-lg !font-bold" :loading="isExporting">📤 Xuất Excel</el-button>
          <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-md shadow-indigo-200 font-bold">
            <span class="mr-2">➕</span> Thêm Lead Nhanh
          </el-button>
        </div>
      </div>

      <div class="flex justify-between items-center mb-4 shrink-0">
        <div v-if="store.myPipelines.length > 0">
          <el-radio-group v-model="activePipelineId" size="large" @change="switchPipeline" class="pipeline-tabs shadow-sm">
            <el-radio-button v-for="p in store.myPipelines" :key="p.id" :label="p.id">
              <span class="px-2">{{ p.name }}</span>
            </el-radio-button>
          </el-radio-group>
        </div>

        <div class="bg-white px-3 py-2 rounded-xl shadow-sm border border-slate-200 flex gap-3 items-center">
          <el-input v-model="filters.keyword" placeholder="🔍 Tìm tên, SĐT..." class="w-56 !rounded-lg" clearable @input="handleFilterChange" />
          <el-select v-model="filters.tagId" placeholder="🏷️ Nhãn" clearable class="w-40 !rounded-lg" @change="handleFilterChange">
            <el-option v-for="tag in settingsStore.activeTags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
          <el-date-picker v-model="filters.dateRange" type="daterange" range-separator="-" start-placeholder="Từ ngày" end-placeholder="Đến ngày" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="!w-60 !rounded-lg" @change="handleFilterChange"/>
          <el-button @click="resetFilters" class="!rounded-lg" plain>Xóa lọc</el-button>
        </div>
      </div>

      <div class="flex-1 flex gap-6 overflow-hidden min-h-0 min-w-0" v-loading="store.isLoading">
        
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

              <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="handleScroll($event, col.stageId)">
                <draggable v-model="col.leads" item-key="id" group="leads" @start="onDragStart" @change="onDragChange($event, col)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
                  <template #item="{ element }">
                    <div :class="['bg-white p-3.5 rounded-xl border shadow-sm cursor-grab group relative transition-all', element.isSlaViolated ? 'border-rose-400 shadow-rose-100 bg-rose-50/30' : 'border-slate-200 hover:shadow-md hover:border-indigo-400']" @click="openLeadDetail(element.id)">
                      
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
                          <el-checkbox v-model="element.selected" @click.stop @change="handleSelectionChange" />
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
                          <el-button size="small" circle type="success" plain @click.stop="quickCall(element)"><span class="text-[10px]">📞</span></el-button>
                          <el-button size="small" circle type="primary" plain @click.stop="quickZalo(element)"><span class="font-bold text-[9px]">Zalo</span></el-button>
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
            <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="handleScroll($event, wonColumn.stageId)">
              <draggable v-model="wonColumn.leads" item-key="id" group="leads" @start="onDragStart" @change="onDragChange($event, wonColumn)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
                <template #item="{ element }">
                  <div class="bg-white p-3 rounded-xl border border-emerald-200 shadow-sm cursor-grab" @click="openLeadDetail(element.id)">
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
            <div class="flex-1 p-3 overflow-y-auto custom-scrollbar min-h-0 overscroll-contain" @scroll="handleScroll($event, lostColumn.stageId)">
              <draggable v-model="lostColumn.leads" item-key="id" group="leads" @start="onDragStart" @change="onDragChange($event, lostColumn)" class="min-h-[50px] flex flex-col gap-3" ghost-class="opacity-40" animation="200">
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

      <transition name="el-zoom-in-bottom">
        <div v-if="selectedLeadIds.length > 0" class="absolute bottom-6 left-1/2 -translate-x-1/2 bg-slate-800 text-white px-6 py-4 rounded-2xl shadow-2xl flex items-center gap-6 z-50 border border-slate-700">
          <div class="flex items-center gap-3">
            <span class="flex h-6 w-6 bg-indigo-500 text-white rounded-full items-center justify-center font-bold text-xs">{{ selectedLeadIds.length }}</span>
            <span class="font-bold text-sm">khách đang chọn</span>
          </div>
          <div class="h-6 w-px bg-slate-600"></div>
          <div class="flex items-center gap-3">
            <span class="text-sm font-medium text-slate-300">Chuyển sang bước:</span>
            <el-select v-model="bulkTargetStageId" placeholder="Chọn bước..." class="w-48" size="small">
              <el-option v-for="col in activeColumns" :key="col.stageId" :label="col.stageName" :value="col.stageId" />
            </el-select>
            <el-button type="primary" size="small" :disabled="!bulkTargetStageId" @click="submitBulkMove" class="!font-bold !rounded-lg" :loading="store.isLoading">Xác nhận</el-button>
          </div>
          <el-button link class="!text-slate-400 hover:!text-white absolute -top-2 -right-2 bg-slate-800 rounded-full" @click="clearSelection"><el-icon><Close /></el-icon></el-button>
        </div>
      </transition>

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
import { ref, computed, onMounted, reactive } from 'vue';
import draggable from 'vuedraggable';
import { Loading, Close } from '@element-plus/icons-vue';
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
const currentMonth = dayjs().format('MM/YYYY');
const kpiColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#10b981', percentage: 100 }
];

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

const getDaysStale = (lead: any) => {
  const lastActive = lead.lastInteractionAt || lead.createdAt;
  if (!lastActive) return 0;
  const diff = dayjs().diff(dayjs(lastActive), 'day');
  return diff > 0 ? diff : 0;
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
const formatCurrency = (value: number) => { if (!value) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value); };
const formatCurrencyShort = (value: number) => {
  if (!value) return '0';
  if (value >= 1000000) return (value / 1000000).toFixed(0) + ' Tr';
  return formatCurrency(value);
};
const formatDateTime = (val: string) => dayjs(val).format('HH:mm DD/MM');
</script>

<style scoped>
:deep(.pipeline-tabs) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 0; 
}

:deep(.pipeline-tabs .el-radio-button__inner) {
  border-radius: 12px !important; 
  border: 1px solid #e2e8f0 !important; 
  margin-right: 8px; 
  font-weight: 800; 
  color: #64748b; 
  background-color: white;
  box-shadow: none !important; 
}

:deep(.pipeline-tabs .el-radio-button.is-active .el-radio-button__inner) {
  background-color: #4f46e5 !important; 
  color: white !important; 
  border-color: #4f46e5 !important; 
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2) !important;
}

.custom-scrollbar::-webkit-scrollbar { width: 5px; height: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>