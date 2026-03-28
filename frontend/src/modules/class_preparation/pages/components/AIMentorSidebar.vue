<!-- frontend/src/modules/class_preparation/pages/components/AIMentorSidebar.vue -->
<template>
  <div class="h-full flex flex-col bg-white">
    <div
      class="px-4 py-3 border-b border-gray-100 flex justify-between items-center bg-white sticky top-0 z-10 shadow-sm"
    >
      <div class="flex items-center gap-2">
        <div class="p-2 bg-indigo-100 rounded-lg">
          <el-icon class="text-indigo-600 text-lg"><Cpu /></el-icon>
        </div>
        <div>
          <h3 class="font-bold text-gray-800 text-base">Cố vấn AI</h3>
          <span class="text-xs text-gray-400"
            >Phân tích chiến thuật giảng dạy</span
          >
        </div>
      </div>

      <div v-if="!isWorkshopMessage" class="flex items-center">
        <el-tooltip
          v-if="
            authStore.hasPermission('CLASS_PREP_ACTION') ||
            authStore.hasPermission('COACHING_PREP_ACTION')
          "
          :content="
            cooldown > 0
              ? `Vui lòng đợi ${cooldown}s`
              : 'Phân tích lại dữ liệu mới nhất'
          "
          placement="bottom"
        >
          <el-button
            circle
            size="small"
            @click="handleRegenerate"
            :loading="loading"
            :disabled="cooldown > 0"
            :type="cooldown > 0 ? 'info' : 'default'"
          >
            <el-icon><Refresh /></el-icon>
          </el-button>
        </el-tooltip>
        <span v-if="cooldown > 0" class="ml-2 text-xs text-gray-400 font-mono"
          >{{ cooldown }}s</span
        >

        <el-button circle size="small" class="ml-2" @click="$emit('close')">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
      <div v-else>
        <el-button circle size="small" @click="$emit('close')">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="flex-1 overflow-y-auto p-4 bg-gray-50">
      <div v-if="loading" class="py-10 text-center animate-pulse">
        <el-icon class="is-loading text-3xl text-indigo-500 mb-3"
          ><Loading
        /></el-icon>
        <p class="text-gray-500 text-sm">Đang nghiên cứu hồ sơ lớp học...</p>
        <p class="text-xs text-gray-400 mt-1">
          AI đang đọc mô tả khóa học & dữ liệu học viên
        </p>
      </div>

      <div v-else-if="content" class="animate-fade-in">
        <div v-if="isWorkshopMessage" class="text-center py-10 opacity-70">
          <el-icon class="text-5xl text-gray-300 mb-3"
            ><DataAnalysis
          /></el-icon>
          <p class="text-sm text-gray-600 px-6 leading-relaxed">
            {{ content }}
          </p>
        </div>

        <AIJsonRenderer v-else :content="content" />

        <div
          v-if="!isWorkshopMessage"
          class="mt-6 text-center border-t border-gray-200 pt-4"
        >
          <p class="text-[10px] text-gray-400 italic">
            * Dữ liệu được tổng hợp tự động từ DISC và Mô tả khóa học.
          </p>
        </div>
      </div>

      <div v-else class="text-center py-10 opacity-50">
        <el-icon class="text-6xl text-gray-300 mb-3"><Box /></el-icon>
        <p class="text-sm text-gray-500">Chưa có dữ liệu phân tích</p>
        <el-button type="primary" link @click="handleRegenerate"
          >Phân tích ngay</el-button
        >
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onUnmounted } from "vue";
import {
  Loading,
  Cpu,
  Refresh,
  Box,
  DataAnalysis,
  Close,
} from "@element-plus/icons-vue";
import AIJsonRenderer from "./AIJsonRenderer.vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();

const props = defineProps<{
  content: string; // Nhận chuỗi JSON/Text từ Store
  loading: boolean;
}>();

const emit = defineEmits(["refresh", "close"]);

// --- LOGIC COOLDOWN ---
const COOLDOWN_SECONDS = 30;
const cooldown = ref(0);
let intervalId: any = null;

// Kiểm tra xem nội dung trả về có phải là thông báo chặn Workshop không
const isWorkshopMessage = computed(() => {
  return (
    props.content && props.content.includes("Workshop chỉ hiển thị thống kê")
  );
});

const startCooldown = () => {
  cooldown.value = COOLDOWN_SECONDS;
  if (intervalId) clearInterval(intervalId);

  intervalId = setInterval(() => {
    cooldown.value--;
    if (cooldown.value <= 0) {
      clearInterval(intervalId);
    }
  }, 1000);
};

const handleRegenerate = () => {
  if (cooldown.value > 0) return;

  // Gọi event ra ngoài Page để kích hoạt API forceUpdate
  emit("refresh");

  // Bắt đầu đếm ngược ngay lập tức
  startCooldown();
};

onUnmounted(() => {
  if (intervalId) clearInterval(intervalId);
});
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Custom scrollbar */
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-thumb {
  background: #e0e7ff;
  border-radius: 10px;
}
</style>
