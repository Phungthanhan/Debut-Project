<script setup lang="ts">
import { ref, onMounted, computed, watch } from "vue";
import { useEnrollmentStore } from "../store";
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
} from "lucide-vue-next";
import type { Package, PackageDetail } from "../models";
import { EnrollmentAPI } from "../services/api";

// 🔥 THÊM IMPORT ĐỂ GỌI API WAITLIST
import { useAuthStore } from "@/modules/auth/stores/auth.store"; // (Đường dẫn auth store)
import request from "@/shared/services/request";
import { ElMessage, ElMessageBox } from "element-plus";

const props = defineProps<{
  isOpen: boolean;
  pkg: Package | null;
}>();

const emit = defineEmits(["close"]);
const store = useEnrollmentStore();
const authStore = useAuthStore(); // 🔥 Khởi tạo Auth Store

// State
const voucherInput = ref("");
const referralInput = ref("");
const step = ref(1);
const selectedClassId = ref<number | null>(null);
const selectedClassPrice = ref(0);
const packageDetail = ref<PackageDetail | null>(null);
const isLoadingDetail = ref(false);
const selectedVoucherCode = ref("");
const myVouchers = ref<any[]>([]);

const isWaitlisting = ref(false); // 🔥 State loading cho nút Waitlist

// Formatters
const formatPrice = (val: number) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(
    val,
  );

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
  return (
    [...packageDetail.value.availableClasses]
      // 🔥 SỬA: Bỏ điều kiện remainingSlots > 0 để hiển thị cả lớp Full
      .filter((c) => c.status === "OPEN" || c.status === "CONFIRMED")
      .sort(
        (a, b) =>
          new Date(a.startDate).getTime() - new Date(b.startDate).getTime(),
      )
  );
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

// 🔥 THÊM: Kiểm tra xem lớp ĐANG CHỌN có bị Full không
const isSelectedClassFull = computed(() => {
  const cls = packageDetail.value?.availableClasses.find(
    (c) => c.id === selectedClassId.value,
  );
  const slots = cls?.remainingSlots ?? (cls as any)?.remaining_slots ?? 0;
  return slots <= 0;
});

// Init
onMounted(async () => {
  store.resetPromo();
  store.error = null; // Reset lỗi cũ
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
});

const loadVouchers = async (amount: number) => {
  try {
    const res = await EnrollmentAPI.getAvailableVouchers(amount);
    myVouchers.value = res.data?.result || (res as any).result || [];
  } catch (e) {
    console.error(e);
  }
};

// Actions
const selectClass = (clazz: any) => {
  selectedClassId.value = clazz.id;
  selectedClassPrice.value = clazz.price;
  step.value = 2;
  store.error = null; // Xóa lỗi khi chọn lại
  loadVouchers(clazz.price);
};

const handleVoucherSelect = async () => {
  if (!selectedVoucherCode.value) {
    store.resetPromo();
    return;
  }
  if (!selectedClassId.value) return;
  await store.checkVoucher(selectedVoucherCode.value, selectedClassId.value);
};

const applyReferral = async () => {
  if (!referralInput.value) return;
  if (!selectedClassId.value) return;
  const resultType = await store.checkReferral(
    referralInput.value,
    selectedClassId.value,
  );

  if (resultType === "IS_VOUCHER") {
    selectedVoucherCode.value = store.voucherCode;
    referralInput.value = "";
  }
};

const handlePayment = async () => {
  if (!selectedClassId.value) return;
  try {
    const paymentUrl = await store.registerClass(selectedClassId.value);
    console.log("Redirecting to VNPAY:", paymentUrl);
    if (paymentUrl) {
      window.location.href = paymentUrl;
    }
  } catch (e: any) {
    console.error("Booking Error at Component:", e);
  }
};

