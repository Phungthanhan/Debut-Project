Page<template>
    <div class="min-h-screen bg-gray-50 flex flex-col" v-loading="isLoading">
        <header class="bg-white shadow-sm border-b border-gray-200 sticky top-0 z-50">
            <div class="max-w-5xl mx-auto px-4 h-16 flex items-center justify-between">
                <div class="flex items-center gap-3">
                    <div class="w-10 h-10 bg-indigo-100 rounded-full flex items-center justify-center text-indigo-600">
                        <el-icon class="text-xl">
                            <Reading />
                        </el-icon>
                    </div>
                    <div>
                        <h1 class="font-bold text-gray-800 text-lg leading-tight">Bài Kiểm Tra Năng Lực</h1>
                        <p class="text-xs text-gray-500">Hãy tập trung để đạt kết quả tốt nhất!</p>
                    </div>
                </div>

                <div v-if="quizData" class="flex items-center gap-6">
                    <div class="bg-red-50 px-4 py-2 rounded-lg border border-red-100 flex items-center gap-2">
                        <el-icon class="text-red-500 text-xl">
                            <Timer />
                        </el-icon>
                        <span class="text-red-600 font-mono font-bold text-xl">{{ formattedTime }}</span>
                    </div>
                    <el-button type="primary" size="large" class="!font-bold shadow-md shadow-indigo-200"
                        :loading="submittingQuiz" @click="confirmSubmit">
                        Nộp Bài Khảo Sát
                    </el-button>
                </div>
            </div>
        </header>

        <main class="flex-1 max-w-5xl mx-auto w-full px-4 py-8">

            <el-empty v-if="!isLoading && !quizData" description="Lỗi không thể tải đề thi. Vui lòng quay lại sau." />
            <el-empty v-if="!isLoading && quizData && quizData.questions.length === 0" description="Ngân hàng câu hỏi đang trống, không đủ để tạo đề thi!" />

            <div v-if="quizData && currentQuestion" class="bg-white rounded-2xl shadow-sm border border-gray-100 p-8">

                <div class="mb-12">
                    <div class="flex gap-4 mb-6 relative">
                        <div
                            class="w-10 h-10 shrink-0 bg-gray-100 text-gray-600 font-black rounded-full flex items-center justify-center text-lg">
                            {{ currentQuestionIndex + 1 }}
                        </div>
                        <h2 class="text-xl font-bold text-gray-800 leading-relaxed pt-1 flex-1">
                            {{ currentQuestion.content }}
                        </h2>
                    </div>

                    <div class="pl-14 space-y-3">
                        <label v-for="opt in currentQuestion.options" :key="opt.id"
                            class="flex items-center gap-3 p-4 border rounded-xl cursor-pointer hover:bg-indigo-50 hover:border-indigo-300 transition-colors"
                            :class="{ 'bg-indigo-50 border-indigo-500 ring-2 ring-indigo-200': answers[currentQuestion.id] === opt.id }">
                            <input type="radio" :name="'question_' + currentQuestion.id" :id="'opt_' + opt.id"
                                class="w-5 h-5 text-indigo-600 border-gray-300 focus:ring-indigo-500 cursor-pointer"
                                @change="handleSelectAnswer(currentQuestion.id, opt.id)"
                                :checked="answers[currentQuestion.id] === opt.id" />

                            <span class="text-gray-700 text-lg flex-1 cursor-pointer">
                                {{ opt.content }}
                            </span>
                        </label>
                    </div>
                </div>

                <div class="flex justify-between items-center border-t border-gray-100 pt-6 mt-8">
                    <el-button v-if="currentQuestionIndex > 0" size="large" plain @click="prevQuestion">
                        <el-icon class="mr-2">
                            <ArrowLeft />
                        </el-icon> Câu trước
                    </el-button>

                    <div v-else class="w-[120px]"></div> <span class="text-gray-500 font-medium">Câu {{
                        currentQuestionIndex + 1 }} / {{ quizData.questions.length }}</span>

                    <el-button v-if="currentQuestionIndex < quizData.questions.length - 1" size="large" type="primary"
                        plain @click="nextQuestion">
                        Câu tiếp theo <el-icon class="ml-2">
                            <ArrowRight />
                        </el-icon>
                    </el-button>

                    <el-button v-else size="large" type="primary" class="!bg-indigo-600 !border-none"
                        @click="confirmSubmit">
                        💾 Nộp bài khảo sát
                    </el-button>
                </div>
            </div>
        </main>
    </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessageBox, ElMessage } from 'element-plus';
import { Reading, Timer, ArrowLeft, ArrowRight } from '@element-plus/icons-vue';

// Import Service API
import request from '@/shared/services/request';

// Types (Định nghĩa trực tiếp cho gọn file)
interface QuizOption {
    id: number;
    content: string;
}

interface QuizQuestion {
    id: number;
    content: string;
    questionType: string;
    options: QuizOption[];
}

interface QuizStartResponse {
    quizId: number;
    timeLimit: number; // phút
    questions: QuizQuestion[];
}

// ==========================================
// CÁC BIẾN TRẠNG THÁI (STATE)
// ==========================================
const route = useRoute();
const router = useRouter();
const courseId = Number(route.params.id);

