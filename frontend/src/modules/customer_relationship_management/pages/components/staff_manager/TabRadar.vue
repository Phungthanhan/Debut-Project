<template>
  <div class="py-4">
    <div class="flex items-center gap-4 mb-6 bg-slate-50 p-4 rounded-xl border border-slate-100">
      <span class="font-bold text-slate-700">🔍 Chọn Luồng (Pipeline) để soi:</span>
      <el-select v-model="radarPipelineId" class="w-64" placeholder="Chọn luồng..." @change="loadRadarStats">
        <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
      </el-select>
    </div>

    <div v-if="store.currentRadarStat" v-loading="store.isRadarLoading" class="animate-fade-in">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
        <div class="bg-indigo-50 p-5 rounded-2xl border border-indigo-100">
          <p class="text-xs font-black text-indigo-400 uppercase tracking-widest mb-1">Tổng Quân Số</p>
          <p class="text-3xl font-black text-indigo-700">{{ store.currentRadarStat.totalSales }} Sale</p>
        </div>
        <div class="bg-blue-50 p-5 rounded-2xl border border-blue-100">
          <p class="text-xs font-black text-blue-400 uppercase tracking-widest mb-1">Đang Ôm Số (In-progress)</p>
          <p class="text-3xl font-black text-blue-700">{{ store.currentRadarStat.currentTotalLeads }} Khách</p>
        </div>
        <div class="bg-emerald-50 p-5 rounded-2xl border border-emerald-100">
          <p class="text-xs font-black text-emerald-400 uppercase tracking-widest mb-1">Tổng Sức Chứa</p>
          <div class="flex items-baseline gap-2">
            <p class="text-3xl font-black text-emerald-700">{{ store.currentRadarStat.totalCapacity }}</p>
            <span class="text-sm font-bold text-emerald-600">(Còn dư {{ Math.max(0, store.currentRadarStat.totalCapacity - store.currentRadarStat.currentTotalLeads) }})</span>
          </div>
        </div>
      </div>

      <h3 class="font-black text-slate-700 mb-3">Chi tiết từng nhân sự trong luồng:</h3>
      <el-table :data="store.currentRadarStat.staffDetails" border class="!rounded-xl shadow-sm">
        <el-table-column label="Sale Phụ Trách" prop="staffName" min-width="150" />
        <el-table-column label="Trạng Thái Nhận Số" width="160" align="center">
          <template #default="{row}">
            <el-tag :type="row.active ? 'success' : 'danger'" effect="dark" class="!font-bold !border-none !rounded-md">
              {{ row.active ? 'ĐANG BẬT ON' : 'ĐANG TẮT OFF' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Sức tải TẠI LUỒNG NÀY" min-width="250">
          <template #default="{row}">
            <div class="flex justify-between text-xs font-bold mb-1 items-center">
              <span :class="getCapacityColor(row.currentLeads, row.maxCapacity).text">
                Đang ôm: {{ row.currentLeads }} / Giới hạn: {{ row.maxCapacity }}
              </span>
            </div>
            <el-progress :percentage="Math.min((row.currentLeads / row.maxCapacity) * 100, 100) || 0" :show-text="false" :color="getCapacityColor(row.currentLeads, row.maxCapacity).hex" :stroke-width="8" />
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div v-else-if="!store.isRadarLoading && radarPipelineId" class="text-center py-10 text-slate-400">
      Chưa có dữ liệu hoặc không có Sale nào được gán vào luồng này.
    </div>
    <div v-else class="text-center py-10 text-slate-400 italic">
      Vui lòng chọn một luồng ở phía trên để xem báo cáo sức chứa.
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../../../stores/crm-settings.store';

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore();

const radarPipelineId = ref<number | null>(null);

const loadRadarStats = () => {
  if (radarPipelineId.value) store.fetchPipelineStaffStatsAction(radarPipelineId.value);
};

const getCapacityColor = (current: number, max: number) => {
  const ratio = current / (max || 1);
  if (ratio >= 0.9) return { text: 'text-red-600', hex: '#ef4444' };
  if (ratio >= 0.7) return { text: 'text-orange-500', hex: '#f97316' };
  return { text: 'text-emerald-600', hex: '#10b981' };
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>