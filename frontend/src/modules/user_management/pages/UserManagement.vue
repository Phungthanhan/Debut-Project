<script setup lang="ts">
import { ref, onMounted, h, computed } from "vue";
import { useRouter } from "vue-router";
// ĐÃ THÊM: Import ElMessageBox
import {
  ElMessage,
  ElMessageBox,
  ElTag,
  ElInput,
  ElSelect,
  ElOption,
} from "element-plus";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";

// Import Store
import { useAdminStore } from "@/modules/user_management/stores/admin.store";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const router = useRouter();
const adminStore = useAdminStore();
const { users, isLoading, roles } = storeToRefs(adminStore);

// --- STATE CHO POPUP PHÂN QUYỀN ---
const showRoleDialog = ref(false);
const selectedUser = ref<any>(null);
const selectedRoles = ref<string[]>([]);

// --- STATE CHO LỌC & TÌM KIẾM ---
const searchQuery = ref("");
const statusFilter = ref("");
const roleFilter = ref("");

// 🛠️ HÀM XỬ LÝ TÊN HIỂN THỊ (Sửa lỗi No Name)
const getDisplayName = (row: any) => {
  if (row.fullName) return row.fullName;
  if (row.name) return row.name;
  if (row.firstName && row.lastName) return `${row.firstName} ${row.lastName}`;
  if (row.email) return row.email.split("@")[0]; // Lấy phần trước @ của email làm tên dự phòng
  return "Người dùng ẩn danh";
};

// 🛠️ HÀM LẤY AVATAR THÔNG MINH
const getAvatarUrl = (row: any, displayName: string) => {
  if (row.avatar) return row.avatar;
  if (row.profile?.avatar) return row.profile.avatar;
  // Tạo avatar chữ cái dựa trên tên thật, màu ngẫu nhiên cho sinh động
  return `https://ui-avatars.com/api/?name=${encodeURIComponent(displayName)}&background=random&color=fff&bold=true`;
};

// Columns
const columns = [
  {
    key: "fullName",
    label: "Họ tên",
    render: (_: any, row: any) => {
      const displayName = getDisplayName(row);
      const avatarUrl = getAvatarUrl(row, displayName);
      return h("div", { class: "flex items-center gap-3" }, [
        h("img", {
          src: avatarUrl,
          class:
            "w-9 h-9 rounded-full border border-gray-200 object-cover shadow-sm",
        }),
        h("span", { class: "font-bold text-gray-800" }, displayName),
      ]);
    },
  },
  { key: "email", label: "Email", sortable: true },
  {
    key: "roles",
    label: "Vai trò",
    render: (roles: any[]) =>
      h(
        "div",
        { class: "flex gap-1.5 flex-wrap" },
        roles?.map((r) =>
          h(
            ElTag,
            {
              size: "small",
              type: "info",
              effect: "light",
              class: "font-medium font-mono",
            },
            () => r.name || r,
          ),
        ) || [],
      ),
  },
  {
    key: "status",
    label: "Trạng thái",
    width: "120px",
    align: "center",
    render: (val: string) => {
      const statusStr = (val || "ACTIVE").toUpperCase();
      return h(
        ElTag,
        {
          type: statusStr === "ACTIVE" ? "success" : "danger",
          effect: "dark",
          class: "uppercase font-bold tracking-wider text-[10px]",
        },
        () => (statusStr === "ACTIVE" ? "Hoạt động" : "Đã khóa"),
      );
    },
  },
  {
    key: "actions",
    label: "",
    align: "right",
    render: (_: any, row: any) => {
      const isSystemAdmin = row.roles?.some((r: any) => {
        const code = typeof r === "string" ? r : r.roleCode || r.name;
        return code === "SUPER_ADMIN" || code === "OFFICE_ADMIN";
      });

      const actionButtons = [];

      if (!isSystemAdmin && authStore.hasPermission("USER_UPDATE")) {
        actionButtons.push(
          h(
            BaseButton,
            {
              size: "sm",
              variant: "outline",
              class: "!border-blue-200 !text-blue-600 hover:!bg-blue-50",
              onClick: () => openAssignRole(row),
            },
            () => "Phân quyền",
          ),
        );
      }

      actionButtons.push(
        h(
          BaseButton,
          {
            size: "sm",
            variant: "ghost",
            class: "hover:bg-gray-100",
            onClick: () => router.push(`/admin/users/${row.userId || row.id}`),
          },
          () => "Chi tiết",
        ),
      );

      return h("div", { class: "flex justify-end gap-2" }, actionButtons);
    },
  },
];

