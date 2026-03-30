<template>
  <div class="p-6 max-w-7xl mx-auto">
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">📚 Quản lý Đào tạo (LMS)</h1>
        <p class="text-slate-500 text-sm mt-1">Xây dựng giáo trình, bài giảng và bài test cho Cộng tác viên</p>
      </div>
      <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none" @click="showCourseModal = true">
        <span class="mr-2">➕</span> Thêm Khóa học
      </el-button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6" v-loading="store.isLoading">
      <div 
        v-for="course in store.courses" :key="course.id"
        class="bg-white border border-slate-200 rounded-2xl overflow-hidden hover:shadow-xl transition-all group flex flex-col"
      >
        <div class="h-40 bg-gradient-to-br from-indigo-100 to-blue-50 relative flex items-center justify-center">
          <span class="text-4xl group-hover:scale-110 transition-transform">🎓</span>
          <div v-if="course.is_mandatory" class="absolute top-2 right-2 bg-red-100 text-red-600 text-[10px] font-bold px-2 py-1 rounded-md uppercase">
            Bắt buộc
          </div>
        </div>

        <div class="p-5 flex-1 flex flex-col">
          <h3 class="text-lg font-bold text-slate-800 mb-2 line-clamp-2" :title="course.title">{{ course.title }}</h3>
          
          <div class="flex gap-2 mt-auto pt-4 border-t border-slate-100">
            <el-button class="flex-1 !rounded-lg" size="small" @click="openLessonManager(course)">
              📝 Bài giảng
            </el-button>
            <el-button type="primary" plain class="!rounded-lg" size="small" @click="openQuizManager(course)">
              🎯 Quiz
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!store.isLoading && store.courses.length === 0" description="Chưa có khóa học nào. Hãy khởi tạo ngay!" />

    <el-dialog v-model="showCourseModal" title="✨ Khởi tạo Khóa học mới" width="500px" class="!rounded-2xl">
      <el-form :model="courseForm" label-position="top">
        <el-form-item label="Tên khóa học" required>
          <el-input v-model="courseForm.title" placeholder="Nhập tên khóa học..." size="large" />
        </el-form-item>
        <el-form-item label="Mô tả">
          <el-input v-model="courseForm.description" type="textarea" :rows="3" placeholder="Khóa học này dành cho ai?" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="courseForm.is_mandatory" label="Đánh dấu là khóa học BẮT BUỘC" border class="w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showCourseModal = false" class="!rounded-lg">Hủy</el-button>
          <el-button type="primary" @click="handleCreateCourse" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none">
            Tạo Khóa Học
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer v-model="showLessonDrawer" :title="`📚 Bài giảng: ${selectedCourse?.title}`" size="600px">
      <div class="mb-6 bg-slate-50 p-4 rounded-xl border border-slate-200">
        <h4 class="font-bold text-slate-700 mb-3 text-sm">Thêm bài giảng mới</h4>
        <div class="flex flex-col gap-3">
          <el-input v-model="lessonForm.title" placeholder="Tiêu đề bài giảng..." />
          <el-input v-model="lessonForm.video_url" placeholder="Link Video (Youtube/Drive)..." />
          <el-button type="primary" @click="handleAddLesson" :loading="store.isSubmitting" class="!bg-indigo-600 !border-none self-end">
            ➕ Thêm vào danh sách
          </el-button>
        </div>
      </div>

      <div class="space-y-3">
        <div v-for="(lesson, index) in store.currentLessons" :key="lesson.id" class="p-3 bg-white border border-slate-200 rounded-xl shadow-sm flex items-center justify-between hover:border-indigo-300 transition-colors">
          <div class="flex items-center gap-4">
            <div class="w-8 h-8 rounded-full bg-indigo-50 text-indigo-600 font-bold flex items-center justify-center text-sm shrink-0">
              {{ lesson.order_index || index + 1 }}
            </div>
            <div>
              <p class="font-bold text-slate-800 text-sm line-clamp-1" :title="lesson.title">{{ lesson.title }}</p>
              <a v-if="lesson.video_url" :href="lesson.video_url" target="_blank" class="text-xs text-blue-500 hover:underline">📺 Xem Video</a>
            </div>
          </div>
          <el-button type="danger" text circle size="small">🗑️</el-button>
        </div>
        <el-empty v-if="store.currentLessons.length === 0" description="Khóa học này chưa có bài giảng" :image-size="80" />
      </div>
    </el-drawer>

    <el-drawer v-model="showQuizDrawer" :title="`🎯 Bài Thi: ${selectedCourse?.title}`" size="750px">
      <div class="h-full flex flex-col" v-loading="store.isLoading">
        
        <div class="flex-1 overflow-y-auto pr-2 space-y-6 pb-20">
          <div class="bg-indigo-50/50 p-5 rounded-2xl border border-indigo-100 shrink-0">
            <h3 class="font-bold text-indigo-800 mb-4 flex items-center gap-2">
              <span class="text-xl">⚙️</span> Cấu hình & Luật bốc đề ngẫu nhiên
            </h3>
            
            <div class="grid grid-cols-3 gap-4 mb-4">
              <div>
                <label class="block text-xs font-bold text-slate-600 mb-1 uppercase">Thời gian (Phút)</label>
                <el-input-number v-model="quizForm.time_limit_minutes" :min="1" class="w-full" />
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-600 mb-1 uppercase">Điểm đậu (%)</label>
                <el-input-number v-model="quizForm.pass_score" :min="1" :max="100" class="w-full" />
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-600 mb-1 uppercase text-indigo-600">Tổng số câu hỏi</label>
                <el-input-number v-model="quizForm.total_questions" :min="1" class="w-full" />
              </div>
            </div>

            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold text-slate-600 mb-1 uppercase">Chủ đề bốc ngẫu nhiên</label>
                <el-select v-model="quizForm.target_category_ids" multiple placeholder="Tất cả chủ đề..." class="w-full" collapse-tags>
                  <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
                </el-select>
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-600 mb-1 uppercase">Độ khó bốc ngẫu nhiên</label>
                <el-select v-model="quizForm.target_levels" multiple placeholder="Mọi độ khó..." class="w-full" collapse-tags>
                  <el-option label="🟢 Dễ (EASY)" value="EASY" />
                  <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
                  <el-option label="🔴 Khó (HARD)" value="HARD" />
                </el-select>
              </div>
            </div>
          </div>

          <div class="flex justify-between items-end px-1 mt-6">
            <div>
              <h3 class="font-bold text-slate-800 flex items-center gap-2">
                <span class="text-xl">📌</span> Câu hỏi Cố định (Bắt buộc có)
              </h3>
              <p class="text-sm text-slate-500 mt-1">
                Đã ghim: <strong class="text-indigo-600">{{ quizForm.questions.length }}</strong> câu / 
                Còn thiếu: <strong class="text-orange-500">{{ Math.max(0, quizForm.total_questions - quizForm.questions.length) }}</strong> câu (Sẽ bốc ngẫu nhiên từ kho)
              </p>
            </div>
          </div>

          <div v-for="(q, qIndex) in quizForm.questions" :key="qIndex" class="p-4 bg-white border border-slate-200 rounded-xl relative shadow-sm hover:border-indigo-300 transition-colors">
            
            <div class="absolute -top-3 -left-3 w-8 h-8 bg-indigo-600 text-white font-black rounded-full flex items-center justify-center border-4 border-white shadow-sm">
              {{ qIndex + 1 }}
            </div>
            
            <div class="absolute top-2 right-2">
              <el-button type="danger" text circle @click="removeQuestion(qIndex)">🗑️</el-button>
            </div>

            <el-input v-model="q.content" type="textarea" :rows="2" placeholder="Nhập nội dung câu hỏi cố định..." class="mt-2 mb-4 !text-lg font-medium" />

            <div class="space-y-2 ml-4 border-l-2 border-slate-100 pl-4">
              <div v-for="(opt, oIndex) in q.options" :key="oIndex" class="flex items-center gap-2 group">
                <el-radio 
                  v-model="q.correctIndex" 
                  :label="oIndex" 
                  size="large"
                  class="!mr-0"
                  @change="markCorrectOption(qIndex, Number(oIndex))"
                >
                  <span class="sr-only">Đáp án đúng</span>
                </el-radio>
                
                <el-input v-model="opt.content" placeholder="Nội dung đáp án..." class="flex-1" :class="{ '!border-green-500 bg-green-50/50': opt.is_correct }" />
                
                <el-button type="danger" text circle size="small" class="opacity-0 group-hover:opacity-100" @click="removeOption(qIndex, Number(oIndex))">✖</el-button>
              </div>

              <el-button type="primary" plain size="small" class="mt-2" @click="addOption(qIndex)">
                + Thêm đáp án
              </el-button>
            </div>
          </div>

          <el-button class="w-full !border-dashed !border-2 !border-indigo-300 !text-indigo-600 !bg-indigo-50 hover:!bg-indigo-100 !rounded-xl !py-6" @click="addQuestion">
            <span class="text-xl mr-2">➕</span> Ghim thêm Câu Hỏi cố định
          </el-button>
        </div>

        <div class="absolute bottom-0 left-0 w-full bg-white border-t border-slate-200 p-4 flex justify-end gap-3 z-10">
          <el-button @click="showQuizDrawer = false" class="!rounded-lg">Hủy</el-button>
          <el-button type="primary" @click="handleSaveQuiz" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none px-8 font-bold">
            💾 Lưu Cấu Hình Bài Thi
          </el-button>
        </div>
      </div>
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useLmsAdminStore } from '../stores/lms-admin.store';
import { ElMessage } from 'element-plus';
import request from '@/shared/services/request'; // 🌟 Đã import request

