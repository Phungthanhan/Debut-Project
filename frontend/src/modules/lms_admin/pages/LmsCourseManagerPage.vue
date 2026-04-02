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
<div class="flex flex-col md:flex-row gap-4 mb-8 bg-white p-4 rounded-2xl border border-slate-100 shadow-sm">
      <el-input
        v-model="searchQuery"
        placeholder="🔍 Tìm kiếm theo tên khóa học..."
        class="md:flex-1 !rounded-xl"
        size="large"
        clearable
      />
      
      <el-select
        v-model="filterCategory"
        placeholder="📂 Tất cả danh mục"
        class="md:w-64 !rounded-xl"
        size="large"
        clearable
      >
        <el-option label="Tất cả danh mục" value="" />
        <el-option
          v-for="cat in categories"
          :key="cat.id"
          :label="cat.name"
          :value="cat.id"
        />
      </el-select>

      <el-select
        v-model="filterStatus"
        placeholder="🏷️ Tất cả trạng thái"
        class="md:w-56 !rounded-xl"
        size="large"
        clearable
      >
        <el-option label="Tất cả trạng thái" value="" />
        <el-option label="Bản Nháp (DRAFT)" value="DRAFT" />
        <el-option label="Đang chạy" value="PUBLISHED" /> 
        <el-option label="Đã Ẩn (HIDDEN)" value="HIDDEN" /> </el-select>
    </div>
    <div
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6"
      v-loading="store.isLoading"
    >
      <CourseCard
        v-for="course in filteredCourses" 
        :key="course.id"
        :course="course"
        @edit="openEditCourseModal"
        @manage-lessons="openLessonManager"
        @manage-quiz="openQuizManager"
        @publish="handlePublishCourse"
        @hide="handleHideCourse"
      />
    </div>

    <el-empty
      v-if="!store.isLoading && filteredCourses.length === 0"
      description="Không tìm thấy khóa học nào phù hợp với bộ lọc!"
    />

    <CourseFormModal
      v-model:visible="showCourseModal"
      :is-edit-mode="isEditMode"
      :form="courseForm"
      :submitting="store.isSubmitting"
      :categories="categories"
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
              v-if="lessonForm.content_type === 'VIDEO'"
              v-model="lessonForm.video_url"
              placeholder="Dán Link Video (Youtube) tại đây..."
              size="large"
            />

            <div
              v-if="lessonForm.content_type === 'PDF'"
              class="space-y-2 bg-slate-50 p-4 rounded-xl border border-slate-100"
            >
              <label class="block text-xs font-bold text-slate-500 uppercase"
                >Tải lên file PDF</label
              >
              <el-upload
                class="w-full"
                drag
                action="#"
                :auto-upload="false"
                accept=".pdf"
                @change="handlePdfUpload"
              >
                <div class="text-3xl mb-2 text-indigo-400">📄</div>
                <div class="el-upload__text text-sm">
                  Kéo thả file PDF vào đây hoặc <em>Bấm để chọn file</em>
                </div>
              </el-upload>
              <div class="text-center text-xs font-bold text-slate-400 my-2">
                HOẶC DÁN LINK VÀO BÊN DƯỚI
              </div>
              <el-input
                v-model="lessonForm.video_url"
                placeholder="Dán Link PDF trực tiếp..."
                size="large"
              />
            </div>

            <div v-if="lessonForm.content_type === 'ARTICLE'" class="space-y-3">
              <el-upload
                class="w-full"
                action="#"
                :auto-upload="false"
                accept=".docx"
                :show-file-list="false"
                @change="handleDocxUpload"
              >
                <el-button
                  type="primary"
                  plain
                  class="w-full !rounded-xl !border-dashed !h-12 !border-2"
                >
                  <span class="mr-2 text-lg">🪄</span> Tải file Word (.docx) để
                  tự động điền giáo trình
                </el-button>
              </el-upload>

              <el-input
                v-model="lessonForm.content"
                type="textarea"
                :rows="8"
                placeholder="Hoặc gõ/soạn thảo nội dung bài học tại đây (Hỗ trợ mã HTML)..."
                class="!rounded-xl"
              />
            </div>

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
            v-for="(lesson, index) in store.currentLessons as Lesson[]"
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
                    >{{ lesson.content_type || "VIDEO" }}</span
                  >
                  {{ lesson.title }}
                </p>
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
              <el-button
                type="danger"
                text
                circle
                size="small"
                @click.stop="handleDeleteLesson(lesson)"
                >🗑️</el-button
              >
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
          class="flex-1 overflow-y-auto pr-2 space-y-6 pb-24 custom-scrollbar"
        >
          <div class="bg-indigo-50/50 p-6 border-b border-indigo-100 shrink-0">
            <h3 class="font-bold text-indigo-800 mb-4 flex items-center gap-2">
              <span class="text-xl">⚙️</span> Cấu hình & Luật bốc đề ngẫu nhiên
            </h3>

            <div class="grid grid-cols-3 gap-4 mb-4">
              <div>
                <label
                  class="block text-xs font-bold text-slate-600 mb-1 uppercase"
                  >Thời gian (Phút)</label
                >
                <el-input-number
                  v-model="quizForm.time_limit_minutes"
                  :min="1"
                  class="w-full !rounded-xl"
                  size="large"
                />
              </div>
              <div>
                <label
                  class="block text-xs font-bold text-slate-600 mb-1 uppercase"
                  >Điểm đậu (%)</label
                >
                <el-input-number
                  v-model="quizForm.pass_score"
                  :min="1"
                  :max="100"
                  class="w-full !rounded-xl"
                  size="large"
                />
              </div>
              <div>
                <label
                  class="block text-xs font-bold text-slate-600 mb-1 uppercase text-indigo-600"
                  >Tổng số câu hỏi</label
                >
                <el-input-number
                  v-model="quizForm.total_questions"
                  :min="1"
                  class="w-full !rounded-xl"
                  size="large"
                />
              </div>
            </div>

            <div class="grid grid-cols-2 gap-4">
              <div>
                <label
                  class="block text-xs font-bold text-slate-600 mb-1 uppercase"
                  >Chủ đề bốc ngẫu nhiên</label
                >
                <el-select
                  v-model="quizForm.target_category_ids"
                  multiple
                  placeholder="Tất cả chủ đề..."
                  class="w-full !rounded-xl"
                  size="large"
                  collapse-tags
                >
                  <el-option
                    v-for="cat in categories"
                    :key="cat.id"
                    :label="cat.name"
                    :value="cat.id"
                  />
                </el-select>
              </div>
              <div>
                <label
                  class="block text-xs font-bold text-slate-600 mb-1 uppercase"
                  >Độ khó bốc ngẫu nhiên</label
                >
                <el-select
                  v-model="quizForm.target_levels"
                  multiple
                  placeholder="Mọi độ khó..."
                  class="w-full !rounded-xl"
                  size="large"
                  collapse-tags
                >
                  <el-option label="🟢 Dễ (EASY)" value="EASY" />
                  <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
                  <el-option label="🔴 Khó (HARD)" value="HARD" />
                </el-select>
              </div>
            </div>
          </div>

          <div class="px-6">
            <div class="flex justify-between items-end mb-6">
              <div>
                <h3 class="font-bold text-slate-800 flex items-center gap-2">
                  <span class="text-xl">📌</span> Câu hỏi Cố định (Bắt buộc có)
                </h3>
                <p class="text-sm text-slate-500 mt-1">
                  Đã ghim:
                  <strong class="text-indigo-600">{{
                    quizForm.questions.length
                  }}</strong>
                  câu / Còn thiếu:
                  <strong class="text-orange-500">{{
                    Math.max(
                      0,
                      quizForm.total_questions - quizForm.questions.length,
                    )
                  }}</strong>
                  câu (Sẽ bốc ngẫu nhiên từ kho)
                </p>
              </div>
            </div>

            <div class="space-y-7">
              <div
                v-for="(q, qIndex) in quizForm.questions"
                :key="qIndex"
                class="p-6 bg-white border border-slate-200 rounded-2xl relative shadow-sm hover:border-indigo-300 transition-colors"
              >
                <div
                  class="absolute -top-3 -left-3 w-10 h-10 bg-indigo-600 text-white font-black rounded-full flex items-center justify-center border-4 border-white shadow-md text-lg"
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

                <div class="mb-4 pr-8">
                  <el-radio-group
                    v-model="q.question_type"
                    class="w-full flex"
                    @change="handleTypeChange(qIndex)"
                  >
                    <el-radio-button
                      label="SINGLE_CHOICE"
                      class="flex-1 text-center"
                      >◉ 1 Đáp án đúng</el-radio-button
                    >
                    <el-radio-button
                      label="MULTIPLE_CHOICE"
                      class="flex-1 text-center"
                      >☑ Nhiều đáp án đúng</el-radio-button
                    >
                  </el-radio-group>
                </div>

                <el-input
                  v-model="q.content"
                  type="textarea"
                  :rows="3"
                  placeholder="Nhập nội dung câu hỏi cố định..."
                  class="mb-6 !text-lg font-bold"
                />

                <div class="space-y-3 ml-6 border-l-2 border-slate-100 pl-6">
                  <div
                    v-for="(opt, oIndex) in q.options"
                    :key="oIndex"
                    class="flex items-center gap-3 group relative"
                  >
                    <el-radio
                      v-if="q.question_type === 'SINGLE_CHOICE'"
                      v-model="q.correctIndex"
                      :label="oIndex"
                      size="large"
                      class="!mr-0 z-10"
                      @change="markCorrectOption(qIndex, Number(oIndex))"
                    >
                      <span class="sr-only">Đáp án đúng</span>
                    </el-radio>
                    <el-checkbox
                      v-else
                      v-model="opt.is_correct"
                      size="large"
                      class="z-10"
                    ></el-checkbox>

                    <el-input
                      v-model="opt.content"
                      placeholder="Nội dung đáp án..."
                      class="flex-1"
                      :class="{
                        'correct-option-input':
                          q.question_type === 'SINGLE_CHOICE'
                            ? oIndex === q.correctIndex
                            : opt.is_correct,
                      }"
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
                    >➕ Thêm đáp án</el-button
                  >
                </div>
              </div>

              <el-button
                class="w-full !border-dashed !border-2 !border-indigo-300 !text-indigo-600 !bg-indigo-50 hover:!bg-indigo-100 !rounded-2xl !py-7 hover:!border-indigo-400"
                @click="addQuestion"
              >
                <span class="text-2xl mr-3">➕</span> Ghim thêm Câu Hỏi cố định
              </el-button>
            </div>
          </div>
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
import { ref, reactive, onMounted, computed } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox, ElLoading } from "element-plus";
import * as mammoth from "mammoth";
import request from "@/shared/services/request";

