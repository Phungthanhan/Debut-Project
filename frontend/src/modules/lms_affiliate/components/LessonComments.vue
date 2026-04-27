<template>
  <div class="bg-white rounded-[24px] p-6 md:p-8 shadow-[0_2px_20px_rgba(0,0,0,0.02)] border border-[#e5e5ea] font-sans antialiased">
    <div class="flex flex-col md:flex-row md:items-end justify-between mb-8 gap-4 border-b border-[#e5e5ea] pb-6">
      <div>
        <h3 class="text-[24px] font-bold text-[#1d1d1f] flex items-center gap-2.5 tracking-tight">
          <svg class="w-7 h-7 text-[#007aff]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M7.5 8.25h9m-9 3H12m-9.75 1.51c0 1.6 1.123 2.994 2.707 3.227 1.129.166 2.27.293 3.423.379.35.026.67.21.865.501L12 21l2.755-4.133a1.14 1.14 0 01.865-.501 48.172 48.172 0 003.423-.379c1.584-.233 2.707-1.626 2.707-3.228V6.741c0-1.602-1.123-2.995-2.707-3.228A48.394 48.394 0 0012 3c-2.392 0-4.744.175-7.043.513C3.373 3.746 2.25 5.14 2.25 6.741v6.018z" />
          </svg>
          Hỏi đáp 
        </h3>
        <p class="text-[14px] text-[#86868b] mt-1.5 font-medium">Hệ thống hỏi đáp trực tiếp với Giảng viên khóa học.</p>
      </div>
      <div class="bg-[#f5f5f7] text-[#1d1d1f] px-3 py-1.5 rounded-lg text-[12px] font-semibold border border-[#e5e5ea] flex items-center gap-1.5">
        <svg class="w-4 h-4 text-[#34c759]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75V4.5M12 21c-4.97-1.4-8.25-5.6-8.25-10.5v-3L12 3l8.25 4.5v3c0 4.9-3.28 9.1-8.25 10.5z" /></svg>
        Môi trường an toàn
      </div>
    </div>

    <div class="mb-10 bg-[#f5f5f7] p-1.5 rounded-[20px] border border-[#e5e5ea] transition-all duration-300 focus-within:border-[#007aff] focus-within:bg-white focus-within:shadow-[0_0_0_4px_rgba(0,122,255,0.1)]">
      <el-input
        v-model="newComment"
        type="textarea"
        :autosize="{ minRows: 3, maxRows: 6 }"
        placeholder="Bạn đang vướng mắc ở điểm nào? Hãy mô tả chi tiết nhé..."
        class="apple-chat-input"
      />
      
      <div class="flex justify-end px-4 py-1">
        <span 
          class="text-[11px] font-semibold transition-colors duration-200"
          :class="currentWordCount > 1000 ? 'text-[#ff3b30]' : 'text-[#86868b]'"
        >
          {{ currentWordCount }} / 1000 từ
        </span>
      </div>

      <div class="flex flex-col md:flex-row items-center justify-between gap-3 px-3 pb-2 pt-2 border-t border-[#e5e5ea]/50">
        <p class="text-[12px] text-[#86868b] font-medium flex items-center gap-1.5">
          <svg class="w-4 h-4 text-[#ff9500]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
          Câu hỏi sẽ được duyệt trước khi hiển thị công khai.
        </p>
        <button 
          @click="submitComment"
          :disabled="isSubmitting || !newComment.trim() || currentWordCount > 1000"
          class="w-full md:w-auto px-6 py-2 bg-[#007aff] text-white text-[13px] font-bold rounded-full transition-all disabled:opacity-50 disabled:cursor-not-allowed hover:bg-[#006bd6]"
        >
          {{ isSubmitting ? 'Đang gửi...' : 'Gửi câu hỏi' }}
        </button>
      </div>
    </div>

    <div v-if="isLoading" class="text-center py-12 text-[#86868b]">
      <el-icon class="is-loading text-3xl mb-2 text-[#007aff]"><Loading /></el-icon>
      <p class="text-[14px] font-medium">Đang tải dữ liệu...</p>
    </div>

    <div v-else-if="comments.length === 0" class="text-center py-16 bg-[#f5f5f7] rounded-[20px] border border-dashed border-[#d2d2d7]">
      <div class="w-16 h-16 mx-auto bg-white rounded-full flex items-center justify-center shadow-sm border border-[#e5e5ea] mb-4">
        <svg class="w-8 h-8 text-[#d2d2d7]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M8.625 9.75a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0H8.25m4.125 0a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0H12m4.125 0a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0h-.375m-13.5 3.01c0 1.6 1.123 2.994 2.707 3.227 1.129.166 2.27.293 3.423.379.35.026.67.21.865.501L12 21l2.755-4.133a1.14 1.14 0 01.865-.501 48.172 48.172 0 003.423-.379c1.584-.233 2.707-1.626 2.707-3.228V6.741c0-1.602-1.123-2.995-2.707-3.228A48.394 48.394 0 0012 3c-2.392 0-4.744.175-7.043.513C3.373 3.746 2.25 5.14 2.25 6.741v6.018z" /></svg>
      </div>
      <p class="text-[#1d1d1f] font-semibold text-[16px] mb-1">Chưa có câu hỏi nào</p>
      <p class="text-[#86868b] text-[13px]">Hãy là người tiên phong đặt câu hỏi cho bài giảng này.</p>
    </div>

    <div v-else class="space-y-8">
      <div v-for="comment in comments" :key="comment.id" class="flex gap-3 md:gap-4 group">
        
        <el-avatar :src="comment.userAvatar" :size="44" class="shrink-0 border border-[#e5e5ea] shadow-sm">
          {{ comment.userFullName?.charAt(0)?.toUpperCase() || 'U' }}
        </el-avatar>

        <div class="flex-1 min-w-0">
          <div class="flex flex-col items-start">
            <div class="flex flex-wrap items-center gap-2 mb-1 ml-1">
              <span class="font-semibold text-[#1d1d1f] text-[14px]">{{ comment.userFullName }}</span>
              <span v-if="hasRole(comment.userRoles, 'INSTRUCTOR')" class="bg-blue-50 text-[#007aff] px-1.5 py-0.5 rounded text-[10px] font-bold">Giảng viên</span>
              <span v-if="hasRole(comment.userRoles, 'ADMIN') || hasRole(comment.userRoles, 'SUPER_ADMIN')" class="bg-purple-50 text-purple-600 px-1.5 py-0.5 rounded text-[10px] font-bold">Quản trị viên</span>
              <span class="text-[#86868b] text-[11px] ml-1">{{ formatDate(comment.createdAt) }}</span>
            </div>

            <div class="bg-[#f5f5f7] p-3.5 rounded-[18px] rounded-tl-sm border border-[#e5e5ea] shadow-sm w-full md:max-w-[95%]">
              <p class="text-[#1d1d1f] leading-relaxed whitespace-pre-wrap break-words text-[14px]" style="word-break: break-word; overflow-wrap: anywhere;">
                <template v-if="!isExpanded('c-'+comment.id) && comment.content.length > TEXT_THRESHOLD">
                  {{ comment.content.slice(0, TEXT_THRESHOLD) }}...
                </template>
                <template v-else>
                  {{ comment.content }}
                </template>
                
                <button 
                  v-if="comment.content.length > TEXT_THRESHOLD" 
                  @click="toggleExpand('c-'+comment.id)" 
                  class="text-[#007aff] font-semibold ml-1 hover:underline outline-none text-[13px]"
                >
                  {{ isExpanded('c-'+comment.id) ? 'Thu gọn' : 'Xem thêm' }}
                </button>
              </p>
            </div>

            <div v-if="!comment.isPublic && isMyComment(comment)" class="mt-1.5 ml-1 flex items-center gap-1 text-[11px] font-semibold text-[#ff9500]">
              <svg class="w-3 h-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
              Đang chờ giảng viên duyệt
            </div>
          </div>

          <div v-if="comment.replies && comment.replies.length" class="mt-4 ml-2 md:ml-4 pl-4 border-l-[2px] border-[#e5e5ea] space-y-4 min-w-0">
            <div v-for="reply in comment.replies" :key="reply.id" class="flex flex-col items-start w-full">
              
              <div class="flex flex-wrap items-center gap-2 mb-1 ml-1">
                <el-avatar :size="20" :src="reply.userAvatar" class="shrink-0 border border-[#e5e5ea]">{{ reply.userFullName?.charAt(0)?.toUpperCase() || 'U' }}</el-avatar>
                <span class="font-semibold text-[#1d1d1f] text-[13px]">{{ reply.userFullName }}</span>
                <span v-if="hasRole(reply.userRoles, 'INSTRUCTOR')" class="bg-[#e5f0ff] text-[#007aff] px-1.5 py-0.5 rounded text-[10px] font-bold">Giảng viên</span>
                <span v-if="hasRole(reply.userRoles, 'ADMIN') || hasRole(reply.userRoles, 'SUPER_ADMIN')" class="bg-purple-50 text-purple-600 px-1.5 py-0.5 rounded text-[10px] font-bold">Quản trị viên</span>
                <span class="text-[#86868b] text-[11px] ml-1">{{ formatDate(reply.createdAt) }}</span>
              </div>

              <div class="bg-[#f0f7ff] border border-[#d6e8ff] p-3 rounded-[16px] rounded-tl-sm shadow-sm w-full md:max-w-[95%]">
                 <p class="text-[#1d1d1f] text-[14px] whitespace-pre-wrap break-words leading-relaxed" style="word-break: break-word; overflow-wrap: anywhere;">
                    <template v-if="!isExpanded('r-'+reply.id) && reply.content.length > TEXT_THRESHOLD">
                      {{ reply.content.slice(0, TEXT_THRESHOLD) }}...
                    </template>
                    <template v-else>
                      {{ reply.content }}
                    </template>
                    
                    <button 
                      v-if="reply.content.length > TEXT_THRESHOLD" 
                      @click="toggleExpand('r-'+reply.id)" 
                      class="text-[#007aff] font-semibold ml-1 hover:underline outline-none text-[13px]"
                    >
                      {{ isExpanded('r-'+reply.id) ? 'Thu gọn' : 'Xem thêm' }}
                    </button>
                 </p>
              </div>

            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Loading } from '@element-plus/icons-vue';
