<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-6 flex flex-col lg:flex-row lg:justify-between lg:items-end gap-4">
      <div>
        <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight flex items-center gap-3">
          Giám sát & Điều phối Bể chờ <span class="text-4xl animate-bounce">🌊</span>
        </h1>
        <p class="text-gray-500 mt-2 font-medium">Hệ thống AI gom nhóm tự động và công cụ phân bổ linh hoạt.</p>
      </div>
      
      <div class="flex flex-wrap items-center gap-4">
        <div class="flex bg-gray-200/60 p-1.5 rounded-xl border border-gray-200/80 shadow-inner">
          <button 
            @click="viewMode = 'drafts'"
            class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-bold transition-all duration-300"
            :class="viewMode === 'drafts' ? 'bg-white text-emerald-600 shadow-md transform scale-105' : 'text-gray-500 hover:text-gray-700 hover:bg-gray-100'"
          >
            <el-icon><MagicStick /></el-icon> AI Đề xuất
          </button>

          <button 
            @click="viewMode = 'tags'"
            class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-bold transition-all duration-300"
            :class="viewMode === 'tags' ? 'bg-white text-indigo-600 shadow-md transform scale-105' : 'text-gray-500 hover:text-gray-700 hover:bg-gray-100'"
          >
            <el-icon><Collection /></el-icon> Lộ trình (Tags)
          </button>
          
          <button 
            @click="viewMode = 'schedule'"
            class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-bold transition-all duration-300"
            :class="viewMode === 'schedule' ? 'bg-white text-orange-600 shadow-md transform scale-105' : 'text-gray-500 hover:text-gray-700 hover:bg-gray-100'"
          >
            <el-icon><Calendar /></el-icon> Kickoff (Lịch)
          </button>
        </div>

        <BaseButton variant="outline" size="lg" @click="handleGlobalRefresh" :loading="store.loadingHeatmap || loadingDrafts">
          <el-icon class="mr-2" :class="{'is-loading': store.loadingHeatmap || loadingDrafts}"><Refresh /></el-icon> Làm mới
        </BaseButton>
      </div>
    </div>

    <PoolJobControls @show-report="handleJobReport" />

    <div v-if="viewMode === 'drafts'" class="animate-in fade-in duration-300 zoom-in-95">
      <BaseCard type="default" class="p-6 border-emerald-100 shadow-sm bg-gradient-to-b from-emerald-50/30 to-transparent" v-loading="loadingDrafts">
        <div class="flex items-start justify-between mb-8">
          <div class="flex items-center gap-4">
            <div class="w-14 h-14 bg-emerald-100 text-emerald-600 rounded-2xl flex items-center justify-center shadow-inner">
              <el-icon class="text-3xl"><MagicStick /></el-icon>
            </div>
            <div>
              <h2 class="text-2xl font-black text-gray-800">Lớp Nháp Chờ Duyệt</h2>
              <p class="text-sm text-gray-500 mt-1 font-medium">Danh sách các lớp đã được AI gom đủ sĩ số. Vui lòng duyệt để phân Mentor.</p>
            </div>
          </div>
          <BaseBadge variant="success" size="lg" class="text-lg shadow-sm">
            {{ store.draftClasses.length }} Lớp sẵn sàng
          </BaseBadge>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
          <div v-if="store.draftClasses.length === 0" class="col-span-full py-16 text-center bg-gray-50/50 border-2 border-dashed border-gray-200 rounded-3xl">
            <el-icon class="text-6xl text-gray-300 mb-4"><Box /></el-icon>
            <h3 class="text-xl font-bold text-gray-400">Chưa có đề xuất mới</h3>
            <p class="text-sm text-gray-400 mt-2">Bạn có thể tự ghép lớp trong thẻ "Lộ trình" hoặc "Kickoff".</p>
          </div>

          <div 
            v-for="draft in store.draftClasses" 
            :key="draft.id"
            class="bg-white border border-gray-200 rounded-2xl p-6 hover:shadow-xl hover:border-emerald-300 hover:-translate-y-1 transition-all duration-300 group flex flex-col"
          >
            <div class="flex justify-between items-start border-b border-gray-100 pb-4 mb-4">
              <div class="flex-1 pr-4">
                <BaseBadge variant="warning" size="sm" class="mb-2 uppercase tracking-wider font-bold shadow-sm">🤖 AI Đề Xuất</BaseBadge>
                <h4 class="font-bold text-gray-900 text-xl leading-tight group-hover:text-emerald-700 transition-colors">{{ draft.title }}</h4>
              </div>
              <div class="flex items-start gap-2 shrink-0">
                <div class="text-center bg-emerald-50 px-4 py-2 rounded-xl border border-emerald-100">
                  <div class="text-[10px] uppercase font-bold text-emerald-600 mb-1 tracking-wider">Sĩ số</div>
                  <div class="font-black text-2xl text-emerald-700 leading-none">
                    {{ draft.enrolledCount || draft.currentCount }}<span class="text-sm text-emerald-400">/{{ draft.capacity || draft.targetCount }}</span>
                  </div>
                </div>
                
                <button @click="handleDeleteDraft(draft.id)" class="text-rose-400 hover:text-white hover:bg-rose-500 w-10 h-10 rounded-xl border border-rose-200 hover:border-rose-500 flex items-center justify-center transition-all bg-rose-50 shadow-sm" title="Xóa Lớp Nháp rác">
                  <el-icon class="text-lg"><Delete /></el-icon>
                </button>
              </div>
            </div>
            
            <div class="space-y-3 mb-6 flex-1">
              <div class="flex items-center gap-2 text-sm text-gray-600 bg-gray-50 p-2.5 rounded-lg border border-gray-100">
                <el-icon class="text-gray-400"><Calendar /></el-icon>
                <span class="font-medium">Dự kiến: <strong class="text-gray-800">{{ draft.startDate ? formatDraftDate(draft.startDate) : 'Chưa xếp lịch' }}</strong></span>
              </div>
              <div class="flex items-center gap-2 text-sm text-gray-600 bg-gray-50 p-2.5 rounded-lg border border-gray-100">
                <el-icon class="text-gray-400"><DataAnalysis /></el-icon>
                <span class="font-medium">Blueprint ID: <strong class="text-gray-800">#{{ draft.blueprintId }}</strong></span>
              </div>
            </div>

            <BaseButton variant="primary" class="w-full !h-12 shadow-lg shadow-emerald-200/50" @click="modalsRef.openApproveModal(draft)">
              <span class="font-bold tracking-wider text-sm flex items-center gap-2">
                <el-icon><Check /></el-icon> DUYỆT LỚP NÀY
              </span>
            </BaseButton>
          </div>
        </div>
      </BaseCard>
    </div>

    <div v-else-if="viewMode === 'tags'" class="animate-in fade-in duration-300 zoom-in-95">
      <BaseCard type="default" class="p-0 border-indigo-100 shadow-sm" v-loading="store.loadingHeatmap">
        <div v-if="Object.keys(groupedHeatmap).length === 0" class="py-24 flex flex-col items-center justify-center text-gray-400 bg-gray-50/30">
          <el-icon class="text-6xl mb-4 opacity-50"><Opportunity /></el-icon>
          <h3 class="text-xl font-bold">Bể chờ theo Lộ trình đang trống!</h3>
          <p class="mt-2">Tất cả học viên đã được phân lớp.</p>
        </div>

        <el-tabs v-else v-model="activeTargetTab" class="custom-tabs px-6 pt-4 border-b border-indigo-50 bg-white">
          <el-tab-pane v-for="(targetGroup, targetKey) in groupedHeatmap" :key="targetKey" :label="formatTargetType(targetKey.toString())" :name="targetKey.toString()">
            <el-collapse v-model="activePathwayAccordions" class="mt-6 mb-8 border-none space-y-4">
              <el-collapse-item v-for="(pathwayGroup, pathwayKey) in targetGroup" :key="pathwayKey" :name="pathwayKey.toString()" class="custom-collapse border border-gray-100 rounded-xl overflow-hidden shadow-sm">
                <template #title>
                  <div class="font-bold text-lg text-indigo-900 flex items-center gap-3 w-full pr-4">
                    <div class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center shrink-0">
                      <el-icon class="text-indigo-600"><Collection /></el-icon>
                    </div>
                    <span class="flex-1">{{ pathwayKey }}</span>
                    <BaseBadge variant="destructive" size="sm" class="shadow-sm">
                      Tổng chờ: {{ calculateTotalWaiting(pathwayGroup) }}
                    </BaseBadge>
                  </div>
                </template>

                <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-5 p-5 bg-gray-50/50">
                  <el-tooltip v-for="(item, idx) in pathwayGroup" :key="idx" content="Click để kéo-thả ghép lớp" placement="top">
                    <div class="relative rounded-2xl p-6 border-2 transition-all duration-300 cursor-pointer hover:-translate-y-1.5"
                         :class="getHeatmapColor(item.waiting_count, item.has_overdue, item.tag_key)"
                         @click="openDetails(item, targetKey.toString(), pathwayKey.toString())">
                      
                      <div v-if="item.has_overdue" class="absolute -top-3 -right-3 w-8 h-8 flex items-center justify-center bg-red-500 rounded-full text-white text-lg animate-bounce drop-shadow-md border-2 border-white z-10">🚨</div>
                      <div v-else-if="item.waiting_count >= 5" class="absolute -top-3 -right-3 w-8 h-8 flex items-center justify-center bg-orange-500 rounded-full text-white text-lg drop-shadow-md border-2 border-white z-10">🔥</div>
                      
                      <div class="text-[11px] font-black uppercase tracking-widest opacity-60 mb-2 flex items-center gap-1.5">
                        <el-icon><User /></el-icon> NHÓM TÍNH CÁCH
                      </div>
                      
                      <div class="text-2xl font-black mb-6">
                        <BaseBadge variant="secondary" size="lg" class="shadow-inner border border-gray-200/50">{{ item.tag_key }}</BaseBadge>
                      </div>
                      
                      <div class="flex items-end justify-between mt-auto">
                        <span class="text-sm font-bold opacity-75 uppercase tracking-wide">Đang chờ</span>
                        <span class="text-5xl font-black tracking-tighter leading-none">{{ item.waiting_count }}</span>
                      </div>
                    </div>
                  </el-tooltip>
                </div>
              </el-collapse-item>
            </el-collapse>
          </el-tab-pane>
        </el-tabs>
      </BaseCard>
    </div>

    <div v-else-if="viewMode === 'schedule'" class="animate-in fade-in duration-300 zoom-in-95">
      
      <div class="mb-4 bg-white p-4 rounded-xl border border-gray-200 shadow-sm flex items-center gap-4">
        <div class="w-10 h-10 bg-orange-50 text-orange-600 flex items-center justify-center rounded-lg">
          <el-icon class="text-xl"><Filter /></el-icon>
        </div>
        <div class="flex-1">
          <div class="text-sm font-bold text-gray-700 mb-1">Lọc theo Gói Lộ Trình (Pathway)</div>
          <el-select 
            v-model="store.selectedKickoffPathwayId" 
            placeholder="Tất cả lộ trình" 
            clearable 
            class="w-full md:w-80"
            @change="handleGlobalRefresh"
          >
            <el-option 
              v-for="pw in store.pathways" 
              :key="pw.id" 
              :label="pw.name" 
              :value="pw.id" 
            />
          </el-select>
        </div>
        <div class="text-xs text-gray-400 max-w-xs hidden lg:block">
          *Việc chọn cụ thể 1 lộ trình sẽ giúp bạn ghép lớp Buổi 1 (Kickoff) chính xác hơn, tránh trộn lẫn học sinh khác khóa.
        </div>
      </div>

      <PoolScheduleMatrix 
  :pathway-id="store.selectedKickoffPathwayId" 
  @open-cell="handleOpenScheduleCell" 
