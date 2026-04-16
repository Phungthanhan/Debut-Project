<template>
  <div class="page-container bg-slate-50 min-h-screen p-8">
    <div class="page-header flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">
          Quản trị viên & Nhân sự
        </h1>
        <p class="text-slate-500 text-sm mt-1">
          Quản lý danh sách và quyền truy cập hệ thống.
        </p>
      </div>
      <BaseButton
        @click="refreshData"
        variant="outline"
        size="sm"
        :loading="store.isLoading"
      >
        <RefreshCw class="w-4 h-4 mr-2" /> Làm mới
      </BaseButton>
    </div>

    <BaseCard class="mb-6 border-none shadow-sm p-6">
      <div class="grid grid-cols-1 md:grid-cols-12 gap-6 items-end">
        <div class="md:col-span-7">
          <label
            class="text-[11px] font-bold text-slate-400 uppercase mb-2 block ml-1"
          >
            Tìm kiếm
          </label>
          <BaseInput
            v-model="filters.keyword"
            placeholder="Tìm kiếm theo email..."
            @input="onInputSearch"
            clearable
          >
            <template #prefix
              ><Search class="w-4 h-4 text-slate-400"
            /></template>
          </BaseInput>
        </div>

        <div class="md:col-span-5">
          <label
            class="text-[11px] font-bold text-slate-400 uppercase mb-2 block ml-1"
          >
            Lọc theo vai trò
          </label>
          <BaseSelect v-model="filters.role" @change="handleSearch">
            <option value="">Tất cả vai trò</option>
            <option
              v-for="role in availableRoles"
              :key="role.value"
              :value="role.value"
            >
              {{ role.label }}
            </option>
          </BaseSelect>
        </div>
      </div>
    </BaseCard>

    <BaseCard class="p-0 border-none shadow-sm overflow-hidden bg-white">
      <div class="w-full overflow-x-auto">
        <div class="min-w-[1000px]">
          <template
            v-if="
              store.isLoading || (paginatedAdmins && paginatedAdmins.length > 0)
            "
          >
            <BaseTable
              :data="paginatedAdmins"
              :columns="adminColumns"
              :loading="store.isLoading"
            />
          </template>

          <div v-else class="py-16 flex justify-center">
            <BaseEmptyState
              variant="search"
              title="Không tìm thấy kết quả"
              description="Không có quản trị viên nào khớp với bộ lọc tìm kiếm của bạn."
            />
          </div>
        </div>
      </div>

      <div class="p-4 flex justify-between items-center border-t bg-white">
        <span class="text-xs text-slate-400 ml-4">
          Tổng số: {{ filteredAdmins.length }} bản ghi
        </span>
        <el-pagination
          background
          layout="prev, pager, next"
          :total="filteredAdmins.length"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </BaseCard>

    <BaseDialog
      :isOpen="showConfirmRevoke"
      title="Cảnh báo thu hồi quyền"
      :description="`Bạn có chắc chắn muốn thu hồi toàn bộ quyền của tài khoản [${selectedAdmin?.email}]? Thao tác này không thể hoàn tác.`"
      confirmText="Đồng ý thu hồi"
      cancelText="Hủy bỏ"
      @confirm="executeRevoke"
      @cancel="showConfirmRevoke = false"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive, h, computed } from "vue";
import { useSuperAdminStore } from "@/modules/system_governance/stores/super-admin.store";
import { useAuthStore } from "@/modules/system_governance/stores/auth";
import { Search, RefreshCw, Trash2 } from "lucide-vue-next";
import { debounce } from "lodash-es";
import { ElMessage } from "element-plus";

// Base Components
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseTable from "@/shared/components/base/BaseTable.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";
import BaseAvatar from "@/shared/components/base/BaseAvatar.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseSelect from "@/shared/components/base/BaseSelect.vue";
import BaseDialog from "@/shared/components/base/BaseDialog.vue";
import BaseEmptyState from "@/shared/components/base/BaseEmptyState.vue";

// FIX TYPESCRIPT 1: TẠO INTERFACE RÕ RÀNG, BỎ 'any'
interface AdminUser {
  id: number;
  email: string;
  roles?: string[];
  status?: string;
  lastLogin?: string;
}

