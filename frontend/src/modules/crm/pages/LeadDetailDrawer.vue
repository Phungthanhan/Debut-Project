<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Promotion, Check, Close, DataAnalysis, Phone, DocumentAdd } from "@element-plus/icons-vue";
import { useCrmStore } from "@/modules/crm/stores/crm-adaptive.store";
import AdaptiveEmailDialog from "./AdaptiveEmailDialog.vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import type { KanbanCard } from "@/modules/crm/services/crm-kanban.service";

import { Radar } from "vue-chartjs";
import {
  Chart as ChartJS,
  RadialLinearScale,
  PointElement,
  LineElement,
  Filler,
  Tooltip,
  Legend,
} from "chart.js";
ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip, Legend);

const props = defineProps<{
  visible: boolean;
  lead?: KanbanCard | null;
}>();
const emit = defineEmits(["update:visible"]);

const crmStore = useCrmStore();
const authStore = useAuthStore();

const showEmailDialog = ref(false);

const loading = computed(() => crmStore.loading);
const discData = computed(() => crmStore.discData);
const activities = computed(() => crmStore.activities);

watch(
  () => props.visible,
  async (val) => {
    if (val && props.lead?.id) {
      await Promise.all([
        crmStore.fetchDiscSuggestion(props.lead.id),
        crmStore.fetchActivities(props.lead.id),
      ]);
    }
  },
);

const reloadActivities = async () => {
  if (props.lead?.id) {
    await crmStore.fetchActivities(props.lead.id);
  }
};

const chartData = computed(() => {
  const scores = discData.value?.radarScores || { D: 0, I: 0, S: 0, C: 0 };
  return {
    labels: ["D - Thống trị", "I - Ảnh hưởng", "S - Kiên định", "C - Tuân thủ"],
    datasets: [
      {
        label: "Điểm tính cách",
        backgroundColor: "rgba(99, 102, 241, 0.2)",
        borderColor: "rgba(99, 102, 241, 1)",
        pointBackgroundColor: "rgba(99, 102, 241, 1)",
        data: [scores.D, scores.I, scores.S, scores.C],
      },
    ],
  };
});
const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  scales: { r: { min: 0, max: 100 } },
};
</script>

