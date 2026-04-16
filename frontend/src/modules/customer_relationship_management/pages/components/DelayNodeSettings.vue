<template>
  <div class="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
    <div class="flex items-center gap-3 mb-4 border-b border-slate-100 pb-3">
      <div class="w-10 h-10 rounded-xl bg-amber-50 flex items-center justify-center text-amber-500">
        <el-icon class="text-xl"><Timer /></el-icon>
      </div>
      <div>
        <h3 class="font-black text-slate-800">Cấu hình thời gian chờ (Delay)</h3>
        <p class="text-xs text-slate-500">Giữ chân khách hàng một thời gian trước khi thực hiện bước tiếp theo</p>
      </div>
    </div>

    <el-form label-position="top">
      <el-form-item label="Thực hiện hành động tiếp theo sau khoảng:" required>
        <div class="flex gap-3 w-full">
          <el-input-number 
            v-model="nodeConfig.duration" 
            :min="1" 
            class="!w-1/2 !rounded-xl" 
            controls-position="right"
          />
          
          <el-select v-model="nodeConfig.unit" class="!w-1/2 !rounded-xl">
            <el-option label="Phút (Minutes)" value="MINUTES" />
            <el-option label="Giờ (Hours)" value="HOURS" />
            <el-option label="Ngày (Days)" value="DAYS" />
          </el-select>
        </div>
      </el-form-item>

      <div class="bg-indigo-50 border border-indigo-100 rounded-xl p-3 flex gap-2 items-start mt-2">
        <span class="text-indigo-500 mt-0.5">💡</span>
        <p class="text-xs text-indigo-800 leading-relaxed">
          Mẹo: Nếu đây là bước đầu tiên ngay sau khi khách hàng điền Form, hãy delay khoảng <strong>15 - 30 phút</strong> để tạo cảm giác con người gửi chứ không phải máy móc tự động.
        </p>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, watch } from 'vue';
import { Timer } from '@element-plus/icons-vue';

const emit = defineEmits(['update-config']);

// JSON Config này sẽ được lưu xuống cột config_json của bảng crm_automation_nodes
const nodeConfig = reactive({
  duration: 15,
  unit: 'MINUTES'
});

// Lắng nghe thay đổi để bắn dữ liệu lên Component Cha (Flow Builder)
watch(nodeConfig, (newVal) => {
  emit('update-config', { ...newVal });
}, { deep: true });
</script>

<style scoped>
:deep(.el-input-number .el-input__wrapper), :deep(.el-select .el-input__wrapper) {
  border-radius: 0.75rem;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}
</style>