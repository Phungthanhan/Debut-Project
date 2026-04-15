<template>
  <el-dialog v-model="visible" title="🎲 Trạm Điều Phối (Phát Bài)" width="650px" class="!rounded-2xl" @closed="resetData" append-to-body>
    
    <div class="bg-indigo-50 p-4 rounded-xl mb-6 border border-indigo-100 flex justify-between items-center shadow-inner">
      <div>
        <span class="font-bold text-indigo-900 block text-lg">Tổng khách hàng chờ chia:</span>
        <span class="text-xs text-indigo-600 font-medium">Các khách hàng này sẽ được gán cho nhân viên bạn chọn bên dưới.</span>
      </div>
      <span class="text-4xl font-black text-indigo-600 bg-white px-4 py-2 rounded-xl shadow-sm border border-indigo-100">
        {{ leadIds.length }}
      </span>
    </div>

    <div v-loading="isLoadingStaff" class="min-h-[200px]">
      <div class="flex justify-between items-end mb-3">
        <p class="font-bold text-slate-700">Đội Sale đang phụ trách luồng này:</p>
        <el-button size="small" type="primary" plain @click="autoDivide" class="!rounded-md !font-bold">
          ⚖️ Chia đều tự động
        </el-button>
      </div>
      
      <div class="space-y-3 max-h-[350px] overflow-y-auto custom-scrollbar pr-2">
        <div v-for="sale in eligibleSales" :key="sale.userId" 
             class="flex items-center gap-4 bg-white p-3 rounded-xl border transition-all"
             :class="sale.isActive ? 'border-slate-200 hover:border-indigo-300' : 'border-rose-100 bg-rose-50/30 opacity-70'">
          
          <div class="w-2/5">
            <div class="flex items-center gap-2">
              <p class="font-bold text-slate-800 line-clamp-1">{{ sale.staffName }}</p>
              <el-tooltip v-if="!sale.isActive" content="Nhân viên đang TẮT nhận số. Bạn vẫn có quyền ép giao số nếu muốn." placement="top">
                <span class="text-[10px] bg-rose-100 text-rose-600 px-1.5 rounded font-bold cursor-help">OFF</span>
              </el-tooltip>
            </div>
            <p class="text-[11px] font-bold mt-1" :class="sale.currentLeads >= sale.maxCapacity ? 'text-rose-500' : 'text-slate-500'">
              Đang ôm: {{ sale.currentLeads }} / {{ sale.maxCapacity }} khách
            </p>
          </div>

          <div class="w-2/5 px-2">
            <el-slider 
              v-model="distribution[sale.userId]" 
              :max="leadIds.length" 
              :show-tooltip="false"
              :disabled="sale.currentLeads >= sale.maxCapacity"
            />
          </div>

          <div class="w-1/5">
            <el-input-number 
              v-model="distribution[sale.userId]" 
              :min="0" 
              :max="leadIds.length" 
              :controls="false" 
              :disabled="sale.currentLeads >= sale.maxCapacity"
              class="!w-full font-black text-center"
              :class="{'input-error': distribution[sale.userId] > 0 && !sale.isActive}"
            />
          </div>
        </div>

        <el-empty v-if="eligibleSales.length === 0" description="Không có nhân viên nào được phân vào luồng này!" :image-size="80" />
      </div>
    </div>

    <div class="mt-6 p-3 rounded-xl border font-bold text-center transition-colors"
         :class="remainingLeads === 0 ? 'bg-emerald-50 text-emerald-600 border-emerald-200' : (remainingLeads > 0 ? 'bg-amber-50 text-amber-600 border-amber-200' : 'bg-rose-50 text-rose-600 border-rose-200')">
      <span v-if="remainingLeads === 0">✅ Đã phân bổ khớp 100% số lượng khách!</span>
      <span v-else-if="remainingLeads > 0">⚠️ Còn thừa {{ remainingLeads }} khách chưa chia cho ai!</span>
      <span v-else>❌ Bạn đang chia dư lố {{ Math.abs(remainingLeads) }} khách! Hãy gạt giảm bớt xuống.</span>
    </div>

    <template #footer>
      <el-button @click="visible = false" class="!rounded-xl font-bold px-6">Hủy</el-button>
      <el-button 
        type="primary" 
        @click="submitDistribution" 
        :loading="isSubmitting" 
        :disabled="remainingLeads !== 0 || eligibleSales.length === 0" 
        class="!rounded-xl !bg-indigo-600 !border-none font-black px-8 shadow-lg shadow-indigo-200">
        🚀 TIẾN HÀNH PHÁT BÀI
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, reactive } from 'vue';
import { crmStaffManagerService } from '../../services/crm-staff-manager.service'; // Lấy API soi Radar
import { useCrmLeadStore } from '../../stores/crm-lead.store'; // Hoặc store tương ứng của bác
import { ElMessage } from 'element-plus';