<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="lead ? `Hồ sơ: ${lead.studentName}` : 'Chi tiết Khách hàng'"
    size="900px"
    class="custom-drawer"
  >
    <div v-if="lead" class="flex items-center gap-4 border-b border-slate-100 pb-5 mb-5 px-2">
      <el-avatar :size="60" class="!bg-gradient-to-br !from-indigo-500 !to-purple-600 text-white text-2xl font-black shadow-md shadow-indigo-200">
        {{ lead.studentName.charAt(0) }}
      </el-avatar>
      <div class="flex-1">
        <h2 class="text-2xl font-black text-slate-800 tracking-tight">{{ lead.studentName }}</h2>
        <div class="mt-1.5 flex items-center gap-3">
          <span class="text-slate-500 text-sm font-medium bg-slate-100 px-2 py-0.5 rounded-md">Mã Lead: #{{ lead.id }}</span>
          <el-tag
            size="small"
            effect="dark"
            class="!rounded-md !font-bold !border-none"
            :type="lead.leadType === 'HOT' ? 'danger' : lead.leadType === 'WARM' ? 'warning' : 'info'"
          >
            🔥 {{ lead.totalScore }} điểm
          </el-tag>
        </div>
      </div>
    </div>

    <div v-loading="loading" class="grid grid-cols-2 gap-8 h-[calc(100%-100px)] p-2">
      
      <div class="border-r border-slate-100 pr-8 flex flex-col h-full">
        
        <div class="mb-6 bg-slate-50 p-4 rounded-2xl border border-slate-100">
          <h3 class="font-bold text-sm text-slate-500 uppercase tracking-wider">Thao tác chăm sóc</h3>
          <div class="flex flex-wrap gap-3 mt-3">
            
            <el-button
              type="primary"
              @click="showEmailDialog = true"
              class="!rounded-xl !border-none !h-10 !bg-gradient-to-r !from-indigo-600 !to-purple-600 hover:!from-indigo-500 hover:!to-purple-500 shadow-lg shadow-indigo-200 transition-all hover:-translate-y-0.5"
            >
              <span class="mr-2 text-lg">📧</span> <span class="font-bold">Gửi Email AI</span>
            </el-button>
            
            <el-button class="!rounded-xl !h-10 font-bold text-slate-600 hover:text-indigo-600">
              <el-icon class="mr-1"><Phone /></el-icon> Gọi điện
            </el-button>

          </div>
        </div>

        <h3 class="font-bold text-lg text-slate-800 mb-4 flex items-center gap-2">
          <span>🕒</span> Lịch sử tương tác
        </h3>

        <div class="flex-1 overflow-y-auto pr-4 custom-scrollbar">
          <el-timeline v-if="activities.length > 0">
            <el-timeline-item
              v-for="act in activities"
              :key="act.id"
              :timestamp="new Date(act.createdAt).toLocaleString('vi-VN', {hour: '2-digit', minute:'2-digit', day:'2-digit', month:'2-digit', year:'numeric'})"
              :type="act.activityType === 'SYSTEM_EMAIL' ? 'success' : 'primary'"
              size="large"
            >
              <div class="text-slate-700 font-medium leading-relaxed">{{ act.content }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="Chưa có tương tác nào" :image-size="80" />
        </div>
      </div>

      <div class="flex flex-col gap-6 h-full overflow-y-auto pr-2 custom-scrollbar">
        <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex flex-col items-center shrink-0">
          <div class="flex items-center justify-between w-full mb-4">
            <h3 class="font-bold text-sm text-slate-500 uppercase tracking-wider flex items-center gap-2">
              <el-icon><DataAnalysis /></el-icon> Biểu đồ Tính cách
            </h3>
            <el-tag type="primary" effect="dark" class="!rounded-lg !px-4 !h-8 text-sm font-black tracking-widest bg-indigo-600 border-none">
              NHÓM {{ discData?.discType || "?" }}
            </el-tag>
          </div>
          <div class="w-full h-[250px]">
            <Radar v-if="discData" :data="chartData" :options="chartOptions" />
            <el-empty v-else description="Chưa có dữ liệu đồ thị" :image-size="60" />
          </div>
        </div>

        <div v-if="discData?.suggestion" class="bg-white border border-slate-100 rounded-2xl shadow-sm overflow-hidden shrink-0">
          <div class="bg-gradient-to-r from-indigo-50 to-purple-50 p-4 border-b border-indigo-100 flex items-center gap-2 text-indigo-900">
            <span class="text-lg">💡</span>
            <span class="font-bold text-sm uppercase tracking-wider">Kịch bản Tư vấn Tối ưu</span>
          </div>
          <div class="p-5 text-sm">
            <div class="mb-5">
              <span class="font-bold text-slate-400 uppercase text-xs tracking-wider">Văn phong (Tone):</span>
              <p class="font-semibold text-indigo-700 mt-1.5 text-[15px] leading-relaxed">
                {{ discData.suggestion.tone }}
              </p>
            </div>
            <div class="grid grid-cols-2 gap-5">
              <div class="bg-emerald-50/50 p-4 rounded-xl border border-emerald-100">
                <span class="font-bold text-emerald-700 block mb-3 text-xs uppercase tracking-wider">✅ Nên làm</span>
                <ul class="space-y-2.5">
                  <li v-for="item in discData.suggestion.dos" :key="item" class="flex gap-2.5 text-emerald-900 leading-relaxed font-medium">
                    <el-icon class="mt-0.5 shrink-0 text-emerald-500"><Check /></el-icon> {{ item }}
                  </li>
                </ul>
              </div>
              <div class="bg-rose-50/50 p-4 rounded-xl border border-rose-100">
                <span class="font-bold text-rose-700 block mb-3 text-xs uppercase tracking-wider">❌ Tránh làm</span>
                <ul class="space-y-2.5">
                  <li v-for="item in discData.suggestion.donts" :key="item" class="flex gap-2.5 text-rose-900 leading-relaxed font-medium">
                    <el-icon class="mt-0.5 shrink-0 text-rose-500"><Close /></el-icon> {{ item }}
                  </li>
                </ul>
             </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <AdaptiveEmailDialog
      v-if="lead?.id"
      v-model="showEmailDialog"
      :lead-id="lead.id"
      @sent="reloadActivities"
    />
  </el-drawer>
</template>

<style scoped>
:deep(.custom-drawer .el-drawer__header) {
  display: none; /* Ẩn header mặc định đi cho đẹp */
}
:deep(.custom-drawer .el-drawer__body) {
  padding: 24px 32px;
  background-color: #ffffff;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>