// frontend/src/modules/customer_relationship_management/pages/CrmLeadPoolPage.vue
<template>
  <div class="p-6 max-w-[1600px] mx-auto min-h-[calc(100vh-80px)] flex flex-col animate-fade-in">
    
    <el-alert
      v-if="!store.myProfile && !store.isLoading"
      type="warning"
      show-icon
      :closable="false"
      class="mb-6 !rounded-2xl border-2 border-orange-100 bg-orange-50/80 p-4"
    >
      <template #title>
        <div class="flex items-center gap-2 font-black text-orange-800 text-base">
          <ShieldAlert class="w-5 h-5" /> Tài khoản của bạn chưa được cấp quyền nhận khách
        </div>
      </template>
      <p class="text-sm font-medium text-orange-700 mt-2 leading-relaxed">
        Vui lòng liên hệ Admin để tạo 'Hồ sơ Sale' và thiết lập sức chứa (Max Capacity) trước khi có thể bốc khách từ Ao.
      </p>
    </el-alert>

    <div class="flex flex-col lg:flex-row lg:justify-between lg:items-end gap-6 mb-8">
      <div class="flex-1">
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <div class="p-2.5 bg-gradient-to-br from-emerald-500 to-teal-400 text-white rounded-2xl shadow-lg shadow-emerald-200">
            <FishSymbol class="w-6 h-6" />
          </div>
          Ao Khách Hàng (Lead Pool)
        </h1>
        <p class="text-slate-500 mt-2 font-medium ml-14">Tra cứu và bốc khách hàng "vô chủ" từ Marketing vào luồng chăm sóc của bạn</p>
      </div>

      <div class="flex flex-col gap-2">
        <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1 flex items-center gap-1.5">
          <Target class="w-3 h-3" /> Bước 1: Chọn Ao muốn xem
        </span>
        <el-select 
          v-model="filterParams.pipelineId" 
          placeholder="Chọn Luồng Bán Hàng..." 
          class="!w-72 custom-select" 
          size="large"
          @change="handleSearch"
        >
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      
      <el-button 
        type="primary" 
        size="large" 
        class="!rounded-2xl !font-black h-12 px-8 transition-all !bg-indigo-600 !border-none shadow-xl shadow-indigo-200 disabled:!bg-slate-200 disabled:!shadow-none"
        :disabled="selectedLeadIds.length === 0 || !store.myProfile"
        :loading="store.isClaiming"
        @click="handleClaimLeads"
      >
        <DownloadCloud class="w-5 h-5 mr-2" />
        NHẬN {{ selectedLeadIds.length > 0 ? selectedLeadIds.length : '' }} KHÁCH HÀNG
      </el-button>
    </div>

    <template v-if="filterParams.pipelineId">
      <!-- BỘ LỌC TÌM KIẾM -->
      <div class="bg-white p-5 rounded-3xl border border-slate-100 mb-6 flex flex-wrap gap-4 items-center shadow-sm shrink-0">
        <el-input v-model="filterParams.keyword" placeholder="Tìm tên, SĐT, Email..." class="!w-64 custom-input" clearable @keyup.enter="handleSearch">
          <template #prefix><Search class="w-4 h-4 text-slate-400" /></template>
        </el-input>
        
        <el-select v-model="filterParams.utmSource" placeholder="Nguồn (UTM)" class="!w-44" clearable @change="handleSearch">
          <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
        </el-select>

        <el-date-picker
          v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" 
          range-separator="-" start-placeholder="Từ ngày" end-placeholder="Đến ngày"
          class="!w-72 custom-date-picker" @change="handleSearch"
        />

        <div v-if="store.myProfile" class="ml-auto flex flex-col items-end">
          <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1">Sức chứa của bạn</span>
          <div class="flex items-center gap-2 bg-indigo-50 px-3 py-1.5 rounded-lg border border-indigo-100">
            <Activity class="w-4 h-4 text-indigo-500" />
            <span class="text-sm font-black text-indigo-700">{{ store.myProfile.currentLeadsCount }} <span class="text-indigo-400">/</span> {{ store.myProfile.maxLeadsCapacity }}</span>
          </div>
        </div>
      </div>

      <!-- BẢNG DANH SÁCH KHÁCH HÀNG -->
      <div class="bg-white border border-slate-100 rounded-3xl overflow-hidden shadow-sm flex-1 flex flex-col">
        <el-table 
          :data="store.leads" 
          v-loading="store.isLoading"
          @selection-change="handleSelectionChange"
          :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '900', fontSize: '11px', textTransform: 'uppercase' }"
          class="flex-1 premium-table"
        >
          <!-- 🌟 Khóa checkbox nếu khách đã có chủ -->
          <el-table-column type="selection" width="60" align="center" :selectable="canSelectLead" />
          
          <el-table-column label="Thông tin khách hàng" min-width="280">
            <template #default="{ row }">
              <div class="flex items-center gap-4 py-1">
                <div class="w-11 h-11 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center font-black border border-indigo-100 shrink-0">
                  {{ (row.studentName || row.fullName || 'U').charAt(0).toUpperCase() }}
                </div>
                <div class="min-w-0">
                  <p class="font-bold text-slate-800 text-sm truncate" :title="row.studentName || row.fullName">{{ row.studentName || row.fullName || 'Khách vãng lai' }}</p>
                  <p class="text-xs text-slate-400 font-bold mt-0.5 flex items-center gap-1.5">
                    <Phone class="w-3 h-3 text-indigo-400" /> {{ row.phone || 'Chưa có SĐT' }}
                  </p>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Tình trạng" width="160" align="center">
            <template #default="{ row }">
              <div v-if="!row.assignedTo" class="bg-amber-50 text-amber-600 font-black px-2 py-1.5 rounded-lg text-[10px] border border-amber-100 uppercase tracking-widest flex items-center justify-center gap-1">
                <Inbox class="w-3 h-3" /> Khách vô chủ
              </div>
              <div v-else class="bg-slate-100 text-slate-500 font-black px-2 py-1.5 rounded-lg text-[10px] border border-slate-200 uppercase tracking-widest flex items-center justify-center gap-1">
                <LockIcon class="w-3 h-3" /> Đã có người nhận
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Người phụ trách" min-width="240">
            <template #default="{ row }">
              <div v-if="row.assignedTo" class="flex items-center gap-3">
                <div class="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-black shadow-sm border border-indigo-100 shrink-0">
                  {{ row.assigneeEmail ? row.assigneeEmail.charAt(0).toUpperCase() : 'S' }}
                </div>
                <div class="flex flex-col min-w-0">
                  <span class="font-bold text-slate-800 text-sm truncate" :title="row.assigneeEmail">
                    {{ row.assigneeEmail || 'Chưa cập nhật Email' }}
                  </span>
                  <div class="flex items-center gap-1.5 mt-0.5">
                    <User class="w-3 h-3 text-slate-400" />
                    <span class="text-[10px] text-slate-500 font-bold uppercase tracking-wider">ID: #{{ row.assignedTo }}</span>
                  </div>
                </div>
              </div>
              <el-tag v-else type="warning" class="!bg-orange-50 !text-orange-600 !border-none !font-black !rounded-md uppercase tracking-wider text-[10px]">Chưa có chủ</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Doanh thu dự kiến" width="160" align="right">
            <template #default="{ row }">
              <span class="font-black text-emerald-600">{{ formatCurrency(row.expectedRevenue) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Nguồn đổ về" width="140" align="center">
            <template #default="{ row }">
              <span class="text-[10px] font-black text-slate-500 bg-slate-100 px-2 py-1 rounded-md uppercase tracking-tighter">
                {{ row.utmSource || 'DIRECT' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Thời gian" width="160" align="center">
            <template #default="{ row }">
              <span class="text-slate-400 text-xs font-bold flex items-center justify-center gap-1.5">
                <Clock class="w-3 h-3" /> {{ formatDate(row.createdAt) }}
              </span>
            </template>
          </el-table-column>
          
          <el-table-column label="Chi tiết" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button circle @click="openDetail(row.id)" class="!bg-slate-50 !border-none hover:!bg-indigo-50 hover:!text-indigo-600 transition-colors">
                <Eye class="w-4 h-4" />
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-20 flex flex-col items-center justify-center">
              <Ghost class="w-16 h-16 text-slate-200 mb-4" />
              <p class="font-bold text-slate-400">Không tìm thấy khách hàng nào phù hợp bộ lọc.</p>
            </div>
          </template>
        </el-table>

        <div class="p-5 border-t border-slate-50 flex justify-between items-center bg-slate-50/30">
          <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-2">Tổng cộng: {{ store.totalElements }} kết quả</span>
          <el-pagination
            v-model:current-page="filterParams.page" v-model:page-size="filterParams.size"
            layout="total, prev, pager, next" :total="store.totalElements || 0" @current-change="loadData" background
          />
        </div>
      </div>
    </template>

    <div v-else class="flex-1 flex flex-col items-center justify-center bg-slate-50/50 rounded-3xl border-2 border-dashed border-slate-200 mt-6">
      <Fish class="w-16 h-16 text-slate-300 mb-4 opacity-50" />
      <h3 class="text-slate-500 font-black uppercase tracking-widest text-lg">Vui lòng chọn một luồng bán hàng để xem Ao khách hàng</h3>
      <p class="text-slate-400 text-sm mt-2 font-medium">Mỗi luồng sẽ có danh sách khách hàng và quy trình chăm sóc khác nhau.</p>
    </div>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useCrmLeadPoolStore } from '../stores/crm-lead-pool.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import dayjs from 'dayjs';
import { ElMessageBox } from 'element-plus';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';
import { 
  FishSymbol, Fish, Target, DownloadCloud, Search, 
  Activity, Phone, Clock, Eye, ShieldAlert, 
  Inbox, Lock as LockIcon, Ghost, User
} from 'lucide-vue-next';

const store = useCrmLeadPoolStore();
const settingsStore = useCrmSettingsStore();
const authStore = useAuthStore();
const leadDetailDrawerRef = ref<any>(null);

const filterParams = reactive({
  page: 1, 
  size: 20, 
  keyword: '', 
  utmSource: '', 
  fromDate: '', 
  toDate: '',
  pipelineId: null as number | null,
});
const dateRange = ref([]);
const selectedLeadIds = ref<number[]>([]);

onMounted(async () => {
  await settingsStore.fetchPipelines();
  await settingsStore.fetchLeadSources(); // Lấy bộ lọc UTM
  
  if (authStore.user?.id) {
    await store.fetchMyProfile(authStore.user.id);
  }
});

// 🌟 Logic: Chỉ cho phép tick chọn những Lead CHƯA CÓ CHỦ (assignedTo == null)
const canSelectLead = (row: any) => {
  return !row.assignedTo;
};

const loadData = () => {
  if (!filterParams.pipelineId) return;

  if (dateRange.value && dateRange.value.length === 2) {
    filterParams.fromDate = dateRange.value[0] + 'T00:00:00';
    filterParams.toDate = dateRange.value[1] + 'T23:59:59';
  } else {
    filterParams.fromDate = '';
    filterParams.toDate = '';
  }

  store.fetchUnassignedLeads({ ...filterParams, page: filterParams.page - 1 });
};

const handleSearch = () => {
  filterParams.page = 1;
  loadData();
};

const handleSelectionChange = (val: any[]) => {
  selectedLeadIds.value = val.map(item => item.id);
};

const handleClaimLeads = () => {
  if (!store.myProfile) return;
  
  if (store.myProfile.currentLeadsCount + selectedLeadIds.value.length > store.myProfile.maxLeadsCapacity) {
    return ElMessageBox.alert('Bạn đã đạt giới hạn chăm sóc khách hàng. Vui lòng xử lý khách cũ trước khi nhận thêm.', 'Đầy sức chứa!', { type: 'warning' });
  }

  ElMessageBox.confirm(
    `Bạn có chắc chắn muốn nhận ${selectedLeadIds.value.length} khách hàng này về danh sách chăm sóc của mình?`,
    'Xác nhận nhận khách',
    { confirmButtonText: 'Nhận luôn', cancelButtonText: 'Hủy', type: 'success' }
  ).then(async () => {
    try {
      const isSuccess = await store.claimLeads(selectedLeadIds.value);
      if (isSuccess) {
        selectedLeadIds.value = [];
        loadData(); 
        
        if (authStore.user?.id) {
          await store.fetchMyProfile(authStore.user.id);
        }
      }
    } catch (e) {
      loadData(); 
    }
  }).catch(() => {});
};

const openDetail = (id: number) => { 
  if (leadDetailDrawerRef.value) {
    leadDetailDrawerRef.value.open(id); 
  }
};

const formatCurrency = (val: number) => val ? new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val) : '0 đ';
const formatDate = (date: string) => date ? dayjs(date).format('DD/MM/YYYY HH:mm') : '';
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

:deep(.premium-table) {
  --el-table-border-color: #f1f5f9;
  border-radius: 16px;
  overflow: hidden;
}

:deep(.custom-select .el-input__wrapper),
:deep(.custom-input .el-input__wrapper),
:deep(.custom-date-picker .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}
</style>