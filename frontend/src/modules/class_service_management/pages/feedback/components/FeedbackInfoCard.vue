<script setup lang="ts">
import { reactive, watch, ref, onMounted, computed } from "vue";
import { Save, Info } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import type { FeedbackForm } from "../../../services/feedback.service";
import { FeedbackResultService } from "../../../services/feedback-result.service"; 

const props = defineProps<{ modelValue: FeedbackForm; loading?: boolean; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: FeedbackForm): void; (e: 'save'): void; }>();

const form = reactive({ ...props.modelValue });

const appliesToOptions = ref<any[]>([]);

const fetchOptions = async () => {
  try {
    const res: any = await FeedbackResultService.getAppliesToOptions(); 
    if (res.code === 1000 || res.code === 200) {
      appliesToOptions.value = res.result;
    }
  } catch (e) {
    console.error("Lỗi lấy danh sách Loại hình áp dụng", e);
  }
};

onMounted(() => {
  fetchOptions();
});

watch(() => props.modelValue, (val) => Object.assign(form, val));
watch(form, (val) => emit('update:modelValue', val));

// 🔥 TÍNH TOÁN TÊN HIỂN THỊ CỦA LOẠI HÌNH
// Nếu tìm thấy trong danh sách API thì hiện Tên tiếng Việt, không thì hiện Mã gốc
const appliesToDisplay = computed(() => {
  const option = appliesToOptions.value.find(opt => opt.value === form.appliesTo);
  return option ? option.label : (form.appliesTo || 'Đang tải...');
});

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
      
      <BaseInput 
        :model-value="appliesToDisplay" 
        label="Loại hình áp dụng" 
        disabled 
        class="bg-gray-50 text-gray-700 font-medium" 
      />
      
      <div class="p-3 bg-blue-50 rounded-lg border border-blue-100 flex gap-3 items-start">
         <div class="mt-1 w-1.5 h-1.5 rounded-full bg-blue-500 shrink-0"></div>
         <span class="text-xs text-blue-700">Mã và Loại hình của Form đã được thiết lập lúc tạo mới và không thể thay đổi để đảm bảo dữ liệu đánh giá không bị sai lệch.</span>
      </div>
    </div>
  </div>
</template>