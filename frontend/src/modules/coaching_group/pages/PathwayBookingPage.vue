<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8">
    <div class="max-w-5xl mx-auto">
      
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

            <div class="space-y-4 mb-8">
              <div class="flex justify-between items-center py-3 border-b border-gray-200 border-dashed">
                <span class="text-gray-600">Học phí trọn gói</span>
                <span class="font-bold text-gray-800">{{ formatCurrency(pathway.price || pathway.defaultPrice) }}</span>
              </div>
              <div class="flex justify-between items-center py-3">
                <div>
                  <span class="font-bold text-indigo-700 text-lg">Tiền cọc (30%)</span>
                  <div class="text-xs text-indigo-400 mt-1">Hoàn 100% nếu không có lớp</div>
                </div>
                <span class="text-2xl font-black text-indigo-600">{{ formatCurrency(depositAmount) }}</span>
              </div>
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
                <div class="flex-1 font-bold text-gray-800">Ví Tín Dụng</div>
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
              :disabled="selectedSlots.length === 0 || !agreePolicy"
              :loading="store.processingDeposit"
              @click="handleCheckout"
            >
              <span class="font-bold uppercase tracking-wider">Thanh toán đặt cọc (30%)</span>
            </BaseButton>
          </div>

        </div>
      </div>

      <div v-else class="text-center py-20">
        <el-icon class="is-loading text-4xl text-indigo-600 mb-4"><Loading /></el-icon>
        <p class="text-gray-500">Đang tải thông tin Lộ trình...</p>
      </div>
    </div>
  </div>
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
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { Back, CreditCard, Wallet, Plus, Select, InfoFilled, Loading } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { BookingSlotDto } from '../services/coaching_group.service';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import { TermService } from '@/modules/terms/service/term.service';

const route = useRoute();
const router = useRouter();
const store = useCoachingGroupStore();
const agreePolicy = ref(false);
const showTermDialog = ref(false);
const classTerm = ref<any>(null);
const pathwayId = Number(route.params.id);
const paymentMethod = ref('VNPAY');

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

const depositAmount = computed(() => {
  if (!pathway.value) return 0;
  const price = pathway.value.price || pathway.value.defaultPrice || 0;
  return Math.round(price * 0.3);
});

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);

onMounted(async () => {
  if (!pathway.value) store.fetchSuggestedPathways();

  try {
    const res: any = await TermService.getActiveTerm('GROUP_COACHING');
    if (res.result) {
      classTerm.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi lấy điều khoản:", error);
  }
});

const handleCheckout = async () => {
  if (selectedSlots.value.length === 0) {
    ElMessage.warning('Vui lòng chọn ít nhất 1 khoảng thời gian bạn có thể học!');
    return;
  }

  if (!agreePolicy.value) {
    ElMessage.warning('Vui lòng đồng ý với Điều khoản dịch vụ để tiếp tục!');
    return;
  }
  try {
    if (classTerm.value) {
      await TermService.acceptTerm(classTerm.value.id);
    }
  } catch (error) {
    console.error("Lỗi xác nhận điều khoản:", error);
  }

  const payload = { amount: depositAmount.value, paymentMethod: paymentMethod.value, availableSlots: selectedSlots.value };
  const result = await store.processDeposit(pathwayId, payload);
  
  if (result) {
    if (paymentMethod.value === 'VNPAY' && result.paymentUrl) {
      window.location.href = result.paymentUrl;
    } else {
      ElMessageBox.alert('Thanh toán cọc thành công! Bạn đã được thêm vào Bể chờ để AI quét lớp.', 'Hoàn tất', {
        confirmButtonText: 'Đến Bể chờ', type: 'success',
        callback: () => router.push('/enrollment/coaching-group/waiting-pool') 
      });
    }
  }
};
</script>