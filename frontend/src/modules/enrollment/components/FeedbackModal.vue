<script setup lang="ts">
import { ref } from 'vue';
import { useEnrollmentStore } from '../store';
import { ElMessage } from 'element-plus';
import { BookOpen, Users, CheckCircle2 } from 'lucide-vue-next';

const store = useEnrollmentStore();
const emit = defineEmits(['success']);
const showFeedbackModal = ref(false);
const feedbackClassId = ref<number | null>(null);
const feedbackClassName = ref('');
const feedbackTargetType = ref('CLASS');
const isAlreadySubmitted = ref(false);
const answerForm = ref<Record<string, any>>({});
const defaultClassRating = ref<number>(0);
const defaultClassReason = ref<string>('');

// Expose hàm open để Component cha (MyLearningPage) gọi
const open = async (classId: number, title: string, type: string = 'CLASS') => {
  feedbackClassId.value = classId;
  feedbackClassName.value = title;
  feedbackTargetType.value = type;
  isAlreadySubmitted.value = false;
  answerForm.value = {};
  defaultClassRating.value = 0;
  defaultClassReason.value = '';
  showFeedbackModal.value = true;
  
  try {
    await store.fetchFeedbackQuestions(classId, type);
    const existing = await store.fetchMyFeedbackResponse(classId, type);
    if (existing) {
      isAlreadySubmitted.value = true;
      defaultClassRating.value = existing.classRating || 0;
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
             answerForm.value[key] = textAnswers.map((text: string) => {
                 let idx = optionsArr.findIndex((opt: string) => opt.trim() === text);
                 if (idx === -1 && !isNaN(Number(text))) idx = Number(text);
                 return idx;
             }).filter((i: number) => i !== -1 && i < optionsArr.length);
           } else {
             answerForm.value[key] = [];
           }
        } 
        else {
           answerForm.value[key] = ans.answerValue;
        }
      });
    } 
  }else {
      if (store.feedbackQuestions) {
        store.feedbackQuestions.forEach((q: any) => {
            const qType = (q.questionType || '').toLowerCase();
            if (qType === 'checkbox') answerForm.value[`${q.id}_null`] = [];
            if (store.feedbackMentors && isMentorQuestion(q.content)) {
                 store.feedbackMentors.forEach((m: any) => {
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

defineExpose({ open });

const submitFeedbackForm = async () => {
  if (!feedbackClassId.value) return;

  if (defaultClassRating.value === 0) {
    return ElMessage.warning("Vui lòng đánh giá chung lớp học ở Mục 1 (★)!");
  }

if (defaultClassRating.value > 0 && defaultClassRating.value < 3) {
    if (!defaultClassReason.value || defaultClassReason.value.trim() === '') {
      return ElMessage.warning("Vui lòng nhập lý do đánh giá dưới 3 sao cho lớp học (Mục 1)!");
    }
  }

  for (const q of store.feedbackQuestions) {
    const qType = (q.questionType || '').toLowerCase();
    const hasValue = (val: any) => {
      if (qType === 'checkbox') return Array.isArray(val) && val.length > 0;
      if (qType === 'rating') return typeof val === 'number' && val > 0;
      return val !== null && val !== undefined && String(val).trim() !== '';
    };

    if (!isMentorQuestion(q.content)) {
      const val = answerForm.value[`${q.id}_null`];
      if (q.isRequired && !hasValue(val)) {
        return ElMessage.warning(`Vui lòng trả lời câu hỏi bắt buộc: "${q.content}"`);
      }
      if (qType === 'rating' && val > 0 && val < 3) {
        const reason = answerForm.value[`reason_${q.id}_null`];
        if (!reason || String(reason).trim() === '') {
          return ElMessage.warning(`Vui lòng nhập lý do cho đánh giá dưới 3 sao ở câu: "${q.content}"`);
        }
      }
    } else {
      if (store.feedbackMentors && store.feedbackMentors.length > 0) {
        for (const mentor of store.feedbackMentors) {
          const val = answerForm.value[`${q.id}_${mentor.id}`];
          if (q.isRequired && !hasValue(val)) {
            return ElMessage.warning(`Vui lòng đánh giá Mentor ${mentor.fullName} ở câu: "${q.content}"`);
          }
          if (qType === 'rating' && val > 0 && val < 3) {
            const reason = answerForm.value[`reason_${q.id}_${mentor.id}`];
            if (!reason || String(reason).trim() === '') {
              return ElMessage.warning(`Vui lòng nhập lý do đánh giá dưới 3 sao cho Mentor ${mentor.fullName}`);
            }
          }
        }
      }
    }
  }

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
        answerText: finalAnswerText
      };
    }).filter(item => item !== null);

  if (formattedAnswers.length === 0) {
    return ElMessage.warning("Vui lòng trả lời ít nhất 1 câu hỏi!");
  }

  try {
    await store.submitClassFeedback({
      classId: feedbackClassId.value,
      targetType: feedbackTargetType.value,
      classRating: defaultClassRating.value,
      classRatingReason: defaultClassReason.value,
      answers: formattedAnswers
    });
    ElMessage.success('Cảm ơn bạn đã gửi đánh giá!');
    showFeedbackModal.value = false;
    emit('success');

  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Không thể gửi đánh giá lúc này.');
  }
};

const isMentorQuestion = (content: string) => {
  if (!content) return false;
  const lower = content.toLowerCase();
  return lower.includes('giảng viên') || lower.includes('mentor');
};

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
  <el-dialog v-model="showFeedbackModal" :title="`Đánh giá: ${feedbackClassName}`" width="700px" destroy-on-close>
      <div v-loading="store.isFetchingFeedback" class="min-h-[200px] max-h-[70vh] overflow-y-auto px-2 custom-scrollbar">
        
        <div v-if="isAlreadySubmitted" class="mb-6 bg-blue-50 text-blue-700 p-4 rounded-xl border border-blue-200 flex items-center gap-3 sticky top-0 z-10 shadow-sm">
          <CheckCircle2 class="w-6 h-6 shrink-0" />
          <span class="font-bold">Bạn đang xem lại bài đánh giá đã nộp. Hệ thống đã ghi nhận phản hồi của bạn!</span>
        </div>

        <div class="space-y-8 pb-4">
          
          <!-- 🌟 MỤC 1: ĐÁNH GIÁ MẶC ĐỊNH LỚP HỌC -->
          <!-- 🌟 MỤC 1: ĐÁNH GIÁ MẶC ĐỊNH LỚP HỌC -->
          <div class="mb-4">
            <h3 class="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2 border-b pb-2">
              <Star class="w-5 h-5 text-orange-500 fill-orange-500" />
              1. Đánh giá chung lớp học
            </h3>
            <div class="bg-blue-50 p-5 rounded-xl border border-blue-100 shadow-sm">
              <div class="font-bold text-gray-800 mb-3 flex gap-2">
                Mức độ hài lòng của bạn về tổng thể lớp học này <span class="text-red-500">*</span>
              </div>
              <div class="flex flex-col gap-3">
                <div class="flex items-center gap-6">
                  <el-rate v-model="defaultClassRating" :disabled="isAlreadySubmitted" size="large" allow-half />
                  <el-input-number 
                    v-model="defaultClassRating" 
                    :disabled="isAlreadySubmitted"
                    :min="0" :max="5" :step="0.5" 
                    controls-position="right" class="!w-24" placeholder="0-5"
                  />
                </div>
                
                <div v-if="defaultClassRating > 0 && defaultClassRating < 3" class="animate-fade-in mt-1">
                  <el-input 
                    v-model="defaultClassReason" 
                    :disabled="isAlreadySubmitted"
                    type="textarea" :rows="2" 
                    placeholder="Vui lòng chia sẻ lý do để chúng tôi cải thiện (Bắt buộc)..." 
                  />
                </div>

              </div>
            </div>
          </div>

          <!-- THÔNG BÁO NẾU KHÔNG CÓ CÂU HỎI TỪ ADMIN -->
          <div v-if="store.feedbackQuestions.length === 0" class="text-center py-10 bg-gray-50 rounded-xl border border-dashed border-gray-300 text-gray-500">
            Lớp học này không có thêm câu hỏi phụ nào từ Admin.
          </div>
          
          <div v-else>
            <!-- 🌟 MỤC 2: CÂU HỎI ĐỘNG VỀ LỘ TRÌNH/LỚP HỌC -->
            <div class="mb-8">
              <h3 class="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2 border-b pb-2">
                <BookOpen class="w-5 h-5 text-blue-600" />
                2. Phản hồi chi tiết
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
                      
                      <div v-if="answerForm[`${question.id}_null`] > 0 && answerForm[`${question.id}_null`] < 3" class="animate-fade-in">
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

            <!-- 🌟 MỤC 3: ĐÁNH GIÁ MENTOR (Tự ẩn nếu list mentors trống) -->
            <div v-if="store.feedbackMentors && store.feedbackMentors.length > 0">
              <h3 class="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2 border-b pb-2">
                <Users class="w-5 h-5 text-indigo-600" />
                3. Đánh giá Giảng viên / Mentor
              </h3>

              <div v-for="mentor in store.feedbackMentors" :key="mentor.id" class="mb-6 bg-indigo-50/50 p-5 rounded-xl border border-indigo-100">
                <div class="flex items-center gap-3 mb-4 bg-white p-3 rounded-lg shadow-sm border border-indigo-50">
                  <div class="w-10 h-10 bg-indigo-100 text-indigo-600 rounded-full flex items-center justify-center font-bold text-lg">
                    {{ mentor.fullName.charAt(0) }}
                  </div>
                  <div>
                    <h4 class="font-bold text-gray-900">{{ mentor.fullName }}</h4>
                    <p class="text-xs text-gray-500">Giảng viên chuyên môn</p>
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

                        <div v-if="answerForm[`${question.id}_${mentor.id}`] > 0 && answerForm[`${question.id}_${mentor.id}`] < 3" class="animate-fade-in">
                          <el-input 
                            v-model="answerForm[`reason_${question.id}_${mentor.id}`]" 
                            :disabled="isAlreadySubmitted"
                            type="textarea" :rows="2" 
                            placeholder="Vui lòng nhận xét để Mentor cải thiện tốt hơn (Bắt buộc)..." 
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
                        <el-input v-model="answerForm[`${question.id}_${mentor.id}`]" :disabled="isAlreadySubmitted" type="textarea" :rows="2" placeholder="Nhận xét riêng về Mentor này..." />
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
          <!-- 🌟 SỬA ĐIỀU KIỆN HIỆN NÚT GỬI (Cho gửi kể cả khi form không có câu hỏi phụ) -->
          <el-button 
            v-if="!isAlreadySubmitted" 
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
</template>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #d8b4fe; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #a855f7; }
</style>