import CourseCard from "../components/CourseCard.vue";
import CourseFormModal from "../components/CourseFormModal.vue";

const store = useLmsAdminStore();

// UI States
const searchQuery = ref("");
const filterCategory = ref<number | "">("");
const filterStatus = ref("");
const categories = ref<any[]>([]);
const showCourseModal = ref(false);
const isEditMode = ref(false);
const showLessonDrawer = ref(false);
const showQuizDrawer = ref(false);
const selectedCourse = ref<any>(null);

const isEditLessonMode = ref(false);
const editingLessonId = ref<number | null>(null);
  // Logic lọc và ghép tên danh mục
const filteredCourses = computed(() => {
  if (!store.courses) return [];
  
  return store.courses
    .filter((course: any) => {
      const catId = course.categoryId || course.category_id;
      const matchSearch = course.title.toLowerCase().includes(searchQuery.value.toLowerCase());
      
      // 🔥 ĐÃ SỬA: Đổi === thành == để bất chấp chuỗi hay số đều tìm được
      const matchCategory = filterCategory.value === "" || catId == filterCategory.value;
      
      const matchStatus = filterStatus.value === "" || course.status === filterStatus.value;

      return matchSearch && matchCategory && matchStatus;
    })
    .map((course: any) => {
      const catId = course.categoryId || course.category_id;
      
      // 🔥 ĐÃ SỬA: Đổi === thành ==
      const matchedCategory = categories.value.find((c) => c.id == catId);
      
      return {
        ...course,
        category_name: matchedCategory ? matchedCategory.name : 'Chưa phân loại'
      };
    });
});

