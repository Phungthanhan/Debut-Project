<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request'; 
import { formatCurrency } from '@/shared/utils/format'; 
import { Clock, Calendar, User, CreditCard, Loader2, AlertCircle, CheckCircle, ShieldCheck, Zap, Gift, X, CheckCircle2 } from 'lucide-vue-next';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useEnrollmentStore } from '../store';
import { TermService } from '@/modules/terms/service/term.service';
import { EnrollmentAPI } from '@/modules/enrollment/services/api';

const router = useRouter();
const store = useEnrollmentStore(); // Dùng store để check mã
const pendingSessions = ref<any[]>([]);
const loading = ref(false);
const processingId = ref<number | null>(null);
const classTerm = ref<any>(null);
const isAgreed = ref(false);
const showTermDialog = ref(false);
const submittingTerm = ref(false);
const showModal = ref(false);
const selectedSession = ref<any>(null);
const referralInput = ref('');
const paymentMethod = ref<"VNPAY" | "WALLET">("VNPAY");
const userWalletBalance = ref(0);

const fetchWalletBalance = async () => {
  try {
    const res: any = await EnrollmentAPI.getWalletBalance();
    userWalletBalance.value = res.data?.result?.availableCredit || res.result?.availableCredit || 0;
  } catch (error) {
    console.error("Không thể lấy số dư ví", error);
  }
};

