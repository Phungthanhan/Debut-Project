<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Loading, Right, Back, Check, VideoPlay } from '@element-plus/icons-vue';
import DiscClientService from '../services/disc.service';

const route = useRoute();
const router = useRouter();

// --- STATE ---
const discAttemptId = Number(route.query.discAttemptId);
const hollandAttemptId = ref<number | null>(null);
const questions = ref<any[]>([]);
const answers = ref<Record<number, number>>({});
const loading = ref(false);
const submitting = ref(false);

// State điều khiển giao diện
const hasStarted = ref(false); // false: Hiện Guideline, true: Hiện bài thi
const currentPage = ref(1);
const pageSize = 5; // 5 câu mỗi trang

// --- CONFIG SCALE (Thang đo màu sắc giống ảnh) ---
const scaleOptions = [
  { value: 1, label: 'Rất ghét', color: '#ef4444', ring: 'ring-red-200', active: 'bg-red-500', text: 'text-red-500' },
  { value: 2, label: 'Không thích', color: '#f97316', ring: 'ring-orange-200', active: 'bg-orange-500', text: 'text-orange-500' },
  { value: 3, label: 'Bình thường', color: '#94a3b8', ring: 'ring-slate-200', active: 'bg-slate-400', text: 'text-slate-400' },
  { value: 4, label: 'Thích', color: '#3b82f6', ring: 'ring-blue-200', active: 'bg-blue-500', text: 'text-blue-500' },
  { value: 5, label: 'Rất thích', color: '#22c55e', ring: 'ring-green-200', active: 'bg-green-500', text: 'text-green-500' }
];

// --- COMPUTED ---
const totalPages = computed(() => Math.ceil(questions.value.length / pageSize));

// Lấy danh sách câu hỏi của trang hiện tại
const currentQuestions = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  const end = start + pageSize;
  return questions.value.slice(start, end);
});

// Tính % tiến độ
const progress = computed(() => {
  if (questions.value.length === 0) return 0;
  const answeredCount = Object.values(answers.value).filter(v => v > 0).length;
  return Math.round((answeredCount / questions.value.length) * 100);
});

// Kiểm tra xem trang hiện tại đã làm xong chưa
// Kiểm tra xem trang hiện tại đã làm xong chưa
const isPageCompleted = computed(() => {
  // Thêm ( ... || 0) để xử lý trường hợp undefined
  return currentQuestions.value.every(q => (answers.value[q.id] || 0) > 0);
});

// --- LIFECYCLE ---
onMounted(async () => {
  if (!discAttemptId) {
    router.push('/disc/library');
    return;
  }
  loading.value = true;
  try {
    // 1. Tạo phiên (nếu chưa có) hoặc resume
    const startRes = await DiscClientService.startHollandSession(discAttemptId);
    hollandAttemptId.value = startRes.result.hollandAttemptId;

    // 2. Lấy câu hỏi
    const qRes = await DiscClientService.getHollandQuestions();
    if (qRes.code === 1000) {
      questions.value = qRes.result;
      // Init answers = 0
      questions.value.forEach(q => {
        if (!answers.value[q.id]) answers.value[q.id] = 0;
      });
    }
  } catch (e) {
    ElMessage.error('Không thể tải dữ liệu bài test.');
  } finally {
    loading.value = false;
  }
});

// --- ACTIONS ---

const startTest = () => {
  hasStarted.value = true;
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const handleNextPage = () => {
  if (!isPageCompleted.value) {
    ElMessage.warning('Vui lòng trả lời hết các câu hỏi trong trang này.');
    return;
  }
  
  if (currentPage.value < totalPages.value) {
    currentPage.value++;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  } else {
    // Trang cuối -> Nộp bài
    handleSubmit();
  }
};

const handlePrevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
};

const handleSubmit = async () => {
  // --- THÊM HỘP THOẠI CONFIRM ---
  try {
    await ElMessageBox.confirm('Bạn có chắc chắn muốn nộp bài trắc nghiệm Holland?', 'Xác nhận nộp bài', {
      confirmButtonText: 'Nộp bài',
      cancelButtonText: 'Hủy',
      type: 'info'
    });
  } catch (cancel) {
    return; // Người dùng bấm Hủy thì dừng lại, không làm gì cả
  }
  // -----------------------------
  submitting.value = true;
  try {
    const payload = Object.keys(answers.value).map(qId => ({
      questionId: Number(qId),
      score: answers.value[Number(qId)]
    }));

    const res = await DiscClientService.submitHollandTest(hollandAttemptId.value!, payload);
    if (res.code === 1000) {
      const { nextStep, surveyId } = res.result;
      if (nextStep === 'GO_TO_SURVEY' && surveyId) {
        router.push({ name: 'SurveyExam', params: { id: surveyId }, query: { discAttemptId } });
      } else {
        router.push({ name: 'DiscResult', params: { id: discAttemptId } }); 
      }
    }
  } catch (e) {
    ElMessage.error('Có lỗi khi nộp bài. Vui lòng thử lại.');
  } finally {
    submitting.value = false;
  }
};
</script>