const store = useCrmLeadStore();
const emit = defineEmits(['success']);

const visible = ref(false);
const isSubmitting = ref(false);
const isLoadingStaff = ref(false);

const leadIds = ref([]);
const currentPipelineId = ref(null);
const eligibleSales = ref([]);
const distribution = reactive({}); // Format: { [userId]: so_luong }

// Tính toán số dư
const remainingLeads = computed(() => {
  const totalAssigned = Object.values(distribution).reduce((sum, val) => sum + (val || 0), 0);
  return leadIds.value.length - totalAssigned;
});

// Mở Modal và nạp data
const open = async (selectedIds, pipelineId) => {
  if (!selectedIds.length || !pipelineId) return;
  
  leadIds.value = selectedIds;
  currentPipelineId.value = pipelineId;
  visible.value = true;
  
  await loadStaffInPipeline(pipelineId);
};
defineExpose({ open });

const loadStaffInPipeline = async (pipelineId) => {
  isLoadingStaff.value = true;
  try {
    // Tận dụng API Radar ở màn Manager để lấy chính xác năng lực hiện tại của Sale ở luồng này
    const res = await crmStaffManagerService.getPipelineStaffStats(pipelineId);
    const data = res.result || res.data;
    eligibleSales.value = data.staffDetails || [];
    
    // Khởi tạo các ô nhập số = 0
    eligibleSales.value.forEach(sale => {
      distribution[sale.userId] = 0;
    });
  } catch (error) {
    ElMessage.error("Lỗi khi lấy danh sách Sale");
  } finally {
    isLoadingStaff.value = false;
  }
};

// Nút "Chia đều tự động" cực thông minh
const autoDivide = () => {
  let totalToDivide = leadIds.value.length;
  const activeSales = eligibleSales.value.filter(s => s.currentLeads < s.maxCapacity); // Chỉ chia cho người chưa đầy
  
  if (activeSales.length === 0) return;

  // Reset về 0
  Object.keys(distribution).forEach(k => distribution[k] = 0);

  const baseAmount = Math.floor(totalToDivide / activeSales.length);
  let remainder = totalToDivide % activeSales.length;

  activeSales.forEach(sale => {
    let amount = baseAmount + (remainder > 0 ? 1 : 0);
    remainder--;
    
    // Đảm bảo không chia lố maxCapacity của người đó
    const availableSpace = sale.maxCapacity - sale.currentLeads;
    if (amount > availableSpace) {
      // Nếu lố, chỉ lấy phần dư trả lại để chia cho người khác (ở đây làm đơn giản gán kịch trần)
      amount = availableSpace; 
    }
    distribution[sale.userId] = amount;
  });
};

const resetData = () => {
  leadIds.value = [];
  eligibleSales.value = [];
  Object.keys(distribution).forEach(k => delete distribution[k]);
};

const submitDistribution = async () => {
  if (remainingLeads.value !== 0) return;
  isSubmitting.value = true;
  try {
    // Lọc bỏ những người được giao = 0
    const finalDistribution = {};
    for (const [userId, count] of Object.entries(distribution)) {
      if (count > 0) finalDistribution[userId] = count;
    }

    const payload = {
      leadIds: leadIds.value,
      distribution: finalDistribution
    };

    const success = await store.distributeManualAction(payload);
    if (success) {
      visible.value = false;
      emit('success'); // Báo cho Component cha reload lại bảng Ao chung
    }
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
:deep(.input-error .el-input__wrapper) { background-color: #fff1f2 !important; box-shadow: 0 0 0 1px #fecdd3 inset !important; }
</style>