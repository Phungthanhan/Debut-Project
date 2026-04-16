<template>
  <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
    <div class="flex justify-between items-center mb-6">
      <div>
        <h2 class="text-xl font-black text-slate-800">🛡️ Nhật ký Hoạt động Hệ thống</h2>
        <p class="text-sm text-slate-500 mt-1">Lưu vết toàn bộ thao tác thay đổi cấu hình, luồng bán hàng và quy trình.</p>
      </div>
      <el-button @click="fetchLogs" icon="el-icon-refresh" circle></el-button>
    </div>

    <div class="flex flex-wrap gap-3 mb-6 bg-slate-50 p-3 rounded-xl border border-slate-100">
      <el-input 
        v-model="filters.keyword" 
        placeholder="🔍 Tìm theo nội dung chi tiết..." 
        clearable 
        class="w-72 !rounded-lg"
        @input="handleFilterChange"
      />
      
      <el-select 
        v-model="filters.actionType" 
        placeholder="⚡ Phân loại hành động" 
        clearable 
        class="w-56 !rounded-lg"
        @change="handleFilterChange"
      >
        <el-option label="Tất cả hành động" value="" />
        <el-option label="➕ Tạo mới (Create)" value="CREATE" />
        <el-option label="✏️ Cập nhật (Update)" value="UPDATE" />
        <el-option label="🗑️ Xóa (Delete)" value="DELETE" />
        <el-option label="🚚 Di dời (Move)" value="MOVE" />
        <el-option label="⚙️ Cấp quyền / Giao việc" value="ASSIGN" />
      </el-select>

      <el-date-picker
        v-model="filters.dateRange"
        type="daterange"
        range-separator="-"
        start-placeholder="Từ ngày"
        end-placeholder="Đến ngày"
        format="DD/MM/YYYY"
        value-format="YYYY-MM-DD"
        class="!w-64 !rounded-lg"
        @change="handleFilterChange"
      />

      <el-button @click="resetFilters" class="!rounded-lg" plain>Xóa lọc</el-button>
    </div>

    <el-table :data="logs" v-loading="isLoading" stripe class="w-full border border-slate-100 rounded-lg overflow-hidden">
      <el-table-column label="Thời gian" width="180">
        <template #default="{ row }">
          <span class="text-xs text-slate-500 font-bold bg-slate-100 px-2 py-1 rounded">{{ formatDate(row.createdAt) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="Người thực hiện" width="180">
        <template #default="{ row }">
          <div class="flex items-center gap-2">
            <el-avatar :size="24" class="bg-indigo-100 text-indigo-600 font-black text-xs">
              {{ row.creatorName ? row.creatorName.charAt(0) : 'A' }}
            </el-avatar>
            <span class="font-bold text-slate-700">{{ row.creatorName || 'Hệ thống' }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Hành động" width="220">
        <template #default="{ row }">
          <el-tag :type="getActionTypeColor(row.actionType)" effect="light" class="!font-bold !border-none text-xs">
            {{ formatActionName(row.actionType) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Chi tiết thao tác" min-width="300">
        <template #default="{ row }">
          <span class="text-sm text-slate-700">{{ row.description }}</span>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="Không tìm thấy nhật ký nào phù hợp." />
      </template>
    </el-table>

    <div class="mt-6 flex justify-end">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="totalItems"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import dayjs from 'dayjs';
import request from '@/shared/services/request'; 

const logs = ref([]);
const isLoading = ref(false);
const currentPage = ref(1);
const pageSize = ref(20);
const totalItems = ref(0);

// State cho bộ lọc
const filters = reactive({
  keyword: '',
  actionType: '',
  dateRange: null
});

const fetchLogs = async () => {
  isLoading.value = true;
  try {
    // 1. Chuẩn bị Payload
    const payload = {
      page: currentPage.value - 1,
      size: pageSize.value
    };

    if (filters.keyword.trim()) payload.keyword = filters.keyword;
    if (filters.actionType) payload.actionType = filters.actionType;
    if (filters.dateRange && filters.dateRange.length === 2) {
      payload.startDate = `${filters.dateRange[0]}T00:00:00`;
      payload.endDate = `${filters.dateRange[1]}T23:59:59`;
    }

    // 2. Gọi API
    const res = await request.get('/crm/settings/audit-logs', { params: payload });
    
    // 3. 🌟 SỬA LỖI BÓC TÁCH JSON Ở ĐÂY
    const responseData = res.result || res.data || res; // Dự phòng các kiểu bọc data
    
    logs.value = responseData.content || [];
    // Lấy totalElements từ trong object "page"
    totalItems.value = responseData.page?.totalElements || responseData.totalElements || 0;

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
  }, 500); 
};

const resetFilters = () => {
  filters.keyword = '';
  filters.actionType = '';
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
const formatDate = (dateStr) => dayjs(dateStr).format('DD/MM/YYYY HH:mm');

const getActionTypeColor = (type) => {
  if (type.includes('CREATE') || type.includes('APPROVE')) return 'success';
  if (type.includes('UPDATE') || type.includes('ASSIGN')) return 'warning';
  if (type.includes('DELETE')) return 'danger';
  if (type.includes('MOVE')) return 'primary';
  return 'info';
};

const formatActionName = (type) => {
  const map = {
    'CREATE_PIPELINE': '➕ Tạo Luồng',
    'UPDATE_PIPELINE': '✏️ Sửa Luồng',
    'DELETE_PIPELINE_FALLBACK': '🚨 Xóa & Di dời Luồng',
    'CREATE_STAGE': '➕ Tạo Bước',
    'UPDATE_STAGE': '✏️ Sửa Bước',
    'DELETE_STAGE': '🗑️ Xóa Bước',
    'MOVE_PIPELINE': '🚚 Di dời Khách hàng',
    'ASSIGN_PIPELINE_CAPACITY': '⚙️ Cấp sức chứa',
    'ASSIGN_PIPELINE': '⚙️ Phân quyền Luồng',
    'APPROVE_KPI_REVISION': '✅ Duyệt KPI'
  };
  return map[type] || type; // Nếu không có trong map thì in ra chữ gốc
};
</script>