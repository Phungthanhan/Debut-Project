<!-- frontend/src/modules/system_governance/pages/AuditLogView.vue -->
<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h1 class="page-title">Nhật ký Hệ thống</h1>
        <p class="page-subtitle">
          Theo dõi lịch sử thay đổi dữ liệu và bảo mật.
        </p>
      </div>
      <div class="header-actions">
        <el-button @click="refreshData" :loading="store.isLoading" circle>
          <el-icon><Refresh /></el-icon>
        </el-button>
        <el-button type="primary" @click="handleExport">
          <el-icon class="mr-2"><Download /></el-icon> Xuất báo cáo
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card mb-4">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-input
            v-model="filters.keyword"
            placeholder="Tìm theo Email, Action..."
            :prefix-icon="Search"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </el-col>
        <el-col :span="6">
          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="Từ ngày"
            end-placeholder="Đến ngày"
            style="width: 100%"
            value-format="YYYY-MM-DD"
            @change="handleSearch"
          />
        </el-col>
        <el-col :span="5">
          <el-select
            v-model="filters.actionType"
            placeholder="Loại hành động"
            clearable
            filterable
            style="width: 100%"
            @change="handleSearch"
          >
            <el-option
              v-for="action in store.actionTypes"
              :key="action"
              :label="action"
              :value="action"
            />
          </el-select>
        </el-col>
        <el-col :span="5" class="text-right">
          <el-button type="primary" @click="handleSearch" icon="Filter"
            >Lọc dữ liệu</el-button
          >
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table
        :data="store.auditLogs"
        style="width: 100%"
        v-loading="store.isLoading"
        :header-cell-style="{ background: '#f8fafc', color: '#64748b' }"
      >
        <el-table-column label="Thời gian" width="180">
          <template #default="{ row }">
            <div class="time-col">
              <span class="date">{{ formatDate(row.createdAt).date }}</span>
              <span class="time">{{ formatDate(row.createdAt).time }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Người thực hiện" min-width="220">
          <template #default="{ row }">
            <div class="actor-col">
              <el-avatar :size="32" :style="{ background: stringToColor(row.actorEmail) }">
                {{ row.actorEmail?.charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="actor-info">
                <span class="email">{{ row.actorEmail }}</span>
                <el-tag size="small" type="info" effect="plain" class="role-tag">
                  {{ row.actorRole }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="150">
          <template #default="{ row }">
            <el-tag :type="getActionColor(row.action)" effect="light" round>
              {{ row.action }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Đối tượng" width="180">
          <template #default="{ row }">
            <el-tag type="info" effect="plain" class="entity-tag">
              {{ row.targetEntity }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Chi tiết" min-width="120" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">
              Xem JSON
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="Không tìm thấy nhật ký nào." />
        </template>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="100"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="showModal"
      title="Chi tiết Thay đổi"
      width="600px"
      align-center
    >
      <div class="json-viewer">
        <pre>{{ selectedLogDetails }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useSuperAdminStore } from '@/modules/system_governance/stores/super-admin.store';
import { Search, Refresh, Download, Filter } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const store = useSuperAdminStore();
const showModal = ref(false);
const selectedLogDetails = ref("");

const filters = reactive({
  keyword: "",
  dateRange: null as string[] | null, // Fix kiểu dữ liệu
  actionType: "",
});

onMounted(() => {
  // 1. Lấy dữ liệu ban đầu
  handleSearch();
  // 2. Lấy danh sách Action cho dropdown
  store.fetchAuditActions();
});

// --- Handlers ---

// 🔥 SỬA QUAN TRỌNG: Đóng gói tham số lọc
const getFilterParams = (page: number) => {
  const params: any = {
    page: page,
    limit: 20,
    // Nếu chuỗi rỗng thì gửi undefined để Backend nhận là null (bỏ qua lọc)
    search: filters.keyword ? filters.keyword.trim() : undefined,
    action: filters.actionType || undefined,
  };

  // Tách mảng ngày thành from_date và to_date
  if (filters.dateRange && filters.dateRange.length === 2) {
    params.from_date = filters.dateRange[0];
    params.to_date = filters.dateRange[1];
  }

  return params;
};

const handleSearch = () => {
  const params = getFilterParams(1); // Luôn reset về trang 1 khi bấm Lọc
  store.fetchAuditLogs(params);
};

const handlePageChange = (page: number) => {
  const params = getFilterParams(page); // Giữ nguyên bộ lọc hiện tại, chỉ đổi trang
  store.fetchAuditLogs(params);
};

const refreshData = () => {
  filters.keyword = "";
  filters.dateRange = null;
  filters.actionType = "";
  handleSearch();
  ElMessage.success("Đã làm mới dữ liệu");
};

// ... (Các hàm viewDetail, formatDate, getActionColor giữ nguyên) ...
const viewDetail = (row: any) => {
  try {
    const before = row.beforeData ? JSON.parse(row.beforeData) : "Không có";
    const after = row.afterData ? JSON.parse(row.afterData) : "Không có";
    selectedLogDetails.value = JSON.stringify(
      { TRƯỚC: before, SAU: after },
      null,
      2,
    );
  } catch (e) {
    selectedLogDetails.value = `Before: ${row.beforeData}\nAfter: ${row.afterData}`;
  }
  showModal.value = true;
};

// ... (Các helper stringToColor, handleExport giữ nguyên) ...
const formatDate = (isoStr: string) => {
  if (!isoStr) return { date: "--", time: "--" };
  const d = new Date(isoStr);
  return {
    date: d.toLocaleDateString("vi-VN"),
    time: d.toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" }),
  };
};
const getActionColor = (action: string) => {
  if (action?.includes("CREATE")) return "success";
  if (action?.includes("UPDATE")) return "warning";
  if (action?.includes("DELETE")) return "danger";
  return "info";
};
const stringToColor = (str: string) => {
  let hash = 0;
  if (!str) return "#ccc";
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash);
  }
  const c = (hash & 0x00ffffff).toString(16).toUpperCase();
  return "#" + "00000".substring(0, 6 - c.length) + c;
};
const handleExport = () => {
  ElMessage.info("Tính năng đang phát triển");
};
</script>

<style scoped>
.page-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  background: #f8fafc;
  min-height: 100vh;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}
.page-subtitle {
  color: #64748b;
  font-size: 14px;
  margin: 4px 0 0;
}

.filter-card {
  border-radius: 8px;
  border: none;
}
.table-card {
  border-radius: 8px;
  border: none;
  overflow: hidden;
}

/* Table Columns */
.time-col {
  display: flex;
  flex-direction: column;
}
.time-col .date {
  font-weight: 600;
  color: #334155;
  font-size: 13px;
}
.time-col .time {
  font-size: 12px;
  color: #94a3b8;
}

.actor-col {
  display: flex;
  align-items: center;
  gap: 10px;
}
.actor-info {
  display: flex;
  flex-direction: column;
}
.actor-info .email {
  font-weight: 500;
  font-size: 13px;
  color: #1e293b;
}
.actor-info .role-hint {
  font-size: 11px;
  color: #64748b;
}

.entity-tag {
  font-family: monospace;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}
.json-viewer {
  background: #1e293b;
  color: #a5b4fc;
  padding: 16px;
  border-radius: 6px;
  max-height: 400px;
  overflow: auto;
  font-family: "Consolas", monospace;
  font-size: 12px;
}

.mb-4 {
  margin-bottom: 16px;
}
.text-right {
  text-align: right;
}

.role-tag {
  font-size: 10px;
  height: 18px;
  line-height: 16px;
  margin-top: 2px;
  border: none;
  padding: 0 4px;
  background-color: #f1f5f9;
  color: #64748b;
}
</style>
