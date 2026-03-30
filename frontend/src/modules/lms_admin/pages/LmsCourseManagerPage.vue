<template>
  <div class="p-6 max-w-7xl mx-auto hide-scrollbar">
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8 bg-white p-6 rounded-3xl border border-slate-100 shadow-sm"
    >
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">
          📚 Quản lý Đào tạo (LMS)
        </h1>
        <p class="text-slate-500 text-base mt-1.5 max-w-2xl">
          Xây dựng giáo trình, bài giảng và bài test cho Cộng tác viên.
        </p>
      </div>
      <el-button
        type="primary"
        size="large"
        class="!rounded-2xl !h-14 !bg-indigo-600 hover:!bg-indigo-700 !border-none !text-lg !font-bold hover-lift px-8"
        @click="openCreateCourseModal"
      >
        <span class="mr-3">➕</span> Thêm Khóa học
      </el-button>
    </div>

    <div
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6"
      v-loading="store.isLoading"
    >
      <CourseCard
        v-for="course in store.courses"
        :key="course.id"
        :course="course"
        @edit="openEditCourseModal"
        @manage-lessons="openLessonManager"
        @manage-quiz="openQuizManager"
        @publish="handlePublishCourse"
      />
    </div>

    <el-empty
      v-if="!store.isLoading && store.courses.length === 0"
      description="Chưa có khóa học nào. Hãy khởi tạo ngay!"
    />

    <CourseFormModal
      v-model:visible="showCourseModal"
      :is-edit-mode="isEditMode"
      :form="courseForm"
      :submitting="store.isSubmitting"
      @save="handleSaveCourse"
      @close="closeCourseModal"
    />

    <el-drawer
      v-model="showLessonDrawer"
      :title="`📚 Bài giảng: ${selectedCourse?.title}`"
      size="650px"
      class="!p-0 rounded-l-[calc(var(--radius)+10px)]"
      @close="cancelEditLesson"
    >
      <div class="h-full flex flex-col">
        <div
          class="p-6 border-b border-slate-100 transition-colors duration-300"
          :class="
            isEditLessonMode
              ? 'bg-indigo-50/80 border-indigo-200'
              : 'bg-slate-50'
          "
        >
          <div class="flex items-center justify-between mb-4">
            <h4
              class="font-black text-base flex items-center gap-2"
              :class="isEditLessonMode ? 'text-indigo-800' : 'text-slate-800'"
            >
              <span v-if="isEditLessonMode" class="animate-pulse">✏️</span
              ><span v-else>➕</span>
              {{
                isEditLessonMode ? "Chỉnh sửa bài giảng" : "Thêm bài giảng mới"
              }}
            </h4>
            <el-button
              v-if="isEditLessonMode"
              size="small"
              type="danger"
              plain
              class="!rounded-lg"
              @click="cancelEditLesson"
              >Hủy sửa</el-button
            >
          </div>

          <div class="space-y-3">
            <el-radio-group
              v-model="lessonForm.content_type"
              size="large"
              class="w-full flex custom-radio-group"
            >
              <el-radio-button label="VIDEO" class="flex-1 !mr-0"
                >📺 Video</el-radio-button
              >
              <el-radio-button label="ARTICLE" class="flex-1 !mr-0"
                >📝 Bài đọc</el-radio-button
              >
              <el-radio-button label="PDF" class="flex-1 !mr-0"
                >📄 PDF</el-radio-button
              >
            </el-radio-group>

            <el-input
              v-model="lessonForm.title"
              placeholder="Tiêu đề bài giảng (Ví dụ: Bài 1: Tổng quan)"
              size="large"
            />

            <el-input
              v-if="
                lessonForm.content_type === 'VIDEO' ||
                lessonForm.content_type === 'PDF'
              "
              v-model="lessonForm.video_url"
              placeholder="Dán Link Video (Youtube) / Link PDF tại đây..."
              size="large"
            />

            <el-input
              v-if="lessonForm.content_type === 'ARTICLE'"
              v-model="lessonForm.content"
              type="textarea"
              :rows="6"
              placeholder="Soạn thảo nội dung bài học tại đây (Hỗ trợ mã HTML)..."
              class="!rounded-xl"
            />

            <div class="flex justify-end pt-2">
              <el-button
                type="primary"
                @click="handleSaveLesson"
                :loading="store.isSubmitting"
                class="!border-none self-end !rounded-xl !h-12 !font-bold px-6 transition-all"
                :class="
                  isEditLessonMode
                    ? '!bg-indigo-700 hover:!bg-indigo-800 shadow-lg'
                    : '!bg-indigo-600'
                "
              >
                {{
                  isEditLessonMode
                    ? "💾 Cập nhật bài giảng"
                    : "➕ Thêm vào giáo trình"
                }}
              </el-button>
            </div>
          </div>
        </div>

        <div class="flex-1 overflow-y-auto p-6 space-y-4 custom-scrollbar">
          <div
            v-for="(lesson, index) in store.currentLessons"
            :key="lesson.id"
            class="p-5 bg-white border border-slate-100 rounded-2xl shadow-sm flex items-center justify-between hover:border-indigo-200 transition-all duration-300 hover:shadow-md group"
            :class="{
              'border-indigo-400 bg-indigo-50/30':
                editingLessonId === lesson.id,
            }"
          >
            <div
              class="flex items-center gap-4 flex-1 cursor-pointer"
              @click="openEditLesson(lesson)"
            >
              <div
                class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 font-bold flex items-center justify-center text-sm shrink-0 border border-indigo-100"
              >
                {{ lesson.order_index || index + 1 }}
              </div>
              <div class="flex-1">
                <p
                  class="font-extrabold text-slate-800 text-sm line-clamp-1 flex items-center gap-2"
                  :title="lesson.title"
                >
                  <span
                    class="text-[10px] px-2 py-0.5 rounded-md font-bold uppercase tracking-wider shadow-inner"
                    :class="{
                      'bg-blue-100 text-blue-600':
                        lesson.content_type === 'VIDEO',
                      'bg-emerald-100 text-emerald-600':
                        lesson.content_type === 'ARTICLE',
                      'bg-red-100 text-red-600': lesson.content_type === 'PDF',
                    }"
                  >
                    {{ lesson.content_type || "VIDEO" }}
                  </span>
                  {{ lesson.title }}
                </p>
                <div class="flex gap-4 mt-1">
                  <span
                    class="text-xs text-slate-400 group-hover:text-indigo-500 transition-colors"
                    >Nhấn để xem chi tiết / sửa</span
                  >
                </div>
              </div>
            </div>

            <div
              class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity"
            >
              <el-button
                type="primary"
                text
                circle
                size="small"
                @click="openEditLesson(lesson)"
                >✏️</el-button
              >
              <el-button type="danger" text circle size="small" @click.stop="handleDeleteLesson(lesson)">🗑️</el-button>
            </div>
          </div>
          <el-empty
            v-if="store.currentLessons.length === 0"
            description="Khóa học này chưa có bài giảng nào."
            :image-size="100"
          />
        </div>
      </div>
    </el-drawer>

    <el-drawer
      v-model="showQuizDrawer"
      :title="`🎯 Bài Thi: ${selectedCourse?.title}`"
      size="750px"
      class="!p-0 rounded-l-[calc(var(--radius)+10px)]"
    >
      <div class="h-full flex flex-col" v-loading="store.isLoading">
        <div
          class="grid grid-cols-2 gap-4 p-6 bg-slate-50 border-b border-slate-100 shrink-0"
        >
          <div>
            <label class="block text-sm font-black text-slate-700 mb-2"
              >Thời gian làm bài (Phút)</label
            >
            <el-input-number
              v-model="quizForm.time_limit_minutes"
              :min="0"
              class="w-full !rounded-xl"
              size="large"
            />
            <p class="text-xs text-slate-400 mt-1.5">
              Để 0 nếu không giới hạn thời gian.
            </p>
          </div>
          <div>
            <label class="block text-sm font-black text-slate-700 mb-2"
              >Điểm đậu tối thiểu (%)</label
            >
            <el-input-number
              v-model="quizForm.pass_score"
              :min="1"
              :max="100"
              class="w-full !rounded-xl"
              size="large"
            />
            <p class="text-xs text-slate-400 mt-1.5">
              Hệ thống sẽ tính: Đạt trên % này thì CTV được điểm đậu.
            </p>
          </div>
        </div>

        <div
          class="flex-1 overflow-y-auto pr-2 p-6 space-y-7 pb-24 custom-scrollbar"
        >
          <div
            v-for="(q, qIndex) in quizForm.questions"
            :key="qIndex"
            class="p-6 bg-white border border-slate-100 rounded-2xl relative shadow-md hover:border-indigo-100 transition-colors"
          >
            <div
              class="absolute -top-3 -left-3 w-10 h-10 bg-indigo-600 text-white font-black rounded-full flex items-center justify-center border-4 border-white shadow-xl text-lg"
            >
              {{ qIndex + 1 }}
            </div>

            <div class="absolute top-4 right-4 z-10">
              <el-button
                type="danger"
                text
                circle
                @click="removeQuestion(qIndex)"
                >🗑️</el-button
              >
            </div>

            <el-input
              v-model="q.content"
              type="textarea"
              :rows="3"
              placeholder="Ví dụ: Đâu là 4 bước chốt sale thần thánh?"
              class="mt-4 mb-6 !text-lg font-bold"
            />

            <div class="space-y-3 ml-6 border-l-2 border-slate-100 pl-6">
              <div
                v-for="(opt, oIndex) in q.options"
                :key="oIndex"
                class="flex items-center gap-3 group relative"
              >
                <el-radio
                  v-model="q.correctIndex"
                  :label="oIndex"
                  size="large"
                  class="!mr-0 z-10"
                  @change="markCorrectOption(qIndex, Number(oIndex))"
                >
                  <span class="sr-only">Đáp án đúng</span>
                </el-radio>

                <el-input
                  v-model="opt.content"
                  placeholder="Nội dung đáp án..."
                  class="flex-1"
                  :class="{ 'correct-option-input': opt.is_correct }"
                />

                <el-button
                  type="danger"
                  text
                  circle
                  size="small"
                  class="opacity-0 group-hover:opacity-100 transition-opacity"
                  @click="removeOption(qIndex, Number(oIndex))"
                  >✖</el-button
                >

                <span
                  v-if="opt.is_correct"
                  class="absolute -left-1 text-[9px] bg-green-500 text-white px-1.5 py-0.5 rounded font-bold uppercase z-20"
                  >Đúng</span
                >
              </div>

              <el-button
                type="primary"
                plain
                size="small"
                class="mt-3 !rounded-lg"
                @click="addOption(qIndex)"
              >
                ➕ Thêm đáp án
              </el-button>
            </div>
          </div>

          <el-button
            class="w-full !border-dashed !border-2 !border-indigo-200 !text-indigo-600 !bg-indigo-50 hover:!bg-indigo-100 !rounded-2xl !py-7 hover:!border-indigo-400"
            @click="addQuestion"
          >
            <span class="text-2xl mr-3">➕</span> Thêm Câu Hỏi Mới
          </el-button>
        </div>

        <div
          class="absolute bottom-0 left-0 w-full bg-white border-t border-slate-100 p-5 flex justify-end gap-3 z-10 shadow-[0_-5px_15px_rgba(0,0,0,0.02)]"
        >
          <el-button @click="showQuizDrawer = false" class="!rounded-xl h-12"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            @click="handleSaveQuiz"
            :loading="store.isSubmitting"
            class="!rounded-xl !h-12 !font-black !bg-indigo-600 !border-none hover-lift px-8 text-base"
          >
            💾 Lưu Cấu Hình Bài Thi
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox } from "element-plus";

