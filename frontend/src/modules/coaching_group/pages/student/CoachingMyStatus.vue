<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useCoachingStore } from '../../stores/coaching.store';
import { useRouter } from 'vue-router';
import { 
  Timer, CircleCheckFilled, CircleCloseFilled, 
  Money, Search, VideoPlay, Calendar, Edit, Delete, RefreshLeft, InfoFilled 
} from '@element-plus/icons-vue';
import { ElMessageBox, ElMessage, ElLoading } from 'element-plus';

const store = useCoachingStore();
const router = useRouter();

// Trạng thái hiển thị dựa trên Database Constraint
const statusMap: Record<string, any> = {
  PENDING_DEPOSIT: { label: 'Chờ thanh toán phí', color: 'warning', icon: Money, step: 1 },
  DEPOSITED_WAITING: { label: 'Đang tìm đồng đội', color: 'primary', icon: Search, step: 2 },
  MATCHED: { label: 'Đã ghép nhóm', color: 'success', icon: CircleCheckFilled, step: 3 },
  CONFIRMED: { label: 'Lớp đã chốt', color: 'success', icon: CircleCheckFilled, step: 4 },
  EXPIRED_REFUND: { label: 'Hết hạn - Hoàn tiền', color: 'danger', icon: RefreshLeft, step: 0 },
  CANCELLED: { label: 'Đã hủy', color: 'info', icon: CircleCloseFilled, step: 0 }
};

const currentStatus = computed(() => {
  if (!store.myRequest) return null;
  return statusMap[store.myRequest.status] || statusMap.PENDING_DEPOSIT;
});

const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

// 🔥 [FIXED] Hàm gọi thanh toán thật
const handlePayment = async () => {
  if (!store.myRequest) return;

  const requestId = store.myRequest.id;
  
  // Hiển thị loading overlay cho pro
  const loading = ElLoading.service({
    lock: true,
    text: 'Đang khởi tạo giao dịch VNPAY...',
    background: 'rgba(255, 255, 255, 0.7)',
  });

  try {
    const paymentUrl = await store.getDepositUrl(requestId);
    
    if (paymentUrl) {
      ElMessage.success('Khởi tạo thành công. Đang chuyển hướng...');
      // CHUYỂN HƯỚNG SANG VNPAY
      window.location.href = paymentUrl;
    }
  } finally {
    loading.close();
  }
};

const handleCancel = () => {
  ElMessageBox.prompt('Vui lòng nhập lý do hủy:', 'Xác nhận hủy', {
    confirmButtonText: 'Hủy yêu cầu',
    cancelButtonText: 'Đóng',
    inputPattern: /.{5,}/,
    inputErrorMessage: 'Lý do phải dài hơn 5 ký tự'
  }).then(({ value }) => {
    if (store.myRequest) {
      store.cancelMyRequest(store.myRequest.id, value);
    }
  }).catch(() => {});
};

const handleUpdate = () => {
  router.push(`/group-coaching/register?edit=true&id=${store.myRequest?.id}`);
};

const handleFinalizePayment = async () => {
  if (!store.myRequest) return;

  const loading = ElLoading.service({
    lock: true,
    text: 'Đang tạo giao dịch thanh toán phần còn lại...',
    background: 'rgba(255, 255, 255, 0.7)',
  });

  try {
    // Gọi store lấy link Finalize
    const paymentUrl = await store.getFinalizeUrl(store.myRequest.id);
    
    if (paymentUrl) {
      window.location.href = paymentUrl;
    }
  } finally {
    loading.close();
  }
};

onMounted(() => {
  store.fetchMyRequest();
});
</script>

