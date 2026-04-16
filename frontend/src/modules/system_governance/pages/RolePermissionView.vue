<template>
  <div class="page-container bg-slate-50 min-h-screen p-8">
    <div class="page-header flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Phân quyền Hệ thống</h1>
        <p class="text-slate-500 text-sm mt-1">
          Cấu hình quyền hạn chi tiết cho các vị trí vận hành.
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-12 gap-6">
      <div class="md:col-span-4 lg:col-span-3">
        <BaseCard
          class="border-none shadow-sm p-4 h-full bg-white flex flex-col min-h-[600px]"
        >
          <div
            class="mb-4 pb-3 border-b border-slate-100 flex justify-between items-center"
          >
            <span class="font-bold text-slate-700 text-sm uppercase"
              >Danh sách Vai trò</span
            >
          </div>

          <div
            v-if="store.roles && store.roles.length > 0"
            class="flex flex-col gap-2 flex-1 overflow-y-auto pr-2 custom-scrollbar"
          >
            <div
              v-for="role in store.roles"
              :key="role.id"
              @click="handleRoleClick(role)"
              class="flex items-center p-3 rounded-xl cursor-pointer transition-all border border-transparent hover:bg-slate-50"
              :class="
                selectedRoleId === role.id ? 'bg-blue-50 border-blue-200' : ''
              "
            >
              <div
                class="w-10 h-10 rounded-full flex items-center justify-center shrink-0 mr-3 transition-colors"
                :class="
                  selectedRoleId === role.id
                    ? 'bg-blue-500 text-white'
                    : 'bg-slate-100 text-slate-500'
                "
              >
                <User class="w-5 h-5" />
              </div>
              <div class="flex-1 min-w-0">
                <div
                  class="font-semibold text-[13px] truncate transition-colors"
                  :class="
                    selectedRoleId === role.id
                      ? 'text-blue-700'
                      : 'text-slate-700'
                  "
                >
                  {{ role.name }}
                </div>
                <div class="text-[11px] text-slate-400 truncate">
                  {{ role.description || "Không có mô tả" }}
                </div>
              </div>
              <ChevronRight
                class="w-4 h-4 transition-colors"
                :class="
                  selectedRoleId === role.id
                    ? 'text-blue-500'
                    : 'text-slate-300'
                "
              />
            </div>
          </div>

          <BaseEmptyState
            v-else
            title="Chưa có vai trò nào"
            description="Hệ thống chưa có vai trò nào được cấu hình."
            class="my-10"
          />
        </BaseCard>
      </div>

      <div class="md:col-span-8 lg:col-span-9">
        <BaseCard
          class="border-none shadow-sm p-0 bg-white"
          v-loading="loadingPerms"
        >
          <div
            class="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50/50"
          >
            <div class="flex items-center gap-3">
              <span class="text-sm font-medium text-slate-500"
                >Đang chỉnh sửa:</span
              >
              <BaseBadge
                variant="primary"
                class="text-sm px-3 py-1 shadow-sm border border-blue-200"
              >
                {{ selectedRoleName || "Chưa chọn" }}
              </BaseBadge>
              <BaseBadge v-if="isDirty" variant="warning" class="text-xs"
                >Chưa lưu thay đổi</BaseBadge
              >
            </div>

            <BaseButton
              variant="primary"
              @click="savePermissions"
              :loading="saving"
              :disabled="!selectedRoleId || !isDirty"
              class="shadow-md shadow-blue-500/20 ml-2"
            >
              Lưu thay đổi
            </BaseButton>
          </div>

          <div v-if="localGroups.length > 0" class="p-6">
            <el-collapse v-model="activeNames" class="custom-collapse">
              <el-collapse-item
                v-for="group in localGroups"
                :key="group.group"
                :name="group.group"
              >
                <template #title>
                  <div
                    class="flex items-center text-[14px] font-bold text-slate-700 w-full"
                  >
                    <Folder class="w-4 h-4 mr-2 text-indigo-500" />
                    {{ group.group }}
                    <BaseBadge
                      variant="secondary"
                      size="sm"
                      class="ml-3 font-mono"
                    >
                      {{ group.permissions.length }} quyền
                    </BaseBadge>
                  </div>
                </template>

                <div
                  class="flex justify-between items-center bg-blue-50/40 px-4 py-2.5 rounded-lg border border-blue-100 mb-4 mt-2"
                >
                  <span
                    class="text-[11px] text-blue-600/70 font-bold uppercase tracking-wider"
                    >Cấu hình nhóm quyền</span
                  >
                  <el-checkbox
                    :model-value="isAllGroupAssigned(group)"
                    :indeterminate="isIndeterminateGroup(group)"
                    @change="(val: any) => handleGroupCheckAll(val, group)"
                    class="!m-0 !font-bold !text-blue-700 custom-select-all"
                  >
                    Chọn tất cả nhóm
                  </el-checkbox>
                </div>

                <div
                  class="grid grid-cols-1 lg:grid-cols-2 xl:grid-cols-3 gap-4"
                >
                  <div v-for="perm in group.permissions" :key="perm.id">
                    <el-checkbox
                      v-model="perm.isAssigned"
                      border
                      class="custom-checkbox-box"
                      @change="markDirty"
                    >
                      <div class="flex flex-col whitespace-normal mt-[1px]">
                        <span
                          class="text-[13px] font-semibold text-slate-700 leading-snug mb-1"
                          >{{ perm.name }}</span
                        >
                        <span
                          class="text-[10px] text-slate-400 font-mono leading-none"
                          >{{ perm.code }}</span
                        >
                      </div>
                    </el-checkbox>
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>
          </div>

          <div v-else class="py-32 flex justify-center">
            <BaseEmptyState
              variant="search"
              title="Vui lòng chọn Vai trò"
              description="Click vào một vai trò ở danh sách bên trái để cấu hình quyền hạn."
            />
          </div>
        </BaseCard>
      </div>
    </div>

    <BaseDialog
      :isOpen="showConfirmDiscard"
      title="Cảnh báo thay đổi chưa lưu"
      description="Bạn đang có những thay đổi phân quyền chưa được lưu. Nếu chuyển sang vai trò khác, các thao tác vừa rồi sẽ bị hủy bỏ. Bạn có chắc chắn muốn chuyển không?"
      confirmText="Bỏ qua thay đổi"
      cancelText="Ở lại"
      @confirm="confirmDiscard"
      @cancel="showConfirmDiscard = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useSuperAdminStore } from "@/modules/system_governance/stores/super-admin.store";
