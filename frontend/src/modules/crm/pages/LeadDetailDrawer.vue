<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Promotion, Check, Close, DataAnalysis } from "@element-plus/icons-vue";
import { useCrmStore } from "@/modules/crm/stores/crm-adaptive.store";
import AdaptiveEmailDialog from "./AdaptiveEmailDialog.vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
// Nhúng model KanbanCard để nhận dữ liệu từ bảng Kanban truyền sang
import type { KanbanCard } from "@/modules/crm/models/crm-kanban.model";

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
ChartJS.register(
  RadialLinearScale,
  PointElement,
  LineElement,
  Filler,
  Tooltip,
  Legend,
);

// 🛠️ THAY ĐỔI: Nhận nguyên object 'lead' từ Kanban thay vì chỉ nhận 'leadId'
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

// 🛠️ THAY ĐỔI: Lắng nghe sự thay đổi của props.lead?.id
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
        backgroundColor: "rgba(59, 130, 246, 0.2)",
        borderColor: "rgba(59, 130, 246, 1)",
        pointBackgroundColor: "rgba(59, 130, 246, 1)",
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
  >
    <div v-if="lead" class="flex items-center gap-4 border-b pb-4 mb-4 px-2">
      <el-avatar :size="56" class="bg-primary text-white text-xl font-bold">
        {{ lead.studentName.charAt(0) }}
      </el-avatar>
      <div>
        <h2 class="text-xl font-bold text-gray-800">{{ lead.studentName }}</h2>
        <div class="mt-1 flex items-center gap-3">
          <p class="text-gray-500 text-sm">Mã Lead: #{{ lead.id }}</p>
          <el-tag
            size="small"
            :type="
              lead.leadType === 'HOT'
                ? 'danger'
                : lead.leadType === 'WARM'
                  ? 'warning'
                  : 'info'
            "
          >
            {{ lead.totalScore }} điểm
          </el-tag>
        </div>
      </div>
    </div>

    <div
      v-loading="loading"
      class="grid grid-cols-2 gap-6 h-[calc(100%-80px)] p-2"
    >
      <div class="border-r pr-6 flex flex-col h-full">
        <h3 class="font-bold text-lg mb-4">Lịch sử tương tác</h3>

        <div class="flex gap-2 mb-6">
          <el-button
            v-if="authStore.hasPermission('CRM_LEAD_UPDATE')"
            type="primary"
            :icon="Promotion"
            @click="showEmailDialog = true"
          >
            Gửi Email AI
          </el-button>
          <el-button
            v-if="authStore.hasPermission('CRM_LEAD_UPDATE')"
            type="success"
            plain
          >
            Ghi log
          </el-button>
        </div>

        <div class="flex-1 overflow-y-auto pr-2 custom-scrollbar">
          <el-timeline v-if="activities.length > 0">
            <el-timeline-item
              v-for="act in activities"
              :key="act.id"
              :timestamp="new Date(act.createdAt).toLocaleString('vi-VN')"
              :type="
                act.activityType === 'SYSTEM_EMAIL' ? 'success' : 'primary'
              "
            >
              {{ act.content }}
            </el-timeline-item>
          </el-timeline>
          <el-empty
            v-else
            description="Chưa có tương tác nào"
            :image-size="60"
          />
        </div>
      </div>

      <div
        class="flex flex-col gap-6 h-full overflow-y-auto pr-2 custom-scrollbar"
      >
        <div
          class="bg-slate-50 p-4 rounded-xl border flex flex-col items-center shrink-0"
        >
          <div class="flex items-center justify-between w-full mb-2">
            <h3 class="font-bold text-sm uppercase flex items-center gap-2">
              <el-icon><DataAnalysis /></el-icon> Biểu đồ Tính cách
            </h3>
            <el-tag
              type="primary"
              effect="dark"
              size="large"
              class="font-bold tracking-widest text-lg"
            >
              NHÓM {{ discData?.discType || "?" }}
            </el-tag>
          </div>
          <div class="w-full h-[250px]">
            <Radar v-if="discData" :data="chartData" :options="chartOptions" />
            <el-empty
              v-else
              description="Chưa có dữ liệu đồ thị"
              :image-size="60"
            />
          </div>
        </div>

        <div
          v-if="discData?.suggestion"
          class="bg-white border rounded-xl shadow-sm overflow-hidden shrink-0"
        >
          <div
            class="bg-indigo-50 p-3 border-b flex items-center gap-2 text-indigo-800"
          >
            <span class="font-bold text-sm uppercase"
              >💡 Kịch bản Tư vấn Tối ưu</span
            >
          </div>
          <div class="p-4 space-y-4 text-sm">
            <div>
              <span class="font-bold text-slate-500 uppercase text-xs"
                >Văn phong (Tone):</span
              >
              <p class="font-bold text-indigo-600 mt-1">
                {{ discData.suggestion.tone }}
              </p>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div
                class="bg-emerald-50/50 p-3 rounded border border-emerald-100"
              >
                <span
                  class="font-bold text-emerald-700 block mb-2 text-xs uppercase"
                  >✅ Nên làm</span
                >
                <ul class="space-y-1">
                  <li
                    v-for="item in discData.suggestion.dos"
                    :key="item"
                    class="flex gap-2 text-emerald-900 leading-tight"
                  >
                    <el-icon class="mt-0.5 shrink-0"><Check /></el-icon>
                    {{ item }}
                  </li>
                </ul>
              </div>
              <div class="bg-rose-50/50 p-3 rounded border border-rose-100">
                <span
                  class="font-bold text-rose-700 block mb-2 text-xs uppercase"
                  >❌ Tránh làm</span
                >
                <ul class="space-y-1">
                  <li
                    v-for="item in discData.suggestion.donts"
                    :key="item"
                    class="flex gap-2 text-rose-900 leading-tight"
                  >
                    <el-icon class="mt-0.5 shrink-0"><Close /></el-icon>
                    {{ item }}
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
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>
