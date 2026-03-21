<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-6 flex justify-between items-end">
      <div>
        <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Giám sát & Điều phối Bể chờ 🌊</h1>
        <p class="text-gray-500 mt-2">Phân loại theo Phân khúc - Lộ trình - Buổi học.</p>
      </div>
      <el-button type="primary" size="large" class="font-bold shadow-md rounded-xl" @click="store.fetchHeatmap" :loading="store.loadingHeatmap">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới dữ liệu
      </el-button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-5 mb-8">
      <el-card shadow="hover" class="rounded-2xl border border-indigo-100 bg-white">
        <div class="flex items-start gap-4">
          <div class="w-14 h-14 bg-indigo-50 text-indigo-600 rounded-2xl flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><Connection /></el-icon>
          </div>
          <div class="flex-1">
            <h3 class="font-bold text-lg text-gray-800 leading-tight">AI Quét & Khớp Lớp</h3>
            <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Thuật toán tự động tìm Giảng viên phù hợp và gom học sinh đủ điều kiện thành lớp mới.</p>
            <el-button type="primary" class="w-full font-bold shadow-sm" :loading="loadingMatch" @click="runJob('match')">
              Chạy Thuật Toán
            </el-button>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="rounded-2xl border border-orange-100 bg-white">
        <div class="flex items-start gap-4">
          <div class="w-14 h-14 bg-orange-50 text-orange-500 rounded-2xl flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><MagicStick /></el-icon>
          </div>
          <div class="flex-1">
            <h3 class="font-bold text-lg text-gray-800 leading-tight">Cơ Chế Nới Lỏng (Fallback)</h3>
            <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Ép mở lớp cho những học sinh đã chờ quá lâu bằng cách tự động giảm yêu cầu sĩ số.</p>
            <el-button type="warning" class="w-full font-bold shadow-sm" :loading="loadingFallback" @click="runJob('fallback')">
              Ép Mở Lớp
            </el-button>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="rounded-2xl border border-red-100 bg-white">
        <div class="flex items-start gap-4">
          <div class="w-14 h-14 bg-red-50 text-red-600 rounded-2xl flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><Timer /></el-icon>
          </div>
          <div class="flex-1">
            <h3 class="font-bold text-lg text-gray-800 leading-tight">Kiểm tra Deadline</h3>
            <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Rà soát phạt học sinh quá hạn thanh toán hoặc cố tình không nộp bài khảo sát.</p>
            <el-button type="danger" plain class="w-full font-bold shadow-sm" :loading="loadingDeadline" @click="runJob('deadline')">
              Quét Hạn Chót
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <el-card shadow="never" class="rounded-2xl border-gray-200" v-loading="store.loadingHeatmap">
      
      <div v-if="Object.keys(groupedHeatmap).length === 0" class="py-20 flex flex-col items-center justify-center text-gray-400">
        <el-icon class="text-5xl mb-3 opacity-50"><Opportunity /></el-icon>
        <p>Bể chờ hiện đang trống. Tuyệt vời!</p>
      </div>

      <el-tabs v-else v-model="activeTargetTab" class="custom-tabs">
        <el-tab-pane 
          v-for="(targetGroup, targetKey) in groupedHeatmap" 
          :key="targetKey" 
          :label="formatTargetType(targetKey.toString())" 
          :name="targetKey.toString()"
        >
          <el-collapse v-model="activePathwayAccordions">
            <el-collapse-item 
              v-for="(pathwayGroup, pathwayKey) in targetGroup" 
              :key="pathwayKey" 
              :name="pathwayKey.toString()"
            >
              <template #title>
                <div class="font-bold text-lg text-indigo-900 flex items-center gap-2">
                  <el-icon><Collection /></el-icon>
                  {{ pathwayKey }}
                  <el-tag size="small" type="danger" effect="dark" round class="ml-2">
                    {{ calculateTotalWaiting(pathwayGroup) }} học viên chờ
                  </el-tag>
                </div>
              </template>

              <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 pt-4">
                <el-tooltip v-for="(item, idx) in pathwayGroup" :key="idx" content="Click để xem & ghép lớp thủ công" placement="top">
                  <div 
                    class="relative rounded-2xl p-5 border-2 transition-all cursor-pointer hover:-translate-y-1"
                    :class="getHeatmapColor(item.waiting_count, item.has_overdue)"
                    @click="openCellDetails(item)"
                  >
                    <div v-if="item.has_overdue" class="absolute -top-3 -right-3 text-3xl animate-bounce drop-shadow-md" title="Có học sinh chờ quá 48 tiếng!">🚨</div>
                    <div v-else-if="item.waiting_count >= 5" class="absolute -top-3 -right-3 text-3xl drop-shadow-md">🔥</div>
                    
                    <div class="text-[10px] font-black uppercase tracking-widest opacity-70 mb-1 flex items-center gap-1">
                      <el-icon><Clock /></el-icon> {{ item.time_slot }}
                    </div>
                    <div class="text-xl font-black mb-4 flex items-center gap-2">
                      <el-tag size="small" type="info" effect="dark" class="border-0">{{ item.tag_key }}</el-tag>
                    </div>
                    
                    <div class="flex items-end justify-between mt-4">
                      <span class="text-sm font-semibold opacity-80">Sĩ số</span>
                      <span class="text-4xl font-black tracking-tighter">{{ item.waiting_count }}</span>
                    </div>
                  </div>
                </el-tooltip>
              </div>

            </el-collapse-item>
          </el-collapse>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-drawer v-model="showCellDetails" :title="`Chi tiết Bể chờ: Nhóm ${selectedCell?.tag_key} | ${selectedCell?.time_slot}`" size="500px" destroy-on-close>
      <div class="h-full flex flex-col px-2">
        
        <div class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-4 flex justify-between items-center">
          <div>
            <span class="text-sm font-bold text-indigo-900 block">Đang có sẵn:</span>
            <span class="text-2xl font-black text-indigo-700">{{ cellStudents.length }} học viên</span>
          </div>
          <el-button type="primary" size="small" class="font-bold shadow-md" @click="openManualClassDialog">
            Ghép Lớp Thủ Công
          </el-button>
        </div>

        <div v-loading="loadingCellStudents" class="flex-1 overflow-y-auto space-y-3 custom-scrollbar pr-2 pb-6">
          <div v-for="stu in cellStudents" :key="stu.studentId" 
               class="flex items-center gap-4 p-4 border rounded-xl shadow-sm transition-colors"
               :class="isOverdue(stu.createdAt) ? 'bg-red-50 border-red-300' : 'bg-white border-gray-200 hover:border-blue-300'"
          >
            <el-avatar :size="48" class="shadow-sm border-2 border-white font-bold" 
                       :class="isOverdue(stu.createdAt) ? 'bg-red-200 text-red-700' : 'bg-blue-100 text-blue-700'">
              {{ stu.studentName?.charAt(0) || 'U' }}
            </el-avatar>
            
            <div class="flex-1 min-w-0">
              <div class="font-bold truncate text-base" :class="isOverdue(stu.createdAt) ? 'text-red-900' : 'text-gray-900'">
                {{ stu.studentName }}
              </div>
              
              <div v-if="stu.bookingStatus === 'PROPOSED_MATCH'" class="mt-1 mb-1">
                <el-tag size="small" type="warning" effect="dark" class="font-bold border-0">
                  🔒 Đang kẹt ở Lớp Nháp khác
                </el-tag>
              </div>
              <div v-else-if="stu.bookingStatus === 'CONFIRMED'" class="mt-1 mb-1">
                <el-tag size="small" type="success" effect="dark" class="font-bold border-0">
                  ✅ VIP Đã nộp 100% tiền
                </el-tag>
              </div>
              
              <div class="text-xs flex items-center gap-1 mt-0.5" :class="isOverdue(stu.createdAt) ? 'text-red-600 font-bold' : 'text-gray-500'">
                <el-icon><Calendar /></el-icon> Đã chờ: {{ calculateWaitHours(stu.createdAt) }} tiếng
                <span v-if="isOverdue(stu.createdAt)" class="ml-1 animate-pulse">(Quá hạn!)</span>
              </div>
            </div>
            
            <div class="shrink-0 flex flex-col items-end gap-1">
              <el-tag v-if="stu.discType" size="small" type="danger" effect="plain" class="font-bold border-red-200 text-red-600">DISC_{{ stu.discType }}</el-tag>
              <el-tag v-if="stu.targetType" size="small" type="primary" effect="plain" class="font-bold">{{ stu.targetType }}</el-tag>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showCreateClassDialog" title="Tạo Lớp Nháp (Draft) Tùy Chỉnh" width="800px" destroy-on-close class="custom-dialog">
      <div v-loading="creatingClass" class="px-2">
        
        <div class="bg-gray-50 p-4 rounded-xl mb-5 border border-gray-200">
          <div class="grid grid-cols-2 gap-4 text-sm">
            <div>
              <span class="text-gray-500 block mb-1">Phân khúc:</span>
              <span class="font-bold text-gray-800">{{ formatTargetType(selectedCellTargetType) }}</span>
            </div>
            <div>
              <span class="text-gray-500 block mb-1">Tính cách (Tag):</span>
              <el-tag size="small" type="danger" effect="plain" class="font-bold">{{ selectedCell?.tag_key }}</el-tag>
            </div>
            <div class="col-span-2 border-t border-gray-200 pt-3 mt-1">
              <span class="text-gray-500 block mb-1">Lộ trình triển khai:</span>
              <span class="font-bold text-indigo-700 text-base">{{ selectedCellPathwayName }}</span>
            </div>
          </div>
        </div>

        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Thời gian bắt đầu (Dự kiến)" required>
              <el-date-picker v-model="newClassForm.startTime" type="datetime" placeholder="Chọn ngày giờ" class="w-full" format="DD/MM/YYYY HH:mm" />
            </el-form-item>
            <el-form-item label="Phân công Giảng viên (Tùy chọn)">
              <el-select v-model="newClassForm.coachId" placeholder="Chọn giảng viên" clearable class="w-full">
                <el-option v-for="coach in store.availableCoaches" :key="coach.id" :label="coach.fullName" :value="coach.id" />
              </el-select>
            </el-form-item>
          </div>
        </el-form>

        <div class="mt-2">
          <div class="flex justify-between items-end mb-3">
            <h4 class="font-bold text-gray-800">Học sinh được xếp vào lớp ({{ draftStudentsToGraft.length }})</h4>
            <el-button size="small" type="primary" plain @click="openAddMoreStudentModal">
              <el-icon class="mr-1"><Plus /></el-icon> Thêm thủ công
            </el-button>
          </div>

          <div class="border border-gray-200 rounded-xl overflow-hidden bg-white">
            <div v-if="draftStudentsToGraft.length === 0" class="p-6 text-center text-gray-400 text-sm">
              Chưa có học sinh nào được chọn.
            </div>
            
            <div v-else class="max-h-60 overflow-y-auto custom-scrollbar">
              <div v-for="(stu, index) in draftStudentsToGraft" :key="stu.studentId" 
                   class="flex items-center justify-between p-3 border-b border-gray-100 hover:bg-gray-50 transition-colors">
                
                <div class="flex items-center gap-3">
                  <el-avatar :size="36" class="bg-blue-100 text-blue-700 font-bold text-sm">
                    {{ stu.studentName?.charAt(0) || 'U' }}
                  </el-avatar>
                  <div>
                    <div class="font-bold text-gray-800 text-sm">{{ stu.studentName }}</div>
                    
                    <el-tag v-if="stu.bookingStatus === 'PROPOSED_MATCH'" size="small" type="warning" effect="dark" class="mt-1 text-[10px] border-0">
                      🔒 Đang kẹt ở Lớp Nháp khác
                    </el-tag>
                    <el-tag v-else-if="stu.bookingStatus === 'CONFIRMED'" size="small" type="success" effect="dark" class="mt-1 text-[10px] border-0">
                      ✅ VIP Đã nộp 100% tiền
                    </el-tag>
                    <el-tag v-else size="small" type="info" effect="plain" class="mt-1 text-[10px]">
                      Tự do
                    </el-tag>
                  </div>
                </div>

                <div v-if="stu.bookingStatus === 'PROPOSED_MATCH'">
                  <el-button type="info" disabled size="small" plain class="font-bold">
                    <el-icon class="mr-1"><Lock /></el-icon> Bị Khóa
                  </el-button>
                </div>
                <div v-else>
                  <el-button type="danger" link @click="removeStudentFromDraft(index)">
                    <el-icon class="text-lg"><CircleClose /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
          </div>

        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateClassDialog = false">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitDraftClass" :loading="creatingClass" class="font-bold px-6">
            Lưu Lớp Nháp
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="isSearchStudentModalVisible" title="🎣 Tìm & Vớt Học Viên Khác" width="600px" append-to-body class="custom-dialog">
      <div class="mb-4">
        <el-input 
          v-model="searchStudentQuery" 
          placeholder="Nhập Tên hoặc Email học viên..." 
          clearable 
          size="large"
          @keyup.enter="handleSearchPoolStudents"
        >
          <template #append>
            <el-button @click="handleSearchPoolStudents" :loading="loadingSearchStudents">
              <el-icon><Search /></el-icon> Tìm
            </el-button>
          </template>
        </el-input>
      </div>

      <div v-loading="loadingSearchStudents" class="max-h-[400px] overflow-y-auto custom-scrollbar pr-2">
        <div v-if="poolSearchResults.length === 0" class="text-center py-10 text-gray-500 bg-gray-50 rounded-xl border border-dashed border-gray-200">
          Gõ từ khóa và bấm Tìm kiếm để xem học sinh trong bể chờ.
        </div>
        
        <div v-else class="space-y-3">
          <div v-for="stu in poolSearchResults" :key="stu.studentId" 
               class="flex items-center justify-between p-3 border border-gray-200 rounded-xl bg-gray-50 hover:bg-white hover:border-indigo-300 transition-all shadow-sm">
            <div class="flex items-center gap-3">
              <el-avatar :size="36" class="bg-blue-100 text-blue-700 font-bold text-sm">
                {{ stu.studentName?.charAt(0) || 'U' }}
              </el-avatar>
              <div>
                <div class="font-bold text-gray-800 text-sm">{{ stu.studentName }}</div>
                
                <div class="text-[10px] text-gray-500 flex items-center gap-1 mt-0.5">
                  <span v-if="stu.discType" class="text-red-500 font-bold border border-red-100 bg-red-50 px-1 rounded">DISC_{{ stu.discType }}</span>
                  <span v-if="stu.bookingStatus === 'CONFIRMED'" class="text-green-600 font-bold border border-green-200 bg-green-50 px-1 rounded ml-1">VIP (100% Tiền)</span>
                </div>
              </div>
            </div>
            
            <div v-if="stu.bookingStatus === 'PROPOSED_MATCH'">
              <el-tooltip content="Học sinh đang bị nhốt trong 1 Lớp Nháp khác. Phải vào Lớp Nháp đó để xóa ra mới gắp được!" placement="top">
                <el-button type="info" size="small" disabled class="font-bold">
                  🔒 Đang bị khóa
                </el-button>
              </el-tooltip>
            </div>
            <div v-else>
              <el-button 
                :type="isStudentAlreadyInDraft(stu.studentId) ? 'info' : 'primary'" 
                size="small" 
                :plain="!isStudentAlreadyInDraft(stu.studentId)" 
                @click="addStudentToDraftGraft(stu)" 
                :disabled="isStudentAlreadyInDraft(stu.studentId)"
                class="font-bold"
              >
                {{ isStudentAlreadyInDraft(stu.studentId) ? 'Đã thêm ✔' : '+ Vớt' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
    </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAdminStore } from '../stores/admin.store';
import AdminService from '../services/admin.service';
import { Refresh, Connection, MagicStick, Timer, Opportunity, Clock, Calendar, DataLine, Collection, Plus, CircleClose, Search } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const store = useAdminStore();
const router = useRouter();

const activeTargetTab = ref(''); 
const activePathwayAccordions = ref<string[]>([]); 

// --- LOGIC JOB CONTROL ---
const loadingMatch = ref(false);
const loadingDeadline = ref(false);
const loadingFallback = ref(false);
const isSearchStudentModalVisible = ref(false);
const searchStudentQuery = ref('');
const poolSearchResults = ref<any[]>([]);
const loadingSearchStudents = ref(false);

const runJob = async (jobType: 'match' | 'deadline' | 'fallback') => {
  try {
    let res;
    if (jobType === 'match') {
      loadingMatch.value = true;
      res = await AdminService.runMatchJob();
      loadingMatch.value = false;
    } else if (jobType === 'deadline') {
      loadingDeadline.value = true;
      res = await AdminService.runDeadlineCheckJob();
      loadingDeadline.value = false;
    } else {
      loadingFallback.value = true;
      res = await AdminService.runFallbackJob();
      loadingFallback.value = false;
    }

    if (res?.code === 1000 || res?.code === 200) {
      ElMessage.success(`Thuật toán (${jobType}) đã chạy xong! Đang tải lại bể chờ...`);
      await store.fetchHeatmap();
    }
  } catch (e: any) {
    loadingMatch.value = loadingDeadline.value = loadingFallback.value = false;
    ElMessage.error(e.response?.data?.message || 'Lỗi khi kích hoạt Job');
  }
};

// --- LOGIC NHÓM DỮ LIỆU (GROUPING) ---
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

  // Sắp xếp
  for (const t in groups) {
    for (const p in groups[t]) {
      groups[t][p]?.sort((a, b) => b.waiting_count - a.waiting_count);
    }
  }

  // Tự động mở Tab và Accordion đầu tiên
  const targetKeys = Object.keys(groups);
  if (targetKeys.length > 0 && !activeTargetTab.value) {
    activeTargetTab.value = String(targetKeys[0]);
  }

  if (targetKeys.length > 0 && activeTargetTab.value) {
    const selectedGroup = groups[activeTargetTab.value];
    if (selectedGroup) {
      activePathwayAccordions.value = Object.keys(selectedGroup);
    }
  }

  return groups;
});

