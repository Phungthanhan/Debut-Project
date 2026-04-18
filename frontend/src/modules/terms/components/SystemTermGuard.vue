<template>
  <el-dialog
    v-model="visible"
    :title="termData.title || 'Cập nhật Điều khoản Dịch vụ'"
    width="800px"
    top="5vh"
    :show-close="false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    class="premium-dialog lock-dialog custom-inherit-font"
  >
    <div class="mb-4 text-sm text-slate-500 bg-amber-50 p-3 rounded-lg border border-amber-100 flex items-start gap-2">
      <el-icon class="text-amber-500 mt-0.5 text-lg"><Warning /></el-icon>
      <div>
        <p class="font-bold text-amber-800">Thông báo quan trọng</p>
        <p>Hệ thống vừa cập nhật phiên bản Điều khoản dịch vụ mới. Vui lòng đọc kỹ và xác nhận đồng ý để tiếp tục sử dụng hệ thống.</p>
      </div>
    </div>

    <div 
      class="term-content-box border border-slate-200 rounded-xl p-4 bg-slate-50 max-h-[50vh] overflow-y-auto custom-scrollbar ql-editor"
      v-html="termData.content"
    ></div>

    <template #footer>
      <div class="flex flex-col items-center gap-4 pt-4 border-t border-slate-100">
        <el-checkbox v-model="isRead" size="large" class="!font-bold !text-slate-700">
          Tôi đã đọc và hoàn toàn đồng ý với các điều khoản trên
        </el-checkbox>
        
        <el-button 
          type="primary" 
          size="large" 
          class="!rounded-xl !px-12 !font-bold w-full md:w-auto shadow-indigo-glow border-none transition-all"
          :class="{'opacity-50 cursor-not-allowed': !isRead}"
          :disabled="!isRead"
          :loading="isSubmitting"
          @click="handleAccept"
        >
          XÁC NHẬN ĐỒNG Ý VÀ TIẾP TỤC
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { TermService } from '@/modules/terms/service/term.service';
import { ElMessage } from 'element-plus';
import { Warning } from '@element-plus/icons-vue';

// Import CSS của Quill để HTML render y hệt lúc soạn thảo
import '@vueup/vue-quill/dist/vue-quill.snow.css';

const authStore = useAuthStore();
const visible = ref(false);
const termData = ref<any>({});
const isRead = ref(false);
const isSubmitting = ref(false);

const checkSystemTerm = async () => {
  // Chỉ chạy khi user đã đăng nhập
  if (!authStore.isAuthenticated) return;

  try {
    // 1. Kiểm tra xem user đã đồng ý chưa
    const checkRes: any = await TermService.checkAcceptance('SYSTEM');
    
    // Nếu kết quả trả về false (Chưa đồng ý) -> Bật màn chắn lên
    if (checkRes.result === false) {
      // 2. Lấy nội dung Điều khoản đang Active về để hiển thị
      const termRes: any = await TermService.getActiveTerm('SYSTEM');
      if (termRes.result) {
        termData.value = termRes.result;
        visible.value = true;
      }
    }
  } catch (error) {
    console.error("Lỗi khi kiểm tra điều khoản hệ thống:", error);
  }
};

const handleAccept = async () => {
  if (!isRead.value) return;
  
  isSubmitting.value = true;
  try {
    // 3. Gọi API đồng ý
    await TermService.acceptTerm(termData.value.id);
    ElMessage.success('Cảm ơn bạn đã xác nhận. Chúc bạn một ngày làm việc hiệu quả!');
    visible.value = false; // Tắt màn chắn, cho phép dùng hệ thống
  } catch (error) {
    ElMessage.error('Có lỗi xảy ra khi xác nhận. Vui lòng thử lại.');
  } finally {
    isSubmitting.value = false;
  }
};

// Luôn lắng nghe trạng thái đăng nhập. Cứ login vào là check!
watch(() => authStore.isAuthenticated, (newVal) => {
  if (newVal) {
    checkSystemTerm();
  }
});

// Chạy lần đầu khi F5 load lại trang
onMounted(() => {
  checkSystemTerm();
});
</script>

<style scoped>
/* Chỉnh lại phần content của editor cho đẹp */
.term-content-box {
  font-family: inherit !important;
}
:deep(.lock-dialog .el-dialog__header) {
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 16px;
  padding-bottom: 16px;
}
</style>