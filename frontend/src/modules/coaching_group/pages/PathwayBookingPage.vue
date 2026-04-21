// frontend/src/modules/coaching_group/pages/PathwayBookingPage.vue
<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8">
    
    <div v-if="!isSuccessMode && !isErrorMode" class="max-w-5xl mx-auto">
      <BaseButton variant="ghost" class="mb-6 text-gray-500 hover:text-indigo-600 font-medium px-0" @click="$router.back()">
        <el-icon class="mr-1"><Back /></el-icon> Quay lại Lộ trình đề xuất
      </BaseButton>

      <div class="bg-white rounded-2xl shadow-sm overflow-hidden" v-if="pathway">
        <div class="grid grid-cols-1 lg:grid-cols-5">
          
          <div class="lg:col-span-2 p-8 border-b lg:border-b-0 lg:border-r border-gray-100 bg-gray-50/50">
            <BaseBadge variant="success" class="mb-4 font-bold tracking-widest uppercase">
              Bước 1: Đặt cọc giữ chỗ
            </BaseBadge>
            <h1 class="text-2xl font-extrabold text-gray-900 mb-2 leading-tight">
              {{ pathway.name }}
            </h1>
            <p class="text-gray-500 text-sm mb-6">
              Gói lộ trình gồm <strong>{{ pathway.totalSessions || 'nhiều' }} buổi học</strong> chuyên sâu. Bạn chỉ cần đặt cọc 1 lần, AI của chúng tôi sẽ tự động phân tích tính cách và ghép bạn vào các lớp học phù hợp nhất.
            </p>

            <div class="mb-8 relative bg-white p-6 md:p-8 rounded-2xl border border-gray-200 shadow-sm overflow-hidden">
              <div class="absolute top-0 left-0 w-full h-1.5 bg-gradient-to-r from-indigo-500 via-purple-500 to-orange-500"></div>
              
              <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-6 flex items-center gap-2">
                <el-icon class="text-sm"><Document /></el-icon> Chi tiết thanh toán
              </h3>

              <div class="space-y-4">
                <div class="flex justify-between items-center">
                  <span class="text-gray-600 font-medium">Học phí Lộ trình (Trọn gói)</span>
                  <span class="font-bold text-gray-800 text-lg">{{ formatCurrency(originalPrice) }}</span>
                </div>
                
                <div v-if="totalDiscountAmount > 0" class="flex justify-between items-center text-emerald-700 bg-emerald-50/80 p-3 rounded-xl border border-emerald-100">
                  <span class="font-bold flex items-center gap-2">
                    <Ticket class="w-4 h-4 text-emerald-500"/> Khuyến mãi áp dụng
                  </span>
                  <span class="font-black text-lg">- {{ formatCurrency(totalDiscountAmount) }}</span>
                </div>

                <div v-if="totalDiscountAmount > 0" class="flex justify-between items-center pb-5 border-b border-gray-200 border-dashed">
                  <span class="text-gray-800 font-bold">Thành tiền (Sau KM)</span>
                  <span class="font-bold text-gray-900 text-lg">{{ formatCurrency(finalTotalPrice) }}</span>
                </div>

                <div class="flex justify-between items-center pt-2">
                  <div class="flex flex-col">
                    <span class="text-gray-800 font-bold text-base">Cọc giữ chỗ đợt 1</span>
                    <span class="text-xs text-gray-400 mt-0.5 font-medium">(Mặc định 30% học phí gốc)</span>
                  </div>
                  <span class="text-2xl font-black text-indigo-600">{{ formatCurrency(depositAmount) }}</span>
                </div>

                <div class="flex justify-between items-center mt-4 border-t border-gray-100 bg-gray-50 p-4 rounded-xl">
                  <div class="flex flex-col">
                    <span class="text-gray-600 font-semibold">Thanh toán đợt 2</span>
                    <span class="text-[11px] text-orange-500 font-medium mt-0.5">*Chỉ đóng phần này sau khi đã ghép lớp thành công</span>
                  </div>
                  <span class="font-black text-gray-600 text-lg">{{ formatCurrency(finalTotalPrice - finalDepositAmount) }}</span>
                </div>
              </div>
            </div>

            <div class="mb-6 bg-white p-4 rounded-xl border border-gray-200 shadow-sm">
              <h3 class="font-bold text-gray-800 mb-3 flex items-center gap-2"><Ticket class="w-4 h-4 text-indigo-600"/> Ưu đãi & Giới thiệu</h3>
              
              <div class="mb-4">
                <div class="relative">
                  <select v-model="selectedVoucherCode" @change="handleVoucherSelect" class="w-full pl-3 pr-10 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500/20 outline-none appearance-none cursor-pointer" :disabled="promoStore.isCheckingPromo">
                    <option value="">-- Chọn mã giảm giá --</option>
                    <option v-for="v in myVouchers" :key="v.code" :value="v.code" :disabled="!v.isEligible" class="py-2">
                      {{ v.code }} - {{ v.description }} {{ !v.isEligible && v.reason ? `(${v.reason})` : !v.isEligible ? "(Không đủ điều kiện)" : "" }}
                    </option>
                  </select>
                  <div class="absolute right-3 top-3 pointer-events-none text-gray-500"><ChevronRight class="w-4 h-4 rotate-90" /></div>
                </div>
                <div v-if="promoStore.voucherDiscount > 0" class="mt-2 text-green-600 text-xs font-bold flex items-center gap-1">
                  <CheckCircle2 class="w-3 h-3" /> Đã giảm: -{{ formatCurrency(promoStore.voucherDiscount) }}
                </div>
              </div>

              <div>
                <div class="flex gap-2">
                  <input v-model="referralInput" :disabled="!!promoStore.referralCode" type="text" placeholder="Nhập mã CTV" class="flex-1 px-3 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500/20 outline-none disabled:bg-gray-100 disabled:text-gray-500" />
                  <button v-if="!promoStore.referralCode" @click="applyReferral" :disabled="!referralInput || isCheckingReferral" class="bg-indigo-50 text-indigo-700 hover:bg-indigo-100 px-4 py-2 rounded-lg text-xs font-bold transition flex items-center justify-center min-w-[80px]">
                    <Loader2 v-if="isCheckingReferral" class="w-4 h-4 animate-spin" />
                    <span v-else>Áp dụng</span>
                  </button>
                  <button v-else @click="clearPromo" class="text-red-500 text-xs font-bold px-3 hover:bg-red-50 rounded-lg transition">Xóa</button>
                </div>
                <div v-if="promoStore.referralCode" class="mt-2 text-blue-600 text-xs font-bold flex items-center gap-1">
                  <CheckCircle2 class="w-3 h-3" /> Đã ghi nhận mã: {{ promoStore.referralCode }}
                </div>
              </div>
            </div>

            <div class="flex justify-between items-center py-4 border-t border-gray-200 mb-6">
              <span class="font-bold text-gray-800 text-lg">Cần thanh toán hôm nay</span>
              <span class="text-3xl font-black text-indigo-600">{{ formatCurrency(finalDepositAmount) }}</span>
            </div>

            <h3 class="font-bold text-gray-800 mb-3">Phương thức thanh toán</h3>
            <div class="space-y-3">
              <label class="flex items-center p-4 border rounded-xl cursor-pointer transition-all"
                     :class="paymentMethod === 'VNPAY' ? 'border-indigo-600 bg-indigo-50' : 'border-gray-200 hover:bg-gray-50'">
                <input type="radio" v-model="paymentMethod" value="VNPAY" class="hidden" />
                <div class="w-5 h-5 rounded-full border-2 mr-3 flex items-center justify-center"
                     :class="paymentMethod === 'VNPAY' ? 'border-indigo-600' : 'border-gray-300'">
                  <div class="w-2.5 h-2.5 rounded-full bg-indigo-600" v-if="paymentMethod === 'VNPAY'"></div>
                </div>
                <div class="flex-1 font-bold text-gray-800">VNPay / Thẻ ATM</div>
                <el-icon class="text-xl text-blue-600"><CreditCard /></el-icon>
              </label>

              <label class="flex items-center p-4 border rounded-xl cursor-pointer transition-all"
                     :class="paymentMethod === 'WALLET' ? 'border-indigo-600 bg-indigo-50' : 'border-gray-200 hover:bg-gray-50'">
                <input type="radio" v-model="paymentMethod" value="WALLET" class="hidden" />
                <div class="w-5 h-5 rounded-full border-2 mr-3 flex items-center justify-center"
                     :class="paymentMethod === 'WALLET' ? 'border-indigo-600' : 'border-gray-300'">
                  <div class="w-2.5 h-2.5 rounded-full bg-indigo-600" v-if="paymentMethod === 'WALLET'"></div>
                </div>
                <div class="flex-1">
                  <div class="font-bold text-gray-800">Ví Tín Dụng</div>
                  <div class="text-xs text-orange-600 mt-0.5 font-medium">Số dư hiện tại: {{ formatCurrency(store.walletBalance || 0) }}</div>
                </div>
                <el-icon class="text-xl text-orange-500"><Wallet /></el-icon>
              </label>
            </div>
          </div>

          <div class="lg:col-span-3 p-8 flex flex-col">
            <h3 class="text-xl font-bold text-gray-800 mb-2">Đăng ký khung giờ rảnh</h3>
            <p class="text-sm text-gray-500 mb-6">
              Hãy chọn các khoảng thời gian bạn <span class="font-bold text-emerald-600">chắc chắn có thể tham gia học</span> hàng tuần. Hệ thống AI sẽ ưu tiên các khung giờ này để tìm đồng đội cho bạn.
            </p>

            <div class="overflow-x-auto mb-6 pb-2">
              <div class="min-w-[500px]">
                <div class="grid grid-cols-8 gap-2 mb-2 text-center text-xs font-bold text-gray-500 uppercase">
                  <div class="col-span-1">Buổi</div>
                  <div v-for="day in daysOfWeek" :key="day.value" class="col-span-1">{{ day.label }}</div>
                </div>

                <div v-for="time in timeSlots" :key="time.value" class="grid grid-cols-8 gap-2 mb-2 text-center">
                  <div class="col-span-1 flex items-center justify-center font-bold text-gray-700 text-sm bg-gray-100 rounded-lg">
                    {{ time.label }}
                  </div>
                  
                  <div v-for="day in daysOfWeek" :key="day.value" class="col-span-1">
                    <div 
                      @click="toggleSlot(day.value, time.value)"
                      class="h-12 rounded-lg border-2 cursor-pointer transition-all flex items-center justify-center hover:scale-105"
                      :class="isSelected(day.value, time.value) 
                        ? 'bg-emerald-50 border-emerald-500 text-emerald-600 shadow-inner' 
                        : 'bg-white border-gray-200 text-gray-300 hover:border-emerald-300'"
                    >
                      <el-icon v-if="isSelected(day.value, time.value)" class="text-xl"><Select /></el-icon>
                      <el-icon v-else class="text-lg opacity-50"><Plus /></el-icon>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="mb-6 flex flex-wrap gap-2 min-h-[40px]">
              <span class="text-sm text-gray-500 mt-1 font-medium mr-2">Đã chọn:</span>
              <el-tag 
                v-for="(slot, idx) in selectedSlots" 
                :key="idx" 
                closable 
                @close="toggleSlot(slot.dayOfWeek, slot.timeSlot)"
                type="success"
                effect="light"
                class="font-bold"
              >
                {{ getLabel(slot.dayOfWeek, slot.timeSlot) }}
              </el-tag>
              <span v-if="selectedSlots.length === 0" class="text-sm text-rose-400 italic mt-1">Hãy chọn ít nhất 1 khung giờ</span>
            </div>

            <label class="flex items-start gap-3 mt-4 mb-4 cursor-pointer group hover:bg-gray-50 p-2 rounded-lg transition-colors -ml-2">
              <input type="checkbox" v-model="agreePolicy" class="mt-0.5 w-4 h-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500 transition-all">
              <span class="text-xs text-gray-600 leading-relaxed font-medium">
                Tôi đã đọc và hoàn toàn đồng ý với 
                <a href="#" class="text-indigo-600 font-bold hover:underline" @click.prevent="showTermDialog = true">Điều khoản dịch vụ</a> và 
                <a href="#" class="text-indigo-600 font-bold hover:underline" @click.prevent>Quy định hoàn tiền</a> của GoalIn.
              </span>
            </label>

            <div class="bg-amber-50 text-amber-800 text-sm p-4 rounded-lg mb-auto flex items-start border border-amber-200">
              <el-icon class="mr-2 mt-0.5 text-lg"><InfoFilled /></el-icon>
              <p>Sau khi đóng cọc, bạn sẽ được đưa vào "Bể chờ". Chúng tôi cam kết ghép lớp trong tối đa 14 ngày. Nếu không thành công, hoàn cọc tự động 100%.</p>
            </div>

            <BaseButton 
              variant="primary" 
              class="w-full !h-14 text-lg mt-6 shadow-lg shadow-indigo-200"
              :disabled="selectedSlots.length === 0 || !agreePolicy || promoStore.isCheckingPromo"
              :loading="store.processingDeposit"
              @click="handleCheckout"
            >
              <span class="font-bold uppercase tracking-wider">Thanh toán ({{ formatCurrency(finalDepositAmount) }})</span>
            </BaseButton>
          </div>

        </div>
      </div>

      <div v-else class="text-center py-20">
        <el-icon class="is-loading text-4xl text-indigo-600 mb-4"><Loading /></el-icon>
        <p class="text-gray-500">Đang tải thông tin Lộ trình...</p>
      </div>
    </div>

    <SystemResult 
      v-else-if="isSuccessMode"
      type="success"
      title="Thanh toán Cọc thành công!"
      message="Tuyệt vời! Bạn đã được thêm vào Bể chờ. Hệ thống AI đang quét và ghép lớp cho bạn."
      :details="resultDetails"
      primaryText="Đến Bể chờ ngay"
      secondaryText="Về Không gian học tập"
      @primary="$router.push('/enrollment/coaching-group/waiting-pool')"
      @secondary="$router.push('/enrollment/my-learning')"
    />

    <SystemResult 
      v-else-if="isErrorMode"
      type="error"
      title="Giao dịch thất bại"
      :message="resultMessage"
      :details="resultDetails"
      primaryText="Thử lại"
      secondaryText="Quay lại Lộ trình đề xuất"
      @primary="isErrorMode = false"
      @secondary="$router.back()"
    />
    <el-dialog
    v-model="showTermDialog"
    title="📜 Điều khoản Coaching Nhóm"
    width="700px"
    class="premium-dialog"
    destroy-on-close
  >
    <div class="px-2" v-if="classTerm">
      <h3 class="text-xl font-bold text-gray-900 mb-4">{{ classTerm.title }}</h3>
      <div class="bg-gray-50 border border-gray-200 rounded-xl p-4 max-h-[50vh] overflow-y-auto prose prose-sm max-w-none custom-scrollbar" v-html="classTerm.content"></div>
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { useEnrollmentStore } from '@/modules/enrollment/store';
import { EnrollmentAPI } from '@/modules/enrollment/services/api';
import { TermService } from '@/modules/terms/service/term.service';

