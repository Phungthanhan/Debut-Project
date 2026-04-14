<template>
  <div class="mt-12 bg-white rounded-3xl p-8 shadow-sm border border-slate-100">
    <h3 class="text-2xl font-black text-slate-800 mb-8 flex items-center gap-3">
      <span class="text-cyan-500">💬</span> Hỏi đáp & Thảo luận
    </h3>

    <div class="mb-10 flex flex-col md:flex-row gap-4 items-end md:items-start">
      <el-input
        v-model="newComment"
        type="textarea"
        :rows="3"
        placeholder="Bạn có thắc mắc gì về bài giảng này không? Đừng ngần ngại đặt câu hỏi nhé..."
        class="custom-textarea flex-1"
      />
      <el-button 
        type="primary" 
        class="!h-auto !px-8 !py-4 !rounded-2xl !font-bold" 
        @click="submitComment(null)"
        :loading="isSubmitting"
      >
        Gửi câu hỏi
      </el-button>
    </div>

    <div v-if="isLoading" class="text-center py-10 text-slate-400">
      <el-icon class="is-loading text-3xl mb-2"><Loading /></el-icon>
      <p>Đang tải bình luận...</p>
    </div>

    <div v-else-if="comments.length === 0" class="text-center py-10 bg-slate-50 rounded-2xl border border-dashed border-slate-200">
      <span class="text-4xl block mb-2">🌱</span>
      <p class="text-slate-500 font-medium">Chưa có thảo luận nào. Hãy là người đầu tiên đặt câu hỏi!</p>
    </div>

    <div v-else class="space-y-8">
      <div v-for="comment in comments" :key="comment.id" class="flex gap-4 group">
        
        <el-avatar :src="comment.userAvatar" :size="50" class="shrink-0 border-2 border-slate-100 shadow-sm">
          {{ comment.userFullName?.charAt(0)?.toUpperCase() || 'U' }}
        </el-avatar>

        <div class="flex-1">
          <div class="bg-slate-50 p-5 rounded-2xl rounded-tl-none relative border border-slate-100">
            <div class="flex items-center justify-between mb-2">
               <div class="flex items-center gap-2">
                 <span class="font-black text-slate-800">{{ comment.userFullName }}</span>
                 <el-tag v-if="hasRole(comment.userRoles, 'INSTRUCTOR')" size="small" type="danger" effect="dark" class="!scale-75 !m-0">Giảng viên</el-tag>
               </div>
               <span class="text-xs text-slate-400 font-medium">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <p class="text-slate-700 leading-relaxed whitespace-pre-wrap">{{ comment.content }}</p>
            
            <button 
              @click="activeReplyId = comment.id" 
              class="mt-3 text-xs font-bold text-cyan-600 hover:text-cyan-700 uppercase tracking-wider flex items-center gap-1"
            >
               <el-icon><ChatLineRound /></el-icon> Trả lời
            </button>
          </div>

          <div v-if="activeReplyId === comment.id" class="mt-4 flex gap-3 animate-fade-in">
            <el-input
              v-model="replyContent"
              type="textarea"
              :rows="2"
              placeholder="Nhập câu trả lời của bạn..."
            />
            <div class="flex flex-col gap-2 shrink-0">
              <el-button type="primary" size="small" @click="submitComment(comment.id)" :loading="isSubmitting">Gửi</el-button>
              <el-button size="small" @click="activeReplyId = null; replyContent = ''" class="!ml-0">Hủy</el-button>
            </div>
          </div>

          <div v-if="comment.replies && comment.replies.length" class="mt-4 ml-4 md:ml-8 space-y-4 relative before:absolute before:left-[-1.5rem] md:before:left-[-2.5rem] before:top-0 before:bottom-4 before:w-px before:bg-slate-200">
            
            <div v-for="reply in comment.replies" :key="reply.id" class="flex gap-3 relative before:absolute before:left-[-1.5rem] md:before:left-[-2.5rem] before:top-4 before:w-6 md:before:w-10 before:h-px before:bg-slate-200">
                <el-avatar :size="36" :src="reply.userAvatar" class="shrink-0 border border-slate-100 z-10">
                  {{ reply.userFullName?.charAt(0)?.toUpperCase() || 'U' }}
                </el-avatar>
                
                <div class="bg-white p-4 rounded-xl rounded-tl-none border border-slate-200 shadow-sm flex-1">
                   <div class="flex flex-wrap items-center justify-between gap-2 mb-1">
                     <div class="flex items-center gap-2">
                       <span class="font-bold text-sm text-slate-800">{{ reply.userFullName }}</span>
                       <el-tag v-if="hasRole(reply.userRoles, 'INSTRUCTOR')" size="small" type="danger" effect="dark" class="!scale-75 !m-0">Giảng viên</el-tag>
                       <el-tag v-if="hasRole(reply.userRoles, 'ADMIN') || hasRole(reply.userRoles, 'SUPER_ADMIN')" size="small" type="warning" effect="dark" class="!scale-75 !m-0">Quản trị viên</el-tag>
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
import { ref, watch, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Loading, ChatLineRound } from '@element-plus/icons-vue';
import { getCommentsByLesson, postComment } from '../api/comment.api';