// Import 2 component vừa tách
import CourseCard from "../components/CourseCard.vue";
import CourseFormModal from "../components/CourseFormModal.vue";

const store = useLmsAdminStore();

// --- UI States ---
const showCourseModal = ref(false);
const isEditMode = ref(false);
const showLessonDrawer = ref(false);
const showQuizDrawer = ref(false);
const selectedCourse = ref<any>(null);

// --- Edit Lesson States ---
const isEditLessonMode = ref(false);
const editingLessonId = ref<number | null>(null);

// --- Forms ---
const courseForm = reactive({
  id: 0,
  title: "",
  description: "",
  is_mandatory: false,
  thumbnail_url: "",
  status: "DRAFT",
});
const lessonForm = reactive({
  title: "",
  content_type: "VIDEO",
  video_url: "",
  content: "",
});
const quizForm = reactive({
  time_limit_minutes: 15,
  pass_score: 80,
  questions: [] as any[],
});

onMounted(() => {
  store.fetchCourses();
});

// ==========================================
// --- XỬ LÝ KHÓA HỌC (ĐÃ UPDATE COMPONENT) ---
// ==========================================
const openCreateCourseModal = () => {
  isEditMode.value = false;
  Object.assign(courseForm, {
    id: 0,
    title: "",
    description: "",
    is_mandatory: false,
    thumbnail_url: "",
    status: "DRAFT",
  });
  showCourseModal.value = true;
};

