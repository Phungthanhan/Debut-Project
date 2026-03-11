<script setup lang="ts">
import { ref, reactive } from 'vue';
// 👇 IMPORT STORE
import { useInteractionStore } from "@/modules/interaction_feedback/stores/interaction.store";
import StarRating from '@/shared/components/base/StarRating.vue';

const emit = defineEmits(['rating-success']);
const store = useInteractionStore();

const isOpen = ref(false);
const loading = ref(false);
const isViewOnly = ref(false);
const programTitle = ref('');
const currentClassId = ref<number | null>(null);
const programTypeName = ref('Workshop');

const questions = ref<any[]>([]);
const answers = reactive<Record<number, { rating?: number; text?: string }>>({});
const errors = reactive<Record<number, string>>({});

// --- Helpers (Giữ nguyên) ---
const isType = (question: any, expectedType: string) => {
  const rawType = question.type || question.questionType || question.question_type;
  if (!rawType) return false;
  const typeStr = String(rawType).toUpperCase().trim();
  const target = expectedType.toUpperCase();
  if (typeStr === target) return true;
  if (target === 'MULTIPLE_CHOICE') return typeStr === 'CHOICE' || typeStr === 'MULTIPLE_CHOICE';
  if (target === 'RATING') return typeStr === 'RATING' || typeStr === 'STAR';
  return false;
};

const parseOptions = (optionsString?: string) => {
  if (!optionsString) return [];
  try {
    const parsed = JSON.parse(optionsString);
    if (Array.isArray(parsed)) return parsed.map(o => String(o).trim());
  } catch (e) { }
  return optionsString.split(',').map(o => o.trim()).filter(o => o.length > 0);
};

// --- Actions ---
const open = async (program: any, viewOnly = false) => {
  isOpen.value = true;
  isViewOnly.value = viewOnly;
  programTitle.value = program.title || 'Workshop';
  programTypeName.value = program.typeName || 'Workshop'; 
  currentClassId.value = program.id;
  loading.value = true;

  questions.value = [];
  for (const key in answers) delete answers[key];
  for (const key in errors) delete errors[key];

  try {
    // 1. Gọi Store lấy câu hỏi
    questions.value = await store.getFeedbackQuestions(program.id);

    // Init state
    questions.value.forEach(q => { answers[q.id] = { rating: 0, text: '' }; });

    // 2. Nếu viewOnly -> Gọi store lấy bài đã làm
    if (viewOnly) {
      try {
        const savedRes = await store.getSavedResponse(program.id);
        if (savedRes && savedRes.answers) {
          savedRes.answers.forEach((ans: any) => {
            const target = answers[ans.questionId];
            if (target) {
              target.rating = ans.answerRating || 0;
              target.text = ans.answerText || '';
            }
          });
        }
      } catch (err) { }
    }
  } catch (e) { console.error(e); }
  finally { loading.value = false; }
};

const close = () => { isOpen.value = false; };

const clearError = (qId: number) => {
  if (errors[qId]) delete errors[qId];
}

const validateRatingRange = (qId: number) => {
  const ans = answers[qId];
  if (!ans || ans.rating === undefined) return;
  if (ans.rating > 5) ans.rating = 5;
  if (ans.rating < 0) ans.rating = 0;
  clearError(qId);
};

// --- Submit & Validate ---
const submitRating = async () => {
  if (!currentClassId.value) return;

  for (const key in errors) delete errors[key];
  let isValid = true;

  // Validate Logic (Giữ nguyên logic của bạn)
  for (const q of questions.value) {
    const ans = answers[q.id];

    if (q.isRequired) {
      let hasData = false;
      if (isType(q, 'RATING')) {
        hasData = (ans?.rating !== undefined && ans.rating > 0);
        if (!hasData) errors[q.id] = "Vui lòng chấm điểm cho mục này.";
      } else {
        hasData = (ans?.text !== undefined && ans.text.trim().length > 0);
        if (!hasData) errors[q.id] = "Vui lòng chọn hoặc nhập câu trả lời.";
      }
      if (!hasData) isValid = false;
    }

    if (isType(q, 'RATING') && ans?.rating) {
      if (ans.rating < 1 || ans.rating > 5) {
        errors[q.id] = "Điểm đánh giá phải từ 1 đến 5.";
        isValid = false;
      }
      else if (ans.rating < 5) {
        if (!ans.text || ans.text.trim().length === 0) {
          errors[q.id] = "Bạn đánh giá dưới 5 sao, vui lòng cho biết lý do để chúng tôi cải thiện.";
          isValid = false;
        }
      }
    }
  }

  if (!isValid) return;

  const payloadAnswers = Object.keys(answers).map(qId => {
    const id = Number(qId);
    return {
      questionId: id,
      answerRating: Number(answers[id]?.rating) || 0,
      answerText: answers[id]?.text || ''
    };
  });

  try {
    // Gọi Store Action
    await store.submitSurvey({
      classId: currentClassId.value,
      answers: payloadAnswers
    });

    emit('rating-success');
    close();
  } catch (e) {
    // Lỗi đã được xử lý hiển thị ở store, không cần làm gì thêm hoặc xử lý UI nếu cần
  }
};

