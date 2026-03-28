<template>
  <div class="min-h-[calc(100vh-80px)] bg-slate-50 flex items-center justify-center p-4">
    
    <div class="bg-white max-w-md w-full rounded-3xl shadow-xl border border-slate-100 overflow-hidden relative">
      <div class="h-2 bg-gradient-to-r from-indigo-500 via-purple-500 to-pink-500"></div>

      <div class="p-8">
        <div class="text-center mb-8">
          <div class="w-16 h-16 bg-indigo-50 rounded-2xl flex items-center justify-center mx-auto mb-4 rotate-3 shadow-sm border border-indigo-100">
            <span class="text-3xl">🤝</span>
          </div>
          <h1 class="text-2xl font-black text-slate-800">Giới Thiệu Học Viên</h1>
          <p class="text-slate-500 mt-2 text-sm">Nhập số điện thoại của học sinh để gửi mã xác nhận và ghi nhận hoa hồng của bạn.</p>
        </div>

        <div v-if="!store.isOtpSent && !store.isSuccess" class="transition-all animate-fade-in">
  <el-form label-position="top">
    <el-form-item label="1. Học viên quan tâm dịch vụ nào?">
      <el-select v-model="serviceId" placeholder="Chọn khóa học/dịch vụ..." class="w-full" size="large">
        <el-option label="Khóa Giao tiếp Cơ bản" :value="1" />
        <el-option label="Khóa DISC Chuyên sâu" :value="2" />
        <el-option label="Lộ trình Career Coaching" :value="3" />
      </el-select>
    </el-form-item>

    <el-form-item label="2. Số điện thoại / Email học sinh">
      <el-input 
        v-model="studentIdentifier" 
        size="large" 
        placeholder="Nhập để gửi mã OTP..." 
        clearable
      >
        <template #prefix><span class="pl-2">📱</span></template>
      </el-input>
    </el-form-item>
  </el-form>

  <el-button 
    type="primary" 
    size="large" 
    class="w-full !rounded-2xl !bg-indigo-600 !border-none !h-14 font-black shadow-xl shadow-indigo-100 mt-4"
    :loading="store.isLoading"
    :disabled="!studentIdentifier || !serviceId"
    @click="handleRequestOtp"
  >
    TIẾP TỤC & GỬI MÃ OTP
  </el-button>
</div>

        <div v-else-if="store.isOtpSent && !store.isSuccess" class="transition-all animate-fade-in">
          <div class="bg-blue-50 text-blue-700 p-3 rounded-xl text-sm mb-6 font-medium text-center border border-blue-100">
            Mã OTP đã được gửi đến: <br>
            <span class="font-bold text-lg text-blue-800 tracking-wide">{{ studentIdentifier }}</span>
          </div>

          <el-form label-position="top">
            <el-form-item label="Nhập mã OTP (6 số)">
              <el-input 
                v-model="otpCode" 
                size="large" 
                placeholder="••••••" 
                class="!text-center !text-2xl font-mono tracking-[0.5em] otp-input"
                maxlength="6"
                @keyup.enter="handleVerify"
              />
            </el-form-item>
          </el-form>

          <el-button 
            type="success" 
            size="large" 
            class="w-full !rounded-xl !bg-emerald-500 hover:!bg-emerald-600 !border-none !h-12 !text-base shadow-md shadow-emerald-200 mt-2"
            :loading="store.isLoading"
            :disabled="otpCode.length < 6"
            @click="handleVerify"
          >
            Xác Nhận & Thêm Khách
          </el-button>

          <div class="text-center mt-6">
            <p v-if="countdown > 0" class="text-slate-400 text-sm font-medium">
              Gửi lại mã sau <span class="text-indigo-600 font-bold">{{ countdown }}s</span>
            </p>
            <el-button v-else type="primary" link @click="handleRequestOtp" class="!font-bold">
              🔄 Gửi lại mã OTP
            </el-button>
          </div>
          
          <div class="text-center mt-2">
            <el-button type="info" link @click="store.resetFlow()" class="!text-xs">
              Sửa số điện thoại
            </el-button>
          </div>
        </div>

        <div v-else class="text-center transition-all animate-fade-in py-4">
          <div class="w-20 h-20 bg-emerald-100 rounded-full flex items-center justify-center mx-auto mb-6 shadow-inner border-4 border-white ring-4 ring-emerald-50">
            <span class="text-4xl">🎉</span>
          </div>
          <h2 class="text-2xl font-black text-slate-800 mb-2">Tuyệt vời!</h2>
          <p class="text-slate-600 mb-8">
            Học viên <span class="font-bold text-indigo-600">{{ studentIdentifier }}</span> đã được thêm vào luồng chăm sóc của bạn. Hoa hồng sẽ được tính khi khách chốt đơn.
          </p>
          
          <el-button 
            type="primary" 
            size="large" 
            class="w-full !rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none !h-12 !text-base"
            @click="resetForNewStudent"
          >
            ➕ Thêm Học Viên Khác
          </el-button>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onUnmounted } from 'vue';
import { useCrmAffiliateStore } from '../stores/crm-affiliate.store';

const store = useCrmAffiliateStore();
const serviceId = ref<number | null>(null);

const studentIdentifier = ref('');
const otpCode = ref('');

// Xử lý đếm ngược (60s)
const countdown = ref(0);
let timer: ReturnType<typeof setInterval> | null = null;

const startCountdown = () => {
  countdown.value = 60;
  if (timer) clearInterval(timer);
  timer = setInterval(() => {
    if (countdown.value > 0) countdown.value--;
    else if (timer) clearInterval(timer);
  }, 1000);
};

onUnmounted(() => {
  if (timer) clearInterval(timer);
  store.resetFlow(); // Reset state khi rời trang
});

const handleRequestOtp = async () => {
  if (!studentIdentifier.value) return;
  const success = await store.requestOtp(studentIdentifier.value);
  if (success) {
    otpCode.value = ''; // Xóa mã cũ nếu có
    startCountdown();
  }
};

const handleVerify = async () => {
  if (otpCode.value.length < 6) return;
  const success = await store.verifyAndAdd(studentIdentifier.value, otpCode.value, Number(serviceId.value));
  if (success && timer) {
    clearInterval(timer); // Dừng đếm ngược khi thành công
  }
};

const resetForNewStudent = () => {
  studentIdentifier.value = '';
  otpCode.value = '';
  store.resetFlow();
};
</script>

<style scoped>
/* Hiệu ứng Fade In cho việc chuyển đổi giữa các bước */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Định dạng đặc biệt cho ô nhập OTP (chữ to, cách đều) */
:deep(.otp-input .el-input__inner) {
  letter-spacing: 0.5em !important;
  font-size: 1.5rem !important;
  font-weight: 700;
  color: #1e293b;
}
</style>