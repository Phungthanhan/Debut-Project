<script setup lang="ts">
import { reactive, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Plus,
  Search,
  CopyDocument,
  Edit,
  MoreFilled,
  View,
  Delete,
  Promotion,
  Check,
  Close,
  Lock,
  User,
  Document,
  Filter,
} from "@element-plus/icons-vue";

// 1. Import Store & Service
import { useDiscStore } from "../../stores/disc.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import DiscService, {
  DiscStatus,
  DiscAccessLevel,
  type DiscTemplate,
} from "../../services/disc.service";

// 2. Init
const router = useRouter();
const discStore = useDiscStore();
const authStore = useAuthStore();

// Lấy thông tin User hiện tại để phân quyền hiển thị
const currentUserId = computed(() => authStore.user?.id);
const isOfficeAdmin = computed(() =>
  authStore.user?.roles.includes("OFFICE_ADMIN"),
);

// 3. State Bộ lọc
const filter = reactive({
  page: 1,
  limit: 10,
  keyword: "",
  status: "" as DiscStatus | "",
  accessLevel: "" as DiscAccessLevel | "",
});

// 4. Computed Data
const tableData = computed(() => discStore.templates);
const total = computed(() => discStore.totalTemplates);
const loading = computed(() => discStore.loading);

// ==========================================
// VALIDATION LOGIC
// ==========================================

// ==========================================
// TÌM KIẾM "GÕ ĐẾN ĐÂU TÌM ĐẾN ĐÓ" (DEBOUNCE 300ms)
// ==========================================
let searchTimeout: ReturnType<typeof setTimeout> | null = null;

const handleKeywordInput = (val: string) => {
  // 1. Lọc ký tự đặc biệt / HTML (Giữ nguyên logic bảo mật của bạn)
  if (val) {
    let sanitized = val.replace(/<[^>]*>?/gm, "");
    sanitized = sanitized.replace(/[^\w\s\-_À-ỹ]/gi, "");
    
    // Cập nhật lại giá trị đã lọc
    if (filter.keyword !== sanitized) {
      filter.keyword = sanitized;
    }
  }

  // 2. Clear đồng hồ đếm ngược cũ nếu người dùng vẫn đang gõ liên tục
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }

  // 3. Đặt đồng hồ 300ms, nếu sau 0.3s không gõ thêm phím nào nữa thì mới gọi API
  searchTimeout = setTimeout(() => {
    handleSearch();
  }, 300);
};

// ==========================================
// ACTIONS
// ==========================================

const fetchData = () => {
  const params = {
    page: filter.page,
    limit: filter.limit,
    keyword: filter.keyword.trim() || undefined,
    status: filter.status || undefined,
    accessLevel: filter.accessLevel || undefined,
  };
  discStore.fetchTemplates(params);
};

const handleSearch = () => {
  filter.page = 1;
  fetchData();
};

const handlePageChange = (page: number) => {
  filter.page = page;
  fetchData();
};

// Hàm xử lý khi đổi số dòng / trang
const handleSizeChange = (size: number) => {
  filter.limit = size;
  handleSearch(); // Đổi size thì đưa về trang 1
};

const handleSubmitReview = async (row: DiscTemplate) => {
  try {
    await ElMessageBox.confirm(
      "Sau khi gửi duyệt, bạn sẽ không thể chỉnh sửa nội dung cho đến khi Admin phản hồi. Tiếp tục?",
      "Gửi yêu cầu duyệt",
      { confirmButtonText: "Gửi duyệt", cancelButtonText: "Hủy", type: "info" },
    );
    await DiscService.updateStatus(row.id, DiscStatus.PENDING_REVIEW);
    ElMessage.success("Đã gửi yêu cầu duyệt thành công");
    fetchData();
  } catch (e) {
    if (e !== "cancel") ElMessage.error("Có lỗi xảy ra");
  }
};

const handleApprove = async (row: DiscTemplate, isApproved: boolean) => {
  try {
    let rejectReason = "";

    if (!isApproved) {
      const { value } = await ElMessageBox.prompt(
        "Vui lòng nhập lý do từ chối:",
        "Từ chối duyệt",
        {
          confirmButtonText: "Trả về",
          cancelButtonText: "Hủy",
          inputPlaceholder: "Nhập lý do...",
          inputValidator: (val) => {
            if (!val || val.trim().length === 0)
              return "Lý do không được để trống!";
            if (val.length > 255) return "Lý do quá dài (tối đa 255 ký tự).";
            if (/<[^>]*>?/gm.test(val))
              return "Lý do không được chứa thẻ HTML!";
            return true;
          },
        },
      );
      rejectReason = value.trim();
    } else {
      await ElMessageBox.confirm(
        "Bài test này sẽ được công khai ngay lập tức. Nếu có bài cũ đang chạy, nó sẽ bị thay thế. Tiếp tục?",
        "Xác nhận duyệt",
        { confirmButtonText: "Duyệt ngay", type: "success" },
      );
    }

    await DiscService.approveTemplate(row.id, {
      approved: isApproved,
      rejectReason,
    });
    ElMessage.success(
      isApproved ? "Đã xuất bản bài test!" : "Đã trả bài test về nháp.",
    );
    fetchData();
  } catch (e) {
    if (e !== "cancel") ElMessage.error("Thao tác thất bại");
  }
};

