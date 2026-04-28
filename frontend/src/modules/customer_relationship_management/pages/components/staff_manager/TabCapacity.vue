<template>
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
            <el-tag v-for="conf in row.pipelineConfigs" :key="conf.pipelineId" size="small" type="info" class="!rounded-md !border-none !bg-slate-100 !text-slate-600 font-bold">
              {{ getPipelineName(conf.pipelineId) }}
            </el-tag>
            <span v-if="!row.pipelineConfigs?.length" class="text-xs text-rose-500 italic font-medium">Chưa phân luồng</span>
            <el-button link type="primary" class="!ml-2" @click="openPipelineAssignModal(row)"><el-icon><EditPen /></el-icon></el-button>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Sức chứa TỔNG" min-width="200">
        <template #default="{ row }">
          <div class="pr-6">
            <div class="flex justify-between text-xs font-bold mb-1 items-center">
              <span :class="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).text">
                Đang chăm: {{ row.currentLeadsCount }} / Tối đa: {{ row.maxLeadsCapacity }}
              </span>
              <el-button link type="primary" class="!p-0 !h-auto" @click="handleEditCapacity(row)"><el-icon class="mr-1"><EditPen /></el-icon></el-button>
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
            <el-button type="info" plain size="small" class="!rounded-lg !m-0" @click="router.push(`staff-workspace/${row.userId}`)">👁️ Xem Bàn Làm Việc</el-button>
            <el-button type="primary" plain size="small" class="!rounded-lg !m-0" @click="openReassignModal(row)">🔄 Rút & Chuyển</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showPipelineModal" :title="`🔗 Phân công & Cấp mức trần cho Sale #${assignPipelineForm.userId}`" width="500px" class="!rounded-2xl" @closed="selectedPipelinesForAssign = []">
      <p class="text-sm text-slate-500 mb-4">Chọn các luồng nhân viên này được phép chăm, và đặt "Sức chứa tối đa" cho riêng từng luồng.</p>
      <div class="mb-4">
        <label class="block font-bold text-slate-700 mb-1">1. Các luồng được phép truy cập:</label>
        <el-select v-model="selectedPipelinesForAssign" multiple class="w-full" placeholder="Chọn luồng..." @change="syncPipelineConfigList">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      <div v-if="assignPipelineForm.pipelines.length > 0" class="bg-slate-50 p-4 rounded-xl border border-slate-100">
        <label class="block font-bold text-slate-700 mb-3">2. Đặt mức trần (Capacity) độc lập:</label>
        <div v-for="config in assignPipelineForm.pipelines" :key="config.pipelineId" class="flex justify-between items-center mb-3 pb-3 border-b border-slate-200/50 last:mb-0 last:pb-0 last:border-none">
          <span class="font-bold text-sm text-indigo-700">{{ getPipelineName(config.pipelineId) }}</span>
          <div class="flex items-center gap-2">
            <span class="text-xs font-bold text-slate-400">Tối đa:</span>
            <el-input-number v-model="config.maxCapacity" :min="1" size="small" class="!w-24" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPipelineModal = false" class="!rounded-lg font-bold">Hủy</el-button>
        <el-button type="primary" @click="submitPipelineAssign" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none font-bold">Lưu phân công</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRevocationModal" title="⚠️ Xử lý Khách Hàng Tồn Đọng" width="600px" class="!rounded-2xl" @closed="danglingAction = 'KEEP'; newAssigneeIdForRevocation = null;">
      <el-alert type="warning" show-icon :closable="false" class="mb-4 !rounded-xl !bg-orange-50 border border-orange-200">
        <template #title><span class="font-black text-orange-800 text-base">Nhân viên này đang chăm sóc {{ affectedLeadsCount }} khách hàng thuộc các luồng vừa bị tước quyền!</span></template>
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
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-slate-800 text-[15px]">B. Chuyển giao ngay (Reassign)</span>
            <span class="text-sm text-slate-500 mt-1 mb-2 leading-snug">Bàn giao {{ affectedLeadsCount }} khách này sang cho Sale khác.</span>
            <div v-if="danglingAction === 'REASSIGN'" class="mt-2 w-full pr-4" @click.prevent>
              <el-select v-model="newAssigneeIdForRevocation" class="w-full" placeholder="Chọn Sale nhận bàn giao...">
                <el-option v-for="staff in store.staffList.filter(s => s.userId !== assignPipelineForm.userId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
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
        <el-button @click="showRevocationModal = false" class="!rounded-lg font-bold">Hủy bỏ</el-button>
        <el-button type="primary" @click="confirmPipelineAssign" :loading="store.isSubmitting" :disabled="danglingAction === 'REASSIGN' && !newAssigneeIdForRevocation" class="!rounded-lg !bg-indigo-600 !border-none font-bold px-6">Xác nhận thực thi</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReassignModal" :title="`🔄 Điều chuyển khách của Sale #${reassignForm.sourceStaffId}`" width="850px" class="!rounded-2xl" @closed="resetReassignModal">
      <div class="flex gap-4 mb-4 items-center bg-orange-50 p-3 rounded-xl border border-orange-100">
        <div class="flex-1">
           <label class="block text-xs font-bold text-orange-800 mb-1">Chuyển sang cho nhân viên (Bắt buộc):</label>
           <el-select v-model="reassignForm.newAssigneeId" class="w-full" placeholder="Chọn Sale nhận khách...">
             <el-option v-for="staff in store.staffList.filter(s => s.userId !== reassignForm.sourceStaffId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
           </el-select>
        </div>
      </div>
      <p class="font-bold text-slate-800 mb-3">Danh sách khách hàng <span class="text-rose-500 uppercase text-xs">(Đã gom theo luồng)</span>:</p>
      <div v-loading="isLoadingStaffLeads" class="max-h-[450px] overflow-y-auto pr-2 custom-scrollbar">
        <el-empty v-if="Object.keys(groupedStaffLeads).length === 0" description="Nhân viên này hiện không cầm khách nào đang chăm sóc." :image-size="80" />
        <div v-for="(leads, pId) in groupedStaffLeads" :key="pId" class="mb-5 last:mb-0 border border-indigo-100 rounded-xl overflow-hidden shadow-sm">
          <div class="bg-indigo-50/50 px-4 py-2 border-b border-indigo-100 flex justify-between items-center">
            <span class="font-black text-indigo-800 uppercase tracking-wide text-sm flex items-center gap-2"><span class="text-lg">📁</span> {{ getPipelineName(pId) }}</span>
            <el-tag type="info" effect="plain" class="!rounded-md !font-bold !bg-white">Đang có: {{ leads.length }} khách</el-tag>
          </div>
          <el-table :data="leads" size="small" @selection-change="(val: any[]) => handleGroupedLeadSelection(pId, val)" class="!border-none">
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
      <template #footer>
        <div class="flex justify-between items-center w-full">
          <span class="text-sm font-bold text-slate-500">Đã tick chọn: <b class="text-indigo-600 text-xl">{{ reassignSelectedLeads.length }}</b> khách</span>
          <div>
            <el-button @click="showReassignModal = false" class="!rounded-lg font-bold">Hủy</el-button>
            <el-button type="primary" @click="handleReassign" :loading="store.isSubmitting" :disabled="!reassignForm.newAssigneeId || reassignSelectedLeads.length === 0" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-md">🚀 Xác nhận Chuyển</el-button>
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
import { EditPen } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore();
const router = useRouter();

