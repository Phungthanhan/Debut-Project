<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="`Báo cáo chi tiết: ${staffName}`"
    size="800px"
  >
    <div v-loading="loadingDetail" class="h-full flex flex-col -mt-4">
      
      <div class="mb-6 flex items-center justify-between bg-blue-50/50 p-4 rounded-xl border border-blue-100">
        <div class="flex items-center gap-3">
          <el-avatar class="bg-blue-600 text-white font-bold">{{ staffName.charAt(0) }}</el-avatar>
          <div>
            <h3 class="font-bold text-gray-900 text-[15px]">{{ staffName }}</h3>
            <p class="text-sm text-gray-500">ID: #{{ staffId }} | Ngày: {{ formatDate(date) }}</p>
          </div>
        </div>
        <div class="text-right">
          <div class="text-xs text-gray-500 uppercase font-bold tracking-wide">Tổng Tương tác</div>
          <div class="text-2xl font-black text-blue-600">{{ staffDetail?.overview.totalActivities || 0 }}</div>
        </div>
      </div>

      <div class="flex-1 grid grid-cols-2 gap-6 overflow-hidden">
        
        <div class="flex flex-col h-full border-r border-gray-100 pr-4">
          <h4 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
            <el-icon><Timer /></el-icon> Lịch trình hoạt động
          </h4>
          <div class="flex-1 overflow-y-auto custom-scrollbar pr-2">
            <el-timeline v-if="staffDetail?.timeline?.length">
              <el-timeline-item
                v-for="log in staffDetail.timeline"
                :key="log.id"
                :timestamp="formatTime(log.createdAt)"
                :type="getLogType(log.activityType)"
                size="large"
              >
                <div class="bg-gray-50 p-3 rounded-lg border border-gray-100">
                  <p class="text-sm text-gray-700 leading-relaxed">{{ log.content }}</p>
                  <span v-if="log.outcome" class="inline-block mt-2 text-[11px] font-bold px-2 py-0.5 rounded bg-white border text-gray-500">
                    KẾT QUẢ: {{ log.outcome }}
                  </span>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="Chưa có hoạt động nào trong ngày" :image-size="60" />
          </div>
        </div>

        <div class="flex flex-col h-full pl-2">
          <h4 class="font-bold text-green-600 mb-4 flex items-center gap-2">
            <el-icon><Trophy /></el-icon> Đơn thành công ({{ staffDetail?.wonLeads?.length || 0 }})
          </h4>
          <div class="flex-1 overflow-y-auto custom-scrollbar">
            <div v-if="staffDetail?.wonLeads?.length" class="space-y-3">
              <div v-for="lead in staffDetail.wonLeads" :key="lead.leadId" class="bg-green-50/50 p-4 rounded-xl border border-green-100">
                <div class="flex justify-between items-start mb-2">
                  <span class="font-bold text-gray-900">Lead #{{ lead.leadId }}</span>
                  <span class="text-xs font-bold px-2 py-1 rounded bg-green-100 text-green-700">{{ lead.totalScore }} Điểm</span>
                </div>
                <p class="text-[13px] text-gray-600">Phân loại: <strong class="text-orange-500">{{ lead.leadType }}</strong></p>
                <p class="text-[12px] text-gray-400 mt-2">Chốt lúc: {{ formatTime(lead.closedAt) }}</p>
              </div>
            </div>
            <el-empty v-else description="Chưa chốt được khách nào hôm nay" :image-size="60" />
          </div>
        </div>

      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { watch } from 'vue';
import { storeToRefs } from 'pinia';
import { Trophy } from '@element-plus/icons-vue';
import { useCrmReportStore } from '../../stores/crm-report.store';
import { Timer } from 'lucide-vue-next';

const props = defineProps<{ visible: boolean; staffId: number | null; staffName: string; date: string }>();
defineEmits(['update:visible']);

const store = useCrmReportStore();
const { staffDetail, loadingDetail } = storeToRefs(store);

// Theo dõi khi Drawer mở ra thì mới gọi API
watch(() => props.visible, (newVal) => {
  if (newVal && props.staffId && props.date) {
    store.fetchStaffDetail(props.staffId, props.date);
  }
});

const formatDate = (dateStr: string) => {
  const [y, m, d] = dateStr.split('-');
  return `${d}/${m}/${y}`;
};

const formatTime = (isoString: string) => {
  if (!isoString) return '';
  return new Date(isoString).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

const getLogType = (type: string) => {
  if (type === 'CALL_LOG') return 'warning';
  if (type === 'STAGE_CHANGE') return 'success';
  return 'primary';
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
</style>