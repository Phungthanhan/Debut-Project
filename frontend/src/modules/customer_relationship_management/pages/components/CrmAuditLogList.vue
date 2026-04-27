<template>
  <div
    class="bg-white p-6 md:p-8 rounded-[24px] shadow-[0_8px_30px_rgb(0,0,0,0.04)] border border-slate-100"
  >
    <div
      class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 gap-4"
    >
      <div class="flex items-center gap-4">
        <div
          class="p-3 bg-indigo-50 text-indigo-600 rounded-2xl shadow-sm border border-indigo-100/50"
        >
          <svg
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
            stroke-width="1.5"
            stroke="currentColor"
            class="w-6 h-6"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M9 12.75 11.25 15 15 9.75m-3-7.036A11.959 11.959 0 0 1 3.598 6 11.99 11.99 0 0 0 3 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285Z"
            />
          </svg>
        </div>
        <div>
          <h2 class="text-2xl font-bold text-slate-800 tracking-tight">
            Nhật ký Hoạt động
          </h2>
          <p class="text-sm text-slate-500 mt-1 font-medium">
            Lưu vết toàn bộ thao tác thay đổi cấu hình, luồng bán hàng và quy
            trình.
          </p>
        </div>
      </div>

      <el-button
        @click="fetchLogs"
        class="!rounded-xl !h-11 !px-5 hover:!bg-slate-50 !border-slate-200 transition-all shadow-sm"
      >
        <template #icon>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
            stroke-width="2"
            stroke="currentColor"
            class="w-4 h-4 text-slate-600"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0 3.181 3.183a8.25 8.25 0 0 0 13.803-3.7M4.031 9.865a8.25 8.25 0 0 1 13.803-3.7l3.181 3.182m0-4.991v4.99"
            />
          </svg>
        </template>
        <span class="font-semibold text-slate-700">Làm mới</span>
      </el-button>
    </div>

    <div
      class="flex flex-wrap items-center gap-4 mb-8 bg-slate-50/50 p-3 md:p-4 rounded-[20px] border border-slate-100/80"
    >
      <el-input
        v-model="filters.keyword"
        placeholder="Tìm theo nội dung chi tiết..."
        clearable
        class="flex-1 min-w-[280px]"
        @input="handleFilterChange"
      >
        <template #prefix>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
            stroke-width="2"
            stroke="currentColor"
            class="w-4 h-4 text-slate-400"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="m21 21-5.197-5.197m0 0A7.5 7.5 0 1 0 5.196 5.196a7.5 7.5 0 0 0 10.607 10.607Z"
            />
          </svg>
        </template>
      </el-input>

      <el-select
        v-model="filters.actionType"
        placeholder="Phân loại hành động"
        clearable
        class="w-full md:w-56"
        @change="handleFilterChange"
      >
        <template #prefix>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
            stroke-width="2"
            stroke="currentColor"
            class="w-4 h-4 text-slate-400"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M12 3c2.755 0 5.455.232 8.083.678.533.09.917.556.917 1.096v1.044a2.25 2.25 0 0 1-.659 1.591l-5.432 5.432a2.25 2.25 0 0 0-.659 1.591v2.927a2.25 2.25 0 0 1-1.244 2.013L9.75 21v-6.568a2.25 2.25 0 0 0-.659-1.591L3.659 7.409A2.25 2.25 0 0 1 3 5.818V4.774c0-.54.384-1.006.917-1.096A48.32 48.32 0 0 1 12 3Z"
            />
          </svg>
        </template>
        <el-option label="Tất cả hành động" value="" />
        <el-option label="Tạo mới (Create)" value="CREATE" />
        <el-option label="Cập nhật (Update)" value="UPDATE" />
        <el-option label="Xóa (Delete)" value="DELETE" />
        <el-option label="Di dời (Move)" value="MOVE" />
        <el-option label="Cấp quyền / Giao việc" value="ASSIGN" />
      </el-select>

      <el-date-picker
        v-model="filters.dateRange"
        type="daterange"
        range-separator="→"
        start-placeholder="Từ ngày"
        end-placeholder="Đến ngày"
        format="DD/MM/YYYY"
        value-format="YYYY-MM-DD"
        class="w-full md:!w-72"
        @change="handleFilterChange"
      />

      <el-button
        @click="resetFilters"
        class="!rounded-xl !h-10 px-4 hover:!bg-red-50 hover:!text-red-500 hover:!border-red-200 transition-all !border-slate-200 !text-slate-600 bg-white shadow-sm font-medium"
      >
        Xóa bộ lọc
      </el-button>
    </div>

    <el-table
      :data="logs"
      v-loading="isLoading"
      stripe
      class="w-full border border-slate-100 overflow-hidden shadow-sm premium-table"
      :header-cell-style="{
        background: '#f8fafc',
        color: '#64748b',
        fontWeight: '700',
        fontSize: '12px',
        textTransform: 'uppercase',
        letterSpacing: '0.05em',
        padding: '14px 0',
      }"
    >
      <el-table-column label="Thời gian" width="180">
        <template #default="{ row }">
          <div class="flex items-center gap-2">
            <svg
              xmlns="http://www.w3.org/2000/svg"
              fill="none"
              viewBox="0 0 24 24"
              stroke-width="2"
              stroke="currentColor"
              class="w-4 h-4 text-slate-400"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="M12 6v6h4.5m4.5 0a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z"
              />
            </svg>
            <span class="text-sm text-slate-600 font-semibold">{{
              formatDate(row.createdAt)
            }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Người thực hiện" width="220">
        <template #default="{ row }">
          <div class="flex items-center gap-3">
            <el-avatar
              :size="32"
              class="bg-gradient-to-br from-indigo-100 to-indigo-50 text-indigo-600 font-bold text-sm shadow-sm border border-indigo-100"
            >
              {{ row.creatorName ? row.creatorName.charAt(0) : "A" }}
            </el-avatar>
            <span class="font-bold text-slate-700">{{
              row.creatorName || "Hệ thống"
            }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Hành động" width="220">
        <template #default="{ row }">
          <el-tag
            :type="getActionTypeColor(row.actionType)"
            round
            effect="plain"
            class="!border-none shadow-[0_2px_8px_rgba(0,0,0,0.04)] !px-4 !py-1.5 font-bold text-xs tracking-wide"
          >
            {{ formatActionName(row.actionType) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Chi tiết thao tác" min-width="300">
        <template #default="{ row }">
          <span class="text-sm text-slate-600 leading-relaxed">{{
            row.description
          }}</span>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty
          description="Không tìm thấy nhật ký nào phù hợp."
          :image-size="120"
        />
      </template>
    </el-table>

    <div class="mt-8 flex justify-end">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="totalItems"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        class="premium-pagination"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import dayjs from "dayjs";
import request from "@/shared/services/request";

const logs = ref([]);
const isLoading = ref(false);
const currentPage = ref(1);
const pageSize = ref(20);
const totalItems = ref(0);

// State cho bộ lọc
const filters = reactive({
  keyword: "",
  actionType: "",
  dateRange: null,
});

const fetchLogs = async () => {
  isLoading.value = true;
  try {
    // 1. Chuẩn bị Payload
    const payload = {
      page: currentPage.value - 1,
      size: pageSize.value,
    };

    if (filters.keyword.trim()) payload.keyword = filters.keyword;
    if (filters.actionType) payload.actionType = filters.actionType;
    if (filters.dateRange && filters.dateRange.length === 2) {
      payload.startDate = `${filters.dateRange[0]}T00:00:00`;
      payload.endDate = `${filters.dateRange[1]}T23:59:59`;
    }

    // 2. Gọi API
    const res = await request.get("/crm/settings/audit-logs", {
      params: payload,
    });

    // 3. 🌟 SỬA LỖI BÓC TÁCH JSON Ở ĐÂY
    const responseData = res.result || res.data || res; // Dự phòng các kiểu bọc data

    logs.value = responseData.content || [];
    // Lấy totalElements từ trong object "page"
    totalItems.value =
      responseData.page?.totalElements || responseData.totalElements || 0;
  } catch (error) {
    console.error("Lỗi tải nhật ký", error);
  } finally {
    isLoading.value = false;
  }
};

// --- LOGIC TÌM KIẾM (DEBOUNCE) ---
let searchTimeout = null;
const handleFilterChange = () => {
  currentPage.value = 1; // Khi lọc thì reset về trang 1
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    fetchLogs();
  }, 100);
};

const resetFilters = () => {
  filters.keyword = "";
  filters.actionType = "";
  filters.dateRange = null;
  currentPage.value = 1;
  fetchLogs();
};

const handlePageChange = (val) => {
  currentPage.value = val;
  fetchLogs();
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
  fetchLogs();
};

onMounted(() => {
  fetchLogs();
});

// --- UI Helpers ---
const formatDate = (dateStr) => dayjs(dateStr).format("DD/MM/YYYY HH:mm");

const getActionTypeColor = (type) => {
  if (type.includes("CREATE") || type.includes("APPROVE")) return "success";
  if (type.includes("UPDATE") || type.includes("ASSIGN")) return "warning";
  if (type.includes("DELETE")) return "danger";
  if (type.includes("MOVE")) return "primary";
  return "info";
};

// Đã loại bỏ toàn bộ Emoji rườm rà ở đây để UI nhìn Clean & Premium hơn
const formatActionName = (type) => {
  const map = {
    CREATE_PIPELINE: "Tạo Luồng",
    UPDATE_PIPELINE: "Sửa Luồng",
    DELETE_PIPELINE_FALLBACK: "Xóa & Di dời Luồng",
    CREATE_STAGE: "Tạo Bước",
    UPDATE_STAGE: "Sửa Bước",
    DELETE_STAGE: "Xóa Bước",
    MOVE_PIPELINE: "Di dời Khách hàng",
    ASSIGN_PIPELINE_CAPACITY: "Cấp sức chứa",
    ASSIGN_PIPELINE: "Phân quyền Luồng",
    APPROVE_KPI_REVISION: "Duyệt KPI",
  };
  return map[type] || type;
};
</script>

<style scoped>
/* CSS Override để làm Element Plus trông giống Tailwind xịn */
:deep(.el-input__wrapper),
:deep(.el-select:not(.el-select--disabled) .el-input__wrapper) {
  box-shadow: none !important;
  background-color: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 6px 14px;
  transition: all 0.2s ease;
}
:deep(.el-input__wrapper:hover),
:deep(.el-select:not(.el-select--disabled) .el-input__wrapper:hover) {
  border-color: #cbd5e1;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02) !important;
}
:deep(.el-input__wrapper.is-focus),
:deep(.el-select .el-input.is-focus .el-input__wrapper) {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1) !important;
}

/* Date picker specific */
:deep(.el-date-editor.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: none !important;
  border: 1px solid #e2e8f0;
}
:deep(.el-date-editor.el-input__wrapper:hover) {
  border-color: #cbd5e1;
}

/* Premium Table Styling */
.premium-table {
  border-radius: 16px;
}
:deep(.el-table th.el-table__cell) {
  border-bottom: 2px solid #f1f5f9 !important;
}
:deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid #f8fafc;
  padding: 16px 0;
}
:deep(
  .el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell
) {
  background-color: #f8fafc;
}
:deep(.el-table__row:hover > td.el-table__cell) {
  background-color: #f1f5f9 !important;
}
</style>
