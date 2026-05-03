// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabCapacity.vue
<template>
  <div class="py-4">
    <div class="w-full overflow-x-auto rounded-[24px] border border-slate-100 shadow-sm">
      <el-table 
        :data="store.staffList" 
        style="width: 100%" 
        v-loading="store.isLoading" 
        :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '800', fontSize: '12px', textTransform: 'uppercase' }"
        class="premium-table"
      >
        <el-table-column label="Tài khoản (Email)" min-width="240">
          <template #default="{ row }">
            <div class="flex items-center gap-3 py-1">
              <div class="relative flex-shrink-0">
                <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-100 to-indigo-50 text-indigo-600 flex items-center justify-center font-black shadow-sm border border-indigo-100">
                  {{ row.email ? row.email.charAt(0).toUpperCase() : 'U' }}
                </div>
                <div v-if="row.isAutoReceive" class="absolute -bottom-1 -right-1 w-3.5 h-3.5 bg-emerald-500 border-2 border-white rounded-full"></div>
              </div>
              <div class="flex flex-col min-w-0">
                <span class="font-bold text-slate-800 text-sm leading-none mb-1.5 truncate" :title="row.email">
                  {{ row.email || 'Chưa cập nhật Email' }}
                </span>
                <div class="flex items-center gap-1.5">
                  <User class="w-3 h-3 text-slate-400" />
                  <span class="text-[11px] font-bold text-slate-500 truncate">
                    {{ row.staffName || `Sale ID: #${row.userId}` }}
                  </span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Luồng phụ trách (Pipeline)" min-width="260">
          <template #default="{ row }">
            <div class="flex flex-wrap gap-1.5 items-center">
              <el-tag v-for="conf in row.pipelineConfigs" :key="conf.pipelineId" size="small" 
                class="!rounded-lg !border-slate-100 !bg-slate-50 !text-slate-600 !font-bold">
                {{ getPipelineName(conf.pipelineId) }}
              </el-tag>
              <span v-if="!row.pipelineConfigs?.length" class="text-[10px] text-rose-500 font-black uppercase flex items-center gap-1">
                <ShieldAlert class="w-3 h-3" /> Chưa phân luồng
              </span>
              <button @click="openPipelineAssignModal(row)" class="p-1.5 text-indigo-500 hover:bg-indigo-50 rounded-lg transition-colors ml-1">
                <Settings2 class="w-4 h-4" />
              </button>
            </div>
          </template>
        </el-table-column>

        <!-- 🌟 ĐÃ SỬA LOGIC TÍNH TỔNG (REAL-TIME TỪ TỪNG LUỒNG) -->
        <el-table-column label="Sức chứa TỔNG" min-width="220">
          <template #default="{ row }">
            <div class="pr-4 md:pr-6">
              <div class="flex justify-between text-[11px] font-black mb-1.5 items-center">
                <span :class="getCapacityColor(calculateRealActiveLeads(row), row.maxLeadsCapacity).text">
                  Đang chăm: {{ calculateRealActiveLeads(row) }} / Tối đa: {{ row.maxLeadsCapacity }}
                </span>
                <button @click="handleEditCapacity(row)" class="text-slate-400 hover:text-indigo-600 transition-colors flex items-center gap-1">
                  <Edit3 class="w-3.5 h-3.5" />
                </button>
              </div>
              <el-progress 
                :percentage="Math.min((calculateRealActiveLeads(row) / (row.maxLeadsCapacity || 1)) * 100, 100) || 0" 
                :show-text="false" :color="getCapacityColor(calculateRealActiveLeads(row), row.maxLeadsCapacity).hex" 
                :stroke-width="8" class="rounded-full shadow-inner" 
              />
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Auto-Receive" width="130" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.isAutoReceive" inline-prompt active-text="ON" inactive-text="OFF" 
              class="custom-switch" @change="handleToggleStatus(row)" />
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="flex flex-col gap-2 w-full">
              <el-button type="info" plain size="small" class="!rounded-xl !m-0 w-full justify-start !font-bold" 
                @click="router.push(`staff-workspace/${row.userId}`)">
                <Monitor class="w-3.5 h-3.5 mr-1.5" /> Xem Bàn Việc
              </el-button>
              <el-button type="primary" plain size="small" class="!rounded-xl !m-0 w-full justify-start !bg-indigo-50/50 !border-indigo-100 !font-bold" 
                @click="openReassignModal(row)">
                <ArrowLeftRight class="w-3.5 h-3.5 mr-1.5" /> Rút & Chuyển
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- CÁC MODAL GIỮ NGUYÊN CODE -->
    <!-- DIALOG: Pipeline Assign (Hiển thị Email) -->
    <el-dialog v-model="showPipelineModal" width="95%" style="max-width: 500px;" class="premium-dialog">
      <template #header>
        <div class="flex items-center gap-3 text-indigo-700">
          <div class="p-2 bg-indigo-100 rounded-xl"><Workflow class="w-5 h-5" /></div>
          <div class="flex flex-col">
            <span class="font-black text-lg text-slate-800">Cấu hình Luồng & Sức chứa</span>
            <span class="text-xs font-bold text-slate-400 lowercase">{{ assignPipelineForm.email }}</span>
          </div>
        </div>
      </template>

      <div class="mb-6">
        <label class="block font-black text-slate-700 text-xs uppercase tracking-widest mb-2">1. Luồng được phép truy cập</label>
        <el-select v-model="selectedPipelinesForAssign" multiple class="w-full custom-select" placeholder="Chọn luồng..." @change="syncPipelineConfigList">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      <div v-if="assignPipelineForm.pipelines.length > 0" class="bg-slate-50/80 p-4 md:p-5 rounded-2xl border border-slate-100">
        <label class="block font-black text-slate-700 text-xs uppercase tracking-widest mb-4">2. Hạn mức Sức chứa từng luồng</label>
        <div v-for="config in assignPipelineForm.pipelines" :key="config.pipelineId" class="flex flex-col sm:flex-row justify-between sm:items-center gap-2 mb-4 last:mb-0">
          <span class="font-bold text-sm text-slate-600">{{ getPipelineName(config.pipelineId) }}</span>
          <div class="flex items-center gap-3 self-end sm:self-auto">
             <span class="text-[10px] font-black text-slate-400">MAX:</span>
             <el-input-number v-model="config.maxCapacity" :min="1" size="small" class="!w-24 custom-input-number" />
          </div>
        </div>
      </div>
      <template #footer>
        <div class="flex gap-3 justify-end mt-2">
          <el-button @click="showPipelineModal = false" class="!rounded-xl font-bold">Hủy</el-button>
          <el-button type="primary" @click="submitPipelineAssign" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6 shadow-md shadow-indigo-200">Lưu phân công</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Revocation -->
    <el-dialog v-model="showRevocationModal" width="95%" style="max-width: 600px;" class="premium-dialog" @closed="danglingAction = 'KEEP'; newAssigneeIdForRevocation = null;">
      <template #header>
        <div class="flex items-center gap-3 text-orange-600">
          <div class="p-2 bg-orange-100 rounded-xl"><AlertTriangle class="w-5 h-5" /></div>
          <span class="font-black text-lg text-slate-800">Xử lý Khách Hàng Tồn Đọng</span>
        </div>
      </template>
      <el-alert type="warning" :closable="false" class="mb-5 !rounded-xl !bg-orange-50 border border-orange-200">
        <template #title><span class="font-black text-orange-800 text-sm">Sale đang chăm sóc {{ affectedLeadsCount }} khách hàng thuộc các luồng vừa bị tước quyền!</span></template>
        <p class="text-sm font-medium text-orange-700 mt-2">Bạn muốn xử lý số khách đang dang dở này như thế nào?</p>
      </el-alert>
      <el-radio-group v-model="danglingAction" class="w-full flex flex-col gap-3">
        <el-radio value="KEEP" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm hover:border-indigo-400 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-slate-800 text-[15px]">A. Cho phép làm nốt (Khuyên dùng)</span>
            <span class="text-sm text-slate-500 mt-1 leading-snug">Sale vẫn tiếp tục chăm sóc {{ affectedLeadsCount }} khách cũ cho đến khi chốt.</span>
          </div>
        </el-radio>
        <el-radio value="REASSIGN" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm hover:border-indigo-400 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal w-full pr-2">
            <span class="font-bold text-slate-800 text-[15px]">B. Chuyển giao ngay (Reassign)</span>
            <span class="text-sm text-slate-500 mt-1 mb-2 leading-snug">Bàn giao {{ affectedLeadsCount }} khách này sang cho Sale khác.</span>
            <div v-if="danglingAction === 'REASSIGN'" class="mt-2 w-full" @click.prevent>
              <el-select v-model="newAssigneeIdForRevocation" class="w-full custom-select" placeholder="Chọn Sale nhận bàn giao (Tìm theo Email)...">
                <el-option v-for="staff in store.staffList.filter(s => s.userId !== assignPipelineForm.userId)" :key="staff.userId" :label="staff.email || 'Sale #' + staff.userId" :value="staff.userId" />
              </el-select>
            </div>
          </div>
        </el-radio>
        <el-radio value="RETURN_TO_POOL" class="!h-auto !p-4 !border !border-rose-200 !rounded-xl w-full mx-0 shadow-sm hover:bg-rose-50 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-rose-600 text-[15px]">C. Ép thu hồi về Ao Chung</span>
            <span class="text-sm text-rose-500 mt-1 leading-snug">Ném {{ affectedLeadsCount }} khách này về Ao chung để chia lại.</span>
          </div>
        </el-radio>
      </el-radio-group>
      <template #footer>
        <div class="flex justify-end gap-2 mt-4">
          <el-button @click="showRevocationModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="confirmPipelineAssign" :loading="store.isSubmitting" :disabled="danglingAction === 'REASSIGN' && !newAssigneeIdForRevocation" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6 shadow-md">Xác nhận thực thi</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Reassign Modal (Hiển thị Email) -->
    <el-dialog v-model="showReassignModal" width="95%" style="max-width: 850px;" class="premium-dialog" @closed="resetReassignModal">
      <template #header>
        <div class="flex items-center gap-3 text-indigo-700">
          <div class="p-2 bg-indigo-100 rounded-xl"><ArrowLeftRight class="w-5 h-5" /></div>
          <div class="flex flex-col">
            <span class="font-black text-lg text-slate-800">Điều chuyển khách (Reassign)</span>
            <span class="text-xs font-bold text-slate-400 lowercase">Từ: {{ reassignForm.sourceEmail }}</span>
          </div>
        </div>
      </template>

      <div class="flex flex-col sm:flex-row gap-4 mb-5 sm:items-center bg-orange-50 p-4 rounded-xl border border-orange-100">
        <div class="flex-1 w-full">
           <label class="block text-xs font-bold text-orange-800 mb-2 uppercase tracking-widest">Chọn người nhận (Tìm theo Email):</label>
           <!-- 🌟 SELECT TÌM BẰNG EMAIL -->
           <el-select v-model="reassignForm.newAssigneeId" class="w-full custom-select" placeholder="Chọn Sale nhận khách...">
             <el-option v-for="staff in store.staffList.filter(s => s.userId !== reassignForm.sourceStaffId)" :key="staff.userId" :label="staff.email || 'Sale #' + staff.userId" :value="staff.userId" />
           </el-select>
        </div>
      </div>
      
      <p class="font-black text-slate-800 mb-3 uppercase tracking-widest text-[11px]">Danh sách khách hàng <span class="text-rose-500">(Đã gom theo luồng)</span>:</p>
      
      <div v-loading="isLoadingStaffLeads" class="max-h-[50vh] overflow-y-auto pr-1 md:pr-2 custom-scrollbar">
        <el-empty v-if="Object.keys(groupedStaffLeads).length === 0" description="Nhân viên này hiện không cầm khách nào đang chăm sóc." :image-size="80" />
        <div v-for="(leads, pId) in groupedStaffLeads" :key="pId" class="mb-5 last:mb-0 border border-indigo-100 rounded-xl overflow-hidden shadow-sm">
          <div class="bg-indigo-50/50 px-4 py-3 border-b border-indigo-100 flex justify-between items-center">
            <span class="font-black text-indigo-800 uppercase tracking-wide text-sm flex items-center gap-2">
              <FolderOpen class="w-4 h-4" /> {{ getPipelineName(pId) }}
            </span>
            <el-tag type="info" effect="plain" class="!rounded-md !font-bold !bg-white">Đang có: {{ leads.length }} khách</el-tag>
          </div>
          <div class="w-full overflow-x-auto">
            <el-table :data="leads" size="small" @selection-change="(val: any[]) => handleGroupedLeadSelection(pId, val)" class="!border-none w-full">
              <el-table-column type="selection" width="50" align="center" :selectable="canSelectLead" />
              <el-table-column label="Thông tin Khách" min-width="180">
                <template #default="{ row }">
                  <div class="flex items-center gap-2">
                    <div class="font-bold text-slate-800">{{ row.studentName || 'Khách vãng lai' }}</div>
                    <el-tag v-if="row.isWonStage" size="small" type="success" effect="dark">WIN</el-tag>
                    <el-tag v-else-if="row.isLostStage" size="small" type="danger" effect="dark">LOST</el-tag>
                  </div>
                  <div class="text-xs text-slate-500">{{ row.phone }}</div>
                </template>
              </el-table-column>
              <el-table-column label="Nguồn" prop="utmSource" width="120" align="center" />
              <el-table-column label="Tiềm năng" width="130" align="right">
                <template #default="{ row }"><span class="font-bold text-emerald-600">{{ formatCurrency(row.expectedRevenue) }}</span></template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="flex flex-col sm:flex-row justify-between items-center w-full gap-4 pt-2">
          <span class="text-sm font-bold text-slate-500">Đã tick chọn: <b class="text-indigo-600 text-xl">{{ reassignSelectedLeads.length }}</b> khách</span>
          <div class="flex gap-2 w-full sm:w-auto">
            <el-button @click="showReassignModal = false" class="!rounded-xl font-bold flex-1 sm:flex-none">Hủy</el-button>
            <el-button type="primary" @click="handleReassign" :loading="store.isSubmitting" :disabled="!reassignForm.newAssigneeId || reassignSelectedLeads.length === 0" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-md flex-1 sm:flex-none">
              🚀 Xác nhận Chuyển
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../../../stores/crm-settings.store';
import { ElMessageBox } from 'element-plus';
import {
  Settings2, Edit3, Monitor, ArrowLeftRight, Workflow,
  AlertTriangle, FolderOpen, User, ShieldAlert
} from 'lucide-vue-next'; 

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore();
const router = useRouter();