const calculateTotalWaiting = (pathwayGroup: any[]) => {
  return pathwayGroup.reduce((sum, item) => sum + item.waiting_count, 0);
};

const formatTargetType = (key: string) => {
  if (key === 'TARGET_9_11') return 'Lớp 9 đến Lớp 11';
  if (key === 'TARGET_12') return 'Lớp 12 & Đại học';
  return key;
};

const getHeatmapColor = (count: number, hasOverdue: boolean) => {
  if (hasOverdue) return 'bg-red-50 text-red-900 border-red-500 shadow-red-200 shadow-lg';
  if (count >= 5) return 'bg-indigo-500 text-white border-indigo-600 shadow-indigo-200 shadow-md';
  if (count >= 2) return 'bg-blue-50 text-blue-900 border-blue-200';
  return 'bg-white text-gray-700 border-gray-200 hover:border-gray-300'; 
};

// --- LOGIC CHI TIẾT Ô HEATMAP ---
const showCellDetails = ref(false);
const selectedCell = ref<any>(null);
const loadingCellStudents = ref(false);
const cellStudents = ref<any[]>([]);

const openCellDetails = async (cell: any) => {
  if (!cell || !cell.tag_key || !cell.time_slot) return;
  selectedCell.value = cell;
  showCellDetails.value = true;
  loadingCellStudents.value = true;
  
  try {
    const res = await AdminService.getStudentsInHeatmapCell(cell.tag_key, cell.time_slot);
    if (res.code === 1000) {
      cellStudents.value = res.result || [];
    }
  } catch (e) {
    ElMessage.error('Không tải được danh sách học viên');
  } finally {
    loadingCellStudents.value = false;
  }
};

