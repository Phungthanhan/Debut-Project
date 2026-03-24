<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Cấu hình Luật Hoàn Tiền 💸</h1>
        <p class="text-gray-500 text-sm mt-1">Quản lý các mức phí phạt khi học viên hoặc trung tâm hủy lớp.</p>
      </div>
      <el-button @click="store.fetchRefundRules" :loading="store.loadingRules" icon="Refresh">Làm mới dữ liệu</el-button>
    </div>

    <el-card shadow="never" class="rounded-xl border-gray-200 mb-6">
      <div class="bg-blue-50 text-blue-700 p-4 rounded-lg text-sm flex gap-3 items-start mb-4 border border-blue-100">
        <el-icon class="text-xl mt-0.5"><Warning /></el-icon>
        <div>
          <strong class="block mb-1">Lưu ý quan trọng từ Hệ thống:</strong>
          Các Mã luật (VD: BEFORE_48H) được cố định trong thuật toán khớp tiền tự động của hệ thống. Bạn không thể tạo thêm mã mới hay xóa mã cũ. 
          Tuy nhiên, bạn được toàn quyền điều chỉnh <strong>% Phí xử lý</strong> hoặc tắt các luật không còn áp dụng.
        </div>
      </div>

      <el-table :data="store.refundRules" v-loading="store.loadingRules" stripe border>
        
        <el-table-column label="Mã Luật (Hệ thống)" width="180">
          <template #default="{ row }">
            <el-tag type="info" effect="dark" class="font-bold font-mono tracking-wider">{{ row.ruleCode }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="Mô tả / Áp dụng cho trường hợp" min-width="300">
          <template #default="{ row }">
            <div class="text-gray-800 font-medium">{{ row.description }}</div>
            <div class="text-xs text-gray-400 mt-1">Cập nhật: {{ formatDate(row.updatedAt) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Phí xử lý / Phạt" width="150" align="center">
          <template #default="{ row }">
            <span class="text-red-600 font-black text-lg">{{ row.feePercentage }}%</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              inline-prompt
              active-text="Bật"
              inactive-text="Tắt"
              :disabled="!authStore.hasPermission('COACHING_REFUND_RULE_MANAGE')"
              :before-change="() => confirmToggleRule(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="80" align="center">
          <template #default="{ row }">
            <el-button v-permission="'COACHING_REFUND_RULE_MANAGE'" type="primary" link size="small" @click="openEditDialog(row)">
              <el-icon class="mr-1"><Edit /></el-icon>Sửa
            </el-button>
          </template>
        </el-table-column>

      </el-table>
    </el-card>

    <el-dialog v-model="showEditDialog" :title="`Cập nhật phí: ${editForm.ruleCode}`" width="500px" destroy-on-close class="custom-dialog">
      <el-form label-position="top">
        <el-form-item label="Mức phí xử lý/Phạt khấu trừ (%)">
          <el-input-number 
            v-model="editForm.feePercentage" 
            :min="0" :max="100" :step="5" 
            class="w-full" controls-position="right" size="large" 
          />
          <div class="text-xs text-gray-400 mt-1 w-full">Ví dụ: Điền 10, hệ thống sẽ tự động trừ 10% trên số tiền đã cọc khi hoàn trả.</div>
        </el-form-item>

        <el-form-item label="Mô tả nội bộ (Giải thích luật)">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">Hủy</el-button>
          <el-button v-permission="'COACHING_REFUND_RULE_MANAGE'" type="primary" @click="submitUpdate" :loading="isSubmitting" class="font-bold px-6">
            Lưu Cập Nhật
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Refresh, Warning, Edit } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useAdminStore } from '../stores/admin.store';
// 🛠️ ĐÃ THÊM: Import AuthStore
import { useAuthStore } from '@/modules/auth/stores/auth.store'; 

const authStore = useAuthStore();
const store = useAdminStore();

const showEditDialog = ref(false);
const isSubmitting = ref(false);
const editForm = ref({ id: 0, ruleCode: '', feePercentage: 0, description: '' });

const formatDate = (date: string) => {
  if (!date) return '';
  return new Date(date).toLocaleString('vi-VN');
};

const confirmToggleRule = (row: any) => {
  const actionName = row.isActive ? 'TẮT' : 'BẬT';
  return new Promise<boolean>((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionName} bộ luật "${row.ruleCode}" không? Nếu tắt, logic hoàn tiền cho trường hợp này có thể bị lỗi.`,
      'Cảnh báo hệ thống',
      { confirmButtonText: 'Đồng ý lật', cancelButtonText: 'Hủy', type: 'warning' }
    )
      .then(async () => {
        const success = await store.toggleRefundRuleStatus(row.id);
        if (success) resolve(true);
        else reject(new Error('Lỗi API'));
      })
      .catch(() => reject(new Error('Đã hủy')));
  });
};

const openEditDialog = (row: any) => {
  editForm.value = {
    id: row.id,
    ruleCode: row.ruleCode,
    feePercentage: row.feePercentage,
    description: row.description
  };
  showEditDialog.value = true;
};

const submitUpdate = async () => {
  isSubmitting.value = true;
  try {
    const payload = {
      feePercentage: editForm.value.feePercentage,
      description: editForm.value.description
    };
    const success = await store.updateRefundRule(editForm.value.id, payload);
    if (success) {
      showEditDialog.value = false;
    }
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  store.fetchRefundRules();
});
</script>