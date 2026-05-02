// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabCapacity.vue
<template>
  <div class="py-4">
    <div class="w-full overflow-x-auto rounded-xl border border-slate-100 shadow-sm">
      <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
        <el-table-column label="Nhân viên" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold flex-shrink-0">
                {{ row.staffName ? row.staffName.charAt(0) : row.userId }}
              </div>
              <div>
                <p class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</p>
                <p class="text-xs text-slate-500">ID: {{ row.userId }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Luồng phụ trách (Pipeline)" min-width="260">
          <template #default="{ row }">
            <div class="flex flex-wrap gap-2 items-center">
              <el-tag v-for="conf in row.pipelineConfigs" :key="conf.pipelineId" size="small" type="info" class="!rounded-md !border-none !bg-slate-100 !text-slate-600 font-bold">
                {{ getPipelineName(conf.pipelineId) }}
              </el-tag>
              <span v-if="!row.pipelineConfigs?.length" class="text-xs text-rose-500 italic font-medium">Chưa phân luồng</span>
              <el-button link type="primary" class="!ml-1" @click="openPipelineAssignModal(row)">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-4 h-4"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.89 1.147l-3.111.933.933-3.11a4.5 4.5 0 011.147-1.89l12.98-12.98z" /><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 7.125L16.875 4.5" /></svg>
              </el-button>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Sức chứa TỔNG" min-width="220">
          <template #default="{ row }">
            <div class="pr-4 md:pr-6">
              <div class="flex justify-between text-xs font-bold mb-1 items-center">
                <span :class="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).text">
                  Đang chăm: {{ row.currentLeadsCount }} / Tối đa: {{ row.maxLeadsCapacity }}
                </span>
                <el-button link type="primary" class="!p-0 !h-auto" @click="handleEditCapacity(row)">
                  <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-4 h-4"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.89 1.147l-3.111.933.933-3.11a4.5 4.5 0 011.147-1.89l12.98-12.98z" /><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 7.125L16.875 4.5" /></svg>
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

        <el-table-column label="Thao tác" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="flex flex-col gap-2 w-full">
              <el-button type="info" plain size="small" class="!rounded-lg !m-0 w-full justify-start" @click="router.push(`staff-workspace/${row.userId}`)">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-4 h-4 mr-1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
                Xem Bàn Việc
              </el-button>
              <el-button type="primary" plain size="small" class="!rounded-lg !m-0 w-full justify-start" @click="openReassignModal(row)">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-4 h-4 mr-1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0l3.181 3.183a8.25 8.25 0 0013.803-3.7M4.031 9.865a8.25 8.25 0 0113.803-3.7l3.181 3.182m0-4.991v4.99" /></svg>
                Rút & Chuyển
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- DIALOG: Pipeline Assign -->
    <el-dialog v-model="showPipelineModal" :title="`Phân công Luồng: Sale #${assignPipelineForm.userId}`" width="95%" style="max-width: 500px;" class="premium-dialog">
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
             <el-input-number v-model="config.maxCapacity" :min="1" size="small" class="!w-24" />
          </div>
        </div>
      </div>
      <template #footer>
        <div class="flex gap-3 justify-end mt-2">
          <el-button @click="showPipelineModal = false" class="!rounded-xl font-bold">Hủy</el-button>
          <el-button type="primary" @click="submitPipelineAssign" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6">Lưu phân công</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Revocation -->
    <el-dialog v-model="showRevocationModal" title="Xử lý Khách Hàng Tồn Đọng" width="95%" style="max-width: 600px;" class="!rounded-2xl" @closed="danglingAction = 'KEEP'; newAssigneeIdForRevocation = null;">
      <template #header="{ titleId, titleClass }">
        <div class="flex items-center gap-2 text-orange-600">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
          <span :id="titleId" :class="[titleClass, 'font-bold text-lg']">Xử lý Khách Hàng Tồn Đọng</span>
        </div>
      </template>
      <el-alert type="warning" :closable="false" class="mb-4 !rounded-xl !bg-orange-50 border border-orange-200">
        <template #title><span class="font-black text-orange-800 text-base md:text-sm">Nhân viên này đang chăm sóc {{ affectedLeadsCount }} khách hàng thuộc các luồng vừa bị tước quyền!</span></template>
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
        <div class="flex justify-end gap-2 mt-4">
          <el-button @click="showRevocationModal = false" class="!rounded-lg font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="confirmPipelineAssign" :loading="store.isSubmitting" :disabled="danglingAction === 'REASSIGN' && !newAssigneeIdForRevocation" class="!rounded-lg !bg-indigo-600 !border-none font-bold px-6">Xác nhận thực thi</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Reassign Modal -->
    <el-dialog v-model="showReassignModal" width="95%" style="max-width: 850px;" class="!rounded-2xl" @closed="resetReassignModal">
      <template #header="{ titleId, titleClass }">
        <div class="flex items-center gap-2 text-indigo-700">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6"><path stroke-linecap="round" stroke-linejoin="round" d="M7.5 21L3 16.5m0 0L7.5 12M3 16.5h13.5m0-13.5L21 7.5m0 0L16.5 12M21 7.5H7.5" /></svg>
          <span :id="titleId" :class="[titleClass, 'font-bold text-lg']">Điều chuyển khách của Sale #{{ reassignForm.sourceStaffId }}</span>
        </div>
      </template>

      <div class="flex flex-col sm:flex-row gap-4 mb-4 sm:items-center bg-orange-50 p-4 rounded-xl border border-orange-100">
        <div class="flex-1 w-full">
           <label class="block text-xs font-bold text-orange-800 mb-2">Chuyển sang cho nhân viên (Bắt buộc):</label>
           <el-select v-model="reassignForm.newAssigneeId" class="w-full" placeholder="Chọn Sale nhận khách...">
             <el-option v-for="staff in store.staffList.filter(s => s.userId !== reassignForm.sourceStaffId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
           </el-select>
        </div>
      </div>
      
      <p class="font-bold text-slate-800 mb-3">Danh sách khách hàng <span class="text-rose-500 uppercase text-xs">(Đã gom theo luồng)</span>:</p>
      
      <div v-loading="isLoadingStaffLeads" class="max-h-[50vh] overflow-y-auto pr-1 md:pr-2 custom-scrollbar">
        <el-empty v-if="Object.keys(groupedStaffLeads).length === 0" description="Nhân viên này hiện không cầm khách nào đang chăm sóc." :image-size="80" />
        <div v-for="(leads, pId) in groupedStaffLeads" :key="pId" class="mb-5 last:mb-0 border border-indigo-100 rounded-xl overflow-hidden shadow-sm">
          <div class="bg-indigo-50/50 px-4 py-3 border-b border-indigo-100 flex justify-between items-center">
            <span class="font-black text-indigo-800 uppercase tracking-wide text-sm flex items-center gap-2">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 12.75V12A2.25 2.25 0 014.5 9.75h15A2.25 2.25 0 0121.75 12v.75m-8.69-6.44l-2.12-2.12a1.5 1.5 0 00-1.061-.44H4.5A2.25 2.25 0 002.25 6v12a2.25 2.25 0 002.25 2.25h15A2.25 2.25 0 0021.75 18V9a2.25 2.25 0 00-2.25-2.25h-5.379a1.5 1.5 0 01-1.06-.44z" /></svg>
              {{ getPipelineName(pId) }}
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
            <el-button @click="showReassignModal = false" class="!rounded-lg font-bold flex-1 sm:flex-none">Hủy</el-button>
            <el-button type="primary" @click="handleReassign" :loading="store.isSubmitting" :disabled="!reassignForm.newAssigneeId || reassignSelectedLeads.length === 0" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-md flex-1 sm:flex-none">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 mr-1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M15.59 14.37a6 6 0 01-5.84 7.38v-4.8m5.84-2.58a14.98 14.98 0 006.16-12.12A14.98 14.98 0 009.631 8.41m5.96 5.96a14.926 14.926 0 01-5.841 2.58m-.119-8.54a6 6 0 00-7.381 5.84h4.8m2.581-5.84a14.927 14.927 0 00-2.58 5.84m2.699 2.7c-.103.021-.207.041-.311.06a15.09 15.09 0 01-2.448-2.448 14.9 14.9 0 01.06-.312m-2.24 2.39a4.493 4.493 0 00-1.757 4.306 4.438 4.438 0 002.736-2.737 4.493 4.493 0 004.312-1.756m-5.464-5.464L12 12m-6.327-4.108a4.492 4.492 0 00-1.756 4.313 4.438 4.438 0 002.737-2.738 4.493 4.493 0 004.305-1.756" /></svg>
              Xác nhận Chuyển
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