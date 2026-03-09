<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request'; // Hoặc dùng EnrollmentAPI nếu đã bọc
import { formatCurrency } from '@/shared/utils/format'; // Hàm format tiền
import { Clock, Calendar, User, CreditCard, Loader2, AlertCircle,CheckCircle } from 'lucide-vue-next';
import { ElMessage } from 'element-plus';

const router = useRouter();
const pendingSessions = ref<any[]>([]);
const loading = ref(false);
const processingId = ref<number | null>(null); // Để loading nút bấm

// 1. Lấy danh sách chờ thanh toán
const fetchPendingOrders = async () => {
  loading.value = true;
  try {
    const res: any = await request.get('/enrollment/coaching/pending-payments');
    
    console.log("🔥 Debug Data:", res); // Bạn mở F12 xem dòng này in ra gì

    // Sửa dòng này: Kiểm tra kỹ các trường hợp
    if (Array.isArray(res)) {
        pendingSessions.value = res; // Trường hợp interceptor trả thẳng mảng
    } else if (res.result) {
        pendingSessions.value = res.result; // Trường hợp trả về object ApiResponse
    } else if (res.data && res.data.result) {
        pendingSessions.value = res.data.result; // Trường hợp axios thuần
    } else {
        pendingSessions.value = [];
    }

  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 2. Xử lý thanh toán
// Trong PendingOrdersPage.vue

const handlePay = async (session: any) => {
  processingId.value = session.id;
  try {
    const res: any = await request.post(`/enrollment/coaching/${session.id}/pay`);
    
    console.log("Response Thanh Toán:", res); // Debug xem nó trả về gì

    // 🔥 FIX: Hứng dữ liệu linh hoạt (vì axios interceptor có thể trả về result trực tiếp)
    let result = null;
    
    if (res.result) {
        result = res.result; // Trường hợp 1: Trả về body trực tiếp
    } else if (res.data && res.data.result) {
        result = res.data.result; // Trường hợp 2: Trả về object axios chuẩn
    }

    const payment_url = result ? result.payment_url : null;
    
    if (payment_url) {
      // Chuyển hướng sang VNPAY
      window.location.href = payment_url; 
    } else {
      ElMessage.error("Lỗi: Server không trả về link thanh toán");
    }

  } catch (error: any) {
    console.error(error);
    ElMessage.error(error.response?.data?.message || "Lỗi thanh toán");
  } finally {
    processingId.value = null;
  }
};

onMounted(fetchPendingOrders);
</script>

<template>
  <div class="min-h-screen bg-gray-50 py-10 font-sans">
    <div class="container mx-auto px-4 max-w-4xl">
      
      <div class="flex items-center justify-between mb-8">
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
              @click="handlePay(session)"
              :disabled="!!processingId"
              class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-6 rounded-lg shadow-lg shadow-blue-200 transition flex items-center gap-2 disabled:opacity-70"
            >
              <Loader2 v-if="processingId === session.id" class="w-4 h-4 animate-spin" />
              <CreditCard v-else class="w-4 h-4" />
              Thanh toán ngay
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>