import { User, ChevronRight, Folder } from "lucide-vue-next";
import { ElMessage } from "element-plus";

// Base Components
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";
import BaseEmptyState from "@/shared/components/base/BaseEmptyState.vue";
import BaseDialog from "@/shared/components/base/BaseDialog.vue";

// --- TYPESCRIPT INTERFACES ---
interface Permission {
  id: number;
  name: string;
  code: string;
  isAssigned: boolean;
}

interface PermissionGroup {
  group: string;
  permissions: Permission[];
}

interface Role {
  id: number;
  name: string;
  description: string;
}

// --- STATE ---
const store = useSuperAdminStore();
const selectedRoleId = ref<number | null>(null);
const selectedRoleName = ref<string>("");
const loadingPerms = ref(false);
const saving = ref(false);
const activeNames = ref<string[]>([]);

// Biến local clone từ Store
const localGroups = ref<PermissionGroup[]>([]);
const isDirty = ref(false);

// State cho Dialog
const showConfirmDiscard = ref(false);
const pendingRoleToSelect = ref<Role | null>(null);

// --- LIFECYCLE ---
onMounted(async () => {
  await store.fetchRoles();
  if (store.roles && store.roles.length > 0) {
    const defaultRole = store.roles[0];
    executeSelectRole(defaultRole as Role);
  }
});

// --- LOGIC ---
const handleRoleClick = (role: any) => {
  if (selectedRoleId.value === role.id) return;

  if (isDirty.value) {
    pendingRoleToSelect.value = role;
    showConfirmDiscard.value = true;
  } else {
    executeSelectRole(role);
  }
};

