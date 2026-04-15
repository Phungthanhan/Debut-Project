<template>
  <div class="bg-white rounded-[22px] p-6 md:p-10">
    <div class="flex flex-col md:flex-row md:items-center justify-between mb-8 gap-4 border-b border-slate-100 pb-6">
      <div>
        <h3 class="text-2xl font-black text-slate-800 flex items-center gap-3">
          <span class="text-indigo-500 text-3xl">💬</span> Hỏi đáp & Thảo luận
        </h3>
        <p class="text-sm text-slate-500 mt-2 font-medium">Đặt câu hỏi và nhận giải đáp trực tiếp từ Giảng viên khóa học.</p>
      </div>
      <div class="bg-indigo-50 text-indigo-700 px-4 py-2 rounded-xl text-xs font-bold border border-indigo-100 flex items-center gap-2">
        <span>🛡️</span> Môi trường học tập an toàn
      </div>
    </div>

    <div class="mb-12 bg-slate-50 p-6 rounded-2xl border border-slate-200 shadow-inner relative">
      <div class="absolute -top-3 left-6 bg-blue-500 text-white text-[10px] font-black uppercase px-3 py-1 rounded-full shadow-sm tracking-wider">
        Đặt câu hỏi mới
      </div>
      
      <div class="flex flex-col gap-4 mt-2">
        <el-input
          v-model="newComment"
          type="textarea"
          :rows="3"
          placeholder="Bạn đang vướng mắc ở điểm nào? Hãy mô tả chi tiết để giảng viên hỗ trợ bạn tốt nhất nhé..."
          class="custom-textarea"
        />
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <p class="text-xs text-slate-400 font-medium flex items-center gap-1.5">
            <span class="text-amber-500 text-sm">💡</span> Lưu ý: Câu hỏi của bạn sẽ được giảng viên duyệt và trả lời trước khi hiển thị công khai.
          </p>
          <el-button 
            type="primary" 
            class="!h-12 !px-8 !rounded-xl !font-bold shadow-lg shadow-blue-500/30 hover:-translate-y-0.5 transition-all w-full md:w-auto" 
            @click="submitComment"
            :loading="isSubmitting"
          >
            Gửi câu hỏi ngay 🚀
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="isLoading" class="text-center py-12 text-slate-400">
      <el-icon class="is-loading text-4xl mb-3 text-indigo-400"><Loading /></el-icon>
      <p class="font-medium">Đang tải dữ liệu hỏi đáp...</p>
    </div>

    <div v-else-if="comments.length === 0" class="text-center py-16 bg-white rounded-2xl border-2 border-dashed border-slate-200">
      <span class="text-6xl block mb-4">🌱</span>
      <p class="text-slate-800 font-bold text-lg mb-1">Chưa có câu hỏi nào!</p>
      <p class="text-slate-500 text-sm">Hãy là người tiên phong đặt câu hỏi đầu tiên cho bài giảng này.</p>
    </div>

    <div v-else class="space-y-8">
      <div v-for="comment in comments" :key="comment.id" class="flex gap-4 group">
        
        <el-avatar :src="comment.userAvatar" :size="50" class="shrink-0 border-2 border-slate-100 shadow-sm z-10">
          {{ comment.userFullName?.charAt(0)?.toUpperCase() || 'U' }}
        </el-avatar>

        <div class="flex-1 min-w-0">
          <div class="bg-white p-5 rounded-2xl rounded-tl-none relative border border-slate-200 shadow-sm transition-all hover:shadow-md">
            <div class="flex flex-wrap items-center justify-between gap-2 mb-3">
               <div class="flex items-center gap-2">
                 <span class="font-black text-slate-800 text-sm">{{ comment.userFullName }}</span>
                 <el-tag v-if="hasRole(comment.userRoles, 'INSTRUCTOR')" size="small" type="danger" effect="dark" class="!border-none">Giảng viên</el-tag>
                 <el-tag v-if="hasRole(comment.userRoles, 'ADMIN') || hasRole(comment.userRoles, 'SUPER_ADMIN')" size="small" type="warning" effect="dark" class="!border-none">Quản trị viên</el-tag>
               </div>
               
               <div class="flex items-center gap-3">
                 <span v-if="!comment.isPublic && isMyComment(comment)" class="bg-amber-100 text-amber-700 px-2 py-1 rounded text-[10px] font-black uppercase flex items-center gap-1 shadow-sm">
                   ⏳ Đang chờ giảng viên trả lời
                 </span>
                 <span class="text-xs text-slate-400 font-medium">{{ formatDate(comment.createdAt) }}</span>
               </div>
            </div>
            <p class="text-slate-700 leading-relaxed whitespace-pre-wrap text-sm">{{ comment.content }}</p>
            
            </div>

          <div v-if="comment.replies && comment.replies.length" class="mt-4 ml-4 md:ml-8 space-y-4 relative before:absolute before:left-[-1.5rem] md:before:left-[-2.5rem] before:top-0 before:bottom-4 before:w-px before:bg-slate-200">
            <div v-for="reply in comment.replies" :key="reply.id" class="flex gap-3 relative before:absolute before:left-[-1.5rem] md:before:left-[-2.5rem] before:top-4 before:w-6 md:before:w-10 before:h-px before:bg-slate-200">
                <el-avatar :size="36" :src="reply.userAvatar" class="shrink-0 border-2 border-white shadow-sm z-10">
                  {{ reply.userFullName?.charAt(0)?.toUpperCase() || 'U' }}
                </el-avatar>
                
                <div class="bg-slate-50 p-4 rounded-xl rounded-tl-none border border-blue-100 bg-blue-50/30 flex-1 hover:shadow-sm transition-shadow">
                   <div class="flex flex-wrap items-center justify-between gap-2 mb-2">
                     <div class="flex items-center gap-2">
                       <span class="font-bold text-sm text-slate-800">{{ reply.userFullName }}</span>
                       <el-tag v-if="hasRole(reply.userRoles, 'INSTRUCTOR')" size="small" type="danger" effect="dark" class="!scale-90 !m-0">Giảng viên</el-tag>
                       <el-tag v-if="hasRole(reply.userRoles, 'ADMIN') || hasRole(reply.userRoles, 'SUPER_ADMIN')" size="small" type="warning" effect="dark" class="!scale-90 !m-0">Quản trị viên</el-tag>
                     </div>
                     <span class="text-[10px] text-slate-400">{{ formatDate(reply.createdAt) }}</span>
                   </div>
                   <p class="text-sm text-slate-600 whitespace-pre-wrap">{{ reply.content }}</p>
                </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { Loading } from '@element-plus/icons-vue';
