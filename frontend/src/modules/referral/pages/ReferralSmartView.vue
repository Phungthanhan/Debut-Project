<script setup lang="ts">
import { computed } from 'vue';
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import ReferralSimple from './ReferralSimple.vue';
import ReferralKPI from './ReferralKPI.vue';

const authStore = useAuthStore();
const currentView = computed(() => {
  const roles = authStore.user?.roles || [];
  if (roles.includes('INSTRUCTOR') || roles.includes('ADMIN') || roles.includes('OFFICE_STAFF')) {
    return ReferralKPI;
  }
  return ReferralSimple;
});
const viewMode = computed(() => {
  const roles = authStore.user?.roles || [];
  if (roles.includes('INSTRUCTOR')) return 'POINTS';
  return 'MONEY';
});
</script>

<template>
  <component :is="currentView" :mode="viewMode" />
</template>