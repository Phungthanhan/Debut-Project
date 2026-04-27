<template>
  <div
    class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50"
  >
    <div
      class="flex flex-col md:flex-row md:justify-between md:items-end gap-4"
    >
      <div class="flex items-center gap-4">
        <el-button
          circle
          plain
          @click="$router.push({ name: 'CrmCampaignManager' })"
          class="!shadow-sm hover:!bg-slate-100"
        >
          <el-icon><Back /></el-icon>
        </el-button>
        <div>
          <h1
            class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3"
          >
            <span
              class="p-2 bg-indigo-100 text-indigo-600 rounded-xl shadow-sm flex items-center justify-center"
            >
              <el-icon :size="24"><DataAnalysis /></el-icon>
            </span>
            Báo cáo Chiến dịch
          </h1>
          <p class="text-slate-500 font-medium mt-1">
            Đo lường hiệu quả phễu chuyển đổi và xử lý sự cố kịch bản.
          </p>
        </div>
      </div>

      <div class="bg-white p-1.5 rounded-2xl shadow-sm border border-slate-200">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="Đến"
          start-placeholder="Ngày bắt đầu"
          end-placeholder="Ngày kết thúc"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          :clearable="false"
          @change="loadData"
          class="!border-none !shadow-none custom-date-picker"
        />
      </div>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-100 shadow-sm flex-1 flex flex-col overflow-hidden"
    >
      <el-tabs
        v-model="activeTab"
        class="px-6 pt-4 h-full flex flex-col crm-report-tabs"
      >
        <el-tab-pane name="OVERVIEW">
          <template #label>
            <span class="font-bold flex items-center gap-2"
              ><el-icon><PieChart /></el-icon> Tổng quan Hiệu quả</span
            >
          </template>

          <div
            class="p-4 flex flex-col gap-6 h-full overflow-y-auto custom-scrollbar"
            v-loading="store.isLoading"
          >
            <div class="grid grid-cols-1 md:grid-cols-4 gap-5">
              <div
                class="bg-blue-50/50 border border-blue-100 p-5 rounded-2xl relative shadow-sm hover:shadow-md transition-shadow"
              >
                <p
                  class="text-[11px] font-black text-blue-500 uppercase tracking-wide"
                >
                  Gửi thành công
                </p>
                <p class="text-3xl font-black text-blue-700 mt-2">
                  {{ store.funnelSummary.delivered }}
                </p>
                <div
                  class="absolute right-4 top-1/2 -translate-y-1/2 text-blue-500 opacity-20"
                >
                  <el-icon :size="48"><Position /></el-icon>
                </div>
              </div>

              <div
                class="bg-emerald-50/50 border border-emerald-100 p-5 rounded-2xl relative shadow-sm hover:shadow-md transition-shadow"
              >
                <p
                  class="text-[11px] font-black text-emerald-500 uppercase tracking-wide"
                >
                  Đã mở (Opens)
                </p>
                <p class="text-3xl font-black text-emerald-700 mt-2">
                  {{ store.funnelSummary.opens }}
                </p>
                <p
                  class="text-[11px] font-bold text-emerald-600 mt-1 bg-emerald-100/50 inline-block px-2 py-0.5 rounded"
                >
                  Tỷ lệ:
                  {{
                    calcPercent(
                      store.funnelSummary.opens,
                      store.funnelSummary.delivered,
                    )
                  }}%
                </p>
                <div
                  class="absolute right-4 top-1/2 -translate-y-1/2 text-emerald-500 opacity-20"
                >
                  <el-icon :size="48"><View /></el-icon>
                </div>
              </div>

              <div
                class="bg-amber-50/50 border border-amber-100 p-5 rounded-2xl relative shadow-sm hover:shadow-md transition-shadow"
              >
                <p
                  class="text-[11px] font-black text-amber-500 uppercase tracking-wide"
                >
                  Đã click link
                </p>
                <p class="text-3xl font-black text-amber-700 mt-2">
                  {{ store.funnelSummary.clicks }}
                </p>
                <p
                  class="text-[11px] font-bold text-amber-600 mt-1 bg-amber-100/50 inline-block px-2 py-0.5 rounded"
                >
                  CTR:
                  {{
                    calcPercent(
                      store.funnelSummary.clicks,
                      store.funnelSummary.opens,
                    )
                  }}%
                </p>
                <div
                  class="absolute right-4 top-1/2 -translate-y-1/2 text-amber-500 opacity-20"
                >
                  <el-icon :size="48"><Mouse /></el-icon>
                </div>
              </div>

              <div
                class="bg-rose-50/50 border border-rose-100 p-5 rounded-2xl relative shadow-sm hover:shadow-md transition-shadow"
              >
                <p
                  class="text-[11px] font-black text-rose-500 uppercase tracking-wide"
                >
                  Lỗi gửi / Bounced
                </p>
                <p class="text-3xl font-black text-rose-700 mt-2">
                  {{ store.funnelSummary.failed }}
                </p>
                <p class="text-[11px] font-medium text-rose-500 mt-1">
                  Cần xử lý bên tab Cứu hộ
                </p>
                <div
                  class="absolute right-4 top-1/2 -translate-y-1/2 text-rose-500 opacity-20"
                >
                  <el-icon :size="48"><Warning /></el-icon>
                </div>
              </div>
            </div>

            <div
              class="border border-slate-100 shadow-sm rounded-2xl p-5 flex-1 min-h-[400px]"
            >
              <h3
                class="font-black text-slate-800 mb-4 flex items-center gap-2"
              >
                <el-icon class="text-indigo-500"><TrendCharts /></el-icon> Biểu
                đồ Tương tác theo ngày
              </h3>
              <div ref="chartRef" class="w-full h-[350px]"></div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane name="LOGS">
          <template #label>
            <span class="font-bold flex items-center gap-2"
              ><el-icon><Document /></el-icon> Nhật ký Tương tác</span
            >
          </template>

          <div class="p-4" v-loading="store.isLoading">
            <el-table
              :data="store.interactions"
              class="w-full border-t border-slate-100"
              height="500"
            >
              <el-table-column label="Thời gian" width="180">
                <template #default="scope">
                  <span class="text-sm font-medium text-slate-500">{{
                    formatDateTime(scope.row.interactedAt)
                  }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="leadName" label="Khách hàng">
                <template #default="scope">
                  <span class="font-bold text-slate-800">{{
                    scope.row.leadName
                  }}</span>
                  <span
                    class="text-[10px] font-mono text-slate-400 bg-slate-50 px-1.5 py-0.5 rounded ml-2"
                    >#{{ scope.row.leadId }}</span
                  >
                </template>
              </el-table-column>

              <el-table-column label="Hành động">
                <template #default="scope">
                  <span
                    v-if="scope.row.interactionType.includes('OPEN')"
                    class="inline-flex items-center gap-1.5 px-2 py-1 rounded text-xs font-bold bg-emerald-50 text-emerald-600 border border-emerald-100"
                  >
                    <el-icon><View /></el-icon> Đã mở tin
                  </span>
                  <span
                    v-else-if="scope.row.interactionType.includes('CLICK')"
                    class="inline-flex items-center gap-1.5 px-2 py-1 rounded text-xs font-bold bg-amber-50 text-amber-600 border border-amber-100"
                  >
                    <el-icon><Mouse /></el-icon> Click Link
                  </span>
                  <span
                    v-else-if="scope.row.interactionType.includes('DELIVERED')"
                    class="inline-flex items-center gap-1.5 px-2 py-1 rounded text-xs font-bold bg-blue-50 text-blue-600 border border-blue-100"
                  >
                    <el-icon><Position /></el-icon> Đã nhận
                  </span>
                  <span
                    v-else
                    class="inline-flex items-center gap-1.5 px-2 py-1 rounded text-xs font-bold bg-rose-50 text-rose-600 border border-rose-100"
                  >
                    <el-icon><Warning /></el-icon>
                    {{ scope.row.interactionType }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="RESCUE">
          <template #label>
            <span class="text-rose-500 font-bold flex items-center gap-2"
              ><el-icon><FirstAidKit /></el-icon> Trung tâm Cứu hộ</span
            >
          </template>

          <div
            class="p-4 flex flex-col gap-4 h-full"
            v-loading="store.isLoading"
          >
            <div
              class="bg-rose-50 border border-rose-200 p-5 rounded-2xl flex flex-col md:flex-row md:justify-between md:items-center gap-4"
            >
              <div>
                <h3
                  class="text-rose-800 font-black text-lg flex items-center gap-2"
                >
                  <el-icon><WarningFilled /></el-icon> Khách hàng đang bị kẹt
                  (FAILED)
                </h3>
                <p class="text-sm text-rose-600 mt-1">
                  Những khách hàng này đang đứng im trong kịch bản do lỗi kỹ
                  thuật (Sai template, sai email...). Bấm nút bên phải để ép hệ
                  thống chạy lại bước bị lỗi.
                </p>
              </div>
              <el-button
                type="danger"
                @click="handleRetry"
                :loading="store.isRetrying"
                :disabled="store.failedEnrollments.length === 0"
                class="!rounded-xl font-black !h-11 shadow-md shadow-rose-200 flex items-center gap-2 shrink-0"
              >
                <el-icon><Refresh /></el-icon> Thử chạy lại tất cả ({{
                  store.failedEnrollments.length
                }})
              </el-button>
            </div>

            <el-table
              :data="store.failedEnrollments"
              class="w-full border border-slate-100 rounded-xl"
              height="400"
            >
              <el-table-column prop="leadName" label="Khách hàng" width="220">
                <template #default="scope"
                  ><span class="font-bold text-slate-800">{{
                    scope.row.leadName
                  }}</span></template
                >
              </el-table-column>

              <el-table-column label="Lý do lỗi (Error Message)">
                <template #default="scope">
                  <span
                    class="text-rose-600 font-mono text-xs bg-white px-3 py-1.5 rounded-lg border border-rose-100 block w-fit truncate max-w-md"
                  >
                    {{ scope.row.errorMessage || "Timeout / Unknown Error" }}
                  </span>
                </template>
              </el-table-column>

              <el-table-column label="Thời điểm lỗi" width="180">
                <template #default="scope">
                  <span class="text-sm text-slate-500 font-medium">{{
                    formatDateTime(scope.row.failedAt)
                  }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="140" align="right">
                <template #default="scope">
                  <el-popconfirm
                    title="Bạn có chắc muốn hủy tiến trình của khách này? Khách sẽ không nhận được các bước tiếp theo."
                    width="280"
                    confirm-button-text="Rút ngay"
                    cancel-button-text="Hủy"
                    @confirm="handleCancelEnrollment(scope.row.id)"
                  >
                    <template #reference>
                      <el-button
                        type="danger"
                        plain
                        size="small"
                        class="!font-bold !rounded-lg hover:!bg-rose-50 flex items-center gap-1"
                      >
                        <el-icon><Close /></el-icon> Rút khách
                      </el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>

              <template #empty>
                <el-empty
                  description="Tuyệt vời! Không có khách hàng nào bị lỗi."
                  :image-size="80"
                />
              </template>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from "vue";
import { useRoute } from "vue-router";
import { useCrmCampaignReportStore } from "../stores/crm-campaign-report.store";
import dayjs from "dayjs";
import * as echarts from "echarts";

// --- IMPORT ICONS ---
import {
  Back,
  DataAnalysis,
  PieChart,
  Document,
  FirstAidKit,
  Position,
  View,
  Mouse,
  Warning,
  WarningFilled,
  Refresh,
  Close,
  TrendCharts,
} from "@element-plus/icons-vue";

const route = useRoute();
const store = useCrmCampaignReportStore();
const campaignId = Number(route.params.id);

const activeTab = ref("OVERVIEW");
const chartRef = ref<HTMLElement | null>(null);
let lineChart: echarts.ECharts | null = null;

// Mặc định xem 7 ngày gần nhất
const dateRange = ref<[string, string]>([
  dayjs().subtract(7, "day").format("YYYY-MM-DD"),
  dayjs().format("YYYY-MM-DD"),
]);

onMounted(() => {
  loadData();
});

const loadData = async () => {
  await store.fetchDashboardData(
    campaignId,
    dateRange.value[0],
    dateRange.value[1],
  );
  if (activeTab.value === "OVERVIEW") {
    renderChart();
  }
};

const handleRetry = () => {
  store.retryFailedAction(campaignId);
};

// --- ECHARTS LOGIC ---
const renderChart = () => {
  if (!chartRef.value) return;

  if (!lineChart) {
    lineChart = echarts.init(chartRef.value);
  }

  // Lấy danh sách ngày làm trục X
  const dates = store.chartData.map((d) => dayjs(d.date).format("DD/MM"));

  const option = {
    tooltip: { trigger: "axis" },
    legend: {
      data: ["Gửi thành công", "Mở (Opens)", "Click Link"],
      bottom: 0,
      icon: "circle",
    },
    grid: {
      left: "2%",
      right: "4%",
      bottom: "15%",
      top: "5%",
      containLabel: true,
    },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: "#e2e8f0" } },
      axisLabel: { color: "#64748b", fontWeight: "bold" },
    },
    yAxis: {
      type: "value",
      splitLine: { lineStyle: { color: "#f1f5f9", type: "dashed" } },
      axisLabel: { color: "#64748b" },
    },
    series: [
      {
        name: "Gửi thành công",
        type: "line",
        smooth: true,
        itemStyle: { color: "#3b82f6" }, // blue-500
        lineStyle: { width: 3 },
        data: store.chartData.map((d) => d.delivered),
      },
      {
        name: "Mở (Opens)",
        type: "line",
        smooth: true,
        itemStyle: { color: "#10b981" }, // emerald-500
        lineStyle: { width: 3 },
        areaStyle: { color: "rgba(16, 185, 129, 0.1)" },
        data: store.chartData.map((d) => d.opens),
      },
      {
        name: "Click Link",
        type: "line",
        smooth: true,
        itemStyle: { color: "#f59e0b" }, // amber-500
        lineStyle: { width: 3 },
        data: store.chartData.map((d) => d.clicks),
      },
    ],
  };

  lineChart.setOption(option);
};