const store = useSuperAdminStore();
const authStore = useAuthStore();

const currentPage = ref(1);
const pageSize = ref(20);

const filters = reactive({
  keyword: "",
  role: "",
});

const showConfirmRevoke = ref(false);
const selectedAdmin = ref<AdminUser | null>(null);

// FIX LOGIC ROLE: Hardcode tránh mất option khi phân trang + Thêm TODO nợ kỹ thuật
// TODO: Chờ Backend bổ sung API GET /roles để render động. Tạm thời hardcode để Client-side Filter hoạt động đủ.
const availableRoles = [
  { label: "Super Admin", value: "SUPER_ADMIN" },
  { label: "Office Admin", value: "OFFICE_ADMIN" },
  { label: "Office Staff", value: "OFFICE_STAFF" },
  { label: "Instructor", value: "INSTRUCTOR" },
  { label: "Student", value: "STUDENT" },
  { label: "Affiliate", value: "AFFILIATE" }, // Đã sửa lỗi đánh máy (affiliate1 -> AFFILIATE)
  { label: "Nhân viên 1", value: "NHAN_VIEN_1" }, // Cân nhắc xóa nếu là mock data
];

// --- CÁCH B: LOGIC LỌC VÀ PHÂN TRANG 100% TRÊN CLIENT ---

// Lọc Data
const filteredAdmins = computed(() => {
  let list = store.adminUsers || [];

  if (filters.role) {
    list = list.filter(
      (user: AdminUser) => user.roles && user.roles.includes(filters.role),
    );
  }

  if (filters.keyword.trim()) {
    const kw = filters.keyword.trim().toLowerCase();
    list = list.filter(
      (user: AdminUser) => user.email && user.email.toLowerCase().includes(kw),
    );
  }

  return list;
});

// Cắt Data cho trang hiện tại
const paginatedAdmins = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredAdmins.value.slice(start, end);
});

onMounted(async () => {
  await loadData();
});

const loadData = async () => {
  // Lấy tối đa 1000 bản ghi về 1 lần để giao diện tự Lọc & Phân trang (Vì Backend chưa hỗ trợ lọc)
  await store.fetchAdmins(1, 1000, undefined, undefined);
};

const handleSearch = () => {
  currentPage.value = 1;
};

// FIX UX DEBOUNCE: Không gọi API lại, chỉ set trang 1, Computed sẽ lo phần còn lại
const onInputSearch = debounce(() => {
  currentPage.value = 1;
}, 300);

const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const refreshData = () => {
  filters.keyword = "";
  filters.role = "";
  currentPage.value = 1;
  loadData();
};

