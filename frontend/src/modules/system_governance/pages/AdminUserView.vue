<template>
  <div class="admin-page">
    <div class="page-header">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Quản trị viên & Nhân sự</h1>
        <p class="text-gray-500 text-sm mt-1">Quản lý danh sách và phân quyền truy cập hệ thống.</p>
      </div>
      <el-button type="primary" size="large" icon="Plus" @click="openInviteModal">
        Mời Nhân sự mới
      </el-button>
    </div>

    <el-card shadow="hover" class="mb-6 border-none rounded-lg">
      <div class="flex gap-4">
        <el-input
          v-model="searchKeyword"
          placeholder="Tìm kiếm theo tên hoặc email..."
          prefix-icon="Search"
          size="large"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
          class="w-full max-w-md"
        />
        <el-button size="large" @click="handleSearch">Tìm kiếm</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="border-none rounded-lg" v-loading="store.isLoading">
      <el-table :data="store.adminUsers" style="width: 100%" size="large">
        <el-table-column label="Nhân sự" min-width="280">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <el-avatar :size="40" class="bg-blue-100 text-blue-600 font-bold">
                {{ row.email?.charAt(0).toUpperCase() }}
              </el-avatar>
              <div>
                <div class="font-semibold text-gray-800">{{ row.fullName || 'Chưa cập nhật' }}</div>
                <div class="text-xs text-gray-500">{{ row.email }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Vai trò" min-width="200">
          <template #default="{ row }">
            <div class="flex flex-wrap gap-1">
              <el-tag
                v-for="role in row.roles"
                :key="role"
                :type="role === 'SUPER_ADMIN' ? 'danger' : 'primary'"
                effect="light"
                size="small"
              >
                {{ role }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" round>
              {{ row.status === 'ACTIVE' ? 'Hoạt động' : 'Đã khóa' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="120" align="right" fixed="right">
          <template #default="{ row }">
            <el-popconfirm
              title="Bạn chắc chắn muốn thu hồi quyền?"
              confirm-button-text="Thu hồi"
              cancel-button-text="Hủy"
              icon="Warning"
              icon-color="red"
              @confirm="handleRevoke(row.id)"
            >
              <template #reference>
                <el-button type="danger" link icon="Delete" :disabled="isSelf(row.email)">
                  Xóa
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-end mt-4">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="store.totalAdmins"
          :page-size="20"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="showModal" title="Mời Cộng sự mới" width="500px" destroy-on-close>
      <el-form label-position="top" class="mt-2">
        <el-form-item label="Email nhân sự" required>
          <el-input v-model="inviteForm.email" placeholder="example@company.com" size="large"/>
        </el-form-item>
        <el-form-item label="Gán vai trò" required>
          <el-select
            v-model="inviteForm.roleIds"
            multiple
            placeholder="Chọn vai trò"
            size="large"
            class="w-full"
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
        <el-button @click="showModal = false">Hủy bỏ</el-button>
        <el-button type="primary" :loading="store.isLoading" @click="submitInvite">
          Gửi lời mời
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { useAdminIamStore } from '@/modules/system_governance/stores/admin-iam.store'; // Dùng Store mới
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Auth chung
import { ElMessage } from "element-plus";

const store = useAdminIamStore();
const authStore = useAuthStore();

const searchKeyword = ref("");
const showModal = ref(false);
const inviteForm = reactive({ email: "", roleIds: [] as number[] });

// Load Data
onMounted(async () => {
  await Promise.all([
    store.fetchAdmins(),
    store.fetchRoles() // Để lấy list role cho modal mời
  ]);
});

const handleSearch = () => store.fetchAdmins(1, 20, searchKeyword.value);
const handlePageChange = (page: number) => store.fetchAdmins(page, 20, searchKeyword.value);

// Logic Invite
const openInviteModal = () => {
  inviteForm.email = "";
  inviteForm.roleIds = [];
  showModal.value = true;
};

const submitInvite = async () => {
  if (!inviteForm.email || inviteForm.roleIds.length === 0) {
    ElMessage.warning("Vui lòng điền đầy đủ thông tin");
    return;
  }
  try {
    await store.inviteAdmin(inviteForm.email, inviteForm.roleIds);
    showModal.value = false;
    handleSearch(); // Reload list
  } catch (e) {
    // Store đã handle error message
  }
};

const handleRevoke = async (userId: number) => {
  await store.revokeAdmin(userId);
};

const isSelf = (email: string) => authStore.user?.email === email;
</script>

<style scoped>
.admin-page { padding: 24px; background: #f8fafc; min-height: 100vh; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
</style>