// 🔥 SỬA: Xử lý Đăng ký Waitlist có thêm bước Xác nhận (Confirm)
const handleWaitlist = async () => {
  if (!authStore.isAuthenticated) {
    return ElMessage.warning("Vui lòng đăng nhập để tham gia danh sách chờ!");
  }

  // Lấy ID tài khoản (User ID) truyền xuống cho Backend tự xử
  const studentId = authStore.user?.id;

  if (!studentId) {
    return ElMessage.error("Vui lòng đăng nhập lại!");
  }

  try {
    // 🔥 HIỆN POPUP XÁC NHẬN TRƯỚC
    await ElMessageBox.confirm(
      "Lớp học này hiện đã đầy chỗ. Bạn có chắc chắn muốn tham gia Danh sách chờ không? Hệ thống sẽ ưu tiên thông báo cho bạn ngay khi có học viên khác hủy chỗ.",
      "Xác nhận tham gia Waitlist",
      {
        confirmButtonText: "Đồng ý tham gia",
        cancelButtonText: "Hủy bỏ",
        type: "warning",
        center: true, // Căn giữa cho đẹp
      }
    );

    // 👇 NẾU BẤM "ĐỒNG Ý" THÌ MỚI CHẠY XUỐNG ĐÂY ĐỂ GỌI API
    isWaitlisting.value = true;
    store.error = null;
    
    await request.post(`/api/classes/${selectedClassId.value}/waitlist`, {
      studentId: studentId,
    });
    
    ElMessage.success("🎉 Bạn đã tham gia Danh sách chờ thành công! Chúng tôi sẽ liên hệ khi có chỗ.");
    emit("close"); // Đóng Popup khi đăng ký xong

  } catch (error: any) {
    // Nếu error là 'cancel' tức là người dùng bấm nút "Hủy bỏ" -> Không làm gì cả
    if (error !== 'cancel') {
      store.error = error.response?.data?.message || "Có lỗi xảy ra, có thể bạn đã nằm trong danh sách chờ rồi.";
    }
  } finally {
    isWaitlisting.value = false;
  }
};
</script>

