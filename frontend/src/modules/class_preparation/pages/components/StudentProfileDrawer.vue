<!-- frontend/src/modules/class_preparation/pages/components/StudentProfileDrawer.vue -->
<template>
  <el-drawer
    :model-value="modelValue"
    @update:model-value="$emit('update:modelValue', $event)"
    direction="rtl"
    size="500px"
    :with-header="false"
    destroy-on-close
    append-to-body   class="profile-drawer"
  >
    <div class="h-full flex flex-col bg-white" v-loading="loading">
      <div
        class="p-5 border-b border-gray-100 bg-gray-50 flex items-start gap-4"
        v-if="profile && profile.student_info"
      >
        <el-avatar
          :size="60"
          :src="profile.student_info.avatar"
          class="border-2 border-white shadow-sm"
        >
          {{ profile.student_info.name?.charAt(0) || "?" }}
        </el-avatar>

        <div class="flex-1">
          <h2 class="text-xl font-bold text-gray-800 leading-tight">
            {{ profile.student_info.name }}
          </h2>
          <p class="text-sm text-gray-500 mb-2">
            {{ profile.student_info.school }}
          </p>

          <div class="flex gap-2">
            <el-tag effect="dark" color="#6366f1" class="border-0 font-bold">
              DISC: {{ profile.psych_results?.disc || "N/A" }}
            </el-tag>
            <el-tag effect="plain" type="warning" class="font-bold">
              Holland: {{ profile.psych_results?.holland_code || "N/A" }}
            </el-tag>
          </div>
        </div>

        <el-button circle text @click="$emit('update:modelValue', false)">
          <el-icon class="text-xl"><Close /></el-icon>
        </el-button>
      </div>

      <div class="flex-1 overflow-y-auto p-5 bg-white custom-scrollbar">
        <div v-if="profile?.journey_logs && profile.journey_logs.length > 0">
          <el-timeline>
            <el-timeline-item
              v-for="event in profile.journey_logs"
              :key="event.id"
              :timestamp="formatDate(event.date)"
              placement="top"
              :type="event.note_type === 'SALES_LEAD' ? 'warning' : 'primary'"
              :hollow="true"
            >
              <el-card
                shadow="never"
                class="border-gray-200 rounded-lg relative group"
              >
                <div
                  v-if="event.is_private"
                  class="absolute top-3 right-3 text-gray-300"
                >
                  <el-icon><Lock /></el-icon>
                </div>

                <div class="flex items-center gap-2 mb-2">
                  <el-tag
                    size="small"
                    :type="event.note_type === 'SALES_LEAD' ? 'warning' : ''"
                    effect="light"
                  >
                    {{
                      event.note_type === "SALES_LEAD"
                        ? "💰 Cơ hội Sales"
                        : "🎓 Sư phạm"
                    }}
                  </el-tag>
                  <span class="text-xs text-gray-500 font-medium"
                    >Bởi: {{ event.author }}</span
                  >
                </div>

                <p
                  class="text-gray-700 text-sm whitespace-pre-line leading-relaxed"
                >
                  {{ event.note }}
                </p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <div v-else-if="!loading" class="text-center py-20 text-gray-400">
          <el-icon class="text-5xl mb-2"><Notebook /></el-icon>
          <p>Chưa có ghi chú nào.</p>
        </div>
      </div>

      <div v-if="canEdit" class="p-4 border-t border-gray-200 bg-gray-50">
        
        <div class="mb-3 flex justify-between items-center">
          <el-radio-group v-model="noteForm.note_type" size="small">
            <el-radio-button value="PEDAGOGICAL">Sư phạm</el-radio-button>
            <el-radio-button value="SALES_LEAD">Sales</el-radio-button>
          </el-radio-group>

          <div class="flex items-center gap-2">
            <span class="text-xs text-gray-500">{{ noteForm.is_private ? "Riêng tư" : "Công khai" }}</span>
            <el-switch
              v-model="noteForm.is_private"
              inline-prompt
              :active-icon="Lock"
              :inactive-icon="Unlock"
              style="--el-switch-on-color: #f56c6c; --el-switch-off-color: #409eff;"
            />
          </div>
        </div>

        <el-input
          v-model="noteForm.content"
          type="textarea"
          :rows="3"
          placeholder="Nhập ghi chú mới..."
          class="mb-3"
          resize="none"
        />

        <el-button
          type="primary"
          size="large"
          class="px-8 shadow-md shadow-indigo-200"
          :loading="submitting"
          @click="handleSave"
          :disabled="!noteForm.content.trim()"
        >
          <el-icon class="mr-2"><Promotion /></el-icon> Lưu ghi chú
        </el-button>
      </div>

      <div v-else class="p-4 border-t border-gray-200 bg-gray-50 text-center text-sm text-gray-500 italic">
        <el-icon class="mr-1"><Lock /></el-icon> Bạn đang ở chế độ chỉ xem.
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import {
  Close,
  Lock,
  Unlock,
  Promotion,
  Notebook,
} from "@element-plus/icons-vue";
import type {
  StudentProfileResponse,
  CreateNoteRequest,
} from "../../services/class_preparation.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const props = defineProps<{
  modelValue: boolean;
  studentId: number | null;
  profile: StudentProfileResponse | null;
  loading: boolean;
  submitting: boolean;
  canEdit: boolean;
}>();

const emit = defineEmits(["update:modelValue", "save"]);

const noteForm = reactive<CreateNoteRequest>({
  note_type: "PEDAGOGICAL",
  content: "",
  is_private: false,
});

// Hàm format ngày tháng đơn giản
const formatDate = (dateStr: string) => {
  if (!dateStr) return "";
  // Backend trả về: 2026-02-11T12:00:00
  const date = new Date(dateStr);
  return date.toLocaleString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    day: "2-digit",
    month: "2-digit",
  });
};

const handleSave = () => {
  if (!props.studentId) return;
  emit("save", { ...noteForm });
  noteForm.content = "";
  noteForm.is_private = false;
};
</script>

<style>
.profile-drawer {
  height: 100vh !important;
  margin-top: 0 !important;
}

.profile-drawer .el-drawer__body {
  padding: 0 !important;
  /* Đảm bảo nội dung bên trong cũng dàn đều */
  display: flex;
  flex-direction: column;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 4px;
}
</style>
