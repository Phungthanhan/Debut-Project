<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen flex flex-col">
    
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
        Điều Phối Khách Hàng <el-icon class="text-orange-500"><Switch /></el-icon>
      </h1>
      <p class="text-gray-500 text-sm mt-1">Giám sát và phân bổ lại những khách hàng đang bị tắc nghẽn hoặc Sale bị quá tải.</p>
    </div>

    <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6 flex flex-wrap gap-4 items-end">
      <div class="w-56">
        <label class="text-xs font-bold text-gray-500 mb-1 block">Trạng thái Cột</label>
        <el-select v-model="filters.stage" placeholder="Tất cả trạng thái" clearable>
          <el-option label="Mới tạo (Cần gọi ngay)" value="NEW" />
          <el-option label="Đang tư vấn" value="CONTACTING" />
        </el-select>
      </div>

      <div class="w-56">
        <label class="text-xs font-bold text-gray-500 mb-1 block">Sale Phụ Trách</label>
        <el-select v-model="filters.assigneeId" placeholder="Tất cả Sale" clearable filterable>
          <el-option label="(Chưa phân công)" :value="-1" />
          <el-option v-for="sale in store.salesStaff" :key="sale.id" :label="sale.full_name" :value="sale.id" />
        </el-select>
      </div>
      
      <div class="w-64">
        <label class="text-xs font-bold text-gray-500 mb-1 block">Tìm tên/SĐT khách hàng</label>
        <el-input v-model="filters.keyword" placeholder="Nhập từ khóa..." clearable :prefix-icon="Search" />
      </div>

      <el-button type="primary" :icon="Refresh" @click="store.fetchData" :loading="store.loading">Làm Mới</el-button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden flex-1">
      <el-table 
        v-loading="store.loading" 
        :data="filteredLeads" 
        style="width: 100%" 
        height="600px"
        stripe
        :header-cell-style="{ background: '#f8fafc', color: '#475569' }"
      >
        <el-table-column label="Thông tin Khách" min-width="220">
          <template #default="scope">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-full flex items-center justify-center font-bold shrink-0"
                   :class="getLeadTypeColor(scope.row.lead_type)">
                {{ scope.row.student_name.charAt(0).toUpperCase() }}
              </div>
              <div>
                <div class="font-bold text-gray-800">{{ scope.row.student_name }}</div>
                <div class="text-xs text-gray-500 mt-0.5">Mã: #{{ scope.row.id }} • {{ scope.row.student_email }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Thời gian tạo" min-width="150" sortable sort-by="created_at">
          <template #default="scope">
            <div :class="{'text-red-500 font-bold': isStuck(scope.row)}">
              {{ formatDate(scope.row.created_at) }}
            </div>
            <div v-if="isStuck(scope.row)" class="text-[10px] bg-red-100 text-red-600 px-1 py-0.5 rounded inline-block mt-1 border border-red-200">
              <el-icon><Warning /></el-icon> Đang bị ngâm
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái (Cột)" min-width="150">
          <template #default="scope">
            <el-tag 
              :type="scope.row.current_stage === 'NEW' ? 'danger' : 'info'" 
              effect="plain"
              class="font-bold shadow-sm"
            >
              {{ scope.row.current_stage }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Người Phụ Trách (Sale)" width="280" fixed="right">
          <template #default="scope">
            <div class="flex items-center gap-2">
              <el-select 
  v-model="scope.row.assigned_to" 
  placeholder="Chưa có Sale" 
  filterable
  class="w-full"
  @change="handleInlineAssign(scope.row.id, $event)" 
>
                <template #prefix v-if="!scope.row.assigned_to">
                  <el-icon class="text-red-500 animate-pulse"><WarningFilled /></el-icon>
                </template>

                <el-option 
                  v-for="sale in store.salesStaff" 
                  :key="sale.id" 
                  :label="sale.full_name" 
                  :value="sale.id" 
                >
                  <span class="float-left">{{ sale.full_name }}</span>
                  <span class="float-right text-gray-400 text-xs text-right">
                    ID: {{ sale.id }}
                  </span>
                </el-option>
              </el-select>
            </div>
          </template>
        </el-table-column>
        
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useLeadDistributionStore } from '../stores/admin-lead-distribution.store';
import { Switch, Search, Refresh, Warning, WarningFilled } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';

const store = useLeadDistributionStore();

// Trạng thái Filters
const filters = ref({
  stage: '',
  assigneeId: null as number | null,
  keyword: ''
});

onMounted(() => {
  store.fetchData();
});

// ==========================================
// TÍNH TOÁN DỮ LIỆU & LỌC
// ==========================================
const filteredLeads = computed(() => {
  return store.leads.filter(lead => {
    // Lọc theo keyword (Tên hoặc ID)
    const matchKey = !filters.value.keyword || 
      lead.student_name.toLowerCase().includes(filters.value.keyword.toLowerCase()) ||
      lead.id.toString() === filters.value.keyword;
      
    // Lọc theo Cột
    const matchStage = !filters.value.stage || lead.current_stage === filters.value.stage;
    
    // Lọc theo Sale (Lưu ý: -1 là lọc những Lead CHƯA có Sale)
    let matchAssignee = true;
    if (filters.value.assigneeId === -1) {
      matchAssignee = lead.assigned_to === null;
    } else if (filters.value.assigneeId) {
      matchAssignee = lead.assigned_to === filters.value.assigneeId;
    }

    return matchKey && matchStage && matchAssignee;
  });
});

// Kiểm tra xem Lead này có bị "ngâm" quá 24h ở cột NEW không
const isStuck = (lead: any) => {
  if (!lead.created_at) return false;
  // Giả sử LeadStage.NEW được trả về là "NEW" hoặc "Mới tạo"
  if (lead.current_stage !== 'NEW' && !lead.current_stage.includes('Mới')) return false;

  const leadDate = new Date(lead.created_at).getTime();
  const now = new Date().getTime();
  const hoursDiff = (now - leadDate) / (1000 * 60 * 60);
  
  return hoursDiff > 24; // Cảnh báo đỏ nếu quá 24h
};

// ==========================================
// HÀNH ĐỘNG ĐIỀU CHUYỂN
// ==========================================
const handleInlineAssign = async (leadId: number, newSaleId: number) => {
  const sale = store.salesStaff.find(s => s.id === newSaleId);
  const saleName = sale ? sale.full_name : 'Sale này';

  await ElMessageBox.confirm(
    `Bạn đang điều chuyển khách hàng #${leadId} cho ${saleName}. Bạn có chắc chắn không?`,
    'Xác nhận điều chuyển',
    { confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy bỏ', type: 'warning' }
  ).then(async () => {
    await store.assignLead(leadId, newSaleId);
  }).catch(() => {
    // Hoàn tác dropdown nếu người dùng bấm Hủy (Load lại bảng)
    store.fetchData(); 
  });
};

// ==========================================
// FORMATTERS
// ==========================================
const formatDate = (dateStr: string) => {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleString('vi-VN', { 
    hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric' 
  });
};

const getLeadTypeColor = (type: string) => {
  if (type === 'HOT') return 'bg-red-100 text-red-600 border border-red-200';
  if (type === 'WARM') return 'bg-yellow-100 text-yellow-600 border border-yellow-200';
  return 'bg-gray-100 text-gray-500 border border-gray-200';
};
</script>