<script setup lang="ts">
import { Calendar, Clock, ArrowRight, Zap, TrendingUp, MessageSquare } from 'lucide-vue-next';

const props = defineProps<{
  packageInfo: any;
  nearestClass: any;
  hasAvailableClasses: boolean;
}>();

const emit = defineEmits(['register', 'chat']);

const formatCurrency = (val: number | undefined) => {
  if (val === undefined || val === null) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const formatDate = (dateStr: string | null) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  return isNaN(d.getTime()) ? 'Đang cập nhật' : `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};
</script>

<template>
  <div class="sticky top-24 space-y-6">
    
    <div class="bg-white rounded-2xl p-6 border border-gray-200 shadow-xl shadow-blue-900/5 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-blue-100 rounded-full blur-3xl -mr-16 -mt-16"></div>

      <div class="relative z-10">
        <div class="text-sm text-gray-500 font-medium mb-1">Học phí ưu đãi</div>
        <div class="flex items-baseline gap-2 mb-6">
          <span class="text-4xl font-extrabold text-blue-600">{{ formatCurrency(packageInfo?.price) }}</span>
        </div>

        <div v-if="nearestClass" class="bg-orange-50 border border-orange-100 rounded-xl p-4 mb-6">
          <div class="flex items-center gap-2 text-orange-700 font-bold text-sm mb-2 uppercase">
            <Zap class="w-4 h-4 fill-current" /> Lớp khai giảng sớm nhất
          </div>
          <div class="flex justify-between items-center text-gray-700 text-sm">
            <div class="flex items-center gap-2">
              <Calendar class="w-4 h-4 text-gray-400" />
              <span class="font-bold">{{ formatDate(nearestClass.startDate) }}</span>
            </div>
            <div class="w-px h-4 bg-orange-200"></div>
            <div class="flex items-center gap-2">
              <Clock class="w-4 h-4 text-gray-400" />
              <span>{{ nearestClass.scheduleTime || 'Đang cập nhật' }}</span>
            </div>
          </div>
          <div class="mt-2 text-xs text-orange-600 flex items-center gap-1 font-medium">
             <span>Sĩ số: {{ nearestClass.capacity || 0 }}</span>
             <span class="mx-1">•</span>
             <span>Còn trống: <strong class="font-bold">{{ nearestClass.remainingSlots || 0 }}</strong></span>
          </div>
        </div>

        <button 
          @click="emit('register')"
          :disabled="!hasAvailableClasses"
          :class="hasAvailableClasses ? 'bg-blue-600 hover:bg-blue-700 shadow-blue-600/30' : 'bg-gray-200 text-gray-500 cursor-not-allowed'"
          class="w-full text-white font-bold py-4 rounded-xl shadow-lg transition-all flex items-center justify-center gap-2 group mb-4"
        >
          {{ hasAvailableClasses ? 'Đăng ký ngay' : 'Đang cập nhật lịch học' }}
          <ArrowRight v-if="hasAvailableClasses" class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
        </button>

        <div class="flex items-center justify-center gap-2 text-xs text-gray-500">
          <TrendingUp class="w-3 h-3 text-green-500" /> 
          <span v-if="(packageInfo?.totalEnrolled || 0) > 0">Hơn {{ packageInfo.totalEnrolled }} học viên đã tham gia</span>
          <span v-else>Khóa học Mới - Nhanh tay đăng ký!</span>
        </div>
      </div>
    </div>

    <div class="bg-gray-100 rounded-xl p-5 text-center border border-gray-200">
      <p class="text-sm font-bold text-gray-700 mb-1">Cần tư vấn thêm?</p>
      <p class="text-xs text-gray-500 mb-4">Đội ngũ GoalIn luôn sẵn sàng hỗ trợ bạn chọn khóa học phù hợp nhất.</p>
      <button 
        @click="emit('chat')" 
        class="text-blue-600 font-bold text-sm border border-blue-200 bg-white px-4 py-2.5 rounded-lg w-full hover:bg-blue-50 transition shadow-sm flex items-center justify-center gap-2"
      >
        <MessageSquare class="w-4 h-4" /> Chat với tư vấn viên
      </button>
    </div>

  </div>
</template>