onMounted(async () => {
  await Promise.all([adminStore.fetchRoles(), adminStore.fetchUsers()]);
});

// --- LOGIC LỌC NGƯỜI DÙNG (COMPUTED) ---
const filteredUsers = computed(() => {
  if (!users.value) return [];

  return users.value.filter((user: any) => {
    // 1. Lọc theo tìm kiếm (Tên hoặc Email)
    const name = getDisplayName(user).toLowerCase();
    const email = (user.email || "").toLowerCase();
    const searchLower = (searchQuery.value || "").toLowerCase().trim();
    const matchesSearch =
      searchLower === "" ||
      name.includes(searchLower) ||
      email.includes(searchLower);

    // 2. Lọc theo trạng thái (ĐÃ FIX LỖI TÀI KHOẢN KHÓA)
    const statusStr = String(user.status || "ACTIVE").toUpperCase();
    let matchesStatus = true;

    if (statusFilter.value === "ACTIVE") {
      matchesStatus = statusStr === "ACTIVE"; // Chỉ lấy chính xác ACTIVE
    } else if (statusFilter.value === "LOCKED") {
      matchesStatus = statusStr !== "ACTIVE"; // Cứ KHÁC ACTIVE thì auto tính là Đã khóa
    }

    // 3. Lọc theo vai trò
    const userRoles = user.roles
      ? user.roles.map((r: any) =>
          typeof r === "string" ? r : r.roleCode || r.name,
        )
      : [];
    const matchesRole =
      !roleFilter.value ||
      roleFilter.value === "" ||
      userRoles.includes(roleFilter.value);

    return matchesSearch && matchesStatus && matchesRole;
  });
});

const assignableRoles = computed(() => {
  return roles.value.filter((role: any) => {
    const roleCode = role.roleCode || role.name || role;
    return roleCode !== "SUPER_ADMIN" && roleCode !== "OFFICE_ADMIN";
  });
});

const openAssignRole = (user: any) => {
  selectedUser.value = user;
  selectedRoles.value = user.roles
    ? user.roles.map((r: any) =>
        typeof r === "string" ? r : r.roleCode || r.name,
      )
    : [];
  showRoleDialog.value = true;
};

// ==========================================
// ĐÃ SỬA: THÊM HỘP THOẠI XÁC NHẬN (CONFIRM)
// ==========================================
const handleAssignRole = async () => {
  if (!selectedUser.value) return;

  // Lên câu thông báo dựa trên số lượng quyền được chọn
  let confirmMsg = `Bạn có chắc chắn muốn lưu thay đổi phân quyền cho tài khoản ${selectedUser.value.email}?`;

  if (selectedRoles.value.length === 0) {
    confirmMsg = `⚠️ BẠN ĐANG KHÔNG CHỌN VAI TRÒ NÀO!\nTài khoản ${selectedUser.value.email} sẽ BỊ XÓA TOÀN BỘ QUYỀN TRUY CẬP hiện tại. Bạn có chắc chắn muốn tiếp tục?`;
  }

  // Bật hộp thoại xác nhận
  try {
    await ElMessageBox.confirm(confirmMsg, "Xác nhận phân quyền", {
      confirmButtonText: "Lưu thay đổi",
      cancelButtonText: "Hủy bỏ",
      type: selectedRoles.value.length === 0 ? "error" : "warning",
    });
  } catch (e) {
    // Nếu User bấm Hủy, hàm sẽ dừng tại đây
    return;
  }

  // Gọi API lưu
  const targetId = selectedUser.value.userId || selectedUser.value.id;
  const success = await adminStore.assignRole(targetId, selectedRoles.value);

  if (success) {
    showRoleDialog.value = false;
    ElMessage.success("Cập nhật phân quyền thành công!");
  }
};
</script>

