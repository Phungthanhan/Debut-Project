<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Loading,
  CircleCheckFilled as CheckCircle2,
  Warning as AlertTriangle,
  Ticket,
  Present as Gift,
  Clock,
  ArrowRight as ChevronRight,
  Select as ShieldCheck,
  Lock,
  Wallet,
  CreditCard,
  Right,
} from "@element-plus/icons-vue";
import DiscClientService from "../services/disc.service";
import { referralService } from "@/modules/referral/services/referral.api";
import { EnrollmentAPI } from "@/modules/enrollment/services/api"; 

const route = useRoute();
const router = useRouter();
const discAttemptId = Number(route.params.id);

// --- STATE ---
const loading = ref(false);
const processing = ref(false);

const agreePolicy = ref(false); // 🔥 STATE MỚI: Checkbox đồng ý điều khoản

// --- VOUCHER STATE ---
const applyingVoucher = ref(false);
const selectedVoucherCode = ref(""); // Dùng cho Dropdown
const myVouchers = ref<any[]>([]); // Danh sách Voucher lấy từ API
const appliedVoucher = ref<string | null>(null);

// --- REFERRAL STATE ---
const applyingReferral = ref(false);
const referralCode = ref("");
const appliedReferral = ref<string | null>(null);

// --- PAYMENT STATE ---
const paymentMethod = ref<"VNPAY" | "WALLET">("VNPAY");
const walletBalance = ref(0);

// --- THÔNG TIN GIÁ ---
const priceInfo = ref({
  originalPrice: 0,
  voucherDiscount: 0,
  referralDiscount: 0,
  testTitle: "Đang tải thông tin...",
});

// Tính toán giá cuối cùng
const finalPrice = computed(() => {
  return Math.max(
    0,
    priceInfo.value.originalPrice -
      priceInfo.value.voucherDiscount -
      priceInfo.value.referralDiscount,
  );
});

// Check xem ví có đủ tiền không
const isWalletNotEnough = computed(() => {
  return (
    paymentMethod.value === "WALLET" && walletBalance.value < finalPrice.value
  );
});

// Format tiền tệ
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
};

// --- LIFECYCLE ---
onMounted(async () => {
  if (!discAttemptId || isNaN(discAttemptId)) {
    ElMessage.error("ID bài thi không hợp lệ");
    return;
  }

  loading.value = true;
  try {
    const [resPrice, resWallet] = await Promise.all([
      DiscClientService.getPaymentInfo(discAttemptId),
      DiscClientService.getWalletBalance().catch(() => null),
    ]);

    if (resPrice.code === 1000) {
      priceInfo.value.originalPrice = resPrice.result.originalPrice;
      priceInfo.value.voucherDiscount = 0;
      priceInfo.value.referralDiscount = 0;

      // Sau khi có giá, gọi API lấy danh sách Voucher cho Dropdown
      loadVouchers(priceInfo.value.originalPrice);
    }

    if (resWallet && resWallet.code === 1000) {
      walletBalance.value = resWallet.result?.availableCredit || 0;
      if (walletBalance.value >= priceInfo.value.originalPrice) {
        paymentMethod.value = "WALLET";
      }
    }
  } catch (e) {
    ElMessage.error("Lỗi tải thông tin thanh toán");
  } finally {
    loading.value = false;
  }
});

// Hàm lấy danh sách Voucher
// Hàm lấy danh sách Voucher (Xài chung API với BookingWizard)
const loadVouchers = async (amount: number) => {
  try {
    // Gọi API của Enrollment
    const res: any = await EnrollmentAPI.getAvailableVouchers(amount);
    
    // Gán dữ liệu (Ép kiểu an toàn không lo TypeScript báo đỏ)
    myVouchers.value = res.data?.result || res.result || [];
  } catch (e) {
    console.error("Lỗi load vouchers:", e);
  }
};

