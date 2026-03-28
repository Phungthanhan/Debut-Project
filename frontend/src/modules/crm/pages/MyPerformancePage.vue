<template>
  <div class="min-h-screen bg-gray-50 p-4 md:p-6">
    
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Hiệu suất của tôi 🚀</h1>
        <p class="text-gray-500 text-sm mt-1">Theo dõi hoạt động và tỷ lệ chốt đơn theo ngày.</p>
      </div>
      
      <div class="flex items-center gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-100">
        <span class="text-sm font-bold text-gray-600 pl-2">Chọn ngày:</span>
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="Hôm nay"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          :clearable="false"
          @change="loadReport"
          class="!w-40"
        />
      </div>
    </div>

    <div v-loading="reportStore.loading">
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6" v-if="overview">
        
        <div class="lg:col-span-2 grid grid-cols-2 gap-4">
          <el-card shadow="hover" class="rounded-xl border-0 bg-blue-50">
            <p class="text-blue-600 text-sm font-bold mb-2">Khách mới nhận</p>
            <h3 class="text-3xl font-black text-blue-800">{{ overview.new_leads_assigned }}</h3>
          </el-card>

          <el-card shadow="hover" class="rounded-xl border-0 bg-green-50">
            <p class="text-green-600 text-sm font-bold mb-2">Chốt thành công (WON)</p>
            <h3 class="text-3xl font-black text-green-800">{{ overview.leads_won }}</h3>
          </el-card>

          <el-card shadow="hover" class="rounded-xl border-0 bg-gray-100">
            <p class="text-gray-600 text-sm font-bold mb-2">Thất bại (LOST)</p>
            <h3 class="text-3xl font-black text-gray-800">{{ overview.leads_lost }}</h3>
          </el-card>

          <el-card shadow="hover" class="rounded-xl border-0" :class="overview.sla_violated > 0 ? 'bg-red-50' : 'bg-gray-100'">
            <p class="text-sm font-bold mb-2" :class="overview.sla_violated > 0 ? 'text-red-600' : 'text-gray-600'">Khách trễ hẹn (SLA)</p>
            <h3 class="text-3xl font-black" :class="overview.sla_violated > 0 ? 'text-red-800' : 'text-gray-800'">
              {{ overview.sla_violated }}
            </h3>
          </el-card>
        </div>

        <el-card shadow="never" class="rounded-xl border border-gray-200 lg:col-span-1 flex flex-col justify-center items-center">
          <h3 class="font-bold text-gray-700 w-full text-center mb-4">Tỷ lệ Chuyển đổi Hôm nay</h3>
          
          <div class="relative w-40 h-40 rounded-full flex items-center justify-center shadow-inner"
               :style="{ background: pieChartGradient }">
            <div class="w-24 h-24 bg-white rounded-full flex flex-col items-center justify-center shadow-md">
              <span class="text-2xl font-black text-gray-800">{{ winRate }}%</span>
              <span class="text-xs text-gray-500">Win Rate</span>
            </div>
          </div>
          
          <div class="flex gap-4 mt-6 text-sm">
            <div class="flex items-center gap-1"><span class="w-3 h-3 rounded-full bg-green-500"></span> Chốt đơn</div>
            <div class="flex items-center gap-1"><span class="w-3 h-3 rounded-full bg-gray-300"></span> Trượt</div>
          </div>
        </el-card>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden flex flex-col max-h-[500px]">
          <div class="bg-gradient-to-r from-yellow-400 to-orange-500 px-4 py-3 text-white font-bold flex justify-between items-center shrink-0">
            <span class="flex items-center gap-2"><el-icon><Trophy /></el-icon> Danh sách Chốt đơn</span>
            <el-tag size="small" effect="dark" type="warning" class="!bg-white/20 !border-none">{{ wonLeads.length }} Đơn</el-tag>
          </div>
          
          <div class="p-4 overflow-y-auto custom-scrollbar flex-1">
            <div v-if="wonLeads.length === 0" class="text-center py-10 text-gray-400">
              <el-icon class="text-5xl mb-2 text-gray-200"><Box /></el-icon>
              <p>Chưa có đơn nào được chốt trong ngày này.</p>
              <p class="text-xs">Cố lên nhé chiến thần!</p>
            </div>

            <div v-else class="space-y-3">
              <div v-for="(lead, idx) in wonLeads" :key="idx" 
                   class="flex items-center justify-between p-3 border border-yellow-100 bg-yellow-50/30 rounded-lg">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-yellow-100 text-yellow-600 rounded-full flex items-center justify-center font-bold">
                    <el-icon><StarFilled /></el-icon>
                  </div>
                  <div>
                    <p class="font-bold text-gray-800 text-sm">Khách hàng #{{ lead.student_id || lead.lead_id }}</p>
                    <p class="text-xs text-gray-500">{{ formatTime(lead.closed_at) }}</p>
                  </div>
                </div>
                <el-tag size="small" type="success" effect="plain" class="font-bold border-green-200">
                  {{ lead.total_score }} Điểm
                </el-tag>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden flex flex-col max-h-[500px]">
          <div class="bg-gray-50 px-4 py-3 border-b border-gray-100 text-gray-700 font-bold shrink-0">
            <el-icon class="mr-1"><Calendar /></el-icon> Nhật ký tương tác
          </div>
          
          <div class="p-6 overflow-y-auto custom-scrollbar flex-1">
            <el-empty v-if="timeline.length === 0" description="Không có hoạt động nào" :image-size="80" />
            
            <el-timeline v-else>
              <el-timeline-item 
                v-for="log in timeline" 
                :key="log.id" 
                :timestamp="formatTime(log.created_at)"
                :type="getLogColor(log.activity_type)"
                size="large"
              >
                <div class="bg-gray-50 p-3 rounded-lg border border-gray-100 text-sm">
                  <p class="font-bold text-gray-800 mb-1">{{ formatActivityType(log.activity_type) }}</p>
                  <p class="text-gray-600">{{ log.content }}</p>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useCrmsReportStore } from '../stores/crms-report.store';
