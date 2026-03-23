<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-6 flex justify-between items-end">
      <div>
        <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Giám sát & Điều phối Bể chờ 🌊</h1>
        <p class="text-gray-500 mt-2">Kích hoạt thuật toán ghép lớp tự động và theo dõi lưu lượng học viên chờ.</p>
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
            <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Ép mở lớp cho những học sinh đã chờ quá lâu bằng cách tự động giảm yêu cầu sĩ số tối thiểu.</p>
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

    <h2 class="text-xl font-bold text-gray-800 mb-4 flex items-center gap-2">
      <el-icon class="text-blue-500"><DataLine /></el-icon> Bản đồ Mật độ Chờ
    </h2>
    
    <el-card shadow="never" class="rounded-2xl border-gray-200" v-loading="store.loadingHeatmap">
      <div v-if="processedHeatmap.length === 0" class="py-20 flex flex-col items-center justify-center text-gray-400">
        <el-icon class="text-5xl mb-3 opacity-50"><Opportunity /></el-icon>
        <p>Bể chờ hiện đang trống. Tuyệt vời!</p>
      </div>

      <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
        <el-tooltip v-for="(item, idx) in processedHeatmap" :key="idx" content="Click để xem chi tiết học viên" placement="top">
          <div 
            class="relative rounded-2xl p-5 border-2 transition-all cursor-pointer hover:-translate-y-1"
            :class="getHeatmapColor(item.waiting_count)"
            @click="openCellDetails(item)"
          >
            <div v-if="item.waiting_count >= 10" class="absolute -top-3 -right-3 text-3xl animate-bounce drop-shadow-md">🔥</div>
            
            <div class="text-[10px] font-black uppercase tracking-widest opacity-70 mb-1 flex items-center gap-1">
              <el-icon><Clock /></el-icon> {{ item.time_slot }}
            </div>
            <div class="text-xl font-black mb-4 flex items-center gap-2">
              <el-tag size="small" type="info" effect="dark" class="border-0">{{ item.tag_key }}</el-tag>
            </div>
            
            <div class="flex items-end justify-between mt-4">
              <span class="text-sm font-semibold opacity-80">Sĩ số chờ</span>
              <span class="text-4xl font-black tracking-tighter">{{ item.waiting_count }}</span>
            </div>
          </div>
        </el-tooltip>
      </div>
    </el-card>

    <el-drawer v-model="showCellDetails" :title="`Chi tiết Bể chờ: Nhóm ${selectedCell?.tag_key} | ${selectedCell?.time_slot}`" size="450px" destroy-on-close>
      <div class="h-full flex flex-col px-2">
        <div class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-4 flex justify-between items-center">
          <div>
            <span class="text-sm font-bold text-indigo-900 block">Đang có sẵn:</span>
            <span class="text-2xl font-black text-indigo-700">{{ cellStudents.length }} học viên</span>
          </div>
          <el-button type="primary" size="small" class="font-bold shadow-md" @click="goToManualClassCreation">
            Tạo Lớp Nhóm Này
          </el-button>
        </div>

        <div v-loading="loadingCellStudents" class="flex-1 overflow-y-auto space-y-3 custom-scrollbar pr-2">
          <div v-for="stu in cellStudents" :key="stu.studentId" class="flex items-center gap-4 p-4 bg-white border border-gray-200 rounded-xl shadow-sm hover:border-blue-300 transition-colors">
            <el-avatar :size="48" class="shadow-sm border-2 border-white bg-blue-100 text-blue-700 font-bold">
              {{ stu.studentName?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="flex-1 min-w-0">
              <div class="font-bold text-gray-900 truncate text-base">{{ stu.studentName }}</div>
              <div class="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                <el-icon><Calendar /></el-icon> Đã chờ: {{ calculateWaitDays(stu.createdAt) }} ngày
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

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAdminStore } from '../stores/admin.store';
import AdminService from '../services/admin.service';
import { Refresh, Connection, MagicStick, Timer, Opportunity, Clock, Calendar, DataLine } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const store = useAdminStore();
const router = useRouter();

// --- LOGIC JOB CONTROL ---
const loadingMatch = ref(false);
const loadingDeadline = ref(false);
const loadingFallback = ref(false);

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

// --- LOGIC HEATMAP ---
// --- LOGIC HEATMAP (PHIÊN BẢN CÂN MỌI LOẠI DATA BACKEND) ---
// --- LOGIC HEATMAP (ĐÃ FIX CHUẨN VỚI BACKEND DTO) ---
const processedHeatmap = computed(() => {
  if (!store.heatmapData || !Array.isArray(store.heatmapData)) return [];
  
  return store.heatmapData.map((item: any) => ({
    time_slot: item.time_slot || item.timeSlot || 'FLEXIBLE',
    tag_key: item.tag_key || item.tagKey || 'UNKNOWN',
    waiting_count: item.waiting_count || item.waitingCount || 0
  })).sort((a, b) => b.waiting_count - a.waiting_count);
});

const getHeatmapColor = (count: number) => {
  if (count >= 10) return 'bg-red-500 text-white border-red-600 shadow-red-200 shadow-lg';
  if (count >= 5) return 'bg-orange-400 text-white border-orange-500 shadow-orange-200 shadow-md';
  if (count >= 2) return 'bg-blue-50 text-blue-900 border-blue-200';
  return 'bg-white text-gray-700 border-gray-200 hover:border-gray-300'; 
};

// --- LOGIC CHI TIẾT Ô HEATMAP ---
const showCellDetails = ref(false);
const selectedCell = ref<any>(null);
const loadingCellStudents = ref(false);
const cellStudents = ref<any[]>([]);

const openCellDetails = async (cell: any) => {
  if (!cell || !cell.tag_key || !cell.time_slot) {
    ElMessage.warning('Dữ liệu ô không hợp lệ!');
    return;
  }

  selectedCell.value = cell;
  showCellDetails.value = true;
  loadingCellStudents.value = true;
  
  try {
    // Truyền thẳng time_slot (đã có dạng MON_MORNING) xuống Backend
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

const goToManualClassCreation = () => {
  router.push({ name: 'AdminCoachingClassManager' });
};

const calculateWaitDays = (createdAt: string) => {
  if (!createdAt) return 0;
  const diffTime = Math.abs(new Date().getTime() - new Date(createdAt).getTime());
  return Math.floor(diffTime / (1000 * 60 * 60 * 24));
};

onMounted(() => { 
  store.fetchHeatmap(); 
});
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
</style>