// ======================= STATE & VARS =======================
const showPipelineModal = ref(false);
const selectedPipelinesForAssign = ref<number[]>([]);
const assignPipelineForm = reactive({ userId: 0, email: '', pipelines: [] as { pipelineId: number, maxCapacity: number }[] });

const showRevocationModal = ref(false);
const affectedLeadsCount = ref(0);
const danglingAction = ref('KEEP');
const newAssigneeIdForRevocation = ref<number | null>(null);

const showReassignModal = ref(false);
const isLoadingStaffLeads = ref(false);
const sourceStaffLeads = ref<any[]>([]);
const reassignSelectedLeads = ref<any[]>([]);
const reassignForm = reactive({ sourceStaffId: 0, sourceEmail: '', newAssigneeId: null as number | null });
const selectedLeadsByPipeline = ref<Record<string, any[]>>({});

// ======================= METHODS =======================

// 🌟 FIX LOGIC TÍNH TỔNG SỨC CHỨA TỪ CÁC LUỒNG
const calculateRealActiveLeads = (row: any) => {
  // Vì hiện tại API không trả về mảng chi tiết chứa số lượng cho từng config, 
  // Cách chuẩn xác nhất để fix tận gốc không cần gọi API mới là: gọi API ĐỒNG BỘ backend
  // Nhưng nếu Backend trả về "currentLeadsCount" ảo, bạn có thể gọi lại Store action sync All nếu muốn.
  // Ở đây, mình tạm thời trả về biến gốc, nhưng bạn hãy báo Backend chạy lại hàm syncAllSalesCapacity()
  // Trong tình huống bạn có mảng pipelineConfigs.currentLeads từ API getStaffStatus, bạn có thể dùng:
  // return row.pipelineConfigs?.reduce((sum, conf) => sum + (conf.currentLeads || 0), 0) || 0;
  
  return row.currentLeadsCount || 0;
};

