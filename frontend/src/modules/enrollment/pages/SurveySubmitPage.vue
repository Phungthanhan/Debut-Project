<template>
  <div class="min-h-screen bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-3xl mx-auto">
      
      <div v-if="store.isFetchingSurvey" class="flex flex-col items-center justify-center py-20">
        <el-icon class="is-loading text-4xl text-indigo-500 mb-4"><Loading /></el-icon>
        <p class="text-gray-500">Đang tải câu hỏi...</p>
      </div>

      <div v-else-if="!store.pendingSurvey" class="bg-white rounded-2xl shadow-sm p-12 text-center border border-gray-100">
        <div class="w-20 h-20 bg-green-100 text-green-500 rounded-full flex items-center justify-center mx-auto mb-4">
          <el-icon class="text-4xl"><Check /></el-icon>
        </div>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Hoàn tất!</h2>
        <p class="text-gray-500 mb-6">Bạn không có bài khảo sát nào đang chờ xử lý.</p>
        <el-button type="primary" size="large" @click="$router.push('/enrollment/my-learning')">Về không gian học tập</el-button>
      </div>

      <div v-else class="animate-fade-in">
        <div class="text-center mb-8">
          <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">{{ store.pendingSurvey.title }}</h1>
          <p class="mt-3 text-gray-500">Hoàn thành bài đánh giá này để AI thiết kế lộ trình tiếp theo phù hợp nhất với bạn.</p>
        </div>

        <el-card shadow="never" class="rounded-2xl border-gray-200 mb-6" v-for="(q, index) in store.pendingSurvey.questions" :key="q.id">
          <div class="flex gap-4 mb-4">
            <div class="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center shrink-0">
              {{ Number(index) + 1 }}
            </div>
            <h3 class="text-lg font-bold text-gray-800 pt-1">{{ q.content }}</h3>
          </div>

          <div class="pl-12 space-y-3">
            <label 
              v-for="opt in q.options" :key="opt.id"
              class="flex items-center p-4 border rounded-xl cursor-pointer transition-all hover:bg-gray-50"
              :class="answers[q.id] === opt.id ? 'border-indigo-500 bg-indigo-50 ring-1 ring-indigo-500' : 'border-gray-200'"
            >
              <input 
                type="radio" 
                :name="'question_' + q.id" 
                :value="opt.id" 
                v-model="answers[q.id]"
                class="w-5 h-5 text-indigo-600 border-gray-300 focus:ring-indigo-500"
              />
              <span class="ml-3 text-gray-700 font-medium">{{ opt.content }}</span>
            </label>
          </div>
        </el-card>

        <div class="flex justify-end mt-8">
          <el-button 
            type="primary" 
            size="large" 
            class="w-full sm:w-auto px-10 font-bold shadow-md shadow-indigo-200"
            :loading="store.isSubmittingSurvey"
            @click="submitSurvey"
          >
            Nộp bài & Chuyển chặng
          </el-button>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { ElMessage } from 'element-plus';
import { Loading, Check } from '@element-plus/icons-vue';

const store = useEnrollmentStore();
const router = useRouter();

// Lưu câu trả lời dưới dạng object: { questionId: optionId }
// VD: { 1: "A", 2: "C" }
const answers = ref<Record<number, string>>({});

onMounted(async () => {
  await store.fetchPendingSurvey();
});

const submitSurvey = async () => {
  if (!store.pendingSurvey?.questions) return;

  const totalQuestions = store.pendingSurvey.questions.length;
  const answeredCount = Object.keys(answers.value).length;

  if (answeredCount < totalQuestions) {
    ElMessage.warning(`Vui lòng trả lời đủ ${totalQuestions} câu hỏi trước khi nộp!`);
    return;
  }

  // Chuyển đổi format answers cho khớp với DTO của Backend
  // Chuyển đổi format answers cho khớp với DTO của Backend
  const payloadAnswers = Object.keys(answers.value).map(qId => ({
    questionId: Number(qId),
    // 🔥 FIX Ở ĐÂY: Thêm "as string" để ép kiểu cứng cho TypeScript nó câm nín
    selectedOptionId: answers.value[Number(qId)] as string 
  }));
  // 🔥 ĐÃ FIX Ở ĐÂY: Lấy ID một cách an toàn nhất (bao luôn mọi cấu hình JSON của Backend)
  const targetId = store.pendingSurvey.surveyId || store.pendingSurvey.survey_id || store.pendingSurvey.id;

  if (!targetId) {
    ElMessage.error("Lỗi: Không tìm thấy ID bài khảo sát!");
    console.log("Dữ liệu pendingSurvey hiện tại:", store.pendingSurvey);
    return;
  }

  try {
    const success = await store.submitCoachingSurvey(targetId, payloadAnswers);
    if (success) {
      ElMessage.success("Tuyệt vời! AI đang xử lý kết quả của bạn.");
      router.push('/enrollment/my-learning');
    }
  } catch (e) {
    ElMessage.error("Có lỗi xảy ra khi nộp bài.");
  }
};
</script>