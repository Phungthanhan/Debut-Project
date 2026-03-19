<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Cấu hình Gói Lộ Trình (Pathways) 📦</h1>
        <p class="text-gray-500 text-sm mt-1">Đóng gói các buổi học thành một lộ trình hoàn chỉnh để học viên mua.</p>
      </div>
      <el-button @click="loadPathways" :loading="loadingList" icon="Refresh">Làm mới danh sách</el-button>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
      
      <div class="xl:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200">
          <template #header><h3 class="font-bold text-gray-800">Tạo Gói Lộ Trình mới</h3></template>
          
          <el-form label-position="top" @submit.prevent>
            <div class="grid grid-cols-2 gap-4">
              <el-form-item label="Tên Gói (Sản phẩm)" class="col-span-2">
                <el-input v-model="form.name" placeholder="VD: Khóa Luyện Thi Định Hướng Khối D" />
              </el-form-item>

              <el-form-item label="Đối tượng (Target)">
                <el-select v-model="form.targetAgeGroup" class="w-full">
                  <el-option label="Lớp 9 - 11" value="TARGET_9_11" />
                  <el-option label="Lớp 12" value="TARGET_12" />
                </el-select>
              </el-form-item>

              <el-form-item label="Giá trọn gói (VNĐ)">
                <el-input-number v-model="form.price" :min="0" :step="100000" class="w-full" controls-position="right" />
              </el-form-item>

              <el-form-item label="Tổng số buổi học">
                <el-input-number v-model="form.totalSessions" :min="1" :max="20" @change="handleSessionsChange" class="w-full" controls-position="right" />
              </el-form-item>

              <div class="flex gap-2">
                <el-form-item label="Sĩ số Min" class="w-1/2">
                  <el-input-number v-model="form.minStudents" :min="1" class="w-full" controls-position="right" />
                </el-form-item>
                <el-form-item label="Sĩ số Max" class="w-1/2">
                  <el-input-number v-model="form.maxStudents" :min="1" class="w-full" controls-position="right" />
                </el-form-item>
              </div>
            </div>

            <el-divider border-style="dashed">Thiết kế Giáo trình từng buổi</el-divider>

            <div v-for="(session, index) in form.sessions" :key="index" class="flex gap-4 mb-3 items-end">
              <el-form-item :label="`Buổi ${session.sessionIndex}`" class="flex-grow mb-0">
                <el-select v-model="session.blueprintId" placeholder="Chọn giáo trình (Blueprint)..." class="w-full" filterable>
                  <el-option 
                    v-for="bp in availableBlueprints" 
                    :key="bp.id" 
                    :label="bp.name" 
                    :value="bp.id" 
                  />
                </el-select>
              </el-form-item>
            </div>

            <el-button type="success" size="large" class="w-full font-bold mt-4" :loading="isSubmitting" @click="submitPathway">
              Đóng Gói Xuất Bản
            </el-button>
          </el-form>
        </el-card>
      </div>

      <div class="xl:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table :data="pathways" v-loading="loadingList" stripe border height="600px">
            
            <el-table-column label="Tên Gói" prop="name" min-width="200">
              <template #default="{ row }">
                <div class="font-bold text-gray-800">{{ row.name }}</div>
                <div class="text-xs text-gray-500">{{ row.targetAgeGroup }} | {{ row.totalSessions }} buổi</div>
              </template>
            </el-table-column>
            
            <el-table-column label="Quy mô" width="100" align="center">
              <template #default="{ row }">
                {{ row.minStudents }} - {{ row.maxStudents }} hs
              </template>
            </el-table-column>

            <el-table-column label="Giá bán" width="120" align="right">
              <template #default="{ row }">
                <span class="text-green-600 font-bold">{{ formatCurrency(row.price) }}</span>
              </template>
            </el-table-column>

          </el-table>
        </el-card>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import AdminService, { type BlueprintResponse, type PathwayDetailResponse } from '../services/admin.service';

const isSubmitting = ref(false);
const loadingList = ref(false);

const availableBlueprints = ref<BlueprintResponse[]>([]);
const pathways = ref<PathwayDetailResponse[]>([]);

// Cấu trúc Form Mua Gói
const form = ref({
  name: '',
  targetAgeGroup: 'TARGET_9_11',
  price: 1500000,
  totalSessions: 3,
  minStudents: 6,
  maxStudents: 12,
  sessions: [
    { sessionIndex: 1, blueprintId: undefined as number | undefined },
    { sessionIndex: 2, blueprintId: undefined as number | undefined },
    { sessionIndex: 3, blueprintId: undefined as number | undefined },
  ]
});

const formatCurrency = (val: number) => {
  if (!val && val !== 0) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

// Hàm tự động tăng/giảm mảng sessions khi Admin đổi tổng số buổi học
const handleSessionsChange = (val: number | undefined) => {
  if (!val) return;
  const currentLength = form.value.sessions.length;
  if (val > currentLength) {
    for (let i = currentLength + 1; i <= val; i++) {
      form.value.sessions.push({ sessionIndex: i, blueprintId: undefined });
    }
  } else if (val < currentLength) {
    form.value.sessions.splice(val);
  }
};

const loadBlueprints = async () => {
  try {
    const res = await AdminService.getAllBlueprints();
    if (res.code === 1000) availableBlueprints.value = res.result || [];
  } catch (e) {
    console.error(e);
  }
};

const loadPathways = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getAllPathways();
    if (res.code === 1000) pathways.value = res.result || [];
  } catch (e) {
    ElMessage.error('Không thể tải danh sách Gói lộ trình');
  } finally {
    loadingList.value = false;
  }
};

const submitPathway = async () => {
  if (!form.value.name) return ElMessage.warning('Vui lòng nhập tên Gói');
  
  // Kiểm tra xem đã chọn đủ giáo trình chưa
  const hasEmptySession = form.value.sessions.some(s => !s.blueprintId);
  if (hasEmptySession) return ElMessage.warning('Vui lòng chọn đủ giáo trình cho tất cả các buổi học!');

  isSubmitting.value = true;
  try {
    // Ép kiểu ép buộc do DTO nhận blueprintId là number
    const payload = {
      ...form.value,
      sessions: form.value.sessions.map(s => ({ sessionIndex: s.sessionIndex, blueprintId: s.blueprintId as number }))
    };

    const res = await AdminService.createPathway(payload);
    if (res.code === 1000) {
      ElMessage.success('Đã đóng gói Lộ Trình thành công!');
      loadPathways(); 
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Lỗi khi tạo Gói');
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  loadBlueprints(); // Load Blueprint để nhét vào Select
  loadPathways();   // Load bảng danh sách
});
</script>