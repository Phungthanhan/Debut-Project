<script setup lang="ts">
import { ref, onMounted, computed, defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { ElMessageBox, ElMessage } from 'element-plus';
import { 
  Calendar, Clock, MapPin, Users, CheckCircle2, 
  ArrowRight, Mic2, PlayCircle, Share2, AlertCircle, ShieldCheck 
} from 'lucide-vue-next';

// Import Wizard để xử lý thanh toán (nếu có phí)
const BookingWizard = defineAsyncComponent(() => import('../components/BookingWizard.vue'));

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const packageId = Number(route.params.id);
const showBookingWizard = ref(false);

const handleBookingSuccess = async () => {
  showBookingWizard.value = false; // Đóng popup thanh toán
  await ElMessageBox.alert(
    'Chúc mừng! Bạn đã đăng ký giữ chỗ thành công.',
    'Đăng ký thành công',
    { confirmButtonText: 'Vào không gian học tập', type: 'success', center: true }
  );
  // Chuyển hướng đến màn hình My Learning
  router.push('/enrollment/my-learning');
};

// Workshop thường chỉ có 1 lớp duy nhất đang mở (Active)
const targetClass = computed(() => {
  const classes = store.currentPackage?.availableClasses || [];
  // Lấy lớp đầu tiên đang mở
  return classes.find(c => c.status === 'OPEN') || classes[0];
});

const isAlreadyRegistered = computed(() => {
  if (!targetClass.value) return false;
  const pStatus = (targetClass.value as any).participationStatus;
    return !!pStatus && pStatus.toUpperCase() !== 'CANCELLED';
});

// Kiểm tra trạng thái lớp
const classStatus = computed(() => {
  if (!targetClass.value) return 'closed';
  if (targetClass.value.remainingSlots <= 0) return 'full';
  return 'open';
});

// Load data
onMounted(async () => {
  // Gọi action mới chuyên cho Workshop
  await store.fetchWorkshopDetail(packageId);
});

// --- ACTIONS ---
const handleRegister = async () => {
  if (!targetClass.value) return;

  // 🔥 CASE 1: MIỄN PHÍ -> ĐĂNG KÝ LUÔN (Bypass Wizard)
  if (store.currentPackage?.price === 0) {
    try {
      await ElMessageBox.confirm(
        'Bạn có chắc chắn muốn đăng ký tham gia Workshop này? (Miễn phí)',
        'Xác nhận đăng ký',
        {
          confirmButtonText: 'Đăng ký ngay',
          cancelButtonText: 'Để sau',
          type: 'info',
          center: true
        }
      );

      // Gọi API đăng ký
      const result = await store.registerClass(targetClass.value.id);
      
      // Bỏ check "result.status === 'SUCCESS'" khắt khe, chỉ cần API không văng lỗi (catch) là thành công
      if (result) {
         await ElMessageBox.alert(
            'Chúc mừng! Bạn đã đăng ký thành công. Thông tin lớp học và link Google Meet đã được gửi vào email.',
            'Đăng ký thành công',
            { confirmButtonText: 'Vào lớp học ngay', type: 'success', center: true }
         );
         // Chuyển hướng chính xác về đường dẫn bạn yêu cầu
         router.push('/enrollment/my-learning');
      }

    } catch (e: any) {
       if (e !== 'cancel') {
          console.error(e);
          ElMessage.error('Đăng ký thất bại, vui lòng thử lại!');
       }
    }
    return;
  }

  // 🔥 CASE 2: CÓ PHÍ -> MỞ WIZARD ĐỂ THANH TOÁN
  showBookingWizard.value = true;
};

// Formatters
const formatPrice = (val: number) => {
  if (!val || val === 0) return 'Miễn phí';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  return `${d.getDate()} tháng ${d.getMonth() + 1}, ${d.getFullYear()}`;
};

const formatTime = (dateStr: string) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')}`;
};
</script>

