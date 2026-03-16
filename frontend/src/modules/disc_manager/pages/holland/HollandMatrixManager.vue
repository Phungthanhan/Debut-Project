<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Edit, Delete, Connection } from '@element-plus/icons-vue';
import DiscService from '../../services/disc.service';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const authStore = useAuthStore();
const loading = ref(false);
const matrices = ref<any[]>([]);

// Dialog state
const dialogVisible = ref(false);
const isEdit = ref(false);
const editingId = ref<number | null>(null);

const form = reactive({
  discType: '',
  hollandCodePattern: '',
  recommendedCareers: [] as string[],
  expertAdvice: ''
});

// Fetch dữ liệu
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await DiscService.getAssessmentMatrices();
    if (res.code === 1000) {
      matrices.value = res.result;
    }
  } catch (e) {
    ElMessage.error('Không thể tải dữ liệu ma trận');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchData();
});

// Xử lý mở Dialog Thêm mới
const openCreateDialog = () => {
  isEdit.value = false;
  editingId.value = null;
  form.discType = '';
  form.hollandCodePattern = '';
  form.recommendedCareers = [];
  form.expertAdvice = '';
  dialogVisible.value = true;
};

// Xử lý mở Dialog Cập nhật
const openEditDialog = (row: any) => {
  isEdit.value = true;
  editingId.value = row.id;
  form.discType = row.discType;
  form.hollandCodePattern = row.hollandCodePattern;
  // Parse từ JSON array string sang array thật (Nếu backend trả về chuỗi)
  try {
    form.recommendedCareers = typeof row.recommendedCareers === 'string' 
        ? JSON.parse(row.recommendedCareers) 
        : row.recommendedCareers;
  } catch(e) {
    form.recommendedCareers = [];
  }
  form.expertAdvice = row.expertAdvice;
  dialogVisible.value = true;
};

// Lưu Dữ liệu
const handleSubmit = async () => {
  if (!form.discType || !form.hollandCodePattern || form.recommendedCareers.length === 0) {
    ElMessage.warning('Vui lòng điền đầy đủ các trường bắt buộc');
    return;
  }

  loading.value = true;
  try {
    if (isEdit.value && editingId.value) {
      await DiscService.updateAssessmentMatrix(editingId.value, form);
      ElMessage.success('Cập nhật ma trận thành công');
    } else {
      await DiscService.createAssessmentMatrix(form);
      ElMessage.success('Thêm mới ma trận thành công');
    }
    dialogVisible.value = false;
    fetchData(); // Reload bảng
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Có lỗi xảy ra khi lưu');
  } finally {
    loading.value = false;
  }
};

// Xóa Dữ liệu
const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    'Bạn có chắc chắn muốn xóa cấu hình ma trận này?',
    'Cảnh báo',
    { confirmButtonText: 'Xóa', cancelButtonText: 'Hủy', type: 'error' }
  ).then(async () => {
    try {
      await DiscService.deleteAssessmentMatrix(id);
      ElMessage.success('Đã xóa thành công');
      fetchData();
    } catch (e) {
      ElMessage.error('Xóa thất bại');
    }
  });
};

const formatCareers = (careersData: any) => {
  try {
    const arr = typeof careersData === 'string' ? JSON.parse(careersData) : careersData;
    return Array.isArray(arr) ? arr : [];
  } catch (e) { return []; }
};
</script>

<template>
  <div class="page p-6 bg-slate-50 min-h-screen">
    <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
      
      <div class="flex justify-between items-center mb-6">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-indigo-100 text-indigo-600 rounded-lg flex items-center justify-center">
               <el-icon size="24"><Connection /></el-icon>
            </div>
            <div>
              <h1 class="text-xl font-bold text-slate-800">Ma trận Nghề nghiệp (DISC x Holland)</h1>
              <p class="text-sm text-slate-500">Cấu hình luật mapping gợi ý nghề nghiệp dựa trên tính cách & đam mê.</p>
            </div>
          </div>
          <el-button v-permission="'DISC_TEMPLATE_UPDATE'" type="primary" :icon="Plus" @click="openCreateDialog">Thêm quy tắc mới</el-button>
        </div>

      <el-table :data="matrices" v-loading="loading" style="width: 100%" class="border rounded-lg">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column label="Điều kiện Khớp (Matching Rule)" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-tag effect="dark" type="danger" class="font-bold">DISC: {{ row.discType }}</el-tag>
              <span class="text-slate-400 font-bold">+</span>
              <el-tag effect="dark" type="warning" class="font-bold">Holland: {{ row.hollandCodePattern }}</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Gợi ý Nghề nghiệp" min-width="250">
          <template #default="{ row }">
            <div class="flex flex-wrap gap-1">
              <el-tag 
                v-for="(career, idx) in formatCareers(row.recommendedCareers)" 
                :key="idx" 
                size="small" 
                type="info" 
                effect="plain"
              >
                {{ career }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="150" align="right">
          <template #default="{ row }">
            <el-button v-if="authStore.hasPermission('DISC_TEMPLATE_UPDATE')" type="primary" link :icon="Edit" @click="openEditDialog(row)">Sửa</el-button>
            <el-button v-if="authStore.hasPermission('DISC_TEMPLATE_DELETE')" type="danger" link :icon="Delete" @click="handleDelete(row.id)">Xóa</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog 
        v-model="dialogVisible" 
        :title="isEdit ? 'Chỉnh sửa quy tắc' : 'Thêm quy tắc Ma trận mới'" 
        width="600px" 
        top="5vh"
        destroy-on-close
      >
        <el-form :model="form" label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Nhóm DISC (Bắt buộc)" required>
              <el-input v-model="form.discType" placeholder="VD: D, DI, S..." class="uppercase" />
              <div class="text-xs text-slate-400 mt-1">Nhóm tính cách trội của user.</div>
            </el-form-item>

            <el-form-item label="Mã Holland Pattern (Bắt buộc)" required>
              <el-input v-model="form.hollandCodePattern" placeholder="VD: E%, %R%..." class="uppercase" />
              <div class="text-xs text-slate-400 mt-1">Sử dụng % để làm ký tự đại diện (VD: E% là bắt đầu bằng E).</div>
            </el-form-item>
          </div>

          <el-form-item label="Gợi ý Nghề nghiệp (Bắt buộc)" required>
            <el-select
              v-model="form.recommendedCareers"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="Gõ tên nghề nghiệp và nhấn Enter"
              class="w-full"
            >
            </el-select>
          </el-form-item>

          <el-form-item label="Lời khuyên từ Chuyên gia (Tùy chọn)">
            <el-input 
              v-model="form.expertAdvice" 
              type="textarea" 
              :rows="4" 
              placeholder="Nhập lời khuyên định hướng dành riêng cho nhóm này..." 
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <div class="flex justify-end gap-2">
            <el-button @click="dialogVisible = false">Hủy</el-button>
            <el-button v-permission="'DISC_TEMPLATE_UPDATE'" type="primary" :loading="loading" @click="handleSubmit">
              Lưu cấu hình
            </el-button>
          </div>
        </template>
      </el-dialog>

    </div>
  </div>
</template>

<style scoped>
.uppercase :deep(.el-input__inner) {
  text-transform: uppercase;
}
</style>