const calculateWaitHours = (createdAt: string) => {
  if (!createdAt) return 0;
  const diffTime = Math.abs(new Date().getTime() - new Date(createdAt).getTime());
  return Math.floor(diffTime / (1000 * 60 * 60));
};

const isOverdue = (createdAt: string) => {
  return calculateWaitHours(createdAt) > 48;
};

// --- LOGIC DIALOG TẠO LỚP NHÁP TỪ POOL ---
const showCreateClassDialog = ref(false);
const creatingClass = ref(false);

const selectedCellTargetType = ref('');
const selectedCellPathwayName = ref('');

const newClassForm = ref({
  startTime: '',
  coachId: null
});

const draftStudentsToGraft = ref<any[]>([]);

const openManualClassDialog = () => {
  // 🔥 Đã Fix Lỗi TypeScript (Ép kiểu chuỗi an toàn)
  selectedCellTargetType.value = activeTargetTab.value ? String(activeTargetTab.value) : ''; 
  
const firstActiveAccordion = activePathwayAccordions.value.length > 0 
    ? String(activePathwayAccordions.value[0]) 
    : 'Lộ trình cơ bản';
    selectedCellPathwayName.value = firstActiveAccordion;

  draftStudentsToGraft.value = JSON.parse(JSON.stringify(cellStudents.value));

  newClassForm.value.startTime = '';
  newClassForm.value.coachId = null;

  if (store.availableCoaches.length === 0) {
    store.fetchAvailableCoaches();
  }

  showCreateClassDialog.value = true;
};

