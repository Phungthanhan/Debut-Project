<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-8">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 mb-6">
        <div>
          <h1 class="text-2xl font-black text-gray-900 tracking-tight">Sở Chỉ Huy: Vận Hành Lớp Học</h1>
          <p class="text-gray-500 text-sm mt-1">Điều phối Giáo trình, Mentor và giám sát chất lượng các chặng Coaching.</p>
        </div>
        <BaseButton v-permission="'COACHING_CLASS_CREATE'" variant="primary" size="lg" class="shadow-lg shadow-indigo-200 px-6 rounded-xl" @click="openCreateDrawer">
          <el-icon class="mr-2"><Plus /></el-icon> KHỞI TẠO LỚP MỚI
        </BaseButton>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default">
          <div class="w-12 h-12 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center"><el-icon class="text-2xl"><DataLine /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng Lớp Đang Chạy</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.inProgressCount || 0 }}</div>
          </div>
        </BaseCard>
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default">
          <div class="w-12 h-12 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center"><el-icon class="text-2xl"><Warning /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Lớp Nháp (Cần Duyệt)</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.draftCount || 0 }}</div>
          </div>
        </BaseCard>
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default">
          <div class="w-12 h-12 rounded-full bg-green-50 text-green-600 flex items-center justify-center"><el-icon class="text-2xl"><UserFilled /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng Học Viên Mới</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.totalEnrolledStudents || 0 }}</div>
          </div>
        </BaseCard>
      </div>
    </div>

    <BaseCard shadow="never" class="rounded-2xl border-gray-200 p-0 overflow-hidden">
      
      <div class="p-6 border-b border-[var(--border-color)] flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 bg-white">
        <div class="flex items-center gap-2 overflow-x-auto w-full xl:w-auto pb-2 xl:pb-0">
          <span class="text-sm font-bold text-gray-500 whitespace-nowrap">Lọc theo:</span>
          <el-radio-group v-model="statusFilter" @change="handleFilterChange" size="default" class="flex-shrink-0">
            <el-radio-button label="">Tất cả</el-radio-button>
            <el-radio-button label="DRAFT">Nháp</el-radio-button>
            <el-radio-button label="OPEN">Chờ khai giảng</el-radio-button>
            <el-radio-button label="IN_PROGRESS">Đang học</el-radio-button>
            <el-radio-button label="COMPLETED">Đã xong</el-radio-button>
            <el-radio-button label="CANCELLED">Đã hủy</el-radio-button>
          </el-radio-group>
        </div>

        <div class="w-full xl:w-80 relative">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm theo Mã, Tên Lớp, Mentor..."
            clearable
            size="large"
            :prefix-icon="Search"
            class="shadow-sm"
          />
        </div>
      </div>

      <el-table :data="paginatedClasses" v-loading="loadingClasses" style="width: 100%" :header-cell-style="{background:'#f8fafc', color:'#4b5563', fontWeight:'bold'}">
        
        <el-table-column label="Mã Lớp" prop="id" width="100" align="center">
          <template #default="{ row }">
            <span class="font-black text-[var(--color-primary)] bg-blue-50 px-2 py-1 rounded-md">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thông tin Lớp" min-width="250">
          <template #default="{ row }">
            <div class="font-bold text-[var(--text-primary)] text-base mb-1">{{ row.title }}</div>
            <div class="flex gap-2 items-center mt-1">
              <BaseBadge variant="secondary" size="sm" class="uppercase">BP-{{ row.blueprintId }}</BaseBadge>
              <span class="text-xs text-[var(--text-secondary)] font-medium truncate">{{ getBlueprintName(row.blueprintId) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Mentor Phụ Trách" min-width="220">
          <template #default="{ row }">
            <div v-if="row.instructorId" class="flex items-center gap-3">
              <BaseAvatar :name="row.instructorName" size="md" />
              <div class="flex flex-col">
                <span class="font-bold text-[var(--text-primary)] text-sm leading-tight">{{ row.instructorName }}</span>
                <span class="text-[11px] text-[var(--text-disabled)] leading-tight">Mã GV: {{ row.instructorId }}</span>
              </div>
            </div>
            <BaseBadge v-else variant="destructive" size="sm">⚠ Chưa phân công</BaseBadge>
          </template>
        </el-table-column>

        <el-table-column label="Lịch Học & Sĩ Số" min-width="180">
          <template #default="{ row }">
            <div class="text-sm font-medium text-[var(--text-secondary)] flex items-center gap-1.5 mb-1.5">
              <el-icon class="text-[var(--color-primary)]"><Calendar /></el-icon> {{ formatDate(row.startDate) }}
            </div>
            <el-tooltip content="Xem chi tiết học viên" placement="top">
              <div class="inline-flex items-center gap-1.5 bg-blue-50 text-[var(--color-primary)] px-2 py-0.5 rounded text-xs font-bold cursor-pointer hover:bg-blue-100 transition-colors" @click="viewStudents(row.id, row.title)">
                <el-icon><UserFilled /></el-icon> {{ row.enrolledCount || 0 }} / {{ row.capacity || 0 }} học viên
              </div>
            </el-tooltip>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <BaseBadge :variant="getStatusVariant(row.status)">
              {{ formatStatus(row.status) }}
            </BaseBadge>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="160" align="right" fixed="right">
          <template #default="{ row }">
            <div class="flex justify-end gap-2">
              <el-tooltip content="Vào phòng học (Dự giờ)" placement="top">
                <BaseButton variant="outline" size="icon" :disabled="!row.meetingUrl" @click="handleJoinMeet(row.meetingUrl)">
                  <el-icon><VideoCamera /></el-icon>
                </BaseButton>
              </el-tooltip>

              <el-tooltip content="Cài đặt Lớp" placement="top">
                <BaseButton v-permission="'COACHING_CLASS_UPDATE'" variant="primary" size="icon" @click="openEditDrawer(row)">
                  <el-icon><Setting /></el-icon>
                </BaseButton>
              </el-tooltip>

              <el-tooltip content="Hủy lớp khẩn cấp" placement="top">
                <el-popconfirm title="Học viên sẽ được nhả về Bể chờ. Tiếp tục?" confirm-button-text="Xác nhận Hủy" confirm-button-type="danger" @confirm="handleCancelClass(row.id)">
                  <template #reference>
                    <span>
                      <BaseButton v-permission="'COACHING_CLASS_CANCEL'" variant="destructive" size="icon" :disabled="['COMPLETED', 'CANCELLED'].includes(row.status)">
                        <el-icon><Delete /></el-icon>
                      </BaseButton>
                    </span>
                  </template>
                </el-popconfirm>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="p-4 flex justify-between items-center bg-gray-50 border-t border-gray-100">
        <div class="text-sm font-medium text-gray-500">
          Tổng cộng <strong class="text-[var(--color-primary)]">{{ filteredClasses.length }}</strong> lớp
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :background="true"
          layout="sizes, prev, pager, next, jumper"
          :total="filteredClasses.length"
        />
      </div>
    </BaseCard>

    <ClassFormDrawer 
      v-model:visible="isDrawerVisible" 
      :form-mode="formMode"
      :initial-data="formData"
      :pathways="pathways"
      :filtered-coaches="filteredCoaches"
      :operators="coachingOperators"
      :is-submitting="isSubmitting"
      @submit="submitForm"
      @blueprint-change="handleBlueprintChange"
      @filter-coach="filterCoach"
      @search-op="searchOp"
      @smart-booking="handleSmartBookingCoach" 
    />

    <ClassStudentsManager 
      v-model:visible="isStudentDrawerVisible"
      :class-title="selectedClassTitle"
      :students="draftStudents"
      :pool-students="availableStudentsPool"
      :loading="loadingStudents"
      @remove="removeStudent"
      @add="handleAddStudent"
      @open-pool="openAddStudentModal"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { storeToRefs } from 'pinia';
import { useAdminStore } from '../stores/admin.store';
import { Plus, Delete, Calendar, Setting, VideoCamera, DataLine, Warning, UserFilled, Search } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import axios from 'axios';

// Import Base Components
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';
import moment from "moment";
import ClassFormDrawer from '../components/ClassFormDrawer.vue';
import ClassStudentsManager from '../components/ClassStudentsManager.vue';

const adminStore = useAdminStore();
const { 
  coachingClasses, loadingClasses, availableCoaches, draftStudents, 
  loadingStudents, blueprints, pathways, availableStudentsPool, 
  coachingOperators, statistics 
} = storeToRefs(adminStore);

// --- STATE QUẢN LÝ UI CHUNG ---
const statusFilter = ref('');
const searchQuery = ref('');
const currentPage = ref(1);
const pageSize = ref(5);
const props = defineProps<{
  sessionData?: any;
}>();

// --- COMPUTED: XỬ LÝ LỖI SẮP XẾP & TÌM KIẾM ---
const filteredClasses = computed(() => {
  let result = [...coachingClasses.value];
  
  // 1. Lọc theo text search
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase();
    result = result.filter(c => 
      (c.title && c.title.toLowerCase().includes(q)) || 
      (c.id && c.id.toString().includes(q)) ||
      (c.instructorName && c.instructorName.toLowerCase().includes(q))
    );
  }

  // 2. Sắp xếp: ID mới nhất lên đầu (Khắc phục lỗi tạo lớp rớt xuống cuối bảng)
  return result.sort((a, b) => b.id - a.id);
});

const paginatedClasses = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredClasses.value.slice(start, end);
});

