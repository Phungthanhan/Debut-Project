<template>
  <div class="min-h-screen bg-slate-50 pb-24 font-sans relative">
    
    <div class="bg-white border-b border-slate-200 shadow-sm sticky top-0 z-50">
      <div class="max-w-4xl mx-auto px-6 py-4 flex items-center justify-between">
        <div class="flex items-center gap-4">
          <el-button circle @click="handleGoBack" class="!bg-slate-100 hover:!bg-slate-200 border-none shrink-0">
            <span class="text-xl font-bold text-slate-600">←</span>
          </el-button>
          <div class="min-w-0">
            <h1 class="text-lg md:text-xl font-black text-slate-800 truncate">Xem lại bài làm</h1>
            <p class="text-xs font-bold text-slate-500 uppercase tracking-wider truncate">Khóa học ID #{{ courseId }}</p>
          </div>
        </div>

        <div v-if="reviewData" class="flex items-center gap-4 shrink-0">
          <div class="flex flex-col items-end">
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Tổng điểm</span>
            <span class="text-xl font-black" :class="reviewData.isPassed ? 'text-emerald-600' : 'text-red-500'">
              {{ reviewData.totalScore }}<span class="text-sm">%</span>
            </span>
          </div>
          <div class="hidden md:flex px-3 py-1.5 rounded-lg text-xs font-black uppercase tracking-wider"
               :class="reviewData.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'">
            {{ reviewData.status === 'COMPLETED' ? 'ĐÃ CHẤM XONG' : '⏳ ĐANG CHỜ CHẤM' }}
          </div>
        </div>
      </div>
    </div>

    <div class="max-w-4xl mx-auto px-4 md:px-6 mt-8" v-loading="isLoading">
      
      <div v-if="!reviewData && !isLoading" class="text-center py-20 bg-white rounded-3xl border border-slate-200 shadow-sm">
        <el-empty description="Không tìm thấy dữ liệu bài thi gốc của bạn..." />
        <el-button type="primary" @click="handleGoBack" class="mt-4 !rounded-xl">Quay lại bài giảng</el-button>
      </div>

      <div v-if="reviewData" class="space-y-6 md:space-y-8">
        
        <div v-if="reviewData.expertFeedback" class="bg-indigo-50/80 border-2 border-indigo-100 p-6 md:p-8 rounded-[24px] shadow-sm relative overflow-hidden">
          <div class="absolute -right-6 -top-6 text-9xl opacity-5 pointer-events-none">🎓</div>
          <div class="flex flex-col md:flex-row items-start gap-5 relative z-10">
            <div class="w-14 h-14 bg-white text-indigo-600 rounded-2xl flex items-center justify-center text-3xl shadow-sm border border-indigo-100 shrink-0">
              🗣️
            </div>
            <div>
              <h3 class="text-lg font-black text-indigo-900 mb-2 tracking-tight uppercase">Nhận xét từ Chuyên gia</h3>
              <div class="text-slate-700 font-medium whitespace-pre-wrap leading-relaxed text-base bg-white/60 p-4 rounded-xl border border-indigo-100/50">
                {{ reviewData.expertFeedback }}
              </div>
            </div>
          </div>
        </div>

        <div v-else-if="reviewData.status === 'PENDING'" class="bg-amber-50 border-2 border-amber-200 p-6 rounded-[24px] shadow-sm flex flex-col md:flex-row items-start md:items-center gap-5">
          <div class="w-12 h-12 bg-white text-amber-500 rounded-full flex items-center justify-center text-2xl shadow-sm shrink-0">⏳</div>
          <div>
            <h3 class="text-lg font-black text-amber-900 mb-1">Đang chờ chấm điểm</h3>
            <p class="text-amber-800 font-medium text-sm">Bài thi của bạn có phần tự luận nên đang được chuyên gia đọc và đánh giá. Điểm số hiện tại chỉ là điểm trắc nghiệm tạm tính.</p>
          </div>
        </div>

        <div
          v-for="(question, qIndex) in reviewData.questions"
          :key="question.id"
          class="bg-white p-6 md:p-8 rounded-[24px] shadow-sm border border-slate-200 relative pointer-events-none transition-all"
        >
          <div class="absolute -top-4 -left-4 w-12 h-12 text-white font-black rounded-full flex items-center justify-center border-4 border-slate-50 shadow-md text-lg z-10 transition-colors"
               :class="getQuestionBadgeColor(question)">
            {{ Number(qIndex) + 1 }}
          </div>

          <div class="flex justify-end mb-2">
            <span class="text-[10px] font-bold uppercase tracking-wider px-2.5 py-1 rounded-md bg-slate-100 text-slate-500">
              {{ question.questionType === 'MULTIPLE_CHOICE' ? '☑ Chọn nhiều' : (question.questionType === 'ESSAY' ? '📝 Tự luận' : '◉ Chọn 1') }}
            </span>
          </div>

          <h3 class="text-base md:text-lg font-bold text-slate-800 mb-6 leading-relaxed whitespace-pre-line">
            {{ question.content }}
          </h3>

          <div v-if="question.questionType !== 'ESSAY'" class="space-y-3">
            <div
              v-for="option in question.options"
              :key="option.id"
              class="flex items-center p-4 border-2 rounded-xl relative overflow-hidden"
              :class="getOptionStyleClass(question, option)"
            >
              <div v-if="option.isCorrect" class="absolute right-4 w-6 h-6 bg-emerald-500 rounded-full text-white flex items-center justify-center font-black text-sm shadow-sm">✓</div>
              <div v-else-if="isSelected(question, option)" class="absolute right-4 w-6 h-6 bg-red-500 rounded-full text-white flex items-center justify-center font-black text-sm shadow-sm">✗</div>

              <input v-if="question.questionType === 'SINGLE_CHOICE'" type="radio" disabled :checked="isSelected(question, option)" class="w-5 h-5 text-indigo-600 border-slate-300 opacity-100" />
              <input v-else type="checkbox" disabled :checked="isSelected(question, option)" class="w-5 h-5 text-indigo-600 border-slate-300 rounded opacity-100" />
              
              <span class="ml-4 font-medium text-base pr-8" :class="{'font-bold text-slate-900': isSelected(question, option) || option.isCorrect, 'text-slate-500': !isSelected(question, option) && !option.isCorrect}">
                {{ option.content }}
              </span>
            </div>
          </div>

          <div v-else>
            <div class="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Bài làm của bạn:</div>
            <div class="bg-slate-50 border border-slate-200 rounded-xl p-5 min-h-[120px] whitespace-pre-wrap text-slate-700 font-medium text-base">
              {{ question.userTextAnswer || '<Bạn đã để trống câu hỏi này>' }}
            </div>
          </div>

        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { lmsAffiliateService } from "@/modules/lms_affiliate/services/lms_affiliate.service";
import { ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const courseId = Number(route.params.id);

const isLoading = ref(true);
const reviewData = ref<any>(null);

// Lấy dữ liệu bài thi cũ
const fetchReviewData = async () => {
  try {
    isLoading.value = true;
    const res = await lmsAffiliateService.getQuizReviewDetail(courseId);
    if (res && (res.result || res.data)) {
      reviewData.value = res.result || res.data;
    }
  } catch (error) {
    ElMessage.error("Không thể tải dữ liệu bài thi gốc. Vui lòng thử lại.");
    handleGoBack();
  } finally {
    isLoading.value = false;
  }
};

// Hàm check xem user có check vào option này không
const isSelected = (question: any, option: any) => {
  if (!question.userSelectedOptionIds) return false;
  return question.userSelectedOptionIds.includes(option.id);
};

// 🌟 LOGIC BÔI MÀU UI CHO OPTION (ĐÚNG/SAI)
const getOptionStyleClass = (question: any, option: any) => {
  const selected = isSelected(question, option);
  
  if (option.isCorrect) {
    // Là đáp án đúng -> Luôn xanh lá
    return 'border-emerald-500 bg-emerald-50/50';
  }
  if (selected && !option.isCorrect) {
    // User chọn nhưng sai -> Đỏ
    return 'border-red-400 bg-red-50/50';
  }
  // Còn lại: Không đúng và Không chọn -> Xám nhạt
  return 'border-slate-100 bg-slate-50/50 opacity-60 grayscale';
};

// 🌟 LOGIC MÀU CHO CỤC SỐ THỨ TỰ
const getQuestionBadgeColor = (question: any) => {
  if (question.questionType === 'ESSAY') {
    const mode = question.gradingMode || 'MANUAL';
    // Nếu là chấm tự động: Có chữ thì Xanh, bỏ trống thì Đỏ
    if (mode === 'AUTO' || mode === 'AUTO_PASS') {
      return (question.userTextAnswer && question.userTextAnswer.trim().length > 0) ? 'bg-emerald-500' : 'bg-red-500';
    }
    // Nếu là chuyên gia chấm (MANUAL): Luôn màu Xám
    return 'bg-slate-400'; 
  }
  
  if (!question.userSelectedOptionIds || question.userSelectedOptionIds.length === 0) return 'bg-red-500';

  const correctOptionIds = question.options.filter((o: any) => o.isCorrect).map((o: any) => o.id);
  const isExactlyCorrect = question.userSelectedOptionIds.length === correctOptionIds.length && 
                           question.userSelectedOptionIds.every((id: number) => correctOptionIds.includes(id));
  
  return isExactlyCorrect ? 'bg-emerald-500' : 'bg-red-500';
};

const handleGoBack = () => {
  router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
};

onMounted(() => {
  fetchReviewData();
});
</script>