/>
    </div>

    <PoolActionModals ref="modalsRef" :available-coaches="store.availableCoaches" @refresh-heatmap="handleGlobalRefresh" />

    <el-dialog v-model="isReportVisible" class="custom-dialog" width="600px" destroy-on-close align-center>
      <template #header>
        <div class="flex items-center gap-2 text-xl font-black text-gray-800">
          <el-icon class="text-indigo-600"><DataLine /></el-icon> Nhật ký: {{ reportData.title }}
        </div>
      </template>

      <div class="space-y-5 px-2">
        <div class="bg-gradient-to-r from-emerald-50 to-teal-50 text-emerald-800 p-5 rounded-2xl border border-emerald-100 shadow-sm flex items-start gap-3">
          <el-icon class="text-2xl text-emerald-500 mt-0.5"><CircleCheckFilled /></el-icon>
          <div class="font-bold text-base leading-relaxed">{{ reportData.message }}</div>
        </div>

        <div v-if="reportData.details && reportData.details.length > 0" class="border border-gray-200 rounded-2xl overflow-hidden shadow-sm">
          <div class="bg-gray-50 px-5 py-3 font-bold text-gray-700 text-sm border-b border-gray-200 flex items-center gap-2">
            <el-icon><List /></el-icon> Chi tiết tác động:
          </div>
          <ul class="divide-y divide-gray-100 max-h-64 overflow-y-auto custom-scrollbar bg-white">
            <li v-for="(log, idx) in reportData.details" :key="idx" class="px-5 py-3 text-sm text-gray-600 font-medium flex gap-2">
              <span class="text-indigo-400">•</span> <span>{{ log }}</span>
            </li>
          </ul>
        </div>
        <div v-else class="text-center text-gray-400 text-sm py-8 italic bg-gray-50 rounded-2xl border border-dashed border-gray-200">
          (Không có thay đổi dữ liệu nào được ghi nhận)
        </div>
      </div>

      <template #footer>
        <div class="pt-2">
          <BaseButton variant="primary" size="lg" class="w-full !h-12 shadow-lg shadow-indigo-200" @click="closeReportAndRefresh">
            <span class="font-bold tracking-wider">ĐÃ RÕ & LÀM MỚI BỂ CHỜ</span>
          </BaseButton>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAdminStore } from '../stores/admin.store';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Refresh, Opportunity, Collection, User, Calendar, 
  CircleCheckFilled, MagicStick, Check, Box, DataLine, List, DataAnalysis, Delete
} from '@element-plus/icons-vue';

