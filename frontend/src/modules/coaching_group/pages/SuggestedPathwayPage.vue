<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8">
    <div class="max-w-5xl mx-auto">
      
      <div class="text-center mb-12 animate-fade-in">
        <div class="inline-flex items-center justify-center p-3 bg-indigo-100 rounded-full mb-4">
          <el-icon class="text-indigo-600 text-3xl"><MagicStick /></el-icon>
        </div>
        <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 tracking-tight">
          Lộ trình dành riêng cho bạn
        </h1>
        <p class="mt-4 text-lg text-gray-500 max-w-2xl mx-auto">
          Dựa trên bài khảo sát, AI của chúng tôi đã phân tích và thiết kế lộ trình các lớp học giúp bạn phát huy tối đa điểm mạnh của mình.
        </p>
      </div>

      <div v-if="store.loadingSuggested" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <el-skeleton animated v-for="i in 3" :key="i">
          <template #template>
            <div class="h-64 bg-white rounded-2xl p-5 shadow-sm"></div>
          </template>
        </el-skeleton>
      </div>

      <div v-else-if="store.suggestedPathways.length === 0" class="text-center py-20 bg-white rounded-2xl shadow-sm">
        <el-icon class="text-6xl text-gray-300 mb-4"><Box /></el-icon>
        <h3 class="text-xl font-bold text-gray-700">Chưa có lộ trình phù hợp</h3>
        <p class="text-gray-500 mt-2">Hãy thử làm lại bài khảo sát để hệ thống tìm kiếm tốt hơn.</p>
        <el-button type="primary" class="mt-4" @click="$router.push('/enrollment/coaching-group/orientation')">
          Làm lại khảo sát
        </el-button>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div 
          v-for="pathway in store.suggestedPathways" 
          :key="pathway.blueprintId" 
          class="bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 overflow-hidden flex flex-col group border border-gray-100 relative"
        >
          <div class="absolute top-4 right-4 z-10 bg-white/90 backdrop-blur-sm px-3 py-1 rounded-full text-sm font-bold shadow-sm flex items-center gap-1"
               :class="pathway.matchScore >= 90 ? 'text-green-600' : 'text-orange-500'">
            <el-icon><StarFilled /></el-icon> {{ pathway.matchScore }}% Phù hợp
          </div>

          <div class="h-40 bg-gradient-to-br from-indigo-500 to-purple-600 relative overflow-hidden">
            <div class="absolute inset-0 bg-black/20 group-hover:bg-transparent transition-all"></div>
            </div>

          <div class="p-6 flex-1 flex flex-col">
            <h3 class="text-xl font-bold text-gray-900 line-clamp-2 mb-2 group-hover:text-indigo-600 transition-colors">
              {{ pathway.name }}
            </h3>
            
            <div class="flex flex-wrap gap-2 mb-4">
              <el-tag 
                v-for="tag in pathway.matchedTags" 
                :key="tag" 
                size="small" 
                effect="light"
                class="font-medium bg-indigo-50 text-indigo-700 border-indigo-100"
              >
                #{{ tag }}
              </el-tag>
            </div>

            <div class="mt-auto pt-4 border-t border-gray-100 flex items-center justify-between">
              <div class="text-lg font-black text-indigo-600">
                {{ formatCurrency(pathway.defaultPrice) }}
              </div>
              <el-button type="primary" round @click="goToBooking(pathway.blueprintId!)">
                Đăng ký <el-icon class="ml-1"><Right /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { MagicStick, Box, StarFilled, Right } from '@element-plus/icons-vue';

const router = useRouter();
const store = useCoachingGroupStore();

onMounted(() => {
  store.fetchSuggestedPathways();
});

const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const goToBooking = (pathwayId: number) => {
  // Trỏ về trang Đặt cọc (PathwayBookingPage)
  router.push(`/enrollment/coaching-group/booking/${pathwayId}`);
};
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;  
  overflow: hidden;
}
.animate-fade-in {
  animation: fadeIn 0.6s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>