<template>
  <div
    v-if="isOpen"
    class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in duration-200"
  >
    <div
      class="bg-white w-full max-w-4xl h-[85vh] rounded-2xl shadow-2xl flex flex-col overflow-hidden"
    >
      <div
        class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white sticky top-0 z-10"
      >
        <div>
          <h2 class="text-xl font-bold text-gray-900">{{ pkg?.name }}</h2>
          <p class="text-xs text-gray-500 mt-1 uppercase tracking-wide">
            Đặt chỗ & Thanh toán
          </p>
        </div>
        <button
          @click="emit('close')"
          class="p-2 hover:bg-gray-100 rounded-full transition text-gray-400 hover:text-gray-600"
        >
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
                <Zap class="w-4 h-4 text-yellow-500 fill-yellow-500" /><span
                  class="text-sm font-bold text-gray-700"
                  >Sớm nhất</span
                >
              </div>
              <div
                @click="selectClass(nearestClass)"
                class="group bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-xl p-5 cursor-pointer flex items-center gap-5 relative overflow-hidden hover:shadow-md transition"
              >
                <div
                  class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500"
                ></div>
                <div
                  class="flex flex-col items-center justify-center w-16 h-16 bg-white rounded-lg shadow-sm text-blue-700 shrink-0"
                >
                  <span class="text-[10px] font-bold uppercase">{{
                    getShortDayName(nearestClass?.startDate)
                  }}</span>
                  <span class="text-2xl font-extrabold">{{
                    nearestClass?.startDate
                      ? new Date(nearestClass.startDate).getDate()
                      : ""
                  }}</span>
                </div>
                <div class="flex-1">
                  <h4
                    class="font-bold text-lg text-gray-900 group-hover:text-primary transition"
                  >
                    {{ nearestClass?.title }}
                  </h4>
                  <div
                    class="text-sm text-gray-600 mt-1 flex flex-wrap gap-x-4 gap-y-2 items-center"
                  >
                    <span class="flex items-center gap-1">
                      <Calendar class="w-4 h-4 text-gray-400" />
                      {{ formatDate(nearestClass?.startDate) }}
                    </span>
                    <span
                      class="flex items-center gap-1 font-medium text-gray-800"
                    >
                      <Clock class="w-4 h-4 text-primary" />
                      {{ nearestClass?.scheduleTime || "Đang cập nhật" }}
                    </span>

                    <span
                      v-if="
                        (nearestClass?.remainingSlots ??
                          (nearestClass as any)?.remaining_slots ??
                          0) > 0
                      "
                      class="text-green-600 font-medium bg-green-50 px-2 py-0.5 rounded text-xs border border-green-200"
                    >
                      Available
                    </span>
                    <span
                      v-else
                      class="text-orange-600 font-bold bg-orange-50 px-2 py-0.5 rounded text-xs border border-orange-200 flex items-center gap-1"
                    >
                      <el-icon><Warning /></el-icon> Đã đầy (Waitlist)
                    </span>
                  </div>
                </div>
                <div class="shrink-0 text-right">
                  <div class="text-lg font-bold text-primary">
                    {{ formatPrice(nearestClass?.price || 0) }}
                  </div>
                  <button
                    class="text-xs font-bold text-blue-600 bg-white border border-blue-200 px-3 py-1.5 rounded mt-1 shadow-sm group-hover:bg-blue-600 group-hover:text-white transition"
                  >
                    Chọn ngay
                  </button>
                </div>
              </div>
            </div>

            <div
              v-for="(classes, month) in groupedClasses"
              :key="month"
              class="mb-6"
            >
              <div
                class="text-xs font-bold text-gray-500 uppercase mb-3 bg-gray-200 px-2 py-1 rounded w-fit"
              >
                {{ month }}
              </div>
              <div class="grid gap-3">
                <div
                  v-for="cls in classes"
                  :key="cls.id"
                  @click="selectClass(cls)"
                  class="bg-white border rounded-xl p-4 cursor-pointer hover:border-primary flex items-center gap-4 group transition"
                  :class="{
                    'opacity-80 bg-orange-50/20':
                      (cls.remainingSlots ?? cls.remaining_slots ?? 0) <= 0,
                  }"
                >
                  <div
                    class="w-12 h-12 bg-gray-100 rounded-lg flex flex-col items-center justify-center text-gray-500"
                  >
                    <span class="text-[10px] font-bold uppercase">{{
                      getShortDayName(cls.startDate)
                    }}</span>
                    <span class="text-lg font-bold">{{
                      new Date(cls.startDate).getDate()
                    }}</span>
                  </div>
                  <div class="flex-1">
                    <h4
                      class="font-bold text-sm text-gray-900 group-hover:text-primary"
                    >
                      {{ cls.title }}
                    </h4>
                    <div
                      class="flex items-center gap-3 mt-1 text-xs text-gray-500"
                    >
                      <span class="flex items-center gap-1">
                        <Clock class="w-3 h-3 text-gray-400" />
                        {{ cls.scheduleTime || "Đang cập nhật" }}
                      </span>

                      <span
                        v-if="
                          (cls.remainingSlots ?? cls.remaining_slots ?? 0) > 0
                        "
                        class="text-green-600 font-medium bg-green-50 px-2 rounded"
                      >
                        • Còn chỗ
                      </span>
                      <span
                        v-else
                        class="text-orange-600 font-bold bg-orange-100 px-2 py-0.5 rounded text-[10px] border border-orange-200"
                      >
                        FULL (Waitlist)
                      </span>
                    </div>
                  </div>
                  <div class="font-bold text-primary text-sm">
                    {{ formatPrice(cls.price) }}
                  </div>
                </div>
              </div>
            </div>

            <div
              v-if="!nearestClass && Object.keys(groupedClasses).length === 0"
              class="text-center py-20 text-gray-400"
            >
              <Calendar class="w-12 h-12 mx-auto mb-2 opacity-50" />
              Chưa có lịch khai giảng mới.
            </div>
          </div>
        </div>

        <div
          v-else-if="step === 2"
          class="flex-1 overflow-y-auto p-6 bg-white animate-in slide-in-from-right-10 duration-300"
        >
          <button
            @click="step = 1"
            class="text-xs font-bold text-gray-500 hover:text-primary mb-6 flex items-center gap-1"
          >
            ← Chọn lại lịch
          </button>

          <div class="max-w-xl mx-auto">
            <div
              class="bg-blue-50 border border-blue-100 rounded-xl p-4 mb-6 flex items-center gap-4 relative overflow-hidden"
            >
              <div
                v-if="isSelectedClassFull"
                class="absolute top-0 right-0 bg-orange-500 text-white text-xs font-bold px-3 py-1 rounded-bl-lg"
              >
                Waitlist
              </div>
              <div
                class="w-10 h-10 bg-white rounded-lg flex items-center justify-center text-blue-600 shadow-sm shrink-0"
              >
                <CheckCircle2 class="w-5 h-5" />
              </div>
              <div>
                <p class="text-xs text-blue-600 uppercase font-bold">
                  {{
                    isSelectedClassFull
                      ? "Xác nhận Đăng ký chờ"
                      : "Xác nhận đăng ký"
                  }}
                </p>
                <h4 class="font-bold text-gray-900 text-sm">
                  {{
                    packageDetail?.availableClasses.find(
                      (c) => c.id === selectedClassId,
                    )?.title
                  }}
                </h4>
                <p class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                  <Clock class="w-3 h-3" />
                  {{
                    packageDetail?.availableClasses.find(
                      (c) => c.id === selectedClassId,
                    )?.scheduleTime
                  }}
                  •
                  {{
                    formatDate(
                      packageDetail?.availableClasses.find(
                        (c) => c.id === selectedClassId,
                      )?.startDate,
                    )
                  }}
                </p>
              </div>
            </div>

            <div v-if="!isSelectedClassFull" class="mb-6">
              <label
                class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"
                ><Ticket class="w-4 h-4 text-primary" /> Mã giảm giá</label
              >
              <div class="relative">
                <select
                  v-model="selectedVoucherCode"
                  @change="handleVoucherSelect"
                  class="w-full pl-3 pr-10 py-3 border border-gray-300 rounded-xl bg-white text-sm focus:ring-2 focus:ring-primary/20 outline-none appearance-none cursor-pointer"
                  :disabled="store.isCheckingPromo"
                >
                  <option value="">-- Chọn mã giảm giá --</option>
                  <option
                    v-for="v in myVouchers"
                    :key="v.code"
                    :value="v.code"
                    :disabled="!v.isEligible"
                    class="py-2"
                  >
                    {{ v.code }} - {{ v.description }}
                    {{
                      !v.isEligible && v.reason
                        ? `(${v.reason})`
                        : !v.isEligible
                          ? "(Không đủ điều kiện)"
                          : ""
                    }}
                  </option>
                </select>
                <div
                  class="absolute right-3 top-3.5 pointer-events-none text-gray-500"
                >
                  <ChevronRight class="w-4 h-4 rotate-90" />
                </div>
              </div>

              <div
                v-if="store.voucherDiscount > 0"
                class="mt-2 text-green-600 text-xs font-bold flex items-center gap-1"
              >
                <CheckCircle2 class="w-3 h-3" /> Đã giảm: -{{
                  formatPrice(store.voucherDiscount)
                }}
              </div>
            </div>

            <div v-if="!isSelectedClassFull" class="mb-8">
              <label
                class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"
                ><Gift class="w-4 h-4 text-purple-600" /> Mã giới thiệu</label
              >
              <div class="flex gap-2">
                <input
                  v-model="referralInput"
                  :disabled="store.referralDiscount > 0"
                  type="text"
                  placeholder="Nhập mã giới thiệu"
                  class="flex-1 px-4 py-3 border border-gray-300 rounded-xl text-sm focus:ring-2 focus:ring-primary/20 outline-none"
                />
                <button
                  v-if="!store.referralDiscount"
                  @click="applyReferral"
                  :disabled="!referralInput"
                  class="bg-gray-100 text-gray-700 hover:bg-gray-200 px-5 py-2 rounded-xl text-xs font-bold transition"
                >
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
              <div
                v-if="store.referralDiscount > 0"
                class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1"
              >
                <CheckCircle2 class="w-3 h-3" /> Mã hợp lệ: -{{
                  formatPrice(store.referralDiscount)
                }}
              </div>
              <div
                v-if="store.promoError"
                class="mt-2 text-red-500 text-xs flex items-center gap-1"
              >
                <AlertTriangle class="w-3 h-3" /> {{ store.promoError }}
              </div>
            </div>

            <div
              v-if="store.error"
              class="mb-6 p-4 bg-red-50 border border-red-200 rounded-xl flex items-start gap-3 animate-in fade-in zoom-in duration-200"
            >
              <AlertTriangle class="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
              <div class="text-sm text-red-700">
                <p class="font-bold mb-1">
                  {{
                    isSelectedClassFull
                      ? "Không thể đăng ký Waitlist:"
                      : "Không thể thanh toán:"
                  }}
                </p>
                <p>{{ store.error }}</p>
              </div>
            </div>

            <div class="border-t border-gray-200 pt-6">
              <div class="flex justify-between items-center mb-6">
                <span class="text-xl font-bold text-gray-900">{{
                  isSelectedClassFull ? "Phí giữ chỗ" : "Thanh toán"
                }}</span>
                <span
                  class="text-3xl font-extrabold"
                  :class="
                    isSelectedClassFull ? 'text-orange-500' : 'text-primary'
                  "
                >
                  {{
                    isSelectedClassFull
                      ? "Thanh toán sau"
                      : formatPrice(finalAmount)
                  }}
                </span>
              </div>

              <button
                v-if="isSelectedClassFull"
                @click="handleWaitlist"
                :disabled="isWaitlisting"
                class="w-full bg-orange-500 hover:bg-orange-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-orange-500/30 flex items-center justify-center gap-2 transition disabled:opacity-70"
              >
                <Loader2 v-if="isWaitlisting" class="w-5 h-5 animate-spin" />
                <span v-else>Tham gia Danh sách chờ</span>
              </button>

              <button
                v-else
                @click="handlePayment"
                :disabled="store.isLoading"
                class="w-full bg-primary hover:bg-primary-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-primary/30 flex items-center justify-center gap-2 transition disabled:opacity-70"
              >
                <Loader2 v-if="store.isLoading" class="w-5 h-5 animate-spin" />
                <span v-else>Thanh toán qua VNPAY</span>
              </button>

              <p
                v-if="isSelectedClassFull"
                class="text-xs text-center text-gray-400 mt-4"
              >
                *Bạn không cần thanh toán bây giờ. Chúng tôi sẽ thông báo qua
                Email khi có người hủy chỗ để bạn thanh toán.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
