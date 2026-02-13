<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage, ElDialog } from 'element-plus';
import BaseButton from '@/shared/components/base/BaseButton.vue';
// Import Store
import { useAdminStore } from '@/modules/user_management/stores/admin.store';

const props = defineProps<{ modelValue: boolean }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; (e: 'success'): void; }>();

const adminStore = useAdminStore();
const email = ref('');
const loading = ref(false);

const handleSubmit = async () => {
  // 1. Validate Rỗng
  if (!email.value) {
    ElMessage.warning("Vui lòng nhập địa chỉ email");
    return;
  }

  // 2. Validate Regex Email (KHÔI PHỤC)
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email.value)) {
    ElMessage.warning("Địa chỉ email không đúng định dạng");
    return;
  }

  // 3. Gọi Store
  loading.value = true;
  const success = await adminStore.createOfficeAdmin(email.value);
  loading.value = false;

  if (success) {
    emit('update:modelValue', false);
    emit('success');
    email.value = ''; // Reset form
  }
};
</script>

<template>
  <ElDialog :model-value="modelValue" @update:model-value="val => emit('update:modelValue', val)"
    title="Thiết lập Admin Mới" width="450px" append-to-body>

    <div class="space-y-5 py-2">
      <div class="bg-blue-50 p-4 rounded-lg text-sm text-blue-800 border border-blue-200 flex gap-3">
        <span class="text-xl">ℹ️</span>
        <div>
          <strong>Lưu ý quan trọng:</strong><br>
          Hệ thống chỉ cho phép duy nhất <strong>01 Office Admin</strong> hoạt động.
          Khi bạn thêm người mới, tài khoản Admin hiện tại sẽ bị mất quyền hoặc bị khóa tự động.
        </div>
      </div>

      <div>
        <label class="block text-sm font-bold text-gray-700 mb-1.5">Email Admin mới <span
            class="text-red-500">*</span></label>
        <input v-model="email" type="email" placeholder="admin.new@domain.com"
          class="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
          @keyup.enter="handleSubmit" />
      </div>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3 pt-2">
        <BaseButton variant="ghost" @click="emit('update:modelValue', false)">Hủy bỏ</BaseButton>
        <BaseButton @click="handleSubmit" :loading="loading" class="!bg-blue-600 text-white shadow-md">
          Xác nhận thiết lập
        </BaseButton>
      </div>
    </template>
  </ElDialog>
</template>