const openEditCourseModal = (course: any) => {
  isEditMode.value = true;
  Object.assign(courseForm, { ...course });
  showCourseModal.value = true;
};

const closeCourseModal = () => {
  showCourseModal.value = false;
};

const handleSaveCourse = async () => {
  if (isEditMode.value) {
    // 🛑 BƯỚC 1: HIỆN POPUP XÁC NHẬN KHI SỬA
    try {
      await ElMessageBox.confirm(
        "Bạn có chắc chắn muốn lưu những thay đổi của khóa học này không?",
        "Xác nhận cập nhật",
        {
          confirmButtonText: "Lưu thay đổi",
          cancelButtonText: "Hủy bỏ",
          type: "warning", // Hiện icon cảnh báo màu cam
        }
      );
      
      // 🟢 BƯỚC 2: NẾU BẤM ĐỒNG Ý -> GỌI API SỬA
      const success = await store.updateCourse(courseForm.id, { ...courseForm });
      if (success) {
        closeCourseModal();
      }
    } catch (error) {
      // ❌ NẾU BẤM HỦY -> KHÔNG LÀM GÌ CẢ
      ElMessage.info("Đã hủy thao tác cập nhật");
    }
  } else {
    // 🟢 NẾU LÀ TẠO MỚI -> LƯU LUÔN KHÔNG CẦN HỎI
    const success = await store.createCourse({ ...courseForm });
    if (success) {
      closeCourseModal();
    }
  }
};