// Forms
const courseForm = reactive({
  id: 0,
  title: "",
  description: "",
  is_mandatory: false,
  thumbnail_url: "",
  status: "DRAFT",
  category_id: null,
  completion_condition: 90,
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
  total_questions: 10,
  target_category_ids: [] as number[],
  target_levels: [] as string[],
  questions: [] as any[],
});

interface Lesson {
  id: number;
  title: string;
  video_url: string;
  order_index: number;
  content_type: string;
  content?: string;
}

const fetchCategories = async () => {
  try {
    const res: any = await request.get("/admin/lms/categories");
    if (res.code === 1000) categories.value = res.result;
  } catch (e) {}
};

onMounted(() => {
  store.fetchCourses();
  fetchCategories();
});

// --- Logic Course & Lesson ---
const openCreateCourseModal = () => {
  isEditMode.value = false;
  Object.assign(courseForm, {
    id: 0,
    title: "",
    description: "",
    is_mandatory: false,
    thumbnail_url: "",
    status: "DRAFT",
    category_id: null,
    completion_condition: 90,
  });
  showCourseModal.value = true;
};
const openEditCourseModal = (course: any) => {
  isEditMode.value = true;
  Object.assign(courseForm, { 
    ...course,
    category_id: course.categoryId || course.category_id || null,
    completion_condition: course.completionCondition || course.completion_condition || 90
  });
  showCourseModal.value = true;
};
const closeCourseModal = () => {
  showCourseModal.value = false;
};
const handleSaveCourse = async () => {
  // 1. Tạo payload riêng cho việc lưu Khóa học
  const coursePayload = {
    ...courseForm,
    categoryId: courseForm.category_id,
    completionCondition: courseForm.completion_condition,
  };

  if (isEditMode.value) {
    try {
      await ElMessageBox.confirm("Xác nhận cập nhật?", "Cảnh báo", {
        confirmButtonText: "Lưu",
        cancelButtonText: "Hủy",
        type: "warning",
      });
      // 2. Dùng coursePayload ở đây
      const success = await store.updateCourse(courseForm.id, coursePayload);
      if (success) closeCourseModal();
    } catch (e) {}
  } else {
    // 3. Và dùng coursePayload ở đây
    const success = await store.createCourse(coursePayload);
    if (success) closeCourseModal();
  }
};
const handlePublishCourse = async (courseId: number) => {
  try {
    await ElMessageBox.confirm("Chạy khóa học?", "Cảnh báo", {
      type: "warning",
    });
    await store.publishCourse(courseId);
  } catch (e) {}
};

