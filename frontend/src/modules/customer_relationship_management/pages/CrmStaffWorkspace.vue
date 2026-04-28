<template>
  <div class="p-6 max-w-[1800px] mx-auto min-h-[calc(100vh-80px)] flex flex-col">
    
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4 shrink-0">
      <div>
        <div class="flex items-center gap-3">
          <el-button circle @click="$router.push('/admin/crm/staff-management')" class="!bg-slate-100 !border-none hover:!bg-slate-200">
            <el-icon><Back /></el-icon>
          </el-button>
          <h1 class="text-2xl font-black text-slate-800 tracking-tight">
            👁️ Giám sát Bàn Làm Việc: <span class="text-indigo-600">Nhân viên #{{ staffId }}</span>
          </h1>
        </div>
        <p class="text-slate-500 mt-1 ml-11 font-medium">Theo dõi tiến độ khách hàng và điều phối trực tiếp</p>
      </div>
      
      <div class="flex items-center gap-3 bg-white p-2 rounded-xl shadow-sm border border-slate-200">
        <span class="text-sm font-bold text-slate-600 pl-2">Chọn Luồng:</span>
        <el-select v-model="selectedPipelineId" class="w-64" placeholder="Đang tải..." @change="loadWorkspace">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
    </div>

    <div class="flex-1 overflow-x-auto pb-4" v-loading="isLoading">
      <div class="flex gap-4 h-full items-start" style="min-width: max-content;">
        
        <div 
          v-for="stage in stages" :key="stage.id"
          class="w-[320px] shrink-0 flex flex-col h-full max-h-[calc(100vh-200px)] bg-slate-50 rounded-2xl border border-slate-200 overflow-hidden"
        >
          <div class="p-3 border-b border-slate-200 bg-slate-100/50 flex justify-between items-center shrink-0" :style="`border-top: 4px solid ${stage.color || '#4f46e5'}`">
            <h3 class="font-black text-slate-700 uppercase tracking-wide text-sm">{{ stage.name }}</h3>
            <el-tag type="info" class="!rounded-full !font-bold">{{ getLeadsByStage(stage.id).length }}</el-tag>
          </div>

          <div class="p-3 flex-1 overflow-y-auto space-y-3 custom-scrollbar">
            
            <div 
              v-for="lead in getLeadsByStage(stage.id)" :key="lead.id"
              class="bg-white p-4 rounded-xl shadow-sm border border-slate-100 hover:shadow-md transition-shadow relative group"
            >
              <div class="flex justify-between items-start mb-2">
                <div class="font-bold text-slate-800 truncate pr-2" :title="lead.studentName">{{ lead.studentName || 'Chưa rõ tên' }}</div>
                <span class="text-xs font-black text-emerald-600 bg-emerald-50 px-2 py-1 rounded-md shrink-0">
                  {{ formatCurrency(lead.expectedRevenue) }}
                </span>
              </div>
              
              <div class="text-xs text-slate-500 mb-3 flex items-center gap-1">
                <span class="text-indigo-400">📞</span> {{ lead.phone }}
              </div>

              <div class="text-[10px] font-medium text-slate-400 mb-3 line-clamp-2" :title="lead.utmSource">
                Nguồn: <b class="uppercase text-slate-500">{{ lead.utmSource || 'Tự tìm kiếm' }}</b>
              </div>

              <div class="pt-3 border-t border-slate-50 flex justify-between items-center opacity-0 group-hover:opacity-100 transition-opacity">
                <el-button link type="primary" size="small" class="!font-bold !text-[11px]" @click="openLeadDetail(lead.id)">
                  Xem chi tiết
                </el-button>
                <el-button type="danger" plain size="small" class="!rounded-lg !text-[11px] !font-bold" @click="openQuickReassign(lead)">
                  🔄 Rút khách
                </el-button>
              </div>
            </div>

            <div v-if="getLeadsByStage(stage.id).length === 0" class="py-8 text-center text-slate-400 text-xs font-medium border-2 border-dashed border-slate-200 rounded-xl">
              Không có khách nào
            </div>
            
          </div>
        </div>

      </div>
    </div>

    <el-dialog v-model="showReassignModal" title="🔄 Rút Khách Hàng Nhanh" width="400px" class="!rounded-2xl">
      <div v-if="selectedLead" class="mb-4">
        <p class="text-sm text-slate-500">Bạn đang điều chuyển khách hàng:</p>
        <div class="p-3 bg-slate-50 rounded-xl border border-slate-100 mt-2">
          <p class="font-bold text-slate-800">{{ selectedLead.studentName }}</p>
          <p class="text-xs text-slate-500">{{ selectedLead.phone }}</p>
        </div>
      </div>

      <el-form label-position="top">
        <el-form-item label="Chuyển sang cho nhân viên mới:" required>
          <el-select v-model="newAssigneeId" class="w-full" placeholder="Chọn Sale nhận khách...">
            <el-option v-for="staff in staffManagerStore.staffList.filter(s => s.userId !== Number(staffId))" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showReassignModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="submitReassign" :loading="isSubmitting" :disabled="!newAssigneeId" class="!rounded-lg !bg-indigo-600 !border-none">Xác nhận chuyển</el-button>
      </template>
    </el-dialog>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" @refresh="loadWorkspace" />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Back } from '@element-plus/icons-vue';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { crmLeadService } from '../services/crm-lead.service';
import { useCrmStaffManagerStore } from '../stores/crm-staff-manager.store';
import { useAppStore } from '@/stores/app.store';
import { crmSettingService } from '../services/crm-settings.service';

// 🌟 IMPORT COMPONENT VÀO ĐÂY
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

const route = useRoute();
const router = useRouter(); // Bổ sung router để dùng cho nút Back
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

// 🌟 KHAI BÁO REF CHO DRAWER
const leadDetailDrawerRef = ref<InstanceType<typeof CrmLeadDetailDrawer> | null>(null);

onMounted(async () => {
  // 1. Tải danh sách các luồng
  await settingsStore.fetchPipelines();
  if (settingsStore.pipelines.length > 0) {
    selectedPipelineId.value = settingsStore.pipelines[0]?.id ?? null;
    loadWorkspace();
  }
  
  // 2. Tải danh sách nhân viên để nhét vào Dropdown chuyển Sale
  if(staffManagerStore.staffList.length === 0) {
     staffManagerStore.fetchStaffStatus();
  }
});

const loadWorkspace = async () => {
  if (!selectedPipelineId.value || !staffId) return;
  isLoading.value = true;
  
  try {
    // 1. Lấy danh sách các cột (Stages) của Luồng này
    const stageRes: any = await crmSettingService.getStages(selectedPipelineId.value);
    stages.value = stageRes.result || stageRes.data || [];

    // 2. Lấy toàn bộ khách hàng của Nhân viên này trong Luồng này
    const leadRes: any = await crmLeadService.searchLeads({ 
      assignedTo: staffId, 
      pipelineId: selectedPipelineId.value,
      size: 1000 // Tải max để vẽ lên Kanban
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

// 🌟 GỌI HÀM OPEN TỪ COMPONENT CON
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
    // Tái sử dụng API Reassign Bulk ở trang Manager (Gửi mảng 1 phần tử)
    await staffManagerStore.reassignLeads({
       leadIds: [selectedLead.value.id],
       newAssigneeId: newAssigneeId.value
    });
    
    showReassignModal.value = false;
    loadWorkspace(); // Tải lại bàn làm việc để thẻ khách biến mất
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
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent; 
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1; 
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8; 
}
</style>