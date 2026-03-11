<template>
  <div class="w-full">
    
    <label class="block text-sm font-medium text-gray-700 mb-2 flex items-center gap-1">
      <el-icon><DocumentChecked /></el-icon>
      Form Đánh Giá (Feedback)
      <el-tooltip
        content="Học viên sẽ nhận được form này để đánh giá chất lượng sau khi học xong"
        placement="top"
      >
        <el-icon class="text-gray-400 cursor-pointer ml-1"><InfoFilled /></el-icon>
      </el-tooltip>
    </label>
    
    <el-select
      v-model="selectedValue"
      placeholder="--Nhập/Chọn Form Đánh Giá --"
      clearable
      filterable
      :disabled="disabled"
      class="w-full"
      @change="handleChange"
    >
      <el-option
        v-for="item in formOptions"
        :key="item.id"
        :label="`${item.name} (${item.code})`"
        :value="item.id"
      >
        <div class="flex justify-between w-full">
          <span style="font-weight: 500">{{ item.name }}</span>
          <span style="color: #8492a6; font-size: 13px">{{ item.code }}</span>
        </div>
      </el-option>
    </el-select>

  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from "vue";
import request from "@/shared/services/request";

const props = defineProps({
  modelValue: { type: Number, default: null },
  disabled: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue"]);
const selectedValue = ref(props.modelValue);
const formOptions = ref<any[]>([]);

watch(
  () => props.modelValue,
  (newVal) => {
    selectedValue.value = newVal;
  },
);

const handleChange = (val: any) => {
  emit("update:modelValue", val);
};

const fetchForms = async () => {
  try {
    // 🚨 Chú ý URL ở đây! Chút nữa mình sẽ debug nó ở Bước 2
    const res = await request.get("/admin/feedback-forms", {
      params: {
        isActive: true,
        page: 1,
        limit: 100,
      },
    });
    formOptions.value =
      res.data?.data?.content ||
      res.data?.data ||
      res.result?.content ||
      res.result ||
      [];
  } catch (error) {
    console.error("Lỗi tải danh sách Form Feedback:", error);
  }
};

onMounted(() => {
  fetchForms();
});
</script>
