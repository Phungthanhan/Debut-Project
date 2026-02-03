<!-- frontend/src/modules/enrollment/pages/PackageDetailPage.vue -->
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { 
  CheckCircle, Users, Calendar, Clock, ChevronRight, 
  Star, ArrowRight, MapPin, ShieldCheck, Zap 
} from 'lucide-vue-next';

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const packageId = Number(route.params.id);
const selectedClassId = ref<number | null>(null);

// Load data
onMounted(async () => {
  await store.fetchPackageDetail(packageId);
  
  // Tự động chọn lớp gần nhất làm mặc định (nếu có)
  if (nearestClass.value) {
    selectedClassId.value = nearestClass.value.id;
  }
});

// ================= LOGIC TỐI ƯU TÌM LỚP =================

// 1. Sắp xếp lớp theo thời gian (Gần nhất -> Xa nhất)
const sortedClasses = computed(() => {
  const classes = store.currentPackage?.availableClasses || [];
  return [...classes]
    .filter(c => c.status === 'OPEN' && c.remainingSlots > 0) // Chỉ lấy lớp đang mở và còn chỗ
    .sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
});

// 2. Tìm lớp "Gần nhất" (Best Choice)
const nearestClass = computed(() => {
  if (sortedClasses.value.length === 0) return null;
  return sortedClasses.value[0]; // Lớp đầu tiên sau khi sort
});

// 3. Gom nhóm các lớp còn lại theo THÁNG (Để hiển thị dạng lịch)
const groupedClasses = computed(() => {
  const groups: Record<string, any[]> = {};
  
  sortedClasses.value.forEach(cls => {
    const d = new Date(cls.startDate);
    const monthKey = `Tháng ${d.getMonth() + 1}/${d.getFullYear()}`;
    if (!groups[monthKey]) groups[monthKey] = [];
    groups[monthKey].push(cls);
  });
  
  return groups;
});

// ================= ACTIONS =================
const handleBooking = () => {
  if (!selectedClassId.value) {
    alert("Vui lòng chọn một lớp học!");
    return;
  }
  // Mở modal BookingWizard (Giả sử bạn có component BookingModal hoặc chuyển trang)
  // Ở đây demo console log
  console.log("Booking class:", selectedClassId.value);
  store.registerClass(selectedClassId.value); // Gọi hàm booking
};

// Helper format
const formatDate = (dateStr: string) => {
  const d = new Date(dateStr);
  return `${d.getDate()}/${d.getMonth() + 1}`;
};