interface Reply {
  id: number;
  userAvatar: string;
  userFullName: string;
  userRoles: string[];
  createdAt: string;
  content: string;
}

interface Comment {
  id: number;
  userAvatar: string;
  userFullName: string;
  userRoles: string[];
  createdAt: string;
  content: string;
  replies?: Reply[];
}

const props = defineProps<{ lessonId: number }>();

// State
const comments = ref<Comment[]>([]);
const newComment = ref('');
const replyContent = ref('');
const activeReplyId = ref<number | null>(null); // Lưu ID của comment đang được reply
const isLoading = ref(false);
const isSubmitting = ref(false);


// Hàm Helper format ngày tháng
const formatDate = (dateString: string) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  }).format(date);
};
// 1. Nâng cấp hàm check Role (Hỗ trợ cả chuẩn có hoặc không có chữ ROLE_)
const hasRole = (roles: string[] | undefined, targetRole: string) => {
  if (!roles) return false;
  return roles.some(role => 
    role === targetRole || 
    role === `OFFICE_${targetRole}`
  );
};

// 2. Nâng cấp hàm lấy danh sách bình luận (Bắt mọi chuẩn dữ liệu trả về)
const fetchComments = async () => {
  if (!props.lessonId) return;
  isLoading.value = true;
  try {
    const res: any = await getCommentsByLesson(props.lessonId);
    
    // 🎯 ĐÃ SỬA: Đọc dữ liệu cực kỳ an toàn, hỗ trợ cả ApiResponse và Array thuần
    const dataList = res.code === 1000 ? res.result : (res.data || res);
    
    comments.value = Array.isArray(dataList) ? dataList : [];
    
    // Debug nhẹ ra console để bạn kiểm tra (Bấm F12 tab Console sẽ thấy)
    console.log("Danh sách Bình luận lấy được:", comments.value);
    
  } catch (error) {
    console.error("Lỗi khi tải bình luận:", error);
    ElMessage.error("Không thể tải bình luận lúc này.");
  } finally {
    isLoading.value = false;
  }
};

// Gửi bình luận (Gửi câu hỏi gốc HOẶC gửi câu trả lời)
const submitComment = async (parentId: number | null) => {
  // Lấy nội dung tùy theo việc đang gửi câu hỏi mới hay reply
  const contentToSubmit = parentId ? replyContent.value : newComment.value;

  if (!contentToSubmit.trim()) {
    ElMessage.warning("Vui lòng nhập nội dung!");
    return;
  }

  isSubmitting.value = true;
  try {
    await postComment({
      lessonId: props.lessonId,
      content: contentToSubmit,
      ...(parentId ? { parentId } : {})
    });

    ElMessage.success("Đã gửi thành công!");
    
    // Reset form
    if (parentId) {
      activeReplyId.value = null;
      replyContent.value = '';
    } else {
      newComment.value = '';
    }

    // Tải lại danh sách comment để hiện comment mới
    await fetchComments();

  } catch (error) {
    console.error("Lỗi khi gửi bình luận:", error);
    ElMessage.error("Gửi thất bại, vui lòng thử lại.");
  } finally {
    isSubmitting.value = false;
  }
};

// 🌟 QUAN TRỌNG: Tự động tải lại bình luận khi chuyển bài giảng khác
watch(() => props.lessonId, (newId) => {
  if (newId) {
    // Reset state cũ
    activeReplyId.value = null;
    replyContent.value = '';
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
</style>