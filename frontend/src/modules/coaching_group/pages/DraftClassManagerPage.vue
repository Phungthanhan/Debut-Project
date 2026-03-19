<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Duyệt Lớp Đề Xuất (AI DRAFT) 🤖</h1>
        <p class="text-gray-500 text-sm mt-1">
          Xem chi tiết danh sách học viên do AI gom và phân công Giảng viên để Khai giảng.
        </p>
      </div>
      <el-button type="primary" plain @click="loadDraftClasses" :loading="loadingList" icon="Refresh">
        Làm mới danh sách
      </el-button>
    </div>

    <el-card shadow="never" class="rounded-xl border-gray-200">
      <el-table :data="draftClasses" v-loading="loadingList" stripe border height="calc(100vh - 250px)">
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="Thông tin Lớp Đề xuất" min-width="300">
          <template #default="{ row }">
            <div class="font-bold text-gray-800 text-base mb-1">{{ row.title }}</div>
            <div class="flex items-center gap-2">
              <el-tag size="small" type="warning" effect="light">DRAFT</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="Sĩ số" prop="targetStudentCount" width="100" align="center" />
        <el-table-column label="Hành động" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="success" icon="View" size="default" class="font-bold" @click="openApproveDialog(row)">
              Xem & Chốt
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog 
      v-model="dialogVisible" 
      :title="`Chi tiết & Chốt Khai giảng - #${selectedClass?.id}`" 
      width="900px" 
      destroy-on-close
      class="rounded-xl"
      top="5vh"
    >
      <div v-if="selectedClass" class="grid grid-cols-1 md:grid-cols-2 gap-6">
        
        <div class="border-r border-gray-200 pr-4">
          <h3 class="font-bold text-gray-800 mb-3 flex items-center justify-between">
            <span>Danh sách Học viên ({{ draftStudents.length }})</span>
            <el-tag size="small" type="info">{{ selectedClass.title }}</el-tag>
          </h3>
          
          <el-table :data="draftStudents" v-loading="loadingStudents" size="small" border height="350px">
            <el-table-column label="Tên học viên" min-width="150">
              <template #default="{ row }">
                <div class="font-bold text-gray-700">{{ row.studentName }}</div>
                <div class="text-xs text-gray-500">{{ row.targetType }}</div>
              </template>
            </el-table-column>
            <el-table-column label="Thẻ tính cách" width="120" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.discType" size="small">{{ row.discType }}</el-tag>
                <span v-else class="text-gray-400 text-xs">Chưa test</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="pl-2">
          <div class="mb-6 p-4 bg-indigo-50 rounded-lg border border-indigo-100">
            <h3 class="font-bold text-indigo-800 text-lg mb-1">Quyết định Khai giảng</h3>
            <p class="text-xs text-indigo-600">Dựa vào danh sách học sinh bên cạnh, hãy chọn Giảng viên phù hợp nhất.</p>
          </div>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="1. Phân công Giảng viên (Coach)" required>
              <el-select 
                v-model="approveForm.coachId" 
                filterable 
                placeholder="Gõ tên để tìm Giảng viên..." 
                class="w-full"
                size="large"
              >
                <el-option 
                  v-for="coach in availableCoaches" 
                  :key="coach.id" 
                  :label="`${coach.fullName} (Nhóm ${coach.discType || '?'})`" 
                  :value="coach.id" 
                />
              </el-select>
            </el-form-item>

            <el-form-item label="2. Chọn Giờ Khai giảng (Buổi 1)" required>
              <el-date-picker 
                v-model="approveForm.timeSlot" 
                type="datetime" 
                placeholder="Chọn ngày và giờ học" 
                format="DD/MM/YYYY HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                class="w-full"
                size="large"
              />
            </el-form-item>
          </el-form>

          <div class="mt-8 flex justify-end gap-3">
            <el-button @click="dialogVisible = false">Hủy bỏ</el-button>
            <el-button type="success" :loading="isApproving" @click="submitApprove" size="large" class="font-bold w-full">
              <el-icon class="mr-2"><Check /></el-icon> CHỐT MỞ LỚP
            </el-button>
          </div>
        </div>

      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { storeToRefs } from 'pinia'; // Dùng storeToRefs để giữ tính Reactive
import { ElMessage } from 'element-plus';
import { Check, View, Refresh } from '@element-plus/icons-vue';
import { useAdminStore } from '../stores/admin.store';

// --- KHỞI TẠO STORE ---
const adminStore = useAdminStore();

// --- STATE TỪ STORE ---
// Sử dụng storeToRefs để template tự động cập nhật khi data trong store thay đổi
const { draftClasses, availableCoaches, draftStudents, loadingStudents } = storeToRefs(adminStore);

// --- STATE CỦA RIÊNG COMPONENT (UI State) ---
const loadingList = ref(false);
const dialogVisible = ref(false);
const isApproving = ref(false);
const selectedClass = ref<any>(null); 

const approveForm = ref({
  coachId: undefined as number | undefined,
  timeSlot: ''
});

// --- ACTIONS GỌI XUỐNG STORE ---
const loadDraftClasses = async () => {
  loadingList.value = true;
  await adminStore.fetchDraftClasses();
  loadingList.value = false;
};

const loadCoaches = async () => {
  await adminStore.fetchAvailableCoaches();
};

const openApproveDialog = (row: any) => {
  selectedClass.value = row;
  approveForm.value = { coachId: undefined, timeSlot: '' };
  dialogVisible.value = true;
  
  // Gọi store để lấy danh sách học sinh của lớp này
  adminStore.fetchStudentsInClass(row.id);
};

const submitApprove = async () => {
  if (!approveForm.value.coachId) return ElMessage.warning('Vui lòng chọn Giảng viên!');
  if (!approveForm.value.timeSlot) return ElMessage.warning('Vui lòng chọn Giờ khai giảng!');

  isApproving.value = true;
  try {
    const success = await adminStore.approveDraftClass(
      selectedClass.value.id, 
      { coachId: approveForm.value.coachId, timeSlot: approveForm.value.timeSlot }
    );

    if (success) {
      dialogVisible.value = false;
      loadDraftClasses(); // Cập nhật lại danh sách lớp nháp
    }
  } finally {
    isApproving.value = false;
  }
};

// --- LIFECYCLE ---
onMounted(() => {
  loadDraftClasses();
  loadCoaches();
});
</script>