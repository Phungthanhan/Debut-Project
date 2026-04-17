<script setup lang="ts">
import { ref, onMounted, reactive } from "vue";
import { useRouter } from "vue-router";
import { debounce } from "lodash"; // Import lodash để search mượt
import {
  Search,
  View,
  Refresh,
  Download,
  DataAnalysis,
  Filter,
  Document,
  Calendar,
  User,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";
import DiscService, {
  type DiscAttemptResponse,
  type DiscTemplate,
} from "../../services/disc.service";

const router = useRouter();

// --- STATE ---
const loading = ref(false);
const tableData = ref<DiscAttemptResponse[]>([]);
const total = ref(0);
const templates = ref<DiscTemplate[]>([]);

// Bộ lọc
const filters = reactive({
  page: 1,
  limit: 10,
  keyword: "",
  templateId: null as number | null,
  status: "",
  dateRange: [] as string[],
});

// --- API ACTIONS ---

const fetchTemplates = async () => {
  try {
    const res = await DiscService.getTemplates({ page: 1, limit: 100 });
    if (res.code === 1000) {
      templates.value = res.result.content;
    }
  } catch (e) {
    console.error("Lỗi tải template filter", e);
  }
};

const fetchData = async () => {
  loading.value = true;
  try {
    const payload = {
      page: filters.page,
      limit: filters.limit,
      keyword: filters.keyword.trim() || undefined,
      templateId: filters.templateId || undefined,
      status: filters.status || undefined,
      dateFrom: filters.dateRange?.[0],
      dateTo: filters.dateRange?.[1],
    };

    const res = await DiscService.filterAttempts(payload);

    if (res.code === 1000) {
      const resultData = res.result as any;

      if (resultData && resultData.content) {
        tableData.value = resultData.content;

        // [FIX LỖI TỔNG BẰNG 0]: Lấy chính xác totalElements từ Object Page
        if (resultData.page && resultData.page.totalElements !== undefined) {
          total.value = resultData.page.totalElements;
        } else if (resultData.totalElements !== undefined) {
          total.value = resultData.totalElements;
        } else {
          total.value = resultData.content.length || 0;
        }
      } else if (Array.isArray(resultData)) {
        tableData.value = resultData;
        total.value = resultData.length;
      } else {
        tableData.value = [];
        total.value = 0;
      }
    }
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

// --- HANDLERS ---

const handleFilter = () => {
  filters.page = 1;
  fetchData();
};

// Thêm Debounce cho ô input tìm kiếm (để gõ xong nó tự tìm)
const debouncedSearch = debounce(handleFilter, 500);

const handleKeywordInput = () => {
  debouncedSearch();
};

const handleReset = () => {
  filters.keyword = "";
  filters.templateId = null;
  filters.status = "";
  filters.dateRange = [];
  handleFilter();
};

const handlePageChange = (page: number) => {
  filters.page = page;
  fetchData();
};

const handleViewDetail = (row: DiscAttemptResponse) => {
  router.push(`/admin/disc/results/${row.id}`);
};

// --- HELPERS (Màu sắc hiển thị) ---

const getDominantColor = (factor: string) => {
  switch (factor) {
    case "D":
      return "danger";
    case "I":
      return "warning";
    case "S":
      return "success";
    case "C":
      return "primary";
    default:
      return "info";
  }
};

const getStatusType = (status: string) => {
  switch (status) {
    case "SCORED":
      return "success";
    case "SUBMITTED":
      return "warning";
    case "DRAFT":
      return "info";
    default:
      return "info";
  }
};

const getStatusText = (status: string) => {
  switch (status) {
    case "SCORED":
      return "Đã có điểm";
    case "SUBMITTED":
      return "Đã nộp";
    case "DRAFT":
      return "Đang làm";
    default:
      return status;
  }
};

// --- LIFECYCLE ---
onMounted(() => {
  fetchTemplates();
  fetchData();
});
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
            class="flex items-center justify-center w-12 h-12 bg-green-50 text-green-600 rounded-xl"
          >
            <el-icon :size="24"><DataAnalysis /></el-icon>
          </div>
          <div>
            <h1 class="text-2xl font-bold text-slate-800 tracking-tight">
              Quản lý Kết quả thi
            </h1>
            <p class="text-slate-500 text-sm mt-1">
              Theo dõi toàn bộ lịch sử làm bài kiểm tra DISC của học viên.
            </p>
          </div>
        </div>

        <el-button
          v-permission="'DISC_ATTEMPT_VIEW_LIST'"
          type="success"
          plain
          size="large"
          class="!rounded-lg shadow-sm hover:shadow transition-shadow"
          :icon="Download"
        >
          Xuất Excel
        </el-button>
      </div>

      <div class="p-6 md:p-8 flex flex-col min-h-[600px]">
        <div
          class="bg-slate-50 border border-slate-200 rounded-xl p-4 mb-6 flex flex-col md:flex-row gap-4 items-center justify-between"
        >
          <div class="grid grid-cols-1 md:grid-cols-4 gap-4 w-full">
            <el-input
              v-model="filters.keyword"
              placeholder="Tìm theo Email / Tên user..."
              clearable
              class="w-full"
              @input="handleKeywordInput"
              @clear="handleFilter"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>

            <el-select
              v-model="filters.templateId"
              placeholder="Chọn bài Test"
              clearable
              filterable
              class="w-full"
              @change="handleFilter"
            >
              <template #prefix
                ><el-icon><Document /></el-icon
              ></template>
              <el-option
                v-for="item in templates"
                :key="item.id"
                :label="item.title"
                :value="item.id"
              />
            </el-select>

            <el-select
              v-model="filters.status"
              placeholder="Trạng thái"
              clearable
              class="w-full"
              @change="handleFilter"
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option label="Đã có điểm (Scored)" value="SCORED" />
              <el-option label="Đã nộp (Submitted)" value="SUBMITTED" />
              <el-option label="Đang làm (Draft)" value="DRAFT" />
            </el-select>

            <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="-"
              start-placeholder="Từ ngày"
              end-placeholder="Đến ngày"
              value-format="YYYY-MM-DD"
              class="w-full !w-full"
              :prefix-icon="Calendar"
              @change="handleFilter"
            />
          </div>

          <el-button
            type="info"
            plain
            class="md:ml-2 w-full md:w-auto h-[32px] md:h-[40px] !rounded-lg"
            :icon="Refresh"
            @click="handleReset"
          >
            Làm mới
          </el-button>
        </div>

        <el-table
          :data="tableData"
          v-loading="loading"
          style="width: 100%; flex-grow: 1"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
          class="rounded-lg overflow-hidden border border-slate-100"
        >
          <el-table-column label="STT" width="70" align="center">
            <template #default="{ $index }">
              <span class="font-mono text-sm text-slate-400 font-semibold">
                {{ (filters.page - 1) * filters.limit + $index + 1 }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Người dùng" min-width="220">
            <template #default="{ row }">
              <div class="flex items-center gap-3 py-1.5">
                <el-avatar
                  :size="40"
                  class="!bg-blue-50 !text-blue-600 font-bold border border-blue-100 shadow-sm"
                >
                  {{ row.email?.charAt(0).toUpperCase() || "U" }}
                </el-avatar>
                <div class="flex flex-col">
                  <span
                    class="font-semibold text-slate-800 text-sm truncate max-w-[180px]"
                  >
                    {{ row.email }}
                  </span>
                  <span class="text-xs text-slate-400 font-mono mt-0.5">
                    User ID: {{ row.userId }} &bull; KQ ID: {{ row.id }}
                  </span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Bài Test" min-width="200">
            <template #default="{ row }">
              <div class="flex flex-col">
                <span class="text-slate-700 font-medium">{{
                  row.templateTitle
                }}</span>
                <span class="text-xs text-slate-400 mt-0.5"
                  >Template ID: {{ row.templateId }}</span
                >
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Nhóm trội" width="140" align="center">
            <template #default="{ row }">
              <div v-if="row.dominantFactor">
                <el-tag
                  effect="dark"
                  :type="getDominantColor(row.dominantFactor)"
                  class="font-bold w-12 text-center !rounded-md shadow-sm"
                >
                  {{ row.dominantFactor }}
                </el-tag>
              </div>
              <span v-else class="text-slate-300 italic text-xs">--</span>
            </template>
          </el-table-column>

          <el-table-column label="Loại báo cáo" width="120" align="center">
            <template #default="{ row }">
              <el-tag
                v-if="row.resultLevel === 'FULL'"
                type="success"
                size="small"
                effect="plain"
                round
                class="!border-0 bg-green-50 text-green-600 font-semibold px-3"
              >
                FULL
              </el-tag>
              <el-tag
                v-else-if="row.resultLevel === 'BASIC'"
                type="info"
                size="small"
                effect="plain"
                round
                class="!border-0 bg-slate-100 text-slate-600 font-semibold px-3"
              >
                BASIC
              </el-tag>
              <span v-else class="text-slate-300">-</span>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="160">
            <template #default="{ row }">
              <div class="flex flex-col gap-1.5">
                <el-tag
                  :type="getStatusType(row.status)"
                  size="small"
                  effect="light"
                  round
                  class="w-fit !border-0 px-2.5 font-medium flex items-center gap-1.5"
                >
                  <span
                    v-if="row.status === 'DRAFT' || row.status === 'SUBMITTED'"
                    class="w-1.5 h-1.5 rounded-full animate-pulse"
                    :class="
                      row.status === 'SUBMITTED'
                        ? 'bg-orange-400'
                        : 'bg-slate-400'
                    "
                  ></span>
                  {{ getStatusText(row.status) }}
                </el-tag>
                <span class="text-xs text-slate-400 flex items-center gap-1">
                  <el-icon><Calendar /></el-icon>
                  {{ dayjs(row.createdAt).format("HH:mm DD/MM/YYYY") }}
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column width="120" fixed="right" align="center">
            <template #default="{ row }">
              <el-button
                v-permission="'DISC_ATTEMPT_VIEW_DETAIL'"
                type="primary"
                link
                class="!px-3 !py-1.5 hover:bg-blue-50 rounded-md transition-colors"
                :icon="View"
                @click="handleViewDetail(row)"
              >
                Chi tiết
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-12">
              <el-empty description="Không tìm thấy kết quả nào phù hợp" />
            </div>
          </template>
        </el-table>

        <div
          class="flex flex-col md:flex-row justify-between items-center mt-6 pt-4 border-t border-slate-100 gap-4"
        >
          <span class="text-sm text-slate-500">
            Hiển thị
            <strong class="text-slate-800">{{ tableData.length }}</strong> /
            <strong class="text-slate-800">{{ total || 0 }}</strong> kết quả
          </span>
          <el-pagination
            v-if="(total || 0) > 0"
            background
            layout="sizes, prev, pager, next"
            :total="total || 0"
            :current-page="filters.page"
            :page-size="filters.limit"
            :page-sizes="[10, 20, 50, 100]"
            class="justify-end"
            @current-change="handlePageChange"
            @size-change="
              (val: any) => {
                filters.limit = val;
                handleFilter();
              }
            "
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
