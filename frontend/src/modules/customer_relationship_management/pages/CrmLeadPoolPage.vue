<template>
  <div class="p-6 max-w-[1600px] mx-auto min-h-[calc(100vh-80px)] flex flex-col">
    
    <el-alert
      v-if="!store.myProfile && !store.isLoading"
      title="Tài khoản của bạn chưa được cấp quyền nhận khách"
      type="warning"
      description="Vui lòng liên hệ Admin để tạo 'Hồ sơ Sale' và thiết lập sức chứa (Max Capacity) trước khi nhận khách từ Ao."
      show-icon
      :closable="false"
      class="mb-6 !rounded-2xl border-2 border-orange-100"
    />

    <div class="flex flex-col lg:flex-row lg:justify-between lg:items-end gap-6 mb-8">
      <div class="flex-1">
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <span class="p-2 bg-emerald-500 text-white rounded-2xl shadow-lg shadow-emerald-100">🎣</span>
          Ao Khách Hàng (Lead Pool)
        </h1>
        <p class="text-slate-500 mt-2 font-medium">Bốc khách hàng "vô chủ" từ Marketing vào luồng chăm sóc của bạn</p>
      </div>

      <div class="flex flex-col gap-2">
        <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Bước 1: Chọn Ao muốn xem</span>
        <el-select 
          v-model="filterParams.pipelineId" 
          placeholder="Chọn Luồng Bán Hàng..." 
          class="!w-72" 
          size="large"
          @change="handleSearch"
        >
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      
      <el-button 
        type="primary" 
        size="large" 
        class="!rounded-2xl !font-black h-12 px-8 transition-all !bg-indigo-600 !border-none shadow-xl shadow-indigo-100 disabled:!bg-slate-200"
        :disabled="selectedLeadIds.length === 0 || !store.myProfile"
        :loading="store.isClaiming"
        @click="handleClaimLeads"
      >
        NHẬN {{ selectedLeadIds.length > 0 ? selectedLeadIds.length : '' }} KHÁCH HÀNG
      </el-button>
    </div>

    <template v-if="filterParams.pipelineId">
      <div class="bg-white p-5 rounded-3xl border border-slate-100 mb-6 flex flex-wrap gap-4 items-center shadow-sm">
        <el-input v-model="filterParams.keyword" placeholder="🔍 Tên, SĐT, Email..." class="!w-64" clearable @keyup.enter="handleSearch" />
        
        <el-select v-model="filterParams.utmSource" placeholder="Nguồn (UTM)" class="!w-44" clearable @change="handleSearch">
          <el-option label="Facebook Ads" value="facebook" />
          <el-option label="Google Search" value="google" />
          <el-option label="Tiktok" value="tiktok" />
          <el-option label="Event Offline" value="event" />
        </el-select>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD" 
          range-separator="-"
          start-placeholder="Từ ngày"
          end-placeholder="Đến ngày"
          class="!w-72"
          @change="handleSearch"
        />

        <div v-if="store.myProfile" class="ml-auto text-xs font-bold text-slate-400 flex gap-4">
          <span>SỨC CHỨA: <b class="text-indigo-500">{{ store.myProfile.currentLeadsCount }}/{{ store.myProfile.maxLeadsCapacity }}</b></span>
        </div>
      </div>

      <div class="bg-white border border-slate-100 rounded-3xl overflow-hidden shadow-sm flex-1">
        <el-table 
          :data="store.leads" 
          v-loading="store.isLoading"
          @selection-change="handleSelectionChange"
          :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '900', fontSize: '11px' }"
        >
          <el-table-column type="selection" width="60" align="center" />
          
          <el-table-column label="THÔNG TIN KHÁCH HÀNG" min-width="250">
            <template #default="{ row }">
              <div class="flex items-center gap-4">
                <div class="w-10 h-10 rounded-xl bg-slate-100 text-slate-600 flex items-center justify-center font-black border border-slate-200">
                  {{ (row.studentName || row.fullName || 'U').charAt(0).toUpperCase() }}
                </div>
                <div>
                  <p class="font-black text-slate-800 text-sm">{{ row.studentName || row.fullName || 'Khách vãng lai' }}</p>
                  <p class="text-[10px] text-slate-400 font-bold uppercase tracking-tighter">
                     ID: #{{ row.id }} <span class="mx-1">•</span> {{ row.phone || 'Chưa có SĐT' }}
                  </p>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="DOANH THU DỰ KIẾN" width="180">
            <template #default="{ row }">
              <span class="font-black text-emerald-600">{{ formatCurrency(row.expectedRevenue) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="NGUỒN ĐỔ VỀ" width="180">
            <template #default="{ row }">
              <el-tag size="small" type="info" class="!border-none !bg-slate-100 !text-slate-500 !font-black !rounded-md uppercase">
                {{ row.utmSource || 'Trực tiếp' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="THỜI GIAN" width="180">
            <template #default="{ row }">
              <span class="text-slate-400 text-xs font-bold">{{ formatDate(row.createdAt) }}</span>
            </template>
          </el-table-column>
          
          <el-table-column label="CHI TIẾT" width="100" align="center">
            <template #default="{ row }">
              <el-button circle @click="openDetail(row.id)" class="!bg-slate-50 !border-none">
                <el-icon><View /></el-icon>
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-20 flex flex-col items-center">
              <el-empty description="Hiện tại Ao này đang trống. Hãy chọn Ao khác hoặc quay lại sau nhé!" />
            </div>
          </template>
        </el-table>

        <div class="p-5 border-t border-slate-50 flex justify-end">
          <el-pagination
            v-model:current-page="filterParams.page"
            v-model:page-size="filterParams.size"
            layout="total, prev, pager, next"
            :total="store.totalElements"
            @current-change="loadData"
          />
        </div>
      </div>
    </template>

    <div v-else class="flex-1 flex flex-col items-center justify-center bg-slate-50/50 rounded-3xl border-2 border-dashed border-slate-200">
      <div class="text-64px mb-4 opacity-20">🏝️</div>
      <h3 class="text-slate-400 font-black uppercase tracking-widest">Vui lòng chọn một luồng bán hàng để xem Ao khách hàng</h3>
      <p class="text-slate-400 text-sm mt-2">Mỗi luồng sẽ có danh sách khách hàng và quy trình chăm sóc khác nhau.</p>
    </div>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { View } from '@element-plus/icons-vue';
import { useCrmLeadPoolStore } from '../stores/crm-lead-pool.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import dayjs from 'dayjs';
import { ElMessageBox, ElMessage } from 'element-plus';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

const store = useCrmLeadPoolStore();
const settingsStore = useCrmSettingsStore();
const authStore = useAuthStore();
const leadDetailDrawerRef = ref(null);

const filterParams = reactive({
  page: 1, size: 20, keyword: '', utmSource: '', fromDate: '', toDate: '',
  pipelineId: null as number | null,
  assignedTo: 'null' // 🌟 Bắt buộc gửi lên 'null' để Backend chỉ query khách trong Ao chung
});
const dateRange = ref([]);
const selectedLeadIds = ref<number[]>([]);

onMounted(async () => {
  await settingsStore.fetchPipelines();
  
  if (authStore.user?.id) {
    await store.fetchMyProfile(authStore.user.id);
  }
});

const loadData = () => {
  if (!filterParams.pipelineId) return;

  // Lọc theo ngày
  if (dateRange.value && dateRange.value.length === 2) {
    filterParams.fromDate = dateRange.value[0] + 'T00:00:00';
    filterParams.toDate = dateRange.value[1] + 'T23:59:59';
  } else {
    filterParams.fromDate = '';
    filterParams.toDate = '';
  }

  // Gọi hàm search có truyền assignedTo: 'null'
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
  
  // Check sức chứa ngay tại Frontend
  if (store.myProfile.currentLeadsCount + selectedLeadIds.value.length > store.myProfile.maxLeadsCapacity) {
    return ElMessageBox.alert('Bạn đã đạt giới hạn chăm sóc khách hàng. Vui lòng xử lý khách cũ trước khi nhận thêm.', 'Đầy sức chứa!', { type: 'warning' });
  }

  ElMessageBox.confirm(
    `Bạn có chắc chắn muốn nhận ${selectedLeadIds.value.length} khách hàng này?`,
    'Xác nhận nhận khách',
    { confirmButtonText: 'Nhận luôn', type: 'success' }
  ).then(async () => {
    try {
      const isSuccess = await store.claimLeads(selectedLeadIds.value);
      if (isSuccess) {
        selectedLeadIds.value = [];
        loadData(); // Cập nhật lại danh sách Ao
        
        // 🌟 Cập nhật lại thanh máu "Sức chứa" của Sale
        if (authStore.user?.id) {
          await store.fetchMyProfile(authStore.user.id);
        }
      }
    } catch (e) {
      // Backend quăng lỗi (VD: Do có người nhận tranh) thì sẽ hiện Toast lỗi và tải lại trang
      loadData(); 
    }
  });
};

const openDetail = (id: number) => { 
  if (leadDetailDrawerRef.value) {
    (leadDetailDrawerRef.value as any).open(id); 
  }
};

const formatCurrency = (val: number) => val ? new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val) : '0 đ';
const formatDate = (date: string) => date ? dayjs(date).format('DD/MM/YYYY HH:mm') : '';
</script>