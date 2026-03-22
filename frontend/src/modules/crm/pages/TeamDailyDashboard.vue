<template>
  <div class="p-8 bg-[#F8FAFC] min-h-[calc(100vh-80px)]">
    <div class="flex justify-between items-end mb-8">
      <div>
        <h1 class="text-[28px] font-bold text-gray-900 tracking-tight">Báo Cáo Năng Suất Đội Sale</h1>
        <p class="text-sm text-gray-500 font-medium mt-1">Tổng quan hiệu suất và phát hiện điểm mù trong 5 phút.</p>
      </div>
      
      <div class="flex items-center gap-3">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="Chọn ngày xem"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          :clearable="false"
          @change="loadData"
          class="custom-datepicker"
        />
        <el-button type="primary" class="bg-blue-600" @click="loadData">
          <el-icon class="mr-2"><Refresh /></el-icon> Làm mới
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
      <el-table 
        :data="sortedTeamData" 
        style="width: 100%" 
        v-loading="loadingTeam" 
        header-cell-class-name="bg-gray-50/50 text-gray-500 font-bold text-xs uppercase tracking-wider"
        @row-click="openStaffDetail"
      >
        <el-table-column label="Nhân viên Sale" min-width="250">
          <template #default="{ row }">
            <div class="flex items-center gap-3 cursor-pointer group">
              <el-avatar :size="40" class="bg-blue-100 text-blue-600 font-bold">{{ row.staffName.charAt(0) }}</el-avatar>
              <div>
                <div class="font-bold text-gray-900 group-hover:text-blue-600">{{ row.staffName }}</div>
                <div class="text-xs text-gray-400">ID: #{{ row.staffId }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Lead Mới" align="center" width="120">
          <template #default="{ row }">
            <span class="font-semibold text-gray-700">{{ row.overview.newLeadsAssigned }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Tương Tác" align="center" width="120">
          <template #default="{ row }">
            <span class="font-bold text-gray-800">{{ row.overview.totalActivities }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Chốt (WON)" align="center" width="150">
          <template #default="{ row }">
            <span class="px-3 py-1 rounded-full bg-green-50 text-green-600 font-bold border border-green-100">
              {{ row.overview.leadsWon }} Đơn
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Quá Hạn SLA" align="center" width="150">
          <template #default="{ row }">
            <span v-if="row.overview.slaViolated > 0" class="px-3 py-1 rounded-full bg-red-50 text-red-600 font-bold border border-red-100 animate-pulse">
              <el-icon class="mr-1"><Warning /></el-icon> {{ row.overview.slaViolated }}
            </span>
            <span v-else class="text-gray-300 font-medium">0</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

   <StaffDailyDetailDrawer 
      v-model:visible="drawerVisible" 
      :staffId="selectedStaffId" 
      :staffName="selectedStaffName"
      :date="selectedDate || ''" 
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { storeToRefs } from 'pinia';
import { Refresh, Warning } from '@element-plus/icons-vue';
import { useCrmReportStore } from '../stores/crm-report.store';
import StaffDailyDetailDrawer from '../components/StaffDailyDetailDrawer.vue'; 

const store = useCrmReportStore();
const { teamSummary, loadingTeam } = storeToRefs(store);

const selectedDate = ref(new Date().toISOString().split('T')[0]);

const drawerVisible = ref(false);
const selectedStaffId = ref<number | null>(null);
const selectedStaffName = ref('');

const loadData = () => {
  if (!selectedDate.value) return; // Nếu bị undefined thì không gọi API
  store.fetchTeamSummary(selectedDate.value);
};

// Thuật toán Sắp xếp: Ai vi phạm SLA đưa lên đầu -> Xong đến ai chốt đơn nhiều nhất
const sortedTeamData = computed(() => {
  return [...teamSummary.value].sort((a, b) => {
    if (b.overview.slaViolated !== a.overview.slaViolated) {
      return b.overview.slaViolated - a.overview.slaViolated;
    }
    return b.overview.leadsWon - a.overview.leadsWon;
  });
});

const openStaffDetail = (row: any) => {
  selectedStaffId.value = row.staffId;
  selectedStaffName.value = row.staffName;
  drawerVisible.value = true;
};

onMounted(() => { loadData(); });
</script>

<style scoped>
.custom-datepicker :deep(.el-input__wrapper) { box-shadow: none !important; border: 1px solid #E5E7EB; border-radius: 8px; }
</style>