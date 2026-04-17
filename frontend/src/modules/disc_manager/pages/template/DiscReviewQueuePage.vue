<script setup lang="ts">
import { onMounted, reactive, computed } from "vue";
import { useRouter } from "vue-router";
// Import Disc Store
import { useDiscStore } from "../../stores/disc.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

import {
  Edit,
  Refresh,
  Lock,
  DocumentChecked,
  Filter,
  Calendar,
  Search,
} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const router = useRouter();
const discStore = useDiscStore();
const authStore = useAuthStore();

const currentAdminId = computed(() => {
  return authStore.user?.id || 0;
});

const filterForm = reactive({
  status: "PENDING_REVIEW",
  keyword: "",
  dateRange: null as [string, string] | null,
});

onMounted(() => {
  handleSearch();
});

// ==========================================
// TÌM KIẾM "GÕ ĐẾN ĐÂU TÌM ĐẾN ĐÓ" (DEBOUNCE)
// ==========================================
let searchTimeout: ReturnType<typeof setTimeout> | null = null;

const handleKeywordInput = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }
  searchTimeout = setTimeout(() => {
    handleSearch();
  }, 300); // Đợi 500ms sau khi ngừng gõ
};

const handleSearch = () => {
  discStore.fetchPendingReports({
    page: 1,
    status: filterForm.status || undefined,
    keyword: filterForm.keyword.trim() || undefined,
    fromDate: filterForm.dateRange?.[0] || undefined,
    toDate: filterForm.dateRange?.[1] || undefined,
  });
};

const handlePageChange = (newPage: number) => {
  discStore.fetchPendingReports({
    page: newPage,
    status: filterForm.status || undefined,
    keyword: filterForm.keyword.trim() || undefined,
    fromDate: filterForm.dateRange?.[0] || undefined,
    toDate: filterForm.dateRange?.[1] || undefined,
  });
};

// --- LOGIC XỬ LÝ REVIEW ---
const handleReview = async (row: any) => {
  const reportId = row.id || row.report_id;
  const lockedBy = row.lockedBy || row.locked_by;
  const lockedByName = row.lockedByName || row.locked_by_name;

  if (!reportId) {
    ElMessage.error("Lỗi dữ liệu: Không tìm thấy ID báo cáo!");
    return;
  }

  if (lockedBy && lockedBy !== currentAdminId.value) {
    ElMessage.warning(
      `Báo cáo này đang được xử lý bởi ${lockedByName || "Admin khác"}`,
    );
    return;
  }

  try {
    await discStore.acquireReportLock(reportId);
    router.push({ name: "AdminReportEdit", params: { id: reportId } });
  } catch (error: any) {
    const errorMsg =
      error.response?.data?.message || "Không thể truy cập báo cáo lúc này.";
    ElMessage.error(errorMsg);
    handleSearch();
  }
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return "";
  try {
    return new Date(dateStr).toLocaleString("vi-VN", {
      hour: "2-digit",
      minute: "2-digit",
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
    });
  } catch (e) {
    return String(dateStr);
  }
};

const getStatusTag = (status: string) => {
  const map: Record<string, any> = {
    PENDING_REVIEW: { type: "warning", label: "Chờ duyệt" },
    PUBLISHED: { type: "success", label: "Hoàn thành" },
    GENERATING: { type: "info", label: "Đang tạo" },
    FAILED: { type: "danger", label: "Lỗi tạo AI" },
  };
  return map[status] || { type: "info", label: status || "Unknown" };
};
</script>

