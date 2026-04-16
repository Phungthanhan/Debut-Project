// frontend/src/modules/enrollment/pages/MyLearningPage.vue
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router'; 
import { useEnrollmentStore } from '../store';
import { useCoachingGroupStore } from '../../coaching_group/stores/coaching_group.store';
import { 
  Clock, User, PlayCircle, BookOpen, AlertCircle, Loader2, 
  CalendarDays, Video, MoreVertical, GraduationCap, Ticket,
  Mic, X, CheckCircle2, Users, ClipboardList, Search, CreditCard, Sparkles, MessageSquare, Star
} from 'lucide-vue-next';
import PaymentForCoaching11 from '../components/PaymentForCoaching1-1.vue';
import { ElMessage } from 'element-plus';

// 🔥 IMPORT 2 COMPONENT VỪA TÁCH
import FeedbackModal from '../components/FeedbackModal.vue';
import CoachingTimelineModal from '../components/CoachingTimelineModal.vue';

const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();
const router = useRouter(); 

const activeTab = ref<'courses' | 'workshops' | 'group-coaching' | 'coaching'>('courses'); 
const journeyStatus = computed(() => coachingStore.journeyStatus);
const localFeedbackTargets = ref<Array<{id: number, fullName: string, role: string}>>([]);

// Tham chiếu đến 2 Modal
const feedbackModalRef = ref<InstanceType<typeof FeedbackModal> | null>(null);
const coachingModalRef = ref<InstanceType<typeof CoachingTimelineModal> | null>(null);

onMounted(() => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule(); 
  store.fetchPendingSurvey(); 
  coachingStore.fetchJourneyStatus(); 
  store.fetchPendingCoachingOrders();
});

// --- LỌC DATA ---
const myWorkshops = computed(() => store.myClasses.filter(c => c.classTypeName === 'WORKSHOP' || c.title.toLowerCase().includes('workshop')));
const myGroupCoaching = computed(() => store.myClasses.filter(c => c.classTypeName === 'GROUP_COACHING'));
const myCourses = computed(() => store.myClasses.filter(c => c.classTypeName !== 'WORKSHOP' && c.classTypeName !== 'GROUP_COACHING' && !c.title.toLowerCase().includes('workshop')));

const visibleCoachingSessions = computed(() => {
  const allCoaching = [...store.myCoachingSessions, ...store.pendingCoachingOrders];
  return Array.from(new Map(allCoaching.map(item => [item.id, item])).values());
});

// --- FORMAT THỜI GIAN ---
const formatDateTime = (isoStr: string) => {
  if (!isoStr) return 'Đang cập nhật'; 
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};
const getDay = (isoStr: string) => (!isoStr ? '--' : new Date(isoStr).getDate());
const getMonth = (isoStr: string) => (!isoStr ? '--' : `Tháng ${new Date(isoStr).getMonth() + 1}`);

// --- LOGIC VÀO LỚP HỌC (COURSES & WORKSHOPS) ---
const joiningClassId = ref<number | null>(null);

const handleJoinClass = async (classId: number) => {
  if (joiningClassId.value) return; 
  joiningClassId.value = classId;
  try {
    // Giả sử API joinClass sẽ trả về Link hoặc chuyển hướng
    await store.joinClass(classId);
    ElMessage.success('Đang chuyển hướng đến lớp học...');
  } catch (error) {
    ElMessage.error("Chưa tới giờ học hoặc không thể vào lớp lúc này.");
  } finally {
    joiningClassId.value = null;
  }
};

const goToCourseDetail = (classId: number) => {
  router.push({ name: 'CourseDashboard', params: { id: classId } });
};

const handleOpenPayment = (session: any) => {
  router.push({ name: 'PendingOrders' });
};

// Gọi Modal từ Component Con
const openFeedbackModal = (classId: number, title: string, type: string = 'CLASS') => {
  feedbackModalRef.value?.open(classId, title, type);
};

