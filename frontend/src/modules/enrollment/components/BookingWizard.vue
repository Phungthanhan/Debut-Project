// frontend/src/modules/enrollment/components/BookingWizard.vue
<script setup lang="ts">
import { ref, onMounted, computed, watch } from "vue";
import { useEnrollmentStore } from "../store";
import { TermService } from "@/modules/terms/service/term.service";
import { Check } from "@element-plus/icons-vue";
import {
  X,
  Calendar,
  CheckCircle2,
  AlertTriangle,
  Loader2,
  Ticket,
  Gift,
  Clock,
  Zap,
  ChevronRight,
  ShieldCheck,
  Star,
  Users,
  CreditCard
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
const isCheckingReferral = ref(false);
const showTermDialog = ref(false);
const classTerm = ref<any>(null);

const voucherInput = ref("");
const referralInput = ref("");
const step = ref(1);
const selectedClassId = ref<number | null>(null);
const selectedClassPrice = ref(0);
const packageDetail = ref<PackageDetail | null>(null);
const isLoadingDetail = ref(false);
const selectedVoucherCode = ref("");
const myVouchers = ref<any[]>([]);

const isWaitlisting = ref(false); 
const agreePolicy = ref(false);
const paymentMethod = ref<"VNPAY" | "WALLET">("VNPAY");
const userWalletBalance = ref(0);
const isLoadingWallet = ref(false);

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

// ================= LOGIC GROUPING VÀ TÌM LỚP =================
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

// 🔥 ĐÃ SỬA: Tính toán giá trực tiếp từ store thay vì dùng biến discountAmount bị miss ở store
const finalAmount = computed(() => {
  const totalDiscount = (store.voucherDiscount || 0) + (store.referralDiscount || 0);
  const total = selectedClassPrice.value - totalDiscount;
  return total > 0 ? total : 0;
});

const isSelectedClassFull = computed(() => {
  const cls = packageDetail.value?.availableClasses.find((c) => c.id === selectedClassId.value);
  const slots = cls?.remainingSlots ?? (cls as any)?.remaining_slots ?? 0;
  return slots <= 0;
});

// ================= LOGIC XỬ LÝ EXPERT CARD =================
const expertDisplay = computed(() => {
  if (!packageDetail.value) return null;
  const selectedCls = packageDetail.value.availableClasses?.find(c => c.id === selectedClassId.value);
  
  if (selectedCls && selectedCls.instructorName && selectedCls.instructorName !== 'Đang cập nhật' && selectedCls.instructorName !== 'N/A') {
    return {
      type: 'FIXED',
      name: selectedCls.instructorName,
      avatar: selectedCls.instructorAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      tag: selectedCls.instructorBio || "Giảng viên phụ trách",
      rating: 5.0 
    };
  }
  
  if (packageDetail.value.topMentors && packageDetail.value.topMentors.length > 0) {
    const top1 = packageDetail.value.topMentors[0];
    return {
      type: 'POOL',
      name: "Đội ngũ Mentor Top 1%",
      avatar: top1?.avatarUrl || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      tag: "Ghép lớp bằng Công nghệ AI",
      rating: top1?.ratingAvg || 4.9,
      description: "Hệ thống sẽ phân tích DISC để ghép bạn với Mentor phù hợp nhất."
    };
  }
  return null;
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
        loadVouchers(nearestClass.value.price);
      }
    } finally {
      isLoadingDetail.value = false;
    }
  }
  try {
    const res: any = await TermService.getActiveTerm("CLASS");
    if (res.result) {
      classTerm.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi khi tải điều khoản:", error);
  }
});

const loadVouchers = async (amount: number) => {
  try {
    const res = await EnrollmentAPI.getAvailableVouchers(amount);
    myVouchers.value = res.data?.result || (res as any).result || [];
  } catch (e) {
    console.error(e);
  }
};

const selectClass = (clazz: any) => {
  selectedClassId.value = clazz.id;
  selectedClassPrice.value = clazz.price;
  step.value = 2;
  store.error = null; 
  loadVouchers(clazz.price);
};