const handleHideCourse = async (courseId: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc muốn ẩn khóa học này? Học viên sẽ không nhìn thấy khóa học này nữa.", 
      "Cảnh báo", 
      {
        confirmButtonText: "Ẩn ngay",
        cancelButtonText: "Hủy",
        type: "error",
      }
    );
    await store.hideCourse(courseId);
  } catch (e) {}
};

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
const handleDeleteLesson = async (lesson: any) => {
  try {
    await ElMessageBox.confirm("Xóa bài giảng?", "Cảnh báo", { type: "error" });
    await store.deleteLesson(lesson.id, selectedCourse.value.id);
    if (editingLessonId.value === lesson.id) cancelEditLesson();
  } catch (e) {}
};

const handleSaveLesson = async () => {
  if (!lessonForm.title) return ElMessage.warning("Nhập tiêu đề!");
  if (
    (lessonForm.content_type === "VIDEO" ||
      lessonForm.content_type === "PDF") &&
    !lessonForm.video_url
  )
    return ElMessage.warning("Nhập Link/Tải file!");
  if (lessonForm.content_type === "ARTICLE" && !lessonForm.content)
    return ElMessage.warning("Nhập nội dung!");

  if (isEditLessonMode.value && editingLessonId.value) {
    try {
      await ElMessageBox.confirm("Xác nhận sửa?", "Cảnh báo", {
        type: "warning",
      });
      const success = await store.updateLesson(editingLessonId.value, {
        ...lessonForm,
      });
      if (success) {
        ElMessage.success("Cập nhật thành công!");
        await store.fetchLessons(selectedCourse.value.id);
        cancelEditLesson();
      }
    } catch (e) {}
  } else {
    const success = await store.createLesson({
      course_id: selectedCourse.value.id,
      ...lessonForm,
    });
    if (success) {
      ElMessage.success("Thêm thành công!");
      await store.fetchLessons(selectedCourse.value.id);
      cancelEditLesson();
    }
  }
};