// ==========================================
// XỬ LÝ VOUCHER (DROPDOWN) & REFERRAL
// ==========================================
const handleVoucherSelect = async () => {
  if (!selectedVoucherCode.value) {
    // Xóa voucher
    appliedVoucher.value = null;
    priceInfo.value.voucherDiscount = 0;
    return;
  }

  applyingVoucher.value = true;
  try {
    const res = await DiscClientService.checkVoucher({
      discAttemptId: discAttemptId,
      voucherCode: selectedVoucherCode.value,
    });

    if (res.code === 1000) {
      priceInfo.value.voucherDiscount = res.result.discountAmount;
      appliedVoucher.value = selectedVoucherCode.value;
      ElMessage.success(res.result.message || "Áp dụng mã thành công!");
    } else {
      ElMessage.error(res.message || "Mã không hợp lệ");
      selectedVoucherCode.value = ""; // Reset dropdown nếu lỗi
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi kiểm tra mã");
    selectedVoucherCode.value = "";
  } finally {
    applyingVoucher.value = false;
  }
};

const handleApplyReferral = async () => {
  if (!referralCode.value) return;

  applyingReferral.value = true;
  try {
    const res: any = await referralService.validateCode({
      referralCode: referralCode.value.trim(),
      classId: null,
    });

    const actualData = res.data || res;
    const result = actualData.result || {};

    if (actualData.code === 1000 && (result.valid || result.isValid)) {
      priceInfo.value.referralDiscount =
        result.discountAmount || result.discount_amount || 0;
      appliedReferral.value = referralCode.value;
      ElMessage.success(result.message || "Áp dụng mã giới thiệu thành công!");
    } else {
      ElMessage.warning(result.message || "Mã giới thiệu không hợp lệ");
    }
  } catch (e: any) {
    ElMessage.error(
      e.response?.data?.result?.message ||
        e.response?.data?.message ||
        "Lỗi kiểm tra mã",
    );
  } finally {
    applyingReferral.value = false;
  }
};

const removeReferral = () => {
  referralCode.value = "";
  appliedReferral.value = null;
  priceInfo.value.referralDiscount = 0;
};

// ==========================================
// XỬ LÝ THANH TOÁN (CÓ CONFIRM VÍ)
// ==========================================
const handlePayment = async () => {
  if (isWalletNotEnough.value) {
    ElMessage.warning("Số dư ví không đủ. Vui lòng nạp thêm hoặc chọn VNPAY.");
    return;
  }

  // 🔥 BƯỚC MỚI: HỘP THOẠI CONFIRM NẾU TRỪ TIỀN VÍ
  if (paymentMethod.value === "WALLET" && finalPrice.value > 0) {
    try {
      await ElMessageBox.confirm(
        `Hệ thống sẽ trừ <b>${formatCurrency(finalPrice.value)}</b> từ Ví tín dụng Goalin của bạn để mở khóa báo cáo. Bạn có chắc chắn muốn tiếp tục?`,
        "Xác nhận thanh toán",
        {
          confirmButtonText: "Đồng ý thanh toán",
          cancelButtonText: "Hủy bỏ",
          type: "warning",
          dangerouslyUseHTMLString: true,
          center: true,
        },
      );
    } catch (cancel) {
      return; // Dừng lại nếu user bấm Hủy
    }
  }

  processing.value = true;

  const payload = {
    discAttemptId: discAttemptId,
    voucherCode: appliedVoucher.value || undefined,
    referralCode: appliedReferral.value || undefined,
  };

  try {
    // LUỒNG 1: VNPAY hoặc Miễn phí (0đ)
    if (paymentMethod.value === "VNPAY" || finalPrice.value === 0) {
      const res: any = await DiscClientService.createPaymentUrl(payload);
      const actualData = res.data || res;
      const paymentUrl = actualData.result || actualData.message;

      if (actualData.code === 1000 && paymentUrl) {
        if (paymentUrl.includes("vnp_")) {
          window.location.href = paymentUrl;
        } else {
          router.push({
            path: "/disc/payment-result",
            query: { method: "free", attemptId: discAttemptId.toString() },
          });
        }
        return;
      } else {
        ElMessage.error(actualData.message || "Lỗi tạo URL thanh toán.");
      }
    }
    // LUỒNG 2: VÍ GOALIN
    else if (paymentMethod.value === "WALLET") {
      const res: any = await DiscClientService.payWithWallet(payload);
      const actualData = res.data || res;

      if (actualData.code === 1000) {
        router.push({
          path: "/disc/payment-result",
          query: { method: "wallet", attemptId: discAttemptId.toString() },
        });
        return;
      } else {
        ElMessage.error(actualData.message || "Giao dịch qua ví thất bại.");
      }
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi kết nối");
  } finally {
    setTimeout(() => {
      if (!document.hidden) processing.value = false;
    }, 1000);
  }
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
    <div
      class="bg-white rounded-2xl shadow-xl w-full max-w-2xl overflow-hidden flex flex-col"
    >
      <div
        class="px-6 py-5 border-b border-gray-100 flex justify-between items-center bg-white sticky top-0 z-10"
      >
        <div>
          <h2 class="text-xl font-bold text-gray-900">
            Thanh toán Báo cáo DISC
          </h2>
          <p class="text-xs text-gray-500 mt-1 uppercase tracking-wide">
            Mở khóa kết quả chi tiết chuyên sâu
          </p>
        </div>
        <div
          class="w-10 h-10 bg-blue-50 text-blue-600 rounded-full flex items-center justify-center"
        >
          <el-icon class="text-xl"><Lock /></el-icon>
        </div>
      </div>

      <div class="p-6 md:p-8 space-y-8 bg-white">
        <div
          class="bg-blue-50 border border-blue-100 rounded-xl p-4 flex items-center justify-between gap-4"
        >
          <div>
            <p class="text-xs text-blue-600 uppercase font-bold">
              Xác nhận thanh toán
            </p>
            <h4 class="font-bold text-gray-900 text-sm mt-1">
              {{ priceInfo.testTitle || "Báo cáo DISC Cao cấp" }}
            </h4>
            <p class="text-xs text-gray-500 mt-1">
              Full Report PDF + Định hướng chuyên gia
            </p>
          </div>
          <div class="text-xl font-extrabold text-blue-600 shrink-0">
            {{ formatCurrency(priceInfo.originalPrice) }}
          </div>
        </div>

        <div>
          <label
            class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"
          >
            <el-icon class="text-blue-600 text-lg"><Ticket /></el-icon> Mã
            khuyến mãi (Voucher)
          </label>
          <div class="relative">
            <select
              v-model="selectedVoucherCode"
              @change="handleVoucherSelect"
              class="w-full pl-4 pr-10 py-3 border border-gray-300 rounded-xl bg-white text-sm focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600 outline-none appearance-none cursor-pointer"
              :disabled="applyingVoucher"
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
                {{ !v.isEligible ? "(Không đủ điều kiện)" : "" }}
              </option>
            </select>
            <div
              class="absolute right-4 top-3.5 pointer-events-none text-gray-400"
            >
              <el-icon><ChevronRight class="rotate-90" /></el-icon>
            </div>
          </div>
          <div
            v-if="appliedVoucher"
            class="mt-2 text-green-600 text-xs font-bold flex items-center gap-1"
          >
            <el-icon><CheckCircle2 /></el-icon> Đã giảm: -{{
              formatCurrency(priceInfo.voucherDiscount)
            }}
          </div>
        </div>

        <div>
          <label
            class="block text-sm font-bold text-gray-700 mb-2 flex items-center gap-2"
          >
            <el-icon class="text-purple-600 text-lg"><Gift /></el-icon> Mã giới
            thiệu / Mentor
          </label>
          <div class="flex gap-2">
            <input
              v-model="referralCode"
              :disabled="!!appliedReferral"
              type="text"
              placeholder="Nhập mã giới thiệu"
              class="flex-1 px-4 py-3 border border-gray-300 rounded-xl text-sm focus:ring-2 focus:ring-purple-600/20 focus:border-purple-600 outline-none"
              @keyup.enter="handleApplyReferral"
            />
            <button
              v-if="!appliedReferral"
              @click="handleApplyReferral"
              :disabled="!referralCode || applyingReferral"
              class="bg-gray-100 text-gray-700 hover:bg-gray-200 px-6 py-2 rounded-xl text-sm font-bold transition disabled:opacity-50"
            >
              Áp dụng
            </button>
            <button
              v-else
              @click="removeReferral"
              class="text-red-500 hover:bg-red-50 px-4 py-2 rounded-xl text-sm font-bold transition"
            >
              Gỡ bỏ
            </button>
          </div>
          <div
            v-if="appliedReferral"
            class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1"
          >
            <el-icon><CheckCircle2 /></el-icon> Mã hợp lệ: -{{
              formatCurrency(priceInfo.referralDiscount)
            }}
          </div>
        </div>

        <div>
          <label class="block text-sm font-bold text-gray-700 mb-3"
            >Phương thức thanh toán</label
          >
          <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div
              @click="paymentMethod = 'WALLET'"
              class="flex items-center justify-between p-4 rounded-xl border cursor-pointer transition-all bg-white"
              :class="
                paymentMethod === 'WALLET'
                  ? 'border-blue-600 shadow-md ring-1 ring-blue-600'
                  : 'border-gray-200 hover:border-blue-300'
              "
            >
              <div class="flex items-center gap-3">
                <el-icon
                  class="text-2xl"
                  :class="
                    paymentMethod === 'WALLET'
                      ? 'text-blue-600'
                      : 'text-gray-400'
                  "
                  ><Wallet
                /></el-icon>
                <div>
                  <div class="font-bold text-gray-800 text-sm">Ví Goalin</div>
                  <div
                    class="text-xs mt-0.5"
                    :class="
                      isWalletNotEnough
                        ? 'text-red-500 font-bold'
                        : 'text-gray-500'
                    "
                  >
                    Số dư: {{ formatCurrency(walletBalance) }}
                  </div>
                </div>
              </div>
              <div
                class="w-5 h-5 rounded-full border-2 flex items-center justify-center"
                :class="
                  paymentMethod === 'WALLET'
                    ? 'border-blue-600 bg-blue-600'
                    : 'border-gray-300'
                "
              >
                <div
                  v-if="paymentMethod === 'WALLET'"
                  class="w-2 h-2 rounded-full bg-white"
                ></div>
              </div>
            </div>

            <div
              @click="paymentMethod = 'VNPAY'"
              class="flex items-center justify-between p-4 rounded-xl border cursor-pointer transition-all bg-white"
              :class="
                paymentMethod === 'VNPAY'
                  ? 'border-blue-600 shadow-md ring-1 ring-blue-600'
                  : 'border-gray-200 hover:border-blue-300'
              "
            >
              <div class="flex items-center gap-3">
                <el-icon
                  class="text-2xl"
                  :class="
                    paymentMethod === 'VNPAY'
                      ? 'text-blue-600'
                      : 'text-gray-400'
                  "
                  ><CreditCard
                /></el-icon>
                <div>
                  <div class="font-bold text-gray-800 text-sm">VNPAY</div>
                  <div class="text-xs text-gray-500 mt-0.5">
                    ATM / QR / Thẻ tín dụng
                  </div>
                </div>
              </div>
              <div
                class="w-5 h-5 rounded-full border-2 flex items-center justify-center"
                :class="
                  paymentMethod === 'VNPAY'
                    ? 'border-blue-600 bg-blue-600'
                    : 'border-gray-300'
                "
              >
                <div
                  v-if="paymentMethod === 'VNPAY'"
                  class="w-2 h-2 rounded-full bg-white"
                ></div>
              </div>
            </div>
          </div>
        </div>

        <div class="border-t border-gray-200 pt-6">
          <div
            class="flex items-start gap-3 p-4 bg-emerald-50 rounded-xl border border-emerald-100 mb-5"
          >
            <el-icon class="text-2xl text-emerald-600 mt-1"
              ><ShieldCheck
            /></el-icon>
            <div>
              <div class="text-sm font-extrabold text-emerald-800">
                Bảo mật thông tin & Kết quả
              </div>
              <div class="text-xs text-emerald-700 mt-1 leading-relaxed">
                Hệ thống thanh toán bảo mật 100% qua VNPay. GoalIn cam kết bảo
                mật tuyệt đối kết quả DISC và lộ trình định hướng cá nhân của
                bạn.
              </div>
            </div>
          </div>

          <label
            class="flex items-start gap-3 mb-6 cursor-pointer group hover:bg-gray-50 p-2 rounded-lg transition-colors -ml-2"
          >
            <input
              type="checkbox"
              v-model="agreePolicy"
              class="mt-0.5 w-4 h-4 rounded border-gray-300 text-blue-600 focus:ring-blue-500 transition-all"
            />
            <span class="text-xs text-gray-600 leading-relaxed font-medium">
              Tôi đã đọc và hoàn toàn đồng ý với
              <a
                href="#"
                class="text-blue-600 font-bold hover:underline"
                @click.prevent
                >Điều khoản dịch vụ</a
              >
              và
              <a
                href="#"
                class="text-blue-600 font-bold hover:underline"
                @click.prevent
                >Quy định bảo mật</a
              >
              của GoalIn.
            </span>
          </label>

          <div class="flex justify-between items-center mb-6">
            <span class="text-lg font-bold text-gray-900">Tổng thanh toán</span>
            <span class="text-3xl font-extrabold text-blue-600">
              {{ formatCurrency(finalPrice) }}
            </span>
          </div>

          <button
            @click="handlePayment"
            :disabled="
              processing ||
              loading ||
              !agreePolicy ||
              (paymentMethod === 'WALLET' && isWalletNotEnough)
            "
            class="w-full text-white font-bold py-4 rounded-xl shadow-lg flex items-center justify-center gap-2 transition disabled:opacity-50 disabled:cursor-not-allowed"
            :class="
              !agreePolicy || (paymentMethod === 'WALLET' && isWalletNotEnough)
                ? 'bg-gray-400 shadow-none'
                : 'bg-blue-600 hover:bg-blue-700 shadow-blue-600/30'
            "
          >
            <el-icon v-if="processing" class="is-loading text-xl"
              ><Loading
            /></el-icon>
            <span v-else class="text-base uppercase tracking-wide">
              {{
                finalPrice === 0
                  ? "Mở khóa miễn phí"
                  : paymentMethod === "WALLET"
                    ? "Xác nhận & Trừ ví"
                    : "Thanh toán qua VNPAY"
              }}
            </span>
            <el-icon v-if="!processing" class="text-xl"><Right /></el-icon>
          </button>

          <p
            v-if="isWalletNotEnough && paymentMethod === 'WALLET'"
            class="text-xs text-red-500 text-center font-medium mt-3"
          >
            Số dư ví không đủ. Vui lòng đổi sang VNPAY.
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
