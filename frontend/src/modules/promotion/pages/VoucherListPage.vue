<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue';
import { AdminVoucherAPI } from '../services/admin-voucher';
import type { Voucher } from '../models/voucher';
import VoucherFormModal from '../components/VoucherFormModal.vue';
import { 
  Edit, Power, PauseCircle, Trash2, Plus, Search, 
  Copy, Ticket, DollarSign, Users, Calendar 
} from 'lucide-vue-next';

// --- STATE ---
const vouchers = ref<Voucher[]>([]);
const isLoading = ref(false);
const showModal = ref(false);
const editingVoucher = ref<Voucher | null>(null);

const filters = reactive({
  page: 1,
  limit: 10,
  keyword: '',
  status: ''
});

// --- COMPUTED STATS (Giả lập số liệu để UI đẹp hơn, thực tế có thể gọi API stats) ---
const activeCount = computed(() => vouchers.value.filter(v => v.status === 'ACTIVE').length);
const totalVouchers = computed(() => vouchers.value.length);
// Bạn có thể thêm logic tính tổng tiền đã giảm nếu muốn

// --- ACTIONS ---
const fetchVouchers = async () => {
  isLoading.value = true;
  try {
    const res = await AdminVoucherAPI.getList(filters);
    vouchers.value = res.result.content;
  } catch (error) { console.error(error); } 
  finally { isLoading.value = false; }
};

const handleCreate = () => { editingVoucher.value = null; showModal.value = true; };
const handleEdit = (item: Voucher) => { editingVoucher.value = item; showModal.value = true; };

const handleAction = async (id: number, action: 'activate' | 'pause' | 'disable') => {
  // Dùng Toast hoặc Confirm đẹp hơn (Ở đây dùng native confirm cho nhanh)
  if (!confirm('Bạn có chắc chắn muốn thay đổi trạng thái voucher này?')) return;
  try {
    if (action === 'activate') await AdminVoucherAPI.activate(id);
    if (action === 'pause') await AdminVoucherAPI.pause(id);
    if (action === 'disable') await AdminVoucherAPI.disable(id);
    await fetchVouchers();
  } catch (e) { alert('Có lỗi xảy ra!'); }
};

const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text);
  // Có thể thêm Toast thông báo "Đã copy"
  alert(`Đã copy mã: ${text}`);
};

// --- HELPERS ---
const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
const formatDate = (date: string) => new Date(date).toLocaleDateString('vi-VN');
const getUsagePercent = (used: number, limit: number | null | undefined) => {
  if (!limit) return 0; // Check này đã bao gồm cả null, undefined và 0
  return Math.min((used / limit) * 100, 100);
};

onMounted(fetchVouchers);
</script>