const openCoachingDetail = (session: any) => {
  coachingModalRef.value?.open(session);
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
          
          <div class="flex p-1 bg-gray-100 rounded-lg overflow-x-auto w-full md:w-auto custom-scrollbar-hide">
            <button 
              @click="activeTab = 'courses'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'courses' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <GraduationCap class="w-4 h-4" /> Khóa học
              <span class="ml-1 bg-blue-100 text-blue-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myCourses.length }}</span>
            </button>

            <button 
              @click="activeTab = 'group-coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2 relative"
              :class="activeTab === 'group-coaching' ? 'bg-white text-indigo-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <Users class="w-4 h-4" /> Coaching Nhóm
              <span class="ml-1 bg-indigo-100 text-indigo-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myGroupCoaching.length }}</span>
              <span v-if="store.pendingSurvey || journeyStatus?.currentStage === 'MATCHED'" class="absolute -top-1 -right-1 w-3 h-3 bg-red-500 border-2 border-white rounded-full animate-pulse"></span>
            </button>

            <button 
              @click="activeTab = 'workshops'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'workshops' ? 'bg-white text-orange-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <Ticket class="w-4 h-4" /> Workshop
              <span class="ml-1 bg-orange-100 text-orange-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myWorkshops.length }}</span>
            </button>
            <button 
              @click="activeTab = 'coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'coaching' ? 'bg-white text-purple-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'"
            >
              <Mic class="w-4 h-4" /> Coaching 1-1
              <span class="ml-1 bg-purple-100 text-purple-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ visibleCoachingSessions.length }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="container mx-auto px-4 py-8">
      
      <div v-if="store.isFetchingClasses || store.isFetchingCoaching" class="flex flex-col items-center justify-center py-20">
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
                  <button class="text-gray-400 hover:text-gray-600"><MoreVertical class="w-5 h-5" /></button>
                </div>

                <div class="flex items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-100 px-2 py-1 rounded text-gray-600">
                    <User class="w-4 h-4" /> GV: {{ item.instructorName }}
                  </span>
                  <span v-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" 
                        class="flex items-center gap-1.5 px-2 py-1 rounded font-medium text-red-600 bg-red-50">
                      <AlertCircle class="w-4 h-4" /> Đã hủy
                  </span>
                  <span v-else 
                        class="flex items-center gap-1.5 px-2 py-1 rounded font-medium"
                        :class="item.participationStatus === 'STUDYING' ? 'text-green-600 bg-green-50' : 'text-gray-500 bg-gray-100'"
                  >
                      {{ item.participationStatus === 'STUDYING' ? 'Đang học' : 'Sắp khai giảng' }}
                  </span>
                </div>
              </div>

              <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
                <div class="flex items-center gap-2 text-sm">
                  <Clock class="w-4 h-4 text-orange-500" />
                  <span class="text-gray-600">Buổi tiếp: </span>
                  <span class="font-bold text-gray-900">{{ item.nextSession ? formatDateTime(item.nextSession) : 'Chưa có lịch' }}</span>
                </div>
                <button 
                  v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())"
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId"
                  class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-lg font-bold text-sm shadow-md shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" /> Vào học
                </button>

                <button v-if="item.participationStatus?.toUpperCase() === 'COMPLETED'" @click="openFeedbackModal(item.classId, item.title, 'CLASS')" class="bg-orange-100 hover:bg-orange-200 text-orange-600 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                  <Star class="w-4 h-4" /> Đánh giá
                </button>
                
                <button v-else-if="item.participationStatus?.toUpperCase() === 'RATED'" @click="openFeedbackModal(item.classId, item.title, 'CLASS')" class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                  <MessageSquare class="w-4 h-4" /> Xem đánh giá
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'group-coaching'" class="animate-fade-in">
        <div v-if="store.pendingSurvey" class="mb-6 bg-gradient-to-r from-red-50 to-orange-50 border border-red-200 rounded-2xl p-5 flex flex-col md:flex-row items-center justify-between gap-4 shadow-sm">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 bg-red-100 rounded-full flex items-center justify-center shrink-0">
              <ClipboardList class="w-6 h-6 text-red-600" />
            </div>
            <div>
              <h3 class="text-red-800 font-bold text-lg">Bạn có bài đánh giá cần hoàn thành!</h3>
              <p class="text-red-600 text-sm mt-1">Hoàn thành bài test <strong>"{{ store.pendingSurvey.title }}"</strong> để AI xếp lớp.</p>
            </div>
          </div>
          <button @click="$router.push('/enrollment/survey-submit')" class="bg-red-600 hover:bg-red-700 text-white px-6 py-2.5 rounded-xl font-bold whitespace-nowrap shadow-md transition-all">Làm bài ngay</button>
        </div>

        <div v-if="journeyStatus?.currentStage === 'MATCHED'" class="mb-6 bg-gradient-to-r from-indigo-600 to-blue-700 rounded-2xl p-6 shadow-lg text-white flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
          <Sparkles class="absolute top-2 right-2 w-24 h-24 text-white opacity-10" />
          <div class="flex items-start gap-4 relative z-10">
            <div class="w-14 h-14 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center border border-white/30"><CheckCircle2 class="w-8 h-8 text-white" /></div>
            <div>
              <h3 class="font-extrabold text-xl mb-1">AI Đã ghép lớp thành công!</h3>
              <p class="text-indigo-100 text-sm leading-relaxed max-w-xl">Lớp học <strong class="text-white">"{{ journeyStatus.className || 'Phân loại tự động' }}"</strong> đã sẵn sàng. Vui lòng thanh toán phần học phí còn lại.</p>
            </div>
          </div>
          <button @click="$router.push({ name: 'MatchedCheckout', params: { id: journeyStatus.matchedClassId } })" class="bg-white text-indigo-600 hover:bg-indigo-50 px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-md transition-all flex items-center gap-2 relative z-10">
            <CreditCard class="w-5 h-5" /> Thanh toán ngay
          </button>
        </div>

        <div v-else-if="journeyStatus?.currentStage === 'WAITING_POOL'" class="mb-6 bg-white border border-indigo-100 rounded-2xl p-6 flex flex-col md:flex-row gap-6 items-center">
          <div class="relative w-20 h-20 flex items-center justify-center">
            <div class="absolute inset-0 border-4 border-indigo-100 rounded-full"></div>
            <div class="absolute inset-0 border-4 border-indigo-500 rounded-full border-t-transparent animate-spin"></div>
            <Search class="w-8 h-8 text-indigo-600" />
          </div>
          <div class="flex-1 text-center md:text-left">
            <h3 class="text-lg font-bold text-gray-900">AI Đang tìm kiếm đồng đội...</h3>
            <p class="text-gray-500 text-sm mt-1">Đang chờ lớp cho <strong>{{ journeyStatus.pathwayName }}</strong>.</p>
          </div>
          <button @click="$router.push({ name: 'WaitingPool' })" class="bg-indigo-50 hover:bg-indigo-100 text-indigo-700 px-6 py-2.5 rounded-xl font-bold border border-indigo-200">Xem Bể chờ</button>
        </div>

        <div v-if="myGroupCoaching.length === 0 && (!journeyStatus || ['NO_PACKAGE', 'READY_TO_BOOK'].includes(journeyStatus.currentStage))" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Users class="w-16 h-16 text-indigo-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có lớp Coaching Nhóm nào</h3>
          <router-link :to="{ name: 'CoachingOrientation' }" class="text-indigo-600 font-bold hover:underline">Làm khảo sát ngay →</router-link>
        </div>

        <div v-else class="space-y-6 mt-6">
          <div v-for="item in myGroupCoaching" :key="item.classId" class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-xl hover:border-indigo-300 transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden"> 
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-indigo-500 rounded-l-2xl"></div>
            <div class="flex-1 flex flex-col justify-between pl-2">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h3 class="text-xl font-bold text-gray-900">{{ item.title }}</h3>
                  <span class="bg-indigo-50 text-indigo-600 text-xs font-bold px-3 py-1 rounded-full border border-indigo-100">LỘ TRÌNH CHUYÊN SÂU</span>
                </div>
                <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1.5 rounded-lg border border-gray-100">
                    <User class="w-4 h-4 text-indigo-500" /> Mentor: <strong class="text-gray-800">{{ item.instructorName || 'Đang cập nhật' }}</strong>
                  </span>
                  <span v-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium text-red-600 bg-red-50 border border-red-100">
                    <X class="w-4 h-4" /> Đã hủy
                  </span>
                  <span v-else class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium border" :class="item.participationStatus === 'STUDYING' ? 'text-green-600 bg-green-50 border-green-100' : 'text-gray-600 bg-gray-50 border-gray-200'">
                    <CheckCircle2 class="w-4 h-4" v-if="item.participationStatus === 'STUDYING'" /> {{ item.participationStatus === 'STUDYING' ? 'Đang tham gia' : 'Chờ khai giảng' }}
                  </span>
                </div>
              </div>

              <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
                <div class="flex items-center gap-2 text-sm">
                  <Clock class="w-4 h-4 text-indigo-500" />
                  <span class="text-gray-600">Lịch học tiếp theo: </span>
                  <span class="font-bold text-gray-900 bg-indigo-50 px-2 py-0.5 rounded">{{ item.nextSession ? formatDateTime(item.nextSession) : 'Đang sắp xếp' }}</span>
                </div>

               <button 
                  v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())"
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId || !item.nextSession"
                  class="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" /> Vào phòng Meet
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
          <router-link to="/enrollment/packages" class="text-orange-600 font-bold hover:underline">Xem lịch Workshop →</router-link>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div 
            v-for="item in myWorkshops" 
            :key="item.classId"
            class="relative bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden hover:shadow-xl transition-all duration-300 flex"
          >
            <div class="w-24 bg-orange-50 border-r border-dashed border-orange-200 flex flex-col items-center justify-center text-orange-600 p-2 shrink-0">
              <span class="text-xs font-bold uppercase">{{ getMonth(item.nextSession) }}</span>
              <span class="text-4xl font-extrabold">{{ getDay(item.nextSession) }}</span>
            </div>

            <div class="flex-1 p-5 flex flex-col">
              <div class="flex justify-between items-start mb-2">
                <span class="bg-gray-900 text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Workshop</span>
                <span v-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" class="text-xs text-red-600 font-bold flex items-center gap-1">Đã hủy</span>
                <span v-else class="text-xs text-green-600 font-bold flex items-center gap-1"><span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span> Sắp diễn ra</span>
              </div>
              <h3 class="text-lg font-bold text-gray-900 mb-2">{{ item.title }}</h3>
              <div class="text-sm text-gray-500 flex items-center gap-2 mb-4">
                <Clock class="w-4 h-4 text-orange-400" />
                {{ item.nextSession ? formatDateTime(item.nextSession) : 'Đang cập nhật giờ' }}
              </div>
              <div class="mt-auto pt-4 border-t border-gray-100 flex justify-end">
               <button 
                  v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())"
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId"
                  class="bg-orange-500 hover:bg-orange-600 text-white px-6 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Video class="w-4 h-4" /> Tham gia ngay
                </button>
                <button v-if="item.participationStatus?.toUpperCase() === 'COMPLETED'" @click="openFeedbackModal(item.classId, item.title, 'CLASS')" class="bg-orange-100 hover:bg-orange-200 text-orange-600 px-5 py-2 rounded-lg font-bold text-sm">Đánh giá</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'coaching'" class="animate-fade-in">
        <div v-if="visibleCoachingSessions.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Mic class="w-16 h-16 text-purple-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có lịch Coaching nào</h3>
          <router-link to="/enrollment/packages" class="text-purple-600 font-bold hover:underline">Tìm Mentor ngay →</router-link>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div 
            v-for="session in visibleCoachingSessions" 
            :key="session.id"
            class="bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-lg transition-all duration-300 flex flex-col relative overflow-hidden cursor-pointer"
            @click="openCoachingDetail(session)"
          >
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-purple-500"></div>
            <div class="p-6 flex-1 flex flex-col">
              <div class="flex justify-between items-start mb-4">
                <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">Coaching 1-1</span>
                <span v-if="['CANCELED', 'CANCELLED'].includes(session.status?.toUpperCase())" class="bg-red-100 text-red-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase"><X class="w-3 h-3 inline" /> Đã hủy</span>
                <span v-else-if="session.paymentStatus === 'PENDING' || !session.isPaid" class="bg-orange-100 text-orange-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase"><AlertCircle class="w-3 h-3 inline" /> Chờ thanh toán</span>
                <span v-else class="bg-green-100 text-green-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase"><CheckCircle2 class="w-3 h-3 inline" /> Đã thanh toán</span>
              </div>
              <h3 class="text-lg font-bold text-gray-900 mb-4">{{ session.title || 'Phiên Coaching 1-1 Chuyên Sâu' }}</h3>
              <div class="space-y-2.5 text-sm text-gray-600">
                <div class="flex items-start gap-2"><Clock class="w-4 h-4 text-purple-400" /><span>Lịch học: {{ session.scheduleTime || 'Lịch linh hoạt' }}</span></div>
                <div class="flex items-center gap-2"><BookOpen class="w-4 h-4 text-purple-400" /><span>Thời lượng: {{ session.slots?.length || 0 }} buổi</span></div>
                <div class="flex items-center gap-2"><User class="w-4 h-4 text-purple-400" /><span>Mentor: <strong class="text-purple-700">{{ session.instructorName || 'Đang sắp xếp' }}</strong></span></div>
              </div>
            </div>
            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex gap-3 justify-end items-center">
              <button class="px-4 py-2 rounded-lg font-bold text-sm bg-white border border-gray-200 text-gray-700">Chi tiết</button>
              <button v-if="session.paymentStatus === 'PENDING' || !session.isPaid" @click.stop="handleOpenPayment(session)" class="px-5 py-2 rounded-lg font-bold text-sm bg-blue-600 text-white"><CreditCard class="w-4 h-4 inline" /> Thanh toán</button>
            </div>
          </div>
        </div>
      </div>

    </div> 

    <FeedbackModal ref="feedbackModalRef" />
    <CoachingTimelineModal ref="coachingModalRef" />

  </div>
</template>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.overflow-x-auto::-webkit-scrollbar { display: none; }
.overflow-x-auto { -ms-overflow-style: none; scrollbar-width: none; }
</style>