import { getCommentsByLesson, postComment } from '../api/comment.api';
import { containsProfanity, getWordCount } from '@/shared/utils/text-validator'; // Trỏ đúng đường dẫn của bạn
// Đảm bảo lấy ID user hiện tại để so sánh xem ai đang đăng nhập
const currentUserId = Number(localStorage.getItem('userId')) || null; 


interface Reply {
  id: number;
  userAvatar: string;
  userFullName: string;
  userRoles: string[];
  createdAt: string;
  content: string;
  userId?: number;
}

interface Comment {
  id: number;
  userAvatar: string;
  userFullName: string;
  userRoles: string[];
  createdAt: string;
  content: string;
  isPublic?: boolean;
  userId?: number; 
  replies?: Reply[];
}

const props = defineProps<{ lessonId: number }>();

const comments = ref<Comment[]>([]);
const newComment = ref('');
const isLoading = ref(false);
const isSubmitting = ref(false);

const hasRole = (roles: string[] | undefined, targetRole: string) => {
  if (!roles) return false;
  return roles.some(role => role === targetRole || role === `ROLE_${targetRole}`);
};

// Hàm check xem đây có phải comment của tôi không
const isMyComment = (comment: Comment) => {
  return comment.userId === currentUserId;
};

const formatDate = (dateString: string) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  }).format(date);
};

const fetchComments = async () => {
  if (!props.lessonId) return;
  isLoading.value = true;
  try {
    const res: any = await getCommentsByLesson(props.lessonId);
    const dataList = res.code === 1000 ? res.result : (res.data || res);
    comments.value = Array.isArray(dataList) ? dataList : [];
  } catch (error) {
    ElMessage.error("Không thể tải bình luận lúc này.");
  } finally {
    isLoading.value = false;
  }
};

// Gửi câu hỏi mới (Không truyền parentId)
// 2. Cập nhật lại hàm submitComment
const submitComment = async () => {
  const content = newComment.value.trim();

  // Validate 1: Bỏ trống
  if (!content) {
    ElMessage.warning("Vui lòng nhập nội dung câu hỏi!");
    return;
  }

  // Validate 2: Giới hạn 1000 từ
  const wordCount = getWordCount(content);
  if (wordCount > 1000) {
    ElMessage.warning(`Câu hỏi của bạn đang có ${wordCount} từ. Vui lòng rút gọn dưới 1000 từ.`);
    return;
  }

  // Validate 3: Vi phạm ngôn từ (Chửi tục)
  if (containsProfanity(content)) {
    ElMessage.error("Nội dung chứa từ ngữ không phù hợp. Vui lòng giữ môi trường học tập văn minh!");
    return;
  }

  isSubmitting.value = true;
  try {
    await postComment({
      lessonId: props.lessonId,
      content: content
    });

    ElMessage.success("Gửi câu hỏi thành công! Vui lòng chờ giảng viên trả lời.");
    newComment.value = '';

    await fetchComments();

  } catch (error) {
    ElMessage.error("Gửi thất bại, vui lòng thử lại.");
  } finally {
    isSubmitting.value = false;
  }
};

watch(() => props.lessonId, (newId) => {
  if (newId) {
    fetchComments();
  }
}, { immediate: true });

</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out forwards;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.custom-textarea :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 16px;
  box-shadow: none !important;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  font-size: 14px;
  transition: all 0.3s;
}
.custom-textarea :deep(.el-textarea__inner:focus) {
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1) !important;
}
</style>