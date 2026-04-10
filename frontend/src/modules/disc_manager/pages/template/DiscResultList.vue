<script setup lang="ts">
import { ref, onMounted, reactive } from "vue";
import { useRouter } from "vue-router";
import { Search, View, Refresh, Download } from "@element-plus/icons-vue";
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
      keyword: filters.keyword,
      templateId: filters.templateId || undefined,
      status: filters.status || undefined,
      dateFrom: filters.dateRange?.[0],
      dateTo: filters.dateRange?.[1],
    };

    const res = await DiscService.filterAttempts(payload);

    if (res.code === 1000) {
      tableData.value = res.result.content;
      total.value = res.result.totalElements;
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
  <div class="p-6 bg-slate-50 min-h-screen font-sans">
    <div
      class="mb-6 flex flex-col md:flex-row md:items-center justify-between gap-4"
    >
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Quản lý Kết quả thi</h1>
        <p class="text-slate-500 text-sm mt-1">
          Theo dõi toàn bộ lịch sử làm bài kiểm tra DISC của học viên
        </p>
      </div>

      <el-button v-permission="'DISC_ATTEMPT_VIEW_LIST'" plain :icon="Download"
        >Xuất Excel</el-button
      >
    </div>

    <div class="bg-white p-5 rounded-xl shadow-sm border border-slate-200 mb-6">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
        <el-input
          v-model="filters.keyword"
          placeholder="Tìm theo Email / Tên user..."
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleFilter"
          @change="handleFilter"
          @clear="handleFilter"
        />

        <el-select
          v-model="filters.templateId"
          placeholder="Chọn bài Test"
          clearable
          filterable
          class="w-full"
          @change="handleFilter"
        >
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
          @change="handleFilter"
        />
      </div>

      <div class="mt-4 flex justify-end gap-2">
        <el-button :icon="Refresh" @click="handleReset"
          >Làm mới bộ lọc</el-button
        >
      </div>
    </div>

    <div
      class="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden"
    >
      <el-table
        :data="tableData"
        v-loading="loading"
        style="width: 100%"
        header-cell-class-name="!bg-slate-50 !text-slate-600 uppercase text-xs font-bold"
      >
        <el-table-column prop="id" label="#" width="70" align="center" />

        <el-table-column label="Người dùng" min-width="220">
          <template #default="{ row }">
            <div class="flex items-center gap-3 py-2">
              <el-avatar
                :size="36"
                class="!bg-blue-100 !text-blue-600 font-bold border border-blue-200"
              >
                {{ row.email?.charAt(0).toUpperCase() || "U" }}
              </el-avatar>

              <div class="flex flex-col">
                <span
                  class="font-semibold text-slate-700 text-sm truncate max-w-[180px]"
                >
                  {{ row.email }}
                </span>
                <span class="text-xs text-slate-400">ID: {{ row.userId }}</span>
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
              <span class="text-xs text-slate-400"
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
                class="font-bold w-12 text-center"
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
              >FULL</el-tag
            >
            <el-tag
              v-else-if="row.resultLevel === 'BASIC'"
              type="info"
              size="small"
              effect="plain"
              >BASIC</el-tag
            >
            <span v-else class="text-slate-300">-</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="160">
          <template #default="{ row }">
            <div class="flex flex-col gap-1">
              <el-tag
                :type="getStatusType(row.status)"
                size="small"
                class="w-fit"
              >
                {{ getStatusText(row.status) }}
              </el-tag>
              <span class="text-xs text-slate-400">
                {{ dayjs(row.createdAt).format("HH:mm DD/MM/YYYY") }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              v-permission="'DISC_ATTEMPT_VIEW_DETAIL'"
              link
              type="primary"
              :icon="View"
              @click="handleViewDetail(row)"
            >
              Chi tiết
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="Không có dữ liệu phù hợp" />
        </template>
      </el-table>

      <div class="p-4 flex justify-end border-t border-slate-100 bg-white">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-size="filters.limit"
          :page-sizes="[10, 20, 50, 100]"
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
</template>

<style scoped>
.el-table th {
  background-color: #f8fafc !important;
}
</style>
