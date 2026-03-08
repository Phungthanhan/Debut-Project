<!-- frontend/src/modules/system_governance/pages/RolePermissionView.vue -->
<template>
  <div class="page-container">
    <div class="header">
      <h2>Phân quyền Hệ thống</h2>
      <p class="subtitle">
        Cấu hình quyền hạn chi tiết cho các vị trí vận hành.
      </p>
    </div>

    <el-row :gutter="24">
      <el-col :span="6">
        <el-card shadow="never" class="role-list-card">
          <div slot="header" class="clearfix">
            <span>Danh sách Vai trò</span>
            <!-- <el-button
              style="float: right; padding: 3px 0"
              type="text"
              @click="openCreateRole"
            >
              + Thêm
            </el-button> -->
          </div>
          <div class="role-menu">
            <div
              v-for="role in store.roles"
              :key="role.id"
              class="role-item"
              :class="{ active: selectedRoleId === role.id }"
              @click="selectRole(role)"
            >
              <div class="role-icon">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="role-info">
                <div class="role-name">{{ role.name }}</div>
                <div class="role-desc">{{ role.description }}</div>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="18">
        <el-card shadow="never" v-loading="loadingPerms">
          <template #header>
            <div class="card-header">
              <div>
                <span class="editing-label">Đang chỉnh sửa: </span>
                <el-tag effect="dark" size="large">{{
                  selectedRoleName
                }}</el-tag>
              </div>
              <el-button
                type="primary"
                @click="savePermissions"
                :loading="saving"
              >
                Lưu thay đổi
              </el-button>
            </div>
          </template>

          <div v-if="permissionGroups.length > 0" class="permission-container">
            <el-collapse v-model="activeNames">
              <el-collapse-item
                v-for="group in permissionGroups"
                :key="group.group"
                :name="group.group"
              >
                <template #title>
                  <div class="group-title">
                    <el-icon class="mr-2"><Folder /></el-icon>
                    {{ group.group }}
                    <el-tag size="small" type="info" round class="ml-2"
                      >{{ group.permissions.length }} quyền</el-tag
                    >
                  </div>
                </template>

                <el-row :gutter="20">
                  <el-col
                    :span="12"
                    v-for="perm in group.permissions"
                    :key="perm.id"
                    class="mb-3"
                  >
                    <el-checkbox
                      v-model="perm.isAssigned"
                      border
                      class="perm-checkbox"
                    >
                      <div class="perm-content">
                        <span class="perm-name">{{ perm.name }}</span>
                        <span class="perm-code">{{ perm.code }}</span>
                      </div>
                    </el-checkbox>
                  </el-col>
                </el-row>
              </el-collapse-item>
            </el-collapse>
          </div>
          <el-empty v-else description="Chọn một vai trò để cấu hình" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useSuperAdminStore } from '@/modules/system_governance/stores/super-admin.store';
import { UserFilled, ArrowRight, Folder } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const store = useSuperAdminStore();
const selectedRoleId = ref<number | null>(null);
const selectedRoleName = ref("");
const loadingPerms = ref(false);
const saving = ref(false);
const activeNames = ref(["Quản lý DISC", "Quản lý Hệ thống"]); // Mặc định mở các nhóm này

// Computed để lấy permissionGroups từ store
const permissionGroups = computed(() => store.permissionGroups);

onMounted(async () => {
  await store.fetchRoles();
  // Kiểm tra tồn tại trước khi chọn role mặc định 
  if (store.roles && store.roles.length > 0) {
    const defaultRole = store.roles[0];
    selectRole(defaultRole);
  }
});
const selectRole = async (role: any) => {
  selectedRoleId.value = role.id;
  selectedRoleName.value = role.name;
  loadingPerms.value = true;
  try {
    await store.fetchPermissionsByRole(role.id);
    // Tự động mở tất cả các nhóm
    activeNames.value = store.permissionGroups.map((g: any) => g.group);
  } finally {
    loadingPerms.value = false;
  }
};

const savePermissions = async () => {
  if (!selectedRoleId.value) return;
  saving.value = true;

  // Gom tất cả ID quyền đang được tích (isAssigned = true)
  const selectedIds: number[] = [];
  store.permissionGroups.forEach((group: any) => {
    group.permissions.forEach((p: any) => {
      if (p.isAssigned) selectedIds.push(p.id);
    });
  });

  try {
    await store.updateRolePermissions(selectedRoleId.value, selectedIds);
  } finally {
    saving.value = false;
  }
};

// const openCreateRole = () => {
//   ElMessage.info("Tính năng thêm Role đang phát triển");
// };
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}
.header {
  margin-bottom: 24px;
}
.subtitle {
  color: #64748b;
  margin-top: 5px;
}

/* Role List Styling */
.role-menu {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.role-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}
.role-item:hover {
  background: #f1f5f9;
}
.role-item.active {
  background: #eff6ff;
  border-color: #3b82f6;
}
.role-icon {
  width: 36px;
  height: 36px;
  background: #e0f2fe;
  color: #0284c7;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}
.role-info {
  flex: 1;
}
.role-name {
  font-weight: 600;
  color: #1e293b;
  font-size: 14px;
}
.role-desc {
  font-size: 12px;
  color: #64748b;
}
.arrow-icon {
  color: #cbd5e1;
}
.role-item.active .arrow-icon {
  color: #3b82f6;
}

/* Permission Content Styling */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.group-title {
  font-weight: 600;
  font-size: 15px;
  display: flex;
  align-items: center;
}

.perm-checkbox {
  width: 100%;
  height: auto;
  padding: 10px;
  margin-bottom: 0px !important;
  display: flex;
  white-space: normal; /* Cho phép xuống dòng */
}
.perm-content {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}
.perm-name {
  font-weight: 500;
  color: #334155;
}
.perm-code {
  font-size: 11px;
  color: #94a3b8;
  font-family: monospace;
}

:deep(.el-collapse-item__header) {
  background-color: #f8fafc;
  padding-left: 16px;
  border-radius: 6px;
}
:deep(.el-collapse-item__content) {
  padding: 16px;
}
.mb-3 {
  margin-bottom: 12px;
}
</style>
