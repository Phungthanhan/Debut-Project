<script setup lang="ts">
import { useRouter } from 'vue-router';
import { ElResult, ElButton } from 'element-plus';

const router = useRouter();
</script>

<template>
  <div class="system-page px-4">
    <el-result
      icon="warning"
      title="404 - Không tìm thấy trang"
      sub-title="Xin lỗi, trang bạn đang tìm kiếm không tồn tại hoặc đã bị di chuyển."
      class="max-w-md w-full"
    >
      <template #icon>
        <img 
          src="https://element-plus.org/images/element-plus-logo.svg" 
          class="w-24 h-24 md:w-32 md:h-32 opacity-20 grayscale mb-4 mx-auto" 
          alt="404 Illustration"
        />
      </template>
      <template #extra>
        <div class="flex flex-col sm:flex-row gap-3 justify-center w-full">
          <el-button type="primary" size="large" @click="router.push('/')" class="!w-full sm:!w-auto">
            Về trang chủ
          </el-button>
          <el-button size="large" @click="router.go(-1)" class="!w-full sm:!w-auto !ml-0 sm:!ml-3">
            Quay lại
          </el-button>
        </div>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.system-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-body);
}

/* Custom lại màu chữ của el-result cho khớp theme */
:deep(.el-result__title) {
  font-size: var(--text-xl);
  font-weight: var(--fw-bold);
  color: var(--text-primary);
}
/* Responsive font size cho mobile */
@media (min-width: 768px) {
  :deep(.el-result__title) {
    font-size: var(--text-2xl);
  }
}

:deep(.el-result__subtitle) {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: 1.5;
}
@media (min-width: 768px) {
  :deep(.el-result__subtitle) {
    font-size: var(--text-base);
  }
}
</style>