// Components
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import PoolJobControls from '../components/pool/PoolJobControls.vue';
import PoolActionModals from '../components/pool/PoolActionModals.vue';
import PoolScheduleMatrix from '../components/pool/PoolScheduleMatrix.vue';

const store = useAdminStore();

// Trạng thái View
const viewMode = ref<'drafts' | 'tags' | 'schedule'>('drafts'); // Mặc định mở theo Drafts
const loadingDrafts = ref(false);

// Các trạng thái của Tab & Accordion
const activeTargetTab = ref(''); 
const activePathwayAccordions = ref<string[]>([]); 
const modalsRef = ref<any>(null);

// LOGIC BÁO CÁO AI
const isReportVisible = ref(false);
const reportData = ref({ title: '', message: '', details: [] as any[] });

const handleJobReport = (data: { type: string, message: string, details: any[] }) => {
  reportData.value.title = data.type === 'match' ? 'AI Quét Lớp' : data.type === 'fallback' ? 'Cơ Chế Nới Lỏng' : 'Quét Deadline';
  reportData.value.message = data.message;
  reportData.value.details = data.details || [];
  isReportVisible.value = true;
};

// GLOBAL REFRESH (Làm mới toàn bộ data)
const handleGlobalRefresh = async () => {
  loadingDrafts.value = true;
  await Promise.all([
    store.fetchHeatmap(),
    store.fetchDraftClasses()
  ]);
  loadingDrafts.value = false;
};