// =====================================
// 🔥 HÀM XỬ LÝ UPLOAD FILE WORD VÀ PDF ĐÃ FIX TRỌN VẸN
// =====================================
const handleDocxUpload = (uploadFile: any) => {
  const file = uploadFile.raw; // Bắt buộc phải móc .raw ra
  if (!file) return;

  const loading = ElLoading.service({
    text: "Đang trích xuất văn bản từ file Word...",
  });
  const reader = new FileReader();

  reader.onload = async (e: any) => {
    try {
      const arrayBuffer = e.target.result;
      const result = await mammoth.extractRawText({ arrayBuffer });
      lessonForm.content = result.value;
      ElMessage.success("Đã trích xuất giáo trình thành công!");
    } catch (error) {
      ElMessage.error("Lỗi khi đọc file Word!");
      console.error(error);
    } finally {
      loading.close();
    }
  };

  reader.readAsArrayBuffer(file);
};

// =====================================
// 🔥 HÀM UPLOAD PDF LÊN CLOUDINARY
// =====================================
const handlePdfUpload = async (uploadFile: any) => {
  const file = uploadFile.raw; 
  if (!file) return;

  const loading = ElLoading.service({ text: "Đang tải PDF lên máy chủ đám mây..." });
  try {
    const formData = new FormData();
    formData.append("file", file);
    formData.append("folder", "lms_course_documents");

    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    // 🌟 ĐÃ SỬA LẠI CHỖ NÀY: Lấy link từ res.message
    const uploadedUrl = res.message || res.result || res.data?.message;

    if (uploadedUrl && typeof uploadedUrl === "string" && uploadedUrl.startsWith('http')) {
      lessonForm.video_url = uploadedUrl;
      ElMessage.success("Tải lên PDF thành công!");
    } else {
      ElMessage.error("Không nhận được Link URL từ Server!");
    }
  } catch (error: any) {
    const errorMsg = error.response?.data?.message || "Đã xảy ra lỗi khi tải lên PDF!";
    ElMessage.error(errorMsg);
  } finally {
    loading.close();
  }
};

