<template>
  <div class="p-6 max-w-[1400px] mx-auto h-[calc(100vh-80px)] flex flex-col hide-scrollbar">
    <div class="flex items-center justify-between mb-6 bg-white p-6 rounded-3xl border border-slate-100 shadow-sm shrink-0">
      <div>
        <h1 class="text-2xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <span class="text-3xl">👨‍🏫</span> Quản lý Chấm thi
        </h1>
        <p class="text-slate-500 text-sm mt-1">Chấm điểm các câu hỏi tự luận và gửi phản hồi cho học viên.</p>
      </div>
      <div class="flex gap-3">
        <div class="bg-amber-50 text-amber-600 px-4 py-2 rounded-xl font-bold border border-amber-200 flex items-center gap-2">
          ⏳ Đang chờ chấm: <span class="text-xl">{{ pendingAttempts.length }}</span> bài
        </div>
        <el-button circle @click="fetchPendingAttempts" class="!h-10 !w-10 shadow-sm hover-lift">
          🔄
        </el-button>
      </div>
    </div>

    <div class="flex gap-6 flex-1 min-h-0">
      
      <div class="w-1/3 bg-white rounded-3xl border border-slate-200 shadow-sm flex flex-col overflow-hidden shrink-0">
        <div class="p-4 border-b border-slate-100 bg-slate-50 font-bold text-slate-700 flex justify-between items-center">
          <span>Danh sách bài nộp</span>
          <span class="text-xs bg-indigo-100 text-indigo-700 px-2 py-0.5 rounded-full">{{ pendingAttempts.length }}</span>
        </div>
        <div class="flex-1 overflow-y-auto p-3 space-y-2 custom-scrollbar" v-loading="isLoadingList">
          <el-empty v-if="pendingAttempts.length === 0" description="Tuyệt vời! Đã chấm hết bài." :image-size="80" />
          
          <div 
            v-for="attempt in pendingAttempts" 
            :key="attempt.id"
            @click="selectAttempt(attempt.id)"
            class="p-4 rounded-2xl border-2 cursor-pointer transition-all duration-200 hover:shadow-md"
            :class="selectedAttemptId === attempt.id ? 'border-indigo-500 bg-indigo-50/50' : 'border-slate-100 hover:border-indigo-300'"
          >
            <div class="flex justify-between items-start mb-2">
              <span class="font-black text-slate-800 text-sm">Attempt #{{ attempt.id }}</span>
              <el-tag size="small" type="warning" effect="dark" class="!rounded-md !font-bold">Chờ chấm</el-tag>
            </div>
            <p class="text-xs text-slate-500 font-medium flex items-center gap-1 mb-1">
              👤 User ID: {{ attempt.userId || attempt.user_id }}
            </p>
            <p class="text-[11px] text-slate-400">
              🗓️ {{ formatDate(attempt.attemptedAt || attempt.attempted_at) }}
            </p>
          </div>
        </div>
      </div>

      <div class="flex-1 bg-white rounded-3xl border border-slate-200 shadow-sm flex flex-col overflow-hidden" v-loading="isLoadingDetail">
        
        <el-empty v-if="!selectedAttemptDetail" description="Chọn một bài làm bên trái để bắt đầu chấm điểm" class="m-auto" />
        
        <div v-else class="h-full flex flex-col">
          <div class="p-5 border-b border-slate-200 bg-slate-50 flex justify-between items-center shrink-0">
            <div>
              <h2 class="font-black text-lg text-slate-800">{{ selectedAttemptDetail.quizTitle }}</h2>
              <p class="text-sm font-medium text-slate-500 mt-1 flex items-center gap-2">
                👤 Học viên: <span class="text-indigo-600 font-bold">{{ selectedAttemptDetail.userName }}</span>
              </p>
            </div>
            <div class="flex gap-4">
               <div class="text-right border-r border-slate-300 pr-4">
                  <p class="text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">Trắc nghiệm (Auto)</p>
                  <p class="text-xl font-black text-emerald-600">{{ selectedAttemptDetail.objectiveScore }}%</p>
               </div>
               <div class="text-right">
                  <p class="text-[10px] font-bold text-indigo-400 uppercase tracking-wider mb-1">Tự luận tối đa</p>
                  <p class="text-xl font-black text-indigo-600">+ {{ maxAllowedScore }}%</p>
               </div>
            </div>
          </div>

          <div class="flex-1 overflow-y-auto p-6 custom-scrollbar bg-slate-100/50">
            <div v-for="(ea, index) in selectedAttemptDetail.essayAnswers" :key="ea.questionId" class="mb-8 last:mb-0">
              <div class="bg-indigo-600 text-white font-bold px-4 py-2 rounded-t-2xl text-sm flex gap-2">
                <span>📝 Câu hỏi tự luận {{ Number(index) + 1 }}:</span>
              </div>
              <div class="bg-white border-x border-slate-200 p-5 font-medium text-slate-800 text-base">
                {{ ea.questionContent }}
              </div>

              <div class="grid grid-cols-2 gap-px bg-slate-200 border-x border-b border-slate-200 rounded-b-2xl overflow-hidden shadow-sm">
                <div class="bg-amber-50/80 p-5">
                  <h4 class="text-xs font-black text-amber-700 uppercase tracking-wider mb-3 flex items-center gap-1">
                    <span>💡</span> Đáp án mẫu / Tiêu chí
                  </h4>
                  <p class="text-sm text-amber-900 whitespace-pre-line leading-relaxed font-medium">
                    {{ ea.sampleAnswer || 'Không có đáp án mẫu' }}
                  </p>
                </div>
                <div class="bg-white p-5 relative group">
                  <h4 class="text-xs font-black text-indigo-600 uppercase tracking-wider mb-3 flex items-center gap-1">
                    <span>✍️</span> Bài làm của học viên
                  </h4>
                  <p class="text-sm text-slate-700 whitespace-pre-line leading-relaxed">
                    {{ ea.studentAnswer || '(Học viên để trống)' }}
                  </p>
                  <el-button v-if="ea.studentAnswer" class="absolute top-4 right-4 opacity-0 group-hover:opacity-100 transition-opacity !p-2" size="small" circle title="Copy bài làm" @click="copyToClipboard(ea.studentAnswer)">
                     📋
                  </el-button>
                </div>
              </div>

              
            </div>
          </div>

          <div class="p-6 border-t border-slate-200 bg-white shrink-0 shadow-[0_-4px_10px_rgba(0,0,0,0.02)]">
            <div class="grid grid-cols-5 gap-6 items-start">
              
              <div class="col-span-1">
                <label class="block text-xs font-black text-slate-600 uppercase tracking-wider mb-2">Điểm Tự luận (%) <span class="text-red-500">*</span></label>
                <el-input 
                  v-model.number="gradingForm.essayScore" 
                  type="number"
                  class="w-full custom-score-input" 
                  size="large" 
                  placeholder="Nhập số..."
                  @input="enforceMaxScore"
                >
                  <template #append>%</template>
                </el-input>
                <p class="text-[10px] text-slate-400 mt-2 font-medium leading-tight">
                  Bạn được cho tối đa <span class="font-bold text-red-500">{{ maxAllowedScore }}%</span>.
                </p>
              </div>
              
              <div class="col-span-3">
                <label class="block text-xs font-black text-slate-600 uppercase tracking-wider mb-2">Nhận xét / Phản hồi (Bắt buộc nếu cho 0 điểm)</label>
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
                  @click="submitGrade" 
                  :loading="isSubmitting"
                  class="w-full !rounded-xl !h-[42px] !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-500/30 text-sm transition-transform hover:-translate-y-0.5"
                >
                  ✅ CHỐT ĐIỂM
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
import { GradingService } from '../services/grading.service';

