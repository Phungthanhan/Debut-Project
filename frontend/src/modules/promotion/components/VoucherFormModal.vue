<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { AdminVoucherAPI } from '../services/admin-voucher';
import { type Voucher, DiscountType, VoucherStatus } from '../models/voucher';
import { X, Ticket, Calendar, DollarSign, Users, ShieldAlert } from 'lucide-vue-next';

const props = defineProps<{
  isOpen: boolean;
  voucherData: Voucher | null;
}>();

const emit = defineEmits(['close', 'refresh']);
const isEdit = computed(() => !!props.voucherData);
const isSubmitting = ref(false);

// --- 1. ĐỊNH NGHĨA FORM STATE RÕ RÀNG (FIX TYPE ERROR) ---
interface VoucherFormState {
  code: string;
  discountType: DiscountType;
  discountValue: number | null; // Cho phép null lúc mới mở form để không hiện số 0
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

// --- 2. MAP DATA (FIX NULL vs UNDEFINED) ---
watch(() => props.voucherData, (val) => {
  if (val) {
    form.value = {
      code: val.code,
      discountType: val.discountType as DiscountType,
      discountValue: val.discountValue,
      // 🔥 FIX TYPE: Convert undefined -> null để form hiểu
      maxDiscountAmount: val.maxDiscountAmount ?? null,
      minOrderAmount: val.minOrderAmount ?? null,
      usageLimit: val.usageLimit ?? null,
      validFrom: val.validFrom,
      validTo: val.validTo,
      isVisible: val.isVisible,
      status: val.status,
      isNewUserOnly: val.conditions?.isNewUserOnly || false,
      allowedEmailDomains: val.conditions?.allowedEmailDomains?.join(', ') || ''
    };
  } else {
    // Reset Form
    form.value = {
      code: '', discountType: DiscountType.PERCENT, discountValue: null,
      maxDiscountAmount: null, minOrderAmount: null, usageLimit: null,
      validFrom: '', validTo: '', isVisible: true,
      isNewUserOnly: false, allowedEmailDomains: '', status: VoucherStatus.ACTIVE
    };
  }
}, { immediate: true });

// --- 3. AUTO FORMAT CODE ---
const handleCodeInput = (e: Event) => {
  const target = e.target as HTMLInputElement;
  form.value.code = target.value.toUpperCase().replace(/[^A-Z0-9]/g, ''); // Chỉ cho phép chữ và số
};

const handleSubmit = async () => {
  if (!form.value.code || !form.value.discountValue) {
    alert('Vui lòng nhập Mã voucher và Giá trị giảm!');
    return;
  }
  
  isSubmitting.value = true;
  try {
    // 🔥 FIX TYPE: Convert null -> undefined khi gửi lên API (nếu cần)
    // Hoặc gửi null nếu Backend support (Spring Boot thường ok với null)
    const payload: Partial<Voucher> = {
      ...form.value,
      discountValue: Number(form.value.discountValue),
      maxDiscountAmount: form.value.maxDiscountAmount ?? undefined,
      minOrderAmount: form.value.minOrderAmount ?? 0, // Mặc định 0 nếu null
      usageLimit: form.value.usageLimit ?? undefined,
      conditions: {
        isNewUserOnly: form.value.isNewUserOnly,
        allowedEmailDomains: form.value.allowedEmailDomains
          ? form.value.allowedEmailDomains.split(',').map(d => d.trim()).filter(d => d)
          : []
      }
    };

    if (isEdit.value && props.voucherData) {
      await AdminVoucherAPI.update(props.voucherData.id, payload);
    } else {
      await AdminVoucherAPI.create(payload);
    }
    
    // alert(isEdit.value ? 'Cập nhật thành công!' : 'Tạo mới thành công!'); // Bỏ alert cho sang
    emit('refresh');
    emit('close');
  } catch (error: any) {
    alert(error.response?.data?.message || 'Có lỗi xảy ra');
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<template>
  <div v-if="isOpen" class="fixed inset-0 z-50 flex items-center justify-center bg-gray-900/60 backdrop-blur-sm transition-opacity">
    <div class="bg-white w-full max-w-2xl rounded-2xl shadow-2xl flex flex-col max-h-[90vh] animate-fade-in-up">
      
      <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-white rounded-t-2xl">
        <div>
          <h2 class="text-xl font-bold text-gray-800">{{ isEdit ? 'Chỉnh Sửa Chiến Dịch' : 'Thiết Lập Chiến Dịch Mới' }}</h2>
          <p class="text-xs text-gray-500 mt-1">Điền thông tin chi tiết để cấu hình mã giảm giá</p>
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
                  :disabled="isEdit"
                  type="text" 
                  class="w-full pl-4 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none font-bold text-lg text-gray-800 placeholder-gray-300 uppercase tracking-wider" 
                  placeholder="SALE2024"
                >
                <div class="absolute right-3 top-3 text-xs text-gray-400 font-medium">CODE</div>
              </div>
              <p class="text-xs text-gray-500 mt-1.5">Mã này sẽ được học viên nhập khi thanh toán.</p>
            </div>

            <div class="col-span-2 md:col-span-1">
              <label class="block text-sm font-medium text-gray-700 mb-3">Chế độ hiển thị</label>
              <div class="flex bg-gray-100 p-1 rounded-lg">
                <button 
                  @click="form.isVisible = true"
                  class="flex-1 py-2 text-sm font-medium rounded-md transition-all"
                  :class="form.isVisible ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                >
                  Công khai
                </button>
                <button 
                  @click="form.isVisible = false"
                  class="flex-1 py-2 text-sm font-medium rounded-md transition-all"
                  :class="!form.isVisible ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                >
                  Riêng tư (Ẩn)
                </button>
              </div>
              <p class="text-xs text-gray-500 mt-1.5">
                {{ form.isVisible ? 'Học viên sẽ thấy mã này trong danh sách ưu đãi.' : 'Học viên chỉ dùng được khi nhập đúng mã (Code kín).' }}
              </p>
            </div>
          </div>
        </section>

        <hr class="border-gray-100">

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
                  type="number" 
                  class="w-full pl-4 pr-12 py-2.5 bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none font-bold text-gray-800"
                  placeholder="0"
                >
                <div class="absolute right-4 top-2.5 text-gray-500 font-bold">
                  {{ form.discountType === DiscountType.PERCENT ? '%' : 'đ' }}
                </div>
              </div>
            </div>

            <div v-if="form.discountType === DiscountType.PERCENT" class="col-span-2 md:col-span-2">
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Giảm tối đa (Max Cap)</label>
              <div class="relative">
                <input 
                  v-model.number="form.maxDiscountAmount" 
                  type="number" 
                  class="w-full pl-4 pr-12 py-2.5 bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none"
                  placeholder="Để trống nếu không giới hạn"
                >
                <div class="absolute right-4 top-2.5 text-gray-400 text-sm">VNĐ</div>
              </div>
              <p class="text-xs text-gray-500 mt-1">Ví dụ: Giảm 50% nhưng tối đa chỉ 100k.</p>
            </div>
          </div>
        </section>

        <section>
          <h3 class="flex items-center gap-2 text-sm font-bold text-orange-600 uppercase tracking-wide mb-4">
            <Calendar class="w-4 h-4" /> 3. Điều kiện áp dụng
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Đơn hàng tối thiểu</label>
              <div class="relative">
                <input v-model.number="form.minOrderAmount" type="number" class="w-full pl-4 pr-12 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 outline-none" placeholder="0">
                <div class="absolute right-4 top-2.5 text-gray-400 text-sm">VNĐ</div>
              </div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Tổng lượt phát hành</label>
              <input v-model.number="form.usageLimit" type="number" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 outline-none" placeholder="Để trống = Vô hạn">
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Bắt đầu hiệu lực</label>
              <input v-model="form.validFrom" type="datetime-local" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm">
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Hết hiệu lực</label>
              <input v-model="form.validTo" type="datetime-local" class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm">
            </div>
          </div>
        </section>

        <section class="bg-gray-50 p-5 rounded-xl border border-gray-200">
          <h3 class="flex items-center gap-2 text-sm font-bold text-gray-600 uppercase tracking-wide mb-4">
            <ShieldAlert class="w-4 h-4" /> 4. Nâng cao (Tùy chọn)
          </h3>
          
          <div class="space-y-4">
            <label class="flex items-start gap-3 cursor-pointer group">
              <div class="relative flex items-center">
                <input type="checkbox" v-model="form.isNewUserOnly" class="peer sr-only">
                <div class="w-11 h-6 bg-gray-200 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-blue-300 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-blue-600"></div>
              </div>
              <div>
                <span class="text-sm font-medium text-gray-800 group-hover:text-blue-600 transition-colors">Chỉ dành cho khách hàng mới</span>
                <p class="text-xs text-gray-500 mt-0.5">Voucher chỉ áp dụng cho tài khoản chưa từng thanh toán đơn hàng nào.</p>
              </div>
            </label>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1.5">Giới hạn Email (Domain)</label>
              <input 
                v-model="form.allowedEmailDomains" 
                type="text" 
                class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-gray-400 outline-none" 
                placeholder="VD: @fpt.edu.vn, @gmail.com"
              >
              <p class="text-xs text-gray-500 mt-1.5">Nhập các đuôi email cách nhau bởi dấu phẩy. Để trống nếu áp dụng cho tất cả.</p>
            </div>
          </div>
        </section>

      </div>

      <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 rounded-b-2xl flex justify-end gap-3">
        <button 
          @click="$emit('close')" 
          class="px-5 py-2.5 text-gray-600 font-medium bg-white border border-gray-200 rounded-lg hover:bg-gray-100 transition-colors"
        >
          Hủy bỏ
        </button>

        <button 
          v-if="!isEdit"
          v-permission="'VOUCHER_CREATE'"
          @click="handleSubmit" 
          :disabled="isSubmitting" 
          class="px-6 py-2.5 text-white font-bold bg-blue-600 rounded-lg hover:bg-blue-700 shadow-lg shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
        >
          <span v-if="isSubmitting" class="animate-spin w-4 h-4 border-2 border-white border-t-transparent rounded-full"></span>
          Tạo Chiến Dịch
        </button>

        <button 
          v-if="isEdit"
          v-permission="'VOUCHER_UPDATE'"
          @click="handleSubmit" 
          :disabled="isSubmitting" 
          class="px-6 py-2.5 text-white font-bold bg-blue-600 rounded-lg hover:bg-blue-700 shadow-lg shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
        >
          <span v-if="isSubmitting" class="animate-spin w-4 h-4 border-2 border-white border-t-transparent rounded-full"></span>
          Cập Nhật Voucher
        </button>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Custom Scrollbar cho đẹp */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1; 
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1; 
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8; 
}

/* Animation nhẹ nhàng */
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in-up {
  animation: fadeInUp 0.3s ease-out;
}
</style>