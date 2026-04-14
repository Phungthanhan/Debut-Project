<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useEnrollmentStore } from '../store';
import CompanyHeader from '../components/CompanyHeader.vue';
import ServiceCard from '../components/ServiceCard.vue';
import { Search, Filter, Loader2, ArrowLeft, BookOpen } from 'lucide-vue-next';

const store = useEnrollmentStore();
const router = useRouter();
const route = useRoute();

// Trạng thái bộ lọc
const searchQuery = ref('');
const selectedType = ref('ALL');

// Hứng tham số filter từ URL khi mới vào trang (Ví dụ: bấm từ xem tất cả Workshop sang)
onMounted(() => {
  store.fetchPackages();
  
  const filterQuery = route.query.filter as string;
  if (filterQuery && ['ALL', 'WORKSHOP', 'COURSE'].includes(filterQuery.toUpperCase())) {
    selectedType.value = filterQuery.toUpperCase();
  }
});

// 🔥 BỘ LỌC DATA (Loại bỏ rác và áp dụng filter)
const filteredPackages = computed(() => {
  // 1. Lọc rác trước
  let result = store.packages.filter(pkg => 
    pkg.id && pkg.name && pkg.name.trim() !== '' && pkg.name.toLowerCase() !== 'test' && pkg.classTypeName !== 'N/A'
  );

  // 2. Lọc theo Text Tìm kiếm
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase();
    result = result.filter(pkg => 
      pkg.name.toLowerCase().includes(q) || 
      (pkg.description && pkg.description.toLowerCase().includes(q))
    );
  }

  // 3. Lọc theo Loại (Dropdown)
  if (selectedType.value !== 'ALL') {
    if (selectedType.value === 'WORKSHOP') {
      result = result.filter(pkg => (pkg.classTypeName || '').toUpperCase().includes('WORKSHOP'));
    } else if (selectedType.value === 'COURSE') {
      result = result.filter(pkg => !(pkg.classTypeName || '').toUpperCase().includes('WORKSHOP'));
    }
  }

  return result;
});

// --- ACTIONS ---
const goToDetail = (id: number) => {
  const pkg = store.packages.find(p => p.id === id);
  const typeName = (pkg?.classTypeName || '').toUpperCase();

  if (typeName.includes('WORKSHOP')) {
    router.push({ name: 'WorkshopDetail', params: { id } });
  } else {
    router.push({ name: 'PackageDetail', params: { id } });
  }
};

const goBack = () => {
  router.push({ name: 'EnrollmentPackages' });
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 font-sans pb-20">
    <CompanyHeader />

    <div class="bg-white border-b border-gray-200 py-6 sticky top-0 z-20 shadow-sm">
      <div class="container mx-auto px-4">
        <button @click="goBack" class="flex items-center gap-2 text-gray-500 hover:text-blue-600 font-medium text-sm mb-4 transition-colors w-fit">
          <ArrowLeft class="w-4 h-4" /> Quay lại trang chủ
        </button>
        
        <div class="flex flex-col md:flex-row md:items-end justify-between gap-4">
          <div>
            <h1 class="text-3xl font-extrabold text-gray-900">Khám phá Lộ trình & Sự kiện</h1>
            <p class="text-gray-500 mt-1">Tìm kiếm và lựa chọn khóa học phù hợp nhất với mục tiêu của bạn.</p>
          </div>

          <div class="flex flex-col sm:flex-row gap-3 w-full md:w-auto">
            <div class="relative flex-1 sm:w-72">
              <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
              <input 
                v-model="searchQuery" 
                type="text" 
                placeholder="Tìm tên khóa học, kỹ năng..." 
                class="w-full pl-9 pr-4 py-2.5 rounded-xl border border-gray-300 focus:ring-2 focus:ring-blue-500 outline-none text-sm transition-all"
              />
            </div>
            
            <div class="relative sm:w-48">
              <Filter class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
              <select 
                v-model="selectedType" 
                class="w-full pl-9 pr-4 py-2.5 rounded-xl border border-gray-300 focus:ring-2 focus:ring-blue-500 outline-none text-sm appearance-none bg-white cursor-pointer"
              >
                <option value="ALL">Tất cả danh mục</option>
                <option value="COURSE">Khóa học & Coaching</option>
                <option value="WORKSHOP">Workshop & Talkshow</option>
              </select>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container mx-auto px-4 mt-8">
      
      <div v-if="store.isLoading" class="flex flex-col items-center justify-center py-32">
        <Loader2 class="w-12 h-12 animate-spin text-blue-600 mb-4" />
        <p class="text-gray-500 font-medium">Đang tải danh sách...</p>
      </div>

      <div v-else-if="filteredPackages.length === 0" class="text-center py-32 bg-white rounded-3xl border border-dashed border-gray-300 shadow-sm mt-4">
         <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-6">
           <BookOpen class="w-10 h-10 text-gray-400" />
         </div>
         <h3 class="text-xl font-bold text-gray-800 mb-2">Không tìm thấy lộ trình phù hợp</h3>
         <p class="text-gray-500 font-medium max-w-md mx-auto">
           Chúng tôi không tìm thấy khóa học nào khớp với từ khóa "<span class="text-gray-900 font-bold">{{ searchQuery }}</span>". Vui lòng thử lại với từ khóa khác.
         </p>
         <button @click="searchQuery = ''; selectedType = 'ALL'" class="mt-6 text-blue-600 font-bold hover:underline">
           Xóa bộ lọc
         </button>
      </div>

      <div v-else>
        <div class="mb-6 text-sm font-bold text-gray-500">
          Tìm thấy <span class="text-blue-600">{{ filteredPackages.length }}</span> kết quả
        </div>
        
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-8">
          <ServiceCard 
            v-for="pkg in filteredPackages" 
            :key="pkg.id" 
            :pkg="pkg"
            :variant="(pkg.classTypeName || '').toUpperCase().includes('WORKSHOP') ? 'workshop' : 'course'"
            @click-detail="goToDetail(pkg.id)"
          />
        </div>
      </div>

    </div>
  </div>
</template>