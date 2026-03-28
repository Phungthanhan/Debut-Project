<template>
  <div class="p-4 md:p-8 bg-slate-50 min-h-screen" v-loading="walletStore.loading || profileStore.isLoading">
    
    <div class="max-w-3xl mx-auto">
      <div class="mb-8">
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          Rút Tiền Hoa Hồng <span class="text-emerald-500 text-4xl">💰</span>
        </h1>
        <p class="text-slate-500 mt-2">
          Tạo lệnh rút tiền từ số dư khả dụng về tài khoản ngân hàng của bạn.
        </p>
      </div>

      <div class="mb-8 bg-gradient-to-br from-indigo-600 to-purple-700 rounded-2xl p-6 text-white shadow-xl relative overflow-hidden">
        <div class="absolute right-0 top-0 w-32 h-32 bg-white/10 rounded-full blur-2xl"></div>
        <p class="text-indigo-100 text-sm font-semibold mb-1 uppercase tracking-wider">Số dư khả dụng</p>
        <div class="text-4xl font-black flex items-baseline gap-2">
          {{ formatCurrency(availableBalance) }}
        </div>
        <p class="text-indigo-200 text-xs mt-3 flex items-center gap-1">
          <el-icon><Warning /></el-icon> Mức rút tối thiểu: 50.000 đ
        </p>
      </div>

      <el-alert
        v-if="profileStore.kycStatus !== 'VERIFIED'"
        title="Chưa thể rút tiền!"
        type="warning"
        show-icon
        :closable="false"
        class="mb-6 !rounded-xl !border !border-amber-200 !bg-amber-50"
      >
        <template #default>
          <div class="mt-1 text-slate-600 leading-relaxed">
            Hồ sơ định danh và thông tin ngân hàng của bạn chưa được Kế toán phê duyệt. 
            Vui lòng hoàn tất hồ sơ tại mục <strong>Hồ sơ & Thanh toán</strong> trước khi thực hiện rút tiền.
          </div>
          <el-button @click="$router.push('/affiliate/profile')" type="warning" size="small" class="mt-3 !font-bold hover:!bg-amber-500 hover:!text-white transition-colors">
            Tới màn hình Hồ sơ ngay
          </el-button>
        </template>
      </el-alert>

      <div v-else class="bg-white p-6 md:p-8 rounded-2xl shadow-sm border border-slate-200 relative overflow-hidden">
        
        <el-form v-if="step === 1" :model="form" :rules="rules" ref="formRef" label-position="top">
          
          <div class="p-4 bg-slate-50 border border-slate-100 rounded-xl mb-6">
            <div class="flex justify-between items-center mb-1">
              <span class="text-sm font-bold text-slate-600">Ngân hàng thụ hưởng:</span>
              <span class="text-indigo-600 font-black">{{ profileStore.profile?.bankName || '---' }}</span>
            </div>
            <div class="flex justify-between items-center mb-1">
              <span class="text-sm font-bold text-slate-600">Số tài khoản:</span>
              <span class="text-slate-900 font-bold">{{ profileStore.profile?.bankAccountNumber || '---' }}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-sm font-bold text-slate-600">Chủ tài khoản:</span>
              <span class="text-slate-900 font-bold">{{ profileStore.profile?.bankAccountName || '---' }}</span>
            </div>
            <p class="text-[11px] text-slate-400 mt-3 italic">* Hệ thống sẽ chuyển khoản tự động vào tài khoản bạn đã đăng ký ở bước KYC.</p>
          </div>

          <el-form-item label="Số tiền muốn rút (VNĐ)" prop="amount">
            <el-input-number 
              v-model="form.amount" 
              :min="50000" 
              :max="availableBalance" 
              :step="50000"
              size="large" 
              class="w-full custom-number-input" 
              controls-position="right"
            />
            <div class="flex gap-2 mt-3">
              <el-button @click="form.amount = 100000" size="small" plain class="!rounded-lg">100.000 đ</el-button>
              <el-button @click="form.amount = 500000" size="small" plain class="!rounded-lg">500.000 đ</el-button>
              <el-button @click="form.amount = availableBalance" size="small" type="primary" plain class="!rounded-lg !font-bold">Rút toàn bộ</el-button>
            </div>
          </el-form-item>

          <div class="mt-8">
            <el-button 
              type="primary" 
              @click="handleNextStep" 
              :loading="isSendingOtp"
              class="w-full !rounded-xl !h-14 !font-bold !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-200 transition-all text-lg"
            >
              Tiếp tục
            </el-button>
          </div>
        </el-form>

        <div v-if="step === 2" class="animate-in fade-in slide-in-from-right-4 duration-300">
          <div class="text-center mb-6">
            <div class="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-4 text-3xl">✉️</div>
            <h3 class="text-xl font-bold text-slate-800">Xác thực giao dịch</h3>
            <p class="text-slate-500 text-sm mt-2">
              Một mã OTP gồm 6 chữ số vừa được gửi đến Email đăng ký của bạn. Mã có hiệu lực trong 5 phút.
            </p>
          </div>

          <el-form :model="form" @submit.prevent="submitWithdrawal">
            <el-form-item>
              <el-input 
                v-model="form.otp" 
                placeholder="Nhập 6 số OTP..." 
                size="large" 
                maxlength="6"
                class="otp-input text-center" 
              />
            </el-form-item>

            <div class="flex items-center justify-between mt-6">
              <el-button @click="step = 1" type="info" plain class="!rounded-xl !px-6 !h-12 !font-bold">Quay lại</el-button>
              <el-button 
                type="primary" 
                @click="submitWithdrawal" 
                :loading="walletStore.isSubmitting"
                :disabled="form.otp.length !== 6"
                class="!rounded-xl !px-10 !h-12 !font-bold !bg-emerald-600 hover:!bg-emerald-700 !border-none shadow-lg shadow-emerald-200 transition-all text-base"
              >
                Xác nhận Rút tiền
              </el-button>
            </div>
          </el-form>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { Warning } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';