import { Back, CreditCard, Wallet, Plus, Select, InfoFilled, Loading, Document } from '@element-plus/icons-vue';
import { Ticket, ChevronRight, CheckCircle2, Loader2 } from 'lucide-vue-next';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { BookingSlotDto } from '../services/coaching_group.service';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import SystemResult from '@/shared/components/base/SystemResult.vue';

const route = useRoute();
const router = useRouter();
const store = useCoachingGroupStore();
const promoStore = useEnrollmentStore();

const agreePolicy = ref(false);
const showTermDialog = ref(false);
const classTerm = ref<any>(null);
const pathwayId = Number(route.params.id);
const paymentMethod = ref('VNPAY');

// State Promo
const selectedVoucherCode = ref("");
const referralInput = ref("");
const myVouchers = ref<any[]>([]);
const isCheckingReferral = ref(false);

// State Component SystemResult
const isSuccessMode = ref(false);
const isErrorMode = ref(false);
const resultMessage = ref("");
const resultDetails = ref<any[]>([]);

const daysOfWeek = [
  { label: 'T2', value: 'MON' }, { label: 'T3', value: 'TUE' },
  { label: 'T4', value: 'WED' }, { label: 'T5', value: 'THU' },
  { label: 'T6', value: 'FRI' }, { label: 'T7', value: 'SAT' },
  { label: 'CN', value: 'SUN' }
];

