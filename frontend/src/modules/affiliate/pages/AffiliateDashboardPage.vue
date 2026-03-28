<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Tổng quan thu nhập 🚀</h1>
        <p class="text-gray-500 text-sm mt-1">Theo dõi hiệu suất giới thiệu và hoa hồng của bạn.</p>
      </div>
      
      <div class="flex items-center bg-white border border-gray-200 rounded-lg p-1 shadow-sm w-full md:w-auto">
        <div class="px-3 py-2 bg-gray-50 text-gray-500 text-sm rounded-md truncate max-w-[200px] md:max-w-xs border border-gray-100">
          {{ referralLink }}
        </div>
        <el-button type="primary" class="ml-2 font-bold" @click="copyReferralLink">
          <el-icon class="mr-1"><DocumentCopy /></el-icon>
          Copy Link
        </el-button>
      </div>
    </div>

    <el-skeleton :loading="affiliateStore.loadingStats" animated>
      <template #template>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <el-skeleton-item variant="rect" style="height: 120px; border-radius: 12px;" v-for="i in 3" :key="i" />
        </div>
      </template>

      <template #default>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          
          <el-card shadow="hover" class="rounded-xl border-0 bg-gradient-to-br from-green-500 to-emerald-600 text-white">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-green-100 text-sm font-medium mb-1">Hoa hồng chờ duyệt</p>
                <h3 class="text-3xl font-bold">{{ formatCurrency(affiliateStore.stats.pending_commission) }}</h3>
              </div>
              <div class="w-12 h-12 bg-white/20 rounded-full flex items-center justify-center">
                <el-icon class="text-2xl text-white"><Money /></el-icon>
              </div>
            </div>
            <p class="text-xs text-green-100 mt-4 flex items-center">
              <el-icon class="mr-1"><InfoFilled /></el-icon>
              Sẽ được cộng vào ví sau khi đối soát
            </p>
          </el-card>

          <el-card shadow="hover" class="rounded-xl border border-gray-100 bg-white">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-gray-500 text-sm font-medium mb-1">Tỷ lệ chuyển đổi</p>
                <h3 class="text-3xl font-bold text-gray-800">{{ affiliateStore.stats.conversion_rate }}%</h3>
              </div>
              <div class="w-12 h-12 bg-blue-50 rounded-full flex items-center justify-center">
                <el-icon class="text-2xl text-blue-500"><DataLine /></el-icon>
              </div>
            </div>
            <p class="text-xs text-gray-400 mt-4">
              Tỷ lệ khách hàng chốt đơn thành công
            </p>
          </el-card>

          <el-card shadow="hover" class="rounded-xl border border-gray-100 bg-white">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-gray-500 text-sm font-medium mb-1">Tổng khách hàng mang về</p>
                <h3 class="text-3xl font-bold text-gray-800">{{ affiliateStore.stats.total_leads }}</h3>
              </div>
              <div class="w-12 h-12 bg-purple-50 rounded-full flex items-center justify-center">
                <el-icon class="text-2xl text-purple-500"><User /></el-icon>
              </div>
            </div>
            <p class="text-xs text-gray-400 mt-4">
              Tổng số Lead đăng ký qua link của bạn
            </p>
          </el-card>

        </div>
      </template>
    </el-skeleton>

    <el-card shadow="never" class="rounded-xl border border-gray-100 bg-white">
      <div class="p-8 text-center">
        <el-empty description="Biểu đồ thống kê sẽ xuất hiện khi bạn có dữ liệu đăng ký đầu tiên">
          <template #image>
            <el-icon class="text-6xl text-gray-200"><PieChart /></el-icon>
          </template>
        </el-empty>
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Tùy chỉnh đường dẫn của bạn
import { useAffiliateStore } from '../stores/affiliate.store';
import { Money, DataLine, User, DocumentCopy, InfoFilled, PieChart } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const authStore = useAuthStore();
const affiliateStore = useAffiliateStore();

// Lấy mã giới thiệu (Ví dụ: Lấy user_id hoặc mã ref riêng nếu có trong authStore)
const myRefCode = computed(() => authStore.user?.id || 'NEW_CTV'); 
const referralLink = computed(() => `https://goalin.vn/register?ref=${myRefCode.value}`);

onMounted(() => {
  affiliateStore.fetchDashboardStats();
});

// Hàm format tiền tệ VNĐ
const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
};

// Hàm Copy Link
const copyReferralLink = async () => {
  try {
    await navigator.clipboard.writeText(referralLink.value);
    ElMessage.success('Đã sao chép link giới thiệu vào khay nhớ tạm!');
  } catch (err) {
    ElMessage.error('Không thể sao chép, vui lòng thử lại.');
  }
};
</script>