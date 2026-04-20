<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useReferralStore} from '../stores/referral.service';
import type { ReferralCodeMgmt } from '@/modules/referral/models/referral.model';
import { storeToRefs } from 'pinia';
import { Search, AlertTriangle, CheckCircle, Loader2 } from 'lucide-vue-next';

const referralStore = useReferralStore();
const { referralCodes, isLoading } = storeToRefs(referralStore);
const { fetchAllReferrals, toggleReferralStatus } = referralStore;

const searchQuery = ref('');
const filterStatus = ref('ALL');

// 1. Fetch Data từ Store
const fetchData = async () => {
  await fetchAllReferrals();
};

// 2. Toggle Active thông qua Store action
const handleToggleStatus = async (item: ReferralCodeMgmt) => {
  if(!confirm(`Bạn có chắc muốn ${item.isActive ? 'tắt' : 'bật'} mã này không?`)) return;
  try {
    await toggleReferralStatus(item.id);
  } catch (err) {
    alert("Có lỗi xảy ra khi cập nhật trạng thái");
  }
};

// Filter Logic
const filteredCodes = computed(() => {
  return referralCodes.value.filter(item => {
    const matchText = item.code.toLowerCase().includes(searchQuery.value.toLowerCase()) || 
                      item.ownerName.toLowerCase().includes(searchQuery.value.toLowerCase());
    if (!matchText) return false;
    
    if (filterStatus.value === 'WARNING') {
      // Logic warning: Code Active NHƯNG User KHÔNG Active
      return item.isActive && (item.ownerStatus !== 'active' && item.ownerStatus !== 'ACTIVE');
    }
    return true;
  });
});

