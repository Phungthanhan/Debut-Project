<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router'; 
import { useEnrollmentStore } from '../store';
import { useCoachingGroupStore } from '../../coaching_group/stores/coaching_group.store';
import { 
  Clock, User, PlayCircle, BookOpen, AlertCircle, Loader2, 
  CalendarDays, Video, MoreVertical, GraduationCap, Ticket,
  Mic, X, PlayCircle as PlayCircleIcon, CheckCircle2,
  Users, ClipboardList, Search, CreditCard, Sparkles,MessageSquare,Star
} from 'lucide-vue-next';
import PaymentForCoaching11 from '../components/PaymentForCoaching1-1.vue';
import type { CoachingSession } from '../models'; 
import { ElMessage } from 'element-plus';

// --- LOGIC FEEDBACK LỚP HỌC ---
const showFeedbackModal = ref(false);
const feedbackClassId = ref<number | null>(null);
const feedbackClassName = ref('');
const isAlreadySubmitted = ref(false);
const answerForm = ref<Record<string, any>>({});
const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();
const router = useRouter(); 

const activeTab = ref<'courses' | 'workshops' | 'group-coaching' | 'coaching'>('courses'); 

const journeyStatus = computed(() => coachingStore.journeyStatus);
const localFeedbackTargets = ref<Array<{id: number, fullName: string, role: string}>>([]);

onMounted(() => {
  store.fetchMyClasses();
  store.fetchMyCoachingSchedule(); 
  store.fetchPendingSurvey(); 
  coachingStore.fetchJourneyStatus(); 
  store.fetchPendingCoachingOrders();
});

// --- LỌC DATA CHUẨN XÁC BẰNG classTypeName ---
const myWorkshops = computed(() => {
  return store.myClasses.filter(c => c.classTypeName === 'WORKSHOP' || c.title.toLowerCase().includes('workshop'));
});

const myGroupCoaching = computed(() => {
  return store.myClasses.filter(c => c.classTypeName === 'GROUP_COACHING');
});

const myCourses = computed(() => {
  return store.myClasses.filter(c => 
    c.classTypeName !== 'WORKSHOP' && c.classTypeName !== 'GROUP_COACHING' && !c.title.toLowerCase().includes('workshop')
  );
});

// --- FORMAT THỜI GIAN ---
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

// --- LOGIC VÀO LỚP HỌC (COURSES & WORKSHOPS) ---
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

// --- LOGIC MODAL COACHING & VÀO PHÒNG MEET ---
const selectedCoaching = ref<CoachingSession | null>(null);
const showCoachingModal = ref(false);

const openCoachingDetail = (session: CoachingSession) => {
  selectedCoaching.value = session;
  showCoachingModal.value = true;
  document.body.style.overflow = 'hidden';
};

const closeCoachingModal = () => {
  showCoachingModal.value = false;
  selectedCoaching.value = null;
  document.body.style.overflow = 'auto';
};