// Import Store
import { useAffiliateWalletStore } from '../stores/affiliate-wallet.store';
import { useAffiliateProfileStore } from '../stores/affiliate-profile.store';

const router = useRouter();
const walletStore = useAffiliateWalletStore();
const profileStore = useAffiliateProfileStore();

// Trích xuất State từ Store để UI tự động cập nhật
const { availableBalance } = storeToRefs(walletStore);

const isSendingOtp = ref(false);
const step = ref(1);
const formRef = ref<FormInstance>();

const form = ref({
  amount: 50000,
  otp: ''
});

// Hàm format tiền tệ
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value).replace('₫', 'đ');
};

const rules: FormRules = {
  amount: [
    { required: true, message: 'Vui lòng nhập số tiền', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value < 50000) callback(new Error('Mức rút tối thiểu là 50.000 đ'));
        else if (value > availableBalance.value) callback(new Error('Số dư không đủ'));
        else callback();
      }, 
      trigger: 'change' 
    }
  ]
};

// Bước 1: Gọi API Gửi OTP
const handleNextStep = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      isSendingOtp.value = true;
      try {
        const success = await walletStore.sendOtp();
        if (success) {
          step.value = 2;
          form.value.otp = ''; // Xóa trắng ô OTP cũ nếu có
        }
      } finally {
        isSendingOtp.value = false;
      }
    }
  });
};

// Bước 2: Gọi API Chốt lệnh rút tiền
const submitWithdrawal = async () => {
  if (form.value.otp.length !== 6) {
    ElMessage.warning('Vui lòng nhập đủ 6 số OTP');
    return;
  }

  // Đóng gói payload gửi đi
  const payload = {
    amount: form.value.amount,
    otp: form.value.otp,
    bankName: profileStore.profile?.bankName || '',
    accountNumber: profileStore.profile?.bankAccountNumber || '',
    accountName: profileStore.profile?.bankAccountName || ''
  };

  const success = await walletStore.submitWithdrawal(payload);
  
  if (success) {
    ElMessageBox.alert(
      `Yêu cầu rút ${formatCurrency(form.value.amount)} đã được gửi thành công. Kế toán sẽ duyệt và chuyển khoản trong vòng 24h làm việc.`,
      'Thành công 🎉',
      {
        confirmButtonText: 'Xem lịch sử giao dịch',
        type: 'success',
        center: true,
        callback: () => {
          router.push('/affiliate/commissions');
        }
      }
    );
  }
};

onMounted(async () => {
  // Lấy Profile để check KYC (Nếu Store chưa có)
  if (!profileStore.profile) {
    await profileStore.fetchProfile();
  }
  
  // Lấy Số dư ví
  await walletStore.fetchBalance();
});
</script>

<style scoped>
:deep(.custom-number-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  padding-top: 6px;
  padding-bottom: 6px;
}
:deep(.custom-number-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset !important;
}
:deep(.custom-number-input .el-input__inner) {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1e293b;
}

/* Tùy chỉnh ô nhập OTP to, dễ nhìn và căn giữa */
.otp-input :deep(.el-input__wrapper) {
  border-radius: 16px;
  padding: 12px;
}
.otp-input :deep(.el-input__inner) {
  text-align: center;
  font-size: 1.5rem;
  letter-spacing: 0.5em;
  font-weight: 800;
  color: #0f172a;
}
</style>