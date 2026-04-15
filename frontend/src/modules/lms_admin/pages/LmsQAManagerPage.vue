<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    <div v-if="currentView === 'COURSES'" class="animate-fade-in">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-3xl font-black text-slate-800 tracking-tight">📚 Quản lý Hỏi đáp (Q&A)</h1>
          <p class="text-slate-500 mt-2">Chọn một khóa học bên dưới để xem và giải đáp thắc mắc của học viên.</p>
        </div>
        <el-button type="primary" :icon="RefreshRight" circle size="large" @click="fetchCourses" :loading="isLoading" />
      </div>

      <div v-loading="isLoading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="course in courses" 
          :key="course.courseId"
          @click="openCourseDetails(course)"
          class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm hover:shadow-lg hover:-translate-y-1 hover:border-indigo-300 transition-all cursor-pointer relative group"
        >
          <div v-if="course.pendingQuestions > 0" class="absolute -top-3 -right-3 bg-red-500 text-white text-xs font-black px-3 py-1.5 rounded-full shadow-md animate-bounce border-2 border-white z-10">
            {{ course.pendingQuestions }} câu mới
          </div>

          <div class="flex items-start gap-4">
            <div class="w-14 h-14 rounded-xl bg-indigo-50 flex items-center justify-center text-2xl shrink-0 group-hover:bg-indigo-600 group-hover:text-white transition-colors">
              🎓
            </div>
            <div>
              <h3 class="font-bold text-slate-800 text-lg line-clamp-2 mb-2 group-hover:text-indigo-700 transition-colors">{{ course.courseTitle }}</h3>
              <div class="flex items-center gap-4 text-sm font-medium">
                <span class="text-slate-500 bg-slate-100 px-2 py-1 rounded-md">Tổng: {{ course.totalQuestions }}</span>
                <span v-if="course.pendingQuestions === 0" class="text-emerald-600 bg-emerald-50 px-2 py-1 rounded-md">✓ Đã xử lý hết</span>
                <span v-else class="text-red-600 bg-red-50 px-2 py-1 rounded-md">⏳ Chờ duyệt</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!isLoading && courses.length === 0" class="col-span-full text-center py-16 bg-white rounded-2xl border border-dashed border-slate-300">
          <span class="text-5xl mb-4 block">☕</span>
          <p class="text-slate-500 font-bold text-lg">Tuyệt vời! Hiện chưa có khóa học nào có câu hỏi.</p>
        </div>
      </div>
    </div>

    <div v-else class="animate-fade-in flex flex-col h-[calc(100vh-100px)]">
      <div class="flex items-center justify-between mb-6 shrink-0">
        <div class="flex items-center gap-4">
          <el-button :icon="Back" circle size="large" class="!shadow-sm" @click="backToCourses" />
          <div>
            <h1 class="text-2xl font-black text-slate-800 line-clamp-1">{{ selectedCourse?.courseTitle }}</h1>
            <p class="text-sm text-slate-500 mt-1">Quản lý câu hỏi và xây dựng kho tri thức cho khóa học này.</p>
          </div>
        </div>
        <el-button type="primary" :icon="RefreshRight" plain @click="fetchQuestions" :loading="isLoading">Làm mới</el-button>
      </div>

      <el-card shadow="never" class="border-none rounded-2xl flex-1 flex flex-col overflow-hidden custom-card">
        <el-tabs v-model="activeTab" class="px-6 pt-2 shrink-0">
          <el-tab-pane name="PENDING">
            <template #label>
              <span class="font-bold text-base flex items-center gap-2">
                ⏳ Chờ giải đáp
                <el-badge v-if="pendingCount > 0" :value="pendingCount" type="danger" class="ml-1" />
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="PUBLIC">
            <template #label>
              <span class="font-bold text-base flex items-center gap-2 text-emerald-600">
                📚 Kho tri thức (Đã trả lời)
              </span>
            </template>
          </el-tab-pane>
        </el-tabs>

        <div class="flex-1 overflow-hidden p-6 pt-0 relative">
          <el-table 
            v-loading="isLoading" 
            :data="displayedQuestions" 
            height="100%"
            style="width: 100%"
            class="custom-table"
          >
            <el-table-column label="Học viên" width="220">
              <template #default="scope">
                <div class="flex items-center gap-3">
                  <el-avatar :size="36" :src="scope.row.userAvatar">
                    {{ scope.row.userFullName?.charAt(0) || 'U' }}
                  </el-avatar>
                  <div>
                    <div class="font-bold text-slate-800 text-sm">{{ scope.row.userFullName }}</div>
                    <div class="text-[11px] font-medium text-slate-400 mt-0.5">{{ formatDate(scope.row.createdAt) }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Bài giảng" width="250">
              <template #default="scope">
                <div class="bg-slate-50 p-2.5 rounded-lg border border-slate-200">
                  <div class="text-xs font-bold text-indigo-700 line-clamp-2 leading-snug">
                    <span class="mr-1">▶</span> {{ scope.row.lessonTitle }}
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="content" label="Nội dung câu hỏi" min-width="300">
              <template #default="scope">
                <p class="text-sm text-slate-700 whitespace-pre-wrap font-medium" :title="scope.row.content">
                  {{ scope.row.content }}
                </p>
              </template>
            </el-table-column>

            <el-table-column fixed="right" label="Thao tác" width="160" align="right">
              <template #default="scope">
                <div class="flex items-center justify-end gap-2">
                  <el-button 
                    v-if="activeTab === 'PENDING'"
                    type="primary" 
                    size="small" 
                    class="!font-bold !rounded-lg"
                    @click="openReplyDrawer(scope.row)"
                  >
                    💬 Trả lời
                  </el-button>
                  <el-button 
                    v-else
                    type="info" 
                    plain
                    size="small" 
                    class="!font-bold !rounded-lg"
                    @click="openReplyDrawer(scope.row)"
                  >
                    👁️ Xem lại
                  </el-button>

                  <el-button 
                    type="danger" 
                    plain
                    circle
                    size="small" 
                    title="Xóa âm thầm"
                    @click="handleDelete(scope.row)"
                  >
                    🗑️
                  </el-button>
                </div>
              </template>
            </el-table-column>
            
            <template #empty>
              <div class="py-12 flex flex-col items-center justify-center">
                <span class="text-4xl mb-3">🍃</span>
                <p class="text-slate-500 font-medium">Không có câu hỏi nào trong danh sách này.</p>
              </div>
            </template>
          </el-table>
        </div>
      </el-card>
    </div>

    <el-drawer
      v-model="drawerVisible"
      title="Giải đáp thắc mắc (Kho tri thức)"
      direction="rtl"
      size="450px"
      destroy-on-close
      class="custom-drawer"
    >
      <div v-if="selectedQuestion" class="flex flex-col h-full">
        <div class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-5 shrink-0">
          <p class="text-xs text-indigo-500 font-black uppercase tracking-wider mb-1">Đang xem bài giảng:</p>
          <p class="text-sm font-bold text-indigo-900 leading-snug">{{ selectedQuestion.lessonTitle }}</p>
        </div>

        <div class="flex gap-3 mb-6 shrink-0 relative">
          <div class="absolute left-4 top-10 bottom-0 w-px bg-slate-200"></div>
          <el-avatar :size="36" :src="selectedQuestion.userAvatar" class="relative z-10 border-2 border-white shadow-sm">
            {{ selectedQuestion.userFullName?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="flex-1 bg-white p-4 rounded-2xl rounded-tl-none border border-slate-200 shadow-sm">
            <div class="flex justify-between items-center mb-2">
              <span class="font-black text-slate-800 text-sm">{{ selectedQuestion.userFullName }}</span>
            </div>
            <p class="text-sm text-slate-700 whitespace-pre-wrap">{{ selectedQuestion.content }}</p>
          </div>
        </div>

        <div class="flex-1 flex flex-col mt-4 pt-4 border-t border-slate-100">
          <div v-if="selectedQuestion.answered" class="text-center text-sm text-emerald-600 bg-emerald-50 py-3 rounded-xl font-bold border border-emerald-100 mb-4">
            ✅ Câu hỏi này đã được giải đáp và chuyển vào Kho tri thức.
          </div>
          
          <div v-else class="flex-1 flex flex-col">
            <p class="text-sm font-black text-slate-800 mb-2 flex items-center gap-2">
              <span>👨‍🏫</span> Phản hồi của bạn:
            </p>
            <p class="text-[11px] text-slate-500 mb-3 font-medium">Lưu ý: Mọi câu hỏi đều được Public tự động. Phản hồi của bạn sẽ giúp đóng lại Topic (Chốt câu trả lời cuối).</p>
            <el-input
              v-model="replyText"
              type="textarea"
              :rows="6"
              placeholder="Nhập câu trả lời sắc bén của bạn tại đây..."
              class="mb-4 flex-1 custom-textarea"
            />
            <div class="flex justify-end gap-3 mt-auto pb-4">
              <el-button @click="drawerVisible = false" class="!rounded-xl !h-11 !px-6 !font-bold">Hủy</el-button>
              <el-button type="primary" @click="submitReply" :loading="isSubmitting" :disabled="!replyText.trim()" class="!rounded-xl !h-11 !px-8 !font-bold shadow-lg shadow-blue-500/30">
                Gửi câu trả lời
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { RefreshRight, Back } from '@element-plus/icons-vue';
import { qaAdminService, type AdminCourseQAResponse, type AdminCommentResponse } from '../services/qa-admin.service';

// --- TRẠNG THÁI MÀN HÌNH ---
const currentView = ref<'COURSES' | 'QUESTIONS'>('COURSES');
const isLoading = ref(false);

// --- DỮ LIỆU MÀN HÌNH 1 ---
const courses = ref<AdminCourseQAResponse[]>([]);

// --- DỮ LIỆU MÀN HÌNH 2 ---
const selectedCourse = ref<AdminCourseQAResponse | null>(null);
const courseQuestions = ref<AdminCommentResponse[]>([]);
const activeTab = ref<'PENDING' | 'PUBLIC'>('PENDING');

// --- DỮ LIỆU DRAWER ---
const drawerVisible = ref(false);
const selectedQuestion = ref<AdminCommentResponse | null>(null);
const replyText = ref('');
const isSubmitting = ref(false);

// --- CÁC HÀM TIỆN ÍCH ---
const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  return new Intl.DateTimeFormat('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
  }).format(new Date(dateStr));
};

// --- LOGIC MÀN HÌNH 1 ---
const fetchCourses = async () => {
  isLoading.value = true;
  try {
    const res: any = await qaAdminService.getCourseSummary();
    courses.value = res.code === 1000 ? res.result : [];
  } catch (error) {
    ElMessage.error("Không thể tải danh sách khóa học.");
  } finally {
    isLoading.value = false;
  }
};

const openCourseDetails = (course: AdminCourseQAResponse) => {
  selectedCourse.value = course;
  currentView.value = 'QUESTIONS';
  activeTab.value = course.pendingQuestions > 0 ? 'PENDING' : 'PUBLIC';
  fetchQuestions();
};

// --- LOGIC MÀN HÌNH 2 ---
const backToCourses = () => {
  currentView.value = 'COURSES';
  selectedCourse.value = null;
  fetchCourses(); 
};

const fetchQuestions = async () => {
  if (!selectedCourse.value) return;
  isLoading.value = true;
  try {
    const res: any = await qaAdminService.getQuestionsByCourse(selectedCourse.value.courseId);
    courseQuestions.value = res.code === 1000 ? res.result : [];
  } catch (error) {
    ElMessage.error("Lỗi khi lấy danh sách câu hỏi.");
  } finally {
    isLoading.value = false;
  }
};

// 🔥 ĐÃ SỬA: Sửa biến isAnswered thành answered
const displayedQuestions = computed(() => {
  return courseQuestions.value.filter((q: any) => 
    activeTab.value === 'PENDING' ? !q.answered : q.answered
  );
});

// 🔥 ĐÃ SỬA: Sửa biến isAnswered thành answered
const pendingCount = computed(() => {
  return courseQuestions.value.filter((q: any) => !q.answered).length;
});

// XÓA ÂM THẦM
const handleDelete = async (question: AdminCommentResponse) => {
  try {
    await ElMessageBox.confirm(
      'Xóa câu hỏi này? Hành động này sẽ diễn ra âm thầm và không thông báo cho học viên.',
      'Cảnh báo xóa',
      { confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy', type: 'error', center: true }
    );
    
    await qaAdminService.deleteQuestion(question.commentId);
    ElMessage.success("Đã xóa câu hỏi thành công.");
    await fetchQuestions(); 
    
  } catch (e) {
    // User cancelled
  }
};

// --- LOGIC DRAWER TRẢ LỜI ---
const openReplyDrawer = (question: AdminCommentResponse) => {
  selectedQuestion.value = question;
  replyText.value = '';
  drawerVisible.value = true;
};

const submitReply = async () => {
  if (!selectedQuestion.value || !replyText.value.trim()) return;
  isSubmitting.value = true;
  try {
    await qaAdminService.replyQuestion({
      lessonId: selectedQuestion.value.lessonId,
      content: replyText.value.trim(),
      parentId: selectedQuestion.value.commentId // Dùng commentId (câu hỏi gốc) làm parentId
    });

    ElMessage.success("Đã chốt câu trả lời thành công!");
    drawerVisible.value = false;
    
    await fetchQuestions(); 
    
  } catch (error) {
    ElMessage.error("Lỗi khi gửi câu trả lời.");
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  fetchCourses();
});
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out forwards;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.custom-card :deep(.el-card__body) {
  padding: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
}
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f1f5f9;
}
:deep(.el-tabs__item) {
  font-size: 15px;
  color: #64748b;
}
:deep(.el-tabs__item.is-active) {
  color: #0f172a;
}
:deep(.el-tabs__active-bar) {
  background-color: #4f46e5;
  height: 3px;
  border-radius: 3px 3px 0 0;
}
.custom-drawer :deep(.el-drawer__header) {
  margin-bottom: 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
  font-weight: 900;
  color: #0f172a;
}
.custom-textarea :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px;
  box-shadow: none !important;
  border: 1px solid #e2e8f0;
  background-color: #f8fafc;
  transition: all 0.3s;
}
.custom-textarea :deep(.el-textarea__inner:focus) {
  border-color: #6366f1;
  background-color: #fff;
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1) !important;
}
</style>