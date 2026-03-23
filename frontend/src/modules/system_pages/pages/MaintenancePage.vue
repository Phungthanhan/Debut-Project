<script setup lang="ts">
import { ElResult, ElButton, ElSteps, ElStep } from 'element-plus';
</script>

<template>
  <div class="system-page">
    <div class="bg-white p-8 rounded-[var(--radius-lg)] shadow-lg max-w-lg w-full text-center border border-[var(--border-color)]">
      
      <div class="mb-6 animate-pulse">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-20 w-20 text-[var(--color-primary)] mx-auto" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
      </div>

      <h1 class="text-2xl font-bold text-[var(--text-primary)] mb-2">Hệ thống đang bảo trì</h1>
      <p class="text-[var(--text-secondary)] mb-8">
        Chúng tôi đang nâng cấp hệ thống để phục vụ bạn tốt hơn.<br/>
        Dự kiến quay lại vào: <strong>08:00 - 25/02/2026</strong>
      </p>

      <div class="text-left mb-8">
         <el-steps :active="2" align-center finish-status="success">
          <el-step title="Sao lưu" />
          <el-step title="Cập nhật" />
          <el-step title="Hoàn tất" />
        </el-steps>
      </div>

      <el-button type="primary" plain class="w-full" @click="$router.push('/contact')">
        Liên hệ hỗ trợ khẩn cấp
      </el-button>
    </div>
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
</style>