const handleJoinMeet = (link: string) => {
  if (link) {
    window.open(link, '_blank');
  } else {
    alert("Chưa có link cuộc gọi. Vui lòng chờ Giảng viên cập nhật.");
  }
};
const handleOpenPayment = (session: any) => {
  router.push({ name: 'PendingOrders' });
};
// 🔥 BỘ LỌC MỚI: Hiển thị tất cả lịch Coaching (trừ lớp đã Hủy)
const visibleCoachingSessions = computed(() => {
  const allCoaching = [...store.myCoachingSessions, ...store.pendingCoachingOrders];
  return Array.from(new Map(allCoaching.map(item => [item.id, item])).values());
});
const openFeedbackModal = async (classId: number, title: string, type: string = 'CLASS') => {
  feedbackClassId.value = classId;
  feedbackClassName.value = title;
  isAlreadySubmitted.value = false;
  answerForm.value = {};
  localFeedbackTargets.value = []; // Reset mảng

  // 🔥 1. TÌM THÔNG TIN LỚP ĐỂ LẤY CẢ GIẢNG VIÊN VÀ TRỢ GIẢNG
  let targetObj: any = null;
  if (type === 'CLASS' || type === 'PATHWAY') {
    targetObj = store.myClasses.find(c => c.classId === classId);
  } else if (type === 'COACHING') {
    targetObj = visibleCoachingSessions.value.find(c => c.id === classId);
  }

  if (targetObj) {
    // Thêm Giảng viên (Instructor)
    if (targetObj.instructorId && targetObj.instructorName) {
      localFeedbackTargets.value.push({
        id: targetObj.instructorId,
        fullName: targetObj.instructorName,
        role: 'Giảng viên chính'
      });
    }
    // Thêm Trợ giảng / Mentor (Operator) nếu có và khác Giảng viên
    const opId = targetObj.operatorId || targetObj.teachingAssistantId;
    const opName = targetObj.operatorName || targetObj.teachingAssistantName;
    if (opId && opName && opId !== targetObj.instructorId) {
      localFeedbackTargets.value.push({
        id: opId,
        fullName: opName,
        role: 'Trợ giảng / Mentor đồng hành'
      });
    }
  }

  showFeedbackModal.value = true;
  try {
    await store.fetchFeedbackQuestions(classId, type);
    const existing = await store.fetchMyFeedbackResponse(classId, type);

    // 🔥 2. GỘP THÊM DATA TỪ BACKEND (Đề phòng có người khác Backend tự trả về)
    if (store.feedbackMentors && store.feedbackMentors.length > 0) {
      store.feedbackMentors.forEach((m: any) => {
        if (!localFeedbackTargets.value.find(t => t.id === m.id)) {
          localFeedbackTargets.value.push({
            id: m.id,
            fullName: m.fullName || m.name || 'Nhân sự',
            role: 'Mentor đồng hành'
          });
        }
      });
    }

    // 3. Đổ dữ liệu cũ (Giữ nguyên logic của bạn)
    if (existing && existing.answers && existing.answers.length > 0) {
      isAlreadySubmitted.value = true;
      existing.answers.forEach((ans: any) => {
        const targetSuffix = ans.targetId ? ans.targetId : 'null';
        const key = `${ans.questionId}_${targetSuffix}`;
        const q = store.feedbackQuestions.find((q:any) => q.id === ans.questionId);
        
        if (!q) return;

        const qType = (q.questionType || '').toLowerCase();
        const optionsArr = parseOptions(q.options);

        if (qType === 'rating') {
           answerForm.value[key] = ans.answerRating || 0;
           if (ans.answerValue) answerForm.value[`reason_${key}`] = ans.answerValue;
        } 
        else if (qType === 'multiple_choice') {
           if (ans.answerValue) {
             let foundIndex = optionsArr.findIndex((opt: string) => opt.trim() === ans.answerValue.trim());
             if (foundIndex === -1 && !isNaN(Number(ans.answerValue))) foundIndex = Number(ans.answerValue);
             answerForm.value[key] = foundIndex !== -1 ? foundIndex : null;
           }
        }
        else if (qType === 'checkbox') {
           if (ans.answerValue) {
             const textAnswers = ans.answerValue.split(',').map((s: string) => s.trim());
             const indexAnswers = textAnswers.map((text: string) => {
                    let idx = optionsArr.findIndex((opt: string) => opt.trim() === text);
                    if (idx === -1 && !isNaN(Number(text))) idx = Number(text);
                    return idx;
                }).filter((i: number) => i !== -1 && i < optionsArr.length);
             answerForm.value[key] = indexAnswers;
           } else {
             answerForm.value[key] = [];
           }
        } 
        else {
           answerForm.value[key] = ans.answerValue;
        }
      });
    } else {
      // 4. Khởi tạo Form Rỗng
      if (store.feedbackQuestions) {
        store.feedbackQuestions.forEach((q: any) => {
            const qType = (q.questionType || '').toLowerCase();
            if (qType === 'checkbox') answerForm.value[`${q.id}_null`] = [];
            
            // 🔥 DÙNG localFeedbackTargets ĐỂ KHỞI TẠO CHO CẢ 2 NGƯỜI
            if (localFeedbackTargets.value.length > 0 && isMentorQuestion(q.content)) {
                 localFeedbackTargets.value.forEach((m: any) => {
                      if (qType === 'checkbox') answerForm.value[`${q.id}_${m.id}`] = [];
                 });
            }
        });
      }
    }
  } catch (error: any) {
    ElMessage.error('Có lỗi xảy ra khi tải Form đánh giá');
    showFeedbackModal.value = false;
  }
};

