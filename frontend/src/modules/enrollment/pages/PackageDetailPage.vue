<script setup lang="ts">
import { ref, onMounted, computed, defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import ServiceCard from '../components/ServiceCard.vue';
import { 
  CheckCircle, Users, Calendar, Clock, 
  ArrowRight, ShieldCheck, Zap, BookOpen, Star, 
  Target, Lightbulb, TrendingUp 
} from 'lucide-vue-next';

// Import BookingWizard
const BookingWizard = defineAsyncComponent(() => import('../components/BookingWizard.vue'));

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const packageId = Number(route.params.id);
const selectedClassId = ref<number | null>(null);
const showBookingWizard = ref(false);

onMounted(async () => {
  await store.fetchPackageDetail(packageId);
  
  if (store.packages.length === 0) {
    await store.fetchPackages();
  }

  if (nearestClass.value) {
    selectedClassId.value = nearestClass.value.id;
  }
});

// --- LOGIC ---
const nearestClass = computed(() => {
  const classes = store.currentPackage?.availableClasses || [];
  const openClasses = classes
    .filter(c => c.status === 'OPEN' && c.remainingSlots > 0)
    .sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
  
  return openClasses.length > 0 ? openClasses[0] : null;
});

const relatedPackages = computed(() => {
  return store.packages
    .filter(p => p.id !== packageId)
    .slice(0, 4);
});

// --- ACTIONS ---
const handleRegisterClick = () => {
  if (nearestClass.value) {
    selectedClassId.value = nearestClass.value.id;
  }
  showBookingWizard.value = true;
};

const handleRelatedClick = (id: number) => {
  router.push({ name: 'PackageDetail', params: { id } }).then(() => {
    window.location.reload();
  });
};

// --- FORMATTERS ---
const formatDate = (dateStr: string) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  return `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20 font-sans">
    
    <div v-if="store.isLoading" class="h-screen flex items-center justify-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
    </div>

    <div v-else-if="store.currentPackage">
      
      <div class="bg-white border-b border-gray-200">
        <div class="container mx-auto px-4 py-8">
          <div class="flex flex-col gap-4">
            <div class="flex items-center gap-2">
              <span class="px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-xs font-bold uppercase tracking-wider">
                {{ store.currentPackage.classTypeName }}
              </span>
              <span v-if="nearestClass" class="flex items-center gap-1 text-xs font-bold text-green-600 bg-green-50 px-3 py-1 rounded-full">
                <Zap class="w-3 h-3 fill-current" /> Sắp khai giảng
              </span>
            </div>

            <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 leading-tight">
              {{ store.currentPackage.name }}
            </h1>
            
            <div class="flex items-center gap-6 text-sm text-gray-500">
              <div class="flex items-center gap-1.5">
                <Star class="w-4 h-4 text-orange-400 fill-current" />
                <span class="font-bold text-gray-900">4.9</span> (120 đánh giá)
              </div>
              <div class="flex items-center gap-1.5">
                <Users class="w-4 h-4" />
                <span>Sĩ số giới hạn</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-10">
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">
          
          <div class="lg:col-span-2 space-y-8">
            
            <div class="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
                <BookOpen class="w-5 h-5 text-blue-600" />
                Tổng quan khóa học
              </h3>
              <div class="prose prose-blue max-w-none text-gray-600 leading-relaxed text-justify">
                <p>{{ store.currentPackage.description }}</p>
                <p class="mt-4">
                  Chương trình được xây dựng dựa trên nhu cầu thực tế của thị trường, 
                  tập trung vào việc giải quyết các vấn đề cụ thể mà học viên thường gặp phải. 
                  Nội dung được cập nhật liên tục để đảm bảo tính thời sự và ứng dụng cao.
                </p>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-8">
                <div class="flex items-start gap-3 p-4 bg-blue-50/50 rounded-xl border border-blue-100">
                  <ShieldCheck class="w-6 h-6 text-blue-600 shrink-0" />
                  <div>
                    <h4 class="font-bold text-gray-900 text-sm">Cam kết chất lượng</h4>
                    <p class="text-xs text-gray-500 mt-1">Đảm bảo nắm vững kiến thức nền tảng và kỹ năng thực hành.</p>
                  </div>
                </div>
                <div class="flex items-start gap-3 p-4 bg-green-50/50 rounded-xl border border-green-100">
                  <CheckCircle class="w-6 h-6 text-green-600 shrink-0" />
                  <div>
                    <h4 class="font-bold text-gray-900 text-sm">Chứng nhận hoàn thành</h4>
                    <p class="text-xs text-gray-500 mt-1">Cấp chứng chỉ uy tín sau khi hoàn thành khóa học.</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <Target class="w-5 h-5 text-red-500" />
                Đối tượng phù hợp
              </h3>
              
              <ul class="space-y-4">
                <li class="flex items-start gap-3">
                  <div class="w-6 h-6 rounded-full bg-red-100 flex items-center justify-center shrink-0 mt-0.5">
                    <CheckCircle class="w-4 h-4 text-red-600" />
                  </div>
                  <span class="text-gray-600">Người mới bắt đầu muốn xây dựng nền tảng kiến thức vững chắc.</span>
                </li>
                <li class="flex items-start gap-3">
                  <div class="w-6 h-6 rounded-full bg-red-100 flex items-center justify-center shrink-0 mt-0.5">
                    <CheckCircle class="w-4 h-4 text-red-600" />
                  </div>
                  <span class="text-gray-600">Sinh viên hoặc người đi làm muốn nâng cao kỹ năng để thăng tiến.</span>
                </li>
                <li class="flex items-start gap-3">
                  <div class="w-6 h-6 rounded-full bg-red-100 flex items-center justify-center shrink-0 mt-0.5">
                    <CheckCircle class="w-4 h-4 text-red-600" />
                  </div>
                  <span class="text-gray-600">Bất kỳ ai mong muốn phát triển bản thân và mở rộng mạng lưới quan hệ.</span>
                </li>
              </ul>
            </div>

            <div class="bg-gradient-to-br from-indigo-900 to-blue-900 rounded-2xl p-8 text-white shadow-lg relative overflow-hidden">
              <div class="absolute top-0 right-0 w-64 h-64 bg-white/5 rounded-full blur-3xl -mr-10 -mt-10"></div>
              
              <h3 class="text-xl font-bold mb-6 flex items-center gap-2 relative z-10">
                <Lightbulb class="w-5 h-5 text-yellow-400" />
                Phương pháp đào tạo khác biệt
              </h3>

              <div class="grid grid-cols-1 md:grid-cols-3 gap-6 relative z-10">
                <div class="bg-white/10 backdrop-blur-sm p-4 rounded-xl border border-white/10">
                  <div class="text-2xl font-bold text-yellow-400 mb-2">20%</div>
                  <div class="text-sm font-bold uppercase tracking-wide opacity-80 mb-1">Lý thuyết</div>
                  <p class="text-xs text-blue-100">Cô đọng, trọng tâm, dễ hiểu.</p>
                </div>
                <div class="bg-white/10 backdrop-blur-sm p-4 rounded-xl border border-white/10">
                  <div class="text-2xl font-bold text-green-400 mb-2">70%</div>
                  <div class="text-sm font-bold uppercase tracking-wide opacity-80 mb-1">Thực hành</div>
                  <p class="text-xs text-blue-100">Bài tập thực tế, Case study.</p>
                </div>
                <div class="bg-white/10 backdrop-blur-sm p-4 rounded-xl border border-white/10">
                  <div class="text-2xl font-bold text-pink-400 mb-2">10%</div>
                  <div class="text-sm font-bold uppercase tracking-wide opacity-80 mb-1">Tương tác</div>
                  <p class="text-xs text-blue-100">Q&A, thảo luận nhóm.</p>
                </div>
              </div>
            </div>

          </div>

          <div class="lg:col-span-1">
            <div class="sticky top-24 space-y-6">
              
              <div class="bg-white rounded-2xl p-6 border border-gray-200 shadow-xl shadow-blue-900/5 relative overflow-hidden">
                <div class="absolute top-0 right-0 w-32 h-32 bg-blue-100 rounded-full blur-3xl -mr-16 -mt-16"></div>

                <div class="relative z-10">
                  <div class="text-sm text-gray-500 font-medium mb-1">Học phí ưu đãi</div>
                  <div class="flex items-baseline gap-2 mb-6">
                    <span class="text-4xl font-extrabold text-blue-600">{{ formatCurrency(store.currentPackage.price) }}</span>
                  </div>

                  <div v-if="nearestClass" class="bg-orange-50 border border-orange-100 rounded-xl p-4 mb-6">
                    <div class="flex items-center gap-2 text-orange-700 font-bold text-sm mb-2 uppercase">
                      <Zap class="w-4 h-4 fill-current" /> Khai giảng sớm nhất
                    </div>
                    <div class="flex justify-between items-center text-gray-700 text-sm">
                      <div class="flex items-center gap-2">
                        <Calendar class="w-4 h-4 text-gray-400" />
                        <span class="font-bold">{{ formatDate(nearestClass.startDate) }}</span>
                      </div>
                      <div class="w-px h-4 bg-orange-200"></div>
                      <div class="flex items-center gap-2">
                        <Clock class="w-4 h-4 text-gray-400" />
                        <span>{{ nearestClass.scheduleTime || '19:30 - 21:00' }}</span>
                      </div>
                    </div>
                  </div>

                  <button 
                    @click="handleRegisterClick"
                    class="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-600/30 transition-all flex items-center justify-center gap-2 group mb-4"
                  >
                    Đăng ký ngay <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
                  </button>

                  <div class="flex items-center justify-center gap-2 text-xs text-gray-500">
                    <TrendingUp class="w-3 h-3 text-green-500" /> 
                    <span>Hơn 500 học viên đã đăng ký tháng này</span>
                  </div>
                </div>
              </div>

              <div class="bg-gray-100 rounded-xl p-5 text-center border border-gray-200">
                <p class="text-sm font-bold text-gray-700 mb-1">Cần tư vấn thêm?</p>
                <p class="text-xs text-gray-500 mb-3">Đội ngũ GoalIn luôn sẵn sàng hỗ trợ bạn chọn khóa học phù hợp nhất.</p>
                <button class="text-blue-600 font-bold text-sm border border-blue-200 bg-white px-4 py-2 rounded-lg w-full hover:bg-blue-50 transition shadow-sm">
                  Chat với tư vấn viên
                </button>
              </div>

            </div>
          </div>

        </div>
      </div>

      <div v-if="relatedPackages.length > 0" class="bg-white border-t border-gray-200 py-16">
        <div class="container mx-auto px-4">
          <div class="flex items-center justify-between mb-8">
            <h2 class="text-2xl font-bold text-gray-900">Khóa học liên quan</h2>
            <button @click="router.push('/enrollment/packages')" class="text-blue-600 font-bold text-sm hover:underline">
              Xem tất cả
            </button>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            <ServiceCard 
              v-for="pkg in relatedPackages"
              :key="pkg.id"
              :pkg="pkg"
              variant="standard" 
              @click-detail="handleRelatedClick(pkg.id)"
            />
          </div>
        </div>
      </div>

      <div class="fixed bottom-0 left-0 w-full bg-white border-t border-gray-200 p-4 lg:hidden shadow-2xl z-50">
        <div class="flex items-center justify-between gap-4">
          <div>
            <div class="text-xs text-gray-500">Học phí</div>
            <div class="text-lg font-bold text-blue-600">{{ formatCurrency(store.currentPackage.price) }}</div>
          </div>
          <button 
            @click="handleRegisterClick"
            class="flex-1 bg-blue-600 text-white font-bold py-3 rounded-xl shadow-lg"
          >
            Đăng ký ngay
          </button>
        </div>
      </div>
      
    </div>

    <BookingWizard 
      v-if="showBookingWizard"
      :isOpen="showBookingWizard"
      :pkg="store.currentPackage"
      :preSelectedClassId="selectedClassId" 
      @close="showBookingWizard = false"
    />

  </div>
</template>