// Reset trang 1 khi search
watch(searchQuery, () => {
  currentPage.value = 1;
});

const handleFilterChange = (val: string) => {
  currentPage.value = 1;
  adminStore.fetchCoachingClasses(val); // Gọi API như logic cũ
};

// --- STATE & LOGIC CHO CLASS FORM DRAWER ---
const isDrawerVisible = ref(false);
const formMode = ref<'CREATE' | 'EDIT'>('CREATE');
const isSubmitting = ref(false);
const formData = ref({
  id: null as number | null,
  title: '',
  blueprintId: null as number | null,
  coachId: null as number | null,
  operatorId: null as number | null,
  operatorStatus: '',
  capacity: 10,
  timeSlot: '',
  status: 'DRAFT',
  meetingUrl: '',
  googleEventId: '',
  enrolledCount: 0
});

// Logic cho Form: Tìm Operator & Mentor
const searchOp = (query: string) => {
  if (query) adminStore.searchOperators(query);
};

const searchCoachQuery = ref('');
const filteredCoaches = computed(() => {
  if (!searchCoachQuery.value) return availableCoaches.value;
  const q = searchCoachQuery.value.toLowerCase();
  return availableCoaches.value.filter(c => 
    (c.fullName && c.fullName.toLowerCase().includes(q)) || 
    (c.email && c.email.toLowerCase().includes(q))
  );
});
const filterCoach = (query: string) => { searchCoachQuery.value = query; };