// 1. Lấy danh sách chờ thanh toán
const fetchPendingOrders = async () => {
  loading.value = true;
  try {
    const res: any = await request.get('/enrollment/coaching/pending-payments');
    if (Array.isArray(res)) {
        pendingSessions.value = res; 
    } else if (res.result) {
        pendingSessions.value = res.result; 
    } else if (res.data && res.data.result) {
        pendingSessions.value = res.data.result; 
    } else {
        pendingSessions.value = [];
    }
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 2. Mở Popup Thanh toán
const openPaymentModal = async (session: any) => {
  selectedSession.value = session;
  referralInput.value = '';
  store.resetPromo();
  paymentMethod.value = "VNPAY"; 
  fetchWalletBalance();
  showModal.value = true;
  isAgreed.value = false;
  classTerm.value = null;

  // Gọi API kiểm tra điều khoản của riêng buổi Coaching 1-1 này
  try {
    const res: any = await TermService.getActiveTerm('COACHING_1_1');
    console.log("Response từ API lấy điều khoản:", res); 

    if (res?.result) {
      classTerm.value = res.result;
    } else if (res?.data?.result) {
      classTerm.value = res.data.result;
    } else if (res && !res.error) {
      // Trường hợp API trả trực tiếp object
      classTerm.value = res; 
    } else {
        console.warn("API trả về thành công nhưng không tìm thấy dữ liệu điều khoản hợp lệ.");
    }
    
    console.log("Giá trị của classTerm sau khi gán:", classTerm.value); // 👉 THÊM DÒNG NÀY
    
  } catch (error) {
    console.error("Lỗi lấy điều khoản:", error);
  }
};

const closeModal = () => {
  showModal.value = false;
  selectedSession.value = null;
};

// 3. Áp dụng mã giới thiệu
const applyReferral = async () => {
  if (!referralInput.value || !selectedSession.value) return;
  // Gọi hàm check mã từ store (Truyền ID của session vào để check)
  await store.checkReferral(referralInput.value, selectedSession.value.classId || selectedSession.value.id);
};

// 4. Tính toán giá cuối cùng
const finalPrice = computed(() => {
  if (!selectedSession.value) return 0;
  const total = selectedSession.value.cost - (store.referralDiscount || 0);
  return total > 0 ? total : 0;
});

const handlePay = async () => {
  if (!selectedSession.value) return;

  // 1. Chỉ kiểm tra xem đã tích chưa, nếu chưa thì cảnh báo bằng Toast, KHÔNG mở Dialog
  if (classTerm.value && !isAgreed.value) {
    ElMessage.warning('Vui lòng đọc và tích chọn đồng ý với điều khoản trước khi thanh toán!');
    return; 
  }

  // 2. Xác nhận khi chọn thanh toán bằng ví
  if (paymentMethod.value === "WALLET") {
    try {
      await ElMessageBox.confirm(
        `Hệ thống sẽ trừ ${formatCurrency(finalPrice.value)} từ ví của bạn. Bạn có chắc chắn muốn thanh toán bằng ví không?`,
        "Xác nhận thanh toán",
        {
          confirmButtonText: "Xác nhận thanh toán",
          cancelButtonText: "Hủy bỏ",
          type: "warning",
          center: true,
          roundButton: true,
        }
      );
    } catch (error) {
      return; // Người dùng hủy bỏ
    }
  }

  processingId.value = selectedSession.value.id;

  try {
    // 3. 🌟 FIX: Gọi API lưu điều khoản, nhưng KHÔNG CHẶN nếu xảy ra lỗi
    if (classTerm.value && isAgreed.value) {
      const targetTermId = classTerm.value.id || classTerm.value.termId || classTerm.value.term_id;
      if (targetTermId) {
        try {
          await TermService.acceptTerm(targetTermId);
        } catch (termError) {
          // Bỏ qua lỗi ngầm để không ảnh hưởng đến thanh toán
          console.warn("Lưu lịch sử điều khoản thất bại nhưng vẫn tiếp tục thanh toán.", termError);
        }
      }
    }

    // 4. GỌI API THANH TOÁN CHÍNH
    const payload = {
      referralCode: store.referralCode || undefined,
      paymentMethod: paymentMethod.value 
    };

    const res: any = await EnrollmentAPI.payForCoachingSession(selectedSession.value.id, payload);

    if (paymentMethod.value === "WALLET") {
       ElMessage.success("Thanh toán thành công bằng Ví GoalIn Elite!");
       if (typeof closeModal === 'function') closeModal();
       
       setTimeout(() => {
         router.push('/enrollment/my-learning');
       }, 1500);
       return;
    }

    let result = res.result || (res.data && res.data.result);
    const paymentUrl = result ? (result.payment_url || result.paymentUrl) : null;

    if (paymentUrl) {
      window.location.href = paymentUrl;
    } else {
      ElMessage.error("Lỗi: Server không trả về link thanh toán VNPAY");
    }

  } catch (error: any) {
    const errorMsg = error.response?.data?.message || error.message || "Lỗi thanh toán, vui lòng thử lại!";
    ElMessage.error(errorMsg);
  } finally {
    processingId.value = null;
  }
};


onMounted(fetchPendingOrders);
</script>

<template>
  <div class="min-h-screen bg-gray-50 py-10 font-sans">
    <div class="container mx-auto px-4 max-w-4xl">
      
      <div class="flex items-center gap-4 mb-8">
        <button 
          @click="router.push('/enrollment/my-learning')" 
          class="p-2.5 bg-white border border-gray-200 rounded-xl text-gray-500 hover:text-blue-600 hover:border-blue-200 shadow-sm transition-all group"
        >
          <ArrowLeft class="w-5 h-5 group-hover:-translate-x-1 transition-transform" />
        </button>
        <div>
          <h1 class="text-2xl font-bold text-gray-900">Học phí chờ thanh toán</h1>
          <p class="text-gray-500 text-sm mt-1">Danh sách các buổi Coaching 1-1 đã được lên lịch.</p>
        </div>
      </div>

      <div v-if="loading" class="space-y-4">
        <div v-for="i in 3" :key="i" class="h-32 bg-white rounded-xl animate-pulse"></div>
      </div>

      <div v-else-if="pendingSessions.length === 0" class="text-center py-20 bg-white rounded-2xl border border-dashed border-gray-300">
        <div class="w-16 h-16 bg-green-50 text-green-600 rounded-full flex items-center justify-center mx-auto mb-4">
          <CheckCircle class="w-8 h-8" />
        </div>
        <h3 class="text-lg font-bold text-gray-900">Không có khoản nợ nào</h3>
        <p class="text-gray-500">Bạn đã hoàn tất thanh toán cho tất cả các lớp học.</p>
        <button @click="router.push('/enrollment/my-learning')" class="mt-4 text-blue-600 font-bold hover:underline">
          Quay lại lớp học
        </button>
      </div>

      <div v-else class="space-y-4">
        <div 
          v-for="session in pendingSessions" 
          :key="session.id"
          class="bg-white border border-gray-200 rounded-xl p-5 flex flex-col md:flex-row items-start md:items-center gap-6 shadow-sm hover:shadow-md transition"
        >
          <div class="w-16 h-16 bg-purple-50 text-purple-600 rounded-xl flex items-center justify-center shrink-0 border border-purple-100">
            <User class="w-8 h-8" />
          </div>

          <div class="flex-1">
            <div class="flex items-center gap-2 mb-1">
              <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2 py-0.5 rounded uppercase">Coaching 1:1</span>
              <h3 class="font-bold text-gray-900 text-lg">{{ session.title }}</h3>
            </div>
            
            <div class="flex flex-wrap gap-4 text-sm text-gray-500 mt-2">
              <div class="flex items-center gap-1.5">
                <Calendar class="w-4 h-4 text-gray-400" />
                {{ session.startTime ? new Date(session.startTime).toLocaleDateString('vi-VN') : 'Chưa xếp lịch' }}
              </div>
              <div class="flex items-center gap-1.5">
                <Clock class="w-4 h-4 text-gray-400" />
                {{ session.startTime ? new Date(session.startTime).toLocaleTimeString('vi-VN', {hour: '2-digit', minute:'2-digit'}) : '--:--' }}
              </div>
            </div>
          </div>

          <div class="flex flex-col items-end gap-3 w-full md:w-auto mt-4 md:mt-0 pt-4 md:pt-0 border-t md:border-t-0 border-gray-100">
            <div class="text-right">
              <div class="text-xs text-gray-400 uppercase font-bold">Số tiền</div>
              <div class="text-xl font-extrabold text-orange-600">{{ formatCurrency(session.cost) }}</div>
            </div>
            
            <button 
              @click="openPaymentModal(session)"
              :disabled="!!processingId"
              class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-6 rounded-lg shadow-lg shadow-blue-200 transition flex items-center gap-2 disabled:opacity-70"
            >
              <CreditCard class="w-4 h-4" />
              Thanh toán ngay
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div class="bg-white w-full max-w-lg rounded-2xl shadow-2xl flex flex-col overflow-hidden max-h-[90vh]">
        
        <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white shrink-0">
          <div>
            <h2 class="text-xl font-bold text-gray-900">Xác nhận thanh toán</h2>
            <p class="text-xs text-gray-500 uppercase tracking-wide mt-1">Coaching 1-1</p>
          </div>
          <button @click="closeModal" class="p-2 hover:bg-gray-100 rounded-full transition text-gray-400 hover:text-gray-600">
            <X class="w-5 h-5" />
          </button>
        </div>

        <div class="p-6 overflow-y-auto custom-scrollbar">
          <div class="bg-blue-50 border border-blue-100 rounded-xl p-4 mb-6 flex items-center gap-4">
             <div class="w-10 h-10 bg-white rounded-lg flex items-center justify-center text-blue-600 shadow-sm shrink-0">
               <CheckCircle2 class="w-5 h-5" />
             </div>
             <div>
                <p class="text-xs text-blue-600 uppercase font-bold">Thanh toán phí</p>
                <h4 class="font-bold text-gray-900 text-sm">{{ selectedSession?.title }}</h4>
             </div>
          </div>

          <div class="mb-8">
            <label class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2">
              <Gift class="w-4 h-4 text-purple-600" /> Mã giới thiệu
            </label>
            <div class="flex gap-2">
              <input 
                v-model="referralInput" 
                :disabled="store.referralDiscount > 0" 
                type="text" 
                placeholder="Nhập mã giới thiệu (nếu có)" 
                class="flex-1 px-4 py-3 border border-gray-300 rounded-xl text-sm focus:ring-2 focus:ring-blue-500 outline-none" 
              />
              <button 
                v-if="!store.referralDiscount" 
                @click="applyReferral" 
                :disabled="!referralInput || store.isCheckingPromo" 
                class="bg-gray-100 text-gray-700 hover:bg-gray-200 px-5 py-2 rounded-xl text-xs font-bold transition flex items-center gap-2"
              >
                 <Loader2 v-if="store.isCheckingPromo" class="w-4 h-4 animate-spin"/>
                 Áp dụng
              </button>
              <button 
                v-else 
                @click="store.resetPromo" 
                class="text-red-500 text-xs font-bold px-3"
              >
                Xóa
              </button>
            </div>
            
            <div v-if="store.referralDiscount > 0" class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1">
               <CheckCircle2 class="w-3 h-3" /> Mã hợp lệ: -{{ formatCurrency(store.referralDiscount) }}
            </div>
            <div v-if="store.promoError" class="mt-2 text-red-500 text-xs flex items-center gap-1">
               <AlertCircle class="w-3 h-3" /> {{ store.promoError }}
            </div>
          </div>

          <div class="border-t border-gray-200 pt-6">
            
            <div class="mb-6 p-6 bg-slate-50 rounded-[2rem] border border-slate-100">
              <label class="block text-sm font-black text-slate-800 uppercase tracking-widest mb-4 flex items-center gap-2">
                <ShieldCheck class="w-4 h-4 text-blue-600" /> Chọn phương thức thanh toán
              </label>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div @click="paymentMethod = 'WALLET'" class="p-4 rounded-2xl border-2 cursor-pointer transition-all flex items-center gap-3 relative overflow-hidden" :class="paymentMethod === 'WALLET' ? 'border-blue-600 bg-white shadow-md' : 'border-transparent bg-white/50 hover:border-slate-200'">
                  <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center text-blue-600">
                    <Zap class="w-5 h-5 fill-current" />
                  </div>
                  <div class="flex-1">
                    <div class="text-sm font-bold text-slate-900">Ví GoalIn Elite</div>
                    <div class="text-[11px] font-medium text-slate-500 flex items-center gap-1">
                      Số dư: <span class="text-blue-600 font-bold">{{ formatCurrency(userWalletBalance) }}</span>
                    </div>
                  </div>
                  <div v-if="paymentMethod === 'WALLET'" class="text-blue-600"><CheckCircle2 class="w-5 h-5" /></div>
                  
                  <div v-if="userWalletBalance < finalPrice" class="absolute inset-0 bg-white/60 backdrop-blur-[1px] flex items-center justify-center cursor-not-allowed group">
                    <span class="text-[10px] font-bold text-slate-400 bg-slate-100 px-2 py-1 rounded-full border border-slate-200">Không đủ số dư</span>
                  </div>
                </div>

                <div @click="paymentMethod = 'VNPAY'" class="p-4 rounded-2xl border-2 cursor-pointer transition-all flex items-center gap-3" :class="paymentMethod === 'VNPAY' ? 'border-blue-600 bg-white shadow-md' : 'border-transparent bg-white/50 hover:border-slate-200'">
                  <div class="w-10 h-10 rounded-full bg-red-50 flex items-center justify-center text-red-500">
                    <CreditCard class="w-5 h-5" />
                  </div>
                  <div class="flex-1">
                    <div class="text-sm font-bold text-slate-900">VNPay Online</div>
                    <div class="text-[11px] font-medium text-slate-500">Thẻ ATM / QR Code</div>
                  </div>
                  <div v-if="paymentMethod === 'VNPAY'" class="text-blue-600"><CheckCircle2 class="w-5 h-5" /></div>
                </div>
              </div>
            </div>

            <div v-if="classTerm" class="mb-6 flex items-start gap-3 p-4 bg-purple-50 rounded-xl border border-purple-100 transition-all" :class="{'ring-2 ring-red-400': !isAgreed}">
              <div class="flex items-center h-5 mt-0.5">
                <input 
                  id="terms-checkbox" 
                  type="checkbox" 
                  v-model="isAgreed" 
                  class="w-5 h-5 text-purple-600 bg-white border-gray-300 rounded focus:ring-purple-500 cursor-pointer"
                >
              </div>
              <div class="text-sm text-gray-700">
                Tôi đã đọc, hiểu rõ và đồng ý với 
                <button @click.prevent="showTermDialog = true" class="text-purple-600 font-bold hover:underline inline-flex items-center gap-1">
                  Điều khoản & Nội quy Coaching 1-1
                </button>
              </div>
            </div>

            <div class="flex justify-between items-center mb-6">
               <span class="text-lg font-bold text-gray-900">Tổng thanh toán</span>
               <span class="text-3xl font-extrabold text-blue-600">{{ formatCurrency(finalPrice) }}</span>
            </div>
            
            <button 
              @click="handlePay" 
              :disabled="!!processingId || (paymentMethod === 'WALLET' && userWalletBalance < finalPrice)" 
              class="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 flex items-center justify-center gap-2 transition disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <Loader2 v-if="processingId" class="w-5 h-5 animate-spin" />
              <CreditCard v-else class="w-5 h-5" />
              {{ paymentMethod === 'WALLET' ? 'Thanh toán bằng Ví' : 'Thanh toán qua VNPAY' }}
            </button>
          </div>
        </div>
      </div>
    </div><el-dialog 
      v-model="showTermDialog" 
      :title="classTerm?.title || 'Cam kết Coaching 1:1'" 
      width="750px" 
      top="8vh"
      class="premium-dialog"
      append-to-body
    >
      <div class="mb-4 text-sm text-purple-600 bg-purple-50 p-3 rounded-lg border border-purple-100">
        Để đảm bảo chất lượng cho phiên Coaching 1:1, vui lòng xác nhận các cam kết và nội quy dưới đây trước khi thanh toán.
      </div>
      
      <div class="ql-editor !p-0 max-h-[60vh] overflow-y-auto custom-scrollbar" v-html="classTerm?.content"></div>
      
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <el-button size="large" class="!rounded-xl" @click="showTermDialog = false">Hủy bỏ</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.2s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.98); }
  to { opacity: 1; transform: scale(1); }
}
</style>