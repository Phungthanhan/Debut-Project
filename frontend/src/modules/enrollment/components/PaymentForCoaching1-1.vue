<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useEnrollmentStore } from "../store";
import {
  X,
  Calendar,
  CheckCircle2,
  AlertTriangle,
  Loader2,
  Gift,
  Clock,
  Zap,
} from "lucide-vue-next";
import type { Package, PackageDetail } from "../models";
import { EnrollmentAPI } from "../services/api";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import request from "@/shared/services/request";
import { ElMessage, ElMessageBox } from "element-plus";

const props = defineProps<{
  isOpen: boolean;
  pkg: Package | null;
}>();

const emit = defineEmits(["close"]);
const store = useEnrollmentStore();
const authStore = useAuthStore();

// State
const referralInput = ref("");
const step = ref(1);
const selectedClassId = ref<number | null>(null);
const selectedClassPrice = ref(0);
const packageDetail = ref<PackageDetail | null>(null);
const isLoadingDetail = ref(false);
const isWaitlisting = ref(false); 

// Formatters
const formatPrice = (val: number) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val);

const formatDate = (dateStr?: string) => {
  if (!dateStr) return "";
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return "";
  return `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const getShortDayName = (dateStr?: string) => {
  if (!dateStr) return "";
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return "";
  const days = ["Nhật", "Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy"];
  return days[d.getDay()];
};

// Logic Grouping & Tìm Lớp
const sortedClasses = computed(() => {
  if (!packageDetail.value?.availableClasses) return [];
  return [...packageDetail.value.availableClasses]
      .filter((c) => c.status === "OPEN" || c.status === "CONFIRMED")
      .sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
});

const nearestClass = computed(() => sortedClasses.value[0]);

const groupedClasses = computed(() => {
  const groups: Record<string, any[]> = {};
  sortedClasses.value.forEach((cls) => {
    if (nearestClass.value && cls.id === nearestClass.value.id) return;
    const d = new Date(cls.startDate);
    const monthKey = `Tháng ${d.getMonth() + 1}, ${d.getFullYear()}`;
    if (!groups[monthKey]) groups[monthKey] = [];
    groups[monthKey].push(cls);
  });
  return groups;
});

const finalAmount = computed(() => {
  const total = selectedClassPrice.value - store.discountAmount;
  return total > 0 ? total : 0;
});

const isSelectedClassFull = computed(() => {
  const cls = packageDetail.value?.availableClasses.find((c) => c.id === selectedClassId.value);
  const slots = cls?.remainingSlots ?? (cls as any)?.remaining_slots ?? 0;
  return slots <= 0;
});

// Init
onMounted(async () => {
  store.resetPromo();
  store.error = null;
  if (props.pkg) {
    step.value = 1;
    isLoadingDetail.value = true;
    try {
      await store.fetchPackageDetail(props.pkg.id);
      packageDetail.value = store.currentPackage;

      if (nearestClass.value) {
        selectedClassId.value = nearestClass.value.id;
        selectedClassPrice.value = nearestClass.value.price;
      }
    } finally {
      isLoadingDetail.value = false;
    }
  }
});

// Actions
const selectClass = (clazz: any) => {
  selectedClassId.value = clazz.id;
  selectedClassPrice.value = clazz.price;
  step.value = 2;
  store.error = null;
};

const applyReferral = async () => {
  if (!referralInput.value || !selectedClassId.value) return;
  await store.checkReferral(referralInput.value, selectedClassId.value);
};

const handlePayment = async () => {
  if (!selectedClassId.value) return;
  try {
    const paymentUrl = await store.registerClass(selectedClassId.value);
    if (paymentUrl) window.location.href = paymentUrl;
  } catch (e: any) {
    console.error("Booking Error:", e);
  }
};

const handleWaitlist = async () => {
  if (!authStore.isAuthenticated) return ElMessage.warning("Vui lòng đăng nhập!");
  const studentId = authStore.user?.id;
  if (!studentId) return ElMessage.error("Vui lòng đăng nhập lại!");

  try {
    await ElMessageBox.confirm(
      "Lớp học này hiện đã đầy chỗ. Bạn có chắc chắn muốn tham gia Danh sách chờ không?",
      "Xác nhận tham gia Waitlist",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy bỏ", type: "warning", center: true }
    );

    isWaitlisting.value = true;
    store.error = null;
    await request.post(`/api/classes/${selectedClassId.value}/waitlist`, { studentId: studentId });
    
    ElMessage.success("🎉 Đăng ký danh sách chờ thành công!");
    emit("close");
  } catch (error: any) {
    if (error !== 'cancel') {
      store.error = error.response?.data?.message || "Có lỗi xảy ra.";
    }
  } finally {
    isWaitlisting.value = false;
  }
};
</script>

<template>
  <div v-if="isOpen" class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in duration-200">
    <div class="bg-white w-full max-w-4xl h-[85vh] rounded-2xl shadow-2xl flex flex-col overflow-hidden">
      <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white sticky top-0 z-10">
        <div>
          <h2 class="text-xl font-bold text-gray-900">{{ pkg?.name }}</h2>
          <p class="text-xs text-gray-500 mt-1 uppercase tracking-wide">Đặt chỗ & Thanh toán</p>
        </div>
        <button @click="emit('close')" class="p-2 hover:bg-gray-100 rounded-full transition text-gray-400 hover:text-gray-600">
          <X class="w-6 h-6" />
        </button>
      </div>

      <div class="flex flex-1 overflow-hidden">
        <div v-if="step === 1" class="flex-1 overflow-y-auto p-6 bg-gray-50">
          <div v-if="isLoadingDetail" class="text-center py-10">
            <Loader2 class="w-8 h-8 animate-spin mx-auto text-primary" />
          </div>
          <div v-else>
            <div v-if="nearestClass" class="mb-8">
              <div class="flex items-center gap-2 mb-3">
                <Zap class="w-4 h-4 text-yellow-500 fill-yellow-500" /><span class="text-sm font-bold text-gray-700">Sớm nhất</span>
              </div>
              <div @click="selectClass(nearestClass)" class="group bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-xl p-5 cursor-pointer flex items-center gap-5 relative overflow-hidden hover:shadow-md transition">
                <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500"></div>
                <div class="flex flex-col items-center justify-center w-16 h-16 bg-white rounded-lg shadow-sm text-blue-700 shrink-0">
                  <span class="text-[10px] font-bold uppercase">{{ getShortDayName(nearestClass?.startDate) }}</span>
                  <span class="text-2xl font-extrabold">{{ nearestClass?.startDate ? new Date(nearestClass.startDate).getDate() : "" }}</span>
                </div>
                <div class="flex-1">
                  <h4 class="font-bold text-lg text-gray-900 group-hover:text-primary transition">{{ nearestClass?.title }}</h4>
                  <div class="text-sm text-gray-600 mt-1 flex flex-wrap gap-x-4 gap-y-2 items-center">
                    <span class="flex items-center gap-1"><Calendar class="w-4 h-4 text-gray-400" />{{ formatDate(nearestClass?.startDate) }}</span>
                    <span class="flex items-center gap-1 font-medium text-gray-800"><Clock class="w-4 h-4 text-primary" />{{ nearestClass?.scheduleTime || "Đang cập nhật" }}</span>
                    <span v-if="(nearestClass?.remainingSlots ?? (nearestClass as any)?.remaining_slots ?? 0) > 0" class="text-green-600 font-medium bg-green-50 px-2 py-0.5 rounded text-xs border border-green-200">Available</span>
                    <span v-else class="text-orange-600 font-bold bg-orange-50 px-2 py-0.5 rounded text-xs border border-orange-200 flex items-center gap-1">Đã đầy (Waitlist)</span>
                  </div>
                </div>
                <div class="shrink-0 text-right">
                  <div class="text-lg font-bold text-primary">{{ formatPrice(nearestClass?.price || 0) }}</div>
                  <button class="text-xs font-bold text-blue-600 bg-white border border-blue-200 px-3 py-1.5 rounded mt-1 shadow-sm group-hover:bg-blue-600 group-hover:text-white transition">Chọn ngay</button>
                </div>
              </div>
            </div>

            <div v-for="(classes, month) in groupedClasses" :key="month" class="mb-6">
              <div class="text-xs font-bold text-gray-500 uppercase mb-3 bg-gray-200 px-2 py-1 rounded w-fit">{{ month }}</div>
              <div class="grid gap-3">
                <div v-for="cls in classes" :key="cls.id" @click="selectClass(cls)" class="bg-white border rounded-xl p-4 cursor-pointer hover:border-primary flex items-center gap-4 group transition" :class="{ 'opacity-80 bg-orange-50/20': (cls.remainingSlots ?? cls.remaining_slots ?? 0) <= 0 }">
                  <div class="w-12 h-12 bg-gray-100 rounded-lg flex flex-col items-center justify-center text-gray-500">
                    <span class="text-[10px] font-bold uppercase">{{ getShortDayName(cls.startDate) }}</span>
                    <span class="text-lg font-bold">{{ new Date(cls.startDate).getDate() }}</span>
                  </div>
                  <div class="flex-1">
                    <h4 class="font-bold text-sm text-gray-900 group-hover:text-primary">{{ cls.title }}</h4>
                    <div class="flex items-center gap-3 mt-1 text-xs text-gray-500">
                      <span class="flex items-center gap-1"><Clock class="w-3 h-3 text-gray-400" />{{ cls.scheduleTime || "Đang cập nhật" }}</span>
                      <span v-if="(cls.remainingSlots ?? cls.remaining_slots ?? 0) > 0" class="text-green-600 font-medium bg-green-50 px-2 rounded">• Còn chỗ</span>
                      <span v-else class="text-orange-600 font-bold bg-orange-100 px-2 py-0.5 rounded text-[10px] border border-orange-200">FULL (Waitlist)</span>
                    </div>
                  </div>
                  <div class="font-bold text-primary text-sm">{{ formatPrice(cls.price) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else-if="step === 2" class="flex-1 overflow-y-auto p-6 bg-white animate-in slide-in-from-right-10 duration-300">
          <button @click="step = 1" class="text-xs font-bold text-gray-500 hover:text-primary mb-6 flex items-center gap-1">← Chọn lại lịch</button>

          <div class="max-w-xl mx-auto">
            <div class="bg-blue-50 border border-blue-100 rounded-xl p-4 mb-6 flex items-center gap-4 relative overflow-hidden">
              <div v-if="isSelectedClassFull" class="absolute top-0 right-0 bg-orange-500 text-white text-xs font-bold px-3 py-1 rounded-bl-lg">Waitlist</div>
              <div class="w-10 h-10 bg-white rounded-lg flex items-center justify-center text-blue-600 shadow-sm shrink-0">
                <CheckCircle2 class="w-5 h-5" />
              </div>
              <div>
                <p class="text-xs text-blue-600 uppercase font-bold">{{ isSelectedClassFull ? "Xác nhận Đăng ký chờ" : "Xác nhận đăng ký" }}</p>
                <h4 class="font-bold text-gray-900 text-sm">{{ packageDetail?.availableClasses.find((c) => c.id === selectedClassId)?.title }}</h4>
                <p class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                  <Clock class="w-3 h-3" /> {{ packageDetail?.availableClasses.find((c) => c.id === selectedClassId)?.scheduleTime }} • {{ formatDate(packageDetail?.availableClasses.find((c) => c.id === selectedClassId)?.startDate) }}
                </p>
              </div>
            </div>

            <div v-if="!isSelectedClassFull" class="mb-8">
              <label class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"><Gift class="w-4 h-4 text-purple-600" /> Mã giới thiệu</label>
              <div class="flex gap-2">
                <input v-model="referralInput" :disabled="store.referralDiscount > 0" type="text" placeholder="Nhập mã giới thiệu" class="flex-1 px-4 py-3 border border-gray-300 rounded-xl text-sm focus:ring-2 focus:ring-primary/20 outline-none" />
                <button v-if="!store.referralDiscount" @click="applyReferral" :disabled="!referralInput" class="bg-gray-100 text-gray-700 hover:bg-gray-200 px-5 py-2 rounded-xl text-xs font-bold transition">Áp dụng</button>
                <button v-else @click="store.resetPromo" class="text-red-500 text-xs font-bold px-3">Xóa</button>
              </div>
              <div v-if="store.referralDiscount > 0" class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1">
                <CheckCircle2 class="w-3 h-3" /> Mã hợp lệ: -{{ formatPrice(store.referralDiscount) }}
              </div>
              <div v-if="store.promoError" class="mt-2 text-red-500 text-xs flex items-center gap-1">
                <AlertTriangle class="w-3 h-3" /> {{ store.promoError }}
              </div>
            </div>

            <div v-if="store.error" class="mb-6 p-4 bg-red-50 border border-red-200 rounded-xl flex items-start gap-3">
              <AlertTriangle class="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
              <div class="text-sm text-red-700">
                <p class="font-bold mb-1">{{ isSelectedClassFull ? "Không thể đăng ký Waitlist:" : "Không thể thanh toán:" }}</p>
                <p>{{ store.error }}</p>
              </div>
            </div>

            <div class="border-t border-gray-200 pt-6">
              <div class="flex justify-between items-center mb-6">
                <span class="text-xl font-bold text-gray-900">{{ isSelectedClassFull ? "Phí giữ chỗ" : "Thanh toán" }}</span>
                <span class="text-3xl font-extrabold" :class="isSelectedClassFull ? 'text-orange-500' : 'text-primary'">
                  {{ isSelectedClassFull ? "Thanh toán sau" : formatPrice(finalAmount) }}
                </span>
              </div>

              <button v-if="isSelectedClassFull" @click="handleWaitlist" :disabled="isWaitlisting" class="w-full bg-orange-500 hover:bg-orange-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-orange-500/30 flex items-center justify-center gap-2 transition disabled:opacity-70">
                <Loader2 v-if="isWaitlisting" class="w-5 h-5 animate-spin" />
                <span v-else>Tham gia Danh sách chờ</span>
              </button>

              <button v-else @click="handlePayment" :disabled="store.isLoading" class="w-full bg-primary hover:bg-primary-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-primary/30 flex items-center justify-center gap-2 transition disabled:opacity-70">
                <Loader2 v-if="store.isLoading" class="w-5 h-5 animate-spin" />
                <span v-else>Thanh toán qua VNPAY</span>
              </button>

              <p v-if="isSelectedClassFull" class="text-xs text-center text-gray-400 mt-4">
                *Bạn không cần thanh toán bây giờ. Chúng tôi sẽ thông báo qua Email khi có người hủy chỗ để bạn thanh toán.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>