const pendingAttempts = ref<any[]>([]);
const isLoadingList = ref(false);

const selectedAttemptId = ref<number | null>(null);
const selectedAttemptDetail = ref<any>(null);
const isLoadingDetail = ref(false);
const isSubmitting = ref(false);

const gradingForm = ref({
  essayScore: 0 as number | '',
  feedback: ''
});

// 🌟 Tính điểm tối đa Admin được phép cho
const maxAllowedScore = computed(() => {
  if (!selectedAttemptDetail.value) return 0;
  const objScore = Number(selectedAttemptDetail.value.objectiveScore) || 0;
  // Điểm tổng tối đa là 100%, trừ đi điểm trắc nghiệm đã có
  return Math.max(0, 100 - objScore);
});

// 🌟 Hàm ép buộc điểm không vượt qua Max
const enforceMaxScore = () => {
  if (gradingForm.value.essayScore === '') return;
  
  let score = Number(gradingForm.value.essayScore);
  
  if (score < 0) score = 0;
  if (score > maxAllowedScore.value) {
    score = maxAllowedScore.value;
    ElMessage.warning(`Điểm tự luận không được vượt quá ${maxAllowedScore.value}%`);
  }
  
  gradingForm.value.essayScore = score;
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

// Lấy danh sách chờ chấm
const fetchPendingAttempts = async () => {
  isLoadingList.value = true;
  selectedAttemptId.value = null;
  selectedAttemptDetail.value = null;
  
  try {
    const res: any = await GradingService.getPendingAttempts();
    if (res.code === 1000) {
      pendingAttempts.value = res.result || [];
    }
  } catch (error) {
    ElMessage.error('Lỗi tải danh sách bài chờ chấm');
  } finally {
    isLoadingList.value = false;
  }
};

// Chọn bài để chấm
const selectAttempt = async (attemptId: number) => {
  if (selectedAttemptId.value === attemptId) return;
  
  selectedAttemptId.value = attemptId;
  isLoadingDetail.value = true;
  
  // Reset form
  gradingForm.value.essayScore = '';
  gradingForm.value.feedback = '';

  try {
    const res: any = await GradingService.getAttemptDetail(attemptId);
    if (res.code === 1000) {
      selectedAttemptDetail.value = res.result;
    }
  } catch (error) {
    ElMessage.error('Lỗi tải chi tiết bài làm');
    selectedAttemptDetail.value = null;
  } finally {
    isLoadingDetail.value = false;
  }
};

// Nộp điểm
const submitGrade = async () => {
  if (!selectedAttemptId.value) return;

  // 🌟 VALIDATE TRƯỚC KHI SUBMIT
  if (gradingForm.value.essayScore === '') {
     ElMessage.error('Vui lòng nhập điểm tự luận!');
     return;
  }

  const finalScore = Number(gradingForm.value.essayScore);
  
  if (finalScore === 0 && !gradingForm.value.feedback.trim()) {
      ElMessage.error('Vui lòng nhập nhận xét giải thích vì sao học viên bị 0 điểm phần này!');
      return;
  }

  await ElMessageBox.confirm(
    `Học viên ${selectedAttemptDetail.value?.userName} sẽ nhận thêm ${finalScore}% điểm tự luận. Tổng điểm sau khi chấm là ${Number(selectedAttemptDetail.value?.objectiveScore) + finalScore}%. Bạn chắc chắn muốn chốt?`,
    'Xác nhận chốt điểm',
    { confirmButtonText: 'Chốt điểm', cancelButtonText: 'Xem lại', type: 'warning' }
  );

  isSubmitting.value = true;
  try {
    const payload = {
      essayScore: finalScore,
      feedback: gradingForm.value.feedback
    };
    
    const res: any = await GradingService.submitGrade(selectedAttemptId.value, payload);
    if (res.code === 1000) {
      ElMessage.success('Đã chốt điểm và gửi kết quả cho học viên!');
      fetchPendingAttempts(); // Tải lại danh sách, bài vừa chấm sẽ biến mất
    }
  } catch (error) {
    ElMessage.error('Lỗi khi lưu điểm');
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  fetchPendingAttempts();
});
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 10px; }

