<script setup lang="ts">
import { useRouter } from 'vue-router';
import { ElResult, ElButton } from 'element-plus';

const router = useRouter();
const handleRefresh = () => {
  window.location.reload();
};
</script>

<template>
  <div class="system-page">
    <el-result
      icon="error"
      title="500 - Lỗi hệ thống"
      sub-title="Máy chủ đang gặp sự cố. Đội ngũ kỹ thuật của Goalin đang nỗ lực khắc phục."
    >
      <template #extra>
        <el-button type="primary" size="large" @click="handleRefresh">
          Tải lại trang
        </el-button>
        <el-button size="large" @click="router.push('/contact')">
          Báo cáo sự cố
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
</style>