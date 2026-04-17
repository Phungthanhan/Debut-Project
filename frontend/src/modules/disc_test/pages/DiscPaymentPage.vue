<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Ticket,
  Loading,
  Right,
  Check,
  Lock,
  User,
} from "@element-plus/icons-vue";
import DiscClientService from "../services/disc.service";
import { referralService } from "@/modules/referral/services/referral.api"; // Import API Referral

const route = useRoute();
const discAttemptId = Number(route.params.id);

// --- STATE ---
const loading = ref(false); // Loading khi tải trang
const processing = ref(false); // Loading khi bấm nút Thanh toán

// --- VOUCHER STATE ---
const applyingVoucher = ref(false);
const voucherCode = ref("");
const appliedVoucher = ref<string | null>(null);

// --- REFERRAL STATE ---
const applyingReferral = ref(false);
const referralCode = ref("");
const appliedReferral = ref<string | null>(null);

// --- Thông tin giá ---
const priceInfo = ref({
  originalPrice: 0,
  voucherDiscount: 0, // Tách riêng giảm giá của Voucher
  referralDiscount: 0, // Tách riêng giảm giá của Referral
  testTitle: "Đang tải thông tin...",
});

// Tính toán giá cuối cùng (tự động cập nhật khi có thay đổi discount)
const finalPrice = computed(() => {
  return Math.max(
    0,
    priceInfo.value.originalPrice -
      priceInfo.value.voucherDiscount -
      priceInfo.value.referralDiscount,
  );
});

// Format tiền tệ
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
};

// 1. Load thông tin ban đầu
onMounted(async () => {
  if (!discAttemptId || isNaN(discAttemptId)) {
    ElMessage.error("ID bài thi không hợp lệ");
    return;
  }

  loading.value = true;
  try {
    const res = await DiscClientService.getPaymentInfo(discAttemptId);
    if (res.code === 1000) {
      priceInfo.value.originalPrice = res.result.originalPrice;
      // Khởi tạo discount = 0
      priceInfo.value.voucherDiscount = 0;
      priceInfo.value.referralDiscount = 0;
    }
  } catch (e) {
    console.error("Lỗi load trang:", e);
    ElMessage.error("Lỗi tải thông tin thanh toán");
  } finally {
    loading.value = false;
  }
});

// ==========================================
// 2. KHU VỰC VOUCHER (MÃ KHUYẾN MÃI)
// ==========================================
const handleApplyVoucher = async () => {
  if (!voucherCode.value) return;

  applyingVoucher.value = true;
  try {
    const res = await DiscClientService.checkVoucher({
      discAttemptId: discAttemptId,
      voucherCode: voucherCode.value,
    });

    if (res.code === 1000) {
      const data = res.result;
      priceInfo.value.voucherDiscount = data.discountAmount;
      appliedVoucher.value = voucherCode.value;
      ElMessage.success(data.message || "Áp dụng mã giảm giá thành công!");
    } else {
      ElMessage.error(res.message || "Mã giảm giá không hợp lệ");
    }
  } catch (e: any) {
    priceInfo.value.voucherDiscount = 0;
    appliedVoucher.value = null;
    ElMessage.error(e.response?.data?.message || "Lỗi kiểm tra mã");
  } finally {
    applyingVoucher.value = false;
  }
};

const removeVoucher = () => {
  voucherCode.value = "";
  appliedVoucher.value = null;
  priceInfo.value.voucherDiscount = 0;
};