// Hàm xử lý khi ấn nút "Xác nhận chạy khóa học"
const handlePublishCourse = async (courseId: number) => {
  try {
    await ElMessageBox.confirm(
      "Sau khi chạy khóa học, CTV sẽ bắt đầu nhìn thấy và học. Bạn chắc chắn chứ?",
      "Xác nhận công khai",
      { type: "warning" },
    );
    await store.publishCourse(courseId);
  } catch (e) {
    // Hủy bỏ
  }
};

// ==========================================
// --- XỬ LÝ BÀI GIẢNG (GIỮ NGUYÊN) ---
// ==========================================
const openLessonManager = async (course: any) => {
  selectedCourse.value = course;
  showLessonDrawer.value = true;
  cancelEditLesson();
  await store.fetchLessons(course.id);
};

const cancelEditLesson = () => {
  isEditLessonMode.value = false;
  editingLessonId.value = null;
  Object.assign(lessonForm, {
    title: "",
    content_type: "VIDEO",
    video_url: "",
    content: "",
  });
};

const openEditLesson = (lesson: any) => {
  isEditLessonMode.value = true;
  editingLessonId.value = lesson.id;
  Object.assign(lessonForm, {
    title: lesson.title,
    content_type: lesson.content_type || "VIDEO",
    video_url: lesson.video_url || "",
    content: lesson.content || "",
  });
};

