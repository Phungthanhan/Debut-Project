// frontend/src/modules/promotion/components/VoucherFormModal.vue
<script setup lang="ts">
import { ref, watch, reactive, computed } from 'vue';
import { AdminVoucherAPI } from '../services/admin-voucher';
import { type Voucher, DiscountType, VoucherStatus } from '../models/voucher';
import { X, Ticket, Calendar, DollarSign, ShieldAlert } from 'lucide-vue-next';

const props = defineProps<{ isOpen: boolean }>();
const emit = defineEmits(['close', 'refresh']);
const isSubmitting = ref(false);

interface VoucherFormState {
  code: string;
  discountType: DiscountType;
  discountValue: number | null;
  maxDiscountAmount: number | null;
  minOrderAmount: number | null;
  usageLimit: number | null;
  validFrom: string;
  validTo: string;
  isVisible: boolean;
  isNewUserOnly: boolean;
  allowedEmailDomains: string;
  status: VoucherStatus;
}

const form = ref<VoucherFormState>({
  code: '',
  discountType: DiscountType.PERCENT,
  discountValue: null,
  maxDiscountAmount: null,
  minOrderAmount: null,
  usageLimit: null,
  validFrom: '',
  validTo: '',
  isVisible: true,
  isNewUserOnly: false,
  allowedEmailDomains: '',
  status: VoucherStatus.ACTIVE
});

// 🔥 REAL-TIME VALIDATION STATE
const errors = reactive({
  code: '',
  discountValue: '',
  maxDiscountAmount: '',
  minOrderAmount: '',
  usageLimit: '',
  validFrom: '',
  validTo: ''
});

// 🔥 XỬ LÝ NHẬP MÃ (Tối đa 10 ký tự, cho phép ký tự đặc biệt)
const handleCodeInput = (e: Event) => {
  const target = e.target as HTMLInputElement;
  form.value.code = target.value.toUpperCase().slice(0, 10);
};

// 🔥 CÁC HÀM THEO DÕI (WATCHERS) ĐỂ HIỆN LỖI NGAY LẬP TỨC
watch(() => form.value.code, (val) => {
  if (!val) errors.code = 'Bắt buộc nhập mã voucher';
  else if (val.length > 10) errors.code = 'Mã tối đa 10 ký tự';
  else errors.code = '';
});

watch([() => form.value.discountValue, () => form.value.maxDiscountAmount, () => form.value.minOrderAmount, () => form.value.usageLimit, () => form.value.discountType], () => {
  // Check Giá trị giảm
  if (form.value.discountValue !== null && form.value.discountValue < 0) errors.discountValue = 'Không được nhập số âm';
  else if (!form.value.discountValue) errors.discountValue = 'Bắt buộc nhập giá trị giảm';
  else if (form.value.discountType === DiscountType.PERCENT && form.value.discountValue > 100) errors.discountValue = 'Giảm % không được vượt quá 100';
  else errors.discountValue = '';

  // Check Max Cap
  if (form.value.maxDiscountAmount !== null && form.value.maxDiscountAmount < 0) errors.maxDiscountAmount = 'Không được nhập số âm';
  else if (form.value.discountType === DiscountType.PERCENT && !form.value.maxDiscountAmount) errors.maxDiscountAmount = 'Bắt buộc nhập Max Cap khi giảm %';
  else errors.maxDiscountAmount = '';

  // Check Min Order & Usage Limit
  if (form.value.minOrderAmount !== null && form.value.minOrderAmount < 0) errors.minOrderAmount = 'Không được nhập số âm';
  else errors.minOrderAmount = '';

  if (form.value.usageLimit !== null && form.value.usageLimit < 0) errors.usageLimit = 'Không được nhập số âm';
  else errors.usageLimit = '';
});

watch([() => form.value.validFrom, () => form.value.validTo], () => {
  const now = new Date();
  now.setMinutes(now.getMinutes() - 1); // Cho phép chênh lệch 1 phút lúc đang gõ

  if (form.value.validFrom) {
    if (new Date(form.value.validFrom) < now) errors.validFrom = 'Không chọn quá khứ';
    else errors.validFrom = '';
  } else errors.validFrom = '';

  if (form.value.validTo) {
    if (new Date(form.value.validTo) < now) errors.validTo = 'Không chọn quá khứ';
    else if (form.value.validFrom && new Date(form.value.validTo) <= new Date(form.value.validFrom)) errors.validTo = 'Hết hạn phải sau ngày bắt đầu';
    else errors.validTo = '';
  } else errors.validTo = '';
});

// KIỂM TRA TỔNG THỂ TRƯỚC KHI GỬI
const isFormInvalid = computed(() => {
  return Object.values(errors).some(err => err !== '') || !form.value.code || !form.value.discountValue || (form.value.discountType === DiscountType.PERCENT && !form.value.maxDiscountAmount);
});

