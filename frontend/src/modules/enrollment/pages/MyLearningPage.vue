<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router'; 
import { useEnrollmentStore } from '../store';
import { 
  Clock, User, PlayCircle, BookOpen, AlertCircle, Loader2, 
  CalendarDays, Video, MoreVertical, GraduationCap, Ticket 
} from 'lucide-vue-next';

const store = useEnrollmentStore();
const router = useRouter(); 
const activeTab = ref<'courses' | 'workshops'>('courses'); // Mặc định hiển thị khóa học

onMounted(() => {
  store.fetchMyClasses();
});

// --- LOGIC PHÂN LOẠI (Dựa vào tên hoặc loại nếu có) ---
// Giả định: Workshop sẽ có chữ "Workshop" trong tên hoặc type
const myWorkshops = computed(() => {
  return store.myClasses.filter(c => 
    c.title.toLowerCase().includes('workshop')
  );
});

const myCourses = computed(() => {
  return store.myClasses.filter(c => 
    !c.title.toLowerCase().includes('workshop')
  );
});

// Format ngày giờ
const formatDateTime = (isoStr: string) => {
  if (!isoStr) return 'Đang cập nhật'; 
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const getDay = (isoStr: string) => {
  if (!isoStr) return '--'; 
  return new Date(isoStr).getDate();
};

const getMonth = (isoStr: string) => {
  if (!isoStr) return '--'; 
  return `Tháng ${new Date(isoStr).getMonth() + 1}`;
};

// State loading cục bộ để hiện icon xoay xoay khi đang gọi API join
const joiningClassId = ref<number | null>(null);

const handleJoinClass = async (classId: number) => {
  if (joiningClassId.value) return; 
  joiningClassId.value = classId;

  try {
    await store.joinClass(classId);
  } catch (error) {
    console.error("Lỗi join class:", error);
  } finally {
    joiningClassId.value = null;
  }
};

const goToCourseDetail = (classId: number) => {
  router.push({ name: 'CourseDashboard', params: { id: classId } });
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20 font-sans">
    
    <div class="bg-white border-b border-gray-200 pt-8 pb-4 sticky top-0 z-10 shadow-sm">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-end gap-4">
          <div>
            <h1 class="text-3xl font-extrabold text-gray-900">Không gian học tập</h1>
            <p class="text-gray-500 mt-1 text-sm">Quản lý lịch học và các sự kiện bạn đã đăng ký.</p>
          </div>
          
          <div class="flex p-1 bg-gray-100 rounded-lg">
            <button 
              @click="activeTab = 'courses'"
              class="px-6 py-2 rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'courses' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <GraduationCap class="w-4 h-4" /> Khóa học
              <span class="ml-1 bg-blue-100 text-blue-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myCourses.length }}</span>
            </button>
            <button 
              @click="activeTab = 'workshops'"
              class="px-6 py-2 rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'workshops' ? 'bg-white text-orange-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <Ticket class="w-4 h-4" /> Workshop
              <span class="ml-1 bg-orange-100 text-orange-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myWorkshops.length }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="container mx-auto px-4 py-8">
      
      <div v-if="store.isFetchingClasses" class="flex flex-col items-center justify-center py-20">
        <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
        <p class="text-gray-400">Đang đồng bộ dữ liệu...</p>
      </div>

      <div v-else-if="activeTab === 'courses'" class="animate-fade-in">
        
        <div v-if="myCourses.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <BookOpen class="w-16 h-16 text-gray-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có khóa học nào</h3>
          <p class="text-gray-500 mb-6">Bạn chưa đăng ký khóa học chuyên sâu nào.</p>
          <router-link to="/enrollment/packages" class="text-blue-600 font-bold hover:underline">Tìm khóa học ngay →</router-link>
        </div>

        <div v-else class="space-y-6">
          <div 
            v-for="item in myCourses" 
            :key="item.classId"
            class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-lg transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden"
          > 
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500 rounded-l-2xl"></div>

            <div class="w-full md:w-64 h-40 rounded-xl overflow-hidden bg-gray-100 shrink-0 relative cursor-pointer" @click="goToCourseDetail(item.classId)">
              <img v-if="item.thumbnail" :src="item.thumbnail" class="w-full h-full object-cover transition-transform group-hover:scale-105" />
              <div v-else class="w-full h-full flex items-center justify-center bg-blue-50 text-blue-300 font-bold text-xl">COURSE</div>
              
              <div class="absolute inset-0 bg-black/20 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                <div class="bg-white/90 p-3 rounded-full text-blue-600 shadow-lg">
                  <PlayCircle class="w-8 h-8 fill-current" />
                </div>
              </div>
            </div>

            <div class="flex-1 flex flex-col justify-between">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h3 class="text-xl font-bold text-gray-900 group-hover:text-blue-600 transition-colors cursor-pointer" @click="goToCourseDetail(item.classId)">
                    {{ item.title }}
                  </h3>
                  <button class="text-gray-400 hover:text-gray-600">
                    <MoreVertical class="w-5 h-5" />
                  </button>
                </div>

                <div class="flex items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-100 px-2 py-1 rounded text-gray-600">
                    <User class="w-4 h-4" /> GV: {{ item.instructorName }}
                  </span>
                  <span 
                    class="flex items-center gap-1.5 px-2 py-1 rounded font-medium"
                    :class="item.participationStatus === 'STUDYING' ? 'text-green-600 bg-green-50' : 'text-gray-500 bg-gray-100'"
                  >
                    {{ item.participationStatus === 'STUDYING' ? 'Đang học' : 'Sắp khai giảng' }}
                  </span>
                </div>

                <div class="mb-2">
                  <div class="flex justify-between text-xs mb-1.5">
                    <span class="font-bold text-gray-700">Tiến độ học tập</span>
                    <span class="font-bold text-blue-600">{{ item.progressPercent }}%</span>
                  </div>
                  <div class="h-2.5 w-full bg-gray-100 rounded-full overflow-hidden">
                    <div class="h-full bg-blue-500 rounded-full transition-all duration-1000" :style="{ width: item.progressPercent + '%' }"></div>
                  </div>
                </div>
              </div>

              <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
                <div class="flex items-center gap-2 text-sm">
                  <Clock class="w-4 h-4 text-orange-500" />
                  <span class="text-gray-600">Buổi tiếp: </span>
                  <span class="font-bold text-gray-900">{{ item.nextSession ? formatDateTime(item.nextSession) : 'Chưa có lịch' }}</span>
                </div>

                <button 
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId"
                  class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-lg font-bold text-sm shadow-md shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" />
                  Vào học
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'workshops'" class="animate-fade-in">
        
        <div v-if="myWorkshops.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <CalendarDays class="w-16 h-16 text-gray-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa đăng ký Workshop nào</h3>
          <p class="text-gray-500 mb-6">Tham gia các buổi chia sẻ để cập nhật kiến thức mới.</p>
          <router-link to="/enrollment/packages" class="text-orange-600 font-bold hover:underline">Xem lịch Workshop →</router-link>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div 
            v-for="item in myWorkshops" 
            :key="item.classId"
            class="relative bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden hover:shadow-xl transition-all duration-300 group flex"
          >
            <div class="w-24 bg-orange-50 border-r border-dashed border-orange-200 flex flex-col items-center justify-center text-orange-600 p-2 shrink-0">
              <span class="text-xs font-bold uppercase">{{ getMonth(item.nextSession) }}</span>
              <span class="text-4xl font-extrabold">{{ getDay(item.nextSession) }}</span>
              <div class="w-8 h-1 bg-orange-200 mt-2 rounded-full"></div>
            </div>

            <div class="flex-1 p-5 flex flex-col">
              <div class="flex justify-between items-start mb-2">
                <span class="bg-gray-900 text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Workshop</span>
                <span class="text-xs text-green-600 font-bold flex items-center gap-1">
                  <span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span> Sắp diễn ra
                </span>
              </div>

              <h3 class="text-lg font-bold text-gray-900 mb-2 line-clamp-2 group-hover:text-orange-600 transition-colors">
                {{ item.title }}
              </h3>

              <div class="text-sm text-gray-500 flex items-center gap-2 mb-4">
                <Clock class="w-4 h-4 text-orange-400" />
                {{ item.nextSession ? formatDateTime(item.nextSession) : 'Đang cập nhật giờ' }}
              </div>

              <div class="mt-auto pt-4 border-t border-gray-100 flex justify-end">
                <button 
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId"
                  class="bg-orange-500 hover:bg-orange-600 text-white px-6 py-2 rounded-lg font-bold text-sm shadow-md shadow-orange-200 transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" />
                  Tham gia ngay
                </button>
              </div>
            </div>

            <div class="absolute -top-3 left-[92px] w-6 h-6 bg-gray-50 rounded-full"></div>
            <div class="absolute -bottom-3 left-[92px] w-6 h-6 bg-gray-50 rounded-full"></div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>