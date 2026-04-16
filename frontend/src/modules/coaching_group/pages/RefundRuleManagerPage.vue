<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
          <el-icon class="text-indigo-600"><Money /></el-icon> Cấu hình Luật Hoàn Tiền
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Điều chỉnh tỷ lệ phí và mô tả cho các mốc hoàn hủy đã được hệ thống thiết lập sẵn.
        </p>
      </div>
      <BaseButton variant="outline" @click="loadRules" :loading="loadingList">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới danh sách
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-3 gap-6">
      <div class="xl:col-span-1" v-permission="'COACHING_FINANCE_MANAGE'">
        <BaseCard class="sticky top-6 p-0 overflow-hidden shadow-never border-gray-200">
          <div class="p-4 bg-gray-50 border-b border-gray-100 flex justify-between items-center">
            <h3 class="font-bold text-gray-800 flex items-center gap-2">
              <el-icon class="text-indigo-600"><EditPen /></el-icon> Cập nhật tham số
            </h3>
            <BaseButton v-if="isEditing" variant="ghost" size="sm" @click="cancelEdit">
              Hủy
            </BaseButton>
          </div>

          <div class="p-5">
            <div v-if="!isEditing" class="py-10 text-center text-gray-400">
              <el-icon class="text-4xl mb-2"><Pointer /></el-icon>
              <p class="text-sm">Vui lòng chọn một Luật ở danh sách bên phải để chỉnh sửa.</p>
            </div>

            <el-form v-else ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
              
              <el-form-item label="Mã Luật (Hệ thống)">
                <el-input v-model="form.ruleCode" disabled class="font-mono font-bold" />
              </el-form-item>

              <el-form-item label="Tỷ lệ thu phí (%)" prop="feePercentage">
                <el-input-number 
                  v-model="form.feePercentage" 
                  :min="0" :max="100" :step="5" :precision="0"
                  class="w-full" 
                  controls-position="right" 
                />
                <div class="text-xs text-gray-400 mt-1">
                  Nhập số nguyên từ 0 - 100. VD: 30% là thu phí 30%, hoàn lại 70%.
                </div>
              </el-form-item>

              <el-form-item label="Mô tả / Điều kiện áp dụng" prop="description">
                <el-input 
                  v-model="form.description" 
                  type="textarea" :rows="4" 
                  placeholder="Nhập diễn giải chi tiết cho luật này..." 
                />
              </el-form-item>

              <BaseButton variant="primary" class="w-full h-11 font-bold mt-2" :loading="isSubmitting" @click="submitRule">
                <el-icon class="mr-2"><Monitor /></el-icon> Lưu Thay Đổi
              </BaseButton>
            </el-form>
          </div>
        </BaseCard>
      </div>

      <div class="xl:col-span-2">
        <BaseCard class="p-0 border-gray-200 h-full overflow-hidden shadow-never">
          <el-table :data="rulesList" v-loading="loadingList" stripe height="600px">
            
            <el-table-column label="Mã Luật" prop="ruleCode" width="160">
              <template #default="{ row }">
                <BaseBadge variant="secondary" class="font-mono uppercase">{{ row.ruleCode }}</BaseBadge>
              </template>
            </el-table-column>

            <el-table-column label="Tỷ lệ thu phí" width="120" align="center">
              <template #default="{ row }">
                <span class="font-black text-rose-600 text-base">-{{ row.feePercentage }}%</span>
              </template>
            </el-table-column>

            <el-table-column label="Mô tả chi tiết" min-width="250">
              <template #default="{ row }">
                <div class="text-sm text-gray-700 font-medium">{{ row.description }}</div>
                <div class="text-[10px] text-gray-400 mt-1">
                  Cập nhật: {{ formatDate(row.updatedAt) }}
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Trạng thái" width="100" align="center">
              <template #default="{ row }">
                <el-switch 
                  v-model="row.isActive" 
                  inline-prompt 
                  active-text="Bật" 
                  inactive-text="Tắt" 
                  :disabled="!hasPermission('COACHING_FINANCE_MANAGE')"
                  :before-change="() => confirmToggleRule(row)" 
                />
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="90" align="center" fixed="right">
              <template #default="{ row }">
                <BaseButton v-permission="'COACHING_FINANCE_MANAGE'" variant="outline" size="sm" class="text-indigo-600 border-indigo-200" @click="editRule(row)">
                  <el-icon><Edit /></el-icon> Sửa
                </BaseButton>
              </template>
            </el-table-column>

            <template #empty>
              <div class="py-10 text-gray-400 flex flex-col items-center">
                <el-icon class="text-4xl mb-2"><Document /></el-icon>
                <p>Hệ thống chưa thiết lập luật hoàn tiền nào.</p>
              </div>
            </template>
          </el-table>
        </BaseCard>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { Money, EditPen, Refresh, Monitor, Edit, Document, Pointer } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import AdminService from '../services/admin.service';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';

