<template>
  <div class="p-6 max-w-[1600px] mx-auto min-h-[calc(100vh-80px)] flex flex-col">
    <el-tabs v-model="activeTab" class="crm-lead-tabs custom-tabs">
      
      <!-- TAB 1: BỂ QUẢN LÝ -->
      <el-tab-pane label="Quản lý Lead Tổng & Ao Chung" name="main">
        <TabLeadManagement v-if="activeTab === 'main'" />
      </el-tab-pane>

      <!-- TAB 2: BÁO CÁO KẾ TOÁN -->
      <el-tab-pane label="Báo Cáo & Đối Soát Kế Toán" name="lost_analysis">
        <TabFinancialReport v-if="activeTab === 'lost_analysis'" />
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import TabLeadManagement from './components/lead_management/TabLeadManagement.vue';
import TabFinancialReport from './components/lead_management/TabFinancialReport.vue';

const activeTab = ref('main');
</script>

<style scoped>
:deep(.custom-tabs .el-tabs__item) { 
  font-weight: 800; color: #94a3b8; font-size: 16px; padding: 0 32px; height: 50px; 
}
:deep(.custom-tabs .el-tabs__item.is-active) { color: #1e293b; }
:deep(.custom-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 4px; border-radius: 4px; }
:deep(.custom-tabs .el-tabs__nav-wrap::after) { height: 1px; background-color: #f1f5f9; }
</style>