<template>
  <div class="page min-h-screen bg-slate-50 p-4 md:p-8 font-sans">
    <div
      class="mx-auto max-w-7xl bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden"
    >
      <div
        class="p-6 md:p-8 border-b border-slate-100 flex flex-col md:flex-row md:items-center justify-between gap-4"
      >
        <div class="flex items-center gap-4">
          <div
            class="flex items-center justify-center w-12 h-12 bg-indigo-50 text-indigo-600 rounded-xl"
          >
            <el-icon :size="24"><DocumentChecked /></el-icon>
          </div>
          <div>
            <h1 class="text-2xl font-bold text-slate-800 tracking-tight">
              Quản lý Báo cáo DISC
            </h1>
            <p class="text-slate-500 text-sm mt-1">
              Danh sách các bài test cần rà soát, tinh chỉnh hoặc đã xuất bản.
            </p>
          </div>
        </div>
      </div>

      <div class="p-6 md:p-8 flex flex-col min-h-[600px]">
        <div
          class="bg-slate-50 border border-slate-200 rounded-xl p-4 mb-6 grid grid-cols-1 md:grid-cols-12 gap-4 items-center"
        >
          <div class="md:col-span-5">
            <el-input
              v-model="filterForm.keyword"
              placeholder="Tìm theo tên học viên, email..."
              clearable
              class="w-full"
              @input="handleKeywordInput"
              @clear="handleSearch"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>
          </div>

          <div class="md:col-span-3">
            <el-select
              v-model="filterForm.status"
              placeholder="Trạng thái"
              class="w-full"
              @change="handleSearch"
              clearable
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option label="Chờ duyệt" value="PENDING_REVIEW" />
              <el-option label="Đã hoàn thành" value="PUBLISHED" />
              <el-option label="Đang tạo bằng AI" value="GENERATING" />
              <el-option label="Lỗi tạo AI" value="FAILED" />
              <el-option label="Tất cả trạng thái" value="" />
            </el-select>
          </div>

          <div class="md:col-span-4 flex gap-2">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="-"
              start-placeholder="Từ ngày"
              end-placeholder="Đến ngày"
              value-format="YYYY-MM-DD"
              class="w-full !w-full"
              :prefix-icon="Calendar"
              @change="handleSearch"
            />
            <el-tooltip content="Làm mới dữ liệu" placement="top">
              <el-button
                :icon="Refresh"
                class="shadow-sm border-slate-200 hover:border-indigo-300 hover:text-indigo-600 transition-colors !px-3"
                @click="handleSearch"
              />
            </el-tooltip>
          </div>
        </div>

        <el-table
          v-loading="discStore.loading"
          :data="discStore.pendingReports"
          style="width: 100%; flex-grow: 1"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
          class="rounded-lg overflow-hidden border border-slate-100"
          row-key="id"
        >
          <el-table-column label="STT" width="70" align="center">
            <template #default="{ $index }">
              <span class="font-mono text-sm text-slate-400 font-semibold">
                {{
                  (discStore.reportFilter.page - 1) *
                    discStore.reportFilter.size +
                  $index +
                  1
                }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Học viên" min-width="320">
            <template #default="{ row }">
              <div class="flex items-center gap-3 py-1.5">
                <el-avatar
                  :size="40"
                  class="!bg-indigo-50 !text-indigo-600 font-bold border border-indigo-100 shadow-sm"
                >
                  {{
                    (row.userName || row.user_name || "U")
                      .charAt(0)
                      .toUpperCase()
                  }}
                </el-avatar>
                <div class="flex flex-col">
                  <span
                    class="font-bold text-slate-800 text-sm truncate max-w-[250px]"
                  >
                    {{ row.userName || row.user_name || "Unknown User" }}
                  </span>
                  <span
                    class="text-xs text-slate-500 mb-1 truncate max-w-[250px] font-mono"
                  >
                    {{ row.email }} &bull; ID: {{ row.id || row.report_id }}
                  </span>
                  <div class="flex">
                    <span
                      class="text-[10px] font-medium tracking-wide bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full border border-slate-200"
                    >
                      {{
                        (row.targetType || row.target_type) === "student"
                          ? "Học sinh"
                          : (row.targetType || row.target_type) ===
                              "undergraduate"
                            ? "Sinh viên ĐH"
                            : "Người đi làm"
                      }}
                    </span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="220" align="center">
            <template #default="{ row }">
              <div class="flex flex-col items-center gap-1.5">
                <el-tag
                  :type="getStatusTag(row.status).type"
                  effect="light"
                  round
                  class="!border-0 px-3 font-medium shadow-sm flex items-center gap-1.5"
                >
                  <span
                    v-if="
                      row.status === 'PENDING_REVIEW' ||
                      row.status === 'GENERATING'
                    "
                    class="w-1.5 h-1.5 rounded-full animate-pulse"
                    :class="
                      row.status === 'PENDING_REVIEW'
                        ? 'bg-orange-400'
                        : 'bg-slate-400'
                    "
                  ></span>
                  {{ getStatusTag(row.status).label }}
                </el-tag>

                <div
                  v-if="row.lockedBy || row.locked_by"
                  class="flex items-center justify-center gap-1 text-[11px] px-2.5 py-0.5 rounded-full border transition-all mt-0.5"
                  :class="[
                    (row.lockedBy || row.locked_by) === currentAdminId
                      ? 'bg-blue-50 text-blue-600 border-blue-200'
                      : 'bg-orange-50 text-orange-600 border-orange-200 animate-pulse',
                  ]"
                >
                  <el-icon :size="12"><Lock /></el-icon>
                  <span
                    class="font-semibold max-w-[110px] truncate"
                    :title="row.lockedByName || row.locked_by_name"
                  >
                    {{
                      (row.lockedBy || row.locked_by) === currentAdminId
                        ? "Bạn đang sửa"
                        : row.lockedByName || row.locked_by_name
                    }}
                  </span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Thời gian nộp" width="180" align="right">
            <template #default="{ row }">
              <div
                class="flex items-center justify-end gap-1.5 text-xs text-slate-500 font-mono"
              >
                <el-icon><Calendar /></el-icon>
                {{ formatDate(row.createdAt || row.created_at) }}
              </div>
            </template>
          </el-table-column>

          <el-table-column
            fixed="right"
            label="Thao tác"
            width="140"
            align="center"
          >
            <template #default="{ row }">
              <el-tooltip
                :content="
                  (row.lockedBy || row.locked_by) &&
                  (row.lockedBy || row.locked_by) !== currentAdminId
                    ? `Đang bị khóa bởi: ${row.lockedByName || row.locked_by_name}`
                    : 'Xem & Duyệt báo cáo'
                "
                placement="top"
              >
                <el-button
                  v-permission="'DISC_REPORT_EDIT_DRAFT'"
                  :type="
                    (row.lockedBy || row.locked_by) &&
                    (row.lockedBy || row.locked_by) !== currentAdminId
                      ? 'info'
                      : 'primary'
                  "
                  plain
                  size="small"
                  :icon="
                    (row.lockedBy || row.locked_by) &&
                    (row.lockedBy || row.locked_by) !== currentAdminId
                      ? Lock
                      : Edit
                  "
                  class="!rounded-lg !px-3 font-medium transition-all shadow-sm hover:shadow"
                  :disabled="
                    !!(
                      (row.lockedBy || row.locked_by) &&
                      (row.lockedBy || row.locked_by) !== currentAdminId
                    )
                  "
                  @click="handleReview(row)"
                >
                  {{
                    (row.lockedBy || row.locked_by) &&
                    (row.lockedBy || row.locked_by) !== currentAdminId
                      ? "Đã khóa"
                      : "Review"
                  }}
                </el-button>
              </el-tooltip>
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-12 text-center">
              <el-empty description="Không có báo cáo nào khớp với tìm kiếm" />
            </div>
          </template>
        </el-table>

        <div
          class="flex flex-col md:flex-row justify-between items-center mt-6 pt-4 border-t border-slate-100 gap-4"
        >
          <span class="text-sm text-slate-500">
            Tổng cộng
            <strong class="text-slate-800">{{
              discStore.totalReports || 0
            }}</strong>
            báo cáo
          </span>
          <el-pagination
            v-if="(discStore.totalReports || 0) > 0"
            v-model:current-page="discStore.reportFilter.page"
            v-model:page-size="discStore.reportFilter.size"
            :total="discStore.totalReports || 0"
            :page-sizes="[10, 20, 50]"
            layout="sizes, prev, pager, next"
            background
            class="justify-end"
            @current-change="handlePageChange"
            @size-change="handleSearch"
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
:deep(.el-date-editor) {
  --el-input-border-radius: 8px;
  box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.05) !important;
}
</style>
