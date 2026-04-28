<template>
  <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4">
    <div>
      <h1 class="text-3xl font-bold text-slate-800 tracking-tight">👥 Quản Lý Đội Sale & KPI</h1>
      <p class="text-slate-500 mt-1">Điều phối khách hàng, phân quyền luồng và thiết lập mục tiêu</p>
    </div>
    
    <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 !border-none shadow-md shadow-indigo-200" @click="showDistributeModal = true">
      <span class="mr-2">🎲</span> Chia Số Tự Động (Ao Chung)
    </el-button>

    <el-dialog v-model="showDistributeModal" title="🎲 Chia Số Tự Động (Auto Distribute)" width="450px" class="!rounded-2xl" @closed="selectedPipelineId = null">
      <div class="bg-indigo-50 border border-indigo-200 text-indigo-700 p-3 rounded-xl text-sm mb-4">
        Hệ thống sẽ vét khách từ "Ao chung" của Luồng bạn chọn và chia đều cho các Sale đang bật ON.
      </div>
      <el-form label-position="top">
        <el-form-item label="Chọn Luồng (Pipeline)" required>
          <el-select v-model="selectedPipelineId" class="w-full" placeholder="Chọn Pipeline...">
            <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDistributeModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="handleConfirmDistribute" :loading="store.isSubmitting" :disabled="!selectedPipelineId" class="!rounded-lg !bg-indigo-600 !border-none">
          Bắt đầu Chia số
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../../../stores/crm-settings.store';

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