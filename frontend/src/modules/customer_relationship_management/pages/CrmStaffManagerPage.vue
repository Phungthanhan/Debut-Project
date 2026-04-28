<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)]">
    
    <StaffHeader />

    <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-2">
      <el-tabs v-model="activeTab" class="crm-staff-tabs px-4 pt-2">
        
        <el-tab-pane label="Sức Tải & Phân Luồng" name="capacity">
          <TabCapacity />
        </el-tab-pane>

        <el-tab-pane label="📡 Radar Sức Chứa (Luồng)" name="radar">
          <TabRadar />
        </el-tab-pane>

        <el-tab-pane label="Giao Chỉ Tiêu KPI" name="kpi">
          <TabKpi />
        </el-tab-pane>

        <el-tab-pane label="Phân Quyền & Cấp Tài Khoản" name="roles">
          <TabRoles />
        </el-tab-pane>

      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useCrmStaffManagerStore } from '../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';

import StaffHeader from './components/staff_manager/StaffHeader.vue';
import TabCapacity from './components/staff_manager/TabCapacity.vue';
import TabRadar from './components/staff_manager/TabRadar.vue';
import TabKpi from './components/staff_manager/TabKpi.vue';
import TabRoles from './components/staff_manager/TabRoles.vue';

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore();

const activeTab = ref('capacity'); 

onMounted(() => {
  store.fetchStaffStatus();
  settingsStore.fetchPipelines(); 
});
</script>

<style scoped>
/* CSS dùng chung cho Tab lớn bên ngoài */
:deep(.crm-staff-tabs .el-tabs__item) { font-weight: 600; color: #64748b; font-size: 16px; padding: 0 24px; }
:deep(.crm-staff-tabs .el-tabs__item.is-active) { color: #4f46e5; }
:deep(.crm-staff-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 3px; border-radius: 3px; }
</style>