// Render lại chart nếu chuyển tab về OVERVIEW
watch(activeTab, async (newVal) => {
  if (newVal === "OVERVIEW") {
    await nextTick();
    renderChart();
  }
});

// Resize Window
window.addEventListener("resize", () => {
  if (lineChart) lineChart.resize();
});

// --- UTILS ---
const calcPercent = (part: number, total: number) => {
  if (!total || total === 0) return 0;
  return Math.round((part / total) * 100);
};

const formatDateTime = (dateString?: string) => {
  if (!dateString) return "";
  return dayjs(dateString).format("DD/MM/YYYY HH:mm");
};

const handleCancelEnrollment = async (enrollmentId: number) => {
  await store.cancelEnrollmentAction(campaignId, enrollmentId);
};
</script>

<style scoped>
/* Style riêng để tab chiếm full height */
:deep(.crm-report-tabs > .el-tabs__content) {
  flex: 1;
  overflow: hidden;
  padding: 0;
}
:deep(.crm-report-tabs .el-tab-pane) {
  height: 100%;
}
:deep(.el-tabs__item) {
  font-size: 14px;
}

/* Fix Date Picker Focus/Hover color */
:deep(.custom-date-picker.is-active) {
  box-shadow: 0 0 0 1px #818cf8 inset !important;
}

/* Custom Scrollbar for inner tab content */
.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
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
