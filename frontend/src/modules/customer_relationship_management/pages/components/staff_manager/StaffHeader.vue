// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/StaffHeader.vue
<template>
  <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 gap-4">
    <div>
      <h1 class="text-3xl font-black text-slate-900 tracking-tight flex items-center gap-3">
        <div class="p-2.5 bg-gradient-to-br from-indigo-600 to-indigo-500 text-white rounded-xl shadow-lg shadow-indigo-200/50 flex items-center justify-center">
          <Users2 class="w-6 h-6" stroke-width="2.5" />
        </div>
        Quản Lý Đội Sale & KPI
      </h1>
      <p class="text-slate-500 font-medium mt-1 ml-14">
        Điều phối khách hàng, phân quyền luồng và thiết lập mục tiêu chiến dịch
      </p>
    </div>
    
    <el-button type="primary" size="large" class="!h-12 !rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-200 transition-all transform hover:-translate-y-0.5" @click="showDistributeModal = true">
      <Dices class="w-5 h-5 mr-2" /> Chia Số Tự Động (Ao Chung)
    </el-button>

    <!-- Modal Chia Số -->
    <el-dialog v-model="showDistributeModal" title="Chia Số Tự Động (Auto Distribute)" width="450px" class="premium-dialog" @closed="selectedPipelineId = null">
      <div class="bg-indigo-50/50 border border-indigo-100 text-indigo-700 p-4 rounded-2xl flex gap-3 items-start mb-6">
        <Info class="w-5 h-5 shrink-0 mt-0.5" />
        <p class="text-sm leading-relaxed font-medium">Hệ thống sẽ vét khách từ <b>"Ao chung"</b> của Luồng bạn chọn và chia đều cho các Sale đang ở trạng thái <b>Bật (ON)</b> nhận số.</p>
      </div>
      <el-form label-position="top">
        <el-form-item label="Chọn Luồng (Pipeline) cần vét khách" required>
          <el-select v-model="selectedPipelineId" class="w-full custom-select" placeholder="Chọn Pipeline...">
            <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 justify-end">
          <el-button @click="showDistributeModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleConfirmDistribute" :loading="store.isSubmitting" :disabled="!selectedPipelineId" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6">
            <Zap class="w-4 h-4 mr-2" /> Bắt đầu Chia số
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../../../stores/crm-settings.store';
import { Users2, Dices, Info, Zap } from 'lucide-vue-next';

const store = useCrmStaffManagerStore();
const settingsStore = useCrmSettingsStore();

const showDistributeModal = ref(false);
const selectedPipelineId = ref<number | null>(null);

const handleConfirmDistribute = async () => {
  if (!selectedPipelineId.value) return;
  const success = await store.triggerAutoDistribute(selectedPipelineId.value);
  if (success) showDistributeModal.value = false;
};
</script>