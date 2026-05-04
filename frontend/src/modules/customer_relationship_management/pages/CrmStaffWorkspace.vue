// frontend/src/modules/customer_relationship_management/pages/CrmStaffWorkspace.vue
<template>
  <div class="p-6 max-w-[1800px] mx-auto min-h-[calc(100vh-80px)] flex flex-col animate-fade-in">
    
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4 shrink-0">
      <div>
        <div class="flex items-center gap-3">
          <el-button circle @click="$router.push('/admin/crm/staff-management')" class="!bg-slate-100 !border-none hover:!bg-slate-200 shadow-sm">
            <ArrowLeft class="w-4 h-4 text-slate-600" />
          </el-button>
          <h1 class="text-2xl font-black text-slate-800 tracking-tight flex items-center gap-2">
            <Monitor class="w-6 h-6 text-indigo-500" />
            Giám sát Bàn Làm Việc: <span class="text-indigo-600">{{ currentStaffEmail }}</span>
          </h1>
        </div>
        <p class="text-slate-500 mt-1 ml-11 font-medium">Theo dõi tiến độ khách hàng và điều phối trực tiếp</p>
      </div>
      
      <div class="flex items-center gap-3 bg-white p-2 rounded-xl shadow-sm border border-slate-200">
        <span class="text-sm font-black text-slate-600 pl-2 uppercase tracking-widest text-[11px]">CHỌN LUỒNG:</span>
        <el-select v-model="selectedPipelineId" class="w-64 custom-select" placeholder="Đang tải..." @change="loadWorkspace">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
    </div>

    <div class="flex-1 overflow-x-auto pb-4" v-loading="isLoading">
      <div class="flex gap-4 h-full items-start" style="min-width: max-content;">
        
        <div 
          v-for="stage in stages" :key="stage.id"
          class="w-[320px] shrink-0 flex flex-col h-full max-h-[calc(100vh-200px)] bg-slate-50/80 rounded-[20px] border border-slate-200/60 overflow-hidden shadow-sm"
        >
          <div class="p-3 border-b border-slate-200/60 bg-white flex justify-between items-center shrink-0" :style="`border-top: 4px solid ${stage.color || '#4f46e5'}`">
            <h3 class="font-black text-slate-700 uppercase tracking-wide text-xs flex items-center gap-2">
              <div class="w-2 h-2 rounded-full" :style="`background-color: ${stage.color || '#4f46e5'}`"></div>
              {{ stage.name }}
            </h3>
            <el-tag type="info" class="!rounded-full !font-black !bg-slate-100 !text-slate-600 !border-none">{{ getLeadsByStage(stage.id).length }}</el-tag>
          </div>

          <div class="p-3 flex-1 overflow-y-auto space-y-3 custom-scrollbar">
            
            <div 
              v-for="lead in getLeadsByStage(stage.id)" :key="lead.id"
              class="bg-white p-4 rounded-2xl shadow-sm border border-slate-100 hover:shadow-md hover:border-indigo-200 transition-all relative group"
            >
              <div class="flex justify-between items-start mb-2">
                <div class="font-bold text-slate-800 truncate pr-2 text-sm" :title="lead.studentName">{{ lead.studentName || 'Khách vãng lai' }}</div>
                <span class="text-[10px] font-black text-emerald-600 bg-emerald-50 px-2 py-1 rounded-md shrink-0 border border-emerald-100">
                  {{ formatCurrency(lead.expectedRevenue) }}
                </span>
              </div>
              
              <div class="text-xs font-bold text-slate-500 mb-3 flex items-center gap-1.5">
                <Phone class="w-3 h-3 text-indigo-400" /> {{ lead.phone }}
              </div>

              <div class="text-[10px] font-black text-slate-400 mb-3 line-clamp-2 uppercase tracking-tight" :title="lead.utmSource">
                Nguồn: <span class="text-slate-500 bg-slate-100 px-1.5 py-0.5 rounded ml-1">{{ lead.utmSource || 'Trực tiếp' }}</span>
              </div>

              <div class="pt-3 border-t border-slate-50 flex justify-between items-center opacity-0 group-hover:opacity-100 transition-opacity">
                <el-button link type="primary" class="!font-bold !text-[11px]" @click="openLeadDetail(lead.id)">
                  <Eye class="w-3 h-3 mr-1" /> Chi tiết
                </el-button>
                <el-button type="danger" plain size="small" class="!rounded-lg !text-[10px] !font-bold !h-7 bg-rose-50 border-rose-100 text-rose-600" @click="openQuickReassign(lead)">
                  <ArrowLeftRight class="w-3 h-3 mr-1" /> Rút khách
                </el-button>
              </div>
            </div>

            <div v-if="getLeadsByStage(stage.id).length === 0" class="py-10 text-center flex flex-col items-center justify-center border-2 border-dashed border-slate-200/60 rounded-xl bg-slate-50/50">
              <Ghost class="w-8 h-8 text-slate-300 mb-2" />
              <span class="text-slate-400 text-[11px] font-bold uppercase tracking-widest">Cột này đang trống</span>
            </div>
            
          </div>
        </div>

      </div>
    </div>

    <!-- 🌟 MODAL CHUYỂN KHÁCH NHANH -->
    <el-dialog v-model="showReassignModal" width="450px" class="premium-dialog" @closed="newAssigneeId = null">
      <template #header>
        <div class="flex items-center gap-3 text-indigo-700">
          <div class="p-2 bg-indigo-100 rounded-xl"><ArrowLeftRight class="w-5 h-5" /></div>
          <span class="font-black text-lg text-slate-800">Rút Khách Hàng Nhanh</span>
        </div>
      </template>

      <div v-if="selectedLead" class="mb-5">
        <p class="text-xs font-black uppercase tracking-widest text-slate-400 mb-2">Đang điều chuyển khách hàng:</p>
        <div class="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex items-center gap-3">
          <div class="w-10 h-10 bg-indigo-100 text-indigo-600 rounded-xl flex items-center justify-center font-black">
            {{ selectedLead.studentName ? selectedLead.studentName.charAt(0).toUpperCase() : 'U' }}
          </div>
          <div>
            <p class="font-bold text-slate-800">{{ selectedLead.studentName || 'Khách vãng lai' }}</p>
            <p class="text-xs font-bold text-slate-500 mt-0.5 flex items-center gap-1"><Phone class="w-3 h-3" /> {{ selectedLead.phone }}</p>
          </div>
        </div>
      </div>

      <el-form label-position="top">
        <el-form-item required>
          <template #label>
             <span class="text-xs font-black uppercase tracking-widest text-indigo-800">Chuyển cho Sale mới (Email):</span>
          </template>
          <!-- 🌟 DROPDOWN CHỈ HIỂN THỊ SALE THUỘC LUỒNG HIỆN TẠI -->
          <el-select v-model="newAssigneeId" class="w-full custom-select" placeholder="Chọn Sale nhận khách (Theo Email)..." size="large">
            <el-option v-for="staff in availableStaffForReassign" :key="staff.userId" :label="staff.email || 'Chưa cập nhật Email'" :value="staff.userId">
              <div class="flex items-center justify-between">
                <span class="font-bold">{{ staff.email }}</span>
                <span class="text-xs text-slate-400 font-bold">ID: #{{ staff.userId }}</span>
              </div>
            </el-option>
          </el-select>
          <p v-if="availableStaffForReassign.length === 0" class="text-xs font-bold text-rose-500 mt-2">
            ⚠️ Không có nhân viên Sale nào khác được phân quyền vào luồng (Pipeline) này.
          </p>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="flex justify-end gap-3 mt-2">
          <el-button @click="showReassignModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitReassign" :loading="isSubmitting" :disabled="!newAssigneeId" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6 shadow-md shadow-indigo-200">
            Xác nhận chuyển
          </el-button>
        </div>
      </template>
    </el-dialog>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" @refresh="loadWorkspace" />

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { crmLeadService } from '../services/crm-lead.service';
import { useCrmStaffManagerStore } from '../stores/crm-staff-manager.store';
import { useAppStore } from '@/stores/app.store';
import { crmSettingService } from '../services/crm-settings.service';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';
import { 
  ArrowLeft, Monitor, Phone, Eye, ArrowLeftRight, Ghost
} from 'lucide-vue-next';