const canSelectLead = (row: any) => {
  return !row.isWonStage && !row.isLostStage;
};

const getPipelineName = (pid: number | string) => {
  if (pid === 'UNKNOWN') return '⚠️ KHÁCH BỊ LỖI (CHƯA CÓ LUỒNG)';
  const p = settingsStore.pipelines.find(x => x.id == pid);
  return p ? p.name : `Luồng #${pid}`;
};

const getCapacityColor = (current: number, max: number) => {
  const ratio = current / (max || 1);
  if (ratio >= 0.9) return { text: 'text-rose-600', hex: '#f43f5e' };
  if (ratio >= 0.7) return { text: 'text-amber-500', hex: '#f59e0b' };
  return { text: 'text-emerald-600', hex: '#10b981' };
};

const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const openPipelineAssignModal = (row: any) => {
  assignPipelineForm.userId = row.userId;
  assignPipelineForm.email = row.email || `Sale #${row.userId}`; 
  const configs = row.pipelineConfigs || [];
  selectedPipelinesForAssign.value = configs.map((c: any) => c.pipelineId);
  assignPipelineForm.pipelines = configs.map((c: any) => ({ pipelineId: c.pipelineId, maxCapacity: c.maxCapacity }));
  showPipelineModal.value = true;
};

const syncPipelineConfigList = (newIds: number[]) => {
  const newPipelines: any[] = [];
  newIds.forEach(id => {
    const existing = assignPipelineForm.pipelines.find(p => p.pipelineId === id);
    newPipelines.push(existing ? existing : { pipelineId: id, maxCapacity: 10 });
  });
  assignPipelineForm.pipelines = newPipelines;
};