const getDayOfWeek = (dateStr: string) => {
  const days = ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7'];
  return days[new Date(dateStr).getDay()];
};

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20">
    
    <div v-if="store.isLoading" class="h-screen flex items-center justify-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
    </div>

    <div v-else-if="store.currentPackage">
      
      <div class="bg-white border-b border-gray-200">
        <div class="container mx-auto px-4 py-8 md:py-12">
          <div class="grid grid-cols-1 md:grid-cols-3 gap-8 items-start">
            <div class="md:col-span-2">
              <span class="inline-block px-3 py-1 bg-blue-100 text-blue-700 rounded-full text-xs font-bold uppercase mb-4 tracking-wider">
                {{ store.currentPackage.classTypeName }}
              </span>
              <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 mb-4 leading-tight">
                {{ store.currentPackage.name }}
              </h1>
              <p class="text-gray-600 text-lg leading-relaxed mb-6">
                {{ store.currentPackage.description }}
              </p>
              
              <div class="flex flex-wrap gap-6 text-sm text-gray-500">
                <div class="flex items-center gap-2">
                  <ShieldCheck class="w-5 h-5 text-green-600" />
                  <span>Cam kết đầu ra</span>
                </div>
                <div class="flex items-center gap-2">
                  <Users class="w-5 h-5 text-blue-600" />
                  <span>{{ store.currentPackage.targetStudentCount }} học viên/lớp</span>
                </div>
              </div>
            </div>

            <div class="bg-gray-50 p-6 rounded-2xl border border-gray-200 shadow-sm sticky top-4">
              <div class="text-sm text-gray-500 mb-1">Học phí trọn gói</div>
              <div class="text-3xl font-bold text-primary mb-4">
                {{ formatCurrency(store.currentPackage.price) }}
              </div>
              <button 
                @click="handleBooking"
                class="w-full py-4 bg-primary text-white font-bold rounded-xl shadow-lg shadow-primary/30 hover:bg-primary-600 transition transform hover:-translate-y-1"
              >
                Đăng ký ngay
              </button>
              <p class="text-xs text-center text-gray-400 mt-3">
                *Đã bao gồm tài liệu và chứng chỉ
              </p>
            </div>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-10">
        <h2 class="text-2xl font-bold text-gray-900 mb-8 flex items-center gap-2">
          <Calendar class="w-6 h-6 text-primary" /> Chọn lịch học phù hợp
        </h2>

        <div v-if="nearestClass" class="mb-10">
          <div class="flex items-center gap-2 mb-3">
            <Zap class="w-5 h-5 text-yellow-500 fill-yellow-500" />
            <span class="font-bold text-gray-800">Lớp khai giảng sớm nhất</span>
          </div>

          <div 
            @click="selectedClassId = nearestClass.id"
            class="relative bg-gradient-to-r from-blue-600 to-indigo-700 rounded-2xl p-1 overflow-hidden cursor-pointer transition-all hover:shadow-xl group"
            :class="selectedClassId === nearestClass.id ? 'ring-4 ring-blue-300' : ''"
          >
            <div class="absolute top-4 right-4 z-10">
               <div class="w-6 h-6 rounded-full border-2 border-white flex items-center justify-center"
                :class="selectedClassId === nearestClass.id ? 'bg-white text-blue-600' : 'bg-transparent'"
               >
                 <CheckCircle v-if="selectedClassId === nearestClass.id" class="w-4 h-4" />
               </div>
            </div>

            <div class="bg-white rounded-xl p-6 h-full flex flex-col md:flex-row items-center justify-between gap-6">
              <div class="flex items-center gap-4">
                <div class="flex flex-col items-center justify-center w-20 h-20 bg-blue-50 text-blue-700 rounded-2xl border border-blue-100">
                  <span class="text-sm font-bold uppercase">{{ getDayOfWeek(nearestClass.startDate) }}</span>
                  <span class="text-3xl font-extrabold">{{ new Date(nearestClass.startDate).getDate() }}</span>
                  <span class="text-xs font-medium">Tháng {{ new Date(nearestClass.startDate).getMonth() + 1 }}</span>
                </div>
                <div>
                   <h3 class="text-lg font-bold text-gray-900 group-hover:text-blue-600 transition">{{ nearestClass.title }}</h3>
                   <p class="text-gray-500 text-sm flex items-center gap-1 mt-1">
                     <Clock class="w-4 h-4" /> 19:30 - 21:00 (Tối 2-4-6)
                   </p>
                   <p class="text-sm text-gray-500 mt-1">GV: {{ nearestClass.instructorName }}</p>
                </div>
              </div>

              <div class="flex items-center gap-6 w-full md:w-auto justify-between md:justify-end">
                <div class="text-right">
                  <div class="text-sm font-medium text-orange-600">Chỉ còn {{ nearestClass.remainingSlots }} chỗ</div>
                  <div class="w-32 h-2 bg-gray-100 rounded-full mt-1 overflow-hidden">
                     <div class="h-full bg-orange-500" :style="{width: (1 - nearestClass.remainingSlots/nearestClass.capacity)*100 + '%'}"></div>
                  </div>
                </div>
                <button class="bg-blue-50 text-blue-700 px-4 py-2 rounded-lg font-bold text-sm group-hover:bg-blue-600 group-hover:text-white transition">
                  Chọn lớp này
                </button>
              </div>
            </div>
          </div>
        </div>

        <div v-if="sortedClasses.length > 1">
          <h3 class="font-bold text-gray-700 mb-4">Các lịch khai giảng khác</h3>
          
          <div class="space-y-8">
            <div v-for="(classes, month) in groupedClasses" :key="month">
              <div class="flex items-center gap-4 mb-4">
                <span class="text-sm font-bold text-gray-400 uppercase tracking-widest">{{ month }}</span>
                <div class="h-px bg-gray-200 flex-1"></div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div 
                  v-for="cls in classes" 
                  :key="cls.id"
                  @click="selectedClassId = cls.id"
                  class="bg-white border rounded-xl p-4 cursor-pointer transition hover:border-primary hover:shadow-md relative"
                  :class="selectedClassId === cls.id ? 'border-primary ring-1 ring-primary bg-blue-50/30' : 'border-gray-200'"
                >
                  <div class="flex items-start gap-4">
                    <div class="w-12 h-12 bg-gray-100 rounded-lg flex flex-col items-center justify-center text-gray-600 shrink-0">
                      <span class="text-xs font-bold">{{ getDayOfWeek(cls.start_date) }}</span>
                      <span class="text-lg font-bold">{{ new Date(cls.start_date).getDate() }}</span>
                    </div>
                    
                    <div class="flex-1">
                      <h4 class="font-bold text-gray-900 text-sm">{{ cls.title }}</h4>
                      <p class="text-xs text-gray-500 mt-1">GV: {{ cls.instructor_name }}</p>
                      <div class="flex justify-between items-center mt-3">
                         <span class="text-xs bg-gray-100 text-gray-600 px-2 py-1 rounded">19:30 - 21:00</span>
                         <span class="text-xs font-bold" :class="cls.remaining_slots < 5 ? 'text-red-500' : 'text-green-600'">
                           Còn {{ cls.remaining_slots }} chỗ
                         </span>
                      </div>
                    </div>

                    <div class="w-5 h-5 rounded-full border-2 flex items-center justify-center shrink-0"
                      :class="selectedClassId === cls.id ? 'border-primary' : 'border-gray-300'"
                    >
                      <div v-if="selectedClassId === cls.id" class="w-2.5 h-2.5 bg-primary rounded-full"></div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="sortedClasses.length === 0" class="text-center py-10 bg-gray-50 rounded-xl border border-dashed border-gray-300">
           <Calendar class="w-10 h-10 text-gray-400 mx-auto mb-2" />
           <p class="text-gray-500">Hiện chưa có lịch khai giảng cho gói này.</p>
           <button class="text-primary font-bold text-sm mt-2">Đăng ký nhận thông báo</button>
        </div>

      </div>

      <div class="fixed bottom-0 left-0 w-full bg-white border-t border-gray-200 p-4 md:hidden shadow-2xl z-50">
        <div class="flex items-center justify-between gap-4">
          <div>
            <div class="text-xs text-gray-500">Tổng thanh toán</div>
            <div class="text-lg font-bold text-primary">{{ formatCurrency(store.currentPackage.price) }}</div>
          </div>
          <button 
            @click="handleBooking"
            class="flex-1 bg-primary text-white font-bold py-3 rounded-lg"
          >
            Đăng ký ngay
          </button>
        </div>
      </div>
      
    </div>
  </div>
</template>