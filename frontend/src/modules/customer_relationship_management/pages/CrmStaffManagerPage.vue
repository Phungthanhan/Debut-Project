<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)]">
    
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4">
      <div>
        <h1 class="text-3xl font-bold text-slate-800 tracking-tight">👥 Quản Lý Đội Sale & KPI</h1>
        <p class="text-slate-500 mt-1">Điều phối khách hàng, phân quyền luồng và thiết lập mục tiêu</p>
      </div>
      
      <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 !border-none shadow-md shadow-indigo-200" @click="showDistributeModal = true">
        <span class="mr-2">🎲</span> Chia Số Tự Động (Ao Chung)
      </el-button>
    </div>

    <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-2">
      <el-tabs v-model="activeTab" class="crm-staff-tabs px-4 pt-2">
        
        <el-tab-pane label="Sức Tải & Phân Luồng" name="capacity">
          <div class="py-4">
            <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
              
              <el-table-column label="Nhân viên" min-width="180">
                <template #default="{ row }">
                  <div class="flex items-center gap-3">
                    <div class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold">
                      {{ row.staffName ? row.staffName.charAt(0) : row.userId }}
                    </div>
                    <div>
                      <p class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</p>
                      <p class="text-xs text-slate-500">ID: {{ row.userId }}</p>
                    </div>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Luồng phụ trách (Pipeline)" min-width="220">
                <template #default="{ row }">
                  <div class="flex flex-wrap gap-1 items-center">
                    <el-tag 
                      v-for="pid in row.allowedPipelineIds" :key="pid" 
                      size="small" type="info" 
                      class="!rounded-md !border-none !bg-slate-100 !text-slate-600 font-bold"
                    >
                      {{ getPipelineName(pid) }}
                    </el-tag>
                    <span v-if="!row.allowedPipelineIds?.length" class="text-xs text-rose-500 italic font-medium">Chưa phân luồng</span>
                    
                    <el-button link type="primary" class="!ml-2" @click="openPipelineAssignModal(row)">
                      <el-icon><EditPen /></el-icon>
                    </el-button>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Sức chứa (Capacity)" min-width="200">
                <template #default="{ row }">
                  <div class="pr-6">
                    <div class="flex justify-between text-xs font-bold mb-1 items-center">
                      <span :class="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).text">
                        Đang chăm: {{ row.currentLeadsCount }} / Tối đa: {{ row.maxLeadsCapacity }}
                      </span>
                      <el-button link type="primary" class="!p-0 !h-auto" @click="handleEditCapacity(row)">
                        <el-icon class="mr-1"><EditPen /></el-icon>
                      </el-button>
                    </div>
                    <el-progress :percentage="Math.min((row.currentLeadsCount / row.maxLeadsCapacity) * 100, 100) || 0" :show-text="false" :color="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).hex" :stroke-width="8" />
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Auto-Receive" width="130" align="center">
                <template #default="{ row }">
                  <el-switch v-model="row.isAutoReceive" inline-prompt active-text="ON" inactive-text="OFF" class="!scale-110" style="--el-switch-on-color: #10b981; --el-switch-off-color: #cbd5e1" @change="handleToggleStatus(row)" />
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="220" align="center" fixed="right">
                <template #default="{ row }">
                  <div class="flex flex-col gap-2">
                    <el-button type="info" plain size="small" class="!rounded-lg !m-0" @click="$router.push(`/crm/staff-workspace/${row.userId}`)">
                      👁️ Xem Bàn Làm Việc
                    </el-button>
                    <el-button type="primary" plain size="small" class="!rounded-lg !m-0" @click="openReassignModal(row)">
                      🔄 Rút & Chuyển
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Giao Chỉ Tiêu KPI" name="kpi">
          <div class="py-4">
            
            <div class="flex flex-wrap items-center gap-3 mb-6 bg-slate-50 p-4 rounded-xl border border-slate-100">
              <div class="flex items-center gap-2 font-bold text-slate-700 mr-2">
                <span>📅 Xem KPI theo:</span>
              </div>
              
              <el-radio-group v-model="filterKpiType" size="large" @change="handleFilterKpiTypeChange">
                <el-radio-button label="MONTH">Tháng</el-radio-button>
                <el-radio-button label="QUARTER">Quý</el-radio-button>
                <el-radio-button label="YEAR">Năm</el-radio-button>
              </el-radio-group>

              <div class="w-48 ml-2">
                <el-date-picker v-if="filterKpiType === 'MONTH'" v-model="filterKpiValue" type="month" format="MM/YYYY" value-format="MM-YYYY" placeholder="Chọn tháng" :clearable="false" @change="loadKpis" class="w-full" />
                <el-select v-else-if="filterKpiType === 'QUARTER'" v-model="filterKpiValue" @change="loadKpis" class="w-full">
                  <el-option label="Quý 1 - 2026" value="Q1-2026" />
                  <el-option label="Quý 2 - 2026" value="Q2-2026" />
                  <el-option label="Quý 3 - 2026" value="Q3-2026" />
                  <el-option label="Quý 4 - 2026" value="Q4-2026" />
                </el-select>
                <el-date-picker v-else v-model="filterKpiValue" type="year" format="YYYY" value-format="YYYY" placeholder="Chọn năm" :clearable="false" @change="loadKpis" class="w-full" />
              </div>
            </div>

            <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
              <el-table-column label="Nhân viên" min-width="150">
                <template #default="{ row }">
                  <span class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Chỉ tiêu Số lượng">
                <template #default="{ row }">
                  <span class="font-bold text-blue-600">{{ getStaffKpi(row.userId)?.targetLeads || 0 }} khách</span>
                </template>
              </el-table-column>

              <el-table-column label="Chỉ tiêu Doanh thu">
                <template #default="{ row }">
                  <span class="font-bold text-emerald-600">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Hạn chót (Deadline)">
                <template #default="{ row }">
                  <span class="text-slate-500 font-medium">{{ formatDate(getStaffKpi(row.userId)?.deadline) || 'Chưa thiết lập' }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button type="warning" text bg class="!rounded-lg" @click="openKpiModal(row.userId)">
                    ✏️ Thiết lập
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

      </el-tabs>
    </div>

    <el-dialog v-model="showDistributeModal" title="🎲 Chia Số Tự Động (Auto Distribute)" width="450px" class="!rounded-2xl" @closed="selectedPipelineId = null">
      <div class="bg-indigo-50 border border-indigo-200 text-indigo-700 p-3 rounded-xl text-sm mb-4">
        Hệ thống sẽ vét khách từ "Ao chung" của Luồng bạn chọn và chia đều cho các Sale đang bật ON.
      </div>
      <el-form label-position="top">
        <el-form-item label="Chọn Luồng (Pipeline)" required>
          <el-select v-model="selectedPipelineId" class="w-full" placeholder="Chọn Pipeline..."><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDistributeModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="handleConfirmDistribute" :loading="store.isSubmitting" :disabled="!selectedPipelineId" class="!rounded-lg !bg-indigo-600 !border-none">Bắt đầu Chia số</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPipelineModal" :title="`🔗 Phân công Luồng cho Nhân viên #${assignPipelineForm.userId}`" width="400px" class="!rounded-2xl">
      <p class="text-sm text-slate-500 mb-4">Nhân viên này sẽ chỉ được phép nhận và chăm sóc khách hàng thuộc các luồng được chọn dưới đây.</p>
      
      <el-form label-position="top">
        <el-form-item label="Các luồng được phép truy cập">
          <el-select v-model="assignPipelineForm.pipelineIds" multiple class="w-full" placeholder="Chọn luồng...">
            <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showPipelineModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="submitPipelineAssign" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none">Lưu phân công</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReassignModal" :title="`🔄 Điều chuyển khách của Sale #${reassignForm.sourceStaffId}`" width="800px" class="!rounded-2xl" @closed="reassignSelectedLeads = []">
      
      <div class="flex gap-4 mb-4 items-center bg-orange-50 p-3 rounded-xl border border-orange-100">
        <div class="flex-1">
           <label class="block text-xs font-bold text-orange-800 mb-1">Chuyển sang cho nhân viên (Bắt buộc):</label>
           <el-select v-model="reassignForm.newAssigneeId" class="w-full" placeholder="Chọn Sale nhận khách...">
             <el-option v-for="staff in store.staffList.filter(s => s.userId !== reassignForm.sourceStaffId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
           </el-select>
        </div>
      </div>

      <p class="font-bold text-slate-800 mb-2">Danh sách khách hàng đang được chăm sóc:</p>
      
      <el-table :data="sourceStaffLeads" v-loading="isLoadingStaffLeads" max-height="350" border size="small" @selection-change="handleLeadSelection" class="!rounded-lg shadow-sm">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="Thông tin Khách" min-width="150">
          <template #default="{ row }">
            <div class="font-bold text-indigo-600">{{ row.studentName || 'Khách vãng lai' }}</div>
            <div class="text-xs text-slate-500">{{ row.phone }}</div>
          </template>
        </el-table-column>
        <el-table-column label="Nguồn" prop="utmSource" width="120" align="center" />
        <el-table-column label="Tiềm năng" width="120" align="right">
          <template #default="{ row }"><span class="font-bold text-emerald-600">{{ formatCurrency(row.expectedRevenue) }}</span></template>
        </el-table-column>
        <template #empty><div class="py-10 text-center text-slate-400">Nhân viên này hiện không cầm khách nào.</div></template>
      </el-table>

      <template #footer>
        <div class="flex justify-between items-center w-full">
           <span class="text-sm font-bold text-slate-500">Đã chọn: <b class="text-indigo-600">{{reassignSelectedLeads.length}}</b> khách</span>
           <div>
              <el-button @click="showReassignModal = false" class="!rounded-lg">Hủy</el-button>
              <el-button type="primary" @click="handleReassign" :loading="store.isSubmitting" :disabled="!reassignForm.newAssigneeId || reassignSelectedLeads.length === 0" class="!rounded-lg !bg-indigo-600 !border-none">Xác nhận Chuyển</el-button>
           </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showKpiModal" :title="`🎯 Thiết lập KPI (${kpiForm.targetPeriod})`" width="450px" class="!rounded-2xl">
      <div class="bg-blue-50 text-blue-700 p-3 rounded-lg text-sm font-medium mb-4">
        Bạn đang giao KPI cho <b>Nhân viên #{{ kpiForm.salesId }}</b>. <br>
        Kỳ đánh giá: <b>{{ kpiForm.targetPeriod }}</b>
      </div>

      <el-form :model="kpiForm" label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Số Lead Cần Chốt">
            <el-input-number v-model="kpiForm.targetLeads" :min="0" class="w-full" />
          </el-form-item>
          <el-form-item label="Doanh Thu (VNĐ)">
            <el-input-number v-model="kpiForm.targetRevenue" :min="0" :step="1000000" class="w-full" />
          </el-form-item>
        </div>
        <el-form-item label="Thời hạn hoàn thành (Deadline)" required>
           <el-date-picker v-model="kpiForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" placeholder="Chọn ngày hết hạn" class="w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showKpiModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="handleSaveKpi" :loading="store.isSubmitting" :disabled="!kpiForm.deadline" class="!rounded-lg !bg-emerald-500 !border-none">Lưu KPI</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useCrmStaffManagerStore } from '../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { crmLeadService } from '../services/crm-lead.service'; 
import { ElMessageBox } from 'element-plus';
import { EditPen } from '@element-plus/icons-vue';
import dayjs from 'dayjs'; // Import thêm thư viện xử lý ngày tháng nhẹ

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore(); 

const activeTab = ref('capacity');

// 🌟 TRẠNG THÁI BỘ LỌC KPI
const filterKpiType = ref('MONTH'); // MONTH, QUARTER, YEAR
const filterKpiValue = ref(dayjs().format('MM-YYYY')); // Default là tháng hiện tại

const showDistributeModal = ref(false);
const selectedPipelineId = ref<number | null>(null);

// States Phân Công Luồng
const showPipelineModal = ref(false);
const assignPipelineForm = reactive({ userId: 0, pipelineIds: [] as number[] });

// States Reassign (Chuyển khách)
const showReassignModal = ref(false);
const isLoadingStaffLeads = ref(false);
const sourceStaffLeads = ref<any[]>([]);
const reassignSelectedLeads = ref<any[]>([]); 
const reassignForm = reactive({ sourceStaffId: 0, newAssigneeId: null as number | null });

// 🌟 STATES THIẾT LẬP KPI
const showKpiModal = ref(false);
const currentEditKpiId = ref<number | null>(null);
const kpiForm = reactive({ salesId: 0, periodType: '', targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '' });

onMounted(() => {
  store.fetchStaffStatus();
  settingsStore.fetchPipelines(); 
  loadKpis();
});

// --- PHÂN CÔNG LUỒNG (PIPELINE) ---
const getPipelineName = (pid: number) => {
  const p = settingsStore.pipelines.find(x => x.id === pid);
  return p ? p.name : 'Unknown';
};

const openPipelineAssignModal = (row: any) => {
  assignPipelineForm.userId = row.userId;
  assignPipelineForm.pipelineIds = [...(row.allowedPipelineIds || [])];
  showPipelineModal.value = true;
};

const submitPipelineAssign = async () => {
  const success = await store.updateAllowedPipelinesAction(assignPipelineForm.userId, assignPipelineForm.pipelineIds);
  if (success) showPipelineModal.value = false;
};

// --- CAPACITY & TRẠNG THÁI ---
const handleToggleStatus = async (row: any) => {
  const success = await store.toggleStatus(row.userId);
  if (!success) row.isAutoReceive = !row.isAutoReceive; 
};

const handleEditCapacity = (row: any) => {
  ElMessageBox.prompt('Nhập số lượng khách hàng tối đa Sale này có thể chăm sóc:', 'Sửa sức chứa (Capacity)', {
    confirmButtonText: 'Lưu', cancelButtonText: 'Hủy',
    inputPattern: /^[0-9]+$/, inputErrorMessage: 'Vui lòng nhập số nguyên',
    inputValue: row.maxLeadsCapacity?.toString() || '0'
  }).then(({ value }) => {
    store.updateCapacityAction(row.userId, parseInt(value));
  }).catch(() => {});
};

const handleConfirmDistribute = async () => {
  if (!selectedPipelineId.value) return;
  const success = await store.triggerAutoDistribute(selectedPipelineId.value);
  if (success) showDistributeModal.value = false;
};

// --- ĐIỀU CHUYỂN KHÁCH HÀNG ---
const openReassignModal = async (row: any) => {
  reassignForm.sourceStaffId = row.userId;
  reassignForm.newAssigneeId = null;
  reassignSelectedLeads.value = [];
  sourceStaffLeads.value = [];
  showReassignModal.value = true;
  
  isLoadingStaffLeads.value = true;
  try {
    const res: any = await crmLeadService.searchLeads({ assignedTo: row.userId, size: 500 });
    const data = res.result || res.data || res;
    sourceStaffLeads.value = data.content || data.items || [];
  } catch (e) { console.error(e); } 
  finally { isLoadingStaffLeads.value = false; }
};

const handleLeadSelection = (selectedRows: any[]) => { reassignSelectedLeads.value = selectedRows; };

const handleReassign = async () => {
  if (!reassignForm.newAssigneeId || reassignSelectedLeads.value.length === 0) return;
  const leadIds = reassignSelectedLeads.value.map(row => row.id);
  const success = await store.reassignLeads({ leadIds, newAssigneeId: reassignForm.newAssigneeId });
  if (success) showReassignModal.value = false;
};

// --- LOGIC KPI ĐA KỲ ---
const handleFilterKpiTypeChange = () => {
  // Khi đổi Loại Kỳ, tự động reset Giá trị Kỳ về hiện tại cho hợp lý
  if (filterKpiType.value === 'MONTH') filterKpiValue.value = dayjs().format('MM-YYYY');
  else if (filterKpiType.value === 'QUARTER') filterKpiValue.value = `Q${Math.ceil(dayjs().month() / 3)}-${dayjs().year()}`;
  else filterKpiValue.value = dayjs().format('YYYY');
  
  loadKpis();
};

const loadKpis = () => { 
  if (filterKpiType.value && filterKpiValue.value) {
    // 🌟 GỌI API MỚI (Truyền cả periodType và targetPeriod)
    store.fetchKpis(filterKpiType.value, filterKpiValue.value); 
  }
};

const getStaffKpi = (staffId: number) => { return store.kpiList.find(k => k.salesId === staffId); };

const openKpiModal = (staffId: number) => {
  const existingKpi = getStaffKpi(staffId);
  kpiForm.salesId = staffId;
  kpiForm.periodType = filterKpiType.value;
  kpiForm.targetPeriod = filterKpiValue.value;
  
  if (existingKpi) {
    currentEditKpiId.value = existingKpi.id || null;
    kpiForm.targetLeads = existingKpi.targetLeads;
    kpiForm.targetRevenue = existingKpi.targetRevenue;
    kpiForm.deadline = existingKpi.deadline || '';
  } else {
    currentEditKpiId.value = null;
    kpiForm.targetLeads = 0;
    kpiForm.targetRevenue = 0;
    kpiForm.deadline = '';
  }
  showKpiModal.value = true;
};

const handleSaveKpi = async () => {
  const success = await store.saveKpi({ id: currentEditKpiId.value || undefined, ...kpiForm });
  if (success) { showKpiModal.value = false; loadKpis(); }
};

// --- UTILS UI ---
const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '';
  const [yyyy, mm, dd] = dateStr.split('-');
  return `${dd}/${mm}/${yyyy}`;
};

const getCapacityColor = (current: number, max: number) => {
  const ratio = current / (max || 1);
  if (ratio >= 0.9) return { text: 'text-red-600', hex: '#ef4444' };
  if (ratio >= 0.7) return { text: 'text-orange-500', hex: '#f97316' };
  return { text: 'text-emerald-600', hex: '#10b981' };
};
</script>

<style scoped>
:deep(.crm-staff-tabs .el-tabs__item) { font-weight: 600; color: #64748b; font-size: 16px; padding: 0 24px; }
:deep(.crm-staff-tabs .el-tabs__item.is-active) { color: #4f46e5; }
:deep(.crm-staff-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 3px; border-radius: 3px; }
</style>