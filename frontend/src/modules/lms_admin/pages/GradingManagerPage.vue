<template>
  <div class="p-6 max-w-[1400px] mx-auto h-[calc(100vh-80px)] flex flex-col hide-scrollbar bg-[#F8FAFC]">
    
    <div class="flex items-center justify-between mb-6 bg-white p-6 rounded-3xl border border-gray-200 shadow-sm shrink-0 relative overflow-hidden">
      <div class="relative z-10">
        <div class="inline-flex items-center gap-2 bg-indigo-50 text-indigo-600 px-3 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider mb-2 border border-indigo-100">
          <GraduationCap class="w-4 h-4" /> Quản trị Đào tạo
        </div>
        <h1 class="text-2xl font-black text-gray-900 tracking-tight">Quản lý Chấm thi</h1>
        <p class="text-gray-500 text-sm mt-1">Đánh giá tự luận và phản hồi kết quả trực tiếp cho học viên.</p>
      </div>
      <div class="flex gap-3 relative z-10">
        <div class="bg-amber-50 text-amber-700 px-4 py-2 rounded-xl font-bold border border-amber-200 flex items-center gap-2 shadow-sm">
          <Hourglass class="w-4 h-4" /> Đang chờ chấm: <span class="text-xl text-amber-600 font-black">{{ store.pendingAttempts.length }}</span> bài
        </div>
        <el-button @click="store.fetchPendingAttempts" class="!h-10 !w-10 !rounded-xl shadow-sm hover-lift border-gray-200">
          <RefreshCcw class="w-4 h-4 text-gray-600" />
        </el-button>
      </div>
    </div>

    <div class="flex gap-6 flex-1 min-h-0">
      
      <div class="w-1/3 lg:w-1/4 bg-white rounded-3xl border border-gray-200 shadow-sm flex flex-col overflow-hidden shrink-0">
        <div class="p-4 border-b border-gray-100 bg-gray-50 font-bold text-gray-700 flex justify-between items-center">
          <span class="flex items-center gap-2"><ClipboardList class="w-4 h-4" /> Danh sách nộp bài</span>
          <span class="text-xs bg-indigo-100 text-indigo-700 px-2.5 py-1 rounded-full font-black">{{ store.pendingAttempts.length }}</span>
        </div>
        
        <div class="flex-1 overflow-y-auto p-3 space-y-3 custom-scrollbar" v-loading="store.isLoadingList">
          <el-empty v-if="store.pendingAttempts.length === 0" description="Tuyệt vời! Đã chấm hết bài." :image-size="80" />
          
          <div 
            v-for="attempt in store.pendingAttempts" 
            :key="attempt.id"
            @click="selectAttempt(attempt.id)"
            class="p-4 rounded-2xl border-2 cursor-pointer transition-all duration-200 hover:shadow-md"
            :class="selectedAttemptId === attempt.id ? 'border-indigo-500 bg-indigo-50/50' : 'border-gray-100 hover:border-indigo-200'"
          >
            <div class="flex justify-between items-start mb-2">
              <span class="font-black text-gray-900 text-sm">Attempt #{{ attempt.id }}</span>
              <el-tag size="small" type="warning" effect="light" class="!rounded-md !font-bold border-amber-200 text-amber-600">Chờ chấm</el-tag>
            </div>
            <p class="text-xs text-gray-500 font-medium flex items-center gap-1.5 mb-1.5">
              <User class="w-3.5 h-3.5 text-gray-400" /> ID Học viên: {{ attempt.userId }}
            </p>
            <p class="text-[11px] text-gray-400 flex items-center gap-1.5">
              <CalendarClock class="w-3.5 h-3.5" /> {{ formatDate(attempt.attemptedAt) }}
            </p>
          </div>
        </div>
      </div>

      <div class="flex-1 bg-white rounded-3xl border border-gray-200 shadow-sm flex flex-col overflow-hidden" v-loading="store.isLoadingDetail">
        
        <el-empty v-if="!store.selectedAttemptDetail" description="Chọn một bài làm bên trái để bắt đầu chấm điểm" class="m-auto" />
        
        <div v-else class="h-full flex flex-col">
          <div class="p-6 border-b border-gray-200 bg-gray-50 flex justify-between items-center shrink-0">
            <div>
              <h2 class="font-black text-xl text-gray-900">{{ store.selectedAttemptDetail.quizTitle }}</h2>
              <p class="text-sm font-medium text-gray-500 mt-1.5 flex items-center gap-2">
                <User class="w-4 h-4 text-indigo-500" /> Học viên: <span class="text-indigo-600 font-bold">{{ store.selectedAttemptDetail.userName }}</span>
              </p>
            </div>
            <div class="flex gap-5">
               <div class="text-right border-r border-gray-300 pr-5">
                  <p class="text-[10px] font-bold text-gray-400 uppercase tracking-wider mb-1">Trắc nghiệm (Auto)</p>
                  <p class="text-2xl font-black text-emerald-500">{{ store.selectedAttemptDetail.objectiveScore }}%</p>
               </div>
               <div class="text-right">
                  <p class="text-[10px] font-bold text-indigo-400 uppercase tracking-wider mb-1">Tự luận tối đa</p>
                  <p class="text-2xl font-black text-indigo-500">+ {{ maxAllowedScore }}%</p>
               </div>
            </div>
          </div>

          <div class="flex-1 overflow-y-auto p-6 custom-scrollbar bg-slate-50/50">
            <div v-for="(ea, index) in store.selectedAttemptDetail.essayAnswers" :key="ea.questionId" class="mb-8 last:mb-0">
              <div class="bg-indigo-600 text-white font-bold px-5 py-2.5 rounded-t-2xl text-sm flex items-center gap-2 shadow-sm">
                <FileQuestion class="w-4 h-4" /> Câu hỏi tự luận {{ index + 1 }}:
              </div>
              <div class="bg-white border-x border-gray-200 p-5 font-medium text-gray-800 text-base shadow-sm">
                {{ ea.questionContent }}
              </div>

              <div class="grid grid-cols-2 gap-px bg-gray-200 border-x border-b border-gray-200 rounded-b-2xl overflow-hidden shadow-sm">
                <div class="bg-amber-50/50 p-5">
                  <h4 class="text-xs font-black text-amber-700 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                    <Lightbulb class="w-4 h-4" /> Đáp án mẫu / Tiêu chí
                  </h4>
                  <p class="text-sm text-amber-900/80 whitespace-pre-line leading-relaxed font-medium">
                    {{ ea.sampleAnswer || 'Không có đáp án mẫu' }}
                  </p>
                </div>
                <div class="bg-white p-5 relative group">
                  <h4 class="text-xs font-black text-indigo-600 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                    <PenTool class="w-4 h-4" /> Bài làm của học viên
                  </h4>
                  <p class="text-sm text-gray-700 whitespace-pre-line leading-relaxed">
                    {{ ea.studentAnswer || '(Học viên để trống)' }}
                  </p>
                  <el-button v-if="ea.studentAnswer" class="absolute top-4 right-4 opacity-0 group-hover:opacity-100 transition-opacity !p-2 border-gray-200 text-gray-500 hover:text-indigo-600" size="small" circle @click="copyToClipboard(ea.studentAnswer)">
                     <Copy class="w-3.5 h-3.5" />
                  </el-button>
                </div>
              </div>
            </div>
          </div>

          <div class="p-6 border-t border-gray-200 bg-white shrink-0 shadow-[0_-4px_15px_rgba(0,0,0,0.03)] relative z-10">
            <div class="grid grid-cols-5 gap-6 items-start">
              
              <div class="col-span-1">
                <label class="block text-xs font-black text-gray-700 uppercase tracking-wider mb-2">Điểm Tự luận <span class="text-red-500">*</span></label>
                <el-input-number 
                  v-model="gradingForm.essayScore" 
                  :min="0" 
                  :max="maxAllowedScore"
                  :precision="1"
                  :step="5"
                  class="w-full !rounded-xl custom-number-input" 
                  size="large" 
                  controls-position="right"
                />
                <p class="text-[11px] text-gray-500 mt-2 font-medium leading-tight">
                  Tối đa: <span class="font-bold text-red-500">{{ maxAllowedScore }}%</span>
                </p>
              </div>
              
              <div class="col-span-3">
                <label class="block text-xs font-black text-gray-700 uppercase tracking-wider mb-2">Nhận xét / Phản hồi (Bắt buộc nếu 0 điểm)</label>
                <el-input 
                  v-model="gradingForm.feedback" 
                  type="textarea" 
                  :rows="2" 
                  placeholder="Nhập lời phê, phân tích đúng sai cho học viên..." 
                  class="custom-feedback-input" 
                />
              </div>

              <div class="col-span-1 flex flex-col justify-end h-full pt-6">
                <el-button 
                  type="primary" 
                  @click="handleSubmitGrade" 
                  :loading="store.isSubmitting"
                  class="w-full !rounded-xl !h-[42px] !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-500/30 text-sm transition-transform hover:-translate-y-0.5"
                >
                  <CheckCircle2 class="w-4 h-4 mr-1.5" /> CHỐT ĐIỂM
                </el-button>
              </div>

            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useGradingStore } from '../stores/grading.store'; // Import Store đã tách