const store = useLmsAdminStore();

// UI States
const categories = ref<any[]>([]);
const showCourseModal = ref(false);
const showLessonDrawer = ref(false);
const showQuizDrawer = ref(false);
const selectedCourse = ref<any>(null);

// Forms
const courseForm = reactive({ title: '', description: '', is_mandatory: false });
const lessonForm = reactive({ title: '', video_url: '' });

// --- LOGIC CHO QUIZ ---
const quizForm = reactive({
  time_limit_minutes: 15,
  pass_score: 80,
  total_questions: 10, // 🌟 Mới: Tổng số câu
  target_category_ids: [] as number[], // 🌟 Mới: Mảng ID chủ đề
  target_levels: [] as string[], // 🌟 Mới: Mảng độ khó
  questions: [] as any[]
});

// Hàm lấy danh mục từ API Master Data
const fetchCategories = async () => {
    try {
        const res: any = await request.get('/admin/lms/categories'); 
        if (res.code === 1000) categories.value = res.result;
    } catch (e) { console.error('Lỗi tải danh mục'); }
};

onMounted(() => {
  store.fetchCourses();
  fetchCategories();
});

// --- HÀM KHÓA HỌC ---
const handleCreateCourse = async () => {
  if (!courseForm.title) {
    ElMessage.warning('Vui lòng nhập tên khóa học');
    return;
  }
  const success = await store.createCourse({ ...courseForm });
  if (success) {
    showCourseModal.value = false;
    courseForm.title = ''; courseForm.description = ''; courseForm.is_mandatory = false;
  }
};

