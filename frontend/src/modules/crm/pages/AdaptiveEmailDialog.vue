<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Promotion, MagicStick } from "@element-plus/icons-vue";
import { useCrmStore } from "@/modules/crm/stores/crm-adaptive.store";
import type { SendEmailPayload } from "@/modules/crm/models/crm-adaptive.model";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const props = defineProps<{ modelValue: boolean; leadId: number }>();
const emit = defineEmits(["update:modelValue", "sent"]);

const crmStore = useCrmStore();
const authStore = useAuthStore();

const selectedTemplate = ref<number | null>(null);
const loadingPreview = ref(false);
const sending = ref(false);

const previewData = ref({ subject: "", content: "", appliedTone: "" });

// 🛠️ ĐÃ XÓA MOCK. Lấy dữ liệu thực từ Store
const templates = computed(() => crmStore.templates);

watch(
  () => props.modelValue,
  async (isOpen) => {
    if (isOpen) {
      selectedTemplate.value = null;
      previewData.value = { subject: "", content: "", appliedTone: "" };     
      const currentDiscType = crmStore.discData?.discType; 
      await crmStore.fetchTemplates(currentDiscType); 
    }
  },
);

const handlePreview = async () => {
  if (!selectedTemplate.value) return;
  loadingPreview.value = true;
  try {
    const result = await crmStore.previewEmail(
      props.leadId,
      selectedTemplate.value,
    );
    if (result) {
      previewData.value.subject = result.previewSubject;
      previewData.value.content = result.previewContent;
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
      customContent: previewData.value.content,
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
      <label class="font-bold text-sm mb-2 block"
        >Chọn Mẫu Email (Template)</label
      >
      <div class="flex gap-2">
        <el-select
          v-model="selectedTemplate"
          placeholder="-- Chọn mẫu --"
          class="flex-1"
        >
          <el-option
            v-for="t in templates"
            :key="t.id"
            :label="t.name"
            :value="t.id"
          />
        </el-select>
        <el-button
          v-if="authStore.hasPermission('CRM_LEAD_UPDATE')"
          type="primary"
          plain
          :icon="MagicStick"
          @click="handlePreview"
          :disabled="!selectedTemplate"
          :loading="loadingPreview"
        >
          AI Soạn thảo
        </el-button>
      </div>
    </div>

    <div
      v-if="previewData.content"
      class="bg-slate-50 border p-4 rounded-lg animate-fade-in"
    >
      <div class="flex justify-between items-center mb-3 border-b pb-2">
        <span class="text-xs font-bold text-slate-500 uppercase"
          >Bản xem trước (Preview)</span
        >
        <el-tag size="small" type="success"
          >Áp dụng Tone Nhóm {{ previewData.appliedTone }}</el-tag
        >
      </div>
      <el-input
        v-model="previewData.subject"
        placeholder="Tiêu đề"
        class="mb-3 font-bold"
      />
      <el-input
        v-model="previewData.content"
        type="textarea"
        :rows="8"
        placeholder="Nội dung thư..."
      />
    </div>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">Hủy</el-button>
      <el-button
        v-if="authStore.hasPermission('CRM_LEAD_UPDATE')"
        type="primary"
        :icon="Promotion"
        :disabled="!previewData.content"
        :loading="sending"
        @click="handleSend"
      >
        Gửi Email
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-in-out;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
