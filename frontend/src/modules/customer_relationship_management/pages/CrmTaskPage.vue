<template>
  <div class="p-6 max-w-[1000px] mx-auto min-h-[calc(100vh-80px)]">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-start gap-4 mb-8">
      <div>
        <h1 class="text-3xl font-bold text-slate-800 tracking-tight">📝 Công việc Hôm nay</h1>
        <p class="text-slate-500 text-base mt-2">
          Bạn đang có <span class="text-red-500 font-bold">{{ store.overdueCount }}</span> công việc quá hạn cần xử lý gấp!
        </p>
      </div>
      
      <div class="bg-white p-1 rounded-xl border border-slate-200 shadow-sm flex">
        <el-radio-group v-model="filterParams.status" @change="handleFilterChange" size="large" class="crm-task-radio">
          <el-radio-button label="">Tất cả</el-radio-button>
          <el-radio-button label="TODO">Cần làm</el-radio-button>
          <el-radio-button label="COMPLETED">Đã xong</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div class="space-y-4" v-loading="store.isLoading">
      <div 
        v-for="task in store.tasks" 
        :key="task.id"
        class="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm transition-all flex gap-4 items-start group hover:border-indigo-300"
        :class="{ 'opacity-60 bg-slate-50': task.status === 'COMPLETED' }"
      >
        <div class="mt-1 shrink-0">
          <div 
            class="w-7 h-7 rounded-full border-2 flex items-center justify-center cursor-pointer transition-colors"
            :class="task.status === 'COMPLETED' ? 'bg-emerald-500 border-emerald-500 text-white' : 'border-slate-300 hover:border-emerald-500 text-transparent hover:text-emerald-200'"
            @click="handleToggleTask(task)"
          >
            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
            </svg>
          </div>
        </div>

        <div class="flex-1 min-w-0">
          <div class="flex items-center gap-3 mb-1">
            <h3 
              class="text-lg font-bold text-slate-800 line-clamp-1"
              :class="{ 'line-through text-slate-400': task.status === 'COMPLETED' }"
            >
              {{ task.subject }}
            </h3>
            <el-tag size="small" :type="getTypeTag(task.taskType)" effect="plain" class="!rounded-md !border-none !font-bold">
              {{ getTypeName(task.taskType) }}
            </el-tag>
          </div>
          
          <p class="text-slate-600 text-sm mb-3 line-clamp-2" :class="{ 'line-through text-slate-400': task.status === 'COMPLETED' }">
            {{ task.description || 'Không có ghi chú thêm.' }}
          </p>

          <div class="flex items-center gap-4 text-xs font-medium">
            <div class="flex items-center gap-1 px-2 py-1 rounded-md" :class="getDateColor(task.dueDate, task.status)">
              🕒 {{ formatDateTime(task.dueDate) }}
            </div>
            <div 
              v-if="task.leadId"
              class="flex items-center gap-1 text-indigo-600 cursor-pointer hover:underline"
              @click="openLead(task.leadId)"
            >
              👤 {{ task.leadName || 'Xem khách hàng #' + task.leadId }}
            </div>
          </div>
        </div>

        <div class="shrink-0 opacity-0 group-hover:opacity-100 transition-opacity" v-if="task.status !== 'COMPLETED'">
          <el-button type="primary" text circle @click="openEditModal(task)">
            ✏️
          </el-button>
        </div>
      </div>

      <div v-if="!store.isLoading && store.tasks.length === 0" class="py-12 bg-white rounded-2xl border border-slate-200 text-center">
        <span class="text-6xl">🎉</span>
        <h3 class="text-lg font-bold text-slate-700 mt-4">Không có công việc nào!</h3>
        <p class="text-slate-500 mt-1">Bạn đã hoàn thành xuất sắc mọi nhiệm vụ.</p>
      </div>
    </div>

    <div class="mt-6 flex justify-end" v-if="store.totalElements > 0">
      <el-pagination
        v-model:current-page="filterParams.page"
        v-model:page-size="filterParams.size"
        layout="prev, pager, next"
        :total="store.totalElements"
        @current-change="loadData"
        class="!bg-transparent"
      />
    </div>

    <el-dialog v-model="showEditModal" title="✏️ Sửa Lịch Hẹn" width="500px" class="!rounded-2xl">
      <el-form :model="editForm" label-position="top">
        <el-form-item label="Tiêu đề">
          <el-input v-model="editForm.subject" />
        </el-form-item>
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Loại hình">
            <el-select v-model="editForm.taskType" class="w-full">
              <el-option label="Gọi điện lại" value="CALL" />
              <el-option label="Gửi Email" value="EMAIL" />
              <el-option label="Hẹn Gặp" value="MEETING" />
            </el-select>
          </el-form-item>
          <el-form-item label="Thời gian nhắc">
            <el-date-picker v-model="editForm.dueDate" type="datetime" format="DD/MM/YYYY HH:mm" class="w-full" />
          </el-form-item>
        </div>
        <el-form-item label="Ghi chú thêm">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="handleUpdateTask" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none">
          Lưu Thay Đổi
        </el-button>
      </template>
    </el-dialog>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useCrmTaskStore } from '../stores/crm-task.store';