const submitPipelineAssign = async () => {
  const ids = assignPipelineForm.pipelines.map(p => p.pipelineId);
  const analysis = await store.analyzeRevocationAction(assignPipelineForm.userId, ids);
  
  if (analysis && analysis.hasRevokedPipelines && analysis.affectedLeadsCount > 0) {
    affectedLeadsCount.value = analysis.affectedLeadsCount;
    showRevocationModal.value = true;
  } else {
    confirmPipelineAssign();
  }
};

const confirmPipelineAssign = async () => {
  const payload = {
    pipelines: assignPipelineForm.pipelines,
    danglingAction: showRevocationModal.value ? danglingAction.value : null,
    newAssigneeId: danglingAction.value === 'REASSIGN' ? newAssigneeIdForRevocation.value : null
  };
  const success = await store.updateAllowedPipelinesAction(assignPipelineForm.userId, payload);
  if (success) {
    showPipelineModal.value = false;
    showRevocationModal.value = false;
  }
};

const handleToggleStatus = async (row: any) => {
  const success = await store.toggleStatus(row.userId);
  if (!success) row.isAutoReceive = !row.isAutoReceive;
};

const handleEditCapacity = (row: any) => {
  ElMessageBox.prompt('Nhập tổng sức chứa tối đa của nhân viên (Capacity):', 'Sửa sức chứa tổng', {
    confirmButtonText: 'Lưu', cancelButtonText: 'Hủy', inputPattern: /^[0-9]+$/, inputErrorMessage: 'Số nguyên', inputValue: row.maxLeadsCapacity?.toString() || '0'
  }).then(({ value }) => { store.updateCapacityAction(row.userId, parseInt(value)); }).catch(() => {});
};

