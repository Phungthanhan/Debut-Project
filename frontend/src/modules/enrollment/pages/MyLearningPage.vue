// frontend/src/modules/enrollment/pages/MyLearningPage.vue
<script setup lang="ts">
import { TermService } from "@/modules/terms/service/term.service";
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router'; 
import { useEnrollmentStore } from '../store';
import { useCoachingGroupStore } from '../../coaching_group/stores/coaching_group.store';
import { 
  Clock, User, PlayCircle, BookOpen, AlertCircle, Loader2, 
  CalendarDays, Video, Edit3, GraduationCap, Ticket,
  Mic, X, CheckCircle2, Users, ClipboardList, Search, CreditCard, Sparkles, MessageSquare, Star,
  AlertTriangle, RefreshCcw, DollarSign
} from 'lucide-vue-next';
import { ElMessage } from 'element-plus';
import FeedbackModal from '../components/FeedbackModal.vue';
import CoachingTimelineModal from '../components/CoachingTimelineModal.vue';
// Nhớ Import EnrollmentService 
import { EnrollmentAPI } from '../services/api';
import type { MyLearningItem } from "../models";

const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();
const router = useRouter();
const activeTab = ref<"courses" | "workshops" | "group-coaching" | "coaching">(
  "courses",
);
const journeyStatus = computed(() => coachingStore.journeyStatus);
const feedbackModalRef = ref<InstanceType<typeof FeedbackModal> | null>(null);
const coachingModalRef = ref<InstanceType<typeof CoachingTimelineModal> | null>(null);
const showTermDialog = ref(false);
const coachingTerm = ref<any>(null);
const pendingPaymentSession = ref<any>(null);
const showRescheduleModal = ref(false);
const availableClasses = ref<any[]>([]);
const isLoadingAvailableClasses = ref(false);
const selectedNewClassId = ref<number | null>(null);
const currentParticipationForReschedule = ref<any>(null);
const isSubmittingReschedule = ref(false);
const showTransferModal = ref(false);
const transferClasses = ref<any[]>([]);
const isLoadingTransferClasses = ref(false);
const selectedTransferClassId = ref<number | null>(null);
const isSubmittingTransfer = ref(false);