// ======================= STATE & VARS =======================
const showPipelineModal = ref(false);
const selectedPipelinesForAssign = ref<number[]>([]);
const assignPipelineForm = reactive({ userId: 0, pipelines: [] as { pipelineId: number, maxCapacity: number }[] });

const showRevocationModal = ref(false);
const affectedLeadsCount = ref(0);
const danglingAction = ref('KEEP');
const newAssigneeIdForRevocation = ref<number | null>(null);

const showReassignModal = ref(false);
const isLoadingStaffLeads = ref(false);
const sourceStaffLeads = ref<any[]>([]);
const reassignSelectedLeads = ref<any[]>([]);
const reassignForm = reactive({ sourceStaffId: 0, newAssigneeId: null as number | null });
const selectedLeadsByPipeline = ref<Record<string, any[]>>({});

// ======================= METHODS =======================

// 🌟 THÊM MỚI: Hàm kiểm tra được phép tick chọn khách hàng hay không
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
  if (ratio >= 0.9) return { text: 'text-red-600', hex: '#ef4444' };
  if (ratio >= 0.7) return { text: 'text-orange-500', hex: '#f97316' };
  return { text: 'text-emerald-600', hex: '#10b981' };
};

const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const openPipelineAssignModal = (row: any) => {
  assignPipelineForm.userId = row.userId;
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
</style>