const handleClone = (row: DiscTemplate) => {
  ElMessageBox.confirm(`Nhân bản "${row.title}"?`, "Xác nhận", {
    type: "warning",
  }).then(async () => {
    await DiscService.cloneTemplate(row.id);
    ElMessage.success("Nhân bản thành công");
    fetchData();
  });
};

const handleDelete = async (row: DiscTemplate) => {
  try {
    if (row.status === DiscStatus.DRAFT) {
      // LUỒNG 1: Bản nháp -> Cảnh báo đỏ và Xóa vĩnh viễn
      await ElMessageBox.confirm(
        `Đề thi "${row.title}" đang là Bản nháp. Bạn có chắc chắn muốn XÓA VĨNH VIỄN không?`,
        "Xóa bản nháp",
        { confirmButtonText: "Xóa vĩnh viễn", cancelButtonText: "Hủy", type: "error" },
      );
      await DiscService.deleteTemplate(row.id);
      ElMessage.success("Đã xóa vĩnh viễn bản nháp");
      
    } else {
      // LUỒNG 2: Đã sử dụng -> Cảnh báo vàng và Xóa ẩn
      await ElMessageBox.confirm(
        `Đề thi "${row.title}" đã được sử dụng. Hệ thống sẽ vô hiệu hóa (Xóa ẩn) để giữ lại lịch sử làm bài. Tiếp tục?`,
        "Vô hiệu hóa đề thi",
        { confirmButtonText: "Xóa ẩn", cancelButtonText: "Hủy", type: "warning" },
      );
      await DiscService.updateStatus(row.id, DiscStatus.DEPRECATED);
      ElMessage.success("Đã vô hiệu hóa đề thi");
    }
    fetchData();
  } catch (e) {
    if (e !== "cancel") ElMessage.error("Thao tác thất bại");
  }
};

const goToCreate = () => router.push("/admin/disc/templates/create");
const goToEdit = (id: number) => router.push(`/admin/disc/templates/${id}`);

// Helper Styles đã được tinh chỉnh màu sắc cho "Tây" hơn
const getStatusTag = (status: DiscStatus) => {
  switch (status) {
    case DiscStatus.PUBLISHED:
      return { type: "success", label: "Đang chạy" };
    case DiscStatus.PENDING_REVIEW:
      return { type: "warning", label: "Chờ duyệt" };
    case DiscStatus.DRAFT:
      return { type: "info", label: "Bản nháp" };
    case DiscStatus.DEPRECATED:
      return { type: "danger", label: "Đã ẩn" };
    default:
      return { type: "", label: status };
  }
};

const getAccessLevelStyle = (level: DiscAccessLevel) => {
  switch (level) {
    case DiscAccessLevel.OPEN:
      return { color: "#059669", borderColor: "#a7f3d0", bg: "#ecfdf5" };
    case DiscAccessLevel.INTERNAL:
      return { color: "#2563eb", borderColor: "#bfdbfe", bg: "#eff6ff" };
    case DiscAccessLevel.PRIVATE_LINK:
      return { color: "#7c3aed", borderColor: "#ddd6fe", bg: "#f5f3ff" };
    default:
      return { color: "#4b5563", borderColor: "#e5e7eb", bg: "#f9fafb" };
  }
};

// Lifecycle
onMounted(async () => {
  if (!authStore.user) {
    try {
      await authStore.fetchUserProfile();
    } catch (e) {
      console.error("Không lấy được thông tin user:", e);
    }
  }
  fetchData();
});


</script>

