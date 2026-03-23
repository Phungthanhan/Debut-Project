<script setup lang="ts">
import { useRouter } from 'vue-router';
import { ElResult, ElButton } from 'element-plus';

const router = useRouter();
</script>

<template>
  <div class="system-page">
    <el-result title="403 - Quyền truy cập bị từ chối">
      <template #icon>
        <div class="w-24 h-24 bg-[var(--color-disc-d-bg)] rounded-full flex items-center justify-center mx-auto mb-4">
           <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-[var(--color-disc-d)]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
            </svg>
        </div>
      </template>
      
      <template #sub-title>
        <span class="text-[var(--text-secondary)]">
          Bạn không có quyền truy cập vào tài nguyên này.<br/>
          Vui lòng liên hệ Quản trị viên nếu bạn cho rằng đây là sự nhầm lẫn.
        </span>
      </template>

      <template #extra>
        <el-button type="primary" size="large" @click="router.push('/dashboard')">
          Về Dashboard
        </el-button>
        <el-button size="large" @click="router.push('/auth/login')">
          Đăng nhập tài khoản khác
        </el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.system-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-body);
}
:deep(.el-result__title) {
  color: var(--color-disc-d); /* Màu đỏ cảnh báo */
  font-weight: var(--fw-bold);
}
</style>