const timeSlots = [
  { label: 'Sáng', value: 'MORNING' },
  { label: 'Chiều', value: 'AFTERNOON' },
  { label: 'Tối', value: 'EVENING' }
];

const selectedSlots = ref<BookingSlotDto[]>([]);

const isSelected = (day: string, time: string) => selectedSlots.value.some(s => s.dayOfWeek === day && s.timeSlot === time);

const toggleSlot = (day: string, time: string) => {
  const index = selectedSlots.value.findIndex(s => s.dayOfWeek === day && s.timeSlot === time);
  if (index >= 0) selectedSlots.value.splice(index, 1); 
  else selectedSlots.value.push({ dayOfWeek: day, timeSlot: time }); 
};

const getLabel = (dayVal: string, timeVal: string) => {
  const dayName = daysOfWeek.find(d => d.value === dayVal)?.label || '';
  const timeName = timeSlots.find(t => t.value === timeVal)?.label || '';
  return `${dayName} - ${timeName}`;
};

const pathway = computed(() => store.getPathwayById(pathwayId));

// Tính giá gốc của Lộ trình
const originalPrice = computed(() => {
  if (!pathway.value) return 0;
  return pathway.value.price || pathway.value.defaultPrice || 0;
});

// Tiền cọc gốc luôn là 30% của giá trị khóa học
const depositAmount = computed(() => {
  return Math.round(originalPrice.value * 0.3);
});