const route = useRoute();
const router = useRouter(); 
const appStore = useAppStore();
const settingsStore = useCrmSettingsStore();
const staffManagerStore = useCrmStaffManagerStore();

const staffId = route.params.id as string;
const selectedPipelineId = ref<number | null>(null);

const isLoading = ref(false);
const isSubmitting = ref(false);
const stages = ref<any[]>([]);
const leads = ref<any[]>([]);

// Reassign
const showReassignModal = ref(false);
const selectedLead = ref<any>(null);
const newAssigneeId = ref<number | null>(null);

const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);

onMounted(async () => {
  // Tải danh sách cấu hình/luồng
  await settingsStore.fetchPipelines();
  if (settingsStore.pipelines.length > 0) {
    selectedPipelineId.value = settingsStore.pipelines[0]?.id ?? null;
    loadWorkspace();
  }
  
  // Tải danh sách nhân viên nếu chưa có
  if(staffManagerStore.staffList.length === 0) {
     await staffManagerStore.fetchStaffStatus();
  }
});

// 🌟 TÍNH TOÁN HIỂN THỊ EMAIL Ở TIÊU ĐỀ
const currentStaffEmail = computed(() => {
  const staff = staffManagerStore.staffList.find(s => s.userId === Number(staffId));
  return staff?.email || `ID #${staffId}`;
});

