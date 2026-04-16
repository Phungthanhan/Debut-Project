<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-6 flex flex-col lg:flex-row lg:justify-between lg:items-end gap-4">
      <div>
        <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Giám sát & Điều phối Bể chờ 🌊</h1>
        <p class="text-gray-500 mt-2">Phân loại và điều phối linh hoạt theo Lộ trình hoặc Lịch rảnh.</p>
      </div>
      
      <div class="flex flex-wrap items-center gap-4">
        <div class="flex bg-gray-200/60 p-1 rounded-xl border border-gray-200">
          <button 
            @click="viewMode = 'tags'"
            class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-bold transition-all duration-300"
            :class="viewMode === 'tags' ? 'bg-white text-indigo-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
          >
            <el-icon><Collection /></el-icon> Theo Lộ trình
          </button>
          <button 
            @click="viewMode = 'schedule'"
            class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-bold transition-all duration-300"
            :class="viewMode === 'schedule' ? 'bg-white text-orange-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
          >
            <el-icon><Calendar /></el-icon> Theo Lịch rảnh
          </button>
        </div>

        <BaseButton variant="outline" size="lg" @click="store.fetchHeatmap" :loading="store.loadingHeatmap">
          <el-icon class="mr-2"><Refresh /></el-icon> Làm mới
        </BaseButton>
      </div>
    </div>

    <PoolJobControls @show-report="handleJobReport" />

    <div v-if="viewMode === 'tags'" class="animate-in fade-in duration-300">
      <BaseCard type="default" class="p-0 border-gray-200" v-loading="store.loadingHeatmap">
        <div v-if="Object.keys(groupedHeatmap).length === 0" class="py-20 flex flex-col items-center justify-center text-gray-400">
          <el-icon class="text-5xl mb-3 opacity-50"><Opportunity /></el-icon>
          <p>Bể chờ hiện đang trống. Tuyệt vời!</p>
        </div>

        <el-tabs v-else v-model="activeTargetTab" class="custom-tabs px-6 pt-4 border-b border-gray-100">
          <el-tab-pane v-for="(targetGroup, targetKey) in groupedHeatmap" :key="targetKey" :label="formatTargetType(targetKey.toString())" :name="targetKey.toString()">
            <el-collapse v-model="activePathwayAccordions" class="mt-4 mb-6">
              <el-collapse-item v-for="(pathwayGroup, pathwayKey) in targetGroup" :key="pathwayKey" :name="pathwayKey.toString()">
                <template #title>
                  <div class="font-bold text-lg text-indigo-900 flex items-center gap-2">
                    <el-icon><Collection /></el-icon> {{ pathwayKey }}
                    <BaseBadge variant="destructive" size="sm" class="ml-2">{{ calculateTotalWaiting(pathwayGroup) }} học viên chờ</BaseBadge>
                  </div>
                </template>

                <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 pt-4">
                  <el-tooltip v-for="(item, idx) in pathwayGroup" :key="idx" content="Click để xem & ghép lớp thủ công" placement="top">
                    <div class="relative rounded-2xl p-5 border-2 transition-all cursor-pointer hover:-translate-y-1"
                         :class="getHeatmapColor(item.waiting_count, item.has_overdue)"
                         @click="openDetails(item, targetKey.toString(), pathwayKey.toString())">
                      <div v-if="item.has_overdue" class="absolute -top-3 -right-3 text-3xl animate-bounce drop-shadow-md">🚨</div>
                      <div v-else-if="item.waiting_count >= 5" class="absolute -top-3 -right-3 text-3xl drop-shadow-md">🔥</div>
                      
                      <div class="text-[10px] font-black uppercase tracking-widest opacity-70 mb-1 flex items-center gap-1">
                        <el-icon><User /></el-icon> NHÓM TÍNH CÁCH
                      </div>
                      <div class="text-xl font-black mb-4 flex items-center gap-2">
                        <BaseBadge variant="secondary" size="md">{{ item.tag_key }}</BaseBadge>
                      </div>
                      
                      <div class="flex items-end justify-between mt-4">
                        <span class="text-sm font-semibold opacity-80">Sĩ số chờ</span>
                        <span class="text-4xl font-black tracking-tighter">{{ item.waiting_count }}</span>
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

    <PoolScheduleMatrix v-else-if="viewMode === 'schedule'" @open-cell="handleOpenScheduleCell" />

    <PoolActionModals ref="modalsRef" :available-coaches="store.availableCoaches" @refresh-heatmap="store.fetchHeatmap" />

    <el-dialog v-model="isReportVisible" :title="`📊 Nhật ký hệ thống: ${reportData.title}`" width="600px">
      <div class="space-y-4">
        <div class="bg-emerald-50 text-emerald-800 p-4 rounded-xl border border-emerald-200">
          <div class="font-bold flex items-center gap-2 text-base"><el-icon><CircleCheckFilled /></el-icon> {{ reportData.message }}</div>
        </div>

        <div v-if="reportData.details && reportData.details.length > 0" class="border border-gray-200 rounded-xl overflow-hidden">
          <div class="bg-gray-50 px-4 py-2 font-bold text-gray-700 text-sm border-b border-gray-200">Chi tiết tác động hệ thống:</div>
          <ul class="divide-y divide-gray-100 max-h-60 overflow-y-auto">
            <li v-for="(log, idx) in reportData.details" :key="idx" class="px-4 py-3 text-sm text-gray-700 font-medium">
              • {{ log }}
            </li>
          </ul>
        </div>
        <div v-else class="text-center text-gray-500 text-sm py-4 italic">
          (Không có thay đổi dữ liệu nào được ghi nhận trong lần chạy này)
        </div>
      </div>
      <template #footer>
        <BaseButton variant="primary" @click="closeReportAndRefresh">Đã rõ & Làm mới Bể chờ</BaseButton>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAdminStore } from '../stores/admin.store';