// ==========================================
// 3. KHU VỰC REFERRAL (MÃ GIỚI THIỆU)
// ==========================================
const handleApplyReferral = async () => {
  if (!referralCode.value) return;
  
  applyingReferral.value = true;
  try {
    const res: any = await referralService.validateCode({
      referralCode: referralCode.value.trim(),
      classId: null 
    });

    // 1. Xử lý vỏ bọc Axios (nếu có)
    const actualData = res.data || res;
    const result = actualData.result || {};

    // 2. ÉP KIỂU & BẮT MỌI TRƯỜNG HỢP TÊN BIẾN
    // Backend Java cắt chữ 'is', nên ta check cả 2 trường hợp 'valid' và 'isValid'
    const isSuccessCode = actualData.code === 1000;
    const isCodeValid = result.valid === true || result.isValid === true;

    if (isSuccessCode && isCodeValid) {
      // 3. Lấy đúng số tiền (Phòng ngừa cả camelCase và snake_case)
      const discount = result.discountAmount || result.discount_amount || 0;
      
      // 4. Cập nhật số tiền giảm giá
      priceInfo.value.referralDiscount = discount;
      appliedReferral.value = referralCode.value; 
      
      // 5. Hiện thông báo màu XANH
      ElMessage.success(result.message || 'Áp dụng mã giới thiệu thành công!');
    } else {
      // Nhánh này chỉ chạy khi mã thực sự sai hoặc hết hạn
      priceInfo.value.referralDiscount = 0;
      appliedReferral.value = null;
      ElMessage.warning(result.message || 'Mã giới thiệu không hợp lệ');
    }
  } catch (e: any) {
    priceInfo.value.referralDiscount = 0;
    appliedReferral.value = null;
    ElMessage.error(e.response?.data?.result?.message || e.response?.data?.message || 'Lỗi kiểm tra mã giới thiệu.');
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
// 4. XỬ LÝ THANH TOÁN
// ==========================================
const handlePayment = async () => {
  processing.value = true;

  try {
    // 🔥 CHÚ Ý: Đã truyền thêm referralCode vào payload. Bạn nhớ đảm bảo Backend
    // trong hàm /disc/payment/create-url có nhận thêm trường `referralCode` nhé!
    const res: any = await DiscClientService.createPaymentUrl({
      discAttemptId: discAttemptId,
      voucherCode: appliedVoucher.value,
      referralCode: appliedReferral.value,
    });

    console.log("Server Full Response:", res);

    const actualData = res.data || res;
    const serverCode = actualData.code;
    const paymentUrl = actualData.result || actualData.message;

    console.log("Parsed Data:", { serverCode, paymentUrl });

    if (serverCode === 1000) {
      if (
        paymentUrl &&
        typeof paymentUrl === "string" &&
        paymentUrl.includes("http")
      ) {
        console.log("LINK TÌM THẤY -> REDIRECT NGAY LẬP TỨC");
        window.location.href = paymentUrl;
        return;
      } else {
        console.error("Lỗi: Code 1000 nhưng URL không hợp lệ", paymentUrl);
        ElMessage.error("Lỗi: URL thanh toán trống hoặc không hợp lệ.");
      }
    } else {
      console.error("Lỗi: Server code không phải 1000", serverCode);
      ElMessage.error(actualData.message || "Lỗi từ phía Server.");
    }
  } catch (e: any) {
    console.error("Lỗi Exception:", e);
    const msg =
      e.response?.data?.message || e.message || "Lỗi kết nối không xác định";
    ElMessage.error("Lỗi: " + msg);
  } finally {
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
        <div
          class="w-10 h-10 bg-white/20 backdrop-blur rounded-full flex items-center justify-center mx-auto mb-2"
        >
          <el-icon><Lock /></el-icon>
        </div>
        <h2 class="text-xl font-bold mb-1">Xác nhận thanh toán</h2>
        <p class="text-blue-100 text-sm">Mở khóa kết quả chi tiết DISC</p>
      </div>

      <div class="p-6 space-y-6">
        <div
          class="flex justify-between items-center border-b border-gray-100 pb-4"
        >
          <div>
            <div class="font-bold text-gray-800">{{ priceInfo.testTitle }}</div>
            <div class="text-xs text-gray-500">
              Full Report PDF + Tư vấn 1:1
            </div>
          </div>
          <div class="font-bold text-gray-700">
            {{ formatCurrency(priceInfo.originalPrice) }}
          </div>
        </div>

        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200">
          <label
            class="text-xs font-bold text-gray-500 uppercase mb-2 flex items-center gap-1"
          >
            <el-icon><Ticket /></el-icon> Mã khuyến mãi (Voucher)
          </label>

          <div class="flex gap-2">
            <el-input
              v-model="voucherCode"
              placeholder="Nhập mã voucher"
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
            <el-button v-else type="danger" plain @click="removeVoucher">
              Gỡ bỏ
            </el-button>
          </div>

          <div
            v-if="appliedVoucher"
            class="mt-2 text-xs text-green-600 flex items-center gap-1 font-medium"
          >
            <el-icon><Check /></el-icon> Đã áp dụng:
            <b>{{ appliedVoucher }}</b> (-{{
              formatCurrency(priceInfo.voucherDiscount)
            }})
          </div>
        </div>

        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200">
          <label
            class="text-xs font-bold text-gray-500 uppercase mb-2 flex items-center gap-1"
          >
            <el-icon><User /></el-icon> Mã giới thiệu (Referral)
          </label>

          <div class="flex gap-2">
            <el-input
              v-model="referralCode"
              placeholder="Nhập mã từ bạn bè/giảng viên"
              :disabled="!!appliedReferral"
              clearable
              @keyup.enter="handleApplyReferral"
            />
            <el-button
              v-if="!appliedReferral"
              type="warning"
              :loading="applyingReferral"
              :disabled="!referralCode"
              @click="handleApplyReferral"
            >
              Áp dụng
            </el-button>
            <el-button v-else type="danger" plain @click="removeReferral">
              Gỡ bỏ
            </el-button>
          </div>

          <div
            v-if="appliedReferral"
            class="mt-2 text-xs text-green-600 flex items-center gap-1 font-medium"
          >
            <el-icon><Check /></el-icon> Đã áp dụng:
            <b>{{ appliedReferral }}</b> (-{{
              formatCurrency(priceInfo.referralDiscount)
            }})
          </div>
        </div>

        <div class="space-y-2 text-sm">
          <div class="flex justify-between text-gray-500">
            <span>Tạm tính</span>
            <span>{{ formatCurrency(priceInfo.originalPrice) }}</span>
          </div>

          <div
            v-if="priceInfo.voucherDiscount > 0"
            class="flex justify-between text-green-600 font-medium"
          >
            <span>Voucher giảm giá</span>
            <span>-{{ formatCurrency(priceInfo.voucherDiscount) }}</span>
          </div>

          <div
            v-if="priceInfo.referralDiscount > 0"
            class="flex justify-between text-green-600 font-medium"
          >
            <span>Mã giới thiệu giảm</span>
            <span>-{{ formatCurrency(priceInfo.referralDiscount) }}</span>
          </div>

          <div
            class="border-t border-gray-100 pt-2 flex justify-between items-center mt-2"
          >
            <span class="font-bold text-gray-800">Tổng thanh toán</span>
            <span class="text-xl font-bold text-blue-600">{{
              formatCurrency(finalPrice)
            }}</span>
          </div>
        </div>

        <button
          class="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-blue-200 transition-all flex items-center justify-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
          :disabled="processing || loading"
          @click="handlePayment"
        >
          <el-icon v-if="processing" class="is-loading"><Loading /></el-icon>
          <span v-else>{{
            finalPrice === 0 ? "Mở khóa miễn phí" : "Thanh toán qua VNPAY"
          }}</span>
          <el-icon v-if="!processing"><Right /></el-icon>
        </button>

        <p class="text-[10px] text-gray-400 text-center">
          Bằng việc thanh toán, bạn đồng ý với điều khoản sử dụng dịch vụ.
        </p>
      </div>
    </div>
  </div>
</template>
