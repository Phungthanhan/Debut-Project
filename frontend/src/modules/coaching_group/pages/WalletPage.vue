<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8">
    <div class="max-w-4xl mx-auto">
      
      <div class="mb-8 flex justify-between items-end">
        <div>
          <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Ví Tín Dụng</h1>
          <p class="text-gray-500 mt-1">Quản lý số dư và lịch sử giao dịch của bạn</p>
        </div>
        <el-button @click="refreshData" :icon="Refresh" circle></el-button>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
        
        <div class="md:col-span-1 space-y-6">
          <div class="bg-gradient-to-br from-indigo-600 to-purple-700 rounded-3xl p-6 text-white shadow-xl shadow-indigo-200 relative overflow-hidden h-48 flex flex-col justify-between">
            <div class="absolute top-0 right-0 -mr-8 -mt-8 w-32 h-32 rounded-full bg-white opacity-10 blur-2xl"></div>
            
            <div class="flex justify-between items-center relative z-10">
              <span class="text-indigo-100 font-medium uppercase tracking-widest text-sm">Số dư khả dụng</span>
              <el-icon class="text-2xl opacity-80"><Wallet /></el-icon>
            </div>
            
            <div class="relative z-10">
              <h2 class="text-4xl font-black tracking-tight mb-1">
                {{ formatCurrency(store.walletBalance) }}
              </h2>
              <p class="text-indigo-200 text-xs">VND</p>
            </div>
          </div>

          <div class="bg-white rounded-2xl p-5 shadow-sm border border-gray-100">
            <h3 class="font-bold text-gray-800 mb-2">Bạn muốn rút tiền?</h3>
            <p class="text-sm text-gray-500 mb-4">Rút số dư về tài khoản ngân hàng cá nhân của bạn. Thời gian xử lý từ 1-3 ngày làm việc.</p>
            <el-button 
              type="primary" 
              class="w-full !py-5 font-bold shadow-md shadow-indigo-100" 
              @click="showWithdrawDialog = true"
              :disabled="store.walletBalance <= 0"
            >
              Yêu cầu rút tiền <el-icon class="ml-1"><Money /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="md:col-span-2">
          <div class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden h-[600px] flex flex-col">
            <div class="p-6 border-b border-gray-100 bg-gray-50/50">
              <h3 class="text-lg font-bold text-gray-800 flex items-center">
                <el-icon class="mr-2 text-indigo-600"><List /></el-icon> Lịch sử biến động
              </h3>
            </div>

            <div class="flex-1 overflow-y-auto p-2" v-loading="store.loadingTransactions">
              <div v-if="store.transactions.length === 0 && !store.loadingTransactions" class="flex flex-col items-center justify-center h-full text-gray-400">
                <el-icon class="text-6xl mb-3 opacity-50"><DocumentDelete /></el-icon>
                <p>Chưa có giao dịch nào.</p>
              </div>

              <div v-else class="divide-y divide-gray-100">
                <div 
                  v-for="txn in store.transactions" 
                  :key="txn.id"
                  class="p-4 hover:bg-gray-50 transition-colors flex items-center justify-between"
                >
                  <div class="flex items-center gap-4">
                    <div class="w-10 h-10 rounded-full flex items-center justify-center" :class="getTxnIconClass(txn.transactionType)">
                      <el-icon class="text-lg"><component :is="getTxnIcon(txn.transactionType)" /></el-icon>
                    </div>
                    <div>
                      <h4 class="font-bold text-gray-800 text-sm">{{ getTxnName(txn.transactionType) }}</h4>
                      <p class="text-xs text-gray-500 mt-0.5 line-clamp-1 max-w-[250px]" :title="txn.note">{{ txn.note }}</p>
                      <p class="text-[11px] text-gray-400 mt-1">{{ formatDate(txn.date) }}</p>
                    </div>
                  </div>
                  <div class="text-right">
                    <span class="font-bold text-base" :class="txn.amount > 0 ? 'text-green-600' : 'text-gray-800'">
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

    <el-dialog v-model="showWithdrawDialog" title="Yêu cầu Rút tiền" width="450px" destroy-on-close align-center>
      <div class="bg-indigo-50 text-indigo-800 p-4 rounded-xl mb-6 text-sm flex items-start border border-indigo-100">
        <el-icon class="mt-0.5 mr-2 text-lg"><InfoFilled /></el-icon>
        <div>
          Số dư có thể rút: <span class="font-bold">{{ formatCurrency(store.walletBalance) }}</span>. Vui lòng nhập chính xác thông tin ngân hàng để tránh thất lạc.
        </div>
      </div>

      <el-form :model="withdrawForm" label-position="top" @submit.prevent>
        <el-form-item label="Số tiền muốn rút (VND)">
          <el-input-number 
            v-model="withdrawForm.amount" 
            :min="10000" 
            :max="store.walletBalance"
            :step="10000"
            class="w-full !text-left" 
            controls-position="right"
            size="large"
          />
        </el-form-item>

        <el-form-item label="Ngân hàng thụ hưởng">
          <el-select v-model="withdrawForm.bankName" placeholder="Chọn ngân hàng" filterable class="w-full" size="large">
            <el-option label="Vietcombank (VCB)" value="VCB" />
            <el-option label="Techcombank (TCB)" value="TCB" />
            <el-option label="MBBank (MB)" value="MB" />
            <el-option label="BIDV" value="BIDV" />
            <el-option label="TPBank (TPB)" value="TPB" />
            <el-option label="Agribank" value="AGRIBANK" />
          </el-select>
        </el-form-item>

        <el-form-item label="Số tài khoản">
          <el-input v-model="withdrawForm.accountNumber" placeholder="Nhập số tài khoản" size="large" />
        </el-form-item>

        <el-form-item label="Tên chủ tài khoản">
          <el-input v-model="withdrawForm.accountName" placeholder="NGUYEN VAN A" class="uppercase" size="large" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer flex gap-3">
          <el-button @click="showWithdrawDialog = false" class="flex-1">Hủy</el-button>
          <el-button 
            type="primary" 
            @click="submitWithdraw" 
            :loading="store.withdrawing" 
            class="flex-1"
            :disabled="!isValidForm"
          >
            Xác nhận rút tiền
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { 
  Wallet, Money, List, DocumentDelete, Refresh, 
  Download, Upload, Warning, InfoFilled 
} from '@element-plus/icons-vue';

