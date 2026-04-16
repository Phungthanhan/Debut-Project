<template>
  <div class="min-h-screen bg-slate-50 p-4 md:p-8">
    <div class="mb-6">
      <el-button plain @click="goBack" class="font-bold rounded-lg shadow-sm border-gray-300">
        <el-icon class="mr-2"><Back /></el-icon> QUAY LẠI DANH SÁCH KHÓA HỌC
      </el-button>
    </div>

    <CertificateDesigner v-if="courseId" :courseId="courseId" />
    
    <div v-else class="py-20 text-center text-red-500 bg-white rounded-2xl shadow-sm border border-red-100">
      <el-icon class="text-5xl mb-4"><WarningFilled /></el-icon>
      <h2 class="text-xl font-bold">Không tìm thấy ID Khóa Học</h2>
      <p class="text-gray-500 mt-2">Vui lòng kiểm tra lại đường dẫn URL.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Back, WarningFilled } from '@element-plus/icons-vue';
import CertificateDesigner from '../components/CertificateDesigner.vue';

const route = useRoute();
const router = useRouter();

// Trích xuất tham số courseId từ URL (VD: /admin/courses/1/certificate-config -> lấy số 1)
const courseId = computed(() => {
  const id = route.params.courseId;
  return id ? Number(id) : null;
});

const goBack = () => {
  router.back();
};
</script>