const handleSubmit = async () => {
  if (isFormInvalid.value) return;
  
  isSubmitting.value = true;
  try {
    const payload: Partial<Voucher> = {
      ...form.value,
      discountValue: Number(form.value.discountValue),
      maxDiscountAmount: form.value.maxDiscountAmount ?? undefined,
      minOrderAmount: form.value.minOrderAmount ?? 0,
      usageLimit: form.value.usageLimit ?? undefined,
      validFrom: form.value.validFrom ? new Date(form.value.validFrom).toISOString() : undefined,
      validTo: form.value.validTo ? new Date(form.value.validTo).toISOString() : undefined,
      conditions: {
        isNewUserOnly: form.value.isNewUserOnly,
        allowedEmailDomains: form.value.allowedEmailDomains
          ? form.value.allowedEmailDomains.split(',').map(d => d.trim()).filter(d => d)
          : []
      }
    };

    await AdminVoucherAPI.create(payload);
    emit('refresh');
    emit('close');
  } catch (error: any) {
    alert(error.response?.data?.message || 'Có lỗi xảy ra khi tạo Voucher');
  } finally {
    isSubmitting.value = false;
  }
};

// Reset form khi mở lên
watch(() => props.isOpen, (val) => {
  if (val) {
    form.value = { code: '', discountType: DiscountType.PERCENT, discountValue: null, maxDiscountAmount: null, minOrderAmount: null, usageLimit: null, validFrom: '', validTo: '', isVisible: true, isNewUserOnly: false, allowedEmailDomains: '', status: VoucherStatus.ACTIVE };
    Object.keys(errors).forEach(k => (errors as any)[k] = ''); // Clear errors
  }
});
</script>