const submitFeedbackForm = async () => {
  if (!feedbackClassId.value) return;

  // ==========================================
  // 1. KIỂM TRA RÀNG BUỘC (Bắt buộc & Lý do dưới 4 sao)
  // ==========================================
  for (const q of store.feedbackQuestions) {
    const qType = (q.questionType || '').toLowerCase();

    const hasValue = (val: any) => {
      if (qType === 'checkbox') return Array.isArray(val) && val.length > 0;
      if (qType === 'rating') return typeof val === 'number' && val > 0;
      return val !== null && val !== undefined && String(val).trim() !== '';
    };

    if (!isMentorQuestion(q.content)) {
      // --- KIỂM TRA PHẦN 1 (CHUNG) ---
      const val = answerForm.value[`${q.id}_null`];
      
      // Check câu hỏi bắt buộc
      if (q.isRequired && !hasValue(val)) {
        ElMessage.warning(`Vui lòng trả lời câu hỏi bắt buộc: "${q.content}"`);
        return;
      }
      
      // 🔥 Check bắt buộc nhập lý do nếu sao < 4
      if (qType === 'rating' && val > 0 && val < 4) {
        const reason = answerForm.value[`reason_${q.id}_null`];
        if (!reason || String(reason).trim() === '') {
          ElMessage.warning(`Vui lòng nhập lý do cho đánh giá dưới 4 sao ở câu: "${q.content}"`);
          return;
        }
      }

    } else {
      // --- KIỂM TRA PHẦN 2 (NHÂN SỰ GIẢNG DẠY) ---
      // 🔥 SỬA DÒNG NÀY ĐỂ KIỂM TRA CẢ 2 NGƯỜI
      if (localFeedbackTargets.value && localFeedbackTargets.value.length > 0) {
        for (const mentor of localFeedbackTargets.value) {
          const val = answerForm.value[`${q.id}_${mentor.id}`];
          // Check bắt buộc
          if (q.isRequired && !hasValue(val)) {
            ElMessage.warning(`Vui lòng đánh giá ${mentor.role} ${mentor.fullName} ở câu: "${q.content}"`);
            return;
          }

          // Check lý do dưới 4 sao
          if (qType === 'rating' && val > 0 && val < 4) {
            const reason = answerForm.value[`reason_${q.id}_${mentor.id}`];
            if (!reason || String(reason).trim() === '') {
              ElMessage.warning(`Vui lòng nhập lý do đánh giá dưới 4 sao cho ${mentor.role} ${mentor.fullName}`);
              return;
            }
          }
        }
      }
    }
  }

  // ==========================================
  // 2. FORMAT DATA GỬI XUỐNG BACKEND
  // ==========================================
  const targetType = activeTab.value === 'coaching' ? 'COACHING' : 'CLASS';
  
  // Lọc bỏ các key bắt đầu bằng 'reason_' vì ta sẽ tự bốc nó ra khi map câu hỏi rating
  const formattedAnswers = Object.keys(answerForm.value)
    .filter(key => !key.startsWith('reason_')) 
    .map(key => {
      const [qIdStr, tIdStr] = key.split('_');
      const questionId = Number(qIdStr);
      const targetId = tIdStr === 'null' ? null : Number(tIdStr);
      const value = answerForm.value[key];

      const question = store.feedbackQuestions.find((q: any) => q.id === questionId);
      if (!question) return null;

      const qType = (question.questionType || '').toLowerCase();
      const isRating = qType === 'rating';

      let finalAnswerText = !isRating ? (value || '') : null;

      if (isRating) {
        // 🔥 Nếu là Rating, bốc thêm lý do (nếu có) nhét vào answerText
        const reasonVal = answerForm.value[`reason_${qIdStr}_${tIdStr}`];
        if (reasonVal) finalAnswerText = String(reasonVal).trim();
      } 
      else if (qType === 'checkbox' || qType === 'multiple_choice') {
        const optionsArr = parseOptions(question.options);
        if (Array.isArray(value)) {
          finalAnswerText = value.map((i: number) => optionsArr[i]).join(', ');
        } else if (value !== null && value !== undefined && value !== '') {
          finalAnswerText = optionsArr[Number(value)];
        } else {
          finalAnswerText = '';
        }
      }

      const hasAnyAnswer = (isRating && value > 0) || (!isRating && finalAnswerText !== '');
      if (!hasAnyAnswer) return null;

      return {
        questionId: questionId,
        targetId: targetId,
        answerRating: isRating ? (value || 0) : null,
        answerText: finalAnswerText // Chứa "Lý do" hoặc "Nội dung câu trả lời"
      };
    }).filter(item => item !== null);

  if (formattedAnswers.length === 0) {
    ElMessage.warning("Vui lòng trả lời ít nhất 1 câu hỏi!");
    return;
  }

  // ==========================================
  // 3. GỌI API NỘP BÀI
  // ==========================================
  try {
    await store.submitClassFeedback({
      classId: feedbackClassId.value,
      targetType: targetType,
      answers: formattedAnswers
    });
    ElMessage.success('Cảm ơn bạn đã gửi đánh giá!');
    showFeedbackModal.value = false;
    store.fetchMyClasses();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Không thể gửi đánh giá lúc này.');
  }
};
// Hàm kiểm tra xem câu hỏi có phải dành cho Mentor không
const isMentorQuestion = (content: string) => {
  if (!content) return false;
  const lower = content.toLowerCase();
  return lower.includes('giảng viên') || lower.includes('mentor');
};
// Hàm thông minh để tự động chuyển đổi options từ Backend thành Mảng (Array) chuẩn
const parseOptions = (options: any): string[] => {
  if (!options) return [];
  if (Array.isArray(options)) return options;
  if (typeof options === 'string') {
    try {
      const parsed = JSON.parse(options);
      if (Array.isArray(parsed)) return parsed;
    } catch (e) {
      return options.split(',').map(opt => opt.trim()).filter(opt => opt.length > 0);
    }
  }
  return [];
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
                  <button class="text-gray-400 hover:text-gray-600">
                    <MoreVertical class="w-5 h-5" />
                  </button>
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
                  <Video v-else class="w-4 h-4" />
                  Vào học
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
              <p class="text-red-600 text-sm mt-1">Hoàn thành bài test <strong>"{{ store.pendingSurvey.title }}"</strong> để AI xếp bạn vào lớp chặng tiếp theo.</p>
            </div>
          </div>
          <button @click="$router.push('/enrollment/survey-submit')" class="bg-red-600 hover:bg-red-700 text-white px-6 py-2.5 rounded-xl font-bold whitespace-nowrap shadow-md transition-all">
            Làm bài ngay
          </button>
        </div>

        <div v-if="journeyStatus?.currentStage === 'MATCHED'" class="mb-6 bg-gradient-to-r from-indigo-600 to-blue-700 rounded-2xl p-6 shadow-lg shadow-indigo-200 text-white flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
          <Sparkles class="absolute top-2 right-2 w-24 h-24 text-white opacity-10" />
          <div class="flex items-start gap-4 relative z-10">
            <div class="w-14 h-14 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center shrink-0 border border-white/30">
              <CheckCircle2 class="w-8 h-8 text-white" />
            </div>
            <div>
              <h3 class="font-extrabold text-xl mb-1">AI Đã ghép lớp thành công!</h3>
              <p class="text-indigo-100 text-sm leading-relaxed max-w-xl">
                Lớp học <strong class="text-white">"{{ journeyStatus.className || 'Phân loại tự động' }}"</strong> đã sẵn sàng. Vui lòng thanh toán phần học phí còn lại để chính thức ghi danh và nhận lịch học.
              </p>
            </div>
          </div>
          <button @click="$router.push({ name: 'MatchedCheckout', params: { id: journeyStatus.matchedClassId } })" class="bg-white text-indigo-600 hover:bg-indigo-50 px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-md transition-all flex items-center gap-2 relative z-10 w-full md:w-auto justify-center">
            <CreditCard class="w-5 h-5" /> Thanh toán ngay
          </button>
        </div>

        <div v-else-if="journeyStatus?.currentStage === 'WAITING_POOL'" class="mb-6 bg-white border border-indigo-100 rounded-2xl p-6 shadow-sm flex flex-col md:flex-row gap-6 items-center hover:border-indigo-300 transition-colors">
          <div class="relative w-20 h-20 shrink-0 flex items-center justify-center">
            <div class="absolute inset-0 border-4 border-indigo-100 rounded-full"></div>
            <div class="absolute inset-0 border-4 border-indigo-500 rounded-full border-t-transparent animate-spin"></div>
            <Search class="w-8 h-8 text-indigo-600" />
          </div>
          <div class="flex-1 text-center md:text-left">
            <h3 class="text-lg font-bold text-gray-900">AI Đang tìm kiếm đồng đội...</h3>
            <p class="text-gray-500 text-sm mt-1">Đang chờ lớp cho <strong>{{ journeyStatus.pathwayName }} (Buổi {{ journeyStatus.targetSessionIndex }})</strong>.</p>
            <div class="mt-3 flex flex-wrap justify-center md:justify-start gap-2">
              <span class="bg-indigo-50 text-indigo-700 text-xs font-bold px-2.5 py-1 rounded border border-indigo-100">
                Đã chờ: {{ journeyStatus.daysWaiting }} ngày
              </span>
              <span class="bg-green-50 text-green-700 text-xs font-bold px-2.5 py-1 rounded border border-green-100">
                Đã cọc 30%
              </span>
            </div>
          </div>
          <button @click="$router.push({ name: 'WaitingPool' })" class="w-full md:w-auto bg-indigo-50 hover:bg-indigo-100 text-indigo-700 px-6 py-2.5 rounded-xl font-bold transition-all border border-indigo-200">
            Xem chi tiết Bể chờ
          </button>
        </div>

        <div v-if="journeyStatus?.currentStage === 'COMPLETED'" class="mb-6 bg-gradient-to-r from-orange-50 to-amber-50 rounded-2xl p-6 shadow-md border border-orange-200 flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
          <div class="flex items-start gap-4 relative z-10">
            <div class="w-14 h-14 bg-orange-100 rounded-full flex items-center justify-center shrink-0 border border-orange-200">
              <GraduationCap class="w-8 h-8 text-orange-600" />
            </div>
            <div>
              <h3 class="font-extrabold text-xl text-gray-900 mb-1">Chúc mừng bạn đã tốt nghiệp!</h3>
              <p class="text-gray-600 text-sm leading-relaxed max-w-xl">
                Bạn đã hoàn thành xuất sắc toàn bộ lộ trình <strong class="text-orange-600">"{{ journeyStatus.pathwayName }}"</strong>. 
                Hãy dành 1 phút đánh giá tổng thể để nhận Chứng nhận và giúp hệ thống cải thiện tốt hơn nhé.
              </p>
            </div>
          </div>
          
          <div class="flex flex-col gap-2 w-full md:w-auto relative z-10 shrink-0">
            <button 
              v-if="!journeyStatus.isRated"
              @click="openFeedbackModal(journeyStatus.pathwayId!, journeyStatus.pathwayName!, 'PATHWAY')"
              class="bg-orange-600 hover:bg-orange-700 text-white px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-md shadow-orange-200 transition-all flex items-center justify-center gap-2"
            >
              <Star class="w-5 h-5" /> Đánh giá Lộ trình
            </button>
            <button 
              v-else
              @click="openFeedbackModal(journeyStatus.pathwayId!, journeyStatus.pathwayName!, 'PATHWAY')" 
              class="bg-white border border-gray-300 hover:bg-gray-50 text-gray-700 px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-sm transition-all flex items-center justify-center gap-2"
            >
              <MessageSquare class="w-5 h-5" /> Xem lại Đánh giá
            </button>
          </div>
        </div>

        <div v-if="myGroupCoaching.length === 0 && (!journeyStatus || ['NO_PACKAGE', 'READY_TO_BOOK'].includes(journeyStatus.currentStage))" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Users class="w-16 h-16 text-indigo-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có lớp Coaching Nhóm nào</h3>
          <p class="text-gray-500 mb-6">Hãy làm bài khảo sát định hướng và chọn một lộ trình phù hợp.</p>
          <router-link :to="{ name: 'CoachingOrientation' }" class="text-indigo-600 font-bold hover:underline">Làm khảo sát ngay →</router-link>
        </div>

        <div v-else class="space-y-6 mt-6">
          <div v-for="item in myGroupCoaching" :key="item.classId" class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-xl hover:border-indigo-300 transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden"> 
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-indigo-500 rounded-l-2xl"></div>
            
            <div class="flex-1 flex flex-col justify-between pl-2">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h3 class="text-xl font-bold text-gray-900 group-hover:text-indigo-600 transition-colors">
                    {{ item.title }}
                  </h3>
                  <span class="bg-indigo-50 text-indigo-600 text-xs font-bold px-3 py-1 rounded-full border border-indigo-100">
                    LỘ TRÌNH CHUYÊN SÂU
                  </span>
                </div>

                <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500 mb-4">
                  <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1.5 rounded-lg border border-gray-100">
                    <User class="w-4 h-4 text-indigo-500" /> Mentor: <strong class="text-gray-800">{{ item.instructorName || 'Đang cập nhật' }}</strong>
                  </span>
                  <span v-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" 
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium border text-red-600 bg-red-50 border-red-100">
                  <X class="w-4 h-4" /> Đã hủy
              </span>
              <span v-else 
                    class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium border"
                    :class="item.participationStatus === 'STUDYING' ? 'text-green-600 bg-green-50 border-green-100' : 'text-gray-600 bg-gray-50 border-gray-200'"
              >
                  <CheckCircle2 class="w-4 h-4" v-if="item.participationStatus === 'STUDYING'" />
                  {{ item.participationStatus === 'STUDYING' ? 'Đang tham gia' : 'Chờ khai giảng' }}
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
                  class="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2 rounded-lg font-bold text-sm shadow-md shadow-indigo-200 transition-all flex items-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" />
                  Vào phòng Meet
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
                <span v-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" 
                      class="text-xs text-red-600 font-bold flex items-center gap-1">
                    <span class="w-2 h-2 rounded-full bg-red-500"></span> Đã hủy
                </span>
                <span v-else class="text-xs text-green-600 font-bold flex items-center gap-1">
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
                  v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())"
                  @click="handleJoinClass(item.classId)"
                  :disabled="joiningClassId === item.classId"
                  class="bg-orange-500 hover:bg-orange-600 text-white px-6 py-2 rounded-lg font-bold text-sm shadow-md shadow-orange-200 transition-all flex items-center gap-2 disabled:opacity-70"
                >
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" /> Tham gia ngay
                </button>

                <button v-if="item.participationStatus?.toUpperCase() === 'COMPLETED'" @click="openFeedbackModal(item.classId, item.title, 'CLASS')" class="bg-orange-100 hover:bg-orange-200 text-orange-600 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                  <Star class="w-4 h-4" /> Đánh giá
                </button>

                <button v-else-if="item.participationStatus?.toUpperCase() === 'RATED'" @click="openFeedbackModal(item.classId, item.title, 'CLASS')" class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                  <MessageSquare class="w-4 h-4" /> Xem đánh giá
                </button>
              </div>
            </div>

            <div class="absolute -top-3 left-[92px] w-6 h-6 bg-gray-50 rounded-full"></div>
            <div class="absolute -bottom-3 left-[92px] w-6 h-6 bg-gray-50 rounded-full"></div>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'coaching'" class="animate-fade-in">
        <div v-if="visibleCoachingSessions.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
          <Mic class="w-16 h-16 text-purple-200 mx-auto mb-4" />
          <h3 class="text-lg font-bold text-gray-700">Chưa có lịch Coaching nào</h3>
          <p class="text-gray-500 mb-6">Bạn chưa có lịch hẹn 1-1 nào sắp diễn ra.</p>
          <router-link to="/enrollment/packages" class="text-purple-600 font-bold hover:underline">Tìm Mentor ngay →</router-link>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div 
            v-for="session in visibleCoachingSessions" 
            :key="session.id"
            class="bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-lg transition-all duration-300 flex flex-col relative overflow-hidden group cursor-pointer"
            @click="openCoachingDetail(session)"
          >
            <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-purple-500"></div>

            <div class="p-6 flex-1 flex flex-col">
              <div class="flex justify-between items-start mb-4">
                <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase tracking-wider">
                  Coaching 1-1
                </span>
                
                <span v-if="['CANCELED', 'CANCELLED'].includes(session.status?.toUpperCase())" 
                      class="bg-red-100 text-red-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase flex items-center gap-1">
                  <X class="w-3 h-3" /> Đã hủy
                </span>

                <span v-else-if="session.paymentStatus === 'PENDING' || !session.isPaid" 
                      class="bg-orange-100 text-orange-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase flex items-center gap-1">
                  <AlertCircle class="w-3 h-3" /> Chờ thanh toán
                </span>

                <span v-else 
                      class="bg-green-100 text-green-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase flex items-center gap-1">
                  <CheckCircle2 class="w-3 h-3" /> Đã thanh toán
                </span>
              </div>

              <h3 class="text-lg font-bold text-gray-900 mb-4 line-clamp-2 group-hover:text-purple-600 transition-colors">
                {{ session.title || 'Phiên Coaching 1-1 Chuyên Sâu' }}
              </h3>

              <div class="space-y-2.5 text-sm text-gray-600">
                <div class="flex items-start gap-2">
                  <Clock class="w-4 h-4 text-purple-400 shrink-0 mt-0.5" />
                  <div class="flex flex-col">
                    <span class="font-medium text-gray-800">Lịch học / Thời gian:</span>
                    <span>{{ session.scheduleTime || 'Lịch linh hoạt' }}</span>
                  </div>
                </div>

                <div class="flex items-center gap-2">
                  <BookOpen class="w-4 h-4 text-purple-400 shrink-0" />
                  <span class="font-medium text-gray-800">Thời lượng:</span> 
                  <span>{{ session.slots?.length || 0 }} buổi</span>
                </div>

                <div class="flex items-center gap-2">
                  <User class="w-4 h-4 text-purple-400 shrink-0" />
                  <span class="font-medium text-gray-800">Mentor:</span> 
                  <span class="font-bold text-purple-700">{{ session.instructorName || 'Đang sắp xếp' }}</span>
                </div>

                <div v-if="session.teachingAssistantName" class="flex items-center gap-2">
                  <Users class="w-4 h-4 text-purple-400 shrink-0" />
                  <span class="font-medium text-gray-800">Trợ giảng:</span> 
                  <span>{{ session.teachingAssistantName }}</span>
                </div>
              </div>
            </div>

            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex gap-3 justify-end items-center">
              <button 
                @click.stop="openCoachingDetail(session)"
                class="px-4 py-2 rounded-lg font-bold text-sm bg-white border border-gray-200 text-gray-700 hover:bg-gray-100 transition-colors"
              >
                Chi tiết lộ trình
              </button>
              
              <button 
                v-if="session.paymentStatus === 'PENDING' || !session.isPaid"
                @click.stop="handleOpenPayment(session)"
                class="px-5 py-2 rounded-lg font-bold text-sm bg-blue-600 hover:bg-blue-700 text-white shadow-sm transition-colors flex items-center gap-2"
              >
                <CreditCard class="w-4 h-4" /> Thanh toán
              </button>
              <button v-if="session.status === 'COMPLETED'" @click.stop="openFeedbackModal(session.id, session.title, 'COACHING')" class="bg-orange-100 hover:bg-orange-200 text-orange-600 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                <Star class="w-4 h-4" /> Đánh giá
              </button>
              <button v-else-if="session.status === 'RATED'" @click.stop="openFeedbackModal(session.id, session.title, 'COACHING')" class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 border border-gray-200">
                <MessageSquare class="w-4 h-4" /> Xem đánh giá
              </button>
            </div>
          </div>
        </div>
      </div>

    </div>

    <div v-if="showCoachingModal" class="fixed inset-0 z-50 flex items-center justify-center px-4">
      <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="closeCoachingModal"></div>
      
      <div class="relative bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] flex flex-col overflow-hidden animate-fade-in">
        
        <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-start bg-gray-50/50">
          <div>
            <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase tracking-wider mb-2 inline-block">Chi tiết lộ trình 1-1</span>
            <h2 class="text-xl font-bold text-gray-900">{{ selectedCoaching?.title }}</h2>
            <p class="text-sm text-gray-500 mt-1 flex items-center gap-2">
              <User class="w-4 h-4" /> Mentor: {{ selectedCoaching?.instructorName }}
            </p>
          </div>
          <button @click="closeCoachingModal" class="p-2 text-gray-400 hover:text-gray-700 hover:bg-gray-100 rounded-full transition-colors">
            <X class="w-5 h-5" />
          </button>
        </div>

        <div class="p-6 overflow-y-auto flex-1 custom-scrollbar">
          
          <div v-if="!selectedCoaching?.slots || selectedCoaching.slots.length === 0" class="text-center py-10 text-gray-500">
            Chưa có lịch học cụ thể nào được xếp.
          </div>

          <div v-else class="relative border-l-2 border-purple-100 ml-3 md:ml-4 space-y-8">
            <div 
              v-for="(slot, index) in selectedCoaching.slots" 
              :key="slot.id"
              class="relative pl-6 md:pl-8"
            >
              <div 
                class="absolute -left-[9px] top-1 w-4 h-4 rounded-full border-2 border-white shadow-sm flex items-center justify-center"
                :class="slot.status === 'COMPLETED' ? 'bg-green-500' : 'bg-purple-500'"
              >
                <CheckCircle2 v-if="slot.status === 'COMPLETED'" class="w-3 h-3 text-white" />
              </div>

              <div class="bg-white border border-gray-100 rounded-xl p-4 hover:shadow-md transition-shadow">
                <div class="flex flex-col md:flex-row md:justify-between md:items-start gap-4">
                  
                  <div class="flex-1">
                    <div class="flex items-center gap-2 mb-1">
                      <span class="text-xs font-bold text-gray-400">BUỔI {{ index + 1 }}</span>
                      <span 
                        class="text-[10px] px-2 py-0.5 rounded font-bold uppercase"
                        :class="slot.status === 'COMPLETED' ? 'bg-green-100 text-green-700' : 'bg-purple-100 text-purple-700'"
                      >
                        {{ slot.status === 'COMPLETED' ? 'Đã học' : 'Sắp diễn ra' }}
                      </span>
                    </div>
                    <h4 class="font-bold text-gray-900 text-lg">{{ slot.topic || 'Chưa cập nhật chủ đề' }}</h4>
                    
                    <div class="mt-3 flex items-center gap-2 text-sm text-gray-600 bg-gray-50 inline-flex px-3 py-1.5 rounded-lg border border-gray-100">
                      <CalendarDays class="w-4 h-4 text-purple-500" />
                      {{ formatDateTime(slot.startTime) }} - {{ formatDateTime(slot.endTime).split(' - ')[0] }}
                    </div>
                  </div>

                  <div class="shrink-0 w-full md:w-auto mt-2 md:mt-0">
                    <button 
                      @click="handleJoinMeet(slot.meetingLink)"
                      :disabled="slot.status === 'COMPLETED'"
                      class="w-full md:w-auto px-5 py-2.5 rounded-lg font-bold text-sm shadow-sm transition-all flex justify-center items-center gap-2"
                      :class="slot.status === 'COMPLETED' 
                        ? 'bg-gray-100 text-gray-400 cursor-not-allowed border border-gray-200' 
                        : 'bg-purple-600 hover:bg-purple-700 text-white shadow-purple-200 hover:shadow-md'"
                    >
                      <Video v-if="slot.status !== 'COMPLETED'" class="w-4 h-4" />
                      {{ slot.status === 'COMPLETED' ? 'Đã kết thúc' : 'Vào phòng Meet' }}
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div> 
    
    <el-dialog v-model="showFeedbackModal" :title="`Đánh giá: ${feedbackClassName}`" width="700px" destroy-on-close>
      <div v-loading="store.isFetchingFeedback" class="min-h-[200px] max-h-[70vh] overflow-y-auto px-2 custom-scrollbar">
        
        <div v-if="isAlreadySubmitted" class="mb-6 bg-blue-50 text-blue-700 p-4 rounded-xl border border-blue-200 flex items-center gap-3 sticky top-0 z-10 shadow-sm">
          <CheckCircle2 class="w-6 h-6 shrink-0" />
          <span class="font-bold">Bạn đang xem lại bài đánh giá đã nộp. Hệ thống đã ghi nhận phản hồi của bạn!</span>
        </div>

        <div class="space-y-8 pb-4">
          <div v-if="store.feedbackQuestions.length === 0" class="text-center py-10 bg-gray-50 rounded-xl border border-dashed border-gray-300 text-gray-500">
            Lớp học này chưa được cài đặt Form đánh giá từ Admin.
          </div>
          
          <div v-else>
            <div class="mb-8">
              <h3 class="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2 border-b pb-2">
                <BookOpen class="w-5 h-5 text-blue-600" />
                1. Đánh giá chung lộ trình học tập
              </h3>
              
              <div class="space-y-4">
                <template v-for="(question, index) in store.feedbackQuestions" :key="'gen_' + question.id">
                  <div v-if="!isMentorQuestion(question.content)" class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                    <div class="font-bold text-gray-800 mb-3 flex gap-2">
                      <span class="text-blue-500">{{ index + 1 }}.</span> {{ question.content }}
                      <span v-if="question.isRequired" class="text-red-500">*</span>
                    </div>
                    
                    <div v-if="(question.questionType || '').toLowerCase() === 'rating'" class="flex flex-col gap-3">
                      <div class="flex items-center gap-6">
                        <el-rate v-model="answerForm[`${question.id}_null`]" :disabled="isAlreadySubmitted" size="large" allow-half />
                        <el-input-number 
                          v-model="answerForm[`${question.id}_null`]" 
                          :disabled="isAlreadySubmitted"
                          :min="0" :max="5" :step="0.5" 
                          controls-position="right" class="!w-24" placeholder="0-5"
                        />
                      </div>
                      
                      <div v-if="answerForm[`${question.id}_null`] > 0 && answerForm[`${question.id}_null`] < 4" class="animate-fade-in">
                        <el-input 
                          v-model="answerForm[`reason_${question.id}_null`]" 
                          :disabled="isAlreadySubmitted"
                          type="textarea" :rows="2" 
                          placeholder="Vui lòng chia sẻ lý do để chúng tôi cải thiện (Bắt buộc)..." 
                        />
                      </div>
                    </div>

                    <div v-else-if="(question.questionType || '').toLowerCase() === 'multiple_choice'">
                      <el-radio-group v-model="answerForm[`${question.id}_null`]" :disabled="isAlreadySubmitted" class="flex flex-col items-start gap-2">
                        <template v-if="parseOptions(question.options).length > 0">
                          <el-radio v-for="(opt, idx) in parseOptions(question.options)" :key="idx" :value="idx" size="large">
                             {{ opt }}
                          </el-radio>
                        </template>
                        <div v-else class="text-sm text-gray-500 italic">Lỗi: Không tìm thấy danh sách đáp án.</div>
                      </el-radio-group>
                    </div>

                    <div v-else-if="(question.questionType || '').toLowerCase() === 'checkbox'">
                      <el-checkbox-group v-model="answerForm[`${question.id}_null`]" :disabled="isAlreadySubmitted" class="flex flex-col items-start gap-2">
                        <template v-if="parseOptions(question.options).length > 0">
                          <el-checkbox v-for="(opt, idx) in parseOptions(question.options)" :key="idx" :value="idx" size="large">
                            {{ opt }}
                          </el-checkbox>
                        </template>
                        <div v-else class="text-sm text-gray-500 italic">Lỗi: Không tìm thấy danh sách đáp án.</div>
                      </el-checkbox-group>
                    </div>

                    <div v-else-if="(question.questionType || '').toLowerCase() === 'text'">
                      <el-input v-model="answerForm[`${question.id}_null`]" :disabled="isAlreadySubmitted" type="textarea" :rows="3" placeholder="Nhập ý kiến của bạn..." />
                    </div>

                    <div v-else>
                      <el-input v-model="answerForm[`${question.id}_null`]" :disabled="isAlreadySubmitted" placeholder="Nhập câu trả lời..." />
                    </div>
                  </div>
                </template>
              </div>
            </div>

            <div v-if="localFeedbackTargets && localFeedbackTargets.length > 0">
              <h3 class="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2 border-b pb-2">
                <Users class="w-5 h-5 text-indigo-600" />
                2. Đánh giá Nhân sự giảng dạy
              </h3>

              <div v-for="mentor in localFeedbackTargets" :key="mentor.id" class="mb-6 bg-indigo-50/50 p-5 rounded-xl border border-indigo-100">
                <div class="flex items-center gap-3 mb-4 bg-white p-3 rounded-lg shadow-sm border border-indigo-50">
                  <div class="w-10 h-10 bg-indigo-100 text-indigo-600 rounded-full flex items-center justify-center font-bold text-lg">
                    {{ mentor.fullName.charAt(0).toUpperCase() }}
                  </div>
                  <div>
                    <h4 class="font-bold text-gray-900">{{ mentor.fullName }}</h4>
                    <p class="text-xs text-gray-500">{{ mentor.role }}</p>
                  </div>
                </div>

                <div class="space-y-4">
                  <template v-for="question in store.feedbackQuestions" :key="`men_${mentor.id}_${question.id}`">
                    <div v-if="isMentorQuestion(question.content)" class="bg-white p-4 rounded-lg border border-gray-100">
                      <div class="font-bold text-gray-800 mb-2 text-sm">{{ question.content }}</div>
                      
                      <div v-if="(question.questionType || '').toLowerCase() === 'rating'" class="flex flex-col gap-3">
                        <div class="flex items-center gap-6">
                          <el-rate v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" size="large" allow-half />
                          <el-input-number 
                            v-model="answerForm[`${question.id}_${mentor.id}`]" 
                            :disabled="isAlreadySubmitted"
                            :min="0" :max="5" :step="0.5" 
                            controls-position="right" class="!w-24"
                          />
                        </div>

                        <div v-if="answerForm[`${question.id}_${mentor.id}`] > 0 && answerForm[`${question.id}_${mentor.id}`] < 4" class="animate-fade-in">
                          <el-input 
                            v-model="answerForm[`reason_${question.id}_${mentor.id}`]" 
                            :disabled="isAlreadySubmitted"
                            type="textarea" :rows="2" 
                            placeholder="Vui lòng nhận xét để nhân sự cải thiện tốt hơn (Bắt buộc)..." 
                          />
                        </div>
                      </div>

                      <div v-else-if="(question.questionType || '').toLowerCase() === 'multiple_choice'">
                        <el-radio-group v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" class="flex flex-col items-start gap-2">
                          <template v-if="parseOptions(question.options).length > 0">
                            <el-radio v-for="(opt, idx) in parseOptions(question.options)" :key="idx" :value="idx" size="large">
                              {{ opt }}
                            </el-radio>
                          </template>
                          <div v-else class="text-sm text-gray-500 italic">Lỗi: Không tìm thấy danh sách đáp án.</div>
                        </el-radio-group>
                      </div>

                      <div v-else-if="(question.questionType || '').toLowerCase() === 'checkbox'">
                        <el-checkbox-group v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" class="flex flex-col items-start gap-2">
                          <template v-if="parseOptions(question.options).length > 0">
                            <el-checkbox v-for="(opt, idx) in parseOptions(question.options)" :key="idx" :value="idx" size="large">
                              {{ opt }}
                            </el-checkbox>
                          </template>
                          <div v-else class="text-sm text-gray-500 italic">Lỗi: Không tìm thấy danh sách đáp án.</div>
                        </el-checkbox-group>
                      </div>

                      <div v-else-if="(question.questionType || '').toLowerCase() === 'text'">
                        <el-input v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" type="textarea" :rows="2" placeholder="Nhận xét riêng về nhân sự này..." />
                      </div>
                      
                      <div v-else>
                        <el-input v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" placeholder="Nhập câu trả lời..." />
                      </div>
                    </div>
                  </template>
                </div>
              </div>
            </div>

          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-100 mt-2">
          <el-button @click="showFeedbackModal = false" class="!px-6">Đóng</el-button>
          <el-button 
            v-if="!isAlreadySubmitted && store.feedbackQuestions.length > 0" 
            type="primary" 
            @click="submitFeedbackForm" 
            :loading="store.isLoading"
            class="!px-6 shadow-md font-bold"
          >
            Hoàn tất & Gửi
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
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.overflow-x-auto::-webkit-scrollbar {
  display: none;
}
.overflow-x-auto {
  -ms-overflow-style: none; 
  scrollbar-width: none;  
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1; 
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #d8b4fe; 
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #a855f7; 
}
</style>