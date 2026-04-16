<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col md:flex-row md:justify-between md:items-end gap-4">
      <div class="flex items-center gap-4">
        <el-button circle plain @click="$router.push({ name: 'CrmCampaignManager' })">
          <i class="el-icon-back">⬅</i>
        </el-button>
        <div>
          <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-2">
            📊 Báo cáo Chiến dịch
          </h1>
          <p class="text-slate-500 font-medium mt-1">Đo lường hiệu quả phễu chuyển đổi và xử lý sự cố.</p>
        </div>
      </div>
      
      <div class="bg-white p-1 rounded-xl shadow-sm border border-slate-200">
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
          class="!border-none"
        />
      </div>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm flex-1 flex flex-col overflow-hidden">
      <el-tabs v-model="activeTab" class="px-6 pt-4 h-full flex flex-col crm-report-tabs">
        
        <el-tab-pane label="📈 Tổng quan Hiệu quả" name="OVERVIEW">
          <div class="p-4 flex flex-col gap-6 h-full overflow-y-auto" v-loading="store.isLoading">
            
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div class="bg-blue-50/50 border border-blue-100 p-5 rounded-2xl relative">
                <p class="text-xs font-bold text-blue-400 uppercase tracking-wide">Gửi thành công</p>
                <p class="text-3xl font-black text-blue-600 mt-2">{{ store.funnelSummary.delivered }}</p>
                <div class="absolute right-4 top-1/2 -translate-y-1/2 text-4xl opacity-20">📤</div>
              </div>
              
              <div class="bg-emerald-50/50 border border-emerald-100 p-5 rounded-2xl relative">
                <p class="text-xs font-bold text-emerald-500 uppercase tracking-wide">Đã mở (Opens)</p>
                <p class="text-3xl font-black text-emerald-600 mt-2">{{ store.funnelSummary.opens }}</p>
                <p class="text-xs font-bold text-emerald-500 mt-1">
                  Tỷ lệ: {{ calcPercent(store.funnelSummary.opens, store.funnelSummary.delivered) }}%
                </p>
                <div class="absolute right-4 top-1/2 -translate-y-1/2 text-4xl opacity-20">👁️</div>
              </div>

              <div class="bg-amber-50/50 border border-amber-100 p-5 rounded-2xl relative">
                <p class="text-xs font-bold text-amber-500 uppercase tracking-wide">Đã click link</p>
                <p class="text-3xl font-black text-amber-600 mt-2">{{ store.funnelSummary.clicks }}</p>
                <p class="text-xs font-bold text-amber-500 mt-1">
                  CTR: {{ calcPercent(store.funnelSummary.clicks, store.funnelSummary.opens) }}%
                </p>
                <div class="absolute right-4 top-1/2 -translate-y-1/2 text-4xl opacity-20">🖱️</div>
              </div>

              <div class="bg-rose-50/50 border border-rose-100 p-5 rounded-2xl relative">
                <p class="text-xs font-bold text-rose-400 uppercase tracking-wide">Lỗi gửi / Bounced</p>
                <p class="text-3xl font-black text-rose-600 mt-2">{{ store.funnelSummary.failed }}</p>
                <p class="text-xs font-medium text-rose-400 mt-1">Cần xử lý bên tab Cứu hộ</p>
                <div class="absolute right-4 top-1/2 -translate-y-1/2 text-4xl opacity-20">🛑</div>
              </div>
            </div>

            <div class="border border-slate-100 rounded-2xl p-4 flex-1 min-h-[400px]">
              <h3 class="font-bold text-slate-700 mb-4">Biểu đồ Tương tác theo ngày</h3>
              <div ref="chartRef" class="w-full h-[350px]"></div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="📝 Nhật ký Tương tác" name="LOGS">
          <div class="p-4" v-loading="store.isLoading">
            <el-table :data="store.interactions" class="w-full" height="500">
              <el-table-column label="Thời gian" width="180">
                <template #default="scope">
                  <span class="text-sm text-slate-500">{{ formatDateTime(scope.row.interactedAt) }}</span>
                </template>
              </el-table-column>
              
              <el-table-column prop="leadName" label="Khách hàng">
                <template #default="scope">
                  <span class="font-bold text-slate-800">{{ scope.row.leadName }}</span>
                  <span class="text-xs text-slate-400 ml-2">#{{ scope.row.leadId }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Hành động">
                <template #default="scope">
                  <el-tag v-if="scope.row.interactionType.includes('OPEN')" type="success" effect="light" class="!rounded-md font-bold">👁️ Đã mở tin</el-tag>
                  <el-tag v-else-if="scope.row.interactionType.includes('CLICK')" type="warning" effect="dark" class="!rounded-md font-bold">🖱️ Click Link</el-tag>
                  <el-tag v-else-if="scope.row.interactionType.includes('DELIVERED')" type="info" class="!rounded-md">📤 Đã nhận</el-tag>
                  <el-tag v-else type="danger" class="!rounded-md">{{ scope.row.interactionType }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="RESCUE">
          <template #label>
            <span class="text-rose-600 font-bold flex items-center gap-1">🚑 Trung tâm Cứu hộ</span>
          </template>
          
          <div class="p-4 flex flex-col gap-4 h-full" v-loading="store.isLoading">
            <div class="bg-rose-50 border border-rose-200 p-4 rounded-2xl flex justify-between items-center">
              <div>
                <h3 class="text-rose-800 font-black text-lg">Khách hàng đang bị kẹt (FAILED)</h3>
                <p class="text-sm text-rose-600 mt-1">Những người này đang đứng im trong kịch bản do lỗi kỹ thuật. Bấm nút bên phải để ép hệ thống chạy lại bước bị lỗi.</p>
              </div>
              <el-button 
                type="danger" 
                @click="handleRetry" 
                :loading="store.isRetrying" 
                :disabled="store.failedEnrollments.length === 0"
                class="!rounded-xl font-black !h-12 shadow-md shadow-rose-200"
              >
                🔄 Thử chạy lại tất cả ({{ store.failedEnrollments.length }})
              </el-button>
            </div>

            <el-table :data="store.failedEnrollments" class="w-full border border-slate-100 rounded-xl" height="400">
              <el-table-column prop="leadName" label="Khách hàng" width="200">
                <template #default="scope"><span class="font-bold text-slate-800">{{ scope.row.leadName }}</span></template>
              </el-table-column>
              
              <el-table-column label="Lý do lỗi (Error Message)">
                <template #default="scope">
                  <span class="text-rose-600 font-mono text-xs bg-white px-2 py-1 rounded border border-rose-100">
                    {{ scope.row.errorMessage || 'Timeout/Unknown Error' }}
                  </span>
                </template>
              </el-table-column>
              
              <el-table-column label="Thời điểm lỗi" width="160">
                <template #default="scope">
                  <span class="text-sm text-slate-500">{{ formatDateTime(scope.row.failedAt) }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="130" align="right">
                <template #default="scope">
                  <el-popconfirm 
                    title="Bạn có chắc muốn hủy tiến trình của khách này? Khách sẽ không nhận được các bước tiếp theo." 
                    width="250"
                    confirm-button-text="Xóa"
                    cancel-button-text="Hủy"
                    @confirm="handleCancelEnrollment(scope.row.id)"
                  >
                    <template #reference>
                      <el-button type="danger" plain size="small" class="!font-bold !rounded-lg hover:!bg-rose-50">
                        ✖ Rút khách
                      </el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from 'vue';
import { useRoute } from 'vue-router';
import { useCrmCampaignReportStore } from '../stores/crm-campaign-report.store';
import dayjs from 'dayjs';
import * as echarts from 'echarts';

const route = useRoute();
const store = useCrmCampaignReportStore();
const campaignId = Number(route.params.id);

const activeTab = ref('OVERVIEW');
const chartRef = ref<HTMLElement | null>(null);
let lineChart: echarts.ECharts | null = null;

// Mặc định xem 7 ngày gần nhất
const dateRange = ref<[string, string]>([
  dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
]);

onMounted(() => {
  loadData();
});

const loadData = async () => {
  await store.fetchDashboardData(campaignId, dateRange.value[0], dateRange.value[1]);
  if (activeTab.value === 'OVERVIEW') {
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
  const dates = store.chartData.map(d => dayjs(d.date).format('DD/MM'));
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['Gửi thành công', 'Mở (Opens)', 'Click Link'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: dates },
    yAxis: { type: 'value' },
    series: [
      {
        name: 'Gửi thành công',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#3b82f6' }, // blue-500
        data: store.chartData.map(d => d.delivered)
      },
      {
        name: 'Mở (Opens)',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#10b981' }, // emerald-500
        areaStyle: { color: 'rgba(16, 185, 129, 0.1)' },
        data: store.chartData.map(d => d.opens)
      },
      {
        name: 'Click Link',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#f59e0b' }, // amber-500
        data: store.chartData.map(d => d.clicks)
      }
    ]
  };

  lineChart.setOption(option);
};

// Render lại chart nếu chuyển tab về OVERVIEW
watch(activeTab, async (newVal) => {
  if (newVal === 'OVERVIEW') {
    await nextTick();
    renderChart();
  }
});

// Resive Window
window.addEventListener('resize', () => {
  if (lineChart) lineChart.resize();
});

// --- UTILS ---
const calcPercent = (part: number, total: number) => {
  if (!total || total === 0) return 0;
  return Math.round((part / total) * 100);
};

const formatDateTime = (dateString?: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};

// 🌟 HÀM RÚT KHÁCH (THÊM MỚI)
const handleCancelEnrollment = async (enrollmentId: number) => {
  await store.cancelEnrollmentAction(campaignId, enrollmentId);
};
</script>

<style>
/* Style riêng để tab chiếm full height */
.crm-report-tabs > .el-tabs__content {
  flex: 1;
  overflow: hidden;
  padding: 0;
}
.crm-report-tabs .el-tab-pane {
  height: 100%;
}
</style>