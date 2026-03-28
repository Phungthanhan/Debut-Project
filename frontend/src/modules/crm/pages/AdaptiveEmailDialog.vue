<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Promotion, MagicStick } from "@element-plus/icons-vue";
import { useCrmStore } from "@/modules/crm/stores/crm-adaptive.store";
import type { SendEmailPayload } from "@/modules/crm/services/crm-adaptive.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const props = defineProps<{ modelValue: boolean; leadId: number }>();
const emit = defineEmits(["update:modelValue", "sent"]);

const crmStore = useCrmStore();
const authStore = useAuthStore();

const selectedTemplate = ref<number | null>(null);
const loadingPreview = ref(false);
const sending = ref(false);

// Đổi tên content thành aiMessage cho dễ hiểu luồng dữ liệu mới
const previewData = ref({ subject: "", aiMessage: "", appliedTone: "" });

const templates = computed(() => crmStore.templates);

watch(
  () => props.modelValue,
  async (isOpen) => {
    if (isOpen) {
      selectedTemplate.value = null;
      previewData.value = { subject: "", aiMessage: "", appliedTone: "" };     
      const currentDiscType = crmStore.discData?.discType; 
      await crmStore.fetchTemplates(currentDiscType); 
    }
  },
);

const handlePreview = async () => {
  if (!selectedTemplate.value) return;
  loadingPreview.value = true;
  try {
    const result = await crmStore.previewEmail(props.leadId, selectedTemplate.value);
    if (result) {
      previewData.value.subject = result.previewSubject;
      // Kết quả trả về từ Backend giờ là một đoạn thông điệp ngắn 3 câu
      previewData.value.aiMessage = result.previewContent; 
      previewData.value.appliedTone = result.appliedDiscType;
    }
  } finally {
    loadingPreview.value = false;
  }
};

const handleSend = async () => {
  if (!selectedTemplate.value) return;
  sending.value = true;
  try {
    const payload: SendEmailPayload = {
      templateId: selectedTemplate.value,
      customSubject: previewData.value.subject,
      customContent: previewData.value.aiMessage, // Gửi đoạn AI message này qua biến customContent
    };
    const isSuccess = await crmStore.sendEmail(props.leadId, payload);
    if (isSuccess) {
      emit("sent");
      emit("update:modelValue", false);
    }
  } finally {
    sending.value = false;
  }
};
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    @update:model-value="$emit('update:modelValue', $event)"
    title="Gửi Email Cá nhân hóa (AI)"
    width="700px"
    destroy-on-close
  >
    <div class="mb-4">
      <label class="font-bold text-sm mb-2 block">Chọn Mẫu Email từ Brevo</label>
      <div class="flex gap-2">
        <el-select v-model="selectedTemplate" placeholder="-- Chọn mẫu --" class="flex-1">
          <el-option v-for="t in templates" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        
        <el-button
          type="primary"
          plain
          :icon="MagicStick"
          @click="handlePreview"
          :disabled="!selectedTemplate"
          :loading="loadingPreview"
        >
          Sinh thông điệp AI
        </el-button>
      </div>
    </div>

    <div v-if="previewData.aiMessage" class="bg-indigo-50/50 border border-indigo-100 p-5 rounded-xl animate-fade-in">
      <div class="flex justify-between items-center mb-3">
        <span class="text-sm font-bold text-indigo-900 flex items-center gap-2">
          ✨ Đoạn thông điệp AI tạo ra
        </span>
        <el-tag size="small" type="success" effect="dark" class="!rounded-md">
          Tone: Nhóm {{ previewData.appliedTone }}
        </el-tag>
      </div>
      
      <p class="text-[13px] text-indigo-600/80 mb-3 leading-relaxed">
        Đoạn văn dưới đây sẽ được <strong>tự động chèn vào giữa</strong> bức thư được thiết kế sẵn trên Brevo. Bạn có thể chỉnh sửa lại câu từ trước khi gửi.
      </p>

      <el-input
        v-model="previewData.aiMessage"
        type="textarea"
        :rows="5"
        placeholder="Nội dung thư AI sinh ra..."
        class="custom-textarea"
      />
    </div>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">Hủy</el-button>
      
      <el-button
        type="primary"
        :icon="Promotion"
        :disabled="!previewData.aiMessage"
        :loading="sending"
        @click="handleSend"
      >
        Bắn Email qua Brevo
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-in-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(5px); }
  to { opacity: 1; transform: translateY(0); }
}
:deep(.custom-textarea .el-textarea__inner) {
  border-radius: 8px;
  border-color: #c7d2fe;
  font-size: 15px;
  line-height: 1.6;
  color: #1e293b;
  box-shadow: inset 0 2px 4px 0 rgb(0 0 0 / 0.02);
}
:deep(.custom-textarea .el-textarea__inner:focus) {
  border-color: #6366f1;
  box-shadow: 0 0 0 1px #6366f1;
}
</style>