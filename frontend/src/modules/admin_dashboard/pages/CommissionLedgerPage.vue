<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen flex flex-col">
    
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
        Sổ cái Hoa hồng <el-icon class="text-green-600"><Wallet /></el-icon>
      </h1>
      <p class="text-gray-500 text-sm mt-1">Đối soát và duyệt chi trả hoa hồng vào ví điện tử của Cộng tác viên.</p>
    </div>

    <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6 flex flex-wrap gap-4 items-end">
      <div class="w-48">
        <label class="text-xs font-bold text-gray-500 mb-1 block">Trạng thái</label>
        <el-select v-model="filterForm.status" placeholder="Tất cả" clearable @change="handleFilter">
          <el-option label="Đang chờ duyệt (PENDING)" value="PENDING" />
          <el-option label="Đã thanh toán (SETTLED)" value="SETTLED" />
        </el-select>
      </div>
      
      <div class="w-64">
        <label class="text-xs font-bold text-gray-500 mb-1 block">Tìm mã đơn hàng</label>
        <el-input v-model="filterForm.orderId" placeholder="VD: 10005" clearable :prefix-icon="Search" @keyup.enter="handleFilter" />
      </div>

      <el-button type="primary" :icon="Filter" @click="handleFilter" class="font-bold">Lọc Dữ Liệu</el-button>
      <el-button :icon="Refresh" @click="resetFilter">Làm mới</el-button>
    </div>

    <transition name="el-zoom-in-top">
      <div v-if="selectedIds.length > 0" class="bg-indigo-50 border border-indigo-200 p-3 rounded-xl mb-4 flex justify-between items-center shadow-sm">
        <div class="text-indigo-800 font-bold flex items-center gap-2">
          <el-icon class="text-xl"><Checked /></el-icon>
          Đã chọn {{ selectedIds.length }} giao dịch hợp lệ (PENDING)
        </div>
        <el-button type="success" :icon="Money" class="font-bold shadow-md shadow-green-200" :loading="commissionStore.settling" @click="handleBulkSettle">
          Duyệt Chi Trả Hàng Loạt
        </el-button>
      </div>
    </transition>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden flex-1 flex flex-col">
      <el-table 
        v-loading="commissionStore.loading" 
        :data="commissionStore.transactions" 
        style="width: 100%" 
        height="100%"
        stripe
        @selection-change="handleSelectionChange"
        :header-cell-style="{ background: '#f8fafc', color: '#475569' }"
      >
        <el-table-column type="selection" width="55" :selectable="canSelectRow" align="center" />

        <el-table-column label="Mã Giao dịch" width="120">
          <template #default="scope">
            <span class="font-mono font-bold text-gray-600">#TX-{{ scope.row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thời gian tạo" min-width="160">
          <template #default="scope">
            <div class="text-sm text-gray-700 font-medium">{{ formatDate(scope.row.created_at) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Thông tin CTV" min-width="180">
          <template #default="scope">
            <div class="font-bold text-gray-800">User ID: {{ scope.row.beneficiary_user_id }}</div>
            <div class="text-xs text-indigo-600 font-bold mt-1 bg-indigo-50 inline-block px-2 py-0.5 rounded border border-indigo-100">
              Hoa hồng từ F{{ scope.row.level_from }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Mã Đơn" width="100" align="center">
          <template #default="scope">
            <el-tag size="small" type="info" effect="plain" class="font-bold">#{{ scope.row.order_id }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thực nhận (Net)" min-width="150" align="right">
          <template #default="scope">
            <div class="text-xs text-gray-400 line-through mb-1">Gross: {{ formatCurrency(scope.row.gross_amount) }}</div>
            <div class="font-bold text-green-600 text-base">+ {{ formatCurrency(scope.row.net_amount) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="160" align="center">
          <template #default="scope">
            <el-tag 
              :type="scope.row.status === 'SETTLED' ? 'success' : 'warning'"
              effect="dark"
              class="font-bold shadow-sm"
              :class="scope.row.status === 'SETTLED' ? 'shadow-green-200 border-none' : 'shadow-yellow-200 border-none'"
            >
              {{ scope.row.status === 'SETTLED' ? 'Đã Thanh Toán' : 'Chờ Đối Soát' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="120" align="center" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'PENDING'"
              type="primary" 
              size="small" 
              plain
              class="font-bold"
              :loading="commissionStore.settling"
              @click="handleSettleSingle(scope.row.id)"
            >
              Duyệt
            </el-button>
            <span v-else class="text-gray-300 text-xl"><el-icon><Check /></el-icon></span>
          </template>
        </el-table-column>
      </el-table>

      <div class="px-6 py-4 border-t border-gray-100 flex justify-end bg-white">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          background
          layout="total, sizes, prev, pager, next"
          :total="commissionStore.totalElements"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAdminCommissionStore } from '../stores/admin-commission.store';
import { Wallet, Search, Filter, Refresh, Money, Checked, Check } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';
import type { AdminTransactionResponse } from '../services/admin-commission.service';

const commissionStore = useAdminCommissionStore();

// Trạng thái Filter & Phân trang
const filterForm = ref({ status: '', orderId: '' });
const pagination = ref({ page: 1, size: 20 });
const selectedIds = ref<number[]>([]);

onMounted(() => {
  loadData();
});

const loadData = async () => {
  await commissionStore.fetchTransactions({
    // Page của Spring Boot bắt đầu từ 0
    page: pagination.value.page - 1, 
    size: pagination.value.size,
    status: filterForm.value.status || undefined
    // Backend chưa hỗ trợ lọc orderId, bạn có thể bổ sung API sau
  });
  selectedIds.value = []; // Reset list chọn khi chuyển trang
};

const handleFilter = () => {
  pagination.value.page = 1;
  loadData();
};

const resetFilter = () => {
  filterForm.value = { status: '', orderId: '' };
  handleFilter();
};

// ==========================================
// BULK ACTION & SELECTION LOGIC
// ==========================================
// Chỉ cho phép tích chọn những dòng đang PENDING
const canSelectRow = (row: AdminTransactionResponse) => {
  return row.status === 'PENDING';
};

const handleSelectionChange = (val: AdminTransactionResponse[]) => {
  selectedIds.value = val.map(row => row.id);
};

const handleSettleSingle = async (id: number) => {
  await ElMessageBox.confirm('Bạn có chắc chắn muốn duyệt chi khoản hoa hồng này?', 'Xác nhận thanh toán', {
    confirmButtonText: 'Duyệt',
    cancelButtonText: 'Hủy',
    type: 'warning',
  });
  
  const success = await commissionStore.settleSingle(id);
  if (success) loadData();
};

const handleBulkSettle = async () => {
  await ElMessageBox.confirm(
    `Hệ thống sẽ tiến hành duyệt chi trả tiền vào ví cho ${selectedIds.value.length} CTV. Bạn có chắc chắn?`,
    'Xác nhận duyệt hàng loạt',
    {
      confirmButtonText: 'Duyệt tất cả',
      cancelButtonText: 'Hủy',
      type: 'warning',
    }
  );

  const success = await commissionStore.bulkSettle(selectedIds.value);
  if (success) loadData();
};

// ==========================================
// FORMATTERS
// ==========================================
const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 }).format(amount);
};

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('vi-VN', { 
    hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric' 
  });
};
</script>