const handleVoucherSelect = async () => {
  if (!selectedVoucherCode.value) {
    store.resetPromo();
    return;
  }
  if (!selectedClassId.value) return;
  
  try {
    store.isCheckingPromo = true;
    await store.checkVoucher(selectedVoucherCode.value, selectedClassId.value);
    ElMessage.success("Áp dụng mã giảm giá thành công!");
  } catch (e: any) {
    const errorMsg = e.response?.data?.message || store.promoError || "Mã giảm giá không hợp lệ.";
    ElMessage.error(errorMsg);
    selectedVoucherCode.value = "";
  } finally {
    store.isCheckingPromo = false;
  }
};

const applyReferral = async () => {
  if (!referralInput.value) return;
  if (!selectedClassId.value) return;

  isCheckingReferral.value = true;
  try {
    const resultType = await store.checkReferral(referralInput.value, selectedClassId.value);
    
    if (resultType === "IS_VOUCHER") {
      selectedVoucherCode.value = store.voucherCode;
      referralInput.value = "";
      ElMessage.success("Mã này là Voucher ưu đãi, đã tự động chuyển sang ô Mã giảm giá!");
    } else {
      ElMessage.success("Kiểm tra mã giới thiệu thành công!");
    }
  } catch (e: any) {
    const errorMsg = e.response?.data?.message || store.promoError || "Mã giới thiệu không hợp lệ.";
    ElMessage.error(errorMsg);
  } finally {
    isCheckingReferral.value = false;
  }
};

const clearPromo = () => {
  store.resetPromo();
  referralInput.value = "";
  selectedVoucherCode.value = "";
};

const handlePayment = async () => {
  if (!selectedClassId.value) return;
  
  if (paymentMethod.value === "WALLET") {
    try {
      await ElMessageBox.confirm(
        `Hệ thống sẽ trừ ${formatPrice(finalAmount.value)} từ ví của bạn. Bạn có chắc chắn muốn thanh toán bằng ví không?`,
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
      return; 
    }
  }

  try {
    store.isLoading = true;
    
    if (classTerm.value) {
      await TermService.acceptTerm(classTerm.value.id);
    }

    const paymentUrl = await store.registerClass(selectedClassId.value, paymentMethod.value);
    
    if (paymentMethod.value === "WALLET" || finalAmount.value === 0) {
      ElMessage.success("Đăng ký thành công! Chào mừng bạn đến với lớp học.");
      emit("close");
      setTimeout(() => window.location.href = "/enrollment/my-learning", 1000);
    } else if (paymentUrl) {
      window.location.href = paymentUrl;
    }
  } catch (e: any) {
    const errorMsg = e.response?.data?.message || store.error || "Có lỗi xảy ra. Vui lòng kiểm tra lại!";
    ElMessage.error(errorMsg);
  } finally {
    store.isLoading = false;
  }
};

const handleWaitlist = async () => {
  if (!authStore.isAuthenticated) {
    return ElMessage.warning("Vui lòng đăng nhập để tham gia danh sách chờ!");
  }

  try {
    await ElMessageBox.confirm(
      "Lớp học này đã đầy. Bạn có muốn tham gia Danh sách chờ để nhận thông báo ngay khi có chỗ trống không?",
      "Xác nhận tham gia",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "info", center: true }
    );
    isWaitlisting.value = true;

    if (classTerm.value) {
      await TermService.acceptTerm(classTerm.value.id);
    }
    await request.post(`/api/enrollment/classes/${selectedClassId.value}/waitlist`);
    
    ElMessage.success("Bạn đã vào danh sách chờ thành công!");
    emit("close");

  } catch (error: any) {
    if (error !== 'cancel') {
       const msg = error.response?.data?.message || "Có lỗi xảy ra, vui lòng thử lại.";
       ElMessage.error(msg);
    }
  } finally {
    isWaitlisting.value = false;
  }
};