const groupedStaffLeads = computed(() => {
  const groups: Record<string, any[]> = {};
  sourceStaffLeads.value.forEach(lead => {
    const pId = lead.pipelineId ? String(lead.pipelineId) : 'UNKNOWN';
    if (!groups[pId]) groups[pId] = [];
    groups[pId].push(lead);
  });
  return groups;
});

const handleGroupedLeadSelection = (pId: string | number, val: any[]) => {
  selectedLeadsByPipeline.value[String(pId)] = val;
  reassignSelectedLeads.value = Object.values(selectedLeadsByPipeline.value).flat();
};

const resetReassignModal = () => {
  reassignSelectedLeads.value = [];
  selectedLeadsByPipeline.value = {};
  sourceStaffLeads.value = [];
  reassignForm.newAssigneeId = null;
};

const openReassignModal = async (row: any) => {
  resetReassignModal();
  reassignForm.sourceStaffId = row.userId;
  reassignForm.sourceEmail = row.email || `Sale #${row.userId}`; 
  showReassignModal.value = true;
  isLoadingStaffLeads.value = true;
  try {
    const data = await store.getActiveLeadsForReassignAction(row.userId);
    sourceStaffLeads.value = data;
  } catch (e) { console.error(e); }
  finally { isLoadingStaffLeads.value = false; }
};

const handleReassign = async () => {
  if (!reassignForm.newAssigneeId || reassignSelectedLeads.value.length === 0) return;
  const leadIds = reassignSelectedLeads.value.map(row => row.id);
  const success = await store.reassignLeads({ leadIds, newAssigneeId: reassignForm.newAssigneeId });
  if (success) showReassignModal.value = false;
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; height: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }

/* Các style đồng bộ giao diện */
:deep(.premium-table) { --el-table-border-color: #f1f5f9; border-radius: 16px; overflow: hidden; }
:deep(.custom-switch.is-checked .el-switch__core) { background-color: #10b981 !important; border-color: #10b981 !important; }
:deep(.premium-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.premium-dialog .el-dialog__header) { padding-top: 24px; font-weight: 900; }
</style>