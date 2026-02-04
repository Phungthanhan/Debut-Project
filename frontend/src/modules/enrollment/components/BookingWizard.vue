<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useEnrollmentStore } from '../store';
import { 
  X, Calendar, CheckCircle2, AlertTriangle, 
  Loader2, Ticket, Gift, Clock, ShieldCheck, Zap 
} from 'lucide-vue-next';
import type { Package, PackageDetail } from '../models';

const props = defineProps<{
  isOpen: boolean;
  pkg: Package | null;
}>();

const emit = defineEmits(['close']);
const store = useEnrollmentStore();

// State
const voucherInput = ref('');
const referralInput = ref('');
const step = ref(1);
const selectedClassId = ref<number | null>(null);
const selectedClassPrice = ref(0);
const packageDetail = ref<PackageDetail | null>(null);
const isLoadingDetail = ref(false);

// Formatters
const formatPrice = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const getDayName = (dateStr: string) => {
  if (!dateStr) return '';
  const days = ['Chủ Nhật', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy'];
  return days[new Date(dateStr).getDay()];
};

// --- LOGIC GROUP LỊCH HỌC ---
const sortedClasses = computed(() => {
  if (!packageDetail.value?.availableClasses) return [];
  // Lọc lớp OPEN & Còn chỗ
  return [...packageDetail.value.availableClasses]
    .filter(c => c.status === 'OPEN' && c.remainingSlots > 0)
    .sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
});

const nearestClass = computed(() => {
  if (sortedClasses.value.length === 0) return null;
  return sortedClasses.value[0];
});

const groupedClasses = computed(() => {
  const groups: Record<string, any[]> = {};
  
  // Hiển thị tất cả các lớp trong list (Trừ lớp nearest nếu muốn tách riêng, ở đây ta để chung cho thống nhất nếu list ít)
  // Hoặc tách riêng nearestClass ở trên cùng
  sortedClasses.value.forEach(cls => {
    if (nearestClass.value && cls.id === nearestClass.value.id) return; // Bỏ qua lớp đã highlight

    const d = new Date(cls.startDate);
    const monthKey = `Tháng ${d.getMonth() + 1}, ${d.getFullYear()}`;
    if (!groups[monthKey]) groups[monthKey] = [];
    groups[monthKey].push(cls);
  });
  return groups;
});

// --- INIT & HANDLERS ---
onMounted(async () => {
  store.resetPromo();
  if (props.pkg) {
    step.value = 1;
    isLoadingDetail.value = true;
    try {
      await store.fetchPackageDetail(props.pkg.id);
      packageDetail.value = store.currentPackage;
      
      // Auto-select nearest class
      if (nearestClass.value) {
        selectedClassId.value = nearestClass.value.id;
        selectedClassPrice.value = nearestClass.value.price;
      }
    } finally {
      isLoadingDetail.value = false;
    }
  }
});

const selectClass = (clazz: any) => {
  selectedClassId.value = clazz.id;
  selectedClassPrice.value = clazz.price;
  step.value = 2; // Chuyển sang thanh toán ngay
};

const finalAmount = computed(() => {
  const total = selectedClassPrice.value - store.discountAmount;
  return total > 0 ? total : 0;
});

// Promo & Payment Actions
const applyVoucher = async () => {
  if (!voucherInput.value || !selectedClassId.value) return;
  await store.checkVoucher(voucherInput.value, selectedClassId.value);
};

const applyReferral = async () => {
  if (!referralInput.value) return;
  await store.checkReferral(referralInput.value);
};

const handlePayment = async () => {
  if (!selectedClassId.value) return;
  try {
    const paymentUrl = await store.registerClass(selectedClassId.value);
    if (paymentUrl) window.location.href = paymentUrl;
  } catch (e) { }
};
</script>

<template>
  <div v-if="isOpen" class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in duration-200">
    <div class="bg-white w-full max-w-4xl h-[85vh] rounded-2xl shadow-2xl flex flex-col overflow-hidden">
      
      <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white sticky top-0 z-10">
        <div>
          <h2 class="text-xl font-bold text-gray-900">{{ pkg?.name }}</h2>
          <p class="text-xs text-gray-500 mt-1 uppercase tracking-wide">Chọn lịch khai giảng</p>
        </div>
        <button @click="emit('close')" class="p-2 hover:bg-gray-100 rounded-full transition text-gray-400 hover:text-gray-600">
          <X class="w-6 h-6" />
        </button>
      </div>

      <div class="flex flex-1 overflow-hidden">
        
        <div class="flex-1 overflow-y-auto p-6 bg-gray-50">
          
          <div v-if="isLoadingDetail" class="flex flex-col items-center justify-center h-full text-gray-400">
            <Loader2 class="w-10 h-10 animate-spin mb-3 text-primary" />
            <span class="text-sm font-medium">Đang tải lịch khai giảng...</span>
          </div>

          <div v-else-if="step === 1">
            
            <div v-if="nearestClass" class="mb-8">
              <div class="flex items-center gap-2 mb-3">
                <Zap class="w-4 h-4 text-yellow-500 fill-yellow-500" />
                <span class="text-sm font-bold text-gray-700 uppercase">Sớm nhất</span>
              </div>

              <div 
                @click="selectClass(nearestClass)"
                class="group bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-xl p-5 cursor-pointer hover:shadow-md transition flex items-center gap-5 relative overflow-hidden"
              >
                <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500"></div>

                <div class="flex flex-col items-center justify-center w-16 h-16 bg-white rounded-lg shadow-sm text-blue-700 shrink-0">
                  <span class="text-[10px] font-bold uppercase">{{ getDayName(nearestClass.startDate).split(' ')[1] }}</span>
                  <span class="text-2xl font-extrabold">{{ new Date(nearestClass.startDate).getDate() }}</span>
                </div>

                <div class="flex-1">
                  <h4 class="font-bold text-lg text-gray-900 group-hover:text-primary transition">{{ nearestClass.title }}</h4>
                  <div class="flex items-center gap-4 mt-1 text-sm text-gray-600">
                    <span class="flex items-center gap-1.5"><Calendar class="w-4 h-4" /> {{ formatDate(nearestClass.startDate) }}</span>
                    <span class="text-green-600 font-medium bg-green-50 px-2 py-0.5 rounded text-xs">Đang nhận đăng ký</span>
                  </div>
                </div>

                <div class="shrink-0 text-right">
                   <div class="text-lg font-bold text-primary">{{ formatPrice(nearestClass.price) }}</div>
                   <button class="text-xs font-bold text-blue-600 bg-white border border-blue-200 px-3 py-1.5 rounded mt-1 shadow-sm group-hover:bg-blue-600 group-hover:text-white transition">Chọn ngay</button>
                </div>
              </div>
            </div>

            <div v-for="(classes, month) in groupedClasses" :key="month" class="mb-8">
              <div class="flex items-center gap-3 mb-4">
                <span class="text-xs font-bold text-gray-500 uppercase bg-gray-200 px-2 py-1 rounded">{{ month }}</span>
                <div class="h-px bg-gray-200 flex-1"></div>
              </div>

              <div class="grid gap-3">
                <div 
                  v-for="clazz in classes" 
                  :key="clazz.id"
                  class="group bg-white border border-gray-200 rounded-xl p-4 hover:border-primary cursor-pointer transition flex items-center gap-4"
                  @click="selectClass(clazz)"
                >
                  <div class="w-12 h-12 bg-gray-100 rounded-lg flex flex-col items-center justify-center text-gray-500 shrink-0">
                    <span class="text-[10px] font-bold uppercase">{{ getDayName(clazz.startDate).split(' ')[1] }}</span>
                    <span class="text-lg font-bold">{{ new Date(clazz.startDate).getDate() }}</span>
                  </div>

                  <div class="flex-1">
                    <h4 class="font-bold text-gray-900 text-sm group-hover:text-primary">{{ clazz.title }}</h4>
                    <div class="flex items-center gap-3 mt-1 text-xs text-gray-500">
                       <span class="flex items-center gap-1"><Clock class="w-3 h-3" /> 19:30 (Dự kiến)</span>
                       <span class="text-green-600 font-medium">• Còn chỗ</span>
                    </div>
                  </div>

                  <div class="shrink-0 text-right">
                    <div class="font-bold text-primary text-sm">{{ formatPrice(clazz.price) }}</div>
                  </div>
                </div>
              </div>
            </div>

            <div v-if="!nearestClass && Object.keys(groupedClasses).length === 0" class="text-center py-20">
              <Calendar class="w-12 h-12 text-gray-300 mx-auto mb-3" />
              <p class="text-gray-500 text-sm">Chưa có lịch khai giảng mới.</p>
            </div>
          </div>

          <div v-else-if="step === 2" class="max-w-xl mx-auto py-6 animate-in slide-in-from-right-10 duration-300">
            <button @click="step = 1" class="text-xs font-bold text-gray-500 hover:text-primary mb-6 flex items-center gap-1">
              ← Chọn lịch khác
            </button>

            <div class="bg-blue-50 border border-blue-100 rounded-xl p-4 mb-6 flex items-center gap-4">
              <div class="w-10 h-10 bg-white rounded-lg flex items-center justify-center text-blue-600 shadow-sm shrink-0">
                <CheckCircle2 class="w-5 h-5" />
              </div>
              <div>
                <p class="text-xs text-blue-600 uppercase font-bold">Xác nhận đăng ký</p>
                <h4 class="font-bold text-gray-900 text-sm">
                  {{ packageDetail?.availableClasses.find(c => c.id === selectedClassId)?.title }}
                </h4>
              </div>
            </div>

            <div class="space-y-4 mb-8">
              <h4 class="font-bold text-sm text-gray-800">Mã ưu đãi</h4>
              <div class="flex gap-2">
                <input v-model="voucherInput" :disabled="store.voucherDiscount > 0" type="text" placeholder="Nhập mã giảm giá" class="flex-1 px-3 py-2 border rounded-lg uppercase text-sm focus:ring-1 focus:ring-primary outline-none" />
                <button v-if="!store.voucherDiscount" @click="applyVoucher" class="bg-gray-900 text-white px-4 py-2 rounded-lg text-xs font-bold hover:bg-black">Áp dụng</button>
                <button v-else @click="store.resetPromo" class="text-red-500 font-bold text-xs px-2">Xóa</button>
              </div>
              <div v-if="store.promoSuccess" class="text-green-600 text-xs flex items-center gap-1"><CheckCircle2 class="w-3 h-3"/> {{ store.promoSuccess }}</div>
              <div v-if="store.promoError" class="text-red-500 text-xs flex items-center gap-1"><AlertTriangle class="w-3 h-3"/> {{ store.promoError }}</div>
            </div>

            <div class="border-t border-gray-200 pt-6">
              <div class="flex justify-between items-center mb-6">
                <span class="text-lg font-bold text-gray-900">Tổng thanh toán</span>
                <span class="text-2xl font-extrabold text-primary">{{ formatPrice(finalAmount) }}</span>
              </div>

              <button 
                @click="handlePayment" 
                :disabled="store.isLoading"
                class="w-full bg-primary hover:bg-primary-600 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-primary/20 flex items-center justify-center gap-2 transition disabled:opacity-70"
              >
                <Loader2 v-if="store.isLoading" class="w-5 h-5 animate-spin" />
                <span v-else>Thanh toán qua VNPAY</span>
              </button>
              <div v-if="store.error" class="mt-3 text-red-500 text-xs text-center">{{ store.error }}</div>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template> 