defineExpose({ open });
</script>

<template>
  <div v-if="isOpen"
    class="fixed inset-0 z-[999] flex items-center justify-center bg-black/60 backdrop-blur-sm p-4 animate-fade-in">
    <div class="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto flex flex-col">

      <div class="p-6 border-b border-gray-100 flex justify-between items-center sticky top-0 bg-white z-10 shadow-sm">
        <div>
          <h3 class="text-xl font-bold text-gray-800">
    {{ isViewOnly ? 'Chi Tiết Đánh Giá' : `Đánh Giá ${programTypeName}` }}
</h3>
          <p class="text-sm text-gray-500 mt-1 line-clamp-1 font-medium">{{ programTitle }}</p>
        </div>
        <button @click="close"
          class="text-gray-400 hover:text-gray-600 bg-gray-100 hover:bg-gray-200 w-8 h-8 rounded-full flex items-center justify-center transition">&times;</button>
      </div>

      <div class="p-8 space-y-6 flex-grow">

        <div v-if="loading" class="flex flex-col items-center justify-center py-12">
          <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mb-2"></div>
          <p class="text-gray-500 text-sm">Đang tải câu hỏi...</p>
        </div>

        <div v-else-if="questions.length === 0" class="text-center py-12 bg-red-50 rounded-xl border border-red-100">
  <p class="text-red-600 font-bold">⚠️ Chưa có form đánh giá cho {{ programTypeName }} này.</p>