import { Trophy, Box, Calendar, StarFilled } from '@element-plus/icons-vue';

const reportStore = useCrmsReportStore();

// Khởi tạo ngày hôm nay dạng YYYY-MM-DD
const today = new Date().toISOString().split('T')[0];
const selectedDate = ref(today);

onMounted(() => {
  loadReport();
});

const loadReport = () => {
  reportStore.fetchDailyData(String(selectedDate.value));
};

// ==========================================
// TÍNH TOÁN DỮ LIỆU HIỂN THỊ
// ==========================================
const overview = computed(() => reportStore.dailyData?.overview);
const timeline = computed(() => reportStore.dailyData?.timeline || []);
const wonLeads = computed(() => reportStore.dailyData?.won_leads || []);

// Tính Win Rate = (WON / (WON + LOST)) * 100
const winRate = computed(() => {
  if (!overview.value) return 0;
  const totalProcessed = overview.value.leads_won + overview.value.leads_lost;
  if (totalProcessed === 0) return 0;
  return Math.round((overview.value.leads_won / totalProcessed) * 100);
});

// Tạo vòng tròn Pie Chart bằng CSS Conic Gradient dựa trên Win Rate
const pieChartGradient = computed(() => {
  const wonPercent = winRate.value;
  // Green cho phần Won, Gray cho phần Lost
  return `conic-gradient(#10b981 0% ${wonPercent}%, #e5e7eb ${wonPercent}% 100%)`;
});

// ==========================================
// FORMATTERS
// ==========================================
const formatTime = (dateStr: string) => {
  return new Date(dateStr).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

const formatActivityType = (type: string) => {
  const map: Record<string, string> = {
    'STAGE_CHANGE': 'Chuyển trạng thái',
    'NOTE': 'Ghi chú',
    'CALL': 'Gọi điện',
    'EMAIL': 'Gửi Email',
    'ASSIGNMENT': 'Nhận khách',
    'MARK_LOST': 'Báo rớt'
  };
  return map[type] || type;
};

const getLogColor = (type: string) => {
  if (type === 'STAGE_CHANGE') return 'primary';
  if (type === 'MARK_LOST') return 'danger';
  if (type === 'ASSIGNMENT') return 'warning';
  return 'info';
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 4px; }
</style>