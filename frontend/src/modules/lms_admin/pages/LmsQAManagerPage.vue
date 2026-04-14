<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Quản lý Hỏi đáp (Q&A)</h1>
        <p class="text-sm text-slate-500 mt-1">Theo dõi và giải đáp thắc mắc của học viên trên toàn hệ thống.</p>
      </div>
      <el-button type="primary" :icon="RefreshRight" circle @click="fetchQuestions" :loading="isLoading" />
    </div>

    <el-card shadow="never" class="border-none rounded-xl">
      <el-table 
        v-loading="isLoading" 
        :data="filteredQuestions" 
        style="width: 100%"
        :default-sort="{ prop: 'createdAt', order: 'descending' }"
      >
        <el-table-column label="Học viên" width="220">
          <template #default="scope">
            <div class="flex items-center gap-3">
              <el-avatar :size="36" :src="scope.row.userAvatar">
                {{ scope.row.userFullName?.charAt(0) || 'U' }}
              </el-avatar>
              <div>
                <div class="font-bold text-slate-800 text-sm">{{ scope.row.userFullName }}</div>
                <div class="text-xs text-slate-400">{{ formatDate(scope.row.createdAt) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Vị trí bài học" min-width="250">
          <template #default="scope">
            <div class="bg-slate-50 p-2 rounded-lg border border-slate-100">
              <div class="text-xs font-bold text-blue-600 mb-1 flex items-center gap-1">
                <el-icon><Reading /></el-icon> {{ scope.row.courseTitle }}
              </div>
              <div class="text-sm text-slate-600 flex items-center gap-1 mt-1">
                <el-icon class="text-slate-400"><ArrowRight /></el-icon> {{ scope.row.lessonTitle }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="content" label="Nội dung câu hỏi" min-width="280">
          <template #default="scope">
            <p class="text-sm text-slate-700 line-clamp-2" :title="scope.row.content">
              {{ scope.row.content }}
            </p>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="130" align="center"
          :filters="[{ text: 'Đã trả lời', value: true }, { text: 'Chưa xử lý', value: false }]"
          :filter-method="filterStatus"
        >
          <template #default="scope">
            <el-tag :type="scope.row.isAnswered ? 'success' : 'warning'" effect="light" class="!font-bold">
              {{ scope.row.isAnswered ? 'Đã trả lời' : 'Chưa xử lý' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column fixed="right" label="Thao tác" width="120" align="center">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              plain 
              @click="openReplyDrawer(scope.row)"
            >
              {{ scope.row.isAnswered ? 'Xem lại' : 'Trả lời' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-drawer
      v-model="drawerVisible"
      title="Giải đáp thắc mắc"
      direction="rtl"
      size="400px"
      destroy-on-close
    >
      <div v-if="selectedQuestion" class="flex flex-col h-full">
        <div class="bg-blue-50 p-4 rounded-xl border border-blue-100 mb-5 shrink-0">
          <p class="text-xs text-blue-600 font-bold uppercase tracking-wider mb-1">Đang xem bài giảng:</p>
          <p class="text-sm font-semibold text-slate-800">{{ selectedQuestion.courseTitle }}</p>
          <p class="text-sm text-slate-600 flex items-center gap-1 mt-1">
            <el-icon><VideoPlay /></el-icon> {{ selectedQuestion.lessonTitle }}
          </p>
        </div>

        <div class="flex gap-3 mb-6 shrink-0">
          <el-avatar :size="36" :src="selectedQuestion.userAvatar">
            {{ selectedQuestion.userFullName?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="flex-1 bg-slate-100 p-3 rounded-2xl rounded-tl-none">
            <div class="flex justify-between items-center mb-1">
              <span class="font-bold text-slate-800 text-sm">{{ selectedQuestion.userFullName }}</span>
            </div>
            <p class="text-sm text-slate-700 whitespace-pre-wrap">{{ selectedQuestion.content }}</p>
          </div>
        </div>

        <div class="flex-1">
           <div v-if="selectedQuestion.isAnswered" class="text-center text-sm text-emerald-600 bg-emerald-50 py-2 rounded-lg font-medium border border-emerald-100">
             ✅ Câu hỏi này đã được giải đáp.
           </div>
        </div>

        <div class="mt-4 pt-4 border-t border-slate-100 shrink-0">
          <p class="text-sm font-bold text-slate-800 mb-2">Phản hồi của bạn:</p>
          <el-input
            v-model="replyText"
            type="textarea"
            :rows="4"
            placeholder="Nhập câu trả lời tại đây..."
            class="mb-3"
          />
          <div class="flex justify-end gap-2">
            <el-button @click="drawerVisible = false">Hủy</el-button>
            <el-button type="primary" @click="submitReply" :loading="isSubmitting" :disabled="!replyText.trim()">
              Gửi trả lời
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { RefreshRight, Reading, ArrowRight, VideoPlay } from '@element-plus/icons-vue';
// Import đúng file service vừa tạo ở Bước 1
import { qaAdminService, type AdminCommentResponse } from '../services/qa-admin.service';

const questions = ref<AdminCommentResponse[]>([]);
const filteredQuestions = ref<AdminCommentResponse[]>([]);
const isLoading = ref(false);

const drawerVisible = ref(false);
const selectedQuestion = ref<AdminCommentResponse | null>(null);
const replyText = ref('');
const isSubmitting = ref(false);

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  return new Intl.DateTimeFormat('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
  }).format(new Date(dateStr));
};

const filterStatus = (value: boolean, row: AdminCommentResponse) => {
  return row.isAnswered === value;
};

const fetchQuestions = async () => {
  isLoading.value = true;
  try {
    const res: any = await qaAdminService.getAllQuestions();
    
    // 🎯 ĐÃ SỬA: Đọc chính xác mảng dữ liệu từ res.result
    const dataList = res.code === 1000 ? res.result : []; 
    
    questions.value = dataList || [];
    filteredQuestions.value = dataList || [];
  } catch (error) {
    ElMessage.error("Không thể tải danh sách Hỏi đáp.");
    console.error(error);
  } finally {
    isLoading.value = false;
  }
};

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
      parentId: selectedQuestion.value.commentId
    });

    ElMessage.success("Đã gửi câu trả lời thành công!");
    drawerVisible.value = false;
    
    // Cập nhật trạng thái trực tiếp trên UI
    selectedQuestion.value.isAnswered = true; 
    
  } catch (error) {
    ElMessage.error("Lỗi khi gửi câu trả lời.");
    console.error(error);
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  fetchQuestions();
});
</script>