const store = useCoachingGroupStore();

// Form Rút tiền
const showWithdrawDialog = ref(false);
const withdrawForm = ref({
  amount: 0,
  bankName: '',
  accountNumber: '',
  accountName: ''
});

const isValidForm = computed(() => {
  return withdrawForm.value.amount > 0 
      && withdrawForm.value.amount <= store.walletBalance
      && withdrawForm.value.bankName !== ''
      && withdrawForm.value.accountNumber.trim() !== ''
      && withdrawForm.value.accountName.trim() !== '';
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
    bankName: withdrawForm.value.bankName,
    accountNumber: withdrawForm.value.accountNumber.trim(),
    accountName: withdrawForm.value.accountName.toUpperCase().trim()
  });

  if (success) {
    showWithdrawDialog.value = false;
    // Reset form
    withdrawForm.value = { amount: 0, bankName: '', accountNumber: '', accountName: '' };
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
  if (type === 'REFUND') return 'bg-green-100 text-green-600';
  if (type === 'WITHDRAWAL') return 'bg-orange-100 text-orange-600';
  return 'bg-blue-100 text-blue-600'; // Mặc định trừ tiền học
};

const getTxnName = (type: string) => {
  if (type === 'REFUND') return 'Hoàn tiền';
  if (type === 'WITHDRAWAL') return 'Rút tiền về ngân hàng';
  if (type === 'PAYMENT') return 'Thanh toán khóa học';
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
</style>