<template>
  <div class="min-h-screen bg-slate-50 py-10 px-4">
    <div class="max-w-3xl mx-auto">

      <div v-if="store.loading" class="bg-white p-10 rounded-xl shadow-sm text-center">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="!store.myRequest" class="bg-white p-10 rounded-xl shadow-sm text-center">
        <el-empty description="Bạn chưa có hồ sơ nguyện vọng nào">
          <el-button type="primary" size="large" @click="router.push('/group-coaching/register')" class="!rounded-full">
            Đăng ký tham gia ngay
          </el-button>
        </el-empty>
      </div>

      <div v-else class="space-y-6">
        
        <div class="bg-white p-8 rounded-xl shadow-lg border-t-4" :class="`border-${currentStatus?.color}`">
          <div class="flex justify-between items-start mb-6">
            <div>
              <p class="text-sm text-slate-500 uppercase tracking-wide font-bold">Mã hồ sơ: #{{ store.myRequest.id }}</p>
              <h1 class="text-2xl font-bold text-slate-800 mt-1 flex items-center gap-2">
                {{ currentStatus?.label }}
                <el-tag :type="currentStatus?.color" effect="dark" round>
                  {{ store.myRequest.status }}
                </el-tag>
              </h1>
            </div>
            <div class="text-right">
              <p class="text-xs text-slate-400">Ngày tạo</p>
              <p class="font-medium text-slate-700">
                {{ store.myRequest.createdAt ? new Date(store.myRequest.createdAt).toLocaleDateString('vi-VN') : '---' }}
              </p>
            </div>
          </div>

          <el-steps 
            v-if="['PENDING_DEPOSIT', 'DEPOSITED_WAITING', 'MATCHED', 'CONFIRMED'].includes(store.myRequest.status)"
            :active="currentStatus?.step" 
            finish-status="success" 
            align-center
            class="mb-8"
          >
            <el-step title="Đăng ký" />
            <el-step title="Thanh toán" />
            <el-step title="Ghép nhóm" />
            <el-step title="Vào lớp" />
          </el-steps>

          <div v-if="store.myRequest.status === 'PENDING_DEPOSIT'" class="mt-4 bg-orange-50 border border-orange-200 p-5 rounded-lg flex flex-col md:flex-row items-center justify-between gap-4">
            <div class="flex items-center gap-3">
              <div class="bg-orange-100 p-3 rounded-full text-orange-600 shadow-inner">
                <Money class="w-7 h-7"/>
              </div>
              <div>
                <p class="font-bold text-orange-800 text-lg">Yêu cầu thanh toán phí cam kết</p>
                <p class="text-sm text-orange-600">Số tiền: <b class="text-lg">{{ formatCurrency(store.myRequest.depositAmount || 500000) }}</b></p>
              </div>
            </div>
            <el-button 
              type="warning" 
              size="large" 
              @click="handlePayment" 
              :loading="store.paymentLoading"
              class="!px-8 !rounded-full !font-bold shadow-lg shadow-orange-200 hover:scale-105 transition-transform"
            >
              Thanh toán ngay qua VNPAY
            </el-button>
          </div>

          <div v-if="store.myRequest.status === 'DEPOSITED_WAITING'" class="mt-4 bg-blue-50 border border-blue-200 p-8 rounded-lg text-center relative overflow-hidden">
            <div class="radar-scan"></div> 
            <div class="relative z-10">
              <div class="inline-block bg-blue-100 p-4 rounded-full text-blue-600 mb-4 animate-spin-slow">
                <Search class="w-10 h-10"/>
              </div>
              <h3 class="font-bold text-blue-800 text-xl">Hệ thống đang ghép nhóm cho bạn</h3>
              <p class="text-blue-600 mt-2">Dựa trên Pain Points và Lịch rảnh, AI đang quét tìm những đồng đội phù hợp nhất.</p>
            </div>
          </div>

          <div v-if="store.myRequest.status === 'MATCHED'" class="mt-6 space-y-6">
            
            <div class="bg-green-50 border border-green-200 p-4 rounded-lg flex items-start gap-3">
              <el-icon class="text-green-600 text-xl mt-1"><CircleCheckFilled /></el-icon>
              <div>
                <h3 class="font-bold text-green-800 text-lg">Chúc mừng! Bạn đã được xếp lớp.</h3>
                <p class="text-green-700 text-sm">
                  Lớp học <b>{{ store.myRequest.matchedClass?.name }}</b> đã sẵn sàng. 
                  Vui lòng hoàn tất học phí để nhận lịch học chi tiết.
                </p>
              </div>
            </div>

            <div class="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
              <h4 class="font-bold text-slate-700 mb-3 uppercase text-xs tracking-wider">Thông tin lớp học</h4>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="flex items-center gap-3">
                  <div class="bg-indigo-50 p-2 rounded text-indigo-600"><VideoPlay /></div>
                  <div>
                    <p class="text-xs text-slate-500">Chủ đề</p>
                    <p class="font-medium text-slate-800">{{ store.myRequest.topicInterest }}</p>
                  </div>
                </div>
                <div class="flex items-center gap-3">
                  <div class="bg-indigo-50 p-2 rounded text-indigo-600"><Calendar /></div>
                  <div>
                    <p class="text-xs text-slate-500">Lịch học</p>
                    <p class="font-medium text-slate-800">{{ store.myRequest.matchedClass?.scheduleText || 'Đang cập nhật' }}</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="bg-slate-50 rounded-xl p-6 border border-slate-200">
              <h4 class="font-bold text-slate-700 mb-4 flex items-center gap-2">
                <el-icon><Money /></el-icon> Chi tiết thanh toán
              </h4>
              
              <div class="space-y-3 text-sm">
                <div class="flex justify-between text-slate-500">
                  <span>Học phí gốc:</span>
                  <span>{{ formatCurrency((store.myRequest.paymentInfo?.paidAmount || 0) + (store.myRequest.paymentInfo?.remainingAmount || 0)) }}</span>
                </div>
                <div class="flex justify-between text-green-600">
                  <span>Đã đặt cọc (Trừ trực tiếp):</span>
                  <span>- {{ formatCurrency(store.myRequest.paymentInfo?.paidAmount || 500000) }}</span>
                </div>
                <div class="border-t border-slate-200 my-2"></div>
                <div class="flex justify-between items-center">
                  <span class="font-bold text-slate-800 text-lg">Cần thanh toán:</span>
                  <span class="font-bold text-red-600 text-2xl">
                    {{ formatCurrency(store.myRequest.paymentInfo?.remainingAmount || 0) }}
                  </span>
                </div>
              </div>

              <el-button 
                type="primary" 
                size="large" 
                class="w-full mt-6 !h-12 !text-lg !font-bold shadow-lg shadow-indigo-200"
                :loading="store.paymentLoading"
                @click="handleFinalizePayment"
              >
                Thanh toán nốt {{ formatCurrency(store.myRequest.paymentInfo?.remainingAmount || 0) }}
              </el-button>
              
              <p class="text-center text-xs text-slate-400 mt-3">
                Thanh toán an toàn qua cổng VNPAY. Hoàn thành để vào lớp ngay.
              </p>
            </div>
          </div>

          <div v-if="store.myRequest.status === 'CONFIRMED'" class="mt-6 text-center">
             <el-result
              icon="success"
              title="Đăng ký thành công!"
              sub-title="Bạn đã là thành viên chính thức của lớp học."
            >
              <template #extra>
                <div class="bg-green-50 p-4 rounded-xl border border-green-100 inline-block text-left min-w-[300px]">
                   <p class="font-bold text-green-800 mb-2">Thông tin lớp:</p>
                   <ul class="text-sm space-y-1 text-green-700">
                     <li>Lớp: <b>{{ store.myRequest.matchedClass?.name }}</b></li>
                     <li>Lịch: {{ store.myRequest.matchedClass?.scheduleText }}</li>
                     <li>Mentor: {{ store.myRequest.matchedClass?.coachName }}</li>
                   </ul>
                </div>
                <div class="mt-6">
                  <el-button type="primary" size="large">Vào lớp học ngay</el-button>
                </div>
              </template>
            </el-result>
          </div>

          <div v-if="store.myRequest.status === 'EXPIRED_REFUND'" class="mt-4 bg-red-50 border border-red-200 p-6 rounded-lg text-center">
             <el-icon class="text-4xl text-red-500 mb-2"><RefreshLeft /></el-icon>
             <h3 class="font-bold text-red-800 text-lg">Không tìm thấy nhóm phù hợp</h3>
             <p class="text-red-600 text-sm mt-1">Hệ thống sẽ thực hiện hoàn tiền cọc tự động cho bạn trong thời gian sớm nhất.</p>
          </div>
        </div>

        <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
          <h3 class="font-bold text-slate-800 mb-4 flex items-center gap-2 border-b pb-3">
            <el-icon class="text-indigo-500"><Edit /></el-icon> Chi tiết Nguyện vọng hồ sơ
          </h3>
          
          <el-descriptions :column="1" border class="mb-4 custom-descriptions">
            <el-descriptions-item label="Chủ đề quan tâm">
              <span class="font-bold text-indigo-700">{{ store.myRequest?.topicInterest || '---' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="Trình độ hiện tại">
              <el-tag size="small">{{ store.myRequest?.currentLevel || '---' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="Tiêu chí ưu tiên">
              {{ store.myRequest?.priorityFactor === 'TIME_FIRST' ? 'Ưu tiên khớp lịch học' : 'Ưu tiên khớp chủ đề' }}
            </el-descriptions-item>
            <el-descriptions-item label="Khung giờ có thể học">
              <div class="flex flex-wrap gap-1.5">
                <el-tag v-for="slot in store.myRequest?.availabilitySlots" :key="slot" type="info" size="small" effect="plain">
                  {{ slot }}
                </el-tag>
              </div>
            </el-descriptions-item>
             <el-descriptions-item label="Vấn đề đang gặp phải">
               <p class="italic text-slate-600">{{ store.myRequest?.painPoints || 'Chưa cung cấp' }}</p>
             </el-descriptions-item>
          </el-descriptions>

          <div class="flex justify-end gap-3 pt-4" v-if="['PENDING_DEPOSIT', 'DEPOSITED_WAITING'].includes(store.myRequest.status)">
            <el-button :icon="Edit" @click="handleUpdate" plain>Sửa nguyện vọng</el-button>
            <el-button type="danger" plain :icon="Delete" @click="handleCancel">Hủy đăng ký</el-button>
          </div>
        </div>

        <div class="bg-indigo-900 text-indigo-100 p-6 rounded-xl shadow-lg">
          <div class="flex items-center gap-2 mb-3">
             <el-icon class="text-xl"><InfoFilled /></el-icon>
             <span class="font-bold text-lg">Bạn cần biết:</span>
          </div>
          <ul class="space-y-2 text-sm opacity-90">
            <li class="flex gap-2"><span>•</span> <span>Phí cam kết giúp hệ thống lọc người dùng ảo và đảm bảo chất lượng nhóm ghép.</span></li>
            <li class="flex gap-2"><span>•</span> <span>Sau 14 ngày nếu không có nhóm phù hợp, tiền sẽ được hoàn 100%.</span></li>
            <li class="flex gap-2"><span>•</span> <span>Khi ghép nhóm thành công, bạn sẽ nhận được thông báo qua Email/Zalo.</span></li>
          </ul>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.border-warning { border-color: var(--el-color-warning); }
.border-primary { border-color: var(--el-color-primary); }
.border-success { border-color: var(--el-color-success); }
.border-danger { border-color: var(--el-color-danger); }
.border-info { border-color: var(--el-color-info); }

.radar-scan {
  position: absolute;
  top: 50%; left: 50%;
  width: 300px; height: 300px;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.15) 0%, transparent 70%);
  transform: translate(-50%, -50%) scale(0);
  animation: radar 2.5s infinite ease-out;
  border-radius: 50%;
}

@keyframes radar {
  0% { transform: translate(-50%, -50%) scale(0.5); opacity: 1; }
  100% { transform: translate(-50%, -50%) scale(3.5); opacity: 0; }
}

@keyframes spin-slow {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.animate-spin-slow {
  animation: spin-slow 8s linear infinite;
}

.animate-pulse-slow {
  animation: pulse 2s infinite;
}

:deep(.custom-descriptions .el-descriptions__label) {
  width: 180px;
  font-weight: 600;
  background-color: #fcfcfd;
}
</style>