const removeStudentFromDraft = (index: number) => {
  draftStudentsToGraft.value.splice(index, 1);
};

const openAddMoreStudentModal = () => {
  isSearchStudentModalVisible.value = true;
  // Xóa trắng kết quả cũ mỗi khi mở lại
  searchStudentQuery.value = '';
  poolSearchResults.value = [];
  
  // (Tùy chọn) Tự động load 1 list học sinh gợi ý lúc vừa mở form
  handleSearchPoolStudents(); 
};

const handleSearchPoolStudents = async () => {
  loadingSearchStudents.value = true;
  try {
    // Truyền từ khóa và targetType (Lớp 12 hay Lớp 9) xuống để BE khoanh vùng tìm kiếm
    const res = await AdminService.searchPoolStudents(searchStudentQuery.value, selectedCellTargetType.value);
    
    if (res.code === 1000) {
      poolSearchResults.value = res.result || [];
    }
  } catch (e) {
    ElMessage.error('Lỗi khi tìm kiếm học sinh trong bể chờ');
  } finally {
    loadingSearchStudents.value = false;
  }
};

const isStudentAlreadyInDraft = (studentId: number) => {
  return draftStudentsToGraft.value.some(s => s.studentId === studentId);
};

const addStudentToDraftGraft = (student: any) => {
  if (isStudentAlreadyInDraft(student.studentId)) return;
  
  draftStudentsToGraft.value.push({
    studentId: student.studentId,
    studentName: student.studentName,
    discType: student.discType,
    targetType: student.targetType || selectedCellTargetType.value,
    createdAt: student.createdAt || new Date().toISOString(), // Lấy tạm hnay nếu ko có
    // Học sinh vớt manual thì coi như chưa ở DRAFT nào cho đơn giản
    isInOtherDraft: student.isInOtherDraft || false,
    isAlreadyMatched: student.isAlreadyMatched || false
  });
  
  ElMessage.success(`Đã vớt em ${student.studentName} vào danh sách dự kiến!`);
};