import { getCommentsByLesson, postComment } from '../api/comment.api';
import { containsProfanity, getWordCount } from '@/shared/utils/text-validator'; 

const currentUserId = Number(localStorage.getItem('userId')) || null; 

// 🌟 NGƯỠNG HIỂN THỊ "XEM THÊM" (Khoảng 400 ký tự ~ 7-10 dòng)
const TEXT_THRESHOLD = 400;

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

// 🌟 STATE QUẢN LÝ XEM THÊM / THU GỌN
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

const currentWordCount = computed(() => {
  if (!newComment.value.trim()) return 0;
  return getWordCount(newComment.value);
});

const hasRole = (roles: string[] | undefined, targetRole: string) => {
  if (!roles) return false;
  return roles.some(role => role === targetRole || role === `ROLE_${targetRole}`);
};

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

const submitComment = async () => {
  const content = newComment.value.trim();

  if (!content) {
    ElMessage.warning("Vui lòng nhập nội dung câu hỏi!");
    return;
  }

  if (currentWordCount.value > 1000) {
    ElMessage.warning(`Câu hỏi của bạn đang lố ${currentWordCount.value - 1000} từ. Vui lòng rút gọn lại.`);
    return;
  }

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
.apple-chat-input :deep(.el-textarea__inner) { 
  background: transparent; 
  border: none; 
  box-shadow: none !important; 
  padding: 12px 16px 8px 16px; 
  font-size: 15px; 
  line-height: 1.5; 
  color: #1d1d1f; 
  resize: none;
}
.apple-chat-input :deep(.el-textarea__inner::placeholder) { 
  color: #86868b; 
}
</style>