const closeReportAndRefresh = () => {
  isReportVisible.value = false;
  handleGlobalRefresh();
};

// BỔ SUNG: XỬ LÝ XÓA LỚP NHÁP TRỰC TIẾP TRÊN GIAO DIỆN
const handleDeleteDraft = async (classId: number) => {
  try {
    await ElMessageBox.confirm(
      'Bạn có chắc chắn muốn XÓA lớp nháp này không? Toàn bộ học viên sẽ được giải phóng về lại Bể chờ.',
      'Dọn dẹp Lớp Nháp',
      { confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy', type: 'warning' }
    );

    const success = await store.removeDraftClass(classId);
    if (success) {
      handleGlobalRefresh(); // Tải lại toàn bộ giao diện
    }
  } catch (e) {
    // User cancelled
  }
};

// Hàm phụ trợ format ngày hiển thị ra UI cho đẹp
const formatDraftDate = (dateStr: string) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')} ${d.getDate().toString().padStart(2, '0')}/${(d.getMonth() + 1).toString().padStart(2, '0')}/${d.getFullYear()}`;
};

// XỬ LÝ DỮ LIỆU HEATMAP (VIEW 2)
const groupedHeatmap = computed(() => {
  if (!store.heatmapData || !Array.isArray(store.heatmapData)) return {};
  const groups: Record<string, Record<string, any[]>> = {};

  store.heatmapData.forEach((item: any) => {
    const targetType = item.target_type || item.targetType || 'Chưa phân loại';
    const pathwayKey = (item.pathway_name || item.pathwayName || 'Lộ trình Coaching') + ' - Buổi ' + (item.session_index || item.sessionIndex || 1);
    
    const processedItem = {
      time_slot: item.time_slot || item.timeSlot || 'FLEXIBLE',
      tag_key: item.tag_key || item.tagKey || 'UNKNOWN',
      waiting_count: item.waiting_count || item.waitingCount || 0,
      has_overdue: item.has_overdue || item.hasOverdue || false,
      // 🔥 BẮT BUỘC PHẢI THÊM 2 DÒNG NÀY ĐỂ TRUYỀN XUỐNG MODAL
      pathway_name: item.pathway_name || item.pathwayName || 'Lộ trình Coaching',
      session_index: item.session_index || item.sessionIndex || 1
    };

    if (!groups[targetType]) groups[targetType] = {};
    if (!groups[targetType][pathwayKey]) groups[targetType][pathwayKey] = [];
    groups[targetType][pathwayKey].push(processedItem);
  });

  for (const t in groups) { for (const p in groups[t]) { groups[t][p]?.sort((a, b) => b.waiting_count - a.waiting_count); } }
  const targetKeys = Object.keys(groups);
  if (targetKeys.length > 0 && !activeTargetTab.value) activeTargetTab.value = String(targetKeys[0]);
  if (targetKeys.length > 0 && activeTargetTab.value) { const selectedGroup = groups[activeTargetTab.value]; if (selectedGroup) activePathwayAccordions.value = Object.keys(selectedGroup); }

  return groups;
});