<template>
  <div v-if="isOpen" class="fixed inset-0 z-50 flex items-center justify-center bg-gray-900/60 backdrop-blur-sm transition-opacity">
    <div class="bg-white w-full max-w-2xl rounded-2xl shadow-2xl flex flex-col max-h-[90vh] animate-fade-in-up">
      
      <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white rounded-t-2xl">
        <div>
          <h2 class="text-xl font-bold text-gray-800">Thiết Lập Chiến Dịch Mới</h2>
          <p class="text-xs text-gray-500 mt-1">Hệ thống sẽ kiểm tra lỗi ngay khi bạn nhập</p>
        </div>
        <button @click="$emit('close')" class="p-2 bg-gray-50 rounded-full hover:bg-gray-200 transition-colors">
          <X class="w-5 h-5 text-gray-500"/>
        </button>
      </div>
      
      <div class="p-8 overflow-y-auto space-y-8 custom-scrollbar">
        
        <section>
          <h3 class="flex items-center gap-2 text-sm font-bold text-blue-600 uppercase tracking-wide mb-4">
            <Ticket class="w-4 h-4" /> 1. Thông tin cơ bản
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="col-span-2 md:col-span-1">
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Mã Voucher <span class="text-red-500">*</span></label>
              <div class="relative">
                <input 
                  :value="form.code"
                  @input="handleCodeInput"
                  type="text" 
                  maxlength="10"
                  :class="{'border-red-500 focus:ring-red-200': errors.code}"
                  class="w-full pl-4 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none font-bold text-lg text-gray-800 uppercase tracking-wider" 
                  placeholder="SALE2026"
                >
              </div>
              <p v-if="errors.code" class="text-xs text-red-500 mt-1.5 font-medium animate-pulse">{{ errors.code }}</p>
              <p v-else class="text-xs text-gray-500 mt-1.5">Tối đa 10 ký tự, cho phép ký tự đặc biệt.</p>
            </div>

            <div class="col-span-2 md:col-span-1">
              <label class="block text-sm font-medium text-gray-700 mb-3">Chế độ hiển thị</label>
              <div class="flex bg-gray-100 p-1 rounded-lg">
                <button @click="form.isVisible = true" class="flex-1 py-2 text-sm font-medium rounded-md transition-all" :class="form.isVisible ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">Công khai</button>
                <button @click="form.isVisible = false" class="flex-1 py-2 text-sm font-medium rounded-md transition-all" :class="!form.isVisible ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">Riêng tư (Ẩn)</button>
              </div>
            </div>
          </div>
        </section>

        <section>
          <h3 class="flex items-center gap-2 text-sm font-bold text-green-600 uppercase tracking-wide mb-4">
            <DollarSign class="w-4 h-4" /> 2. Giá trị ưu đãi
          </h3>
          <div class="bg-green-50/50 p-6 rounded-xl border border-green-100 grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Hình thức giảm</label>
              <select v-model="form.discountType" class="w-full px-4 py-2.5 bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none">
                <option :value="DiscountType.PERCENT">Theo Phần Trăm (%)</option>
                <option :value="DiscountType.FIXED">Theo Tiền Mặt (VNĐ)</option>
              </select>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Giá trị giảm <span class="text-red-500">*</span></label>
              <div class="relative">
                <input 
                  v-model.number="form.discountValue" 
                  type="number" min="0"
                  :class="{'border-red-500 focus:ring-red-200': errors.discountValue}"
                  class="w-full pl-4 pr-12 py-2.5 bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none font-bold text-gray-800"
                >
                <div class="absolute right-4 top-2.5 text-gray-500 font-bold">{{ form.discountType === DiscountType.PERCENT ? '%' : 'đ' }}</div>
              </div>
              <p v-if="errors.discountValue" class="text-xs text-red-500 mt-1.5 font-medium animate-pulse">{{ errors.discountValue }}</p>
            </div>

            <div v-if="form.discountType === DiscountType.PERCENT" class="col-span-2 md:col-span-2">
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Giảm tối đa (Max Cap) <span class="text-red-500">*</span></label>
              <div class="relative">
                <input 
                  v-model.number="form.maxDiscountAmount" 
                  type="number" min="0"
                  :class="{'border-red-500 focus:ring-red-200': errors.maxDiscountAmount}"
                  class="w-full pl-4 pr-12 py-2.5 bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none"
                >
                <div class="absolute right-4 top-2.5 text-gray-400 text-sm">VNĐ</div>
              </div>
              <p v-if="errors.maxDiscountAmount" class="text-xs text-red-500 mt-1.5 font-medium animate-pulse">{{ errors.maxDiscountAmount }}</p>
            </div>
          </div>
        </section>

        <section>
          <h3 class="flex items-center gap-2 text-sm font-bold text-orange-600 uppercase tracking-wide mb-4">
            <Calendar class="w-4 h-4" /> 3. Điều kiện & Thời gian
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Đơn tối thiểu</label>
              <div class="relative">
                <input v-model.number="form.minOrderAmount" type="number" min="0" :class="{'border-red-500': errors.minOrderAmount}" class="w-full pl-4 pr-12 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 outline-none">
                <div class="absolute right-4 top-2.5 text-gray-400 text-sm">VNĐ</div>
              </div>
              <p v-if="errors.minOrderAmount" class="text-xs text-red-500 mt-1.5 font-medium">{{ errors.minOrderAmount }}</p>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Tổng lượt phát hành</label>
              <input v-model.number="form.usageLimit" type="number" min="0" :class="{'border-red-500': errors.usageLimit}" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 outline-none" placeholder="Vô hạn">
              <p v-if="errors.usageLimit" class="text-xs text-red-500 mt-1.5 font-medium">{{ errors.usageLimit }}</p>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Bắt đầu hiệu lực</label>
              <input v-model="form.validFrom" type="datetime-local" :class="{'border-red-500': errors.validFrom}" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm">
              <p v-if="errors.validFrom" class="text-xs text-red-500 mt-1.5 font-medium">{{ errors.validFrom }}</p>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Hết hiệu lực</label>
              <input v-model="form.validTo" type="datetime-local" :class="{'border-red-500': errors.validTo}" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm">
              <p v-if="errors.validTo" class="text-xs text-red-500 mt-1.5 font-medium">{{ errors.validTo }}</p>
            </div>
          </div>
        </section>

        <section class="bg-gray-50 p-5 rounded-xl border border-gray-200">
          <h3 class="flex items-center gap-2 text-sm font-bold text-gray-600 uppercase tracking-wide mb-4">
            <ShieldAlert class="w-4 h-4" /> 4. Điều kiện nâng cao
          </h3>
          <div class="space-y-4">
            <label class="flex items-start gap-3 cursor-pointer group">
              <div class="relative flex items-center">
                <input type="checkbox" v-model="form.isNewUserOnly" class="peer sr-only">
                <div class="w-11 h-6 bg-gray-200 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-blue-300 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-blue-600"></div>
              </div>
              <div>
                <span class="text-sm font-medium text-gray-800">Chỉ dành cho khách hàng mới</span>
              </div>
            </label>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Giới hạn Domain Email</label>
              <input v-model="form.allowedEmailDomains" type="text" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-gray-400 outline-none" placeholder="VD: @fpt.edu.vn, @gmail.com">
            </div>
          </div>
        </section>

      </div>

      <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 rounded-b-2xl flex justify-end gap-3">
        <button @click="$emit('close')" class="px-5 py-2.5 text-gray-600 font-medium bg-white border border-gray-200 rounded-lg hover:bg-gray-100 transition-colors">Hủy bỏ</button>
        <button 
          v-permission="'VOUCHER_CREATE'"
          @click="handleSubmit" 
          :disabled="isSubmitting || isFormInvalid" 
          class="px-6 py-2.5 text-white font-bold bg-blue-600 rounded-lg shadow-lg transition-all flex items-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed hover:bg-blue-700"
        >
          <span v-if="isSubmitting" class="animate-spin w-4 h-4 border-2 border-white border-t-transparent rounded-full"></span>
          Tạo Chiến Dịch
        </button>
      </div>

    </div>
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
.animate-fade-in-up { animation: fadeInUp 0.3s ease-out; }
</style>