const submitDraftClass = async () => {
  if (!newClassForm.value.startTime) {
    ElMessage.warning('Vui lòng chọn thời gian bắt đầu dự kiến!');
    return;
  }
  
  if (draftStudentsToGraft.value.length === 0) {
    ElMessage.warning('Lớp phải có ít nhất 1 học sinh!');
    return;
  }

  creatingClass.value = true;
  try {
    const payload = {
      targetType: selectedCellTargetType.value,
      tagKey: selectedCell.value.tag_key,
      timeSlot: selectedCell.value.time_slot,
      startTime: newClassForm.value.startTime,
      coachId: newClassForm.value.coachId,
      studentIds: draftStudentsToGraft.value.map(s => s.studentId)
    };

    const res = await AdminService.createDraftClassFromPool(payload);
    
    if (res.code === 1000) {
      ElMessage.success('Đã tạo thành công Lớp Nháp (Draft)!');
      showCreateClassDialog.value = false;
      showCellDetails.value = false;
      await store.fetchHeatmap();
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Có lỗi khi tạo lớp nháp.');
  } finally {
    creatingClass.value = false;
  }
};

onMounted(() => { 
  store.fetchHeatmap(); 
});
</script>

<style scoped>
.custom-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: bold;
  color: #64748b;
}
.custom-tabs :deep(.el-tabs__item.is-active) {
  color: #4f46e5;
}
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
</style>