const quizData = ref<QuizStartResponse | null>(null);
const isLoading = ref(true);
const currentQuestionIndex = ref(0); // Chỉ số câu hỏi hiện tại
const submittingQuiz = ref(false);

// 🌟 Lưu đáp án: { question_id: selected_option_id }
const answers = ref<Record<number, number>>({});

// 🌟 Tính toán câu hỏi hiện tại dựa trên Index
const currentQuestion = computed(() => {
    if (quizData.value && quizData.value.questions.length > 0) {
        return quizData.value.questions[currentQuestionIndex.value];
    }
    return null;
});

// ==========================================
// LOGIC TIMER (ĐẾM NGƯỢC)
// ==========================================
const timeLeft = ref(0); // giây
let timerInterval: any = null;

const formattedTime = computed(() => {
    const m = Math.floor(timeLeft.value / 60).toString().padStart(2, '0');
    const s = (timeLeft.value % 60).toString().padStart(2, '0');
    return `${m}:${s}`;
});

const startTimer = (minutes: number) => {
    timeLeft.value = minutes * 60; // Đổi sang giây
    clearInterval(timerInterval);
    timerInterval = setInterval(() => {
        if (timeLeft.value > 0) {
            timeLeft.value--;
        } else {
            // 🌟 Hết giờ -> Tự động nộp bài
            clearInterval(timerInterval);
            ElMessage.warning('Đã hết thời gian làm bài. Hệ thống tự động nộp bài!');
            submitQuizAction(true); // Nộp tự động
        }
    }, 1000);
};

onUnmounted(() => clearInterval(timerInterval));

// ==========================================
// GỌI API & LOGIC NGƯỜI DÙNG
// ==========================================

// 1. Lấy đề thi khi vào trang
onMounted(async () => {
    try {
        isLoading.value = true;
        const res: any = await request.get('/admin/lms/questions/start', { params: { courseId } });
        if (res.code === 1000 && res.result) {
            quizData.value = res.result;
            currentQuestionIndex.value = 0; // Về câu 1
            answers.value = {}; // Reset đáp án
            if (quizData.value && quizData.value.timeLimit > 0) {
                startTimer(quizData.value.timeLimit);
            }
        } else {
            ElMessage.error('Đề thi chưa được cấu hình hoặc đang trống.');
        }
    } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Lỗi khi tải đề thi');
    } finally {
        isLoading.value = false;
    }
});

// 2. Logic chọn đáp án
const handleSelectAnswer = (questionId: number, optionId: number) => {
    answers.value[questionId] = optionId;
};

// 3. Logic điều hướng
const nextQuestion = () => {
    if (quizData.value && currentQuestionIndex.value < quizData.value.questions.length - 1) {
        currentQuestionIndex.value++;
        window.scrollTo(0, 0); // Lên đầu trang
    }
};

const prevQuestion = () => {
    if (currentQuestionIndex.value > 0) {
        currentQuestionIndex.value--;
        window.scrollTo(0, 0);
    }
};

// 4. Logic nộp bài
const confirmSubmit = () => {
    if (!quizData.value) return;

    // Kiểm tra xem đã làm hết câu chưa
    const answeredCount = Object.keys(answers.value).length;
    const totalQuestions = quizData.value.questions.length;

    if (answeredCount < totalQuestions) {
        ElMessage.warning(`Bạn chưa trả lời hết câu hỏi (Mới trả lời ${answeredCount}/${totalQuestions} câu)`);
        return;
    }

    ElMessageBox.confirm(
        'Bạn đã chắc chắn muốn nộp bài chưa? Bạn không thể thay đổi đáp án sau khi nộp.',
        'Xác nhận nộp bài',
        { confirmButtonText: 'Nộp ngay', cancelButtonText: 'Kiểm tra lại', type: 'warning', center: true }
    ).then(() => {
        submitQuizAction(false); // Nộp thủ công
    }).catch(() => { });
};

const submitQuizAction = async (isAutoSubmit: boolean) => {
    if (!quizData.value) return;
    submittingQuiz.value = true;
    clearInterval(timerInterval); // Dừng đồng hồ

    try {
        // Convert Answers sang payload Backend yêu cầu
        const payload = Object.entries(answers.value).map(([qId, oId]) => ({
            question_id: Number(qId),
            selected_option_id: oId
        }));

        // Gọi API nộp bài (Tôi dùng API cũsubmitQuiz, bạn tự gắn URL đúng nhé)
        const res: any = await request.post(`/lms/quizzes/${quizData.value.quizId}/submit`, { answers: payload });
        if (res.code === 1000) {
            const isPassed = res.result.is_passed;
            const score = res.result.score;

            ElMessageBox.alert(
                `Điểm của bạn: <b>${score} điểm</b>.<br> ${isPassed ? '🎉 CHÚC MỪNG BẠN ĐÃ ĐẬU!' : '😢 Rất tiếc, bạn chưa đạt. Hãy xem lại bài giảng và thử lại.'}`,
                'Kết quả bài thi',
                { dangerouslyUseHTMLString: true, type: isPassed ? 'success' : 'error', showClose: false, confirmButtonText: 'Quay lại khóa học' }
            ).then(() => {
                // Về trang chi tiết khóa học
                router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
            });
        }
    } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Lỗi nộp bài');
    } finally {
        submittingQuiz.value = false;
    }
};
</script>