const openRescheduleModal = async (classItem: any) => {
  currentParticipationForReschedule.value = classItem;
  showRescheduleModal.value = true;
  selectedNewClassId.value = null;
  isLoadingAvailableClasses.value = true;

  // BỎ LỌC 2 TIẾNG Ở ĐÂY ĐỂ MODAL VẪN HIỂN THỊ DANH SÁCH LỚP BÌNH THƯỜNG
  try {
    const res: any = await EnrollmentAPI.getAvailableClassesForReschedule(classItem.participationId);
    const data = res.data?.result || res.result;
    
    if (data) {
        availableClasses.value = data.filter((cls: any) => {
            const isFuture = cls.startDate && new Date(cls.startDate).getTime() > Date.now();
            const isOpen = cls.status === 'OPEN';
            return isFuture && isOpen;
        });
    } else {
        availableClasses.value = [];
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Không thể tải danh sách lớp khả dụng.");
    availableClasses.value = [];
  } finally {
    isLoadingAvailableClasses.value = false;
  }
};

const submitReschedule = async () => {
  if (!selectedNewClassId.value) return;
  const TWO_HOURS_IN_MS = 2 * 60 * 60 * 1000;
  const timeUntilClass = currentParticipationForReschedule.value.startTime 
    ? new Date(currentParticipationForReschedule.value.startTime).getTime() - Date.now() 
    : 0;
  
  if (timeUntilClass < TWO_HOURS_IN_MS) {
    // Nếu vi phạm luật 2 tiếng mới bắn thông báo chặn lại
    ElMessage.warning("Bạn chỉ có thể đổi lịch ít nhất 2 tiếng trước khi lớp hiện tại bắt đầu!");
    return;
  }

  isSubmittingReschedule.value = true;
  try {
    await EnrollmentAPI.rescheduleClass(
        currentParticipationForReschedule.value.participationId, 
        selectedNewClassId.value
    );
    ElMessage.success("Đổi lịch học thành công!");
    showRescheduleModal.value = false;
    
    await store.fetchMyClasses();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Đổi lịch thất bại. Vui lòng thử lại!");
  } finally {
    isSubmittingReschedule.value = false;
  }
};
const goToWorkshopDetail = (item: MyLearningItem) => {
  const targetId = item.packageId || item.serviceId;
  
  if (!targetId) {
    ElMessage.error("Lỗi dữ liệu: Backend chưa trả về packageId/serviceId cho sự kiện này!");
    return;
  }
  router.push({ name: "WorkshopDetail", params: { id: targetId } });
};
// --- 2. LOGIC XỬ LÝ KHI LỚP BỊ HỦY ---
const showResolutionDialog = ref(false);
const selectedPendingClass = ref<any>(null);
const isResolving = ref(false);

const openResolutionDialog = (cls: any) => {
  selectedPendingClass.value = cls;
  showResolutionDialog.value = true;
};

// Hàm xử lý Hoàn tiền
const handleRefund = async () => {
  try {
    isResolving.value = true;
    console.log("Dữ liệu lớp học hiện tại:", selectedPendingClass.value);
    const targetId =
      selectedPendingClass.value.participationId ||
      selectedPendingClass.value.id;

    if (!targetId) {
      return ElMessage.error("Không tìm thấy ID đăng ký của lớp học này!");
    }

    await EnrollmentAPI.resolveRefund(targetId);

    ElMessage.success("Đã hoàn tiền vào ví thành công!");
    showResolutionDialog.value = false;
    await store.fetchMyClasses();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Lỗi hoàn tiền");
  } finally {
    isResolving.value = false;
  }
};

// Hàm xử lý Đổi lớp
const handleTransfer = async () => {
  const targetId = selectedPendingClass.value.participationId || selectedPendingClass.value.id;
  if (!targetId) {
    return ElMessage.error("Không tìm thấy ID đăng ký của lớp học này!");
  }

  // Đóng dialog quyết định cũ để mở modal chọn lớp
  showResolutionDialog.value = false;
  showTransferModal.value = true;
  selectedTransferClassId.value = null;
  isLoadingTransferClasses.value = true;

  try {
    // Sử dụng chung API lấy lớp khả dụng (cùng Service, đang OPEN)
    const res: any = await EnrollmentAPI.getAvailableClassesForReschedule(targetId);
    const data = res.data?.result || res.result;
    
    if (data) {
        transferClasses.value = data.filter((cls: any) => {
            const isFuture = cls.startDate && new Date(cls.startDate).getTime() > Date.now();
            const isOpen = cls.status === 'OPEN';
            return isFuture && isOpen;
        });
    }
  } catch (error: any) {
    ElMessage.error("Không thể tải danh sách lớp học mới.");
  } finally {
    isLoadingTransferClasses.value = false;
  }
};

const submitTransfer = async () => {
  if (!selectedTransferClassId.value) return;

  const targetId = selectedPendingClass.value.participationId || selectedPendingClass.value.id;
  
  isSubmittingTransfer.value = true;
  try {
    await EnrollmentAPI.resolveTransfer(targetId, selectedTransferClassId.value);
    
    ElMessage.success("Đã chuyển bạn sang lớp học mới thành công!");
    showTransferModal.value = false;
    
    await store.fetchMyClasses();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Lỗi khi chuyển lớp.");
  } finally {
    isSubmittingTransfer.value = false;
  }
};

onMounted(async () => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule();
  store.fetchPendingSurvey();
  coachingStore.fetchJourneyStatus();
  store.fetchPendingCoachingOrders();

  try {
    const res: any = await TermService.getActiveTerm("COACHING_1_1");
    if (res.result) {
      coachingTerm.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi khi tải điều khoản Coaching 1:1:", error);
  }
});

// --- LỌC DATA ---
const myWorkshops = computed(() =>
  store.myClasses.filter(
    (c) =>
      c.classTypeName === "WORKSHOP" ||
      c.title.toLowerCase().includes("workshop"),
  ),
);
const myGroupCoaching = computed(() =>
  store.myClasses.filter((c) => c.classTypeName === "GROUP_COACHING"),
);
const myCourses = computed(() =>
  store.myClasses.filter(
    (c) =>
      c.classTypeName !== "WORKSHOP" &&
      c.classTypeName !== "GROUP_COACHING" &&
      !c.title.toLowerCase().includes("workshop"),
  ),
);

const visibleCoachingSessions = computed(() => {
  const allCoaching = [
    ...store.myCoachingSessions,
    ...store.pendingCoachingOrders,
  ];
  return Array.from(
    new Map(allCoaching.map((item) => [item.id, item])).values(),
  );
});

const jStatus = coachingStore.journeyStatus;
// --- TỔNG HỢP CÁC ĐÁNH GIÁ CHƯA HOÀN THÀNH ---
const pendingFeedbacks = computed(() => {
  const pending: { id: number; title: string; type: string }[] = [];
  
  // 1. Khóa học & Workshop (Bỏ qua Group Coaching lẻ ở đây)
  store.myClasses.forEach((c) => {
    if (c.classTypeName !== 'GROUP_COACHING' && c.participationStatus?.toUpperCase() === 'COMPLETED') {
      let type = 'CLASS';
      if (c.classTypeName === 'WORKSHOP' || c.title.toLowerCase().includes('workshop')) type = 'WORKSHOP';
      pending.push({ id: c.classId, title: c.title, type });
    }
  });

  // 2. 🌟 SỬA TẠI ĐÂY: Đánh giá Lộ trình Coaching Nhóm
  const jStatus = coachingStore.journeyStatus;
  // Dùng currentStage thay vì status. Kiểm tra thêm !jStatus.rated để ẩn khi đã đánh giá.
  if (jStatus?.currentStage?.toUpperCase() === 'COMPLETED' && jStatus.pathwayId && !jStatus.rated) {
      pending.push({ 
        id: jStatus.pathwayId as number, 
        title: `Hoàn thành lộ trình: ${jStatus.pathwayName || 'Coaching Nhóm'}`, 
        type: 'GROUP_COACHING' 
      });
  }

  // 3. Coaching 1-1
  visibleCoachingSessions.value.forEach((c) => {
    if (c.status?.toUpperCase() === 'COMPLETED') {
      pending.push({ id: c.id, title: c.title, type: 'COACHING_1_1' });
    }
  });

  return pending;
});

// --- FORMAT THỜI GIAN ---
const formatDateTime = (isoStr: string) => {
  if (!isoStr) return "Đang cập nhật";
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, "0")} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};
const getDay = (isoStr: string) =>
  !isoStr ? "--" : new Date(isoStr).getDate();
const getMonth = (isoStr: string) =>
  !isoStr ? "--" : `Tháng ${new Date(isoStr).getMonth() + 1}`;

// THÊM HÀM NÀY: Kiểm tra xem đã đến giờ học chưa
const isTimeToLearn = (timeStr: string) => {
  if (!timeStr) return false;
  return new Date(timeStr).getTime() <= Date.now();
};

// --- LOGIC VÀO LỚP HỌC (COURSES & WORKSHOPS) ---
const joiningClassId = ref<number | null>(null);

const handleJoinClass = async (classId: number) => {
  if (joiningClassId.value) return;
  joiningClassId.value = classId;
  try {
    await store.joinClass(classId);
    ElMessage.success("Đang chuyển hướng đến lớp học...");
  } catch (error) {
    ElMessage.error("Chưa tới giờ học hoặc không thể vào lớp lúc này.");
  } finally {
    joiningClassId.value = null;
  }
};

// THÊM HÀM NÀY: Kiểm tra xem lớp có đủ điều kiện đổi lịch không
// KIỂM TRA ĐIỀU KIỆN HIỆN NÚT ĐỔI LỊCH
const canReschedule = (item: any) => {
  if (item.participationStatus !== 'REGISTERED') return false;
  if ((item.rescheduleCount || 0) <= 0) return false;
    if (item.startTime && new Date(item.startTime).getTime() <= Date.now()) {
    return false;
  }
  
  return true;
};

// Thay id: item.packageId thành id: item.classId
const goToCourseDetail = (item: any) => {
  // Bỏ luôn đoạn check packageId đi cho gọn
  if (!item.classId) {
    ElMessage.warning("Không tìm thấy ID của lớp học này!");
    return;
  }
  router.push({ name: "DetailPublicClass", params: { id: item.classId } });
};