<template>
  <div class="page min-h-screen bg-slate-50 p-4 md:p-8">
    <div
      class="mx-auto max-w-7xl bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden"
    >
      <div
        class="p-6 md:p-8 border-b border-slate-100 flex flex-col md:flex-row md:items-center justify-between gap-4"
      >
        <div class="flex items-center gap-4">
          <div
            class="flex items-center justify-center w-12 h-12 bg-blue-50 text-blue-600 rounded-xl"
          >
            <el-icon :size="24"><Document /></el-icon>
          </div>
          <div>
            <h1 class="text-2xl font-bold text-slate-800 tracking-tight">
              Quản lý Đề thi DISC
            </h1>
            <p class="text-slate-500 text-sm mt-1">
              Khởi tạo, phân quyền, phê duyệt và xuất bản đề thi trắc nghiệm
              tính cách.
            </p>
          </div>
        </div>
        <el-button
          v-permission="'DISC_TEMPLATE_CREATE'"
          type="primary"
          size="large"
          class="!rounded-lg shadow-blue-500/30 shadow-md hover:shadow-lg transition-shadow"
          @click="goToCreate"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Thêm Đề Mới
        </el-button>
      </div>

      <div class="p-6 md:p-8">
        <div
          class="bg-slate-50 border border-slate-200 rounded-xl p-4 mb-6 flex flex-col md:flex-row gap-4"
        >
          <div class="flex-1">
            <el-input
              v-model="filter.keyword"
              placeholder="Tìm kiếm tên đề thi, mã code..."
              clearable
              maxlength="100"
              class="w-full"
              @input="handleKeywordInput"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>
          </div>

          <div class="flex gap-4 w-full md:w-auto">
            <el-select
              v-model="filter.status"
              placeholder="Trạng thái"
              clearable
              class="w-full md:w-44"
              @change="handleSearch"
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option
                label="Đang chạy (Published)"
                :value="DiscStatus.PUBLISHED"
              />
              <el-option
                label="Chờ duyệt (Pending)"
                :value="DiscStatus.PENDING_REVIEW"
              />
              <el-option label="Bản nháp (Draft)" :value="DiscStatus.DRAFT" />
              <el-option
                label="Đã ẩn (Deprecated)"
                :value="DiscStatus.DEPRECATED"
              />
            </el-select>

            <el-select
              v-model="filter.accessLevel"
              placeholder="Phạm vi"
              clearable
              class="w-full md:w-44"
              @change="handleSearch"
            >
              <template #prefix
                ><el-icon><Lock /></el-icon
              ></template>
              <el-option label="Công khai" :value="DiscAccessLevel.OPEN" />
              <el-option label="Nội bộ" :value="DiscAccessLevel.INTERNAL" />
              <el-option
                label="Riêng tư"
                :value="DiscAccessLevel.PRIVATE_LINK"
              />
            </el-select>
          </div>
        </div>

        <el-table
          :data="tableData"
          v-loading="loading"
          style="width: 100%"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
          class="rounded-lg overflow-hidden border border-slate-100"
        >
          <el-table-column label="Thông tin đề thi" min-width="320">
            <template #default="{ row }">
              <div class="flex items-start gap-3 py-1">
                <div class="mt-1 text-slate-400">
                  <el-icon :size="18"><Document /></el-icon>
                </div>
                <div class="flex flex-col gap-1.5">
                  <span
                    class="font-semibold text-slate-800 text-base hover:text-blue-600 cursor-pointer transition-colors"
                    @click="goToEdit(row.id)"
                  >
                    {{ row.title }}
                  </span>
                  <div class="flex flex-wrap items-center gap-2">
                    <el-tag
                      size="small"
                      type="info"
                      class="font-mono bg-slate-100 border-slate-200 text-slate-600"
                    >
                      {{ row.code }}
                    </el-tag>
                    <div
                      v-if="row.createdBy"
                      class="flex items-center gap-1.5 text-xs text-slate-600 bg-slate-100 border border-slate-200 px-2 py-0.5 rounded-md"
                    >
                      <el-icon><User /></el-icon>
                      <span class="font-medium">{{ row.createdBy }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="160" align="center">
            <template #default="{ row }">
              <div class="flex items-center justify-center">
                <el-tag
                  :type="getStatusTag(row.status).type"
                  effect="light"
                  round
                  class="!border-0 px-3 py-1 font-medium shadow-sm flex items-center gap-1.5"
                >
                  <span
                    v-if="row.status === DiscStatus.PENDING_REVIEW"
                    class="w-2 h-2 rounded-full bg-orange-400 animate-pulse"
                  ></span>
                  {{ getStatusTag(row.status).label }}
                </el-tag>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Phạm vi truy cập" width="160" align="center">
            <template #default="{ row }">
              <span
                class="text-xs font-semibold px-2.5 py-1 rounded-full border"
                :style="{
                  color: getAccessLevelStyle(row.accessLevel).color,
                  backgroundColor: getAccessLevelStyle(row.accessLevel).bg,
                  borderColor: getAccessLevelStyle(row.accessLevel).borderColor,
                }"
              >
                {{ row.accessLevel }}
              </span>
            </template>
          </el-table-column>

          <el-table-column
            label="Thao tác"
            width="240" 
            align="right"
            fixed="right"
          >
            <template #default="{ row }">
              <div class="flex justify-end items-center gap-1.5 flex-nowrap">
                <el-tooltip
                  v-if="!isOfficeAdmin && row.status === DiscStatus.DRAFT"
                  content="Gửi duyệt"
                  placement="top"
                >
                  <el-button
                    v-permission="'DISC_TEMPLATE_UPDATE'"
                    type="success"
                    plain
                    size="small"
                    class="!px-2 shrink-0"
                    @click="handleSubmitReview(row)"
                  >
                    <el-icon><Promotion /></el-icon>
                  </el-button>
                </el-tooltip>

                <div
                  v-if="
                    isOfficeAdmin &&
                    (row.status === DiscStatus.PENDING_REVIEW ||
                      row.status === DiscStatus.DRAFT)
                  "
                  v-permission="'DISC_TEMPLATE_PUBLISH'"
                  class="flex items-center gap-1.5 bg-orange-50/50 py-1 px-1.5 rounded-lg border border-orange-100 shrink-0"
                >
                  <el-tooltip
                    :content="
                      row.status === DiscStatus.DRAFT
                        ? 'Xuất bản ngay'
                        : 'Duyệt & Xuất bản'
                    "
                  >
                    <el-button
                      type="success"
                      size="small"
                      circle
                      class="shadow-sm !m-0"
                      @click="handleApprove(row, true)"
                    >
                      <el-icon><Check /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip
                    v-if="row.status === DiscStatus.PENDING_REVIEW"
                    content="Từ chối / Trả về"
                  >
                    <el-button
                      type="danger"
                      size="small"
                      circle
                      class="shadow-sm !m-0"
                      @click="handleApprove(row, false)"
                    >
                      <el-icon><Close /></el-icon>
                    </el-button>
                  </el-tooltip>
                </div>

                <el-tooltip 
                  v-if="row.status !== DiscStatus.PUBLISHED && authStore.hasPermission('DISC_TEMPLATE_UPDATE')" 
                  content="Chỉnh sửa" 
                  placement="top"
                >
                  <el-button
                    type="primary"
                    link
                    class="!p-2 hover:bg-blue-50 rounded-md transition-colors shrink-0"
                    @click="goToEdit(row.id)"
                  >
                    <el-icon size="18"><Edit /></el-icon>
                  </el-button>
                </el-tooltip>

                <el-tooltip 
                  v-if="authStore.hasPermission('DISC_TEMPLATE_CLONE')" 
                  content="Nhân bản" 
                  placement="top"
                >
                  <el-button
                    type="warning"
                    link
                    class="!p-2 hover:bg-orange-50 rounded-md transition-colors shrink-0"
                    @click="handleClone(row)"
                  >
                    <el-icon size="18"><CopyDocument /></el-icon>
                  </el-button>
                </el-tooltip>

                <el-dropdown trigger="click" placement="bottom-end" class="shrink-0">
                  <el-button link class="!p-2 hover:bg-slate-100 rounded-md transition-colors">
                    <el-icon size="18" class="rotate-90 text-slate-500"><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item
                        v-if="authStore.hasPermission('DISC_TEMPLATE_VIEW')"
                        :icon="View"
                      >
                        Xem trước
                      </el-dropdown-item>
                      
                      <el-dropdown-item
                        v-if="authStore.hasPermission('DISC_TEMPLATE_DELETE')"
                        :icon="Delete"
                        class="!text-red-600 hover:!bg-red-50"
                        @click="handleDelete(row)"
                      >
                        Xóa đề thi
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div
          class="flex flex-col md:flex-row justify-between items-center mt-6 pt-4 border-t border-slate-100 gap-4"
        >
          <span class="text-sm text-slate-500">
            Tổng cộng
            <strong class="text-slate-800">{{ total || 0 }}</strong> bản ghi
          </span>
          <el-pagination
            v-if="(total || 0) > 0"
            background
            layout="sizes, prev, pager, next"
            :total="total || 0"
            :current-page="filter.page"
            :page-size="filter.limit"
            :page-sizes="[10, 20, 50]"
            class="justify-end"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
:deep(.el-pagination.is-background .el-pager li) {
  border-radius: 6px;
}
:deep(.el-pagination.is-background .btn-next),
:deep(.el-pagination.is-background .btn-prev) {
  border-radius: 6px;
}
:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.05) !important;
  border-radius: 8px;
}
</style>
