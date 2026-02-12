<script setup lang="ts">
import { computed } from 'vue';
import { useAuthStore } from "@/modules/auth/stores/auth.store";

// Import 2 component giao diện con (Bạn nhớ đổi tên file cũ nhé)
import ReferralSimple from './ReferralSimple.vue'; // Tên cũ: UserReferralSimple.vue
import ReferralKPI from './ReferralKPI.vue';       // Tên cũ: AdminReferralStats.vue

const authStore = useAuthStore();

// Logic xác định loại giao diện
const currentView = computed(() => {
  const roles = authStore.user?.roles || [];
  
  // 1. Instructor hoặc Sale/Admin -> Dùng giao diện KPI chi tiết
  if (roles.includes('INSTRUCTOR') || roles.includes('ADMIN') || roles.includes('OFFICE_STAFF')) {
    return ReferralKPI;
  }
  
  // 2. Mặc định (Học sinh/Staff thường) -> Dùng giao diện Đơn giản
  return ReferralSimple;
});

// Truyền props "mode" để ReferralKPI biết nên hiển thị Điểm (GV) hay Tiền (Sale)
const viewMode = computed(() => {
  const roles = authStore.user?.roles || [];
  if (roles.includes('INSTRUCTOR')) return 'POINTS';
  return 'MONEY';
});
</script>

<template>
  <component :is="currentView" :mode="viewMode" />
</template>