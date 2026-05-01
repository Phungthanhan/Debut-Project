// frontend/src/modules/enrollment/pages/MyLearningPage.vue
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useEnrollmentStore } from '../store';
import { useCoachingGroupStore } from '../../coaching_group/stores/coaching_group.store';
import { GraduationCap, Ticket, Mic, Users, Star, Edit3, Loader2 } from 'lucide-vue-next';

// 1. IMPORT TRỰC TIẾP CÁC COMPONENT THEO CÁCH TRUYỀN THỐNG
import FeedbackModal from '../components/FeedbackModal.vue';
import CourseTab from '../components/tabs/CourseTab.vue';
import GroupCoachingTab from '../components/tabs/GroupCoachingTab.vue';
import WorkshopTab from '../components/tabs/WorkshopTab.vue';
import Coaching11Tab from '../components/tabs/Coaching11Tab.vue';

const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();

const activeTab = ref<"courses" | "workshops" | "group-coaching" | "coaching">("courses");
const feedbackModalRef = ref<InstanceType<typeof FeedbackModal> | null>(null);

// 2. ĐỒNG BỘ DỮ LIỆU KHI VÀO TRANG
onMounted(async () => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule();
  store.fetchPendingSurvey();
  coachingStore.fetchJourneyStatus();
  store.fetchPendingCoachingOrders();
});

// 3. LOGIC TÍNH TOÁN SỐ LƯỢNG CHO BADGE Ở HEADER
const myCoursesCount = computed(() => 
  store.myClasses.filter((c) => c.classTypeName !== "WORKSHOP" && c.classTypeName !== "GROUP_COACHING" && !c.title.toLowerCase().includes("workshop")).length
);

const myGroupCoachingCount = computed(() => 
  store.myClasses.filter((c) => c.classTypeName === "GROUP_COACHING").length
);

const myWorkshopsCount = computed(() => 
  store.myClasses.filter((c) => c.classTypeName === "WORKSHOP" || c.title.toLowerCase().includes("workshop")).length
);

const my1on1Count = computed(() => {
  const allCoaching = [...store.myCoachingSessions, ...store.pendingCoachingOrders];
  const uniqueCoaching = Array.from(new Map(allCoaching.map((item) => [item.id, item])).values());
  return uniqueCoaching.length;
});

// 4. TỔNG HỢP CÁC ĐÁNH GIÁ CHƯA HOÀN THÀNH (DÙNG CHUNG CHO TOÀN TRANG)
const pendingFeedbacks = computed(() => {
  const pending: { id: number; title: string; type: string }[] = [];
  
  // 4.1 Khóa học & Workshop
  store.myClasses.forEach((c) => {
    if (c.classTypeName !== 'GROUP_COACHING' && c.participationStatus?.toUpperCase() === 'COMPLETED') {
      let type = 'CLASS';
      if (c.classTypeName === 'WORKSHOP' || c.title.toLowerCase().includes('workshop')) type = 'WORKSHOP';
      pending.push({ id: c.classId, title: c.title, type });
    }
  });

  // 4.2 Lộ trình Coaching Nhóm
  const jStatus = coachingStore.journeyStatus;
  if (jStatus?.currentStage?.toUpperCase() === 'COMPLETED' && jStatus.pathwayId && !jStatus.rated) {
      pending.push({ 
        id: jStatus.pathwayId as number, 
        title: `Hoàn thành lộ trình: ${jStatus.pathwayName || 'Coaching Nhóm'}`, 
        type: 'GROUP_COACHING' 
      });
  }

  // 4.3 Coaching 1-1
  const allCoaching = [...store.myCoachingSessions, ...store.pendingCoachingOrders];
  const uniqueCoaching = Array.from(new Map(allCoaching.map((item) => [item.id, item])).values());
  uniqueCoaching.forEach((c) => {
    if (c.status?.toUpperCase() === 'COMPLETED') {
      pending.push({ id: c.id, title: c.title || 'Coaching 1-1', type: 'COACHING_1_1' });
    }
  });

  return pending;
});

const openFeedbackModal = (classId: number, title: string, type: string = "CLASS") => {
  feedbackModalRef.value?.open(classId, title, type);
};