<template>
  <div class="p-6 space-y-6 bg-gray-50/50 min-h-screen">
    <div class="flex justify-between items-center">
      <h1 class="text-2xl font-black tracking-tight text-gray-900">
        Quản lý người dùng
      </h1>
      <BaseButton
        variant="outline"
        @click="adminStore.fetchUsers"
        :loading="isLoading"
        class="shadow-sm"
      >
        🔄 Làm mới
      </BaseButton>
    </div>

    <div
      class="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex flex-col md:flex-row gap-4 items-center"
    >
      <div class="flex-1 w-full relative">
        <span
          class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400"
        >
          🔍
        </span>
        <input
          type="text"
          v-model="searchQuery"
          placeholder="Tìm theo tên hoặc email..."
          class="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm focus:bg-white focus:border-blue-500 focus:ring-2 focus:ring-blue-100 outline-none transition-all"
        />
      </div>

      <div class="flex gap-4 w-full md:w-auto">
        <el-select
          v-model="roleFilter"
          placeholder="Tất cả vai trò"
          clearable
          class="!w-48"
          size="large"
        >
          <el-option label="-- Tất cả vai trò --" value="" />
          <el-option
            v-for="role in roles"
            :key="role.roleCode || role.name"
            :label="role.roleName || role.roleCode || role.name"
            :value="role.roleCode || role.name"
          />
        </el-select>

        <el-select
          v-model="statusFilter"
          placeholder="Tất cả trạng thái"
          clearable
          class="!w-44"
          size="large"
        >
          <el-option label="-- Tất cả trạng thái --" value="" />
          <el-option label="Hoạt động" value="ACTIVE" />
          <el-option label="Đã khóa" value="LOCKED" />
        </el-select>
      </div>
    </div>

    <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-200">
      <DataTable
        :data="filteredUsers"
        :columns="columns"
        :loading="isLoading"
        :page-size="10"
      />

      <div
        v-if="filteredUsers.length === 0 && !isLoading"
        class="text-center py-10 text-gray-500"
      >
        <p class="text-4xl mb-3 opacity-50">📂</p>
        <p class="font-medium">
          Không tìm thấy người dùng nào phù hợp với bộ lọc.
        </p>
      </div>
    </div>

    <div
      v-if="showRoleDialog"
      class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm animate-in fade-in duration-200"
    >
      <div
        class="bg-white p-6 rounded-2xl shadow-2xl w-[500px] flex flex-col max-h-[80vh]"
      >
        <div class="flex justify-between items-start mb-5">
          <div>
            <h3 class="text-lg font-black text-gray-900">
              Phân quyền người dùng
            </h3>
            <p class="text-sm text-gray-500 mt-1">
              Tài khoản:
              <span class="font-bold text-blue-600">{{
                selectedUser?.email
              }}</span>
            </p>
          </div>
          <button
            @click="showRoleDialog = false"
            class="text-gray-400 hover:text-red-500 text-xl font-bold transition-colors bg-gray-50 hover:bg-red-50 w-8 h-8 rounded-full flex items-center justify-center"
          >
            ✕
          </button>
        </div>

        <div class="flex-1 overflow-y-auto pr-2 custom-scrollbar">
          <label
            class="block text-xs font-bold uppercase tracking-wider mb-3 text-gray-500"
            >Chọn Vai trò (Được chọn nhiều)</label
          >
          <div class="space-y-3">
            <label
              v-for="(role, index) in assignableRoles"
              :key="role.roleCode || index"
              class="flex items-start gap-3 p-3.5 border rounded-xl hover:bg-blue-50/50 hover:border-blue-200 cursor-pointer transition-all"
              :class="
                selectedRoles.includes(role.roleCode || role.name)
                  ? 'bg-blue-50 border-blue-400 ring-1 ring-blue-400 shadow-sm'
                  : 'border-gray-200 bg-white'
              "
            >
              <input
                type="checkbox"
                :value="role.roleCode || role.name"
                v-model="selectedRoles"
                class="w-4 h-4 mt-0.5 text-blue-600 rounded focus:ring-blue-500 cursor-pointer flex-shrink-0"
              />

              <div class="flex-1">
                <p
                  class="font-bold text-gray-800 text-sm leading-tight flex items-center gap-2"
                >
                  {{ role.roleName || role.roleCode || role.name || role }}
                  <ElTag
                    size="small"
                    type="info"
                    effect="plain"
                    class="!text-[10px]"
                    >{{ role.roleCode || role.name }}</ElTag
                  >
                </p>
                <p class="text-xs text-gray-500 mt-1.5 leading-relaxed">
                  {{ role.description || "Chưa có mô tả cho vai trò này." }}
                </p>
              </div>
            </label>
          </div>
        </div>

        <div class="flex justify-end gap-3 mt-6 pt-5 border-t border-gray-100">
          <BaseButton
            variant="ghost"
            @click="showRoleDialog = false"
            class="hover:bg-gray-100 !px-6"
            >Hủy</BaseButton
          >
          <BaseButton
            @click="handleAssignRole"
            class="!bg-blue-600 hover:!bg-blue-700 text-white shadow-lg shadow-blue-200 !px-6"
            >Lưu thay đổi</BaseButton
          >
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>
