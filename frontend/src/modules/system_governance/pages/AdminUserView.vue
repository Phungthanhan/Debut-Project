<!-- frontend/src/modules/system_governance/pages/AdminUserView.vue -->
<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h1 class="page-title">Quản trị viên & Nhân sự</h1>
        <p class="page-subtitle">
          Quản lý danh sách và quyền truy cập hệ thống.
        </p>
      </div>
      <!-- <el-button type="primary" size="large" @click="openInviteModal">
        <el-icon class="mr-2"><Plus /></el-icon> Mời Nhân sự
      </el-button> -->
    </div>

    <el-card shadow="never" class="table-card">
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="Tìm kiếm theo tên hoặc email..."
          prefix-icon="Search"
          style="width: 300px"
          @keyup.enter="handleSearch"
          clearable
          @clear="handleSearch"
        />
      </div>

      <el-table
        :data="store.adminUsers"
        style="width: 100%"
        v-loading="store.isLoading"
        :header-cell-style="{ background: '#f8fafc', color: '#64748b' }"
      >
        <el-table-column label="Thông tin Admin" min-width="250">
          <template #default="{ row }">
            <div class="user-info-col">
              <el-avatar 
                :size="36" 
                :style="{ background: stringToColor(row.email) }"
                class="mr-3"
              >
                {{ row.email?.charAt(0).toUpperCase() }}
              </el-avatar>
              
              <div class="info-text">
                <span class="email-text">{{ row.email }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Vai trò" min-width="200">
          <template #default="{ row }">
            <div class="role-tags">
              <el-tag
                v-for="role in row.roles"
                :key="role"
                size="small"
                :type="getRoleType(role)"
                class="mr-1"
                effect="plain"
              >
                {{ role }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

       <el-table-column label="Trạng thái" width="150" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'active' ? 'success' : 'danger'"
              effect="light"
              round
            >
              <span class="dot" :class="row.status === 'active' ? 'bg-green' : 'bg-red'"></span>
              {{ row.status === 'active' ? 'Hoạt động' : 'Đã khóa' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Đăng nhập cuối" width="180">
          <template #default="{ row }">
            <span class="text-secondary text-sm">
              {{ row.lastLogin ? formatDate(row.lastLogin) : "Chưa đăng nhập" }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="100" align="right">
          <template #default="{ row }">
            <el-popconfirm
              title="Bạn chắc chắn muốn thu hồi quyền?"
              @confirm="handleRevoke(row.id)"
            >
              <template #reference>
                <el-button
                  type="danger"
                  link
                  size="small"
                  :disabled="isSelf(row.email)"
                >
                  <el-icon :size="18"><Delete /></el-icon>
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="store.totalAdmins"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- <el-dialog v-model="showInviteModal" title="Mời Cộng sự mới" width="500px">
      <el-form label-position="top">
        <el-form-item label="Email">
          <el-input v-model="inviteForm.email" placeholder="admin@goalin.com" />
        </el-form-item>
        <el-form-item label="Vai trò">
          <el-select
            v-model="inviteForm.roleIds"
            multiple
            placeholder="Chọn role"
            style="width: 100%"
          >
            <el-option
              v-for="role in store.roles"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showInviteModal = false">Hủy</el-button>
        <el-button type="primary" @click="submitInvite" :loading="isSubmitting"
          >Gửi lời mời</el-button
        >
      </template>
    </el-dialog> -->
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { useSuperAdminStore } from '@/modules/system_governance/stores/super-admin.store';
import { useAuthStore } from '@/modules/system_governance/stores/auth';
import { Plus, Delete, Search } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const store = useSuperAdminStore();
const authStore = useAuthStore();
// const showInviteModal = ref(false);
const isSubmitting = ref(false);
const searchKeyword = ref("");
const inviteForm = reactive({ email: "", roleIds: [] as number[] });

// Pagination State
const currentPage = ref(1);
const pageSize = ref(20);

onMounted(async () => {
  await loadData();
  await store.fetchRoles();
});

const loadData = async () => {
  await store.fetchAdmins(
    currentPage.value,
    pageSize.value,
    searchKeyword.value,
  );
};

const handleSearch = () => {
  currentPage.value = 1;
  loadData();
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  loadData();
};

// const openInviteModal = () => {
//   inviteForm.email = "";
//   inviteForm.roleIds = [];
//   showInviteModal.value = true;
// };

// const submitInvite = async () => {
//   if (!inviteForm.email || inviteForm.roleIds.length === 0) {
//     ElMessage.warning("Vui lòng nhập đủ thông tin");
//     return;
//   }
//   isSubmitting.value = true;
//   try {
//     await store.inviteAdmin(inviteForm.email, inviteForm.roleIds);
//     ElMessage.success("Đã gửi lời mời thành công");
//     showInviteModal.value = false;
//     // Reload lại trang 1
//     currentPage.value = 1;
//     loadData();
//   } catch (e: any) {
//     ElMessage.error(e.response?.data?.message || "Gửi lời mời thất bại");
//   } finally {
//     isSubmitting.value = false;
//   }
// };

const handleRevoke = async (userId: number) => {
  try {
    await store.revokeAdmin(userId);
    ElMessage.success("Đã thu hồi quyền");
  } catch (e) {
    ElMessage.error("Lỗi khi thu hồi quyền");
  }
};

// Helpers
const isSelf = (email: string) => authStore.user?.email === email;
const formatDate = (str: string) => new Date(str).toLocaleDateString("vi-VN");
const getRoleType = (role: string) =>
  role.includes("SUPER") ? "danger" : "primary";
const stringToColor = (str: string) => {
  let hash = 0;
  for (let i = 0; i < str.length; i++)
    hash = str.charCodeAt(i) + ((hash << 5) - hash);
  const c = (hash & 0x00ffffff).toString(16).toUpperCase();
  return "#" + "00000".substring(0, 6 - c.length) + c;
};
</script>

<style scoped>
.page-container {
  padding: 24px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 24px;
  align-items: center;
}
.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
}
.page-subtitle {
  margin: 5px 0 0;
  color: #64748b;
  font-size: 14px;
}
.filter-bar {
  margin-bottom: 20px;
}
.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar-box {
  color: #fff;
  font-weight: 600;
  font-size: 16px;
}
.user-info .name {
  font-weight: 600;
  color: #334155;
}
.user-info .email {
  font-size: 12px;
  color: #64748b;
}
.dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 6px;
}
.bg-success {
  background: #10b981;
}
.bg-gray {
  background: #94a3b8;
}
.mr-1 {
  margin-right: 4px;
}
.mr-2 {
  margin-right: 8px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.user-info-col {
  display: flex;
  align-items: center;
  gap: 12px;
}

.email-text {
  font-weight: 600; /* In đậm Email */
  color: #1e293b;
  font-size: 14px;
}

/* Style cho chấm tròn trạng thái */
.dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 6px;
  margin-bottom: 2px;
}

.bg-green { background-color: #10b981; } /* Màu xanh lá */
.bg-red { background-color: #ef4444; }   /* Màu đỏ */

.mr-3 { margin-right: 12px; }
</style>
