<script setup lang="ts">
import { ref, watch } from 'vue';
import request from '@/shared/services/request';
import { X } from 'lucide-vue-next';

const props = defineProps<{
  isOpen: boolean;
  voucherId: number | null;
}>();

defineEmits(['close']);

const history = ref<any[]>([]);
const isLoading = ref(false);

const fetchHistory = async () => {
  if (!props.voucherId) return;
  isLoading.value = true;
  try {
    const res: any = await request.get(`/admin/vouchers/${props.voucherId}/usages`);
    history.value = res.result.content;
  } catch (e) { console.error(e); } 
  finally { isLoading.value = false; }
};

watch(() => props.isOpen, (val) => {
  if (val) fetchHistory();
});

const formatDate = (d: string) => new Date(d).toLocaleString('vi-VN');
const formatMoney = (d: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(d);
</script>

<template>
  <div v-if="isOpen" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm">
    <div class="bg-white w-full max-w-3xl rounded-xl shadow-2xl flex flex-col max-h-[80vh]">
      <div class="p-4 border-b flex justify-between items-center bg-gray-50">
        <h2 class="font-bold text-gray-800">Lịch sử sử dụng Voucher</h2>
        <button @click="$emit('close')"><X class="w-5 h-5 text-gray-500 hover:text-red-500"/></button>
      </div>
      
      <div class="p-6 overflow-y-auto">
        <div v-if="isLoading" class="text-center py-4 text-gray-500">Đang tải dữ liệu...</div>
        <div v-else-if="history.length === 0" class="text-center py-8 text-gray-400">Chưa có ai sử dụng voucher này.</div>
        
        <table v-else class="w-full text-left text-sm">
          <thead class="bg-gray-100 text-gray-600">
            <tr>
              <th class="p-3">Học viên</th>
              <th class="p-3">Lớp học / Gói</th>
              <th class="p-3">Thời gian dùng</th>
              <th class="p-3 text-right">Giá trị đơn</th>
            </tr>
          </thead>
          <tbody class="divide-y">
            <tr v-for="h in history" :key="h.id">
              <td class="p-3 font-medium">{{ h.studentName || 'Học viên ẩn' }}</td>
              <td class="p-3 text-blue-600">{{ h.issuedReason || 'Đăng ký khóa học' }}</td>
              <td class="p-3">{{ formatDate(h.usedAt) }}</td>
              <td class="p-3 text-right font-bold">{{ formatMoney(h.orderAmount || 0) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>