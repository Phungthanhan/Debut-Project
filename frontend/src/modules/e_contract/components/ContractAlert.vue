<template>
  <div v-if="needsToSign" class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-r-lg shadow-sm flex items-center justify-between">
    <div class="flex items-start">
      <el-icon class="text-red-500 text-xl mr-3 mt-0.5"><WarningFilled /></el-icon>
      <div>
        <h4 class="text-red-800 font-bold">Yêu cầu Ký Hợp Đồng Điện Tử</h4>
        <p class="text-red-600 text-sm mt-1">Tài khoản của bạn đang bị giới hạn. Vui lòng hoàn tất ký hợp đồng để mở khóa toàn bộ tính năng và nhận hoa hồng.</p>
      </div>
    </div>
    <el-button type="danger" @click="openSignModal" class="font-bold shadow-md">
      KÝ NGAY BÂY GIỜ
    </el-button>

    <SignContractModal v-model="showModal" @success="handleSignedSuccess" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { WarningFilled } from '@element-plus/icons-vue';
import SignContractModal from './SignContractModal.vue';

// Cờ này sẽ được check từ store (Ví dụ: authStore.user.isSignedContract)
const needsToSign = ref(true); 
const showModal = ref(false);

const openSignModal = () => {
  showModal.value = true;
};

const handleSignedSuccess = () => {
  needsToSign.value = false;
  // TODO: Gọi action trong Store để update profile, mở khóa các menu khác...
};
</script>