// SỬA LẠI HÀM NÀY
const handleOpenPayment = async (session: any) => {
  // Nếu hệ thống có thiết lập Điều khoản Coaching 1:1
  if (coachingTerm.value) {
    try {
      const res: any = await TermService.checkAcceptance("COACHING_1_1");
      if (!res.result) {
        pendingPaymentSession.value = session;
        showTermDialog.value = true;
        return; 
      }
    } catch (e) {
      console.error("Lỗi check điều khoản:", e);
    }
  }

  router.push({ name: 'PendingOrders' });
};

const handleAcceptCoachingTerm = async () => {
  try {
    await TermService.acceptTerm(coachingTerm.value.id);
    showTermDialog.value = false;
    
    // Đồng ý xong thì tự động đẩy sang trang thanh toán luôn
    if (pendingPaymentSession.value) {
      router.push({ name: 'PendingOrders' });
    }
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi xác nhận điều khoản.");
  }
};

// Gọi Modal từ Component Con
const openFeedbackModal = (
  classId: number,
  title: string,
  type: string = "CLASS",
) => {
  feedbackModalRef.value?.open(classId, title, type);
};

const handleFeedbackSuccess = () => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule();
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
            <h1 class="text-3xl font-extrabold text-gray-900">
              Không gian học tập
            </h1>
            <p class="text-gray-500 mt-1 text-sm">
              Quản lý lịch học và các sự kiện bạn đã đăng ký.
            </p>
          </div>

          <div class="flex p-1 bg-gray-100 rounded-lg overflow-x-auto w-full md:w-auto custom-scrollbar-hide">
            <button @click="activeTab = 'courses'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'courses'
                ? 'bg-white text-blue-600 shadow-sm'
                : 'text-gray-500 hover:text-gray-700'
                ">
              <GraduationCap class="w-4 h-4" /> Khóa học
              <span class="ml-1 bg-blue-100 text-blue-600 px-1.5 py-0.5 rounded-full text-[10px]">{{ myCourses.length
              }}</span>
            </button>

            <button @click="activeTab = 'group-coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2 relative"
              :class="activeTab === 'group-coaching'
                ? 'bg-white text-indigo-600 shadow-sm'
                : 'text-gray-500 hover:text-gray-700'
                ">
              <Users class="w-4 h-4" /> Coaching Nhóm
              <span class="ml-1 bg-indigo-100 text-indigo-600 px-1.5 py-0.5 rounded-full text-[10px]">{{
                myGroupCoaching.length }}</span>
              <span v-if="
                store.pendingSurvey ||
                journeyStatus?.currentStage === 'MATCHED'
              "
                class="absolute -top-1 -right-1 w-3 h-3 bg-red-500 border-2 border-white rounded-full animate-pulse"></span>
            </button>

            <button @click="activeTab = 'workshops'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'workshops'
                ? 'bg-white text-orange-600 shadow-sm'
                : 'text-gray-500 hover:text-gray-700'
                ">
              <Ticket class="w-4 h-4" /> Workshop
              <span class="ml-1 bg-orange-100 text-orange-600 px-1.5 py-0.5 rounded-full text-[10px]">{{
                myWorkshops.length }}</span>
            </button>
            <button @click="activeTab = 'coaching'"
              class="px-4 py-2 whitespace-nowrap rounded-md text-sm font-bold transition-all flex items-center gap-2"
              :class="activeTab === 'coaching'
                ? 'bg-white text-purple-600 shadow-sm'
                : 'text-gray-500 hover:text-gray-700'
                ">
              <Mic class="w-4 h-4" /> Coaching 1-1
              <span class="ml-1 bg-purple-100 text-purple-600 px-1.5 py-0.5 rounded-full text-[10px]">{{
                visibleCoachingSessions.length }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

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
            <div v-for="item in pendingFeedbacks" :key="item.id + item.type"
              class="bg-white p-4 rounded-xl border border-orange-100 flex flex-col justify-between gap-3 shadow-sm hover:shadow-md transition-all">
              <p class="text-sm font-bold text-gray-800 line-clamp-2" :title="item.title">{{ item.title }}</p>
              <button @click="openFeedbackModal(item.id, item.title, item.type)"
                class="w-full py-2 bg-orange-100 hover:bg-orange-500 hover:text-white text-orange-600 font-bold rounded-lg text-sm transition-colors flex items-center justify-center gap-2">
                <Edit3 class="w-4 h-4" /> Đánh giá ngay
              </button>
            </div>
          </div>
        </div>
      </div>

    <div class="container mx-auto px-4 py-8">
      <div v-if="store.isFetchingClasses || store.isFetchingCoaching"
        class="flex flex-col items-center justify-center py-20">

        <div v-if="store.pendingSurvey"
          class="mb-8 bg-gradient-to-r from-orange-50 to-red-50 border border-orange-200 rounded-2xl p-5 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4 animate-in fade-in zoom-in duration-300">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-orange-100 text-orange-600 rounded-full flex items-center justify-center shrink-0 animate-bounce">
              <AlertTriangle class="w-6 h-6" />
            </div>
            <div>
              <h3 class="text-lg font-bold text-gray-900">Bạn có một bài đánh giá chưa hoàn thành!</h3>
              <p class="text-sm text-gray-600 mt-1">
                Vui lòng hoàn tất bài <strong class="text-orange-600">"{{ store.pendingSurvey.title }}"</strong> để hệ
                thống AI sắp xếp lộ trình tiếp theo cho bạn.
              </p>
            </div>
          </div>
          <button @click="router.push('/enrollment/survey-submit')"
            class="w-full md:w-auto px-6 py-3 bg-orange-500 hover:bg-orange-600 text-white font-bold rounded-xl shadow-md shadow-orange-200 transition-all whitespace-nowrap flex items-center justify-center gap-2">
            Làm bài ngay
          </button>
        </div>
      </div>

      <div v-if="store.isFetchingClasses || store.isFetchingCoaching"
        class="flex flex-col items-center justify-center py-20">
        <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
        <p class="text-gray-400">Đang đồng bộ dữ liệu...</p>
      </div>

      <div v-else-if="activeTab === 'courses'" class="animate-fade-in">
        <div v-if="myCourses.length === 0"
          class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <BookOpen class="w-16 h-16 text-gray-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có khóa học nào</h3>
          <p class="text-gray-500 mb-6">
            Bạn chưa đăng ký khóa học chuyên sâu nào.
          </p>
          <router-link to="/enrollment/packages" class="text-blue-600 font-bold hover:underline">Tìm khóa học ngay
            →</router-link>
        </div>

        <div v-else class="space-y-6">
          <div v-for="item in myCourses" :key="item.classId"
            class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-lg transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden">
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500 rounded-l-2xl"></div>

            <div class="w-full md:w-64 h-40 rounded-xl overflow-hidden bg-gray-100 shrink-0 relative cursor-pointer"
              @click="goToCourseDetail(item)">
              <img v-if="item.thumbnail" :src="item.thumbnail"
                class="w-full h-full object-cover transition-transform group-hover:scale-105" />
              <div v-else
                class="w-full h-full flex items-center justify-center bg-blue-50 text-blue-300 font-bold text-xl">
                COURSE
              </div>
              <div
                class="absolute inset-0 bg-black/20 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                <div class="bg-white/90 p-3 rounded-full text-blue-600 shadow-lg">
                  <PlayCircle class="w-8 h-8 fill-current" />
                </div>
              </div>
            </div>

            <div class="flex-1 flex flex-col justify-between">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h3 class="text-xl font-bold text-gray-900 group-hover:text-blue-600 transition-colors cursor-pointer"
                    @click="goToCourseDetail(item)">
                    {{ item.title }}
                  </h3>
                </div>

                <div class="flex items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-100 px-2 py-1 rounded text-gray-600">
                    <User class="w-4 h-4" /> GV: {{ item.instructorName }}
                  </span>

                  <span v-if="item.participationStatus === 'PENDING_RESOLUTION'"
                    class="flex items-center gap-1.5 px-2 py-1 rounded font-medium text-red-600 bg-red-50">
                    <AlertTriangle class="w-4 h-4" /> Cần Quyết Định
                  </span>
                  <span v-else-if="
                    ['CANCELED', 'CANCELLED'].includes(
                      item.participationStatus?.toUpperCase(),
                    )
                  " class="flex items-center gap-1.5 px-2 py-1 rounded font-medium text-red-600 bg-red-50">
                    <AlertCircle class="w-4 h-4" /> Đã hủy
                  </span>
                  <span v-else class="flex items-center gap-1.5 px-2 py-1 rounded font-medium" 
                    :class="['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                      ? 'text-blue-600 bg-blue-50'
                      : item.participationStatus === 'STUDYING'
                        ? 'text-green-600 bg-green-50'
                        : 'text-gray-500 bg-gray-100'
                    ">
                    {{
                      ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                        ? "Đã hoàn thành"
                        : item.participationStatus === "STUDYING"
                          ? "Đang học"
                          : "Sắp khai giảng"
                    }}
                  </span>
                </div>
              </div>

              <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
                <div class="flex items-center gap-2 text-sm">
                  <Clock class="w-4 h-4 text-orange-500" />
                  <span class="text-gray-600">Buổi tiếp: </span>
                  <span class="font-bold text-gray-900">{{
                    item.nextSession
                      ? formatDateTime(item.nextSession)
                      : "Chưa có lịch"
                  }}</span>
                </div>

                <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger"
                  class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse"
                  @click="openResolutionDialog(item)">
                  <el-icon class="mr-2">
                    <AlertTriangle />
                  </el-icon> Chọn phương
                  án xử lý
                </el-button>

                <template v-else>
                  <template v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase(),)">
                    <button v-if="canReschedule(item)" 
                            @click="openRescheduleModal(item)"
                            class="bg-white border-2 border-orange-100 text-orange-600 hover:bg-orange-50 hover:border-orange-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                        <RefreshCcw class="w-4 h-4" /> 
                        Đổi lịch (Còn {{ item.rescheduleCount }} lượt)
                    </button>
                    <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)"
                      :disabled="joiningClassId === item.classId"
                      class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-lg font-bold text-sm shadow-md shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70">
                      <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                      <Video v-else class="w-4 h-4" /> Vào học
                    </button>

                    <button v-else @click="goToCourseDetail(item)"
                      class="bg-white border-2 border-blue-100 text-blue-600 hover:bg-blue-50 hover:border-blue-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                      <BookOpen class="w-4 h-4" /> Xem chi tiết
                    </button>
                  </template>
                  <button v-if="
                    item.participationStatus?.toUpperCase() === 'RATED'
                  " @click="
                      openFeedbackModal(item.classId, item.title, 'CLASS')
                      "
                    class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                    <MessageSquare class="w-4 h-4" /> Xem đánh giá
                  </button>
                </template>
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
              <h3 class="text-red-800 font-bold text-lg">
                Bạn có bài đánh giá cần hoàn thành!
              </h3>
              <p class="text-red-600 text-sm mt-1">
                Hoàn thành bài test
                <strong>"{{ store.pendingSurvey.title }}"</strong> để AI xếp
                lớp.
              </p>
            </div>
          </div>
          <button @click="$router.push('/enrollment/survey-submit')"
            class="bg-red-600 hover:bg-red-700 text-white px-6 py-2.5 rounded-xl font-bold whitespace-nowrap shadow-md transition-all">
            Làm bài ngay
          </button>
        </div>

        <div v-if="journeyStatus?.currentStage === 'MATCHED'"
          class="mb-6 bg-gradient-to-r from-indigo-600 to-blue-700 rounded-2xl p-6 shadow-lg text-white flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
          <Sparkles class="absolute top-2 right-2 w-24 h-24 text-white opacity-10" />
          <div class="flex items-start gap-4 relative z-10">
            <div
              class="w-14 h-14 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center border border-white/30">
              <CheckCircle2 class="w-8 h-8 text-white" />
            </div>
            <div>
              <h3 class="font-extrabold text-xl mb-1">
                AI Đã ghép lớp thành công!
              </h3>
              <p class="text-indigo-100 text-sm leading-relaxed max-w-xl">
                Lớp học
                <strong class="text-white">"{{
                  journeyStatus.className || "Phân loại tự động"
                }}"</strong>
                đã sẵn sàng. Vui lòng thanh toán phần học phí còn lại.
              </p>
            </div>
          </div>
          <button @click="
            $router.push({
              name: 'MatchedCheckout',
              params: { id: journeyStatus.matchedClassId },
            })
            "
            class="bg-white text-indigo-600 hover:bg-indigo-50 px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-md transition-all flex items-center gap-2 relative z-10">
            <CreditCard class="w-5 h-5" /> Thanh toán ngay
          </button>
        </div>

        <div v-else-if="journeyStatus?.currentStage === 'WAITING_POOL'"
          class="mb-6 bg-white border border-indigo-100 rounded-2xl p-6 flex flex-col md:flex-row gap-6 items-center">
          <div class="relative w-20 h-20 flex items-center justify-center">
            <div class="absolute inset-0 border-4 border-indigo-100 rounded-full"></div>
            <div class="absolute inset-0 border-4 border-indigo-500 rounded-full border-t-transparent animate-spin">
            </div>
            <Search class="w-8 h-8 text-indigo-600" />
          </div>
          <div class="flex-1 text-center md:text-left">
            <h3 class="text-lg font-bold text-gray-900">
              AI Đang tìm kiếm đồng đội...
            </h3>
            <p class="text-gray-500 text-sm mt-1">
              Đang chờ lớp cho <strong>{{ journeyStatus.pathwayName }}</strong>.
            </p>
          </div>
          <button @click="$router.push({ name: 'WaitingPool' })"
            class="bg-indigo-50 hover:bg-indigo-100 text-indigo-700 px-6 py-2.5 rounded-xl font-bold border border-indigo-200">
            Xem Bể chờ
          </button>
        </div>
        <div v-if="
          myGroupCoaching.length === 0 &&
          (!journeyStatus ||
            ['NO_PACKAGE', 'READY_TO_BOOK'].includes(
              journeyStatus.currentStage,
            ))
        " class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Users class="w-16 h-16 text-indigo-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">
            Chưa có lớp Coaching Nhóm nào
          </h3>
          <router-link :to="{ name: 'CoachingOrientation' }" class="text-indigo-600 font-bold hover:underline">Làm
            khảo sát ngay →</router-link>
        </div>

        <div v-else class="space-y-6 mt-6">
          <div v-for="item in myGroupCoaching" :key="item.classId"
            class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-xl hover:border-indigo-300 transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden">
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-indigo-500 rounded-l-2xl"></div>
            <div class="flex-1 flex flex-col justify-between pl-2">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h3 class="text-xl font-bold text-gray-900">
                    {{ item.title }}
                  </h3>
                  <span
                    class="bg-indigo-50 text-indigo-600 text-xs font-bold px-3 py-1 rounded-full border border-indigo-100">LỘ
                    TRÌNH CHUYÊN SÂU</span>
                </div>
                <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1.5 rounded-lg border border-gray-100">
                    <User class="w-4 h-4 text-indigo-500" /> Mentor:
                    <strong class="text-gray-800">{{
                      item.instructorName || "Đang cập nhật"
                    }}</strong>
                  </span>

                  <span v-if="item.participationStatus === 'PENDING_RESOLUTION'"
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium text-red-600 bg-red-50 border border-red-100">
                    <AlertTriangle class="w-4 h-4" /> Cần Quyết Định
                  </span>
                  <span v-else-if="
                    ['CANCELED', 'CANCELLED'].includes(
                      item.participationStatus?.toUpperCase(),
                    )
                  "
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium text-red-600 bg-red-50 border border-red-100">
                    <X class="w-4 h-4" /> Đã hủy
                  </span>
                  <span v-else class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium border transition-colors" 
                    :class="item.participationStatus?.toUpperCase() === 'STUDYING'
                      ? 'text-green-600 bg-green-50 border-green-100'
                      : ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                      ? 'text-blue-600 bg-blue-50 border-blue-100'
                      : 'text-gray-600 bg-gray-50 border-gray-200'
                  ">
                    <CheckCircle2 class="w-4 h-4" v-if="['STUDYING', 'COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())" />
                    {{
                      item.participationStatus?.toUpperCase() === "STUDYING"
                        ? "Đang tham gia"
                        : ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                        ? "Hoàn thành"
                        : "Chờ khai giảng"
                    }}
                  </span>
                </div>
              </div>

              <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
                <div class="flex items-center gap-2 text-sm">
                  <Clock class="w-4 h-4 text-indigo-500" />
                  <span class="text-gray-600">Lịch học tiếp theo: </span>
                  <span class="font-bold text-gray-900 bg-indigo-50 px-2 py-0.5 rounded">{{
                    item.nextSession
                      ? formatDateTime(item.nextSession)
                      : "Đang sắp xếp"
                  }}</span>
                </div>

                <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger"
                  class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse"
                  @click="openResolutionDialog(item)">
                  <el-icon class="mr-2">
                    <AlertTriangle />
                  </el-icon> Chọn phương
                  án xử lý
                </el-button>

                <template v-else>
                  <template v-if="
                    !['COMPLETED', 'RATED', 'CANCELLED'].includes(
                      item.participationStatus?.toUpperCase(),
                    )
                  ">
                    <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)" :disabled="joiningClassId === item.classId || !item.nextSession
                      "
                      class="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70">
                      <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                      <Video v-else class="w-4 h-4" /> Vào phòng Meet
                    </button>

                    <button v-else @click="goToCourseDetail(item)"
                      class="bg-white border-2 border-indigo-100 text-indigo-600 hover:bg-indigo-50 hover:border-indigo-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                      <BookOpen class="w-4 h-4" /> Xem chi tiết
                    </button>
                  </template>

                  <button v-if="
                    item.participationStatus?.toUpperCase() === 'RATED'
                  " @click="
                      openFeedbackModal(
                        item.classId,
                        item.title,
                        'GROUP_COACHING',
                      )
                      "
                    class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                    <MessageSquare class="w-4 h-4" /> Xem đánh giá
                  </button>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'workshops'" class="animate-fade-in">
        <div v-if="myWorkshops.length === 0"
          class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <CalendarDays class="w-16 h-16 text-gray-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">
            Chưa đăng ký Workshop nào
          </h3>
          <router-link to="/enrollment/packages" class="text-orange-600 font-bold hover:underline">Xem lịch Workshop
            →</router-link>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div v-for="item in myWorkshops" :key="item.classId"
            class="relative bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden hover:shadow-xl transition-all duration-300 flex">
            <div
              class="w-24 bg-orange-50 border-r border-dashed border-orange-200 flex flex-col items-center justify-center text-orange-600 p-2 shrink-0">
              <span class="text-xs font-bold uppercase">{{
                getMonth(item.nextSession)
              }}</span>
              <span class="text-4xl font-extrabold">{{
                getDay(item.nextSession)
              }}</span>
            </div>

            <div class="flex-1 p-5 flex flex-col">
              <div class="flex justify-between items-start mb-2">
                <span class="bg-gray-900 text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Workshop</span>

                <span v-if="item.participationStatus === 'PENDING_RESOLUTION'"
                  class="text-xs text-red-600 font-bold flex items-center gap-1">Cần Quyết Định</span>
                  
                <span v-else-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" 
                  class="text-xs text-red-600 font-bold flex items-center gap-1">Đã hủy</span>
                  
                <span v-else-if="['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())" 
                  class="text-xs text-blue-600 font-bold flex items-center gap-1">Đã hoàn thành</span>
                  
                <span v-else-if="item.participationStatus === 'STUDYING'" 
                  class="text-xs text-green-600 font-bold flex items-center gap-1">Đang tham gia</span>
                  
                <span v-else class="text-xs text-green-600 font-bold flex items-center gap-1">
                  <span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
                  Sắp diễn ra
                </span>
              </div>
              <h3 class="text-lg font-bold text-gray-900 mb-2">
                {{ item.title }}
              </h3>
              <div class="text-sm text-gray-500 flex items-center gap-2 mb-4">
                <Clock class="w-4 h-4 text-orange-400" />
                {{
                  item.nextSession
                    ? formatDateTime(item.nextSession)
                    : "Đang cập nhật giờ"
                }}
              </div>

              <div class="mt-auto pt-4 border-t border-gray-100 flex justify-end">
                <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger"
                  class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse"
                  @click="openResolutionDialog(item)">
                  <el-icon class="mr-2">
                    <AlertTriangle />
                  </el-icon> Chọn phương
                  án
                </el-button>

                <template v-else>
                  <template v-if="
                    !['COMPLETED', 'RATED', 'CANCELLED'].includes(
                      item.participationStatus?.toUpperCase(),
                    )
                  ">
                    <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)" :disabled="joiningClassId === item.classId" class="bg-orange-500 hover:bg-orange-600 text-white px-6 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70">
                      <Video class="w-4 h-4" /> Tham gia ngay
                    </button>

                    <button v-else @click="goToWorkshopDetail(item)" class="bg-white border-2 border-orange-100 text-orange-600 hover:bg-orange-50 hover:border-orange-300 px-6 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                      <BookOpen class="w-4 h-4" /> Xem chi tiết
                    </button>
                  </template>

                  <button v-if="
                    item.participationStatus?.toUpperCase() === 'RATED'
                  " @click="
                      openFeedbackModal(item.classId, item.title, 'WORKSHOP')
                      "
                    class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                    <MessageSquare class="w-4 h-4" /> Xem đánh giá
                  </button>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'coaching'" class="animate-fade-in">
        <div v-if="visibleCoachingSessions.length === 0"
          class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Mic class="w-16 h-16 text-purple-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-purple-600">
            Chưa có lịch Coaching nào
          </h3>
          <router-link to="/coaching-guide" class="text-purple-600 font-bold hover:underline">Tìm Mentor ngay
            →</router-link>
        </div> 

        <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div v-for="session in visibleCoachingSessions" :key="session.id"
            class="bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-lg transition-all duration-300 flex flex-col relative overflow-hidden cursor-pointer"
            @click="openCoachingDetail(session)">
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-purple-500"></div>
            <div class="p-6 flex-1 flex flex-col">
              <div class="flex justify-between items-start mb-4">
                <span
                  class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">Coaching
                  1-1</span>
                  
                <span v-if="['CANCELED', 'CANCELLED'].includes(session.status?.toUpperCase())" 
                  class="bg-red-100 text-red-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <X class="w-3 h-3 inline" /> Đã hủy
                </span>
                
                <span v-else-if="['COMPLETED', 'RATED'].includes(session.status?.toUpperCase())" 
                  class="bg-blue-100 text-blue-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <CheckCircle2 class="w-3 h-3 inline" /> Đã hoàn thành
                </span>
                
                <span v-else-if="['IN_PROGRESS', 'STUDYING'].includes(session.status?.toUpperCase())" 
                  class="bg-green-100 text-green-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <Clock class="w-3 h-3 inline" /> Đang diễn ra
                </span>

                <span v-else-if="session.paymentStatus === 'PENDING' || !session.isPaid" 
                  class="bg-orange-100 text-orange-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <AlertCircle class="w-3 h-3 inline" /> Chờ thanh toán
                </span>

                <span v-else-if="session.status?.toUpperCase() === 'SCHEDULED'" 
                  class="bg-yellow-100 text-yellow-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <Clock class="w-3 h-3 inline" /> Chờ duyệt
                </span>

                <span v-else-if="session.status?.toUpperCase() === 'CONFIRMED'" 
                  class="bg-teal-100 text-teal-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase shadow-sm">
                  <CalendarDays class="w-3 h-3 inline" /> Đã thanh toán - Chờ học
                </span>

                <span v-else
                  class="bg-green-100 text-green-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
                  <CheckCircle2 class="w-3 h-3 inline" /> Đã thanh toán
                </span>
              </div>
              <h3 class="text-lg font-bold text-gray-900 mb-4">
                {{ session.title || "Phiên Coaching 1-1 Chuyên Sâu" }}
              </h3>
              <div class="space-y-2.5 text-sm text-gray-600">
                <div class="flex items-start gap-2">
                  <Clock class="w-4 h-4 text-purple-400" /><span>Lịch học:
                    {{ session.scheduleTime || "Lịch linh hoạt" }}</span>
                </div>
                <div class="flex items-center gap-2">
                  <BookOpen class="w-4 h-4 text-purple-400" /><span>Thời lượng: {{ session.slots?.length || 0 }}
                    buổi</span>
                </div>
                <div class="flex items-center gap-2">
                  <User class="w-4 h-4 text-purple-400" /><span>Mentor:
                    <strong class="text-purple-700">{{
                      session.instructorName || "Đang sắp xếp"
                    }}</strong></span>
                </div>
              </div>
            </div>
            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex gap-3 justify-end items-center">
              <button class="px-4 py-2 rounded-lg font-bold text-sm bg-white border border-gray-200 text-gray-700">
                Chi tiết
              </button>

              <button v-if="session.paymentStatus === 'PENDING' || !session.isPaid"
                @click.stop="handleOpenPayment(session)"
                class="px-5 py-2 rounded-lg font-bold text-sm bg-blue-600 text-white">
                <CreditCard class="w-4 h-4 inline" /> Thanh toán
              </button>

              <template v-if="['COMPLETED', 'RATED'].includes(session.status?.toUpperCase())">
                <button v-if="session.status?.toUpperCase() === 'RATED'" @click.stop="
                  openFeedbackModal(session.id, session.title, 'COACHING_1_1')"
                  class="px-4 py-2 rounded-lg font-bold text-sm bg-gray-100 text-gray-700 border border-gray-200 flex items-center gap-2 transition-all">
                  <MessageSquare class="w-4 h-4" /> Xem đánh giá
                </button>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>
    <el-dialog v-model="showResolutionDialog" title="Cập nhật quan trọng về lớp học" width="600px"
      class="premium-dialog" destroy-on-close>
      <div class="px-2 pb-4">
        <div class="bg-red-50 p-4 rounded-xl border border-red-100 flex items-start gap-4 mb-6">
          <div class="w-10 h-10 rounded-full bg-red-100 text-red-600 flex items-center justify-center shrink-0">
            <AlertTriangle class="w-5 h-5" />
          </div>
          <div>
            <h4 class="font-bold text-red-900 text-base mb-1">
              Lớp học này đã bị hủy/thay đổi!
            </h4>
            <p class="text-sm text-red-700 leading-relaxed">
              Chúng tôi rất tiếc vì sự bất tiện này. Lớp học
              <b>{{ selectedPendingClass?.title }}</b> đã bị điều chỉnh kế
              hoạch. Để đảm bảo quyền lợi, vui lòng chọn một trong hai phương án
              dưới đây.
            </p>
          </div>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div
            class="border-2 border-blue-100 hover:border-blue-500 bg-white rounded-2xl p-5 cursor-pointer transition-all group hover:shadow-lg hover:-translate-y-1"
            @click="handleTransfer">
            <div
              class="w-12 h-12 bg-blue-50 text-blue-600 rounded-xl flex items-center justify-center mb-4 group-hover:bg-blue-600 group-hover:text-white transition-colors">
              <RefreshCcw class="w-6 h-6" />
            </div>
            <h5 class="font-bold text-slate-800 text-lg mb-2">
              Đổi sang lớp khác
            </h5>
            <p class="text-sm text-slate-500">
              Xem danh sách các lớp học cùng chủ đề nhưng khác thời gian/giảng
              viên và chuyển ngay.
            </p>
          </div>

          <div
            class="border-2 border-emerald-100 hover:border-emerald-500 bg-white rounded-2xl p-5 cursor-pointer transition-all group hover:shadow-lg hover:-translate-y-1 relative"
            @click="handleRefund">
            <div v-if="isResolving"
              class="absolute inset-0 bg-white/80 rounded-2xl flex items-center justify-center z-10">
              <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-emerald-600"></div>
            </div>

            <div
              class="w-12 h-12 bg-emerald-50 text-emerald-600 rounded-xl flex items-center justify-center mb-4 group-hover:bg-emerald-600 group-hover:text-white transition-colors">
              <DollarSign class="w-6 h-6" />
            </div>
            <h5 class="font-bold text-slate-800 text-lg mb-2">
              Hoàn tiền vào ví
            </h5>
            <p class="text-sm text-slate-500">
              Toàn bộ học phí sẽ được hoàn trả ngay lập tức vào Ví GoalIn để bạn
              có thể sử dụng sau.
            </p>
          </div>
        </div>
      </div>
    </el-dialog>

    <FeedbackModal ref="feedbackModalRef" @success="handleFeedbackSuccess" /> 
    <CoachingTimelineModal ref="coachingModalRef" />
  <el-dialog
      v-model="showTermDialog"
      title="📜 Điều khoản Coaching 1:1"
      width="700px"
      class="premium-dialog"
      destroy-on-close
    >
      <div class="px-2" v-if="coachingTerm">
        <h3 class="text-xl font-bold text-gray-900 mb-4">{{ coachingTerm.title }}</h3>
        
        <div 
          class="bg-gray-50 border border-gray-200 rounded-xl p-4 max-h-[50vh] overflow-y-auto prose prose-sm max-w-none custom-scrollbar"
          v-html="coachingTerm.content"
        ></div>
        
        <div class="mt-4 flex items-start gap-3 bg-purple-50 p-3 rounded-lg border border-purple-100">
          <CheckCircle2 class="w-5 h-5 text-purple-600 shrink-0 mt-0.5" />
          <p class="text-sm text-purple-800">
            Bằng việc nhấn đồng ý, bạn xác nhận đã đọc và cam kết tuân thủ các quy định bảo mật và quy tắc ứng xử trong phiên Coaching 1:1.
          </p>
        </div>
      </div>
      
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
          <el-button class="!rounded-xl" @click="showTermDialog = false">Hủy bỏ</el-button>
          <el-button 
            type="primary" 
            class="!rounded-xl !px-6 font-bold bg-purple-600 hover:bg-purple-700 border-none" 
            @click="handleAcceptCoachingTerm"
          >
            Tôi đã đọc và Đồng ý
          </el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog v-model="showRescheduleModal" title="Đổi lịch học" width="650px" class="premium-dialog" destroy-on-close>
      
      <div class="bg-orange-50 text-orange-700 p-3 rounded-xl text-sm mb-4 flex gap-2 border border-orange-200">
         <AlertCircle class="w-5 h-5 shrink-0" />
         <p><strong>Lưu ý:</strong> Bạn chỉ có thể thực hiện đổi lịch ít nhất <strong>2 tiếng</strong> trước khi lớp học hiện tại diễn ra.</p>
      </div>
      <div v-if="isLoadingAvailableClasses" class="flex flex-col items-center justify-center p-8">
         <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
         <p class="text-gray-500">Đang tìm các lớp học phù hợp...</p>
      </div>
      
      <div v-else-if="availableClasses.length === 0" class="text-center p-10 bg-gray-50 rounded-2xl border border-dashed border-gray-300">
         <CalendarDays class="w-12 h-12 text-gray-300 mx-auto mb-3" />
         <h4 class="font-bold text-gray-700">Chưa có lớp học nào khả dụng</h4>
         <p class="text-sm text-gray-500 mt-1">Hiện tại chưa có lớp học nào khác cùng chương trình. Vui lòng quay lại sau!</p>
      </div>
      
      <div v-else class="space-y-4 max-h-[50vh] overflow-y-auto custom-scrollbar pr-2 pt-2">
         <div class="bg-blue-50 text-blue-700 p-3 rounded-xl text-sm mb-4 flex gap-2">
             <AlertCircle class="w-5 h-5 shrink-0" />
             <p>Bạn đang đổi lịch cho: <strong>{{ currentParticipationForReschedule?.title }}</strong></p>
         </div>

         <div v-for="cls in availableClasses" :key="cls.id" 
              class="border-2 rounded-xl p-4 flex justify-between items-center cursor-pointer transition-all hover:shadow-md"
              :class="selectedNewClassId === cls.id ? 'border-blue-500 bg-blue-50/50' : 'border-gray-200 bg-white hover:border-blue-300'"
              @click="selectedNewClassId = cls.id">
            <div class="flex-1">
               <h4 class="font-bold text-gray-900 mb-2">{{ cls.title }}</h4>
               <div class="space-y-1.5">
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <CalendarDays class="w-4 h-4 text-gray-400"/> 
                       Khai giảng: <strong class="text-gray-800">{{ formatDateTime(cls.startDate) }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <Clock class="w-4 h-4 text-gray-400"/> 
                       Lịch học: <strong>{{ cls.scheduleTime || 'Đang cập nhật' }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <User class="w-4 h-4 text-gray-400"/> 
                       Giảng viên: <strong>{{ cls.instructorName }}</strong>
                   </p>
               </div>
            </div>
            <div class="shrink-0 flex flex-col items-end gap-3 pl-4 border-l border-gray-100">
               <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors"
                    :class="selectedNewClassId === cls.id ? 'border-blue-500 bg-blue-500' : 'border-gray-300'">
                  <CheckCircle2 v-if="selectedNewClassId === cls.id" class="w-4 h-4 text-white" />
               </div>
               <span class="text-xs font-medium px-2 py-1 rounded-md" 
                     :class="cls.remainingSlots > 5 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'">
                   Còn {{ cls.remainingSlots }} chỗ
               </span>
            </div>
         </div>
      </div>
      
      <template #footer>
         <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
             <el-button @click="showRescheduleModal = false" class="!rounded-xl">Hủy bỏ</el-button>
             <el-button type="primary" 
                        class="!rounded-xl !px-6 font-bold" 
                        :disabled="!selectedNewClassId" 
                        :loading="isSubmittingReschedule" 
                        @click="submitReschedule">
                Xác nhận đổi lịch
             </el-button>
         </div>
      </template>
    </el-dialog>
    <el-dialog v-model="showTransferModal" title="Chọn lớp học thay thế" width="650px" class="premium-dialog" destroy-on-close>
      <div class="bg-blue-50 text-blue-700 p-3 rounded-xl text-sm mb-4 flex gap-2 border border-blue-200">
         <Sparkles class="w-5 h-5 shrink-0" />
         <p>Chọn một lớp học khác cùng chương trình để tiếp tục lộ trình học tập của bạn (Miễn phí).</p>
      </div>

      <div v-if="isLoadingTransferClasses" class="flex flex-col items-center justify-center p-8">
         <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
         <p class="text-gray-500">Đang tìm các lớp học phù hợp...</p>
      </div>
      
      <div v-else-if="transferClasses.length === 0" class="text-center p-10 bg-gray-50 rounded-2xl border border-dashed border-gray-300">
         <CalendarDays class="w-12 h-12 text-gray-300 mx-auto mb-3" />
         <h4 class="font-bold text-gray-700">Chưa có lớp học thay thế</h4>
         <p class="text-sm text-gray-500 mt-1">Hiện không có lớp nào đang mở cho chương trình này. Vui lòng chọn "Hoàn tiền".</p>
      </div>
      
      <div v-else class="space-y-4 max-h-[50vh] overflow-y-auto custom-scrollbar pr-2 pt-2">
         <div v-for="cls in transferClasses" :key="cls.id" 
              class="border-2 rounded-xl p-4 flex justify-between items-center cursor-pointer transition-all hover:shadow-md"
              :class="selectedTransferClassId === cls.id ? 'border-indigo-500 bg-indigo-50/50' : 'border-gray-200 bg-white hover:border-indigo-300'"
              @click="selectedTransferClassId = cls.id">
            <div class="flex-1">
               <h4 class="font-bold text-gray-900 mb-2">{{ cls.title }}</h4>
               <div class="space-y-1.5">
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <CalendarDays class="w-4 h-4 text-gray-400"/> 
                       Khai giảng: <strong class="text-gray-800">{{ formatDateTime(cls.startDate) }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <Clock class="w-4 h-4 text-gray-400"/> 
                       Lịch học: <strong>{{ cls.scheduleTime || 'Đang cập nhật' }}</strong>
                   </p>
               </div>
            </div>
            <div class="shrink-0">
               <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors"
                    :class="selectedTransferClassId === cls.id ? 'border-indigo-500 bg-indigo-500' : 'border-gray-300'">
                  <CheckCircle2 v-if="selectedTransferClassId === cls.id" class="w-4 h-4 text-white" />
               </div>
            </div>
         </div>
      </div>
      
      <template #footer>
         <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
             <el-button @click="showTransferModal = false" class="!rounded-xl">Quay lại</el-button>
             <el-button type="primary" 
                        class="!rounded-xl !px-6 font-bold bg-indigo-600 border-none" 
                        :disabled="!selectedTransferClassId" 
                        :loading="isSubmittingTransfer" 
                        @click="submitTransfer">
                Xác nhận chuyển lớp
             </el-button>
         </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.overflow-x-auto::-webkit-scrollbar {
  display: none;
}

.overflow-x-auto {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>