const handleBlueprintChange = (selectedBlueprintId: number) => {
  if (!pathways.value) return;
  for (const pw of pathways.value) {
    if (pw.sessions && pw.sessions.some((s: any) => s.blueprintId === selectedBlueprintId)) {
      formData.value.capacity = pw.maxStudents || 10;
      ElMessage.success(`Đã tự động cấu hình sĩ số tối đa là ${pw.maxStudents} học viên!`);
      break;
    }
  }
};

const openCreateDrawer = () => {
  formMode.value = 'CREATE';
  formData.value = { id: null, title: '', blueprintId: null, coachId: null, operatorId: null, operatorStatus: '', capacity: 10, timeSlot: '', status: 'DRAFT', meetingUrl: '', googleEventId: '', enrolledCount: 0 };
  isDrawerVisible.value = true;
};

const openEditDrawer = async (row: any) => {
  formMode.value = 'EDIT';
  let formattedTimeSlot = '';
  if (row.startDate) {
     // Dữ liệu API là "2026-04-26T19:30:00", nó đã chuẩn ISO rồi!
     formattedTimeSlot = row.startDate; 
  }
  
  formData.value = { 
    id: row.id, title: row.title, blueprintId: row.blueprintId,
    coachId: row.instructorId, operatorId: row.operatorId,
    operatorStatus: row.operatorStatus, capacity: row.capacity || 10,
    timeSlot: formattedTimeSlot, // TRUYỀN NGÀY VÀO FORM MỞ LỚP
    status: row.status,
    meetingUrl: row.meetingUrl || '', googleEventId: row.googleEventId || '',
    enrolledCount: row.enrolledCount || 0,
  };
  
  isDrawerVisible.value = true;
  
  if (row.operatorId && row.operatorName) {
    adminStore.coachingOperators = [{ id: row.operatorId, fullName: row.operatorName, email: 'Đã phân công' }];
  } else {
    adminStore.searchOperators('');
  }
  await adminStore.fetchClassLogs(row.id);
};