// --- HÀM BÀI GIẢNG ---
const openLessonManager = async (course: any) => {
  selectedCourse.value = course;
  showLessonDrawer.value = true;
  await store.fetchLessons(course.id);
};

const handleAddLesson = async () => {
  if (!lessonForm.title || !lessonForm.video_url) {
    ElMessage.warning('Vui lòng nhập tiêu đề và link video');
    return;
  }
  const success = await store.createLesson({
    course_id: selectedCourse.value.id,
    title: lessonForm.title,
    video_url: lessonForm.video_url,
    content_type: 'VIDEO'
  });
  
  if (success) {
    lessonForm.title = ''; lessonForm.video_url = '';
  }
};

// --- HÀM BÀI THI (QUIZ) ---
const openQuizManager = async (course: any) => {
  selectedCourse.value = course;
  showQuizDrawer.value = true;
  await store.fetchQuiz(course.id);
  
  if (store.currentQuiz) {
    quizForm.time_limit_minutes = store.currentQuiz.time_limit_minutes || 15;
    quizForm.pass_score = store.currentQuiz.pass_score || 80;
    quizForm.total_questions = store.currentQuiz.total_questions || 10;
    
    // Nạp luật Chủ đề
    if (store.currentQuiz.target_category_ids) {
        quizForm.target_category_ids = store.currentQuiz.target_category_ids.split(',').map(Number);
    } else {
        quizForm.target_category_ids = [];
    }

    // Nạp luật Độ khó
    if (store.currentQuiz.target_levels) {
        quizForm.target_levels = store.currentQuiz.target_levels.split(',');
    } else {
        quizForm.target_levels = [];
    }
    
    // Nạp câu hỏi ghim
    if(store.currentQuiz.questions && store.currentQuiz.questions.length > 0) {
        quizForm.questions = store.currentQuiz.questions.map((q: any) => {
          const correctIndex = q.options.findIndex((o: any) => o.is_correct);
          return { ...q, correctIndex: correctIndex !== -1 ? correctIndex : 0 };
        });
    } else {
        quizForm.questions = [];
    }
  } else {
    // Reset form nếu chưa có Quiz
    quizForm.time_limit_minutes = 15;
    quizForm.pass_score = 80;
    quizForm.total_questions = 10;
    quizForm.target_category_ids = [];
    quizForm.target_levels = [];
    quizForm.questions = [];
  }
};

const addQuestion = () => {
  quizForm.questions.push({
    content: '', question_type: 'SINGLE_CHOICE', correctIndex: 0,
    options: [{ content: '', is_correct: true }, { content: '', is_correct: false }]
  });
};

const removeQuestion = (qIndex: number) => { quizForm.questions.splice(qIndex, 1); };
const addOption = (qIndex: number) => { quizForm.questions[qIndex].options.push({ content: '', is_correct: false }); };
const removeOption = (qIndex: number, oIndex: number) => { quizForm.questions[qIndex].options.splice(oIndex, 1); };

const markCorrectOption = (qIndex: number, oIndex: number) => {
  quizForm.questions[qIndex].options.forEach((opt: any, idx: number) => { opt.is_correct = (idx === oIndex); });
};

const handleSaveQuiz = async () => {
  // Validate số lượng
  if (quizForm.questions.length > quizForm.total_questions) {
      ElMessage.warning(`Lỗi: Bạn đã ghim ${quizForm.questions.length} câu, nhưng Tổng số câu chỉ là ${quizForm.total_questions}!`);
      return;
  }

  // Validate nội dung câu ghim
  if (quizForm.questions.some(q => !q.content || q.options.some((o:any) => !o.content))) {
    ElMessage.warning('Vui lòng điền đầy đủ nội dung câu hỏi ghim và đáp án!');
    return;
  }
  
  // Gửi Payload bao gồm cả cấu hình luật và mảng câu hỏi ghim
  const success = await store.saveQuizConfig(selectedCourse.value.id, quizForm);
  if (success) { showQuizDrawer.value = false; }
};
</script>