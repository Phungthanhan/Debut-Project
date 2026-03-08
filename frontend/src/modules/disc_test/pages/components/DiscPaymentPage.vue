<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Ticket, Loading, Right, Check, Lock } from '@element-plus/icons-vue';
import DiscClientService from '../../services/disc.service';

const route = useRoute();
const discAttemptId = Number(route.params.id);

// --- STATE ---
const loading = ref(false);       // Loading khi tải trang
const processing = ref(false);    // Loading khi bấm nút Thanh toán
const applyingVoucher = ref(false); 

const voucherCode = ref('');
const appliedVoucher = ref<string | null>(null);

// Thông tin giá
const priceInfo = ref({
  originalPrice: 0,
  discountAmount: 0,
  finalPrice: 0,
  testTitle: 'Đang tải thông tin...'
});

// Format tiền tệ
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

// 1. Load thông tin ban đầu
onMounted(async () => {
  if (!discAttemptId || isNaN(discAttemptId)) {
    ElMessage.error('ID bài thi không hợp lệ');
    return;
  }

  loading.value = true;
  try {
    const res = await DiscClientService.getPaymentInfo(discAttemptId);
    // [FIX] Backend trả về 1000
    if (res.code === 1000) {
      priceInfo.value.originalPrice = res.result.originalPrice;
      priceInfo.value.finalPrice = res.result.originalPrice;
    }
  } catch (e) {
    console.error("Lỗi load trang:", e);
    ElMessage.error('Lỗi tải thông tin thanh toán');
  } finally {
    loading.value = false; // Luôn tắt loading để nút sáng lên
  }
});

// 2. Check Voucher
const handleApplyVoucher = async () => {
  if (!voucherCode.value) return;
  
  applyingVoucher.value = true;
  try {
    const res = await DiscClientService.checkVoucher({
      discAttemptId: discAttemptId,
      voucherCode: voucherCode.value
    });

    if (res.code === 1000) {
      const data = res.result;
      priceInfo.value.discountAmount = data.discountAmount;
      priceInfo.value.finalPrice = data.finalPrice;
      appliedVoucher.value = voucherCode.value; 
      ElMessage.success(data.message || 'Áp dụng mã giảm giá thành công!');
    } else {
      ElMessage.error(res.message || 'Mã giảm giá không hợp lệ');
    }
  } catch (e: any) {
    priceInfo.value.discountAmount = 0;
    priceInfo.value.finalPrice = priceInfo.value.originalPrice;
    appliedVoucher.value = null;
    ElMessage.error(e.response?.data?.message || 'Lỗi kiểm tra mã');
  } finally {
    applyingVoucher.value = false;
  }
};

const removeVoucher = () => {
  voucherCode.value = '';
  appliedVoucher.value = null;
  priceInfo.value.discountAmount = 0;
  priceInfo.value.finalPrice = priceInfo.value.originalPrice;
};