<template>
  <div class="min-h-screen bg-white font-sans pb-20">
    
    <div v-if="store.isLoading" class="h-screen flex items-center justify-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-orange-500"></div>
    </div>

    <div v-else-if="store.currentPackage && targetClass">
      
      <div class="relative bg-[#0f172a] text-white overflow-hidden">
        <div class="absolute top-0 right-0 w-[600px] h-[600px] bg-blue-600/20 rounded-full blur-3xl -mr-32 -mt-32"></div>
        <div class="absolute bottom-0 left-0 w-[500px] h-[500px] bg-orange-500/10 rounded-full blur-3xl -ml-20 -mb-20"></div>

        <div class="container mx-auto px-4 py-16 relative z-10">
          <div class="flex flex-col lg:flex-row gap-12 items-center">
            
            <div class="flex-1 space-y-6">
              <div class="flex items-center gap-3">
                <span class="bg-orange-500 text-white text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wider animate-pulse">
                  Live Workshop
                </span>
                <span v-if="classStatus === 'open'" class="bg-green-500/20 text-green-400 border border-green-500/30 text-xs font-bold px-3 py-1 rounded-full flex items-center gap-1">
                  <span class="w-2 h-2 rounded-full bg-green-500"></span> Đang mở đăng ký
                </span>
                <span v-else class="bg-red-500/20 text-red-400 border border-red-500/30 text-xs font-bold px-3 py-1 rounded-full">
                  Đã đóng đăng ký
                </span>
              </div>

              <h1 class="text-4xl lg:text-5xl font-extrabold leading-tight text-transparent bg-clip-text bg-gradient-to-r from-white to-blue-200">
                {{ store.currentPackage.name }}
              </h1>

              <div class="text-lg text-gray-300 max-w-2xl leading-relaxed">
                {{ store.currentPackage.description }}
              </div>

              <div class="grid grid-cols-2 md:grid-cols-4 gap-6 pt-4 border-t border-white/10">
                <div>
                  <div class="text-xs text-gray-400 uppercase font-bold mb-1">Ngày diễn ra</div>
                  <div class="font-bold text-lg flex items-center gap-2">
                    <Calendar class="w-5 h-5 text-orange-400" />
                    {{ formatDate(targetClass.startDate) }}
                  </div>
                </div>
                <div>
                  <div class="text-xs text-gray-400 uppercase font-bold mb-1">Giờ bắt đầu</div>
                  <div class="font-bold text-lg flex items-center gap-2">
                    <Clock class="w-5 h-5 text-blue-400" />
                    {{ formatTime(targetClass.startDate) }}
                  </div>
                </div>
                <div>
                  <div class="text-xs text-gray-400 uppercase font-bold mb-1">Hình thức</div>
                  <div class="font-bold text-lg flex items-center gap-2">
                    <MapPin class="w-5 h-5 text-green-400" />
                    {{ targetClass.platform || 'Online' }}
                  </div>
                </div>
                <div>
                  <div class="text-xs text-gray-400 uppercase font-bold mb-1">Chi phí</div>
                  <div class="font-bold text-lg text-orange-400">
                    {{ formatPrice(store.currentPackage.price) }}
                  </div>
                </div>
              </div>

              <div class="flex items-center gap-4 pt-4">
                <button 
                  @click="handleRegister"
                  :disabled="classStatus !== 'open' || isAlreadyRegistered"
                  class="bg-orange-500 hover:bg-orange-600 text-white font-bold py-4 px-8 rounded-xl shadow-lg shadow-orange-500/30 transition-all transform hover:-translate-y-1 flex items-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {{ isAlreadyRegistered ? 'Bạn đã đăng ký' : (classStatus === 'open' ? 'Đăng ký giữ chỗ ngay' : 'Đã hết chỗ') }}
                  <ArrowRight v-if="!isAlreadyRegistered" class="w-5 h-5" />
                </button>
                <button class="bg-white/10 hover:bg-white/20 text-white font-bold py-4 px-6 rounded-xl backdrop-blur-md transition flex items-center gap-2">
                  <Share2 class="w-5 h-5" /> Chia sẻ
                </button>
              </div>
            </div>

            <div class="w-full lg:w-[450px] relative group">
              <div class="absolute -inset-1 bg-gradient-to-r from-blue-600 to-orange-600 rounded-2xl blur opacity-30 group-hover:opacity-50 transition duration-1000"></div>
              
              <div class="relative bg-gray-900 rounded-2xl overflow-hidden aspect-video shadow-2xl border border-white/10">
                <img 
                    :src="(store.currentPackage as any).image || targetClass.thumbnail || 'https://images.unsplash.com/photo-1544531586-fde5298cdd40?q=80&w=800'" 
                    class="w-full h-full object-cover opacity-90 group-hover:scale-105 transition-transform duration-700"
                />
                <div class="absolute inset-0 flex items-center justify-center">
                  <div class="w-16 h-16 bg-white/20 backdrop-blur-md rounded-full flex items-center justify-center border border-white/30 text-white group-hover:scale-110 transition-transform">
                    <PlayCircle class="w-8 h-8 fill-current" />
                  </div>
                </div>
              </div>
            </div>

          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-16">
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-12">
          
          <div class="lg:col-span-8 space-y-12">
            
            <section>
              <h3 class="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <div class="w-1 h-8 bg-orange-500 rounded-full"></div>
                Nội dung chương trình
              </h3>
              <div class="prose prose-lg text-gray-600 leading-relaxed whitespace-pre-line">
                <p v-if="store.currentPackage.contentDetail">
                  {{ store.currentPackage.contentDetail }}
                </p>
                <p v-else>
                  {{ store.currentPackage.description }}
                </p>
                
                <div class="mt-6 grid gap-4">
                  <div class="flex items-start gap-3 p-4 bg-gray-50 rounded-xl border border-gray-100">
                    <CheckCircle2 class="w-6 h-6 text-green-600 shrink-0 mt-0.5" />
                    <div>
                      <h4 class="font-bold text-gray-900">Kiến thức thực tiễn</h4>
                      <p class="text-sm text-gray-500">Áp dụng được ngay vào công việc.</p>
                    </div>
                  </div>
                  <div class="flex items-start gap-3 p-4 bg-gray-50 rounded-xl border border-gray-100">
                    <CheckCircle2 class="w-6 h-6 text-green-600 shrink-0 mt-0.5" />
                    <div>
                      <h4 class="font-bold text-gray-900">Q&A trực tiếp</h4>
                      <p class="text-sm text-gray-500">Giải đáp thắc mắc 1:1 cùng chuyên gia.</p>
                    </div>
                  </div>
                </div>
              </div>
            </section>

            <section>
              <h3 class="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <div class="w-1 h-8 bg-blue-600 rounded-full"></div>
                Diễn giả đồng hành
              </h3>
              
              <div class="flex items-center gap-6 p-6 bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-md transition">
                <div class="w-24 h-24 rounded-full bg-gray-200 overflow-hidden shrink-0 border-4 border-blue-50">
                  <img :src="targetClass.instructorAvatar || 'https://i.pravatar.cc/150?img=68'" class="w-full h-full object-cover" />
                </div>
                <div>
                  <div class="flex items-center gap-2 mb-1">
                    <h4 class="text-xl font-bold text-gray-900">{{ targetClass.instructorName || 'Chuyên gia khách mời' }}</h4>
                    <span class="bg-blue-100 text-blue-700 text-[10px] font-bold px-2 py-0.5 rounded uppercase">Speaker</span>
                  </div>
                  <p class="text-gray-500 mb-3 text-sm">
                    {{ targetClass.instructorBio || 'Chuyên gia đào tạo & Tư vấn chiến lược' }}
                  </p>
                  <div class="flex gap-2">
                    <div class="flex items-center gap-1 text-xs font-bold text-gray-600 bg-gray-100 px-2 py-1 rounded">
                      <Mic2 class="w-3 h-3" /> 5+ năm kinh nghiệm
                    </div>
                  </div>
                </div>
              </div>
            </section>

          </div>

          <div class="lg:col-span-4">
            <div class="sticky top-24">
              <div class="bg-white rounded-2xl shadow-xl shadow-blue-900/5 border border-gray-100 p-6 overflow-hidden relative">
                <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-blue-500 to-orange-500"></div>
                
                <h3 class="font-bold text-gray-900 mb-4">Thông tin đăng ký</h3>
                
                <div class="space-y-4 mb-6">
                  <div class="flex justify-between items-center py-3 border-b border-gray-50">
                    <span class="text-gray-500 text-sm">Thời gian</span>
                    <span class="font-bold text-gray-900 text-sm">{{ formatTime(targetClass.startDate) }} - {{ formatDate(targetClass.startDate) }}</span>
                  </div>
                  <div class="flex justify-between items-center py-3 border-b border-gray-50">
                    <span class="text-gray-500 text-sm">Nền tảng</span>
                    <span class="font-bold text-gray-900 text-sm flex items-center gap-1">
                      <Video class="w-4 h-4 text-blue-500" /> {{ targetClass.platform || 'Online' }}
                    </span>
                  </div>
                  <div class="flex justify-between items-center py-3 border-b border-gray-50">
                    <span class="text-gray-500 text-sm">Số lượng</span>
                    <span class="font-bold text-orange-600 text-sm">Sĩ số giới hạn</span>
                  </div>
                </div>

                <div class="text-center mb-6">
                  <div class="text-3xl font-extrabold text-blue-700">
                    {{ formatPrice(store.currentPackage.price) }}
                  </div>
                </div>

                <button 
                  @click="handleRegister"
                  :disabled="classStatus !== 'open' || isAlreadyRegistered"
                  class="w-full bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-bold py-4 rounded-xl shadow-lg transition-all flex items-center justify-center gap-2 group disabled:opacity-70 disabled:cursor-not-allowed"
                >
                  {{ isAlreadyRegistered ? 'Đã đăng ký tham gia' : (classStatus === 'open' ? 'Đăng ký tham gia ngay' : 'Đã đóng đăng ký') }}
                  <ArrowRight v-if="classStatus === 'open' && !isAlreadyRegistered" class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
                </button>

                <p class="text-xs text-center text-gray-400 mt-4">
                  <ShieldCheck class="w-3 h-3 inline-block mb-0.5" /> Thông tin của bạn được bảo mật 100%
                </p>
              </div>

              <div class="mt-6 bg-blue-50 rounded-xl p-5 border border-blue-100 flex items-start gap-3">
                <div class="bg-white p-2 rounded-full shadow-sm text-blue-600">
                  <Users class="w-5 h-5" />
                </div>
                <div>
                  <h4 class="font-bold text-blue-900 text-sm">Tham gia cộng đồng</h4>
                  <p class="text-xs text-blue-700 mt-1 mb-2">Nhận thông báo và tài liệu miễn phí trước sự kiện.</p>
                  <a href="#" class="text-xs font-bold text-blue-600 hover:underline">Vào nhóm Zalo →</a>
                </div>
              </div>
            </div>
          </div>

        </div>
      </div>

    </div>

    <div v-else class="h-screen flex flex-col items-center justify-center">
      <AlertCircle class="w-16 h-16 text-gray-300 mb-4" />
      <h3 class="text-xl font-bold text-gray-700">Không tìm thấy thông tin Workshop</h3>
      <button @click="router.push('/enrollment/packages')" class="mt-4 text-blue-600 font-bold hover:underline">
        Quay lại trang chủ
      </button>
    </div>

    <BookingWizard 
      v-if="showBookingWizard"
      :isOpen="showBookingWizard"
      :pkg="(store.currentPackage as any)"
      :preSelectedClassId="targetClass?.id" 
      @close="showBookingWizard = false"
      @success="handleBookingSuccess" 
    />

  </div>
</template>