const handleFeedbackSuccess = () => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule();
  coachingStore.fetchJourneyStatus();
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20 font-sans">
    <!-- ========================================== -->
    <!-- 1. HEADER & MENU ĐIỀU HƯỚNG TABS           -->
    <!-- ========================================== -->
    <div class="bg-white border-b border-gray-200 pt-8 pb-4 sticky top-0 z-10 shadow-sm">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-end gap-4">
          <div>
            <h1 class="text-3xl font-extrabold text-gray-900">Không gian học tập</h1>
            <p class="text-gray-500 mt-1 text-sm">Quản lý lịch học và các sự kiện bạn đã đăng ký.</p>
          </div>

          <div class="flex p-1 bg-gray-100 rounded-lg overflow-x-auto w-full md:w-auto custom-scrollbar-hide">
            <button @click="activeTab = 'courses'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'courses' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">
              <GraduationCap class="w-4 h-4" /> Khóa học
              <span class="ml-1 bg-blue-100 text-blue-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myCoursesCount }}</span>
            </button>

            <button @click="activeTab = 'group-coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2 relative"
              :class="activeTab === 'group-coaching' ? 'bg-white text-indigo-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">
              <Users class="w-4 h-4" /> Coaching Nhóm
              <span class="ml-1 bg-indigo-100 text-indigo-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myGroupCoachingCount }}</span>
              <span v-if="store.pendingSurvey || coachingStore.journeyStatus?.currentStage === 'MATCHED'" class="absolute -top-1 -right-1 w-3 h-3 bg-red-500 border-2 border-white rounded-full animate-pulse"></span>
            </button>

            <button @click="activeTab = 'workshops'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'workshops' ? 'bg-white text-orange-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">
              <Ticket class="w-4 h-4" /> Workshop
              <span class="ml-1 bg-orange-100 text-orange-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myWorkshopsCount }}</span>
            </button>

            <button @click="activeTab = 'coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'coaching' ? 'bg-white text-purple-600 shadow-sm' : 'text-gray-500 hover:text-gray-700'">
              <Mic class="w-4 h-4" /> Coaching 1-1
              <span class="ml-1 bg-purple-100 text-purple-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ my1on1Count }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 2. BANNER ĐÁNH GIÁ (GLOBAL FEEDBACK)       -->
    <!-- ========================================== -->
    <div v-if="pendingFeedbacks.length > 0" class="container mx-auto px-4 mt-8 mb-2 animate-fade-in">
      <div class="bg-gradient-to-r from-orange-50 to-amber-50 border border-orange-200 rounded-2xl p-5 shadow-sm">
        <div class="flex items-center gap-3 mb-4">
          <div class="w-10 h-10 bg-orange-100 rounded-full flex items-center justify-center shrink-0">
            <Star class="w-5 h-5 text-orange-600 fill-orange-500" />
          </div>
          <div>
            <h3 class="text-lg font-bold text-orange-900">Bạn có {{ pendingFeedbacks.length }} đánh giá cần hoàn thành</h3>
            <p class="text-sm text-orange-700">Đánh giá của bạn giúp chúng tôi cải thiện chất lượng giảng dạy tốt hơn.</p>
          </div>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          <div v-for="item in pendingFeedbacks" :key="item.id + item.type" class="bg-white p-4 rounded-xl border border-orange-100 flex flex-col justify-between gap-3 shadow-sm hover:shadow-md transition-all">
            <p class="text-sm font-bold text-gray-800 line-clamp-2" :title="item.title">{{ item.title }}</p>
            <button @click="openFeedbackModal(item.id, item.title, item.type)" class="w-full py-2 bg-orange-100 hover:bg-orange-500 hover:text-white text-orange-600 font-bold rounded-lg text-sm transition-colors flex items-center justify-center gap-2">
              <Edit3 class="w-4 h-4" /> Đánh giá ngay
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 3. KHU VỰC RENDER NỘI DUNG TAB (V-IF)      -->
    <!-- ========================================== -->
    <div class="container mx-auto px-4 py-8">
      
      <div v-if="store.isFetchingClasses || store.isFetchingCoaching" class="flex flex-col items-center justify-center py-20">
        <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
        <p class="text-gray-400">Đang đồng bộ dữ liệu...</p>
      </div>

      <template v-else>
        <CourseTab v-if="activeTab === 'courses'" />
        <GroupCoachingTab v-else-if="activeTab === 'group-coaching'" />
        <WorkshopTab v-else-if="activeTab === 'workshops'" />
        <Coaching11Tab v-else-if="activeTab === 'coaching'" />
      </template>

    </div>

    <!-- COMPONENT MODAL ĐÁNH GIÁ TOÀN CỤC -->
    <FeedbackModal ref="feedbackModalRef" @success="handleFeedbackSuccess" /> 
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.custom-scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.custom-scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>