// Hàm Submit Form Lớn (Giữ nguyên vẹn logic cũ)
const submitForm = async (actionType: 'CREATE' | 'SAVE' | 'PUBLISH', submittedData: any) => {
  formData.value = { ...submittedData };

  isSubmitting.value = true;
  try {
    if (actionType === 'CREATE') {
      formData.value.status = 'DRAFT'; 
      const success = await adminStore.createManualClass({...formData.value});
      if (success) isDrawerVisible.value = false;
    } else {
        if (!formData.value.id) return;

        // XỬ LÝ NÚT "MỞ LỚP" VÀ TẠO LINK MEET TỰ ĐỘNG
        if (actionType === 'PUBLISH') {
          if (!formData.value.meetingUrl || formData.value.meetingUrl.trim() === '') {
            try {
              const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
              const res = await axios.post(`http://localhost:8080/api/v1/integrations/generate-meet`, 
                { 
                  title: formData.value.title,
                  startTime: moment((props.sessionData as any)?.start || (props.sessionData as any)?.startTime).format("YYYY-MM-DDTHH:mm:ss"),
                  endTime: moment((props.sessionData as any)?.end || (props.sessionData as any)?.endTime).format("YYYY-MM-DDTHH:mm:ss")
                }, 
                { headers: { Authorization: `Bearer ${token}` } }
              );
              
              if (res.data.code === 1000 && res.data.result) {
                formData.value.meetingUrl = res.data.result.link;
                formData.value.googleEventId = res.data.result.googleEventId;
                ElMessage.success("Đã tự động tạo Link Meet!");
              } else {
                return ElMessage.error(res.data?.message || "Không thể tạo link Meet tự động. Vui lòng nhập thủ công.");
              }
            } catch (e: any) {
              return ElMessage.error("Lỗi tạo Meet: " + (e.response?.data?.message || e.message));
            }
          }

          await adminStore.updateClass(formData.value.id, {...formData.value});
          const success = await adminStore.approveDraftClass(formData.value.id, {
            coachId: formData.value.coachId ?? 0,
            timeSlot: formData.value.timeSlot
          });

          if (success) {
            isDrawerVisible.value = false;
            await adminStore.fetchCoachingClasses();
            if (adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
          }

        } else {
          // NÚT "LƯU NHÁP"
          const success = await adminStore.updateClass(formData.value.id, {...formData.value});
          if (success) {
            ElMessage.success('Đã lưu thay đổi');
            isDrawerVisible.value = false;
          }
        }
      }
  } finally {
    isSubmitting.value = false;
  }
};

const handleJoinMeet = (url: string) => {
  if (!url) { return ElMessage.warning('Lớp học này chưa có link Meet!'); }
  const finalUrl = url.startsWith('http') ? url : `https://${url}`;
  window.open(finalUrl, '_blank');
};

const handleCancelClass = async (id: number) => {
  await adminStore.cancelClass(id);
};


// --- STATE & LOGIC CHO STUDENTS DRAWER ---
const isStudentDrawerVisible = ref(false);
const selectedClassId = ref<number>(0);
const selectedClassTitle = ref('');

const viewStudents = async (id: number, title: string) => {
  selectedClassId.value = id; 
  selectedClassTitle.value = title;
  isStudentDrawerVisible.value = true;
  await adminStore.fetchStudentsInClass(id);
};

const removeStudent = async (studentId: number) => {
  const success = await adminStore.removeStudentFromClass(selectedClassId.value, studentId);
  if (success) {
    ElMessage.success("Đã trả học viên về Bể chờ!");
    await adminStore.fetchStudentsInClass(selectedClassId.value);
    await adminStore.fetchCoachingClasses(); 
    if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
  }
};

const openAddStudentModal = async () => {
  if (!selectedClassId.value) return;
  await adminStore.fetchAvailableStudentsForClass(selectedClassId.value);
};

const handleAddStudent = async (studentId: number) => {
  const success = await adminStore.addStudentToClass(selectedClassId.value, studentId);
  if (success) {
    await adminStore.fetchStudentsInClass(selectedClassId.value);
    await adminStore.fetchCoachingClasses();
    if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
  }
};

// --- UTILITIES HIỂN THỊ ---
const formatDate = (dateString: string | null | undefined) => {
  if (!dateString) return 'Chưa xếp lịch'; // Đổi lại text cho thân thiện hơn
  
  const d = new Date(dateString);
  if (isNaN(d.getTime())) return 'Chưa xếp lịch'; // Handle invalid date strings
  
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate().toString().padStart(2, '0')}/${(d.getMonth() + 1).toString().padStart(2, '0')}/${d.getFullYear()}`;
};

const getBlueprintName = (id: number) => {
  if (!blueprints.value) return '';
  const bp = blueprints.value.find(b => b.id === id);
  return bp ? bp.name : 'Không xác định';
};

const getStatusVariant = (s: string): 'default' | 'primary' | 'success' | 'warning' | 'destructive' | 'secondary' | 'outline' | 'solid' => ({
  DRAFT: 'secondary',
  OPEN: 'primary',
  IN_PROGRESS: 'success',
  COMPLETED: 'default',
  CANCELLED: 'destructive'
}[s] as 'default' | 'primary' | 'success' | 'warning' | 'destructive' | 'secondary' | 'outline' | 'solid' || 'secondary');

// Hàm xử lý khi Component con bắn tín hiệu yêu cầu Smart Booking
const handleSmartBookingCoach = async (payload: { startTime: string, blueprintId: number, onComplete: Function }) => {
  try {
    // 1. Tìm thời lượng của Blueprint
    const bp = blueprints.value.find(b => b.id === payload.blueprintId);
    const duration = bp?.durationMinutes || 120; // Lấy duration hoặc mặc định 120p

    // 2. Gọi AI Suggest từ Store
    const bestCoachId = await adminStore.suggestCoach(payload.startTime, duration);
    
    // 3. Gọi callback truyền ID xuống Component con để tự fill
    payload.onComplete(bestCoachId);

  } catch (error) {
    // Nếu có lỗi cũng phải tắt loading ở con
    payload.onComplete(null); 
  }
};

const formatStatus = (s: string) => ({ 
  DRAFT: 'Nháp', 
  OPEN: 'Mở Bán', 
  IN_PROGRESS: 'Đang Học', 
  COMPLETED: 'Đã Xong', 
  CANCELLED: 'Đã Hủy' 
}[s] || s);
// --- INIT DATA ---
onMounted(async () => {
  adminStore.fetchCoachingClasses();
  if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
  if (availableCoaches.value.length === 0) adminStore.fetchAvailableCoaches();
  if (blueprints.value?.length === 0 && adminStore.fetchBlueprints) adminStore.fetchBlueprints();
  if (pathways.value?.length === 0 && adminStore.fetchPathways) adminStore.fetchPathways();
});
</script>