// 3. XỬ LÝ THANH TOÁN (Debug Mode)
const handlePayment = async () => {
  processing.value = true;
  
  try {
    // 1. GỌI API
    const res: any = await DiscClientService.createPaymentUrl({
      discAttemptId: discAttemptId,
      voucherCode: appliedVoucher.value 
    });
    
    // [DEBUG 1] In toàn bộ object trả về xem nó có hình thù gì
    console.log("Server Full Response:", res);
    
    // [DEBUG 2] Dùng Alert để chắc chắn code chạy đến đây
    // alert("Backend đã phản hồi! Kiểm tra console.");

    // 2. TÌM DỮ LIỆU (Xử lý các trường hợp Axios wrapper)
    // Đôi khi res là AxiosResponse nên dữ liệu nằm trong res.data
    const actualData = res.data || res; 
    
    const serverCode = actualData.code;
    // Backend Java của bạn đang trả URL vào message
    const paymentUrl = actualData.result || actualData.message; 

    console.log("Parsed Data:", { serverCode, paymentUrl });

    // 3. KIỂM TRA ĐIỀU KIỆN & REDIRECT
    if (serverCode === 1000) {
        if (paymentUrl && typeof paymentUrl === 'string' && paymentUrl.includes('http')) {
            console.log("LINK TÌM THẤY -> REDIRECT NGAY LẬP TỨC");
            
            // [DEBUG 3] Thông báo trước khi chuyển trang
            // alert(`Sắp chuyển hướng tới: ${paymentUrl}`);
            
            window.location.href = paymentUrl;
            return; // Dừng hàm luôn
        } else {
            console.error("Lỗi: Code 1000 nhưng URL không hợp lệ", paymentUrl);
            ElMessage.error('Lỗi: URL thanh toán trống hoặc không hợp lệ.');
        }
    } else {
        console.error("Lỗi: Server code không phải 1000", serverCode);
        ElMessage.error(actualData.message || 'Lỗi từ phía Server.');
    }

  } catch (e: any) {
    console.error("Lỗi Exception:", e);
    const msg = e.response?.data?.message || e.message || 'Lỗi kết nối không xác định';
    ElMessage.error("Lỗi: " + msg);
  } finally {
    // Tắt loading
    setTimeout(() => {
        if (!document.hidden) processing.value = false;
    }, 1000);
  }
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden">
      
      <div class="bg-blue-600 p-6 text-white text-center">
        <div class="w-10 h-10 bg-white/20 backdrop-blur rounded-full flex items-center justify-center mx-auto mb-2">
            <el-icon><Lock /></el-icon>
        </div>
        <h2 class="text-xl font-bold mb-1">Xác nhận thanh toán</h2>
        <p class="text-blue-100 text-sm">Mở khóa kết quả chi tiết DISC</p>
      </div>

      <div class="p-6 space-y-6">
        <div class="flex justify-between items-center border-b border-gray-100 pb-4">
          <div>
            <div class="font-bold text-gray-800">{{ priceInfo.testTitle }}</div>
            <div class="text-xs text-gray-500">Full Report PDF + Tư vấn 1:1</div>
          </div>
          <div class="font-bold text-gray-700">{{ formatCurrency(priceInfo.originalPrice) }}</div>
        </div>

        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200">
          <label class="text-xs font-bold text-gray-500 uppercase mb-2 block flex items-center gap-1">
            <el-icon><Ticket /></el-icon> Mã ưu đãi / Voucher
          </label>
          
          <div class="flex gap-2">
            <el-input 
              v-model="voucherCode" 
              placeholder="Nhập mã giảm giá" 
              :disabled="!!appliedVoucher"
              clearable
              @keyup.enter="handleApplyVoucher"
            />
            <el-button 
              v-if="!appliedVoucher"
              type="primary" 
              :loading="applyingVoucher"
              :disabled="!voucherCode"
              @click="handleApplyVoucher"
            >
              Áp dụng
            </el-button>
            <el-button 
              v-else 
              type="danger" 
              plain 
              @click="removeVoucher"
            >
              Gỡ bỏ
            </el-button>
          </div>

          <div v-if="appliedVoucher" class="mt-2 text-xs text-green-600 flex items-center gap-1 font-medium">
            <el-icon><Check /></el-icon> Đã áp dụng mã: <b>{{ appliedVoucher }}</b>
          </div>
        </div>

        <div class="space-y-2 text-sm">
          <div class="flex justify-between text-gray-500">
            <span>Tạm tính</span>
            <span>{{ formatCurrency(priceInfo.originalPrice) }}</span>
          </div>
          
          <div v-if="priceInfo.discountAmount > 0" class="flex justify-between text-green-600 font-medium">
            <span>Giảm giá</span>
            <span>-{{ formatCurrency(priceInfo.discountAmount) }}</span>
          </div>

          <div class="border-t border-gray-100 pt-2 flex justify-between items-center mt-2">
            <span class="font-bold text-gray-800">Tổng thanh toán</span>
            <span class="text-xl font-bold text-blue-600">{{ formatCurrency(priceInfo.finalPrice) }}</span>
          </div>
        </div>

        <button 
          class="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-blue-200 transition-all flex items-center justify-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
          :disabled="processing || loading"
          @click="handlePayment"
        >
          <el-icon v-if="processing" class="is-loading"><Loading /></el-icon>
          <span v-else>{{ priceInfo.finalPrice === 0 ? 'Mở khóa miễn phí' : 'Thanh toán qua VNPAY' }}</span>
          <el-icon v-if="!processing"><Right /></el-icon>
        </button>
        
        <p class="text-[10px] text-gray-400 text-center">
          Bằng việc thanh toán, bạn đồng ý với điều khoản sử dụng dịch vụ.
        </p>
      </div>
    </div>
  </div>
</template>