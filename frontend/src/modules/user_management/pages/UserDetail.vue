<script setup lang="ts">
import { onMounted, computed, h } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  ElTag,
  ElSkeleton,
  ElTimeline,
  ElTimelineItem,
  ElMessage,
  ElMessageBox,
} from "element-plus";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import { useAdminStore } from "@/modules/user_management/admin.store";
import { storeToRefs } from "pinia";

const route = useRoute();
const router = useRouter();
const userId = Number(route.params.id);

const adminStore = useAdminStore();
const { userDetail, auditLogs, isLoading } = storeToRefs(adminStore);

onMounted(async () => {
  if (userId) {
    adminStore.fetchUserDetail(userId);
    adminStore.fetchAuditLogs(userId);
  }
});

const isTargetSuperAdmin = computed(() => {
  if (!userDetail.value || !userDetail.value.roles) return false;
  return userDetail.value.roles.some(
    (r: any) =>
      r === "SUPER_ADMIN" ||
      r.roleCode === "SUPER_ADMIN" ||
      r.name === "SUPER_ADMIN",
  );
});

const toggleStatus = async () => {
  if (!userDetail.value) return;

  const currentStatus = (userDetail.value.status || "").toUpperCase();
  const newStatus = currentStatus === "ACTIVE" ? "SUSPENDED" : "ACTIVE";
  const action = newStatus === "ACTIVE" ? "Mở khóa" : "Khóa";

  try {
    await ElMessageBox.confirm(
      `Bạn có chắc muốn ${action} tài khoản này?`,
      "Xác nhận",
      {
        type: newStatus === "ACTIVE" ? "success" : "warning",
      },
    );

    const statusPayload = newStatus.toLowerCase() as "active" | "suspended";
    await adminStore.updateUserStatus(userId, statusPayload);
  } catch {}
};

const formatJson = (str: string) => {
  try {
    return JSON.stringify(JSON.parse(str), null, 2);
  } catch {
    return str;
  }
};
</script>

<template>
  <div class="p-6 max-w-6xl mx-auto space-y-6">
    <div class="flex justify-between items-center">
      <div class="flex items-center gap-4">
        <BaseButton variant="outline" size="icon" @click="router.back()"
          >←</BaseButton
        >
        <h1 class="text-2xl font-bold tracking-tight">Chi tiết người dùng</h1>
      </div>

      <div v-if="userDetail">
        <ElTag
          v-if="isTargetSuperAdmin"
          type="info"
          effect="plain"
          class="!text-gray-500 !border-gray-300 font-medium px-4 py-2"
        >
          🔒 Tài khoản Hệ thống (Không thể khóa)
        </ElTag>

        <template v-else>
          <BaseButton
            v-if="userDetail.status === 'ACTIVE'"
            @click="toggleStatus"
            v-permission="'USER_UPDATE'"
            class="!bg-red-50 !text-red-600 border-red-200"
          >
            Khóa tài khoản
          </BaseButton>
          <BaseButton
            v-else
            @click="toggleStatus"
            v-permission="'USER_UPDATE'"
            class="!bg-green-600 text-white"
          >
            Mở khóa tài khoản
          </BaseButton>
        </template>
      </div>
    </div>

    <div v-if="isLoading" class="p-10 bg-white rounded-lg">
      <ElSkeleton :rows="5" animated />
    </div>

    <div v-else-if="userDetail" class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div
        class="lg:col-span-1 bg-white p-6 rounded-lg shadow-sm border h-fit space-y-6"
      >
        <div class="flex flex-col items-center text-center">
          <img
            :src="
              userDetail.avatar ||
              `https://ui-avatars.com/api/?name=${userDetail.fullName}`
            "
            class="w-24 h-24 rounded-full mb-4 border-4 border-gray-50"
          />
          <h2 class="text-xl font-bold text-gray-900">
            {{ userDetail.fullName }}
          </h2>
          <p class="text-gray-500">{{ userDetail.email }}</p>
          <div class="mt-3">
            <ElTag
              :type="userDetail.status === 'ACTIVE' ? 'success' : 'danger'"
              effect="dark"
              class="uppercase"
            >
              {{ userDetail.status }}
            </ElTag>
          </div>
        </div>

        <div class="space-y-4 pt-4 border-t">
          <div>
            <span class="text-xs text-gray-500 uppercase font-bold"
              >Số điện thoại</span
            >
            <p class="font-medium">{{ userDetail.phone || "Chưa cập nhật" }}</p>
          </div>
          <div>
            <span class="text-xs text-gray-500 uppercase font-bold"
              >Vai trò</span
            >
            <div class="flex gap-1 mt-1 flex-wrap">
              <ElTag v-for="r in userDetail.roles" :key="r.id" size="small">{{
                r.name || r
              }}</ElTag>
            </div>
          </div>
        </div>
      </div>

      <div class="lg:col-span-2 bg-white p-6 rounded-lg shadow-sm border">
        <h3 class="font-bold text-lg mb-6 flex items-center gap-2">
          📜 Nhật ký hoạt động
        </h3>

        <div
          v-if="auditLogs.length === 0"
          class="text-center text-gray-400 py-10"
        >
          Chưa có lịch sử hoạt động
        </div>

        <ElTimeline v-else>
          <ElTimelineItem
            v-for="log in auditLogs"
            :key="log.id"
            :timestamp="new Date(log.createdAt).toLocaleString('vi-VN')"
            placement="top"
          >
            <div class="bg-gray-50 p-3 rounded border border-gray-100">
              <p class="font-bold text-gray-800 text-sm mb-1">
                {{ log.action }}
              </p>
              <p class="text-xs text-gray-500 mb-2">
                IP: {{ log.ipAddress || "Unknown" }}
              </p>
              <pre
                v-if="log.details"
                class="text-[10px] bg-gray-900 text-green-400 p-2 rounded overflow-x-auto"
                >{{ formatJson(log.details) }}</pre
              >
            </div>
          </ElTimelineItem>
        </ElTimeline>
      </div>
    </div>
  </div>
</template>
