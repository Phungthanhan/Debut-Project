<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import CompanyHeader from '../components/CompanyHeader.vue';
import ServiceCard from '../components/ServiceCard.vue';
import { Sparkles, GraduationCap, Loader2, ArrowRight, Zap } from 'lucide-vue-next';

const store = useEnrollmentStore();
const router = useRouter();

onMounted(() => {
  store.fetchPackages();
});

// 🔥 HÀM CHUẨN HÓA DATA: Map chuỗi tiếng Việt về 4 ENUM chuẩn
const getNormalizedType = (pkg: any) => {
  if (pkg.classTypeCode) {
    return pkg.classTypeCode.toUpperCase();
  }
  const typeName = (pkg.classTypeName || pkg.class_type_name || '').toUpperCase();
  if (typeName.includes('WORKSHOP')) return 'WORKSHOP';
  if (typeName.includes('1-1') || typeName.includes('1:1') || typeName.includes('1_1')) return 'COACHING_1_1';
  if (typeName.includes('COACHING NHÓM') || typeName.includes('GROUP COACHING')) return 'GROUP_COACHING';
  if (typeName === 'N/A' || typeName === '') return 'UNKNOWN';
  return 'CLASS';
};

// 1. VALIDATE: Lọc bỏ các data rác, data null
const validPackages = computed(() => {
  return store.packages.filter(pkg => 
    pkg.id && 
    pkg.name && 
    pkg.name.trim() !== '' && 
    pkg.name.toLowerCase() !== 'test' &&
    getNormalizedType(pkg) !== 'UNKNOWN' &&
    getNormalizedType(pkg) !== 'COACHING_1_1' &&   // 🔥 BỔ SUNG: Chặn Coaching 1-1 hiển thị ở trang này
    getNormalizedType(pkg) !== 'GROUP_COACHING'    // 🔥 BỔ SUNG: Chặn Group Coaching hiển thị ở trang này
  );
});

// 2. PHÂN LOẠI
const workshopPackages = computed(() => {
  return validPackages.value.filter(pkg => getNormalizedType(pkg) === 'WORKSHOP');
});

const standardPackages = computed(() => {
  return validPackages.value.filter(pkg => getNormalizedType(pkg) === 'CLASS');
});

// 3. GIỚI HẠN HIỂN THỊ (SHOWCASE)
const featuredWorkshops = computed(() => workshopPackages.value.slice(0, 3));
const featuredStandard = computed(() => standardPackages.value.slice(0, 4));

// --- ACTIONS ---
const goToDetail = (id: number) => {
  // 1. Tìm gói học trong danh sách
  const pkg = store.packages.find(p => p.id === id);
  if (!pkg) return;

  // 2. Lấy tên loại (Xử lý an toàn: cover cả camelCase, snake_case, xóa khoảng trắng, in hoa)
  const typeName = (pkg.classTypeName || (pkg as any).class_type_name || '').toString().trim().toUpperCase();
  const pkgName = (pkg.name || '').toString().trim().toUpperCase();

  // 3. Logic check Workshop "bất tử": 
  // Nếu type là WORKSHOP, HOẶC trong tên gói có chứa chữ WORKSHOP -> Chắc chắn là Workshop
  const isWorkshop = typeName.includes('WORKSHOP') || pkgName.includes('WORKSHOP');

  // 4. Điều hướng
  if (isWorkshop) {
    router.push({ name: 'WorkshopDetail', params: { id } });
  } else {
    router.push({ name: 'PackageDetail', params: { id } });
  }
};