// 🌟 LOGIC MỚI: CHỈ LỌC NHÂN VIÊN ĐANG CÓ MẶT TRONG PIPELINE HIỆN TẠI VÀ KHÁC NHÂN VIÊN HIỆN TẠI
const availableStaffForReassign = computed(() => {
  if (!selectedPipelineId.value) return [];
  
  return staffManagerStore.staffList.filter(staff => {
    // 1. Loại bỏ chính nhân viên đang bị xem (Không tự chuyển cho chính mình)
    if (staff.userId === Number(staffId)) return false;
    
    // 2. Chỉ lấy những nhân viên có pipelineConfigs chứa selectedPipelineId
    const hasAccessToPipeline = staff.pipelineConfigs?.some((config: any) => config.pipelineId === selectedPipelineId.value);
    
    return hasAccessToPipeline;
  });
});

const loadWorkspace = async () => {
  if (!selectedPipelineId.value || !staffId) return;
  isLoading.value = true;
  
  try {
    const stageRes: any = await crmSettingService.getStages(selectedPipelineId.value);
    stages.value = stageRes.result || stageRes.data || [];

    const leadRes: any = await crmLeadService.searchLeads({ 
      assignedTo: staffId, 
      pipelineId: selectedPipelineId.value,
      size: 1000 
    });
    
    const leadData = leadRes.result || leadRes.data || leadRes;
    leads.value = leadData.content || leadData.items || [];

  } catch (error) {
    appStore.notifyError("Lỗi tải dữ liệu bàn làm việc");
  } finally {
    isLoading.value = false;
  }
};

const getLeadsByStage = (stageId: number) => {
  return leads.value.filter(l => l.stageId === stageId);
};

const openLeadDetail = (id: number) => {
  leadDetailDrawerRef.value?.open(id);
};

const openQuickReassign = (lead: any) => {
  selectedLead.value = lead;
  newAssigneeId.value = null;
  showReassignModal.value = true;
};

const submitReassign = async () => {
  if (!selectedLead.value || !newAssigneeId.value) return;
  isSubmitting.value = true;
  
  try {
    await staffManagerStore.reassignLeads({
       leadIds: [selectedLead.value.id],
       newAssigneeId: newAssigneeId.value
    });
    
    showReassignModal.value = false;
    loadWorkspace(); 
  } catch (e) {
     console.error(e);
  } finally {
    isSubmitting.value = false;
  }
};

const formatCurrency = (val: number) => {
  if (!val) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

:deep(.custom-select .el-input__wrapper) { border-radius: 12px; box-shadow: none !important; border: 1px solid #e2e8f0; }
:deep(.custom-select .el-input__wrapper.is-focus) { border-color: #4f46e5; }
:deep(.premium-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.premium-dialog .el-dialog__header) { padding-top: 24px; font-weight: 900; }
</style>