<template>
  <div class="min-h-screen bg-slate-50 font-sans text-slate-700">
    
    <div v-if="!hasStarted" class="container mx-auto px-4 py-10 max-w-2xl min-h-screen flex items-center justify-center">
        <div class="bg-white rounded-3xl shadow-xl p-8 md:p-12 text-center border border-slate-100">
            <div class="w-20 h-20 bg-orange-100 text-orange-500 rounded-full flex items-center justify-center mx-auto mb-6 text-3xl">
                <el-icon><VideoPlay /></el-icon>
            </div>
            
            <h1 class="text-3xl font-extrabold text-slate-800 mb-4">Trắc nghiệm Sở thích Nghề nghiệp</h1>
            <p class="text-slate-500 mb-8 text-lg leading-relaxed">
                Bài trắc nghiệm này dựa trên lý thuyết mật mã Holland (RIASEC). Hãy chọn mức độ yêu thích của bạn đối với các hoạt động được đưa ra.
            </p>

            <div class="bg-slate-50 rounded-xl p-6 text-left space-y-4 mb-8 border border-slate-100">
                <h3 class="font-bold text-slate-800 mb-2">Hướng dẫn làm bài:</h3>
                <div class="flex items-start gap-3">
                    <el-icon class="text-green-500 mt-1"><Check /></el-icon>
                    <span class="text-sm">Trả lời trung thực theo cảm nhận cá nhân của bạn.</span>
                </div>
                <div class="flex items-start gap-3">
                    <el-icon class="text-green-500 mt-1"><Check /></el-icon>
                    <span class="text-sm">Không có câu trả lời đúng hay sai.</span>
                </div>
                <div class="flex items-start gap-3">
                    <el-icon class="text-green-500 mt-1"><Check /></el-icon>
                    <span class="text-sm">Bạn không được bỏ qua câu hỏi nào.</span>
                </div>
            </div>

            <el-button 
                type="primary" 
                size="large" 
                class="!h-14 !px-12 !text-lg !font-bold !rounded-full w-full shadow-lg shadow-blue-200 hover:scale-105 transition-transform"
                :loading="loading"
                @click="startTest"
            >
                Bắt đầu làm bài
            </el-button>
        </div>
    </div>

    <div v-else>
        
        <div class="sticky top-0 z-40 bg-white/90 backdrop-blur-md shadow-sm border-b border-slate-200 px-4 py-3">
            <div class="max-w-3xl mx-auto">
                <div class="flex justify-between text-xs font-bold text-slate-400 uppercase mb-2 tracking-wide">
                    <span>Trang {{ currentPage }} / {{ totalPages }}</span>
                    <span>Đã hoàn thành {{ progress }}%</span>
                </div>
                <el-progress 
                    :percentage="progress" 
                    :show-text="false" 
                    :stroke-width="8" 
                    color="#f97316"
                    class="!m-0"
                />
            </div>
        </div>

        <div class="container mx-auto px-4 py-8 max-w-3xl pb-24">
            
            <transition-group name="fade" tag="div" class="space-y-8">
                <div 
                    v-for="(q, idx) in currentQuestions" 
                    :key="q.id" 
                    class="bg-white rounded-2xl shadow-sm border border-slate-100 p-6 md:p-8"
                >
                    <h3 class="text-xl font-medium text-slate-800 mb-8 text-center leading-relaxed">
                        {{ q.content }}
                    </h3>

                    <div class="flex flex-col md:flex-row items-center justify-between gap-4 md:gap-0 relative">
                        
                        <div class="hidden md:block absolute top-1/2 left-0 right-0 h-1 bg-slate-100 -z-0 rounded-full transform -translate-y-4"></div>

                        <div 
                            v-for="opt in scaleOptions" 
                            :key="opt.value" 
                            class="relative z-10 flex md:flex-col items-center gap-4 md:gap-3 w-full md:w-auto cursor-pointer group"
                            @click="answers[q.id] = opt.value"
                        >
                            <div 
                                class="w-12 h-12 md:w-14 md:h-14 rounded-full border-2 flex items-center justify-center transition-all duration-300 shadow-sm"
                                :class="[
                                    answers[q.id] === opt.value 
                                        ? `scale-110 border-transparent text-white shadow-md ${opt.active}` 
                                        : `border-slate-200 bg-white text-slate-300 hover:border-slate-300`
                                ]"
                            >
                                <el-icon v-if="answers[q.id] === opt.value" class="text-2xl font-bold"><Check /></el-icon>
                                <span v-else class="text-lg font-semibold">{{ opt.value }}</span>
                            </div>

                            <span 
                                class="text-sm font-medium transition-colors"
                                :class="answers[q.id] === opt.value ? opt.text : 'text-slate-400 group-hover:text-slate-600'"
                            >
                                {{ opt.label }}
                            </span>
                        </div>

                    </div>
                </div>
            </transition-group>

            <div class="fixed bottom-0 left-0 right-0 bg-white border-t border-slate-200 p-4 z-30">
                <div class="max-w-3xl mx-auto flex justify-between items-center">
                    <el-button 
                        v-if="currentPage > 1" 
                        size="large" 
                        circle 
                        :icon="Back" 
                        @click="handlePrevPage" 
                        class="!text-slate-500 !border-slate-200 hover:!bg-slate-100"
                    />
                    <div v-else></div> <el-button 
                        type="primary" 
                        size="large" 
                        class="!h-12 !px-8 !rounded-full !text-lg !font-bold shadow-lg shadow-orange-200 !bg-orange-500 !border-orange-500 hover:!bg-orange-600"
                        :loading="submitting"
                        @click="handleNextPage"
                    >
                        {{ currentPage === totalPages ? 'Nộp bài' : 'Tiếp tục' }}
                        <el-icon class="ml-2" v-if="currentPage < totalPages"><Right /></el-icon>
                    </el-button>
                </div>
            </div>

        </div>
    </div>

  </div>
</template>

<style scoped>
/* Animation chuyển trang nhẹ nhàng */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>