import { Refresh, Opportunity, Collection, User, Calendar, CircleCheckFilled } from '@element-plus/icons-vue';

// Components
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import PoolJobControls from '../components/pool/PoolJobControls.vue';
import PoolActionModals from '../components/pool/PoolActionModals.vue';
import PoolScheduleMatrix from '../components/pool/PoolScheduleMatrix.vue'; // 🔥 Import Component Lịch Rảnh

const store = useAdminStore();

// Trạng thái View
const viewMode = ref<'tags' | 'schedule'>('tags'); // Mặc định mở theo Tags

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

const closeReportAndRefresh = () => {
  isReportVisible.value = false;
  store.fetchHeatmap();
};

// XỬ LÝ DỮ LIỆU (CHẾ ĐỘ TAGS)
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
      has_overdue: item.has_overdue || item.hasOverdue || false 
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
const getHeatmapColor = (count: number, hasOverdue: boolean) => {
  if (hasOverdue) return 'bg-red-50 text-red-900 border-red-500 shadow-red-200 shadow-lg';
  if (count >= 5) return 'bg-indigo-500 text-white border-indigo-600 shadow-indigo-200 shadow-md';
  if (count >= 2) return 'bg-blue-50 text-blue-900 border-blue-200';
  return 'bg-white text-gray-700 border-gray-200 hover:border-gray-300'; 
};

// ==============================================
// CÁC HÀM MỞ DRAWER CHI TIẾT Ô HEATMAP
// ==============================================

// 1. Mở từ Chế độ Tags (Lộ trình)
const openDetails = (item: any, target: string, pathway: string) => {
  if (store.availableCoaches.length === 0) store.fetchAvailableCoaches();
  modalsRef.value.openDrawer(item, target, pathway);
};

// 2. Mở từ Chế độ Lịch Rảnh (Ma trận)
const handleOpenScheduleCell = (cellData: any) => {
  if (store.availableCoaches.length === 0) store.fetchAvailableCoaches();
  modalsRef.value.openScheduleDrawer(cellData);
};

onMounted(() => { store.fetchHeatmap(); });
</script>

<style scoped>
.custom-tabs :deep(.el-tabs__item) { font-size: 16px; font-weight: bold; color: #64748b; }
.custom-tabs :deep(.el-tabs__item.is-active) { color: #4f46e5; }
</style>