// ==========================================
// --- XỬ LÝ BÀI THI ---
// ==========================================
const openQuizManager = async (course: any) => {
  selectedCourse.value = course;
  showQuizDrawer.value = true;
  await store.fetchQuiz(course.id);

  if (store.currentQuiz) {
    quizForm.time_limit_minutes =
      store.currentQuiz.timeLimitMinutes ||
      store.currentQuiz.time_limit_minutes ||
      15;
    quizForm.pass_score =
      store.currentQuiz.passScore || store.currentQuiz.pass_score || 80;
    quizForm.total_questions =
      store.currentQuiz.totalQuestions ||
      store.currentQuiz.total_questions ||
      10;

    const targetCategories =
      store.currentQuiz.targetCategoryIds ||
      store.currentQuiz.target_category_ids;
    if (targetCategories) {
      quizForm.target_category_ids =
        typeof targetCategories === "string"
          ? targetCategories.split(",").map(Number)
          : targetCategories;
    } else {
      quizForm.target_category_ids = [];
    }

    const targetLevels =
      store.currentQuiz.targetLevels || store.currentQuiz.target_levels;
    if (targetLevels) {
      quizForm.target_levels =
        typeof targetLevels === "string"
          ? targetLevels.split(",")
          : targetLevels;
    } else {
      quizForm.target_levels = [];
    }

    if (store.currentQuiz.questions && store.currentQuiz.questions.length > 0) {
      quizForm.questions = store.currentQuiz.questions.map((q: any) => {
        const type = q.questionType || q.question_type || "SINGLE_CHOICE";
        const correctIndex = q.options.findIndex(
          (o: any) => o.isCorrect || o.is_correct,
        );
        return {
          ...q,
          question_type: type,
          correctIndex: correctIndex !== -1 ? correctIndex : 0,
          options: q.options.map((o: any) => ({
            ...o,
            is_correct: o.isCorrect || o.is_correct,
          })),
        };
      });
    } else {
      quizForm.questions = [];
    }
  } else {
    Object.assign(quizForm, {
      time_limit_minutes: 15,
      pass_score: 80,
      total_questions: 10,
      target_category_ids: [],
      target_levels: [],
      questions: [],
    });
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

const handleTypeChange = (qIndex: number) => {
  const q = quizForm.questions[qIndex];
  if (q.question_type === "SINGLE_CHOICE") {
    const firstCorrect = q.options.findIndex((o: any) => o.is_correct);
    q.correctIndex = firstCorrect !== -1 ? firstCorrect : 0;
    markCorrectOption(qIndex, q.correctIndex);
  }
};

const markCorrectOption = (qIndex: number, oIndex: number) => {
  if (quizForm.questions[qIndex].question_type === "SINGLE_CHOICE") {
    quizForm.questions[qIndex].options.forEach((opt: any, idx: number) => {
      opt.is_correct = idx === oIndex;
    });
  }
};

const handleSaveQuiz = async () => {
  if (quizForm.questions.length > quizForm.total_questions) {
    ElMessage.warning(
      `Lỗi: Bạn đã ghim ${quizForm.questions.length} câu, nhưng Tổng số chỉ là ${quizForm.total_questions}!`,
    );
    return;
  }
  if (
    quizForm.questions.some(
      (q) => !q.content || q.options.some((o: any) => !o.content),
    )
  ) {
    ElMessage.warning("Vui lòng điền đầy đủ nội dung câu hỏi ghim và đáp án!");
    return;
  }

  for (const q of quizForm.questions) {
    if (q.question_type === "MULTIPLE_CHOICE") {
      const correctCount = q.options.filter((o: any) => o.is_correct).length;
      if (correctCount === 0) {
        ElMessage.warning(
          'Các câu hỏi "Nhiều đáp án" ghim cố định phải có ít nhất 1 đáp án đúng!',
        );
        return;
      }
    }
  }

  const payload = {
    time_limit_minutes: quizForm.time_limit_minutes,
    timeLimitMinutes: quizForm.time_limit_minutes,
    pass_score: quizForm.pass_score,
    passScore: quizForm.pass_score,
    total_questions: quizForm.total_questions,
    totalQuestions: quizForm.total_questions,
    target_category_ids: quizForm.target_category_ids,
    targetCategoryIds: quizForm.target_category_ids,
    target_levels: quizForm.target_levels,
    targetLevels: quizForm.target_levels,
    questions: quizForm.questions.map((q: any) => ({
      content: q.content,
      question_type: q.question_type,
      questionType: q.question_type,
      options: q.options.map((o: any) => ({
        content: o.content,
        is_correct: o.is_correct,
        isCorrect: o.is_correct,
      })),
    })),
  };

  const success = await store.saveQuizConfig(selectedCourse.value.id, payload);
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
