<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElInput, ElButton, ElTag } from 'element-plus';
import { Timer, Right } from '@element-plus/icons-vue';

const router = useRouter();
const email = ref('');
const isSubscribed = ref(false);

const handleSubscribe = () => {
  if (email.value) {
    isSubscribed.value = true;
    // Call API subscribe here in future
  }
};
</script>

<template>
  <div class="system-page relative overflow-hidden">
    <div class="absolute -top-20 -right-20 w-96 h-96 bg-[var(--color-primary-bg)] rounded-full opacity-50 blur-3xl"></div>
    <div class="absolute -bottom-20 -left-20 w-96 h-96 bg-[var(--color-royal-bg)] rounded-full opacity-50 blur-3xl"></div>

    <div class="relative z-10 text-center max-w-2xl px-4">
      <el-tag type="warning" size="large" effect="dark" round class="mb-6 !font-bold">
        ĐANG PHÁT TRIỂN
      </el-tag>

      <h1 class="text-4xl md:text-5xl font-bold text-[var(--text-primary)] mb-6">
        Tính năng thú vị<br/>
        <span class="text-[var(--color-primary)]">Sắp ra mắt!</span>
      </h1>

      <p class="text-[var(--text-secondary)] text-lg mb-10 leading-relaxed">
        Chúng tôi đang nỗ lực hoàn thiện tính năng này để mang đến trải nghiệm định hướng vượt trội cho bạn.
        Hãy đăng ký để là người đầu tiên trải nghiệm!
      </p>

      <div v-if="!isSubscribed" class="flex gap-2 max-w-md mx-auto">
        <el-input 
          v-model="email" 
          placeholder="Nhập email của bạn..." 
          size="large"
          class="flex-1"
        />
        <el-button type="primary" size="large" :icon="Right" @click="handleSubscribe">
          Thông báo cho tôi
        </el-button>
      </div>

      <div v-else class="animate-bounce text-[var(--color-disc-s)] font-bold text-lg">
        ✨ Cảm ơn bạn! Chúng tôi sẽ gửi email ngay khi tính năng sẵn sàng.
      </div>

      <div class="mt-16">
        <el-button text @click="router.go(-1)">
          Quay lại trang trước
        </el-button>
      </div>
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