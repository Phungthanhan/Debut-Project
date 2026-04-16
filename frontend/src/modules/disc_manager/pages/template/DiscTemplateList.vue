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

// Validate ô tìm kiếm ngay khi gõ (Chặn HTML & Ký tự đặc biệt)
const handleKeywordInput = (val: string) => {
  if (!val) return;
  // 1. Loại bỏ các thẻ giống HTML (<tag>)
  let sanitized = val.replace(/<[^>]*>?/gm, "");
  // 2. Chỉ cho phép chữ (có dấu), số, khoảng trắng, dấu -, _
  sanitized = sanitized.replace(/[^\w\s\-_À-ỹ]/gi, "");
  filter.keyword = sanitized;
};

// ==========================================
// ACTIONS
// ==========================================

const fetchData = () => {
  const params = {
    page: filter.page,
    limit: filter.limit,
    keyword: filter.keyword.trim() || undefined, // Trim trước khi gửi lên API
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
      // Validate Prompt: Lý do từ chối
      const { value } = await ElMessageBox.prompt(
        "Vui lòng nhập lý do từ chối:",
        "Từ chối duyệt",
        {
          confirmButtonText: "Trả về",
          cancelButtonText: "Hủy",
          inputPlaceholder: "Nhập lý do...",
          // Hàm Validate Custom cho Prompt
          inputValidator: (val) => {
            if (!val || val.trim().length === 0) {
              return "Lý do không được để trống!";
            }
            if (val.length > 255) {
              return "Lý do quá dài (tối đa 255 ký tự).";
            }
            if (/<[^>]*>?/gm.test(val)) {
              return "Lý do không được chứa thẻ HTML!";
            }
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
  await ElMessageBox.confirm("Chắc chắn xóa (ẩn)?", "Warning", {
    type: "warning",
  });
  await DiscService.updateStatus(row.id, DiscStatus.DEPRECATED);
  ElMessage.success("Đã xóa");
  fetchData();
};

const goToCreate = () => router.push("/admin/disc/templates/create");
const goToEdit = (id: number) => router.push(`/admin/disc/templates/${id}`);

// Helper Styles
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
      return { color: "#10b981", borderColor: "#10b981", bg: "#ecfdf5" };
    case DiscAccessLevel.INTERNAL:
      return { color: "#3b82f6", borderColor: "#3b82f6", bg: "#eff6ff" };
    default:
      return { color: "#6b7280", borderColor: "#dcdfe6", bg: "#f9fafb" };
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
  <div class="page p-6">
    <div class="bg-white p-6 rounded-lg shadow-sm">
      <div class="flex justify-between items-center mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Quản lý Đề thi DISC</h1>
          <p class="text-gray-500 text-sm">
            Phân quyền, phê duyệt và xuất bản đề thi.
          </p>
        </div>
        <el-button
          v-permission="'DISC_TEMPLATE_CREATE'"
          type="primary"
          size="large"
          @click="goToCreate"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Tạo đề mới
        </el-button>
      </div>

      <div
        class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6 bg-gray-50 p-4 rounded-lg"
      >
        <el-input
          v-model="filter.keyword"
          placeholder="Tìm kiếm..."
          clearable
          maxlength="100"
          @input="handleKeywordInput"
          @change="handleSearch"
        >
          <template #prefix
            ><el-icon><Search /></el-icon
          ></template>
        </el-input>

        <el-select
          v-model="filter.status"
          placeholder="Trạng thái"
          clearable
          @change="handleSearch"
        >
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
          @change="handleSearch"
        >
          <el-option label="Công khai" :value="DiscAccessLevel.OPEN" />
          <el-option label="Nội bộ" :value="DiscAccessLevel.INTERNAL" />
          <el-option label="Riêng tư" :value="DiscAccessLevel.PRIVATE_LINK" />
        </el-select>
      </div>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column label="Thông tin đề thi" min-width="280">
          <template #default="{ row }">
            <div class="flex flex-col gap-1">
              <div
                class="font-bold text-gray-800 text-base hover:text-blue-600 cursor-pointer"
                @click="goToEdit(row.id)"
              >
                {{ row.title }}
              </div>

              <div class="flex items-center gap-2">
                <el-tag
                  size="small"
                  type="info"
                  effect="plain"
                  class="font-mono"
                  >{{ row.code }}</el-tag
                >

                <div
                  v-if="row.createdBy"
                  class="flex items-center gap-1 text-xs text-gray-500 bg-gray-100 px-2 py-0.5 rounded-full"
                >
                  <span class="font-semibold">👤 {{ row.createdBy }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="150" align="center">
          <template #default="{ row }">
            <div
              v-if="row.status === DiscStatus.PENDING_REVIEW"
              class="animate-pulse"
            >
              <el-tag type="warning" effect="dark" round>Chờ duyệt</el-tag>
            </div>
            <el-tag
              v-else
              :type="getStatusTag(row.status).type"
              effect="light"
              round
            >
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Phạm vi" width="140" align="center">
          <template #default="{ row }">
            <span
              class="text-xs font-bold px-2 py-1 rounded border"
              :style="getAccessLevelStyle(row.accessLevel)"
            >
              {{ row.accessLevel }}
            </span>
          </template>
        </el-table-column>

        <el-table-column
          label="Hành động"
          width="220"
          align="right"
          fixed="right"
        >
          <template #default="{ row }">
            <div class="flex justify-end items-center gap-2">
              <el-tooltip
                v-if="!isOfficeAdmin && row.status === DiscStatus.DRAFT"
                content="Gửi duyệt"
              >
                <el-button
                  v-permission="'DISC_TEMPLATE_UPDATE'"
                  type="success"
                  plain
                  size="small"
                  @click="handleSubmitReview(row)"
                >
                  <el-icon class="mr-1"><Promotion /></el-icon> Gửi
                </el-button>
              </el-tooltip>

              <div
                v-if="
                  isOfficeAdmin &&
                  (row.status === DiscStatus.PENDING_REVIEW ||
                    row.status === DiscStatus.DRAFT)
                "
                v-permission="'DISC_TEMPLATE_PUBLISH'"
                class="flex bg-orange-50 px-2 py-1 rounded border border-orange-200"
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
                    @click="handleApprove(row, false)"
                  >
                    <el-icon><Close /></el-icon>
                  </el-button>
                </el-tooltip>
              </div>

              <el-tooltip content="Chỉnh sửa">
                <el-button
                  v-if="row.status !== DiscStatus.PUBLISHED"
                  v-permission="'DISC_TEMPLATE_UPDATE'"
                  type="primary"
                  link
                  @click="goToEdit(row.id)"
                >
                  <el-icon size="18"><Edit /></el-icon>
                </el-button>
              </el-tooltip>

              <el-button
                v-permission="'DISC_TEMPLATE_CLONE'"
                type="warning"
                link
                @click="handleClone(row)"
              >
                <el-icon size="18"><CopyDocument /></el-icon>
              </el-button>

              <el-dropdown trigger="click">
                <el-button link
                  ><el-icon size="18" class="rotate-90"><MoreFilled /></el-icon
                ></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item
                      v-permission="'DISC_TEMPLATE_VIEW'"
                      :icon="View"
                      >Xem trước</el-dropdown-item
                    >
                    <el-dropdown-item
                      v-permission="'DISC_TEMPLATE_DELETE'"
                      :icon="Delete"
                      class="!text-red-500"
                      @click="handleDelete(row)"
                      >Xóa</el-dropdown-item
                    >
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-end mt-4">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="filter.limit"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>
