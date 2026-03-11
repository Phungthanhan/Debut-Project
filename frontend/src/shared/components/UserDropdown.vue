<script setup lang="ts">
import { computed } from "vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useRouter } from "vue-router";
// 🔥 Thay LogOut bằng SwitchButton
import { 
  User as UserIcon, SwitchButton, Monitor, Setting, CaretBottom 
} from "@element-plus/icons-vue";

const authStore = useAuthStore();
const router = useRouter();

const userAvatar = computed(() => authStore.user?.profile?.avatar || "");
const userName = computed(() => authStore.user?.fullName || "Người dùng");

const userRoles = computed(() => authStore.user?.roles || []);
const isInternal = computed(() => userRoles.value.some(r => ["SUPER_ADMIN", "INSTRUCTOR", "ADMIN"].includes(r)));

const handleCommand = async (command: string) => {
  if (command === "logout") {
    await authStore.logout();
    router.push("/auth/login");
  } else {
    router.push(command);
  }
};
</script>

<template>
  <el-dropdown trigger="click" @command="handleCommand" placement="bottom-end">
    <div class="user-trigger">
      <el-avatar :size="34" :src="userAvatar" class="avatar-border">
        <el-icon><UserIcon /></el-icon>
      </el-avatar>
      <div class="user-info hidden-xs-only">
        <span class="user-name">{{ userName }}</span>
        <el-icon class="caret"><CaretBottom /></el-icon>
      </div>
    </div>

    <template #dropdown>
      <el-dropdown-menu class="custom-dropdown">
        <div class="dropdown-user-header">
          <p class="header-name">{{ userName }}</p>
          <p class="header-email">{{ authStore.user?.email }}</p>
        </div>

        <el-dropdown-item command="/profile" :icon="UserIcon">Hồ sơ cá nhân</el-dropdown-item>
        <el-dropdown-item command="/enrollment/my-learning" :icon="Monitor">Lớp học của tôi</el-dropdown-item>
        
        <template v-if="isInternal">
          <el-dropdown-item divided command="/super-admin/dashboard" :icon="Setting">
            Quản trị hệ thống
          </el-dropdown-item>
        </template>

        <el-dropdown-item divided command="logout" class="logout-btn" :icon="SwitchButton">
          Đăng xuất
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<style scoped>
.user-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 20px;
  transition: all 0.3s;
  background-color: var(--el-fill-color-lighter);
}
.user-trigger:hover { background-color: var(--el-fill-color); }
.user-name { font-weight: 600; font-size: 14px; color: var(--el-text-color-primary); }
.caret { font-size: 12px; color: var(--el-text-color-secondary); margin-top: 2px; }
.avatar-border { border: 2px solid #fff; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.dropdown-user-header { padding: 12px 16px; border-bottom: 1px solid var(--el-border-color-lighter); margin-bottom: 5px; min-width: 180px; }
.header-name { font-weight: bold; margin-bottom: 2px; font-size: 14px; }
.header-email { font-size: 12px; color: var(--el-text-color-secondary); }
.logout-btn { color: var(--el-color-danger) !important; }
</style>