<template>
  <div class="p-8 bg-gray-50 min-h-screen">
    
    <div class="mb-8">
      <h1 class="text-3xl font-bold text-gray-800 mb-2">Quản lý Khuyến Mãi</h1>
      <p class="text-gray-500 mb-6">Theo dõi và quản lý các chiến dịch voucher của hệ thống.</p>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
          <div class="p-3 bg-blue-50 text-blue-600 rounded-xl">
            <Ticket class="w-8 h-8" />
          </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Tổng Voucher</p>
            <p class="text-2xl font-bold text-gray-800">{{ totalVouchers }}</p>
          </div>
        </div>

        <div class="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
          <div class="p-3 bg-green-50 text-green-600 rounded-xl">
            <Zap class="w-8 h-8" /> </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Đang chạy</p>
            <p class="text-2xl font-bold text-gray-800">{{ activeCount }}</p>
          </div>
        </div>

        <button 
          v-permission="'VOUCHER_CREATE'"
          @click="handleCreate"
          class="bg-blue-600 hover:bg-blue-700 transition-all duration-300 text-white p-6 rounded-2xl shadow-lg shadow-blue-200 flex items-center justify-center gap-3 group"
        >
          <div class="p-2 bg-white/20 rounded-full group-hover:scale-110 transition-transform">
            <Plus class="w-6 h-6" />
          </div>
          <span class="text-lg font-bold">Tạo Chiến Dịch Mới</span>
        </button>
      </div>
    </div>

    <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6 flex flex-col md:flex-row gap-4 items-center justify-between">
      <div class="relative w-full md:w-96">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
        <input 
          v-model="filters.keyword" 
          @keyup.enter="fetchVouchers"
          placeholder="Tìm kiếm theo mã voucher..." 
          class="w-full pl-10 pr-4 py-2.5 bg-gray-50 border-transparent focus:bg-white focus:border-blue-500 focus:ring-2 focus:ring-blue-100 rounded-lg transition-all outline-none"
        />
      </div>
      
      <div class="flex items-center gap-3 w-full md:w-auto">
        <select v-model="filters.status" @change="fetchVouchers" class="px-4 py-2.5 bg-gray-50 border-transparent rounded-lg text-gray-600 focus:bg-white focus:border-blue-500 outline-none cursor-pointer">
          <option value="">Tất cả trạng thái</option>
          <option value="ACTIVE">🔥 Đang hoạt động</option>
          <option value="PAUSED">⏸ Tạm dừng</option>
          <option value="EXPIRED">⛔️ Hết hạn</option>
        </select>
        </div>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-gray-50/50 border-b border-gray-100 text-gray-500 text-xs uppercase tracking-wider">
              <th class="p-5 font-semibold">Thông tin Voucher</th>
              <th class="p-5 font-semibold">Giá trị giảm</th>
              <th class="p-5 font-semibold">Tiến độ sử dụng</th>
              <th class="p-5 font-semibold">Thời gian</th>
              <th class="p-5 font-semibold">Trạng thái</th>
              <th class="p-5 font-semibold text-right">Hành động</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-if="isLoading">
              <td colspan="6" class="p-8 text-center text-gray-500">Đang tải dữ liệu...</td>
            </tr>
            <tr v-else-if="vouchers.length === 0">
              <td colspan="6" class="p-8 text-center text-gray-500">Không tìm thấy voucher nào.</td>
            </tr>
            
            <tr v-for="v in vouchers" :key="v.id" class="group hover:bg-blue-50/30 transition-colors duration-200">
              <td class="p-5">
                <div class="flex items-center gap-3">
                  <div class="bg-blue-100 text-blue-600 p-2 rounded-lg">
                    <Ticket class="w-5 h-5" />
                  </div>
                  <div>
                    <div class="flex items-center gap-2">
                      <span class="font-bold text-gray-800 text-lg">{{ v.code }}</span>
                      <button @click="copyToClipboard(v.code)" class="opacity-0 group-hover:opacity-100 text-gray-400 hover:text-blue-600 transition-opacity" title="Copy">
                        <Copy class="w-4 h-4" />
                      </button>
                    </div>
                    <div class="text-xs text-gray-500 mt-0.5">
                      {{ v.isVisible ? 'Công khai' : 'Riêng tư (Ẩn)' }}
                    </div>
                  </div>
                </div>
              </td>

              <td class="p-5">
                <div class="font-bold text-gray-800">
                  {{ v.discountType === 'PERCENT' ? `${v.discountValue}%` : formatCurrency(v.discountValue) }}
                </div>
                <div v-if="v.minOrderAmount" class="text-xs text-gray-500 mt-1">
                  Đơn tối thiểu: {{ formatCurrency(v.minOrderAmount) }}
                </div>
              </td>

              <td class="p-5 w-48">
                <div class="flex justify-between text-xs mb-1.5">
                  <span class="font-medium text-gray-700">{{ v.usedCount }} đã dùng</span>
                  <span class="text-gray-400">/ {{ v.usageLimit || '∞' }}</span>
                </div>
                <div class="h-2 w-full bg-gray-100 rounded-full overflow-hidden">
                  <div 
                    class="h-full rounded-full transition-all duration-500"
                    :class="{
                      'bg-blue-500': getUsagePercent(v.usedCount, v.usageLimit) < 80,
                      'bg-orange-500': getUsagePercent(v.usedCount, v.usageLimit) >= 80,
                      'bg-red-500': getUsagePercent(v.usedCount, v.usageLimit) >= 100
                    }"
                    :style="{ width: `${getUsagePercent(v.usedCount, v.usageLimit)}%` }"
                  ></div>
                </div>
              </td>

              <td class="p-5">
                <div class="flex items-center gap-2 text-sm text-gray-600">
                  <Calendar class="w-4 h-4 text-gray-400" />
                  <div class="flex flex-col text-xs">
                    <span>{{ formatDate(v.validFrom) }}</span>
                    <span class="text-gray-400">đến {{ formatDate(v.validTo) }}</span>
                  </div>
                </div>
              </td>

              <td class="p-5">
                <span 
                  class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-bold border"
                  :class="{
                    'bg-green-50 text-green-700 border-green-200': v.status === 'ACTIVE',
                    'bg-yellow-50 text-yellow-700 border-yellow-200': v.status === 'PAUSED',
                    'bg-gray-50 text-gray-600 border-gray-200': v.status === 'DRAFT',
                    'bg-red-50 text-red-700 border-red-200': v.status === 'DISABLED' || v.status === 'EXPIRED',
                  }"
                >
                  <span class="w-1.5 h-1.5 rounded-full mr-1.5" 
                    :class="{
                      'bg-green-500': v.status === 'ACTIVE',
                      'bg-yellow-500': v.status === 'PAUSED',
                      'bg-gray-500': v.status === 'DRAFT',
                      'bg-red-500': v.status === 'DISABLED' || v.status === 'EXPIRED',
                    }"
                  ></span>
                  {{ v.status }}
                </span>
              </td>

              <td class="p-5 text-right">
                <div class="flex items-center justify-end gap-2 opacity-80 group-hover:opacity-100 transition-opacity">
                  <button v-permission="'VOUCHER_UPDATE'" @click="handleEdit(v)" class="p-2 hover:bg-gray-100 rounded-lg text-gray-500 hover:text-blue-600 transition-colors" title="Chỉnh sửa">
                    <Edit class="w-4 h-4" />
                  </button>
                  
                  <button v-permission="'VOUCHER_UPDATE'" v-if="v.status === 'ACTIVE'" @click="handleAction(v.id, 'pause')" class="p-2 hover:bg-yellow-50 rounded-lg text-gray-500 hover:text-yellow-600 transition-colors" title="Tạm dừng">
                    <PauseCircle class="w-4 h-4" />
                  </button>
                  
                  <button v-permission="'VOUCHER_UPDATE'" v-if="v.status !== 'ACTIVE'" @click="handleAction(v.id, 'activate')" class="p-2 hover:bg-green-50 rounded-lg text-gray-500 hover:text-green-600 transition-colors" title="Kích hoạt">
                    <Power class="w-4 h-4" />
                  </button>
                  
                  <button v-permission="'VOUCHER_DELETE'" @click="handleAction(v.id, 'disable')" class="p-2 hover:bg-red-50 rounded-lg text-gray-500 hover:text-red-600 transition-colors" title="Xóa/Khóa">
                    <Trash2 class="w-4 h-4" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      </div>

    <VoucherFormModal 
      v-if="showModal" 
      :is-open="showModal" 
      :voucher-data="editingVoucher" 
      @close="showModal = false" 
      @refresh="fetchVouchers"
    />
  </div>
</template>