onMounted(fetchData);
</script>
<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 mb-8">
      <div>
        <h2 class="text-2xl font-black text-gray-900 tracking-tight">Referral Command Center</h2>
        <p class="text-sm text-gray-500 font-medium">Giám sát hệ sinh thái Affiliate & Quản lý gian lận</p>
      </div>
      <button @click="fetchData" class="bg-white border border-gray-200 text-gray-600 px-4 py-2 rounded-xl font-bold text-sm shadow-sm hover:bg-gray-50 transition-all flex items-center gap-2">
        <Loader2 :class="{'animate-spin': isLoading}" class="w-4 h-4" /> Đồng bộ dữ liệu
      </button>
    </div>

    <div class="bg-white p-2 rounded-2xl shadow-sm border border-gray-100 flex flex-wrap gap-2 mb-6">
      <div class="relative flex-1 min-w-[250px]">
        <Search class="w-4 h-4 absolute left-4 top-3.5 text-gray-400" />
        <input v-model="searchQuery" type="text" placeholder="Tìm theo mã hoặc tên..." class="w-full bg-gray-50 border-none rounded-xl pl-10 pr-4 py-2.5 text-sm font-medium focus:ring-2 focus:ring-indigo-500/20 focus:bg-white outline-none transition-all" />
      </div>
      <div class="flex gap-1 bg-gray-50 p-1 rounded-xl">
        <button @click="filterStatus = 'ALL'" class="px-5 py-2 text-sm font-bold rounded-lg transition-all" :class="filterStatus === 'ALL' ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-500 hover:text-gray-700'">Tất cả ({{ referralCodes.length }})</button>
        <button @click="filterStatus = 'WARNING'" class="px-5 py-2 text-sm font-bold rounded-lg transition-all flex items-center gap-2" :class="filterStatus === 'WARNING' ? 'bg-red-50 text-red-600 shadow-sm' : 'text-gray-500 hover:text-red-500'">
          <AlertTriangle class="w-4 h-4" /> Quét rủi ro
        </button>
      </div>
    </div>

    <div v-if="isLoading" class="flex justify-center items-center h-64"><Loader2 class="animate-spin text-indigo-500 w-10 h-10"/></div>

    <div v-else class="space-y-4">
      <div v-for="item in filteredCodes" :key="item.id" class="bg-white rounded-2xl p-5 border border-gray-100 shadow-sm hover:shadow-md transition-shadow flex flex-col lg:flex-row lg:items-center justify-between gap-6 group">
        
        <div class="flex items-center gap-4 lg:w-1/3">
          <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-indigo-100 to-blue-50 flex items-center justify-center font-black text-indigo-600 text-lg border border-indigo-100">
            {{ item.ownerName.charAt(0).toUpperCase() }}
          </div>
          <div>
            <div class="flex items-center gap-2 mb-1">
              <h3 class="font-bold text-gray-900">{{ item.ownerName }}</h3>
              <span class="px-2 py-0.5 rounded text-[9px] font-black uppercase tracking-widest bg-gray-100 text-gray-600">{{ item.ownerRole }}</span>
            </div>
            <div class="flex items-center gap-2">
              <span class="font-mono text-sm font-bold text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded">{{ item.code }}</span>
            </div>
          </div>
        </div>

        <div class="lg:w-1/3 border-l border-gray-100 pl-6">
          <div class="flex justify-between text-xs font-bold mb-2">
            <span class="text-gray-500 uppercase tracking-wider">Chuyển đổi</span>
            <span class="text-gray-900">{{ item.successCount || 0 }} / {{ item.usageCount || 0 }} WIN</span>
          </div>
          <div class="h-2 w-full bg-gray-100 rounded-full overflow-hidden flex">
            <div class="h-full bg-emerald-500" :style="`width: ${((item.successCount || 0) / (item.usageCount || 1)) * 100}%`" title="Thành công"></div>
            <div class="h-full bg-orange-400" :style="`width: ${((item.pendingCount || 0) / (item.usageCount || 1)) * 100}%`" title="Đang cày"></div>
            <div class="h-full bg-red-500" :style="`width: ${((item.cancelledCount || 0) / (item.usageCount || 1)) * 100}%`" title="Thất bại/Hủy"></div>
          </div>
          <div class="flex justify-between text-[10px] font-bold text-gray-400 mt-2">
            <span class="text-emerald-600">{{ item.successCount || 0 }} Win</span>
            <span class="text-orange-500">{{ item.pendingCount || 0 }} Wait</span>
            <span class="text-red-500">{{ item.cancelledCount || 0 }} Loss</span>
          </div>
        </div>

        <div class="lg:w-1/3 flex items-center justify-between lg:justify-end gap-6 border-l border-gray-100 pl-6">
          <div class="flex flex-col gap-2">
            <div v-if="item.isActive && (item.ownerStatus !== 'active' && item.ownerStatus !== 'ACTIVE')" class="flex items-center gap-1.5 text-xs font-bold text-red-600 bg-red-50 px-3 py-1 rounded-lg animate-pulse">
              <AlertTriangle class="w-3.5 h-3.5" /> Khóa gấp (User vi phạm)
            </div>
            <div v-else-if="item.isActive" class="flex items-center gap-1.5 text-xs font-bold text-emerald-600 bg-emerald-50 px-3 py-1 rounded-lg">
              <CheckCircle class="w-3.5 h-3.5" /> Mã đang chạy
            </div>
            <div v-else class="flex items-center gap-1.5 text-xs font-bold text-gray-500 bg-gray-100 px-3 py-1 rounded-lg">
              Đã vô hiệu hóa
            </div>
          </div>
          
          <button v-permission="'REFERRAL_UPDATE_STATUS'"
            @click="handleToggleStatus(item)"
            class="w-10 h-10 rounded-xl flex items-center justify-center border-2 transition-all hover:scale-105 active:scale-95"
            :class="item.isActive ? 'border-red-200 text-red-500 hover:bg-red-50 hover:border-red-500' : 'border-emerald-200 text-emerald-500 hover:bg-emerald-50 hover:border-emerald-500'"
            :title="item.isActive ? 'Vô hiệu hóa mã này' : 'Kích hoạt lại mã'"
          >
            <div class="w-3 h-3 rounded-full" :class="item.isActive ? 'bg-red-500 shadow-[0_0_8px_rgba(239,68,68,0.6)]' : 'bg-emerald-500 shadow-[0_0_8px_rgba(16,185,129,0.6)]'"></div>
          </button>
        </div>

      </div>

      <div v-if="filteredCodes.length === 0" class="text-center py-20 bg-white rounded-3xl border border-gray-100 shadow-sm">
        <Search class="w-12 h-12 mx-auto text-gray-300 mb-3" />
        <h3 class="text-lg font-bold text-gray-800">Không tìm thấy mã giới thiệu</h3>
        <p class="text-sm text-gray-500">Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc.</p>
      </div>
    </div>

  </div>
</template>