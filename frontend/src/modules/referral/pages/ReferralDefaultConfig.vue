// frontend/src/modules/referral/pages/ReferralDefaultConfig.vue
<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    <div class="max-w-4xl mx-auto">
      
      <div class="mb-8 flex justify-between items-start">
        <div>
          <h1 class="text-2xl font-black text-gray-800 tracking-tight flex items-center gap-2">
            <el-icon class="text-indigo-600"><Setting /></el-icon> Cấu hình Mặc định Referral
          </h1>
          <p class="text-sm text-gray-500 mt-1">Thiết lập phần thưởng hệ thống khi không có Chiến dịch (Campaign) nào đang chạy.</p>
        </div>
      </div>

      <div class="space-y-6" v-loading="loading">
        <BaseCard class="p-6 border-none shadow-sm overflow-hidden relative">
          <div class="absolute top-0 right-0 p-4 opacity-5"><UserFilled class="text-8xl" /></div>
          <div class="flex justify-between items-center mb-6 relative z-10">
            <div class="flex items-center gap-3">
              <div class="w-12 h-12 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center">
                <el-icon class="text-2xl"><UserFilled /></el-icon>
              </div>
              <div>
                <h3 class="font-bold text-gray-800 uppercase text-sm tracking-widest">Học viên (Student)</h3>
                <p class="text-[11px] text-gray-500">Thưởng tiền mặt (Cash) vào Ví tín dụng</p>
              </div>
            </div>
            <el-switch 
              v-model="configForm.enableStudent" 
              active-text="BẬT" 
              inactive-text="TẮT" 
              :before-change="beforeToggleStudent"
            />
          </div>
          
          <div class="relative z-10" :class="{'opacity-40 pointer-events-none': !configForm.enableStudent}">
            <label class="block text-sm font-bold text-gray-700 mb-2">Mức thưởng mặc định (VNĐ)</label>
            <el-input-number 
              v-model="configForm.studentRewardCash" 
              :min="0" :max="5000000" :step="10000" 
              class="!w-full max-w-md custom-input-number" 
              size="large" controls-position="right" 
            />
            <p class="text-xs text-gray-400 mt-2 italic">*Học viên sẽ nhận khoản tiền này vào "Ví tín dụng" sau khi người được giới thiệu hoàn tất thanh toán (hoặc hoàn thành khóa học). Tối đa: 5.000.000 VNĐ</p>
          </div>
        </BaseCard>

        <BaseCard class="p-6 border-none shadow-sm overflow-hidden relative">
          <div class="absolute top-0 right-0 p-4 opacity-5"><Medal class="text-8xl" /></div>
          <div class="flex justify-between items-center mb-6 relative z-10">
            <div class="flex items-center gap-3">
              <div class="w-12 h-12 rounded-full bg-amber-50 text-amber-600 flex items-center justify-center">
                <el-icon class="text-2xl"><Medal /></el-icon>
              </div>
              <div>
                <h3 class="font-bold text-gray-800 uppercase text-sm tracking-widest">Giảng viên (Instructor)</h3>
                <p class="text-[11px] text-gray-500">Cộng Điểm Uy Tín (Reputation Points)</p>
              </div>
            </div>
            <el-switch 
              v-model="configForm.enableInstructor" 
              active-text="BẬT" 
              inactive-text="TẮT" 
              :before-change="beforeToggleInstructor"
            />
          </div>
          
          <div class="relative z-10" :class="{'opacity-40 pointer-events-none': !configForm.enableInstructor}">
            <label class="block text-sm font-bold text-gray-700 mb-2">Điểm uy tín mặc định (+ Điểm)</label>
            <el-input-number 
              v-model="configForm.instructorRewardPoint" 
              :min="0" :max="100" :step="0.5" 
              class="!w-full max-w-md custom-input-number" 
              size="large" controls-position="right" 
            />
            <p class="text-xs text-gray-400 mt-2 italic">*Hệ thống tự động cộng điểm vào Profile của giảng viên. Tối đa: 100 điểm</p>
          </div>
        </BaseCard>

        <div class="flex justify-end mb-10">
          <BaseButton variant="primary" class="!px-10 !h-12 font-bold shadow-lg shadow-indigo-200 rounded-xl" @click="saveConfig" :loading="saving">
            LƯU CẤU HÌNH
          </BaseButton>
        </div>

        <div class="pt-8 border-t-2 border-dashed border-rose-200 mt-10">
          <h2 class="text-xl font-black text-rose-600 tracking-tight flex items-center gap-2 mb-4">
            <el-icon><WarningFilled /></el-icon> Khu Vực Bảo Trì (Danger Zone)
          </h2>
          <div class="bg-rose-50 rounded-xl border border-rose-100 p-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <h3 class="font-bold text-gray-800">Chuẩn hóa dữ liệu mã giới thiệu cũ (Fix Legacy Codes)</h3>
              <p class="text-sm text-gray-600 mt-1 max-w-xl leading-relaxed">
                Quét Database để loại bỏ <strong>Dấu Tiếng Việt</strong> và <strong>Ký tự đặc biệt</strong> trong các mã giới thiệu cũ (Ví dụ: "TỐNG4967" -> "TONG4967"). Không làm mất dữ liệu liên kết.
              </p>
            </div>
            <el-button type="danger" plain class="font-bold shrink-0 rounded-lg !h-11 px-6" @click="handleFixLegacy" :loading="fixing">
              CHẠY CHUẨN HÓA
            </el-button>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { referralService } from '../services/referral.api';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Setting, UserFilled, Medal, WarningFilled } from '@element-plus/icons-vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const loading = ref(false);