.custom-feedback-input :deep(.el-textarea__inner) {
  @apply font-medium text-slate-700 bg-slate-50 border border-slate-200 rounded-xl p-3 shadow-inner;
}
.custom-feedback-input :deep(.el-textarea__inner:focus) {
  @apply border-indigo-400 bg-white ring-2 ring-indigo-500/10;
}

/* 🌟 XÓA BỎ NÚT TĂNG GIẢM CỦA INPUT NUMBER TRÊN TRÌNH DUYỆT */
.custom-score-input :deep(input[type=number]::-webkit-inner-spin-button), 
.custom-score-input :deep(input[type=number]::-webkit-outer-spin-button) { 
  -webkit-appearance: none; 
  margin: 0; 
}
.custom-score-input :deep(input[type=number]) {
  -moz-appearance: textfield; /* Firefox */
  @apply font-black text-indigo-600 text-lg;
}
.custom-score-input :deep(.el-input-group__append) {
  @apply bg-slate-100 border-slate-200 text-slate-500 font-bold px-4;
}
.custom-score-input :deep(.el-input__wrapper) {
  @apply rounded-l-xl border border-slate-200 shadow-inner bg-slate-50;
}
.custom-score-input :deep(.el-input__wrapper.is-focus) {
  @apply border-indigo-500 ring-2 ring-indigo-500/20 bg-white;
}

.hover-lift { transition: transform 0.2s ease; }
.hover-lift:hover { transform: translateY(-2px); }
</style>