const goToAllPackages = (filterType: string) => {
  router.push({ name: 'AllPackages', query: { filter: filterType } });
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 font-sans">
    <CompanyHeader />

    <div v-if="workshopPackages.length > 0" class="relative py-20 overflow-hidden">
      <div class="absolute inset-0 bg-gradient-to-br from-blue-800 via-blue-600 to-orange-500 transform -skew-y-2 origin-top-left scale-110"></div>
      <div class="absolute inset-0 bg-gradient-to-t from-blue-900/50 to-transparent mix-blend-overlay"></div>
      
      <div class="absolute top-10 right-10 w-64 h-64 bg-orange-400/30 rounded-full blur-3xl animate-pulse"></div>
      <div class="absolute bottom-10 left-10 w-80 h-80 bg-blue-400/20 rounded-full blur-3xl"></div>

      <div class="container mx-auto px-4 relative z-10">
        <div class="flex flex-col md:flex-row items-start md:items-center justify-between mb-12 gap-6">
          <div>
            <div class="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-white/10 border border-white/20 text-white text-sm font-bold uppercase tracking-wider mb-4 backdrop-blur-md shadow-sm">
              <Zap class="w-4 h-4 text-orange-400 fill-orange-400" />
              Sự kiện nổi bật tháng này
            </div>
            <h2 class="text-4xl md:text-5xl font-extrabold text-white leading-tight drop-shadow-sm">
              Workshops & <span class="text-transparent bg-clip-text bg-gradient-to-r from-orange-300 to-yellow-200">Talkshows</span>
            </h2>
            <p class="text-blue-100 mt-4 text-lg max-w-xl">
              Gặp gỡ chuyên gia, mở rộng mạng lưới và cập nhật kiến thức thực chiến mới nhất.
            </p>
          </div>
          
          <button 
            @click="goToAllPackages('WORKSHOP')"
            class="group flex items-center gap-2 bg-white/10 hover:bg-white/20 text-white px-6 py-3 rounded-full font-bold transition-all border border-white/20 backdrop-blur-md"
          >
            Xem tất cả sự kiện ({{ workshopPackages.length }}) <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
          </button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          <ServiceCard 
            v-for="pkg in featuredWorkshops" 
            :key="pkg.id" 
            :pkg="pkg"
            variant="workshop" 
            @click-detail="goToDetail(pkg.id)"
          />
        </div>
      </div>
    </div>

    <div class="py-20 bg-gray-50 relative z-20">
      <div class="container mx-auto px-4">
        
        <div class="flex flex-col md:flex-row items-start md:items-center justify-between mb-12 gap-6 border-b border-gray-200 pb-6">
          <div class="flex items-center gap-5">
            <div class="w-14 h-14 bg-blue-600 rounded-2xl shadow-lg shadow-blue-600/20 flex items-center justify-center transform -rotate-6 shrink-0">
              <GraduationCap class="w-8 h-8 text-white" />
            </div>
            <div>
              <h2 class="text-3xl md:text-4xl font-bold text-gray-900">Lộ trình đào tạo chuyên sâu</h2>
              <p class="text-gray-600 mt-2 text-lg">Các khóa học được thiết kế bài bản giúp bạn làm chủ kỹ năng.</p>
            </div>
          </div>

          <button 
            v-if="standardPackages.length > 4"
            @click="goToAllPackages('CLASS')"
            class="group flex items-center gap-2 bg-white hover:bg-blue-50 text-blue-600 px-6 py-3 rounded-full font-bold transition-all border border-blue-200 shadow-sm"
          >
            Xem tất cả khóa học ({{ standardPackages.length }}) <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
          </button>
        </div>

        <div v-if="store.isLoading" class="flex flex-col items-center justify-center py-28">
          <Loader2 class="w-14 h-14 animate-spin text-blue-600 mb-6" />
          <p class="text-gray-500 font-medium text-lg">Đang tải dữ liệu khóa học...</p>
        </div>

        <div v-else-if="standardPackages.length === 0" class="text-center py-28 bg-white rounded-3xl border-2 border-dashed border-gray-200">
           <div class="w-20 h-20 bg-blue-50 rounded-full flex items-center justify-center mx-auto mb-6">
             <Sparkles class="w-10 h-10 text-blue-400" />
           </div>
           <h3 class="text-xl font-bold text-gray-800 mb-2">Chưa có khóa học nào</h3>
           <p class="text-gray-500 font-medium">Vui lòng quay lại sau hoặc tham khảo các Workshop phía trên.</p>
        </div>

        <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-8">
          <ServiceCard 
            v-for="pkg in featuredStandard" 
            :key="pkg.id" 
            :pkg="pkg"
            variant="course"
            @click-detail="goToDetail(pkg.id)"
          />
        </div>

      </div>
    </div>
  </div>
</template>