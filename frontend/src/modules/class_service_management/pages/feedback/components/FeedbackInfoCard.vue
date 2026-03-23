<script setup lang="ts">
import { reactive, watch } from "vue";
import { Save, Info } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseSelect from "@/shared/components/base/BaseSelect.vue";
import type { FeedbackForm } from "../../../services/feedback.service";

const props = defineProps<{ modelValue: FeedbackForm; loading?: boolean; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: FeedbackForm): void; (e: 'save'): void; }>();

// Dùng reactive để tránh mutate props trực tiếp
const form = reactive({ ...props.modelValue });

watch(() => props.modelValue, (val) => Object.assign(form, val));
watch(form, (val) => emit('update:modelValue', val));
</script>

<template>
  <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-200 h-fit space-y-6 border-l-4 border-l-indigo-500">
    <div class="flex items-center justify-between border-b border-gray-100 pb-4">
        <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2">
            <Info class="w-5 h-5 text-indigo-500" /> Thông tin chung
        </h2>
        <BaseButton v-permission="'FEEDBACK_FORM_UPDATE'" size="sm" variant="default" @click="emit('save')" :loading="loading" class="!bg-indigo-600 hover:!bg-indigo-700 shadow-md">
            <Save class="w-4 h-4 mr-1" /> Lưu
        </BaseButton>
    </div>
    
    <div class="space-y-5">
      <BaseInput v-model="form.code" label="Mã Form" disabled class="bg-gray-50 text-gray-500" />
      <BaseInput v-model="form.name" label="Tên Form hiển thị" placeholder="Nhập tên form..." />
      <BaseSelect v-model="form.appliesTo" label="Loại hình áp dụng">
        <option value="PUBLIC_CLASS">Lớp đại trà</option>
        <option value="COACHING_1_1">Coaching 1:1</option>
        <option value="WORKSHOP">Workshop</option>
      </BaseSelect>
      
      <div class="p-3 bg-blue-50 rounded-lg border border-blue-100 flex gap-3 items-start">
         <div class="mt-1 w-1.5 h-1.5 rounded-full bg-blue-500 shrink-0"></div>
         <span class="text-xs text-blue-700">Mã Form là duy nhất và không thể thay đổi sau khi tạo để đảm bảo tính toàn vẹn dữ liệu.</span>
      </div>
    </div>
  </div>
</template>