import dayjs from 'dayjs';
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

dayjs.extend(isSameOrBefore);

const store = useCrmTaskStore();
const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);

const filterParams = reactive({
  page: 1,
  size: 20,
  status: 'TODO' // Mặc định mở lên là xem việc Cần làm
});

const showEditModal = ref(false);
const editingTaskId = ref<number | null>(null);
const editForm = reactive({ subject: '', taskType: 'CALL', description: '', dueDate: '' });

onMounted(() => {
  loadData();
  store.fetchOverdueCount();
});

const loadData = () => {
  store.fetchTasks({
    ...filterParams,
    page: filterParams.page - 1
  });
};

const handleFilterChange = () => {
  filterParams.page = 1;
  loadData();
};

const handleComplete = async (id: number) => {
  await store.toggleTaskStatus(id, 'COMPLETED');
};

const openEditModal = (task: any) => {
  editingTaskId.value = task.id;
  editForm.subject = task.subject;
  editForm.taskType = task.taskType;
  editForm.description = task.description;
  editForm.dueDate = task.dueDate;
  showEditModal.value = true;
};

const handleUpdateTask = async () => {
  if (!editingTaskId.value) return;
  const success = await store.updateTask(editingTaskId.value, editForm);
  if (success) {
    showEditModal.value = false;
    loadData(); // Load lại để lấy dữ liệu mới
  }
};

const openLead = (leadId: number) => {
  leadDetailDrawerRef.value?.open(leadId);
};

// Utils cho UI
const formatDateTime = (dateStr: string) => {
  if (!dateStr) return '';
  return dayjs(dateStr).format('HH:mm - DD/MM/YYYY');
};

const getDateColor = (dateStr: string, status: string) => {
  if (status === 'COMPLETED') return 'bg-slate-100 text-slate-500';
  const now = dayjs();
  const due = dayjs(dateStr);
  if (due.isBefore(now, 'minute')) return 'bg-red-50 text-red-600 font-bold border border-red-100'; // Quá hạn
  if (due.isSame(now, 'day')) return 'bg-orange-50 text-orange-600 font-bold border border-orange-100'; // Hôm nay
  return 'bg-blue-50 text-blue-600 border border-blue-100'; // Tương lai
};

const getTypeName = (type: string) => {
  const map: Record<string, string> = { CALL: 'Gọi điện', EMAIL: 'Gửi Email', MEETING: 'Hẹn gặp', CHAT: 'Nhắn tin' };
  return map[type] || type;
};

const getTypeTag = (type: string) => {
  const map: Record<string, string> = { CALL: 'primary', EMAIL: 'warning', MEETING: 'success' };
  return map[type] || 'info';
};
const handleToggleTask = async (task: any) => {
  // Xác định trạng thái muốn chuyển tới
  const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED';
  
  // Update mồi UI cho mượt (Optimistic UI)
  const oldStatus = task.status;
  task.status = newStatus;
  
  try {
    // Gọi store để lưu (bạn cần đảm bảo store.updateTask hỗ trợ truyền status)
    // Nếu bạn có hàm store.updateTaskStatus(id, status) thì càng tốt
    const success = await store.updateTask(task.id, { 
       subject: task.subject, 
       taskType: task.taskType, 
       description: task.description, 
       dueDate: task.dueDate,
       status: newStatus 
    });
    
    if (!success) {
      task.status = oldStatus; // Nếu lỗi trả về trạng thái cũ
    }
  } catch (error) {
    task.status = oldStatus;
  }
};
</script>

<style scoped>
/* Chỉnh lại style cho Radio button filter giống tab */
:deep(.crm-task-radio .el-radio-button__inner) {
  border: none !important;
  border-radius: 8px !important;
  padding: 8px 20px;
  color: #64748b;
  font-weight: 600;
  box-shadow: none !important;
  background: transparent;
}
:deep(.crm-task-radio .el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: #4f46e5 !important;
  color: white !important;
}
</style>