// Helper Functions
const calculateTotalWaiting = (pathwayGroup: any[]) => pathwayGroup.reduce((sum, item) => sum + item.waiting_count, 0);
const formatTargetType = (key: string) => key === 'TARGET_9_11' ? 'Lớp 9 đến Lớp 11' : key === 'TARGET_12' ? 'Lớp 12 & Đại học' : key;
const getHeatmapColor = (count: number, hasOverdue: boolean, tagKey?: string) => {
  // 🔥 Nếu là ô Nợ Survey -> Đổi sang màu Xám sọc đứt nét
  if (tagKey && tagKey.includes('CHƯA LÀM KHẢO SÁT')) {
    return 'bg-gray-100 text-gray-500 border-gray-300 border-dashed opacity-80 hover:opacity-100';
  }
  
  if (hasOverdue) return 'bg-red-50 text-red-900 border-red-300 shadow-[0_0_15px_rgba(239,68,68,0.3)] hover:shadow-[0_0_20px_rgba(239,68,68,0.5)] hover:border-red-400';
  if (count >= 5) return 'bg-gradient-to-br from-indigo-500 to-indigo-600 text-white border-indigo-600 shadow-lg shadow-indigo-200/50 hover:shadow-indigo-300/60';
  if (count >= 2) return 'bg-blue-50/80 text-blue-900 border-blue-200 hover:bg-blue-100 hover:border-blue-300';
  return 'bg-white text-gray-700 border-gray-200 hover:border-gray-300 hover:bg-gray-50'; 
};

// CÁC HÀM MỞ DRAWER CHI TIẾT
const openDetails = (item: any, target: string, pathway: string) => {
  if (store.availableCoaches.length === 0) store.fetchAvailableCoaches();
  modalsRef.value.openDrawer(item, target, pathway); // THIẾU PARAM!
};

const handleOpenScheduleCell = (cellData: any) => {
  if (store.availableCoaches.length === 0) store.fetchAvailableCoaches();
  modalsRef.value.openScheduleDrawer(cellData);
};

onMounted( async () => { 
  handleGlobalRefresh(); 
  if (store.pathways.length === 0) {
    await store.fetchPathways();
  }
});
</script>

<style scoped>
/* Tabs Styling */
.custom-tabs :deep(.el-tabs__header) { margin-bottom: 0; }
.custom-tabs :deep(.el-tabs__item) { font-size: 16px; font-weight: 800; color: #64748b; padding: 0 24px; transition: all 0.3s; }
.custom-tabs :deep(.el-tabs__item.is-active) { color: #4f46e5; }
.custom-tabs :deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: #f1f5f9; }
.custom-tabs :deep(.el-tabs__active-bar) { height: 3px; border-radius: 3px 3px 0 0; background-color: #4f46e5; }

/* Collapse Styling */
:deep(.custom-collapse .el-collapse-item__header) { border-bottom: 1px solid #f1f5f9; background-color: #fff; padding: 12px 16px; height: auto; transition: background-color 0.3s; }
:deep(.custom-collapse .el-collapse-item__header:hover) { background-color: #f8fafc; }
:deep(.custom-collapse .el-collapse-item__wrap) { border-bottom: none; }

/* Scrollbar */
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

/* Modal Styling */
:deep(.custom-dialog .el-dialog__header) { padding: 24px; border-bottom: 1px solid #f1f5f9; margin-bottom: 0; }
:deep(.custom-dialog .el-dialog__body) { padding: 24px; }
:deep(.custom-dialog .el-dialog__footer) { padding: 16px 24px 24px; border-top: 1px solid #f1f5f9; }
</style>