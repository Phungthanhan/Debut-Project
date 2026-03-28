<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800">Đối soát Hoa hồng Referral</h1>
      <p class="text-gray-600 mt-1">Quản lý và xác nhận các khoản chi hoa hồng tiền mặt cho Đối tác/Học viên.</p>
    </div>

    <div class="bg-white rounded-lg shadow border border-gray-200 overflow-hidden">
      <div class="p-4 border-b bg-gray-50 flex justify-between items-center">
        <h2 class="text-lg font-semibold text-gray-700">Danh sách Cần chuyển khoản (Tiền mặt)</h2>
        <button @click="fetchPendingRewards" class="text-blue-600 hover:text-blue-800 text-sm flex items-center">
          <span class="mr-1">↻</span> Làm mới
        </button>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-gray-100 text-gray-600 text-sm uppercase tracking-wider">
              <th class="p-4 font-medium border-b">Mã Giao dịch (Event ID)</th>
              <th class="p-4 font-medium border-b">Người nhận</th>
              <th class="p-4 font-medium border-b">Vai trò</th>
              <th class="p-4 font-medium border-b">Số tiền (VNĐ)</th>
              <th class="p-4 font-medium border-b">Ngày phát sinh</th>
              <th class="p-4 font-medium border-b text-center">Hành động</th>
            </tr>
          </thead>
          
          <tbody>
            <tr v-if="loading" class="border-b">
              <td colspan="6" class="p-8 text-center text-gray-500">Đang tải dữ liệu...</td>
            </tr>
            
            <tr v-else-if="pendingRewards.length === 0" class="border-b">
              <td colspan="6" class="p-8 text-center text-gray-500">
                🎉 Tuyệt vời! Không có khoản hoa hồng nào đang chờ duyệt.
              </td>
            </tr>

            <tr 
              v-else 
              v-for="reward in pendingRewards" 
              :key="reward.id" 
              class="border-b hover:bg-gray-50 transition"
            >
              <td class="p-4 text-gray-700 font-mono text-sm">#EVT-{{ reward.referralEventId }}</td>
              
              <td class="p-4">
                <div class="font-medium text-gray-800">User ID: {{ reward.beneficiaryId }}</div>
                <div class="text-xs text-gray-500">Cần liên hệ lấy STK</div>
              </td>
              
              <td class="p-4">
                <span 
                  class="px-2 py-1 text-xs font-bold rounded-full"
                  :class="reward.beneficiaryRole === 'INSTRUCTOR' ? 'bg-blue-100 text-blue-700' : 'bg-green-100 text-green-700'"
                >
                  {{ reward.beneficiaryRole === 'INSTRUCTOR' ? 'Giảng viên' : 'Học viên' }}
                </span>
              </td>
              
              <td class="p-4 font-bold text-red-600">
                {{ formatCurrency(reward.rewardValue) }}
              </td>
              
              <td class="p-4 text-sm text-gray-600">
                {{ formatDateTime(reward.grantedAt) }}
              </td>
              
              <td class="p-4 text-center">
                <button 
                  @click="confirmSettlement(reward)"
                  :disabled="processingId === reward.id"
                  class="bg-green-600 text-white px-4 py-2 rounded shadow hover:bg-green-700 disabled:bg-gray-400 text-sm font-medium transition"
                >
                  {{ processingId === reward.id ? 'Đang xử lý...' : 'Xác nhận Đã CK' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import axios from 'axios';

// --- INTERFACES ---
interface ReferralReward {
  id: number;
  referralEventId: number;
  rewardType: string;
  rewardValue: number;
  beneficiaryId: number;
  beneficiaryRole: string;
  grantedAt: string;
  isSettled: boolean;
}

// --- AXIOS CONFIG (CÓ INTERCEPTOR CHỐNG LỖI 401) ---
const api = axios.create({
  baseURL: 'http://localhost:8080/api/v1'
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token'); // Đảm bảo key này khớp với Pinia store của bạn
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// --- STATE ---
const pendingRewards = ref<ReferralReward[]>([]);
const loading = ref(false);
const processingId = ref<number | null>(null);

// --- LIFECYCLE ---
onMounted(() => {
  fetchPendingRewards();
});

// --- METHODS ---
const fetchPendingRewards = async () => {
  loading.value = true;
  try {
    const res = await api.get('/admin/rewards/pending-cash');
    // Map theo cấu trúc chuẩn ApiResponse của bạn
    pendingRewards.value = res.data.result || res.data || [];
  } catch (error) {
    console.error("Lỗi lấy danh sách phần thưởng:", error);
    alert("Không thể tải dữ liệu. Vui lòng kiểm tra đăng nhập!");
  } finally {
    loading.value = false;
  }
};

const confirmSettlement = async (reward: ReferralReward) => {
  const confirmMsg = `Bạn xác nhận ĐÃ CHUYỂN KHOẢN số tiền ${formatCurrency(reward.rewardValue)} cho User ID [${reward.beneficiaryId}] ?\nHành động này không thể hoàn tác!`;
  
  if (!confirm(confirmMsg)) return;

  processingId.value = reward.id;
  try {
    await api.put(`/admin/rewards/${reward.id}/settle`);
    alert("✅ Đã ghi nhận thanh toán thành công!");
    await fetchPendingRewards(); // Load lại danh sách
  } catch (error) {
    console.error("Lỗi xác nhận thanh toán:", error);
    alert("Có lỗi xảy ra khi xác nhận. Vui lòng thử lại!");
  } finally {
    processingId.value = null;
  }
};

// --- UTILS ---
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const formatDateTime = (dateStr: string) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleDateString('vi-VN') + ' ' + date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};
</script>