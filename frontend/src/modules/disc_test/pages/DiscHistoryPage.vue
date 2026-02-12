<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useDiscClientStore } from '../stores/disc.store';
import { 
  Trophy, 
  Clock, 
  DataAnalysis, 
  ArrowRight,
  View,
  Check
} from '@element-plus/icons-vue';

const store = useDiscClientStore();
const router = useRouter();

onMounted(() => {
  store.fetchDashboardData();
});

// Helper: Map nhóm tính cách
// [FIX LỖI TS] Thêm | null để chấp nhận giá trị null từ API
const getDiscInfo = (type?: string | null) => {
    console.log("hello")
    console.log(type)
  const map: Record<string, { label: string, color: string, bg: string }> = {
    'D': { label: 'Người Thống trị (Dominance)', color: '#DC2626', bg: 'bg-red-50' },
    'I': { label: 'Người Ảnh hưởng (Influence)', color: '#D97706', bg: 'bg-yellow-50' },
    'S': { label: 'Người Kiên định (Steadiness)', color: '#059669', bg: 'bg-green-50' },
    'C': { label: 'Người Tuân thủ (Compliance)', color: '#2563EB', bg: 'bg-blue-50' }
  };
  return map[type || ''] || { label: '', color: '#6B7280', bg: 'bg-gray-50' };
};

// Helper: Format ngày tháng
const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleDateString('vi-VN', { 
    year: 'numeric', month: '2-digit', day: '2-digit', 
    hour: '2-digit', minute: '2-digit' 
  });
};

const viewResult = (id: number) => {
  router.push({ name: 'DiscResult', params: { id } });
};

const goToLibrary = () => {
  router.push({ name: 'DiscLibrary' });
};
</script>

<template>
  <div class="py-8 bg-gray-50 min-h-full">
    <div class="container mx-auto px-4 max-w-6xl">
      
      <div class="flex justify-between items-center mb-8">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Dashboard cá nhân</h1>
          <p class="text-gray-500 text-sm">Theo dõi hành trình thấu hiểu bản thân của bạn.</p>
        </div>
        <el-button type="primary" @click="goToLibrary">
          Làm bài test mới
        </el-button>
      </div>

      <div v-if="store.loading" class="space-y-6">
         <el-skeleton animated :rows="5" />
      </div>

      <div v-else class="space-y-8">
        
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 flex items-center gap-4">
            <div class="w-14 h-14 rounded-full bg-indigo-50 flex items-center justify-center text-indigo-600">
              <el-icon size="28"><DataAnalysis /></el-icon>
            </div>
            <div>
              <div class="text-3xl font-bold text-gray-800">{{ store.summary?.total_tests || 0 }}</div>
              <div class="text-sm text-gray-500">Bài test đã thực hiện</div>
            </div>
          </div>

          <div class="md:col-span-2 bg-gradient-to-r from-blue-600 to-indigo-700 rounded-xl shadow-md text-white p-6 relative overflow-hidden">
            <div class="absolute top-0 right-0 opacity-10 transform translate-x-10 -translate-y-10">
              <el-icon size="200"><Trophy /></el-icon>
            </div>

            <div v-if="store.summary?.latest_result" class="relative z-10 flex justify-between items-center h-full">
              <div>
                <div class="text-blue-100 text-sm mb-1 uppercase tracking-wide">Kết quả mới nhất</div>
                
                <div class="flex items-center gap-3 mb-2">
                  <span class="text-4xl font-bold text-yellow-300">
                    {{ store.summary.latest_result.dominant_type || '?' }}
                  </span>
                  <span class="text-xl font-medium">
                    {{ getDiscInfo(store.summary.latest_result.dominant_type).label }}
                  </span>
                </div>
                
                <p class="text-blue-100 text-sm flex items-center gap-2">
                  <el-icon><Clock /></el-icon> 
                  {{ formatDate(store.summary.latest_result.created_at) }}
                </p>
              </div>

              <el-button round class="!text-blue-700 font-bold shadow-lg" @click="viewResult(store.summary.latest_result.id)">
                Xem chi tiết <el-icon class="ml-1"><ArrowRight /></el-icon>
              </el-button>
            </div>

            <div v-else class="relative z-10 flex flex-col justify-center h-full">
              <h3 class="text-lg font-bold mb-1">Bạn chưa có kết quả nào</h3>
              <p class="text-blue-100 text-sm mb-4">Hãy bắt đầu bài trắc nghiệm đầu tiên ngay hôm nay.</p>
              <div>
                <el-button size="small" round @click="goToLibrary">Bắt đầu ngay</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
          <div class="p-5 border-b border-gray-50 flex justify-between items-center">
            <h3 class="font-bold text-gray-800">Lịch sử làm bài</h3>
          </div>
          
          <el-table :data="store.history" style="width: 100%" empty-text="Chưa có dữ liệu">
            
            <el-table-column label="Bài Test" min-width="250">
              <template #default="{ row }">
                <div>
                  <div class="font-medium text-gray-800">{{ row.test_title }}</div>
                  <div class="text-xs text-gray-400 mt-1">{{ formatDate(row.created_at) }}</div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Kết quả sơ bộ" width="180" :align="'center'">
              <template #default="{ row }">
                <el-tag v-if="row.dominant_type" effect="dark" :color="getDiscInfo(row.dominant_type).color" class="border-none">
                  Nhóm {{ row.dominant_type }}
                </el-tag>
                <span v-else class="text-gray-400 text-xs italic">Đang xử lý...</span>
              </template>
            </el-table-column>

            <el-table-column label="Trạng thái" width="180" :align="'center'">
              <template #default="{ row }">
                <el-tag v-if="row.result_level === 'full'" type="success" effect="plain" round>
                   Full Report
                </el-tag>
                <el-tag v-else type="info" effect="plain" round>Basic Report</el-tag>
              </template>
            </el-table-column>

            <el-table-column label="" width="120" align="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewResult(row.id)">
                  <el-icon class="mr-1"><View /></el-icon> Xem
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
:deep(.el-table th.el-table__cell) {
  background-color: #f9fafb;
  color: #6b7280;
  font-weight: 600;
  font-size: 13px;
}
</style>