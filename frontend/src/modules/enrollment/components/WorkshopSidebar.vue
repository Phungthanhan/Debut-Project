<script setup lang="ts">
import { Video, ArrowRight, ShieldCheck, Share2 } from 'lucide-vue-next';
import { computed } from 'vue';

const props = defineProps<{
  workshopInfo: any;
  classStatus: string;
  isAlreadyRegistered: boolean;
  classTerm?: any;     
  isAgreed?: boolean;
}>();

// 2. Khai báo emits TRƯỚC
const emit = defineEmits(['register', 'share', 'join', 'update:isAgreed', 'open-terms']);

// 3. Khai báo computed SAU KHI ĐÃ CÓ PROPS
const isTimeToLearn = computed(() => {
  if (!props.workshopInfo?.startDate) return false;
  return new Date(props.workshopInfo.startDate).getTime() <= Date.now();
});

// Formatters cục bộ an toàn (chống null)
const formatPrice = (val: number) => {
  if (!val || val === 0) return 'Miễn phí';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return 'Đang cập nhật';
  return `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const formatTime = (dateStr: string) => {
  if (!dateStr) return '19:00';
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return '19:00';
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')}`;
};
</script>

<template>
  <div class="sticky top-24">
    <div class="bg-white rounded-2xl shadow-xl shadow-blue-900/5 border border-gray-100 p-6 overflow-hidden relative">
      <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-blue-500 to-orange-500"></div>
      
      <h3 class="font-bold text-gray-900 mb-4">Thông tin đăng ký</h3>
      
      <div class="space-y-4 mb-6">
        <div class="flex justify-between items-center py-3 border-b border-gray-50">
          <span class="text-gray-500 text-sm">Thời gian</span>
          <span class="font-bold text-gray-900 text-sm">
            {{ formatTime(workshopInfo?.startDate) }} - {{ formatDate(workshopInfo?.startDate) }}
          </span>
        </div>
        <div class="flex justify-between items-center py-3 border-b border-gray-50">
          <span class="text-gray-500 text-sm">Nền tảng</span>
          <span class="font-bold text-gray-900 text-sm flex items-center gap-1">
            <Video class="w-4 h-4 text-blue-500" /> {{ workshopInfo?.platform || 'Online' }}
          </span>
        </div>
        <div class="flex justify-between items-center py-3 border-b border-gray-50">
          <span class="text-gray-500 text-sm">Số lượng</span>
          <span class="font-bold text-orange-600 text-sm">Sĩ số giới hạn</span>
        </div>
      </div>

      <div class="text-center mb-6">
        <div class="text-3xl font-extrabold text-blue-700">
          {{ formatPrice(workshopInfo?.price) }}
        </div>
      </div>

      <div v-if="classTerm && !isAlreadyRegistered && classStatus === 'open'" class="mb-4 flex items-start gap-3 p-3 bg-orange-50 rounded-xl border border-orange-100 transition-all" :class="{'ring-2 ring-red-400': !isAgreed}">
        <div class="flex items-center h-5 mt-0.5">
          <input 
            type="checkbox" 
            :checked="isAgreed"
            @change="emit('update:isAgreed', ($event.target as HTMLInputElement).checked)"
            class="w-4 h-4 text-orange-600 bg-white border-gray-300 rounded focus:ring-orange-500 cursor-pointer"
          >
        </div>
        <div class="text-xs text-gray-700">
          Tôi đồng ý với 
          <button @click.prevent="emit('open-terms')" class="text-orange-600 font-bold hover:underline inline-flex items-center gap-1">
            Điều khoản & Nội quy
          </button>
        </div>
      </div>

      <button 
        @click="emit('register')"
        :disabled="classStatus !== 'open' || isAlreadyRegistered || !workshopInfo?.classId"
        class="w-full bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-bold py-4 rounded-xl shadow-lg transition-all flex items-center justify-center gap-2 group mb-3 disabled:opacity-70 disabled:cursor-not-allowed"
      >
        {{ isAlreadyRegistered ? 'Đã đăng ký tham gia' : (!workshopInfo?.classId ? 'Sắp mở cổng đăng ký' : (classStatus === 'expired' ? 'Sự kiện đã kết thúc' : (classStatus === 'full' ? 'Đã hết chỗ' : 'Đăng ký tham gia ngay'))) }}
        <ArrowRight v-if="classStatus === 'open' && !isAlreadyRegistered && workshopInfo?.classId" class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
      </button>

      <button 
        @click="emit('share')" 
        class="w-full bg-white border border-gray-200 text-gray-700 hover:bg-gray-50 font-bold py-3 rounded-xl transition flex items-center justify-center gap-2"
      >
        <Share2 class="w-4 h-4" /> Chia sẻ sự kiện
      </button>

      <p class="text-xs text-center text-gray-400 mt-5">
        <ShieldCheck class="w-3 h-3 inline-block mb-0.5" /> Thông tin của bạn được bảo mật 100%
      </p>
    </div>
  </div>
</template>