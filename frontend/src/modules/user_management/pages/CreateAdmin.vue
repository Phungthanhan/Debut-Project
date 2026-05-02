<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import { useAdminStore } from "@/modules/user_management/admin.store";

const router = useRouter();
const adminStore = useAdminStore();
const email = ref("");
const loading = ref(false);

const handleSubmit = async () => {
  if (!email.value) {
    ElMessage.warning("Vui lòng nhập địa chỉ email");
    return;
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email.value)) {
    ElMessage.warning("Địa chỉ email không đúng định dạng");
    return;
  }

  loading.value = true;
  const success = await adminStore.createOfficeAdmin(email.value);
  loading.value = false;

  if (success) {
    ElMessage.success("Thiết lập Admin thành công");
    router.push("/admin/users"); // 🛠️ Chuyển hướng về trang danh sách
    email.value = "";
  }
};
</script>

<template>
  <div class="p-6 flex justify-center items-start min-h-full">
    <div
      class="bg-white rounded-xl shadow-lg border border-gray-100 w-full max-w-[500px] overflow-hidden"
    >
      <div
        class="px-6 py-4 border-b border-gray-50 flex justify-between items-center"
      >
        <h3 class="text-lg font-bold text-gray-900">Thiết lập Admin Mới</h3>
        <button
          @click="router.back()"
          class="text-gray-400 hover:text-gray-600"
        >
          ✕
        </button>
      </div>

      <div class="p-6 space-y-5">
        <div
          class="bg-blue-50 p-4 rounded-lg text-sm text-blue-800 border border-blue-200 flex gap-3"
        >
          <span class="text-xl">ℹ️</span>
          <div>
            <strong>Lưu ý quan trọng:</strong><br />
            Hệ thống chỉ cho phép duy nhất <strong>01 Office Admin</strong> hoạt
            động. Tài khoản Admin cũ sẽ bị thay thế.
          </div>
        </div>

        <div>
          <label class="block text-sm font-bold text-gray-700 mb-1.5"
            >Email Office Admin mới <span class="text-red-500">*</span></label
          >
          <input
            v-model="email"
            type="email"
            placeholder="admin.new@domain.com"
            class="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
            @keyup.enter="handleSubmit"
          />
        </div>
      </div>

      <div class="px-6 py-4 bg-gray-50 flex justify-end gap-3">
        <BaseButton variant="ghost" @click="router.back()">Hủy bỏ</BaseButton>
        <BaseButton
          @click="handleSubmit"
          :loading="loading"
          class="!bg-blue-600 text-white shadow-md"
        >
          Xác nhận thiết lập
        </BaseButton>
      </div>
    </div>
  </div>
</template>