const adminColumns = [
  {
    key: "info",
    label: "Thông tin Admin",
    render: (_: unknown, row: AdminUser) =>
      h("div", { class: "min-w-[250px] px-6 py-4 flex items-center gap-3" }, [
        h(BaseAvatar, {
          name: row.email,
          size: "sm",
          class: "shrink-0 shadow-sm",
        }),
        h(
          "span",
          { class: "text-[13px] font-semibold text-slate-700 truncate block" },
          row.email,
        ),
      ]),
  },
  {
    key: "roles",
    label: "Vai trò",
    render: (roles: string[]) =>
      h(
        "div",
        { class: "min-w-[200px] px-6 py-4 flex flex-wrap gap-2" },
        (roles || []).map((r) => {
          // FIX LOGIC MÀU BADGE: Không dẫm chân lên nhau
          const isSuper = r.includes("SUPER_ADMIN");
          const isOffice = r.includes("ADMIN") && !r.includes("SUPER_ADMIN");
          const isAffiliate = r.toLowerCase().includes("affiliate");

          return h(
            BaseBadge,
            {
              variant: isSuper
                ? "destructive"
                : isOffice
                  ? "warning"
                  : isAffiliate
                    ? "secondary"
                    : "primary",
              class:
                "text-[10px] font-bold px-2.5 py-1 uppercase tracking-wider border",
            },
            () => r,
          );
        }),
      ),
  },
  {
    key: "status",
    label: "Trạng thái",
    render: (_: unknown, row: AdminUser) => {
      const currentStatus = (row.status || "").toLowerCase();
      const isActive =
        currentStatus === "active" || currentStatus === "hoạt động";

      return h(
        "div",
        { class: "w-[140px] px-6 py-4 flex items-center gap-2" },
        [
          h("span", {
            class: `w-2.5 h-2.5 rounded-full shrink-0 shadow-sm ${isActive ? "bg-emerald-500" : "bg-red-500"}`,
          }),
          h(
            "span",
            { class: "text-[12px] text-slate-600 font-medium" },
            isActive ? "Hoạt động" : "Đã khóa",
          ),
        ],
      );
    },
  },
  {
    key: "lastLogin",
    label: "Đăng nhập cuối",
    render: (_: unknown, row: AdminUser) =>
      h(
        "div",
        { class: "w-[160px] px-6 py-4 text-[12px]" },
        row.lastLogin
          ? h("span", { class: "text-slate-600" }, formatDate(row.lastLogin))
          : h("span", { class: "text-slate-400 italic" }, "Chưa đăng nhập"),
      ),
  },
  {
    key: "actions",
    label: "Thao tác",
    render: (_: unknown, row: AdminUser) => {
      const isSuper = row.roles?.some((r: string) => r.includes("SUPER_ADMIN"));
      const isMe = isSelf(row.email);
      const isProtected = isSuper || isMe;

      return h("div", { class: "w-[80px] px-6 py-4 flex justify-center" }, [
        h(
          BaseButton,
          {
            variant: "ghost",
            size: "sm",
            disabled: isProtected,
            class: isProtected
              ? "text-slate-300 cursor-not-allowed opacity-50"
              : "text-red-400 hover:text-red-600 hover:bg-red-50 transition-all rounded-full p-2",
            onClick: () => {
              if (!isProtected) handleRevokeClick(row);
            },
          },
          () => h(Trash2, { class: "w-4.5 h-4.5" }),
        ),
      ]);
    },
  },
];

const handleRevokeClick = (row: AdminUser) => {
  if (row.roles?.some((r: string) => r.includes("SUPER_ADMIN"))) {
    ElMessage.error(
      "Từ chối truy cập: Không thể thu hồi quyền của Super Admin khác!",
    );
    return;
  }
  if (isSelf(row.email)) {
    ElMessage.error(
      "Từ chối truy cập: Bạn không thể tự thu hồi quyền của chính mình!",
    );
    return;
  }

  selectedAdmin.value = row;
  showConfirmRevoke.value = true;
};

const executeRevoke = async () => {
  if (!selectedAdmin.value) return;
  try {
    await store.revokeAdmin(selectedAdmin.value.id);
    ElMessage.success(
      `Đã thu hồi thành công quyền của ${selectedAdmin.value.email}`,
    );
    showConfirmRevoke.value = false;

    // FIX LỖI PHÂN TRANG: Lùi 1 trang nếu xóa item cuối cùng của trang hiện tại
    if (paginatedAdmins.value.length === 1 && currentPage.value > 1) {
      currentPage.value--;
    }

    loadData();
  } catch (e) {
    ElMessage.error("Lỗi khi thu hồi quyền. Vui lòng thử lại.");
  }
};

const isSelf = (email: string) => authStore.user?.email === email;
const formatDate = (isoStr: string) => {
  if (!isoStr) return "";
  if (isoStr.includes("/")) return isoStr;
  const d = new Date(isoStr);
  return d.toLocaleDateString("vi-VN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
};
</script>

<style scoped>
:deep(.base-table) {
  width: 100%;
  table-layout: auto;
}
:deep(.base-table th) {
  padding: 14px 24px !important;
  background-color: #f8fafc !important;
  color: #64748b !important;
  font-size: 11px !important;
  font-weight: 800 !important;
  text-transform: uppercase;
  border-bottom: 2px solid #f1f5f9;
  text-align: left !important;
}
:deep(.base-table td) {
  padding: 0 !important;
  border-bottom: 1px solid #f8fafc;
}
:deep(.base-table tr:hover) {
  background-color: #fcfdfe;
}
</style>
