<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8">
    <div class="max-w-4xl mx-auto">
      
      <div class="mb-8 flex justify-between items-end">
        <div>
          <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Ví Tín Dụng</h1>
          <p class="text-gray-500 mt-1">Quản lý số dư và lịch sử giao dịch của bạn</p>
        </div>
        <el-tooltip content="Làm mới dữ liệu" placement="top">
          <el-button @click="refreshData" :icon="Refresh" circle class="shadow-sm hover:shadow-md transition-shadow"></el-button>
        </el-tooltip>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
        
        <div class="md:col-span-1 space-y-6">
          <div class="bg-gradient-to-br from-indigo-600 to-purple-700 rounded-3xl p-6 text-white shadow-xl shadow-indigo-200 relative overflow-hidden h-48 flex flex-col justify-between group">
            <div class="absolute top-0 right-0 -mr-8 -mt-8 w-32 h-32 rounded-full bg-white opacity-10 blur-2xl group-hover:scale-110 transition-transform duration-700"></div>
            
            <div class="flex justify-between items-center relative z-10">
              <span class="text-indigo-100 font-medium uppercase tracking-widest text-sm">Số dư khả dụng</span>
              <el-icon class="text-2xl opacity-80"><Wallet /></el-icon>
            </div>
            
            <div class="relative z-10">
              <h2 class="text-4xl font-black tracking-tight mb-1 truncate" :title="formatCurrency(store.walletBalance)">
                {{ formatCurrency(store.walletBalance) }}
              </h2>
              <p class="text-indigo-200 text-xs font-bold tracking-wider">VND</p>
            </div>
          </div>

          <div class="bg-white rounded-3xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
            <div class="w-12 h-12 bg-green-50 text-green-600 rounded-full flex items-center justify-center mb-4">
              <el-icon class="text-2xl"><Money /></el-icon>
            </div>
            <h3 class="font-bold text-gray-800 mb-2">Bạn muốn rút tiền?</h3>
            <p class="text-sm text-gray-500 mb-6 leading-relaxed">Rút số dư về tài khoản ngân hàng cá nhân. Thời gian duyệt lệnh từ 1-3 ngày làm việc.</p>
            <el-button 
              type="primary" 
              class="w-full !h-12 font-bold shadow-md shadow-indigo-100 rounded-xl" 
              @click="showWithdrawDialog = true"
              :disabled="store.walletBalance <= 0"
            >
              Tạo lệnh Rút tiền <el-icon class="ml-2"><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="md:col-span-2">
          <div class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden h-[600px] flex flex-col">
            <div class="p-6 border-b border-gray-100 bg-gray-50/50 flex items-center justify-between">
              <h3 class="text-lg font-bold text-gray-800 flex items-center">
                <el-icon class="mr-2 text-indigo-600"><List /></el-icon> Lịch sử biến động
              </h3>
              <el-tag size="small" type="info" effect="plain" class="font-bold rounded-full">Gần đây nhất</el-tag>
            </div>

            <div class="flex-1 overflow-y-auto p-2 custom-scrollbar" v-loading="store.loadingTransactions">
              <div v-if="store.transactions.length === 0 && !store.loadingTransactions" class="flex flex-col items-center justify-center h-full text-gray-400">
                <el-icon class="text-6xl mb-3 opacity-30"><DocumentDelete /></el-icon>
                <p class="font-medium">Chưa có giao dịch nào phát sinh.</p>
              </div>

              <div v-else class="divide-y divide-gray-50">
                <div 
                  v-for="txn in store.transactions" 
                  :key="txn.id"
                  class="p-4 hover:bg-gray-50 transition-colors flex items-center justify-between rounded-xl mx-2 my-1"
                >
                  <div class="flex items-center gap-4">
                    <div class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 shadow-sm border border-white" :class="getTxnIconClass(txn.transactionType)">
                      <el-icon class="text-xl"><component :is="getTxnIcon(txn.transactionType)" /></el-icon>
                    </div>
                    <div>
                      <h4 class="font-bold text-gray-800 text-sm mb-0.5">{{ getTxnName(txn.transactionType) }}</h4>
                      <p class="text-xs text-gray-500 line-clamp-1 max-w-[280px]" :title="txn.note">{{ txn.note }}</p>
                      <p class="text-[11px] text-gray-400 mt-1 font-medium flex items-center gap-1">
                        <el-icon><Clock /></el-icon> {{ formatDate(txn.date) }}
                      </p>
                    </div>
                  </div>
                  <div class="text-right shrink-0">
                    <span class="font-black text-base" :class="txn.amount > 0 ? 'text-green-600' : 'text-gray-800'">
                      {{ txn.amount > 0 ? '+' : '' }}{{ formatCurrency(txn.amount) }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <el-dialog 
      v-model="showWithdrawDialog" 
      title="💳 Yêu Cầu Rút Tiền" 
      width="480px" 
      destroy-on-close 
      align-center
      class="custom-withdraw-dialog"
    >
      <div class="bg-gradient-to-br from-indigo-50 to-blue-50 p-5 rounded-2xl mb-6 flex flex-col gap-2 border border-indigo-100 shadow-inner">
        <div class="text-sm font-bold text-indigo-800 uppercase tracking-wider">Số dư khả dụng của bạn</div>
        <div class="text-3xl font-black text-indigo-600 tracking-tight">{{ formatCurrency(store.walletBalance) }}</div>
        <div class="text-xs text-indigo-500 mt-1 flex items-center gap-1">
          <el-icon><InfoFilled /></el-icon> Vui lòng kiểm tra kỹ thông tin ngân hàng.
        </div>
      </div>

      <el-form :model="withdrawForm" label-position="top" @submit.prevent class="withdraw-form space-y-5">
        
        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 relative pt-6">
          <div class="absolute -top-3 left-4 bg-white px-2 text-xs font-bold text-gray-500 uppercase">Thông tin Giao dịch</div>
          
          <el-form-item class="mb-0">
            <template #label><span class="font-bold text-gray-700">Số tiền muốn rút (VND)</span></template>
            <el-input-number 
              v-model="withdrawForm.amount" 
              :min="50000" 
              :max="store.walletBalance"
              :step="50000"
              class="w-full withdraw-amount-input !text-left shadow-sm" 
              controls-position="right"
              size="large"
            />
            <div class="text-[10px] text-gray-400 mt-1 italic">*Tối thiểu 50,000 VND</div>
          </el-form-item>
        </div>

        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 relative space-y-4 pt-6">
          <div class="absolute -top-3 left-4 bg-white px-2 text-xs font-bold text-gray-500 uppercase">Tài khoản Thụ hưởng</div>
          
          <el-form-item class="mb-0">
            <template #label><span class="font-bold text-gray-700">Tên Ngân hàng</span></template>
            <el-input v-model="withdrawForm.bankName" placeholder="VD: Vietcombank, Techcombank, MBBank..." size="large" class="shadow-sm uppercase-input">
              <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item class="mb-0">
            <template #label><span class="font-bold text-gray-700">Số tài khoản</span></template>
            <el-input v-model="withdrawForm.accountNumber" placeholder="Nhập dãy số tài khoản..." size="large" class="shadow-sm">
              <template #prefix><el-icon><CreditCard /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item class="mb-0">
            <template #label><span class="font-bold text-gray-700">Tên chủ tài khoản</span></template>
            <el-input v-model="withdrawForm.accountName" placeholder="VD: NGUYEN VAN A" class="uppercase-input shadow-sm" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
            <div class="text-[10px] text-gray-400 mt-1 italic">*Tên viết hoa, không dấu. Trùng khớp với thông tin thẻ.</div>
          </el-form-item>
        </div>

        <div class="bg-red-50 p-4 rounded-xl border border-red-100 relative pt-6">
          <div class="absolute -top-3 left-4 bg-white px-2 text-xs font-bold text-red-500 uppercase flex items-center gap-1">
            <el-icon><Lock /></el-icon> Xác thực Bảo mật
          </div>
          
          <el-form-item class="mb-0">
            <template #label><span class="font-bold text-gray-700">Mã xác thực (OTP)</span></template>
            <div class="flex gap-2">
              <el-input 
                v-model="withdrawForm.otp" 
                placeholder="Nhập 6 số..." 
                maxlength="6"
                size="large"
                class="shadow-sm otp-input"
              >
                <template #prefix><el-icon><Message /></el-icon></template>
              </el-input>
              <el-button 
                type="primary" 
                plain 
                size="large" 
                class="w-32 font-bold shrink-0" 
                :disabled="countdown > 0"
                :loading="sendingOtp"
                @click="handleSendOtp"
              >
                {{ countdown > 0 ? `Chờ ${countdown}s` : 'Gửi mã OTP' }}
              </el-button>
            </div>
            <div class="text-[10px] text-red-400 mt-1 italic">Mã xác thực sẽ được gửi về Email liên kết với tài khoản này.</div>
          </el-form-item>
        </div>

      </el-form>

      <template #footer>
        <div class="flex gap-3 mt-2">
          <el-button @click="showWithdrawDialog = false" class="flex-1 !h-12 font-bold rounded-xl hover:bg-gray-100">Hủy bỏ</el-button>
          <el-button 
            type="primary" 
            @click="submitWithdraw" 
            :loading="store.withdrawing" 
            class="flex-1 !h-12 font-bold rounded-xl shadow-lg shadow-indigo-200 transition-transform active:scale-95"
            :disabled="!isValidForm"
          >
            <el-icon class="mr-2 text-lg"><Check /></el-icon> Xác nhận rút tiền
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { 
  Wallet, Money, List, DocumentDelete, Refresh, 
  Download, Upload, InfoFilled, OfficeBuilding, 
  CreditCard, Check, ArrowRight, Clock, User, Lock, Message
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const store = useCoachingGroupStore();

// Form Rút tiền
const showWithdrawDialog = ref(false);
const withdrawForm = ref({
  amount: 50000,
  bankName: '',
  accountNumber: '',
  accountName: '',
  otp: '' // 🔥 Trường OTP
});

// Logic Đếm ngược OTP
const countdown = ref(0);
const sendingOtp = ref(false);
let timer: ReturnType<typeof setInterval>;

// Hàm dọn dẹp timer khi tắt component để tránh memory leak
onUnmounted(() => {
  if (timer) clearInterval(timer);
});

const handleSendOtp = async () => {
  sendingOtp.value = true;
  try {
    // ⚠️ LƯU Ý: Bác cần vào coaching_group.store.ts khai báo thêm hàm sendWithdrawalOtp() này nhé!
    // Hàm này chỉ gọi API POST /wallet/send-otp và trả về true/false
    const success = await store.sendWithdrawalOtp(); 
    
    if (success) {
      ElMessage.success("Mã OTP đã được gửi đến Email của bạn!");
      countdown.value = 60; // Set 60 giây
      timer = setInterval(() => {
        countdown.value--;
        if (countdown.value <= 0) {
          clearInterval(timer);
        }
      }, 1000);
    }
  } catch (error) {
    ElMessage.error("Không thể gửi OTP lúc này. Vui lòng thử lại sau.");
  } finally {
    sendingOtp.value = false;
  }
};

// Nút submit chỉ sáng lên khi điền ĐỦ các trường
const isValidForm = computed(() => {
  return withdrawForm.value.amount >= 50000 
      && withdrawForm.value.amount <= store.walletBalance
      && withdrawForm.value.bankName.trim() !== ''
      && withdrawForm.value.accountNumber.trim() !== ''
      && withdrawForm.value.accountName.trim() !== ''
      && withdrawForm.value.otp.trim().length === 6; // Bắt buộc đủ 6 ký tự OTP
});

onMounted(() => {
  refreshData();
});

const refreshData = async () => {
  await store.fetchWalletBalance();
  await store.fetchTransactions();
};

const submitWithdraw = async () => {
  const success = await store.requestWithdrawal({
    amount: withdrawForm.value.amount,
    bankName: withdrawForm.value.bankName.toUpperCase().trim(),
    accountNumber: withdrawForm.value.accountNumber.trim(),
    accountName: withdrawForm.value.accountName.toUpperCase().trim(),
    otp: withdrawForm.value.otp // Gửi OTP thay vì password
  });

  if (success) {
    ElMessage.success("Đã gửi yêu cầu rút tiền thành công!");
    showWithdrawDialog.value = false;
    // Reset form và timer
    withdrawForm.value = { amount: 50000, bankName: '', accountNumber: '', accountName: '', otp: '' };
    countdown.value = 0;
    clearInterval(timer);
    refreshData();
  }
};

// Utils Formatting
const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const formatDate = (isoString: string) => {
  if (!isoString) return '';
  const d = new Date(isoString);
  return d.toLocaleString('vi-VN', { hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric' });
};

// Utils cho Giao diện Lịch sử
const getTxnIcon = (type: string) => {
  if (type === 'REFUND') return Download; // Tiền vào
  if (type === 'WITHDRAWAL') return Upload; // Tiền ra
  return Wallet; // PAYMENT / Dùng ví
};

const getTxnIconClass = (type: string) => {
  if (type === 'REFUND') return 'bg-green-100 text-green-600 border-green-200';
  if (type === 'WITHDRAWAL') return 'bg-orange-100 text-orange-600 border-orange-200';
  return 'bg-blue-100 text-blue-600 border-blue-200'; // Mặc định trừ tiền học
};

const getTxnName = (type: string) => {
  if (type === 'REFUND') return 'Hoàn tiền Lộ trình';
  if (type === 'WITHDRAWAL') return 'Rút tiền về Ngân hàng';
  if (type === 'PAYMENT') return 'Thanh toán Lộ trình';
  return 'Giao dịch khác';
};
</script>

<style scoped>
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;  
  overflow: hidden;
}

.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

/* CSS cho Popup Rút tiền mới */
:deep(.custom-withdraw-dialog) {
  border-radius: 20px;
  overflow: hidden;
}
:deep(.custom-withdraw-dialog .el-dialog__header) {
  background: #f8fafc;
  margin-bottom: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #e2e8f0;
}
:deep(.custom-withdraw-dialog .el-dialog__title) {
  font-weight: 900;
  color: #1e293b;
}
:deep(.uppercase-input .el-input__inner) {
  text-transform: uppercase;
  font-weight: 700;
  letter-spacing: 0.05em;
}
:deep(.withdraw-amount-input .el-input__inner) {
  font-size: 1.5rem;
  font-weight: 900;
  color: #4f46e5;
}

/* Style đặc biệt cho ô nhập OTP */
:deep(.otp-input .el-input__inner) {
  text-align: center;
  font-weight: 900;
  letter-spacing: 0.2em;
  font-size: 1.1rem;
}
</style>