const confirmDiscard = () => {
  showConfirmDiscard.value = false;
  if (pendingRoleToSelect.value) {
    executeSelectRole(pendingRoleToSelect.value);
    pendingRoleToSelect.value = null;
  }
};

const executeSelectRole = async (role: Role) => {
  selectedRoleId.value = role.id;
  loadingPerms.value = true;
  isDirty.value = false;
  localGroups.value = [];
  selectedRoleName.value = "Đang tải...";

  try {
    await store.fetchPermissionsByRole(role.id);
    selectedRoleName.value = role.name;
    localGroups.value = JSON.parse(JSON.stringify(store.permissionGroups));
    activeNames.value = localGroups.value.map((g) => g.group);
  } catch (e) {
    ElMessage.error("Có lỗi xảy ra khi tải quyền hạn của vai trò này.");
    selectedRoleName.value = "Lỗi tải dữ liệu";
  } finally {
    loadingPerms.value = false;
  }
};

const markDirty = () => {
  isDirty.value = true;
};

// --- LOGIC CHỌN TẤT CẢ TỪNG NHÓM ---
const isAllGroupAssigned = (group: PermissionGroup) => {
  if (!group.permissions || group.permissions.length === 0) return false;
  return group.permissions.every((p) => p.isAssigned);
};

const isIndeterminateGroup = (group: PermissionGroup) => {
  if (!group.permissions || group.permissions.length === 0) return false;
  const checkedCount = group.permissions.filter((p) => p.isAssigned).length;
  return checkedCount > 0 && checkedCount < group.permissions.length;
};

const handleGroupCheckAll = (val: any, group: PermissionGroup) => {
  const isChecked = !!val;
  group.permissions.forEach((p) => {
    p.isAssigned = isChecked;
  });
  markDirty();
};

const savePermissions = async () => {
  if (!selectedRoleId.value) return;
  saving.value = true;

  const selectedIds: number[] = [];
  localGroups.value.forEach((group) => {
    group.permissions.forEach((p) => {
      if (p.isAssigned) selectedIds.push(p.id);
    });
  });

  try {
    await store.updateRolePermissions(selectedRoleId.value, selectedIds);
    ElMessage.success("Cập nhật phân quyền thành công!");
    isDirty.value = false;
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi lưu phân quyền. Vui lòng thử lại.");
  } finally {
    saving.value = false;
  }
};
</script>

<style scoped>
/* Style riêng cho nút Chọn tất cả để đè màu xanh */
:deep(.custom-select-all .el-checkbox__label) {
  color: #1d4ed8 !important; /* blue-700 */
}

/* CSS cho khối checkbox quyền hạn */
:deep(.custom-checkbox-box) {
  width: 100%;
  height: auto !important;
  min-height: 72px;
  margin-right: 0 !important;
  display: flex !important;
  align-items: flex-start !important;
  padding: 14px 16px !important;
  border-radius: 8px;
  transition: all 0.2s ease;
  background-color: white;
}

:deep(.custom-checkbox-box.is-checked) {
  background-color: #f0f9ff;
  border-color: #3b82f6;
}

:deep(.custom-checkbox-box .el-checkbox__input) {
  margin-top: 1px;
}

:deep(.custom-checkbox-box .el-checkbox__label) {
  padding-left: 12px;
  width: calc(100% - 20px);
  line-height: normal;
  white-space: normal;
}

/* Custom Collapse của Element Plus */
:deep(.custom-collapse) {
  border-top: none;
  border-bottom: none;
}
:deep(.custom-collapse .el-collapse-item__header) {
  background-color: #f8fafc;
  padding: 0 16px;
  border-radius: 8px;
  margin-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
  height: 52px;
  transition: background-color 0.2s;
}
:deep(.custom-collapse .el-collapse-item__header:hover) {
  background-color: #f1f5f9;
}
:deep(.custom-collapse .el-collapse-item__wrap) {
  border-bottom: none;
  padding-bottom: 12px;
}
:deep(.custom-collapse .el-collapse-item__content) {
  padding-bottom: 12px;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 4px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #cbd5e1;
}
</style>