const saving = ref(false);
const fixing = ref(false);

const configForm = ref({
  enableStudent: true,
  enableInstructor: true,
  studentRewardCash: 50000,
  instructorRewardPoint: 0.5
});

// --- LOGIC XÁC NHẬN KHI TOGGLE TẮT/BẬT ---
const beforeToggleStudent = (): Promise<boolean> => {
  const actionText = configForm.value.enableStudent ? 'TẮT' : 'BẬT';
  return new Promise((resolve) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} cơ chế thưởng Referral cho Học viên?`,
      'Xác nhận thao tác',
      { type: 'warning', confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy bỏ' }
    )
      .then(() => resolve(true))
      .catch(() => resolve(false)); // False sẽ chặn hành động toggle của switch
  });
};

const beforeToggleInstructor = (): Promise<boolean> => {
  const actionText = configForm.value.enableInstructor ? 'TẮT' : 'BẬT';
  return new Promise((resolve) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} cơ chế thưởng Referral cho Giảng viên?`,
      'Xác nhận thao tác',
      { type: 'warning', confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy bỏ' }
    )
      .then(() => resolve(true))
      .catch(() => resolve(false));
  });
};

// --- LOGIC API ---
const loadConfig = async () => {
  loading.value = true;
  try {
    const res: any = await referralService.getDefaultConfig();
    if (res.code === 1000 && res.result) {
      configForm.value = res.result;
    }
  } catch (error) {
    ElMessage.error("Lỗi khi tải cấu hình mặc định!");
  } finally {
    loading.value = false;
  }
};

const saveConfig = async () => {
  // Validate an toàn trước khi lưu
  if (configForm.value.studentRewardCash < 0 || configForm.value.studentRewardCash > 5000000) {
    ElMessage.warning("Mức thưởng tiền mặt cho học viên phải nằm trong khoảng 0đ - 5.000.000đ.");
    return;
  }
  if (configForm.value.instructorRewardPoint < 0 || configForm.value.instructorRewardPoint > 100) {
    ElMessage.warning("Mức thưởng điểm uy tín cho giảng viên phải nằm trong khoảng 0 - 100 điểm.");
    return;
  }

  saving.value = true;
  try {
    const res: any = await referralService.updateDefaultConfig(configForm.value);
    if (res.code === 1000) {
      ElMessage.success("Đã lưu cấu hình Referral mặc định thành công!");
    }
  } catch (error) {
    ElMessage.error("Không thể lưu cấu hình lúc này.");
  } finally {
    saving.value = false;
  }
};

const handleFixLegacy = async () => {
  try {
    await ElMessageBox.confirm(
      "Thao tác này sẽ quét và thay đổi các Mã giới thiệu bị lỗi dấu tiếng Việt. Bạn có chắc chắn muốn chạy không?",
      "Cảnh báo bảo trì",
      { type: "warning", confirmButtonText: "Chạy Chuẩn Hóa", cancelButtonText: "Hủy bỏ" }
    );
    
    fixing.value = true;
    const res: any = await referralService.fixLegacyCodes();
    if (res.code === 1000) {
      ElMessageBox.alert(`🎉 Đã chuẩn hóa thành công ${res.result} mã giới thiệu cũ.`, "Hoàn tất", { type: 'success' });
    }
  } catch (error: any) {
    if (error !== 'cancel') ElMessage.error("Có lỗi xảy ra khi chạy chuẩn hóa.");
  } finally {
    fixing.value = false;
  }
};

onMounted(loadConfig);
</script>

<style scoped>
:deep(.custom-input-number .el-input__wrapper) {
  font-weight: 800 !important;
  color: #4f46e5 !important;
  font-size: 1.1rem;
}
</style>