const authStore = useAuthStore();
const hasPermission = (perm: string) => authStore.hasPermission(perm);

// STATE
const loadingList = ref(false);
const isSubmitting = ref(false);
const isEditing = ref(false);
const editingId = ref<number | null>(null);
const rulesList = ref<any[]>([]);

const formRef = ref<FormInstance>();
const form = reactive({
  ruleCode: '',
  feePercentage: 0,
  description: ''
});

// ==========================================
// BỘ RULES VALIDATE CHỐNG XSS
// ==========================================
const rules = reactive<FormRules>({
  feePercentage: [
    { required: true, message: 'Bắt buộc thiết lập tỷ lệ phí', trigger: 'change' }
  ],
  description: [
    { required: true, message: 'Bắt buộc nhập mô tả để học viên nắm rõ', trigger: 'blur' },
    { max: 500, message: 'Mô tả tối đa 500 ký tự', trigger: 'blur' },
    // ANTI-XSS: Chặn các thẻ HTML nguy hiểm
    { pattern: /^[^<>]*$/, message: 'Mô tả không được chứa ký tự < hoặc >', trigger: 'blur' }
  ]
});

// --- UTILS ---
const formatDate = (isoStr: string) => {
  if (!isoStr) return '';
  return new Date(isoStr).toLocaleString('vi-VN', { hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric' });
};

// --- LOGIC GIAO TIẾP API ---
const loadRules = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getRefundRules();
    if (res.code === 1000) {
      rulesList.value = res.result || [];
    }
  } catch (e) {
    ElMessage.error("Không thể tải danh sách luật");
  } finally {
    loadingList.value = false;
  }
};

const editRule = (row: any) => {
  isEditing.value = true;
  editingId.value = row.id;
  
  // Đẩy data lên form
  form.ruleCode = row.ruleCode;
  form.feePercentage = row.feePercentage;
  form.description = row.description;
};

const cancelEdit = () => {
  isEditing.value = false;
  editingId.value = null;
  form.ruleCode = '';
  form.feePercentage = 0;
  form.description = '';
  if (formRef.value) formRef.value.clearValidate();
};

const submitRule = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    if (!editingId.value) return;

    isSubmitting.value = true;
    try {
      // Chỉ gửi lên % phí và mô tả (Không gửi mã luật để tránh lỗi backend map nhầm)
      const payload = {
        feePercentage: form.feePercentage,
        description: form.description
      };

      const res = await AdminService.updateRefundRule(editingId.value, payload);

      if (res.code === 1000) {
        ElMessage.success("Cập nhật tham số Luật thành công!");
        cancelEdit();
        loadRules();
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || "Lỗi khi cập nhật luật");
    } finally {
      isSubmitting.value = false;
    }
  });
};

const confirmToggleRule = (row: any) => {
  const actionName = row.isActive ? "TẮT" : "BẬT";
  
  return new Promise<boolean>((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionName} luật "${row.ruleCode}" không?`,
      "Xác nhận thao tác",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" }
    )
      .then(async () => {
        try {
          const res = await AdminService.toggleRefundRuleStatus(row.id);
          if (res.code === 1000) {
            resolve(true); 
          } else {
            reject(new Error("API Error"));
          }
        } catch (e: any) {
          ElMessage.error(e.response?.data?.message || "Lỗi khi thay đổi trạng thái");
          reject(e);
        }
      })
      .catch(() => {
        reject(new Error("Đã hủy thao tác"));
      });
  });
};

onMounted(() => {
  loadRules();
});
</script>