</div>

        <form v-else @submit.prevent="submitRating">
          <div class="mb-6 text-sm text-gray-500 italic bg-gray-50 p-3 rounded-lg border border-gray-100">
            💡 Lưu ý: Các trường có dấu <span class="text-red-500 font-bold">(*)</span> là bắt buộc.
            Với câu hỏi chấm điểm, nếu bạn đánh giá <strong>dưới 5 sao</strong>, vui lòng cho biết lý do.
          </div>

          <div v-for="(q, index) in questions" :key="q.id"
            class="border-b border-gray-100 pb-8 last:border-0 last:pb-0">

            <label class="block font-bold text-gray-800 mb-4 text-lg">
              <span class="bg-blue-100 text-blue-700 text-xs px-2 py-0.5 rounded mr-2 align-middle">Câu {{ index + 1
              }}</span>
              <span class="align-middle">{{ q.content }}</span>
              <span v-if="q.isRequired" class="text-red-500 ml-1" title="Bắt buộc">*</span>
            </label>

            <div v-if="answers[q.id]">

              <div v-if="isType(q, 'RATING')" class="space-y-4">
                <div class="flex items-center gap-4 bg-gray-50 p-4 rounded-xl border border-gray-200">

                  <div class="flex items-center">
                    <StarRating v-model="answers[q.id]!.rating" :max="5" :size="36" :step="0.5" :readonly="isViewOnly"
                      active-color="#F59E0B" @update:modelValue="clearError(q.id)" />
                  </div>
                  <div class="h-8 w-px bg-gray-300 mx-2"></div>

                  <div class="flex items-center gap-2">
                    <input type="number" v-model.number="answers[q.id]!.rating" :disabled="isViewOnly" min="0" max="5"
                      step="0.5" @input="validateRatingRange(q.id)"
                      class="w-20 border border-gray-300 rounded-lg px-2 py-1 text-center font-bold text-blue-600 focus:ring-2 focus:ring-blue-500 outline-none text-lg"
                      placeholder="0" />
                    <span class="text-gray-400 font-medium">/ 5 điểm</span>
                  </div>
                </div>

                <div class="animate-fade-in">
                  <label class="block text-sm font-semibold mb-2"
                    :class="(answers[q.id]?.rating || 0) < 5 && (answers[q.id]?.rating || 0) > 0 ? 'text-orange-600' : 'text-gray-600'">
                    <span v-if="(answers[q.id]?.rating || 0) === 5">
                      😊 Bạn hài lòng về điều gì nhất? (Tùy chọn)
                    </span>
                    <span v-else-if="(answers[q.id]?.rating || 0) > 0">
                      😟 Vì sao bạn chưa hài lòng? Vui lòng cho biết lý do <span class="text-red-500">(*)</span>
                    </span>
                    <span v-else>
                      Nhập nhận xét của bạn...
                    </span>
                  </label>

                  <textarea v-model="answers[q.id]!.text" :disabled="isViewOnly" rows="2"
                    class="w-full border p-3 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-gray-800 transition text-sm"
                    :class="(answers[q.id]?.rating || 0) < 5 && (answers[q.id]?.rating || 0) > 0 ? 'bg-orange-50 border-orange-200 focus:border-orange-500' : 'bg-gray-50 border-gray-200'"
                    :placeholder="(answers[q.id]?.rating || 0) < 5 ? 'Hãy chia sẻ để chúng tôi cải thiện tốt hơn...' : 'Chia sẻ thêm (không bắt buộc)...'"
                    @input="clearError(q.id)">
                  </textarea>
                </div>
              </div>

              <div v-else-if="isType(q, 'MULTIPLE_CHOICE')" class="space-y-3">
                <div v-if="!q.options || q.options.length === 0"
                  class="text-red-500 text-sm italic border border-red-200 bg-red-50 p-2 rounded">
                  (Lỗi data: Câu hỏi này thiếu các lựa chọn)
                </div>
                <div v-else class="grid grid-cols-1 gap-3">
                  <div v-for="opt in parseOptions(q.options)" :key="opt"
                    @click="!isViewOnly && (answers[q.id]!.text = opt); clearError(q.id)"
                    class="relative flex items-center justify-between p-4 rounded-xl border-2 cursor-pointer transition-all duration-200 group"
                    :class="answers[q.id]?.text === opt
                      ? 'border-blue-500 bg-blue-50 shadow-sm'
                      : 'border-gray-200 hover:border-blue-300 hover:bg-gray-50'">
                    <span class="font-medium text-base"
                      :class="answers[q.id]?.text === opt ? 'text-blue-700' : 'text-gray-700'">{{ opt }}</span>
                    <div class="flex-shrink-0 ml-3">
                      <div v-if="answers[q.id]?.text === opt"
                        class="w-6 h-6 bg-blue-500 rounded-full flex items-center justify-center text-white shadow-sm scale-110 transition-transform">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
                          <path fill-rule="evenodd"
                            d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z"
                            clip-rule="evenodd" />
                        </svg>
                      </div>
                      <div v-else
                        class="w-6 h-6 rounded-full border-2 border-gray-300 group-hover:border-blue-400 transition-colors">
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div v-else>
                <textarea v-model="answers[q.id]!.text" :disabled="isViewOnly" rows="4"
                  class="w-full border border-gray-300 p-4 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none bg-white text-gray-800 placeholder-gray-400 transition shadow-sm resize-none"
                  placeholder="Nhập câu trả lời chi tiết của bạn tại đây..." @input="clearError(q.id)">
                  </textarea>
              </div>

              <div v-if="errors[q.id]"
                class="text-red-500 text-sm mt-2 flex items-center animate-pulse font-medium ml-1">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-1" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd"
                    d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z"
                    clip-rule="evenodd" />
                </svg>
                {{ errors[q.id] }}
              </div>

            </div>
          </div>

          <div v-if="!isViewOnly"
            class="flex justify-end gap-3 mt-8 pt-6 border-t border-gray-100 sticky bottom-0 bg-white pb-2">
            <button type="button" @click="close"
              class="px-6 py-3 text-gray-600 hover:bg-gray-100 rounded-xl font-bold transition">Hủy bỏ</button>
            <button type="submit"
              class="px-8 py-3 bg-blue-600 text-white font-bold rounded-xl hover:bg-blue-700 shadow-lg shadow-blue-200 transition transform active:scale-95 flex items-center gap-2">
              <span>Gửi Đánh Giá</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
input[type=number]::-webkit-inner-spin-button,
input[type=number]::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.animate-fade-in {
  animation: fadeIn 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: scale(0.98);
  }

  to {
    opacity: 1;
    transform: scale(1);
  }
}
</style>