// Tổng tiền khuyến mãi (Gồm Voucher và Referral)
const totalDiscountAmount = computed(() => {
  return promoStore.voucherDiscount || 0;
});

// Tổng tiền cần thanh toán cho CẢ KHÓA HỌC sau khi trừ KM
const finalTotalPrice = computed(() => {
  const total = originalPrice.value - totalDiscountAmount.value;
  return total > 0 ? total : 0;
});

// 🎯 ĐÂY LÀ TRÁI TIM LOGIC: Tiền cọc đợt 1
// Bằng 30% gốc. Trừ phi khách được giảm khủng đến mức Tổng tiền còn thấp hơn cả tiền cọc 30%
const finalDepositAmount = computed(() => {
  return Math.min(depositAmount.value, finalTotalPrice.value);
});

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);

onMounted(async () => {
  promoStore.resetPromo(); 
  if (!pathway.value) {
    await store.fetchSuggestedPathways();
  }
  
  // 🔥 FETCH SỐ DƯ VÍ
  await store.fetchWalletBalance();

  if (originalPrice.value > 0) {
    loadVouchers(originalPrice.value);
  }
  
  try {
    const res: any = await TermService.getActiveTerm('GROUP_COACHING');
    if (res.result) {
      classTerm.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi lấy điều khoản:", error);
  }
});

const loadVouchers = async (amount: number) => {
  try {
    const res = await EnrollmentAPI.getAvailableVouchers(amount);
    myVouchers.value = res.data?.result || (res as any).result || [];
  } catch (e) {
    console.error("Lỗi tải voucher:", e);
  }
};

// ================= LOGIC KHUYẾN MÃI =================
const handleVoucherSelect = async () => {
  if (!selectedVoucherCode.value) {
    promoStore.resetPromo();
    return;
  }
  try {
    promoStore.isCheckingPromo = true;
    await promoStore.checkVoucher(selectedVoucherCode.value, undefined, pathwayId, originalPrice.value);
    ElMessage.success("Áp dụng mã giảm giá thành công!");
  } catch (e: any) {
    const errorMsg = e.response?.data?.message || promoStore.promoError || "Mã giảm giá không hợp lệ.";
    ElMessage.error(errorMsg);
    selectedVoucherCode.value = "";
  } finally {
    promoStore.isCheckingPromo = false;
  }
};

const applyReferral = async () => {
  if (!referralInput.value) return;
  isCheckingReferral.value = true;
  try {
    const resultType = await promoStore.checkReferral(referralInput.value, pathwayId);
    if (resultType === "IS_VOUCHER") {
      selectedVoucherCode.value = promoStore.voucherCode;
      referralInput.value = "";
      ElMessage.success("Mã này là Voucher, đã tự động chuyển sang ô Mã giảm giá!");
    } else {
      ElMessage.success("Kiểm tra mã giới thiệu thành công!");
    }
  } catch (e: any) {
    const errorMsg = e.response?.data?.message || promoStore.promoError || "Mã giới thiệu không hợp lệ.";
    ElMessage.error(errorMsg);
  } finally {
    isCheckingReferral.value = false;
  }
};

const clearPromo = () => {
  promoStore.resetPromo();
  referralInput.value = "";
  selectedVoucherCode.value = "";
};

// ================= LOGIC THANH TOÁN =================
const handleCheckout = async () => {
  if (selectedSlots.value.length === 0) {
    ElMessage.warning('Vui lòng chọn ít nhất 1 khoảng thời gian bạn có thể học!');
    return;
  }

  if (!agreePolicy.value) {
    ElMessage.warning('Vui lòng đồng ý với Điều khoản dịch vụ để tiếp tục!');
    return;
  }

  if (paymentMethod.value === 'WALLET') {
    try {
      await ElMessageBox.confirm(
        `Hệ thống sẽ trừ <strong>${formatCurrency(finalDepositAmount.value)}</strong> trực tiếp từ số dư Ví Tín Dụng của bạn. Bạn có chắc chắn muốn thanh toán khoản cọc này?`,
        'Xác nhận thanh toán Ví',
        { 
          confirmButtonText: 'Đồng ý thanh toán', 
          cancelButtonText: 'Hủy bỏ',   
          type: 'warning',
          dangerouslyUseHTMLString: true 
        }
      );
    } catch (e) {
      return; 
    }
  }

  try {
    if (classTerm.value) {
      await TermService.acceptTerm(classTerm.value.id);
    }
  } catch (error) {
    console.error("Lỗi xác nhận điều khoản:", error);
  }

  const payload = { 
    amount: finalDepositAmount.value, 
    paymentMethod: paymentMethod.value, 
    availableSlots: selectedSlots.value,
    voucherCode: selectedVoucherCode.value || undefined,
    referralCode: promoStore.referralCode || undefined
  };

  try {
    const result = await store.processDeposit(pathwayId, payload);
    if (result) {
      if (paymentMethod.value === 'VNPAY' && result.paymentUrl) {
        window.location.href = result.paymentUrl;
      } else {
        // 🔥 HIỂN THỊ MÀN HÌNH THÀNH CÔNG THAY VÌ CHUYỂN TRANG NGAY
        resultDetails.value = [
          { label: 'Sản phẩm', value: pathway.value?.name || 'Lộ trình Coaching' },
          { label: 'Số tiền đặt cọc', value: formatCurrency(finalDepositAmount.value), highlight: true },
          { label: 'Phương thức', value: paymentMethod.value === 'WALLET' ? 'Ví tín dụng' : 'Khuyến mãi 100%' },
        ];
        isSuccessMode.value = true;
      }
    }
  } catch (e: any) {
    // 🔥 HIỂN THỊ MÀN HÌNH THẤT BẠI
    const errorMsg = e.response?.data?.message || "Thanh toán thất bại, vui lòng thử lại!";
    resultMessage.value = errorMsg;
    resultDetails.value = [
      { label: 'Sản phẩm', value: pathway.value?.name || 'Lộ trình Coaching' },
      { label: 'Số tiền', value: formatCurrency(finalDepositAmount.value), highlight: true },
      { label: 'Phương thức', value: paymentMethod.value === 'WALLET' ? 'Ví tín dụng' : 'VNPay' }
    ];
    isErrorMode.value = true;
  }
};
</script>