const fetchWalletBalance = async () => {
  if (!authStore.isAuthenticated) return;
  try {
    isLoadingWallet.value = true;
    const res = await EnrollmentAPI.getWalletBalance();
    userWalletBalance.value = res.data?.result?.availableCredit || (res as any).result?.availableCredit || 0;
  } catch (e) {
    console.error("Không thể lấy số dư ví", e);
  } finally {
    isLoadingWallet.value = false;
  }
};

watch([step, selectedClassId], () => {
  if (step.value === 2 && selectedClassId.value) {
    fetchWalletBalance();
  }
});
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
            
            <div v-if="expertDisplay" class="mb-6 p-4 bg-gradient-to-r from-blue-50 to-indigo-50 rounded-2xl border border-blue-100 flex gap-4 items-center shadow-sm">
              <div class="relative shrink-0">
                <el-avatar :size="56" :src="expertDisplay.avatar" class="border-2 border-white shadow-md" />
                <div v-if="expertDisplay.type === 'POOL'" class="absolute -bottom-2 -right-2 bg-white rounded-full p-0.5 shadow-sm">
                   <el-icon class="text-blue-600 bg-blue-100 rounded-full p-1"><Users class="w-3 h-3" /></el-icon>
                </div>
              </div>
              <div>
                <div class="flex items-center gap-2">
                  <span class="font-extrabold text-gray-900 text-base md:text-lg">{{ expertDisplay.name }}</span>
                  <span class="text-xs font-bold text-amber-600 bg-amber-50 px-2 py-0.5 rounded flex items-center gap-1 border border-amber-200">
                    <Star class="w-3 h-3 fill-current" /> {{ expertDisplay.rating }}
                  </span>
                </div>
                <div class="text-sm font-semibold text-blue-600 mt-0.5">{{ expertDisplay.tag }}</div>
                <div v-if="expertDisplay.description" class="text-xs text-gray-500 mt-1 leading-relaxed">
                  {{ expertDisplay.description }}
                </div>
              </div>
            </div>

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
                    <span class="flex items-center gap-1"><Calendar class="w-4 h-4 text-gray-400" /> {{ formatDate(nearestClass?.startDate) }}</span>
                    <span class="flex items-center gap-1 font-medium text-gray-800"><Clock class="w-4 h-4 text-primary" /> {{ nearestClass?.scheduleTime || "Đang cập nhật" }}</span>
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

            <div v-if="!nearestClass && Object.keys(groupedClasses).length === 0" class="text-center py-20 text-gray-400">
              <Calendar class="w-12 h-12 mx-auto mb-2 opacity-50" /> Chưa có lịch khai giảng mới.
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

            <div v-if="!isSelectedClassFull" class="mb-6">
              <label class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"><Ticket class="w-4 h-4 text-primary" /> Mã giảm giá</label>
              <div class="relative">
                <select v-model="selectedVoucherCode" @change="handleVoucherSelect" class="w-full pl-3 pr-10 py-3 border border-gray-300 rounded-xl bg-white text-sm focus:ring-2 focus:ring-primary/20 outline-none appearance-none cursor-pointer" :disabled="store.isCheckingPromo">
                  <option value="">-- Chọn mã giảm giá --</option>
                  <option v-for="v in myVouchers" :key="v.code" :value="v.code" :disabled="!v.isEligible" class="py-2">
                    {{ v.code }} - {{ v.description }} {{ !v.isEligible && v.reason ? `(${v.reason})` : !v.isEligible ? "(Không đủ điều kiện)" : "" }}
                  </option>
                </select>
                <div class="absolute right-3 top-3.5 pointer-events-none text-gray-500"><ChevronRight class="w-4 h-4 rotate-90" /></div>
              </div>
              <div v-if="store.voucherDiscount > 0" class="mt-2 text-green-600 text-xs font-bold flex items-center gap-1">
                <CheckCircle2 class="w-3 h-3" /> Đã giảm: -{{ formatPrice(store.voucherDiscount) }}
              </div>
            </div>

            <div v-if="!isSelectedClassFull" class="mb-8">
              <label class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2">
                <Gift class="w-4 h-4 text-purple-600" /> Mã giới thiệu
              </label>
              
              <div class="flex gap-2">
                <input 
                  v-model="referralInput" 
                  :disabled="!!store.referralCode" 
                  type="text" 
                  placeholder="Nhập mã CTV / Người giới thiệu" 
                  class="flex-1 px-4 py-3 border border-gray-300 rounded-xl text-sm focus:ring-2 focus:ring-primary/20 outline-none disabled:bg-gray-100 disabled:text-gray-500" 
                />
                
                <button 
                  v-if="!store.referralCode" 
                  @click="applyReferral" 
                  :disabled="!referralInput || isCheckingReferral" 
                  class="bg-gray-100 text-gray-700 hover:bg-gray-200 px-5 py-2 rounded-xl text-xs font-bold transition flex items-center justify-center min-w-[90px] disabled:opacity-50"
                >
                  <Loader2 v-if="isCheckingReferral" class="w-4 h-4 animate-spin" />
                  <span v-else>Áp dụng</span>
                </button>
                
                <button 
                  v-else 
                  @click="clearPromo" 
                  class="text-red-500 text-xs font-bold px-4 hover:bg-red-50 rounded-xl transition"
                >
                  Xóa
                </button>
              </div>

              <div v-if="store.referralCode" class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1 animate-in fade-in slide-in-from-top-1">
                <CheckCircle2 class="w-4 h-4" /> Đã ghi nhận mã giới thiệu: {{ store.referralCode }}
              </div>
              
              <div v-if="store.promoError" class="mt-2 text-red-500 text-xs flex items-center gap-1">
                <AlertTriangle class="w-3 h-3" /> {{ store.promoError }}
              </div>
            </div>

            <div class="border-t border-gray-200 pt-6">
              
              <div class="flex items-start gap-3 p-4 bg-emerald-50 rounded-xl border border-emerald-100 mb-5">
                <ShieldCheck class="w-6 h-6 text-emerald-600 shrink-0" />
                <div>
                  <div class="text-sm font-extrabold text-emerald-800">Bảo vệ quyền lợi Học viên</div>
                  <div class="text-xs text-emerald-700 mt-1 leading-relaxed">
                    Hệ thống thanh toán bảo mật 100% qua VNPay. GoalIn cam kết hoàn lại học phí nếu lớp không được tổ chức theo đúng quy định.
                  </div>
                </div>
              </div>

              <div v-if="!isSelectedClassFull && finalAmount > 0" class="mb-8 p-6 bg-slate-50 rounded-[2rem] border border-slate-100">
                <label class="block text-sm font-black text-slate-800 uppercase tracking-widest mb-4 flex items-center gap-2">
                  <ShieldCheck class="w-4 h-4 text-blue-600" /> Chọn phương thức thanh toán
                </label>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                  <div 
                    @click="paymentMethod = 'WALLET'"
                    class="p-4 rounded-2xl border-2 cursor-pointer transition-all flex items-center gap-3 relative overflow-hidden"
                    :class="paymentMethod === 'WALLET' ? 'border-blue-600 bg-white shadow-md' : 'border-transparent bg-white/50 hover:border-slate-200'"
                  >
                    <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center text-blue-600">
                      <Zap class="w-5 h-5 fill-current" />
                    </div>
                    <div class="flex-1">
                      <div class="text-sm font-bold text-slate-900">Ví GoalIn Elite</div>
                      <div class="text-[11px] font-medium text-slate-500 flex items-center gap-1">
                        Số dư: <span class="text-blue-600 font-bold">{{ formatPrice(userWalletBalance) }}</span>
                      </div>
                    </div>
                    <div v-if="paymentMethod === 'WALLET'" class="text-blue-600"><CheckCircle2 class="w-5 h-5" /></div>
                    
                    <div v-if="userWalletBalance < finalAmount" class="absolute inset-0 bg-white/60 backdrop-blur-[1px] flex items-center justify-center cursor-not-allowed group">
                      <span class="text-[10px] font-bold text-slate-400 bg-slate-100 px-2 py-1 rounded-full border border-slate-200">Không đủ số dư</span>
                    </div>
                  </div>

                  <div 
                    @click="paymentMethod = 'VNPAY'"
                    class="p-4 rounded-2xl border-2 cursor-pointer transition-all flex items-center gap-3"
                    :class="paymentMethod === 'VNPAY' ? 'border-blue-600 bg-white shadow-md' : 'border-transparent bg-white/50 hover:border-slate-200'"
                  >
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

              <label class="flex items-start gap-3 mb-6 cursor-pointer group hover:bg-gray-50 p-2 rounded-lg transition-colors -ml-2">
                <input type="checkbox" v-model="agreePolicy" class="mt-0.5 w-4 h-4 rounded border-gray-300 text-blue-600 focus:ring-blue-500 transition-all">
                <span class="text-xs text-gray-600 leading-relaxed font-medium">
                  Tôi đã đọc và hoàn toàn đồng ý với 
                  <a href="#" class="text-blue-600 font-bold hover:underline" @click.prevent="showTermDialog = true">Điều khoản dịch vụ</a> và 
                  <a href="#" class="text-blue-600 font-bold hover:underline" @click.prevent>Quy định hoàn tiền</a> của GoalIn.
                </span>
              </label>

              <div class="flex justify-between items-center mb-6">
                <div class="flex flex-col">
                  <span class="text-xl font-bold text-gray-900">{{ isSelectedClassFull ? "Phí giữ chỗ" : "Thanh toán" }}</span>
                  <span v-if="(store.voucherDiscount || 0) + (store.referralDiscount || 0) > 0" class="text-xs text-green-600 font-bold mt-1">
                    (Đã giảm: {{ formatPrice((store.voucherDiscount || 0) + (store.referralDiscount || 0)) }})
                  </span>
                </div>
                <span class="text-3xl font-extrabold" :class="isSelectedClassFull ? 'text-orange-500' : 'text-primary'">
                  {{ isSelectedClassFull ? "Thanh toán sau" : formatPrice(finalAmount) }}
                </span>
              </div>

              <button v-if="isSelectedClassFull" @click="handleWaitlist" :disabled="isWaitlisting || !agreePolicy" class="w-full bg-orange-500 hover:bg-orange-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-orange-500/30 flex items-center justify-center gap-2 transition disabled:opacity-50 disabled:cursor-not-allowed">
                <Loader2 v-if="isWaitlisting" class="w-5 h-5 animate-spin" />
                <span v-else>Tham gia Danh sách chờ</span>
              </button>

              <button v-else @click="handlePayment" :disabled="store.isLoading || !agreePolicy" class="w-full bg-primary hover:bg-primary-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-primary/30 flex items-center justify-center gap-2 transition disabled:opacity-50 disabled:cursor-not-allowed">
                <Loader2 v-if="store.isLoading" class="w-5 h-5 animate-spin" />
                <span v-else>Thanh toán</span>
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
  
  <el-dialog
      v-model="showTermDialog"
      title="📜 Điều khoản tham gia Lớp học Public"
      width="700px"
      class="premium-dialog"
      destroy-on-close
    >
      <div class="px-2" v-if="classTerm">
        <h3 class="text-xl font-bold text-gray-900 mb-4">{{ classTerm.title }}</h3>
        
        <div 
          class="bg-gray-50 border border-gray-200 rounded-xl p-4 max-h-[50vh] overflow-y-auto prose prose-sm max-w-none custom-scrollbar"
          v-html="classTerm.content"
        ></div>
      </div>
      <div class="px-2" v-else>
        <p class="text-gray-500 italic">Hệ thống chưa thiết lập điều khoản cho loại lớp này.</p>
      </div>
      
      <template #footer>
        <div class="flex justify-end pt-4 border-t border-gray-100">
          <el-button class="!rounded-xl" @click="showTermDialog = false">Đóng</el-button>
        </div>
      </template>
    </el-dialog>
</template>