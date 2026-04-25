<template>
  <div class="p-6 bg-[#f5f5f7] min-h-screen font-sans antialiased">
    <transition name="slide-fade" mode="out-in">
      
      <div v-if="currentView === 'COURSES'" key="courses" class="max-w-7xl mx-auto">
        <div class="flex flex-col md:flex-row md:items-end justify-between mb-10 gap-4">
          <div>
            <h1 class="text-[32px] font-bold text-[#1d1d1f] tracking-tight">Quản lý Hỏi đáp (Q&A)</h1>
            <p class="text-[#86868b] mt-1 text-base">Trung tâm hỗ trợ và giải đáp thắc mắc học viên.</p>
          </div>
          <button @click="fetchCourses" :class="['apple-btn-icon', isLoading ? 'opacity-50' : '']">
            <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0l3.181 3.183a8.25 8.25 0 0013.803-3.7M4.031 9.865a8.25 8.25 0 0113.803-3.7l3.181 3.182m0-4.991v4.99" />
            </svg>
          </button>
        </div>

        <div v-loading="isLoading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div 
            v-for="course in courses" :key="course.courseId" @click="openCourseDetails(course)"
            class="apple-card group"
          >
            <div v-if="course.pendingQuestions > 0" class="absolute -top-2 -right-2 bg-[#ff3b30] text-white text-[11px] font-bold px-2.5 py-1 rounded-full shadow-md z-10 border-2 border-white">
              {{ course.pendingQuestions }} MỚI
            </div>
            <div class="flex items-start gap-4">
              <div class="w-12 h-12 rounded-[14px] bg-blue-50 text-blue-500 flex items-center justify-center shrink-0 group-hover:bg-blue-500 group-hover:text-white transition-colors duration-300">
                <svg class="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M4.26 10.147a60.436 60.436 0 00-.491 6.347A48.627 48.627 0 0112 20.904a48.627 48.627 0 018.232-4.41 60.46 60.46 0 00-.491-6.347m-15.482 0a50.57 50.57 0 00-2.658-.813A59.905 59.905 0 0112 3.493a59.902 59.902 0 0110.399 5.84c-.896.248-1.783.52-2.658.814m-15.482 0A50.697 50.697 0 0112 13.489a50.702 50.702 0 017.74-3.342M6.75 15a.75.75 0 100-1.5.75.75 0 000 1.5zm0 0v-3.675A55.378 55.378 0 0112 8.443m-7.007 11.55A5.981 5.981 0 006.75 15.75v-1.5" />
                </svg>
              </div>
              <div class="flex-1 min-w-0">
                <h3 class="font-semibold text-[#1d1d1f] text-[17px] leading-tight line-clamp-2 mb-2">{{ course.courseTitle }}</h3>
                <div class="flex items-center gap-2 text-[13px] font-medium">
                  <span class="text-[#86868b]">Tổng: {{ course.totalQuestions }}</span>
                  <span class="text-[#d2d2d7]">•</span>
                  <span v-if="course.pendingQuestions === 0" class="text-[#34c759]">Đã xử lý</span>
                  <span v-else class="text-[#ff3b30]">Chờ duyệt</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="!isLoading && courses.length === 0" class="col-span-full flex flex-col items-center justify-center py-20 bg-white rounded-[20px] border border-[#e5e5ea]">
            <svg class="w-16 h-16 text-[#d2d2d7] mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            <p class="text-[#86868b] font-medium text-[15px]">Chưa có khóa học nào phát sinh câu hỏi.</p>
          </div>
        </div>
      </div>

      <div v-else key="questions" class="max-w-[1400px] mx-auto flex flex-col h-[calc(100vh-60px)]">
        <div class="flex items-center justify-between mb-6 shrink-0">
          <div class="flex items-center gap-4">
            <button @click="backToCourses" class="apple-btn-icon">
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 19.5L8.25 12l7.5-7.5" />
              </svg>
            </button>
            <div>
              <h1 class="text-[24px] font-bold text-[#1d1d1f] tracking-tight line-clamp-1">{{ selectedCourse?.courseTitle }}</h1>
            </div>
          </div>
          <button @click="fetchQuestions" :class="['apple-btn-outline text-sm', isLoading ? 'opacity-50' : '']">
            Làm mới
          </button>
        </div>

        <div class="bg-white rounded-[20px] shadow-sm border border-[#e5e5ea] flex-1 flex flex-col overflow-hidden">
          <el-tabs v-model="activeTab" class="apple-tabs px-6 pt-4 shrink-0">
            <el-tab-pane name="PENDING">
              <template #label>
                <span class="text-[15px] font-medium tracking-wide flex items-center gap-2">
                  Cần giải đáp
                  <span v-if="pendingCount > 0" class="bg-[#ff3b30] text-white text-[10px] font-bold px-1.5 py-0.5 rounded-full">{{ pendingCount }}</span>
                </span>
              </template>
            </el-tab-pane>
            <el-tab-pane name="PUBLIC">
              <template #label>
                <span class="text-[15px] font-medium tracking-wide text-[#86868b]">Kho tri thức</span>
              </template>
            </el-tab-pane>
          </el-tabs>

          <div class="flex-1 overflow-hidden relative">
            <el-table v-loading="isLoading" :data="displayedQuestions" height="100%" class="apple-table">
              <el-table-column label="Học viên" width="220">
                <template #default="scope">
                  <div class="flex items-center gap-3">
                    <el-avatar :size="36" :src="scope.row.userAvatar" class="border border-[#e5e5ea]">{{ scope.row.userFullName?.charAt(0) || 'U' }}</el-avatar>
                    <div>
                      <div class="font-semibold text-[#1d1d1f] text-[14px]">{{ scope.row.userFullName }}</div>
                      <div class="text-[12px] text-[#86868b] mt-0.5">{{ formatDate(scope.row.createdAt) }}</div>
                    </div>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Bài giảng" width="250">
                <template #default="scope">
                  <div class="text-[13px] font-medium text-[#0066cc] line-clamp-2">
                    {{ scope.row.lessonTitle }}
                  </div>
                </template>
              </el-table-column>

              <el-table-column prop="content" label="Nội dung" min-width="300">
                <template #default="scope">
                  <p class="text-[14px] text-[#1d1d1f] line-clamp-2" :title="scope.row.content">{{ scope.row.content }}</p>
                </template>
              </el-table-column>

              <el-table-column fixed="right" label="" width="160" align="right">
                <template #default="scope">
                  <div class="flex items-center justify-end gap-2 pr-4">
                    <template v-if="scope.row.lockedByUserId && scope.row.lockedByUserId !== currentAdminId">
                      <button disabled class="flex items-center gap-1.5 px-3 py-1.5 bg-[#f5f5f7] text-[#86868b] rounded-lg text-[13px] font-medium cursor-not-allowed">
                        <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" /></svg>
                        Đang xử lý
                      </button>
                    </template>
                    
                    <template v-else>
                      <button @click="openReplyDrawer(scope.row)" :class="activeTab === 'PENDING' ? 'apple-btn-primary' : 'apple-btn-outline'">
                        {{ activeTab === 'PENDING' ? 'Trả lời' : 'Xem lại' }}
                      </button>
                    </template>

                    <button @click="handleDeleteRoot(scope.row)" class="p-2 text-[#86868b] hover:text-[#ff3b30] hover:bg-[#ffe5e5] rounded-full transition-colors">
                      <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" /></svg>
                    </button>
                  </div>
                </template>
              </el-table-column>
              
              <template #empty>
                <div class="py-16 flex flex-col items-center justify-center">
                  <svg class="w-12 h-12 text-[#d2d2d7] mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>
                  <p class="text-[#86868b] text-[14px]">Danh sách trống.</p>
                </div>
              </template>
            </el-table>
          </div>
        </div>
      </div>
    </transition>

    <el-drawer
      v-model="drawerVisible"
      title="Giải đáp thắc mắc"
      direction="rtl"
      size="480px"
      :before-close="handleCloseDrawer"
      class="apple-drawer"
    >
      <div v-if="selectedQuestion" class="flex flex-col h-full" v-loading="isLoadingThread">
        <div class="px-5 py-3 bg-[#f5f5f7] border-b border-[#e5e5ea] shrink-0">
          <p class="text-[11px] font-semibold text-[#86868b] uppercase tracking-wide mb-0.5">BÀI GIẢNG</p>
          <p class="text-[14px] font-semibold text-[#1d1d1f] line-clamp-1">{{ selectedQuestion.lessonTitle }}</p>
        </div>

        <div class="flex-1 overflow-y-auto p-5 space-y-6 bg-white apple-scrollbar">
          
          <div v-if="currentThread" class="flex flex-col items-start w-full max-w-[85%] min-w-0">
            <span class="text-[12px] font-medium text-[#86868b] mb-1.5 ml-1">{{ currentThread.userFullName }}</span>
            <div class="bg-[#f2f2f7] text-[#1d1d1f] px-4 py-2.5 rounded-[20px] rounded-tl-sm text-[15px] leading-relaxed whitespace-pre-wrap break-words w-full" style="word-break: break-word; overflow-wrap: anywhere;">
              
              <template v-if="!isExpanded('q-' + currentThread.id) && currentThread.content.length > TEXT_THRESHOLD">
                {{ currentThread.content.slice(0, TEXT_THRESHOLD) }}...
              </template>
              <template v-else>
                {{ currentThread.content }}
              </template>
              
              <button 
                v-if="currentThread.content.length > TEXT_THRESHOLD" 
                @click="toggleExpand('q-' + currentThread.id)" 
                class="text-[#007aff] font-semibold ml-1 hover:underline outline-none text-[13px]"
              >
                {{ isExpanded('q-' + currentThread.id) ? 'Thu gọn' : 'Xem thêm' }}
              </button>
            </div>
            <span class="text-[10px] text-[#86868b] mt-1 ml-1">{{ formatDate(currentThread.createdAt) }}</span>
          </div>

          <div v-if="currentThread && currentThread.replies" class="space-y-4 flex flex-col items-end w-full min-w-0">
            <div v-for="reply in currentThread.replies" :key="reply.id" class="flex flex-col items-end w-full max-w-[85%] group relative min-w-0">
              <span class="text-[12px] font-medium text-[#86868b] mb-1.5 mr-1">Bạn</span>
              
              <div v-if="editingReplyId !== reply.id" class="relative w-full flex justify-end min-w-0">
                <div class="bg-[#007aff] text-white px-4 py-2.5 rounded-[20px] rounded-tr-sm text-[15px] leading-relaxed whitespace-pre-wrap text-left shadow-sm break-words w-full" style="word-break: break-word; overflow-wrap: anywhere;">
                  
                  <template v-if="!isExpanded('r-' + reply.id) && reply.content.length > TEXT_THRESHOLD">
                    {{ reply.content.slice(0, TEXT_THRESHOLD) }}...
                  </template>
                  <template v-else>
                    {{ reply.content }}
                  </template>
                  
                  <button 
                    v-if="reply.content.length > TEXT_THRESHOLD" 
                    @click="toggleExpand('r-' + reply.id)" 
                    class="text-white underline font-semibold ml-1 hover:text-white/80 outline-none text-[13px]"
                  >
                    {{ isExpanded('r-' + reply.id) ? 'Thu gọn' : 'Xem thêm' }}
                  </button>
                </div>

                <div class="absolute top-1/2 -translate-y-1/2 -left-16 opacity-0 group-hover:opacity-100 transition-opacity flex gap-1">
                  <button @click="startEditReply(reply)" class="p-1.5 text-[#86868b] hover:text-[#007aff] bg-white shadow-sm border border-[#e5e5ea] rounded-full" title="Sửa"><svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.897 1.13l-2.685.8.8-2.685a4.5 4.5 0 011.13-1.897L16.863 4.487zm0 0L19.5 7.125" /></svg></button>
                  <button @click="deleteReply(reply.id)" class="p-1.5 text-[#86868b] hover:text-[#ff3b30] bg-white shadow-sm border border-[#e5e5ea] rounded-full" title="Xóa"><svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg></button>
                </div>
              </div>
              
              <div v-else class="w-full min-w-[250px] bg-white p-3 rounded-[16px] border-2 border-[#007aff] shadow-sm">
                <el-input v-model="editReplyText" type="textarea" :autosize="{ minRows: 2, maxRows: 6 }" class="apple-textarea mb-3" />
                <div class="flex justify-end gap-2">
                  <button @click="editingReplyId = null" class="text-[13px] font-semibold text-[#86868b] px-3 py-1.5">Hủy</button>
                  <button @click="saveEditReply" :disabled="isSavingEdit" class="text-[13px] font-semibold text-white bg-[#007aff] px-3 py-1.5 rounded-lg">Lưu</button>
                </div>
              </div>

              <span v-if="editingReplyId !== reply.id" class="text-[10px] text-[#86868b] mt-1 mr-1">{{ formatDate(reply.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="p-4 bg-white border-t border-[#e5e5ea] shrink-0">
          <div class="relative flex items-end gap-2 bg-[#f5f5f7] border border-[#e5e5ea] rounded-[20px] p-1.5 transition-colors focus-within:border-[#007aff] focus-within:bg-white focus-within:shadow-[0_0_0_3px_rgba(0,122,255,0.1)]">
            <el-input v-model="replyText" type="textarea" :autosize="{ minRows: 1, maxRows: 5 }" placeholder="iMessage..." class="apple-chat-input flex-1" />
            <button @click="submitReply" :disabled="!replyText.trim() || isSubmitting" class="w-8 h-8 rounded-full flex items-center justify-center shrink-0 mb-0.5 transition-all" :class="replyText.trim() ? 'bg-[#007aff] text-white shadow-sm' : 'bg-[#e5e5ea] text-[#86868b]'">
              <svg class="w-4 h-4 ml-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12h15m0 0l-6.75-6.75M19.5 12l-6.75 6.75" /></svg>
            </button>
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
import { qaAdminService, type AdminCourseQAResponse, type AdminCommentResponse, type ThreadResponse, type ThreadReply } from '../services/qa-admin.service';

const currentAdminId = Number(localStorage.getItem('userId')) || 0;
const currentView = ref<'COURSES' | 'QUESTIONS'>('COURSES');
const isLoading = ref(false);
const courses = ref<AdminCourseQAResponse[]>([]);
const selectedCourse = ref<AdminCourseQAResponse | null>(null);
const courseQuestions = ref<AdminCommentResponse[]>([]);
const activeTab = ref<'PENDING' | 'PUBLIC'>('PENDING');

const drawerVisible = ref(false);
const isLoadingThread = ref(false);
const selectedQuestion = ref<AdminCommentResponse | null>(null);
const currentThread = ref<ThreadResponse | null>(null);
const replyText = ref('');
const isSubmitting = ref(false);

const editingReplyId = ref<number | null>(null);
const editReplyText = ref('');
const isSavingEdit = ref(false);

// 🌟 Logic Xem thêm / Thu gọn
const TEXT_THRESHOLD = 400; // Ngưỡng cắt chữ (khoảng 8-10 dòng)
const expandedIds = ref<Set<string>>(new Set());

const toggleExpand = (id: string) => {
  if (expandedIds.value.has(id)) {
    expandedIds.value.delete(id);
  } else {
    expandedIds.value.add(id);
  }
};

const isExpanded = (id: string) => {
  return expandedIds.value.has(id);
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  return new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' }).format(new Date(dateStr));
};

const fetchCourses = async () => {
  isLoading.value = true;
  try {
    const res: any = await qaAdminService.getCourseSummary();
    courses.value = res.code === 1000 ? res.result : [];
  } catch (error) { ElMessage.error("Không thể tải danh sách khóa học."); } finally { isLoading.value = false; }
};

const openCourseDetails = (course: AdminCourseQAResponse) => {
  selectedCourse.value = course;
  currentView.value = 'QUESTIONS';
  activeTab.value = course.pendingQuestions > 0 ? 'PENDING' : 'PUBLIC';
  fetchQuestions();
};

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
  } catch (error) { ElMessage.error("Lỗi khi tải câu hỏi."); } finally { isLoading.value = false; }
};

const displayedQuestions = computed(() => courseQuestions.value.filter((q: any) => activeTab.value === 'PENDING' ? !q.answered : q.answered));
const pendingCount = computed(() => courseQuestions.value.filter((q: any) => !q.answered).length);

const handleDeleteRoot = async (question: AdminCommentResponse) => {
  try {
    await ElMessageBox.confirm('Xóa hoàn toàn câu hỏi và mọi câu trả lời?', 'Xác nhận xóa', { confirmButtonText: 'Xóa', cancelButtonText: 'Hủy', type: 'error' });
    await qaAdminService.deleteQuestion(question.commentId);
    fetchQuestions(); fetchCourses();
  } catch (e) {}
};

const openReplyDrawer = async (question: AdminCommentResponse) => {
  selectedQuestion.value = question;
  replyText.value = '';
  editingReplyId.value = null;
  expandedIds.value.clear(); // Reset trạng thái expand
  
  try {
    await qaAdminService.lockTicket(question.commentId);
    drawerVisible.value = true;
    await loadThreadData();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Ticket đang bị Admin khác khóa!");
    fetchQuestions();
  }
};

const loadThreadData = async () => {
  if (!selectedQuestion.value) return;
  isLoadingThread.value = true;
  try {
    const res: any = await qaAdminService.getCommentThread(selectedQuestion.value.commentId);
    currentThread.value = res.code === 1000 ? res.result[0] : null;
  } catch (e) { ElMessage.error("Không tải được lịch sử."); } finally { isLoadingThread.value = false; }
};

const submitReply = async () => {
  if (!selectedQuestion.value || !replyText.value.trim()) return;
  isSubmitting.value = true;
  try {
    await qaAdminService.replyQuestion({ lessonId: selectedQuestion.value.lessonId, content: replyText.value.trim(), parentId: selectedQuestion.value.commentId });
    replyText.value = '';
    await loadThreadData(); fetchQuestions(); fetchCourses();
  } catch (error) { ElMessage.error("Lỗi gửi."); } finally { isSubmitting.value = false; }
};

const startEditReply = (reply: ThreadReply) => { editingReplyId.value = reply.id; editReplyText.value = reply.content; };
const saveEditReply = async () => {
  if (!editingReplyId.value || !editReplyText.value.trim()) return;
  isSavingEdit.value = true;
  try {
    await qaAdminService.updateComment(editingReplyId.value, editReplyText.value.trim());
    editingReplyId.value = null;
    await loadThreadData();
  } catch (e) {} finally { isSavingEdit.value = false; }
};

const deleteReply = async (replyId: number) => {
  try {
    await ElMessageBox.confirm('Xóa câu trả lời này?', '', { confirmButtonText: 'Xóa', type: 'warning' });
    await qaAdminService.deleteQuestion(replyId);
    await loadThreadData(); fetchQuestions(); fetchCourses();
    if (currentThread.value?.replies && currentThread.value.replies.length === 0) drawerVisible.value = false;
  } catch (e) {}
};

const handleCloseDrawer = async (done: () => void) => {
  if (selectedQuestion.value) {
    try { await qaAdminService.unlockTicket(selectedQuestion.value.commentId); } catch (e) {}
  }
  selectedQuestion.value = null; currentThread.value = null;
  fetchQuestions(); done();
};

onMounted(() => { fetchCourses(); });
</script>

<style scoped>
.slide-fade-enter-active { transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); }
.slide-fade-leave-active { transition: all 0.2s cubic-bezier(0.25, 0.8, 0.25, 1); }
.slide-fade-enter-from { opacity: 0; transform: translateX(10px); }
.slide-fade-leave-to { opacity: 0; transform: translateX(-10px); }

.apple-card {
  @apply bg-white rounded-[20px] p-5 shadow-[0_2px_10px_rgba(0,0,0,0.04)] border border-[#e5e5ea] cursor-pointer relative transition-all duration-300;
}
.apple-card:hover {
  @apply shadow-[0_8px_20px_rgba(0,0,0,0.08)] -translate-y-[2px] border-[#007aff];
}

.apple-btn-icon {
  @apply w-10 h-10 rounded-full bg-white border border-[#e5e5ea] shadow-sm flex items-center justify-center text-[#1d1d1f] hover:bg-[#f5f5f7] transition-colors;
}
.apple-btn-primary {
  @apply px-4 py-1.5 bg-[#007aff] text-white text-[13px] font-semibold rounded-lg shadow-sm hover:bg-[#006bd6] transition-colors;
}
.apple-btn-outline {
  @apply px-4 py-1.5 bg-white text-[#1d1d1f] border border-[#e5e5ea] text-[13px] font-semibold rounded-lg shadow-sm hover:bg-[#f5f5f7] transition-colors;
}

.apple-tabs :deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: #e5e5ea; }
.apple-tabs :deep(.el-tabs__item) { color: #86868b; padding: 0 16px; }
.apple-tabs :deep(.el-tabs__item.is-active) { color: #1d1d1f; }
.apple-tabs :deep(.el-tabs__active-bar) { background-color: #1d1d1f; height: 2px; border-radius: 2px; }

.apple-table :deep(.el-table__header th) { background: #f5f5f7; color: #86868b; font-weight: 600; text-transform: uppercase; font-size: 11px; letter-spacing: 0.5px; border-bottom: 1px solid #e5e5ea; }
.apple-table :deep(.el-table__row) { transition: background-color 0.2s; }
.apple-table :deep(.el-table__row:hover > td) { background-color: #f9f9fb !important; }

.apple-drawer :deep(.el-drawer) { border-radius: 20px 0 0 20px; box-shadow: -10px 0 30px rgba(0,0,0,0.1); }
.apple-drawer :deep(.el-drawer__header) { margin-bottom: 0; padding: 16px 20px; border-bottom: 1px solid #e5e5ea; color: #1d1d1f; font-size: 17px; }
.apple-drawer :deep(.el-drawer__body) { padding: 0; display: flex; flex-direction: column; }

.apple-chat-input :deep(.el-textarea__inner) { background: transparent; border: none; box-shadow: none !important; padding: 6px 12px; font-size: 15px; line-height: 1.4; resize: none; color: #1d1d1f; }
.apple-chat-input :deep(.el-textarea__inner::placeholder) { color: #86868b; }
.apple-textarea :deep(.el-textarea__inner) { border-radius: 12px; border: 1px solid #e5e5ea; padding: 10px; font-size: 14px; transition: border 0.2s; }
.apple-textarea :deep(.el-textarea__inner:focus) { border-color: #007aff; }

.apple-scrollbar::-webkit-scrollbar { width: 6px; }
.apple-scrollbar::-webkit-scrollbar-track { background: transparent; }
.apple-scrollbar::-webkit-scrollbar-thumb { border-radius: 10px; background: #d2d2d7; }
</style>