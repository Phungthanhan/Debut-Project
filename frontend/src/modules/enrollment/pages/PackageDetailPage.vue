<script setup lang="ts">
import { ref, onMounted, computed, defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import ServiceCard from '../components/ServiceCard.vue';
import { ElMessage } from 'element-plus';
import { 
  CheckCircle, Users, Clock, ShieldCheck, Zap, 
  BookOpen, Star, Target, Lightbulb, Map, ListChecks, GraduationCap
} from 'lucide-vue-next';
import { TermService } from '@/modules/terms/service/term.service';
import { Check } from '@element-plus/icons-vue'; // Import icon Check cho nút đồng ý
import PackageSidebar from '../components/PackageSidebar.vue';
import { formatCurrency } from '@/shared/utils/format';

const BookingWizard = defineAsyncComponent(() => import('../components/BookingWizard.vue'));

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const packageId = Number(route.params.id);
const selectedClassId = ref<number | null>(null);
const showBookingWizard = ref(false);
const classTerm = ref<any>(null);
const isAgreed = ref(false);
const showTermDialog = ref(false);
const submittingTerm = ref(false);

const fetchClassTerm = async (id: number) => {
  try {
    const res: any = await TermService.getActiveTerm('CLASS', id);
    if (res.result) {
      classTerm.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi khi tải điều khoản lớp học:", error);
  }
};

onMounted(async () => {
  await store.fetchPackageDetail(packageId);
  if (store.packages.length === 0) {
    await store.fetchPackages();
  }
  
  if (nearestClass.value) {
    selectedClassId.value = nearestClass.value.id;
    // Lấy điều khoản dựa trên ID của lớp học gần nhất
    await fetchClassTerm(nearestClass.value.id);
  }
});

// 🔥 LẤY ĐÚNG DATA PHẲNG (An toàn)
const packageInfo = computed(() => {
  const rawData = store.currentPackage as any;
  if (!rawData) return null;
  return rawData.result ? rawData.result : rawData;
});

const isValidPackage = computed(() => packageInfo.value && packageInfo.value.id);

// Lấy Lớp học có sẵn gần nhất
const nearestClass = computed(() => {
  if (!packageInfo.value || !packageInfo.value.availableClasses) return null;
  const classes = packageInfo.value.availableClasses;
  const openClasses = classes
    .filter((c: any) => c.status === 'OPEN' && (c.remainingSlots || 0) > 0)
    .sort((a: any, b: any) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
  
  return openClasses.length > 0 ? openClasses[0] : null;
});

const hasAvailableClasses = computed(() => nearestClass.value !== null);

const relatedPackages = computed(() => {
  return store.packages.filter(p => p.id !== packageId).slice(0, 4);
});

// Map độ khó từ Enum DB sang Tiếng Việt
const difficultyText = computed(() => {
  const level = packageInfo.value?.difficultyLevel;
  if (level === 'BEGINNER') return 'Cơ Bản';
  if (level === 'INTERMEDIATE') return 'Trung Cấp';
  if (level === 'ADVANCED') return 'Nâng Cao';
  return 'Mọi Trình Độ';
});

// --- ACTIONS ---
const handleRegisterClick = () => {
  if (!hasAvailableClasses.value) {
    ElMessage.warning('Khóa học này hiện đang cập nhật lịch khai giảng mới. Vui lòng quay lại sau!');
    return;
  }
  
  if (nearestClass.value) {
    selectedClassId.value = nearestClass.value.id;
  }
  if (classTerm.value && !isAgreed.value) {
    showTermDialog.value = true;
    return;
  }
  showBookingWizard.value = true;
};

const handleAcceptTerm = async () => {
  try {
    submittingTerm.value = true;
    // Gọi API lưu bằng chứng đã đồng ý
    await TermService.acceptTerm(classTerm.value.id);
    
    isAgreed.value = true;
    showTermDialog.value = false;
    
    // Tự động mở form đăng ký/thanh toán ngay sau khi đồng ý
    showBookingWizard.value = true; 
  } catch (error) {
     ElMessage.error("Có lỗi xảy ra khi xác nhận điều khoản.");
  } finally {
     submittingTerm.value = false;
  }
};
// NÚT CHAT BÁO BẢO TRÌ
const handleChatClick = () => {
  ElMessage.info('Hệ thống Live Chat đang được nâng cấp. Vui lòng liên hệ Hotline: 1900 xxxx để được hỗ trợ nhanh nhất.');
};

const handleRelatedClick = (id: number) => {
  router.push({ name: 'PackageDetail', params: { id } }).then(() => {
    window.location.reload();
  });
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20 font-sans">
    
    <div v-if="store.isLoading" class="h-screen flex items-center justify-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
    </div>

    <div v-else-if="isValidPackage">
      
      <div class="bg-white border-b border-gray-200">
        <div class="container mx-auto px-4 py-8 flex flex-col lg:flex-row gap-8 items-center">
          
          <div class="w-full lg:w-1/3 aspect-video rounded-2xl overflow-hidden shadow-md shrink-0">
            <img 
              :src="packageInfo.thumbnailUrl || 'https://images.unsplash.com/photo-1523240795612-9a054b0db644?q=80&w=800'" 
              class="w-full h-full object-cover"
            />
          </div>

          <div class="flex-1 flex flex-col gap-4">
            <div class="flex flex-wrap items-center gap-2">
              <span class="px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-xs font-bold uppercase tracking-wider">
                {{ packageInfo.classTypeName !== 'N/A' ? packageInfo.classTypeName : 'Khóa Học Chuyên Sâu' }}
              </span>
              <span class="px-3 py-1 border border-gray-200 text-gray-600 rounded-full text-xs font-bold uppercase">
                Mức độ: {{ difficultyText }}
              </span>
              <span v-if="nearestClass" class="flex items-center gap-1 text-xs font-bold text-green-600 bg-green-50 px-3 py-1 rounded-full">
                <Zap class="w-3 h-3 fill-current" /> Sắp khai giảng
              </span>
            </div>

            <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 leading-tight">
              {{ packageInfo.name }}
            </h1>
            
            <div class="flex items-center gap-6 text-sm text-gray-500">
              <div class="flex items-center gap-1.5">
                <Star class="w-4 h-4 text-orange-400 fill-current" />
                <span class="font-bold text-gray-900">4.9</span> (120 đánh giá)
              </div>
              <div class="flex items-center gap-1.5">
                <Users class="w-4 h-4" />
                <span>{{ packageInfo.targetStudentCount ? `Tối đa ${packageInfo.targetStudentCount} HV` : 'Sĩ số giới hạn' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-10">
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-10">
          
          <div class="lg:col-span-8 space-y-8">
            
            <div class="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
                <BookOpen class="w-5 h-5 text-blue-600" />
                Tổng quan khóa học
              </h3>
              <div class="prose prose-blue max-w-none text-gray-600 leading-relaxed text-justify">
                <p>{{ packageInfo.description || 'Chương trình được thiết kế bài bản, tập trung vào thực chiến giúp bạn nắm vững kiến thức ngay tại lớp.' }}</p>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-8">
                <div class="flex items-start gap-3 p-4 bg-blue-50/50 rounded-xl border border-blue-100">
                  <ShieldCheck class="w-6 h-6 text-blue-600 shrink-0" />
                  <div>
                    <h4 class="font-bold text-gray-900 text-sm">Cam kết chất lượng</h4>
                    <p class="text-xs text-gray-500 mt-1">Đảm bảo nắm vững nền tảng và kỹ năng thực hành.</p>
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

            <div v-if="packageInfo.topMentors && packageInfo.topMentors.length > 0" class="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <GraduationCap class="w-5 h-5 text-indigo-600" />
                Đội ngũ Mentor Đồng hành
              </h3>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div v-for="mentor in packageInfo.topMentors" :key="mentor.id" class="flex items-center gap-4 p-4 border border-gray-100 rounded-xl bg-gray-50">
                  <div class="w-12 h-12 rounded-full bg-indigo-100 overflow-hidden border-2 border-white shadow-sm shrink-0 flex items-center justify-center">
                     <img v-if="mentor.avatarUrl" :src="mentor.avatarUrl" class="w-full h-full object-cover" />
                     <span v-else class="text-indigo-600 font-bold text-lg">{{ mentor.fullName.charAt(0) }}</span>
                  </div>
                  <div>
                    <div class="font-bold text-gray-900 text-sm">{{ mentor.fullName }}</div>
                    <div class="text-xs text-gray-500 mt-0.5 flex items-center gap-1">
                      <Star class="w-3 h-3 text-orange-400 fill-current" /> {{ mentor.ratingAvg || '5.0' }}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="bg-blue-50/50 rounded-2xl p-8 border border-blue-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <ListChecks class="w-5 h-5 text-blue-600" />
                Sau khóa học, bạn sẽ đạt được:
              </h3>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="flex items-start gap-3 bg-white p-4 rounded-xl shadow-sm border border-gray-100">
                  <CheckCircle class="w-5 h-5 text-green-500 shrink-0 mt-0.5" />
                  <span class="text-sm text-gray-700 font-medium">Nắm vững kiến thức nền tảng và tư duy cốt lõi của ngành.</span>
                </div>
                <div class="flex items-start gap-3 bg-white p-4 rounded-xl shadow-sm border border-gray-100">
                  <CheckCircle class="w-5 h-5 text-green-500 shrink-0 mt-0.5" />
                  <span class="text-sm text-gray-700 font-medium">Thực chiến trên case study thực tế, làm được việc ngay.</span>
                </div>
              </div>
            </div>

            <div class="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm">
              <h3 class="text-xl font-bold text-gray-900 mb-8 flex items-center gap-2">
                <Map class="w-5 h-5 text-orange-500" />
                Lộ trình học tập chi tiết
              </h3>
              
              <div class="space-y-6 relative before:absolute before:inset-0 before:ml-5 before:-translate-x-px md:before:mx-auto md:before:translate-x-0 before:h-full before:w-0.5 before:bg-gradient-to-b before:from-transparent before:via-gray-200 before:to-transparent">
                <div class="relative flex items-center justify-between md:justify-normal md:odd:flex-row-reverse group is-active">
                  <div class="flex items-center justify-center w-10 h-10 rounded-full border-4 border-white bg-blue-500 text-white font-bold shrink-0 md:order-1 md:group-odd:-translate-x-1/2 md:group-even:translate-x-1/2 shadow-sm relative z-10">1</div>
                  <div class="w-[calc(100%-4rem)] md:w-[calc(50%-2.5rem)] p-5 rounded-xl bg-gray-50 border border-gray-100 shadow-sm">
                    <div class="text-xs font-bold text-blue-600 uppercase mb-1">Giai đoạn 1</div>
                    <h4 class="font-bold text-gray-900 text-lg mb-2">Đánh giá năng lực</h4>
                    <p class="text-sm text-gray-600">Thực hiện bài test đầu vào để Mentor hiểu rõ điểm mạnh và điểm yếu cốt lõi của bạn.</p>
                  </div>
                </div>
                <div class="relative flex items-center justify-between md:justify-normal md:odd:flex-row-reverse group">
                  <div class="flex items-center justify-center w-10 h-10 rounded-full border-4 border-white bg-orange-500 text-white font-bold shrink-0 md:order-1 md:group-odd:-translate-x-1/2 md:group-even:translate-x-1/2 shadow-sm relative z-10">2</div>
                  <div class="w-[calc(100%-4rem)] md:w-[calc(50%-2.5rem)] p-5 rounded-xl bg-gray-50 border border-gray-100 shadow-sm">
                    <div class="text-xs font-bold text-orange-600 uppercase mb-1">Giai đoạn 2</div>
                    <h4 class="font-bold text-gray-900 text-lg mb-2">Học tập & Tương tác</h4>
                    <p class="text-sm text-gray-600">Tham gia các buổi học tương tác trực tiếp. Thực hành các case study và giải quyết vấn đề.</p>
                  </div>
                </div>
              </div>
            </div>

          </div>

          <div class="lg:col-span-4">
             <PackageSidebar 
               :packageInfo="packageInfo"
               :nearestClass="nearestClass"
               :hasAvailableClasses="hasAvailableClasses"
               @register="handleRegisterClick"
               @chat="handleChatClick"
             />
          </div>

        </div>
      </div>

      <div v-if="relatedPackages.length > 0" class="bg-white border-t border-gray-200 py-16">
        <div class="container mx-auto px-4">
          <div class="flex items-center justify-between mb-8">
            <h2 class="text-2xl font-bold text-gray-900">Khóa học liên quan</h2>
            <button @click="router.push({ name: 'AllPackages', query: { filter: 'COURSE' } })" class="text-blue-600 font-bold text-sm hover:underline">
              Xem tất cả
            </button>
          </div>
          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            <ServiceCard 
              v-for="pkg in relatedPackages"
              :key="pkg.id"
              :pkg="pkg"
              variant="course" 
              @click-detail="handleRelatedClick(pkg.id)"
            />
          </div>
        </div>
      </div>

      <div class="fixed bottom-0 left-0 w-full bg-white border-t border-gray-200 p-4 lg:hidden shadow-[0_-10px_30px_rgba(0,0,0,0.05)] z-50">
        <div class="flex items-center justify-between gap-4">
          <div>
            <div class="text-xs text-gray-500">Học phí</div>
            <div class="text-lg font-bold text-blue-600">{{ formatCurrency(packageInfo.price) }}</div>
          </div>
          <button 
            @click="handleRegisterClick"
            :disabled="!hasAvailableClasses"
            :class="hasAvailableClasses ? 'bg-blue-600 hover:bg-blue-700' : 'bg-gray-300 text-gray-500 cursor-not-allowed'"
            class="flex-1 text-white font-bold py-3 rounded-xl shadow-lg transition-colors"
          >
            {{ hasAvailableClasses ? 'Đăng ký ngay' : 'Đang cập nhật' }}
          </button>
        </div>
      </div>
      
    </div>

    <div v-else class="h-screen flex flex-col items-center justify-center bg-gray-50">
      <Target class="w-16 h-16 text-gray-300 mb-4" />
      <h3 class="text-xl font-bold text-gray-700">Khóa học không tồn tại</h3>
      <button @click="router.push('/enrollment/packages')" class="mt-4 px-6 py-2 bg-blue-100 text-blue-700 font-bold rounded-xl hover:bg-blue-200">
        Quay lại danh sách
      </button>
    </div>

    <BookingWizard 
      v-if="showBookingWizard"
      :isOpen="showBookingWizard"
      :pkg="packageInfo"
      :preSelectedClassId="selectedClassId" 
      @close="showBookingWizard = false"
    />

  </div>
  
</template>