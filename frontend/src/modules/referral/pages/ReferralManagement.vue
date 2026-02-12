<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { Search, AlertTriangle, CheckCircle, Loader2 } from 'lucide-vue-next';
import { ReferralAPI } from '../services/referral.api'; // Nhớ import API

// Data thật từ API
interface ReferralCodeMgmt {
  id: number;
  code: string;
  ownerName: string;
  ownerRole: string;
  ownerStatus: string;
  isActive: boolean;
  usageCount: number;
}

const referralCodes = ref<ReferralCodeMgmt[]>([]);
const isLoading = ref(true);
const searchQuery = ref('');
const filterStatus = ref('ALL');

// 1. Fetch Data từ DB
const fetchData = async () => {
  isLoading.value = true;
  try {
    const res: any = await ReferralAPI.getAllReferrals(); // Bạn cần thêm hàm này vào referral.api.ts
    referralCodes.value = res.result;
  } catch (err) {
    console.error(err);
  } finally {
    isLoading.value = false;
  }
};

// 2. Toggle Active
const toggleStatus = async (item: ReferralCodeMgmt) => {
  try {
    // Gọi API toggle
    await ReferralAPI.toggleReferral(item.id); 
    // Update UI ngay lập tức
    item.isActive = !item.isActive;
  } catch (err) {
    alert("Có lỗi xảy ra");
  }
};

// Filter Logic
const filteredCodes = computed(() => {
  return referralCodes.value.filter(item => {
    const matchText = item.code.toLowerCase().includes(searchQuery.value.toLowerCase()) || 
                      item.ownerName.toLowerCase().includes(searchQuery.value.toLowerCase());
    if (!matchText) return false;
    
    if (filterStatus.value === 'WARNING') {
      return item.isActive && item.ownerStatus !== 'active'; // Lưu ý status backend trả về thường là lowercase hoặc uppercase tùy enum
    }
    return true;
  });
});

onMounted(fetchData);
</script>

<template>
  <div class="p-6">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">Quản lý Mã Giới Thiệu</h2>
      <button @click="fetchData" class="text-sm text-blue-600 hover:underline">Làm mới dữ liệu</button>
    </div>

    <div class="bg-white p-4 rounded-t-xl border-b flex gap-4">
      <div class="relative">
        <Search class="w-4 h-4 absolute left-3 top-3 text-gray-400" />
        <input v-model="searchQuery" type="text" placeholder="Tìm tên hoặc mã..." class="pl-9 border rounded-lg px-3 py-2 text-sm w-64 focus:ring-2 focus:ring-blue-500 outline-none" />
      </div>
      <button @click="filterStatus = 'ALL'" class="px-3 py-2 text-sm rounded-lg border transition" :class="filterStatus === 'ALL' ? 'bg-gray-800 text-white' : 'bg-white hover:bg-gray-50'">Tất cả</button>
      <button @click="filterStatus = 'WARNING'" class="px-3 py-2 text-sm rounded-lg border transition flex items-center gap-2" :class="filterStatus === 'WARNING' ? 'bg-red-100 text-red-700 border-red-200' : 'bg-white text-red-600 hover:bg-red-50'">
        <AlertTriangle class="w-4 h-4" /> Rủi ro
      </button>
    </div>

    <div v-if="isLoading" class="bg-white p-10 flex justify-center border-x border-b"><Loader2 class="animate-spin text-primary"/></div>

    <div v-else class="bg-white rounded-b-xl shadow-sm border border-t-0 overflow-hidden">
      <table class="w-full text-sm text-left">
        <thead class="bg-gray-50 text-gray-500 font-medium border-b">
          <tr>
            <th class="px-6 py-4">Mã</th>
            <th class="px-6 py-4">Chủ sở hữu</th>
            <th class="px-6 py-4 text-center">Trạng thái User</th>
            <th class="px-6 py-4 text-center">Trạng thái Mã</th>
            <th class="px-6 py-4 text-right">Hành động</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredCodes" :key="item.id" class="border-b hover:bg-gray-50 transition">
            <td class="px-6 py-4 font-mono font-bold text-blue-600">{{ item.code }}</td>
            <td class="px-6 py-4">
              <div class="font-medium text-gray-800">{{ item.ownerName }}</div>
              <div class="text-xs text-gray-500">{{ item.ownerRole }}</div>
            </td>
            <td class="px-6 py-4 text-center">
              <span class="px-2 py-1 rounded text-[10px] font-bold uppercase border"
                :class="item.ownerStatus === 'active' || item.ownerStatus === 'ACTIVE' ? 'bg-green-50 text-green-700 border-green-200' : 'bg-red-50 text-red-700 border-red-200'">
                {{ item.ownerStatus }}
              </span>
            </td>
            <td class="px-6 py-4 text-center">
              <div v-if="item.isActive && item.ownerStatus !== 'active' && item.ownerStatus !== 'ACTIVE'" class="inline-flex items-center gap-1 px-2 py-1 bg-red-100 text-red-700 rounded text-xs font-bold animate-pulse">
                <AlertTriangle class="w-3 h-3" /> Cần tắt gấp
              </div>
              <div v-else-if="item.isActive" class="text-green-600 flex items-center justify-center gap-1 font-medium">
                <CheckCircle class="w-4 h-4" /> Đang chạy
              </div>
              <div v-else class="text-gray-400 flex items-center justify-center gap-1">
                Đã tắt
              </div>
            </td>
            <td class="px-6 py-4 text-right">
              <button 
                @click="toggleStatus(item)"
                class="text-xs font-bold px-3 py-1.5 rounded border transition"
                :class="item.isActive ? 'text-red-600 border-red-200 hover:bg-red-50' : 'text-green-600 border-green-200 hover:bg-green-50'"
              >
                {{ item.isActive ? 'Tắt mã' : 'Bật mã' }}
              </button>
            </td>
          </tr>
          <tr v-if="filteredCodes.length === 0">
            <td colspan="5" class="px-6 py-8 text-center text-gray-400">Không tìm thấy dữ liệu.</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>