// Lucide Icons
import { 
  GraduationCap, Hourglass, RefreshCcw, ClipboardList, User, 
  CalendarClock, FileQuestion, Lightbulb, PenTool, Copy, CheckCircle2 
} from 'lucide-vue-next';

const store = useGradingStore();

const selectedAttemptId = ref<number | null>(null);
const gradingForm = ref({
  essayScore: 0,
  feedback: ''
});

// Tính điểm tối đa Admin được phép cho
const maxAllowedScore = computed(() => {
  if (!store.selectedAttemptDetail) return 0;
  const objScore = Number(store.selectedAttemptDetail.objectiveScore) || 0;
  return Math.max(0, 100 - objScore);
});

// Chọn bài để chấm
const selectAttempt = async (attemptId: number) => {
  if (selectedAttemptId.value === attemptId) return;
  selectedAttemptId.value = attemptId;
  
  // Reset form
  gradingForm.value.essayScore = 0;
  gradingForm.value.feedback = '';
  
  await store.fetchAttemptDetail(attemptId);
};

// Format Date
const formatDate = (dateString: string) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short' }).format(date);
};

// Copy to clipboard
const copyToClipboard = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text);
    ElMessage.success('Đã copy bài làm');
  } catch (err) {}
};

// Submit Logic
const handleSubmitGrade = async () => {
  if (!selectedAttemptId.value || !store.selectedAttemptDetail) return;

  const finalScore = gradingForm.value.essayScore || 0;
  
  if (finalScore === 0 && !gradingForm.value.feedback.trim()) {
      ElMessage.error('Vui lòng nhập nhận xét giải thích vì sao học viên bị 0 điểm phần này!');
      return;
  }

  try {
    await ElMessageBox.confirm(
      `Học viên ${store.selectedAttemptDetail.userName} sẽ nhận thêm ${finalScore}% điểm tự luận. Tổng điểm chốt là ${Number(store.selectedAttemptDetail.objectiveScore) + finalScore}%. Bạn chắc chắn muốn chốt?`,
      'Xác nhận chốt điểm',
      { confirmButtonText: 'Đồng ý', cancelButtonText: 'Xem lại', type: 'warning' }
    );
    
    // Gọi thẳng vào Store đã cấu hình
    const success = await store.submitGrade(selectedAttemptId.value, {
      essayScore: finalScore,
      feedback: gradingForm.value.feedback
    });

    if (success) {
      selectedAttemptId.value = null; // Reset view sau khi chấm xong
    }

  } catch (error) {
    // User cancelled
  }
};

onMounted(() => {
  store.fetchPendingAttempts();
});
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 10px; }

/* Custom Textarea */
.custom-feedback-input :deep(.el-textarea__inner) {
  font-weight: 500;
  color: #334155;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 12px;
  box-shadow: inset 0 2px 4px 0 rgb(0 0 0 / 0.02);
  transition: all 0.2s;
}
.custom-feedback-input :deep(.el-textarea__inner:focus) {
  border-color: #818cf8;
  background-color: #ffffff;
  box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.1);
}

/* Custom Input Number */
.custom-number-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  background-color: #f8fafc;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
.custom-number-input :deep(.el-input__wrapper.is-focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 1px #6366f1 inset, 0 0 0 2px rgba(99, 102, 241, 0.1);
}
.custom-number-input :deep(.el-input__inner) {
  font-weight: 900;
  color: #4f46e5;
  font-size: 16px;
}

.hover-lift { transition: transform 0.2s ease; }
.hover-lift:hover { transform: translateY(-2px); }
</style>