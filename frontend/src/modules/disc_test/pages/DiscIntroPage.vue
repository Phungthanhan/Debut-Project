<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscClientStore } from '../stores/disc.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { 
  Timer, 
  Document, 
  Money, 
  VideoPlay, 
  Check,
  Back 
} from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const store = useDiscClientStore();
const authStore = useAuthStore();

const templateId = Number(route.params.id);

onMounted(() => {
  if (templateId) {
    store.fetchTemplateDetail(templateId);
  }
});

// Format tiền tệ
const formattedPrice = computed(() => {
  const price = store.currentTemplate?.price || 0;
  if (price === 0) return 'Miễn phí';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
});

// Xử lý nút Bắt đầu
const handleStart = async () => {
  // 1. Check Login
  if (!authStore.accessToken) { 
    const currentPath = route.fullPath;
    router.push({ path: '/auth/login', query: { redirect: currentPath } });
    return;
  }

  // 2. Gọi API tạo session
  const sessionId = await store.startTestSession(templateId);
  
  // 3. Chuyển trang (Logic chuyển trang đã nằm trong store hoặc xử lý ở đây)
  if (sessionId) {
    router.push({ name: 'DiscExam', params: { sessionId } });
  }
};
</script>

<template>
  <div class="min-h-screen bg-white">
    <div v-if="store.loading" class="container mx-auto px-4 py-10 max-w-5xl">
      <el-skeleton animated>
        <template #template>
          <el-skeleton-item variant="rect" style="width: 100%; height: 200px; margin-bottom: 20px" />
          <el-skeleton-item variant="h1" style="width: 50%" />
          <el-skeleton-item variant="text" style="margin-top: 10px;" />
          <el-skeleton-item variant="text" />
        </template>
      </el-skeleton>
    </div>

    <div v-else-if="store.currentTemplate" class="pb-20">
      
      <div class="bg-gradient-to-br from-[#002140] to-[#004e92] text-white py-16 relative overflow-hidden">
        <div class="absolute top-0 right-0 opacity-10 transform translate-x-1/4 -translate-y-1/4">
          <svg width="400" height="400" viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
            <path fill="#FFFFFF" d="M44.7,-76.4C58.9,-69.2,71.8,-59.1,81.6,-46.6C91.4,-34.1,98.1,-19.2,95.8,-4.9C93.5,9.4,82.2,23.1,70.8,34.2C59.4,45.3,47.9,53.8,36.2,60.8C24.5,67.8,12.6,73.4,-0.6,74.4C-13.8,75.4,-29.3,71.8,-42.6,63.9C-55.9,56,-67,43.8,-74.6,29.8C-82.2,15.8,-86.3,0,-83.4,-14.3C-80.5,-28.6,-70.6,-41.4,-58.5,-49.6C-46.4,-57.8,-32.1,-61.4,-18.6,-64.8C-5.1,-68.2,7.6,-71.4,20.5,-73.4C33.4,-75.4,46.5,-76.2,44.7,-76.4Z" transform="translate(100 100)" />
          </svg>
        </div>

        <div class="container mx-auto px-4 max-w-5xl relative z-10">
          <el-button 
            link 
            class="!text-gray-300 hover:!text-white mb-6 pl-0" 
            @click="router.push('/disc/library')"
          >
            <el-icon class="mr-1"><Back /></el-icon> Quay lại thư viện
          </el-button>

          <div class="flex flex-col md:flex-row gap-8 items-start">
            <div class="flex-1">
              <span class="inline-block px-3 py-1 bg-white/20 rounded-full text-xs font-bold mb-4 tracking-wide text-yellow-300">
                RECOMMENDED
              </span>
              <h1 class="text-3xl md:text-5xl font-bold mb-4 leading-tight">
                {{ store.currentTemplate.title }}
              </h1>
              <p class="text-gray-200 text-lg mb-8 max-w-2xl leading-relaxed">
                {{ store.currentTemplate.description }}
              </p>
              
              <div class="flex flex-wrap gap-4">
                <el-button 
                  type="primary" 
                  size="large" 
                  class="!px-8 !h-12 !text-lg !font-bold !rounded-full shadow-lg hover:shadow-xl transition-all"
                  :loading="store.submitting"
                  @click="handleStart"
                >
                  <el-icon class="mr-2"><VideoPlay /></el-icon>
                  {{ authStore.accessToken ? 'Bắt đầu làm bài ngay' : 'Đăng nhập để làm bài' }}
                </el-button>
                <div class="flex items-center text-white/80 text-sm ml-2">
                  <el-icon class="mr-1"><Check /></el-icon> Kết quả chính xác 99%
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="border-b bg-white sticky top-[60px] z-40 shadow-sm">
        <div class="container mx-auto px-4 max-w-5xl py-4 flex flex-wrap justify-around md:justify-start md:gap-12">
          
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-blue-50 flex items-center justify-center text-blue-600">
              <el-icon size="20"><Document /></el-icon>
            </div>
            <div>
              <div class="text-xs text-gray-500 uppercase font-bold">Số câu hỏi</div>
              <div class="font-bold text-gray-800">{{ store.currentTemplate.totalQuestions || 24 }} câu</div>
            </div>
          </div>

          <div class="flex items-center gap-3">
             <div class="w-10 h-10 rounded-full bg-orange-50 flex items-center justify-center text-orange-600">
              <el-icon size="20"><Timer /></el-icon>
            </div>
            <div>
              <div class="text-xs text-gray-500 uppercase font-bold">Thời gian</div>
              <div class="font-bold text-gray-800">{{ store.currentTemplate.estimatedDuration || 15 }} phút</div>
            </div>
          </div>

          <div class="flex items-center gap-3">
             <div class="w-10 h-10 rounded-full bg-green-50 flex items-center justify-center text-green-600">
              <el-icon size="20"><Money /></el-icon>
            </div>
            <div>
              <div class="text-xs text-gray-500 uppercase font-bold">Chi phí</div>
              <div class="font-bold text-green-600">{{ formattedPrice }}</div>
            </div>
          </div>

        </div>
      </div>

      <div class="container mx-auto px-4 max-w-5xl py-12 grid grid-cols-1 md:grid-cols-3 gap-8">
        <div class="md:col-span-2 space-y-8">
          <section>
            <h2 class="text-2xl font-bold text-gray-800 mb-4">Về bài trắc nghiệm này</h2>
            <div class="prose text-gray-600 leading-relaxed">
              <p>
                DISC là công cụ đánh giá hành vi cá nhân được sử dụng rộng rãi nhất trên thế giới. 
                Bài test này sẽ giúp bạn hiểu rõ phong cách làm việc, cách giao tiếp và xu hướng hành vi của mình.
              </p>
              <ul class="list-disc pl-5 mt-4 space-y-2">
                <li>Khám phá điểm mạnh và điểm yếu tiềm ẩn.</li>
                <li>Cải thiện kỹ năng giao tiếp và làm việc nhóm.</li>
                <li>Định hướng nghề nghiệp phù hợp với tính cách.</li>
              </ul>
              <div v-if="store.currentTemplate.fullDescription" v-html="store.currentTemplate.fullDescription" class="mt-4"></div>
            </div>
          </section>

          <section class="bg-blue-50 p-6 rounded-xl border border-blue-100">
            <h3 class="font-bold text-blue-800 mb-2">Lưu ý trước khi làm bài:</h3>
            <ul class="space-y-2 text-sm text-blue-700">
              <li class="flex items-start gap-2">
                <el-icon class="mt-1"><Check /></el-icon> 
                Hãy trả lời trung thực nhất với phản ứng tự nhiên của bạn.
              </li>
              <li class="flex items-start gap-2">
                <el-icon class="mt-1"><Check /></el-icon> 
                Không có câu trả lời đúng hay sai, chỉ có sự khác biệt về phong cách.
              </li>
              <li class="flex items-start gap-2">
                <el-icon class="mt-1"><Check /></el-icon> 
                Đảm bảo đường truyền mạng ổn định để không bị gián đoạn.
              </li>
            </ul>
          </section>
        </div>

        <div class="hidden md:block">
          <div class="sticky top-32 bg-white border rounded-xl p-6 shadow-sm">
            <h3 class="text-lg font-bold text-gray-800 mb-4">Sẵn sàng chưa?</h3>
            <p class="text-sm text-gray-500 mb-6">
              Hơn 10,000 người đã tham gia bài test này để thấu hiểu bản thân.
            </p>
            <el-button 
              type="primary" 
              class="w-full !h-10 !font-bold" 
              :loading="store.submitting"
              @click="handleStart"
            >
              Làm bài ngay
            </el-button>
          </div>
        </div>
      </div>

    </div>

    <div v-else class="py-20 text-center">
       <el-empty description="Không tìm thấy bài test này" />
       <el-button @click="router.push('/disc/library')">Về danh sách</el-button>
    </div>
  </div>
</template>

<style scoped>
/* CSS cho phần content HTML nếu có */
.prose h3 {
  font-size: 1.25rem;
  font-weight: 600;
  margin-top: 1.5rem;
  margin-bottom: 0.5rem;
}
.prose p {
  margin-bottom: 1rem;
}
</style>