// ==========================================
// HÀM XỬ LÝ XÓA BÀI GIẢNG
// ==========================================
const handleDeleteLesson = async (lesson: any) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn xóa bài giảng "${lesson.title}" không? Hành động này không thể hoàn tác!`,
      "Cảnh báo xóa",
      {
        confirmButtonText: "Xóa luôn",
        cancelButtonText: "Hủy bỏ",
        type: "error", // Icon đỏ cảnh báo nguy hiểm
      }
    );
    
    // Nếu bấm OK thì gọi API xóa
    await store.deleteLesson(lesson.id, selectedCourse.value.id);

    // Xóa xong thì dọn dẹp Form bên trái nếu đang lỡ bật Form sửa của chính bài đó
    if (editingLessonId.value === lesson.id) {
      cancelEditLesson();
    }
  } catch (error) {
    // Bấm Hủy bỏ thì không làm gì
  }
};

const handleSaveLesson = async () => {
  // 1. Kiểm tra Form cơ bản
  if (!lessonForm.title) {
    ElMessage.warning("Vui lòng nhập tiêu đề bài giảng!");
    return;
  }
  if ((lessonForm.content_type === "VIDEO" || lessonForm.content_type === "PDF") && !lessonForm.video_url) {
    ElMessage.warning("Vui lòng nhập đường dẫn Link!");
    return;
  }
  if (lessonForm.content_type === "ARTICLE" && !lessonForm.content) {
    ElMessage.warning("Vui lòng nhập nội dung bài đọc!");
    return;
  }

  // 2. Phân nhánh: Sửa hay Tạo mới
  if (isEditLessonMode.value && editingLessonId.value) {
    // 💡 MODE: CẬP NHẬT
    try {
      await ElMessageBox.confirm(
        "Bạn có chắc chắn muốn cập nhật nội dung bài giảng này?",
        "Xác nhận sửa",
        { confirmButtonText: "Cập nhật", cancelButtonText: "Hủy", type: "warning" }
      );
      
      // Gọi API Update (chờ kết quả)
      const success = await store.updateLesson(editingLessonId.value, {
        title: lessonForm.title,
        content_type: lessonForm.content_type,
        video_url: lessonForm.video_url,
        content: lessonForm.content,
      });

      // Thành công thì tải lại dữ liệu
      if (success) {
        ElMessage.success("Cập nhật bài giảng thành công!");
        await store.fetchLessons(selectedCourse.value.id);
        cancelEditLesson(); 
      }
    } catch (error) {
      if (error !== 'cancel') {
        // 🔥 IN LỖI RA CONSOLE ĐỂ BẮT BỆNH
        console.error("LỖI CHI TIẾT KHI UPDATE BÀI GIẢNG:", error); 
        ElMessage.error("Có lỗi xảy ra khi cập nhật!");
      }
    }

  } else {
    // 💡 MODE: TẠO MỚI
    const success = await store.createLesson({
      course_id: selectedCourse.value.id,
      title: lessonForm.title,
      content_type: lessonForm.content_type,
      video_url: lessonForm.video_url,
      content: lessonForm.content,
    });

    if (success) {
      ElMessage.success("Thêm bài giảng thành công!");
      await store.fetchLessons(selectedCourse.value.id);
      cancelEditLesson(); 
    }
  }
};

// ==========================================
// --- XỬ LÝ BÀI THI (GIỮ NGUYÊN) ---
// ==========================================
const openQuizManager = async (course: any) => {
  selectedCourse.value = course;
  showQuizDrawer.value = true;
  await store.fetchQuiz(course.id);

  if (store.currentQuiz) {
    Object.assign(quizForm, { ...store.currentQuiz });
    quizForm.questions = store.currentQuiz.questions.map((q: any) => {
      const correctIndex = q.options.findIndex((o: any) => o.is_correct);
      return { ...q, correctIndex: correctIndex !== -1 ? correctIndex : 0 };
    });
  } else {
    Object.assign(quizForm, {
      time_limit_minutes: 15,
      pass_score: 80,
      questions: [],
    });
    addQuestion();
  }
};

const addQuestion = () => {
  quizForm.questions.push({
    content: "",
    question_type: "SINGLE_CHOICE",
    correctIndex: 0,
    options: [
      { content: "", is_correct: true },
      { content: "", is_correct: false },
    ],
  });
};
const removeQuestion = (qIndex: number) => {
  quizForm.questions.splice(qIndex, 1);
};
const addOption = (qIndex: number) => {
  quizForm.questions[qIndex].options.push({ content: "", is_correct: false });
};
const removeOption = (qIndex: number, oIndex: number) => {
  quizForm.questions[qIndex].options.splice(oIndex, 1);
};
const markCorrectOption = (qIndex: number, oIndex: number) => {
  quizForm.questions[qIndex].options.forEach((opt: any, idx: number) => {
    opt.is_correct = idx === oIndex;
  });
};

const handleSaveQuiz = async () => {
  if (
    quizForm.questions.some(
      (q) => !q.content || q.options.some((o: any) => !o.content),
    )
  ) {
    ElMessage.warning("Vui lòng điền đầy đủ nội dung câu hỏi và đáp án!");
    return;
  }
  const success = await store.saveQuizConfig(selectedCourse.value.id, quizForm);
  if (success) {
    showQuizDrawer.value = false;
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 10px;
}
:deep(.custom-radio-group .el-radio-button__inner) {
  width: 100%;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
}
:deep(
  .custom-radio-group
    .el-radio-button__original-radio:checked
    + .el-radio-button__inner
) {
  background-color: #4f46e5;
  border-color: #4f46e5;
  box-shadow: none;
  color: #ffffff;
}
:deep(.correct-option-input .el-input__wrapper) {
  box-shadow: 0 0 0 1px #10b981 !important;
  background-color: #ecfdf5;
}
:deep(.el-form-item__label) {
  font-weight: bold;
  padding-bottom: 8px;
  color: #1e293b;
}
.correct-option-input :deep(.el-input__inner) {
  font-weight: bold;
  color: #065f46;
}
</style>
