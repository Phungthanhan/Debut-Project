<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)]" v-loading="store.isLoading">
    <div class="mb-8">
      <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
        <span class="p-2 bg-indigo-600 text-white rounded-2xl shadow-lg shadow-indigo-200">⚙️</span>
        Cấu hình Hệ thống CRM
      </h1>
      <p class="text-slate-500 mt-2 font-medium ml-1">Định nghĩa luồng vận hành, các bước tư vấn và kịch bản chăm sóc khách hàng</p>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden">
      <el-tabs v-model="activeTab" class="crm-settings-tabs" @tab-change="handleTabChange">
        
        <el-tab-pane name="pipelines">
          <template #label><span class="px-4 py-2 block">🛤️ Luồng Bán Hàng</span></template>
          <div class="p-6">
            <div class="flex justify-between items-center mb-6">
              <p class="text-xs text-slate-400 font-bold uppercase tracking-widest">Danh sách các phễu đang hoạt động</p>
              <el-button type="primary" @click="openModal('pipeline')" class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100">
                ➕ Thêm Pipeline mới
              </el-button>
            </div>
            
            <el-table :data="store.pipelines" class="border border-slate-50 rounded-2xl overflow-hidden">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column label="Tên Luồng Bán Hàng">
                <template #default="{ row }">
                  <span class="font-black text-slate-700">{{ row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.isActive !== false ? 'success' : 'danger'" effect="dark" class="!rounded-lg !font-black !border-none px-3">
                    {{ row.isActive !== false ? 'ĐANG BẬT' : 'ĐÃ TẮT' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="200" align="right">
                <template #default="{ row }">
                  <el-button type="primary" link class="!font-black" @click="openModal('pipeline', row)">SỬA</el-button>
                  <el-button type="danger" link class="!font-black ml-4" @click="confirmDeletePipeline(row)">XÓA</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="stages">
          <template #label><span class="px-4 py-2 block">📑 Bước Tư Vấn</span></template>
          <div class="p-6">
            <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-8 bg-slate-50 p-5 rounded-2xl border border-slate-100">
              <div class="flex items-center gap-4">
                <span class="font-bold text-slate-500 uppercase text-xs tracking-wider">Đang xem Pipeline:</span>
                <el-select v-model="selectedPipelineId" @change="loadStages" class="!w-64">
                  <el-option v-for="p in store.pipelines" :key="p.id" :label="p.name" :value="p.id!" />
                </el-select>
              </div>
              <el-button type="primary" @click="openModal('stage')" :disabled="!selectedPipelineId" class="!rounded-xl !bg-indigo-600 !border-none font-bold">
                ➕ Thêm Bước (Stage)
              </el-button>
            </div>

            <el-table :data="store.stages" class="border border-slate-50 rounded-2xl overflow-hidden">
              <el-table-column label="Thứ tự" width="100" align="center">
                <template #default="{ row }">
                  <div class="w-8 h-8 rounded-xl bg-slate-100 flex items-center justify-center font-black text-slate-500 mx-auto text-xs">
                    {{ row.orderIndex }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="Tên cột Kanban">
                <template #default="{ row }">
                  <div class="flex items-center gap-3">
                    <span class="w-4 h-4 rounded-full shadow-sm border border-white" :style="{ backgroundColor: row.color }"></span>
                    <span class="font-bold text-slate-800">{{ row.name }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="Xác suất (%)" width="150" align="center">
                <template #default="{ row }">
                  <span class="font-black text-amber-500">{{ row.probability }}%</span>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link class="!font-black" @click="openModal('stage', row)">SỬA</el-button>
                </template>
              </el-table-column>
              <template #empty><el-empty description="Vui lòng chọn Pipeline để xem các bước" /></template>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="lostReasons">
          <template #label><span class="px-4 py-2 block">🚫 Lý Do Thất Bại</span></template>
          <div class="p-6">
            <div class="flex justify-end mb-6">
              <el-button type="primary" @click="openModal('lostReason')" class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100">
                ➕ Thêm Lý do mới
              </el-button>
            </div>
            <el-table :data="store.lostReasons" class="border border-slate-50 rounded-2xl overflow-hidden">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="name" label="Nội dung lý do">
                <template #default="{ row }"><span class="font-bold text-slate-700">{{ row.name }}</span></template>
              </el-table-column>
              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.isActive !== false ? 'success' : 'info'" effect="light" class="!rounded-lg !font-black !border-none px-3">
                    {{ row.isActive !== false ? 'HIỂN THỊ' : 'ĐÃ ẨN' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link class="!font-black" @click="openModal('lostReason', row)">SỬA</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="deleteConfirmVisible" title="⚠️ Xác nhận di tản dữ liệu" width="450px" class="!rounded-3xl">
      <div class="py-2">
        <div class="p-4 bg-rose-50 border border-rose-100 rounded-2xl mb-6">
          <p class="text-sm text-rose-600 font-bold leading-relaxed">
            Hệ thống phát hiện luồng <span class="underline font-black">{{ pipelineToDelete?.name }}</span> đang có dữ liệu. 
            Vui lòng chọn một Pipeline khác để tiếp nhận những khách hàng chưa chốt đơn.
          </p>
        </div>

        <el-form label-position="top">
          <el-form-item label="Chọn luồng nhận khách di tản" required>
            <el-select v-model="fallbackPipelineId" class="w-full" placeholder="Chọn Pipeline nhận nuôi...">
              <el-option 
                v-for="p in availableFallbacks" 
                :key="p.id" 
                :label="p.name" 
                :value="p.id" 
              />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="flex gap-3 justify-end">
          <el-button @click="deleteConfirmVisible = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button 
            type="danger" 
            @click="handleFinalDelete" 
            :loading="store.isSubmitting"
            :disabled="!fallbackPipelineId"
            class="!rounded-xl !bg-rose-600 !border-none font-bold px-8"
          >
            Di tản & Xóa vĩnh viễn
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.pipeline" :title="formTitle" width="400px" class="!rounded-2xl">
      <el-form label-position="top">
        <el-form-item label="Tên Luồng Bán Hàng">
          <el-input v-model="pipelineForm.name" placeholder="VD: Bán lẻ, Doanh nghiệp..." class="!rounded-xl" />
        </el-form-item>
        <el-form-item>
          <el-switch v-model="pipelineForm.isActive" active-text="Đang hoạt động" inactive-text="Tạm dừng" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.pipeline = false" class="!rounded-xl">Hủy</el-button>
        <el-button type="primary" @click="handleSavePipeline" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none">Lưu Thay Đổi</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.stage" :title="formTitle" width="500px" class="!rounded-2xl">
      <el-form label-position="top">
        <el-form-item label="Tên cột Kanban">
          <el-input v-model="stageForm.name" placeholder="VD: Mới, Đang tư vấn, Chốt..." />
        </el-form-item>
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Thứ tự hiển thị">
            <el-input-number v-model="stageForm.orderIndex" :min="1" class="w-full" />
          </el-form-item>
          <el-form-item label="Xác suất chốt (%)">
            <el-input-number v-model="stageForm.probability" :min="0" :max="100" class="w-full" />
          </el-form-item>
        </div>
        <el-form-item label="Màu sắc đại diện">
          <div class="flex items-center gap-3">
            <el-color-picker v-model="stageForm.color" :predefine="['#6366f1', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6']" />
            <span class="text-sm font-mono text-slate-500">{{ stageForm.color }}</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.stage = false" class="!rounded-xl">Hủy</el-button>
        <el-button type="primary" @click="handleSaveStage" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none">Lưu Thay Đổi</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.lostReason" :title="formTitle" width="400px" class="!rounded-2xl">
      <el-form label-position="top">
        <el-form-item label="Nội dung lý do">
          <el-input v-model="lostReasonForm.name" placeholder="VD: Khách chê đắt..." />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="lostReasonForm.isActive" label="Cho phép sử dụng trong CRM" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.lostReason = false" class="!rounded-xl">Hủy</el-button>
        <el-button type="primary" @click="handleSaveLostReason" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold">Lưu Lý Do</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { ElMessage, ElMessageBox } from 'element-plus';

const store = useCrmSettingsStore();

// --- STATE QUẢN LÝ ---
const activeTab = ref('pipelines');
const selectedPipelineId = ref<number | null>(null);
const modalStates = reactive({ pipeline: false, stage: false, lostReason: false });
const isEditMode = ref(false);

// --- DI TẢN LOGIC (VÁ LỖ HỔNG 5) ---
const deleteConfirmVisible = ref(false);
const pipelineToDelete = ref<any>(null);
const fallbackPipelineId = ref<number | null>(null);

const availableFallbacks = computed(() => {
  return store.pipelines.filter(p => p.id !== pipelineToDelete.value?.id);
});

const formTitle = computed(() => isEditMode.value ? '✏️ Chỉnh sửa thông tin' : '➕ Thêm mới dữ liệu');

// --- FORMS ---
const pipelineForm = reactive({ id: 0, name: '', isActive: true });
const stageForm = reactive({ id: 0, pipelineId: 0, name: '', color: '#6366f1', orderIndex: 1, probability: 10 });
const lostReasonForm = reactive({ id: 0, name: '', isActive: true });

onMounted(async () => {
  await store.fetchPipelines();
  if (store.pipelines.length > 0) {
    selectedPipelineId.value = store.pipelines[0]!.id!;
  }
});

const handleTabChange = (tabName: any) => {
  if (tabName === 'stages' && selectedPipelineId.value) loadStages();
  if (tabName === 'lostReasons' && store.lostReasons.length === 0) store.fetchLostReasons();
};

const loadStages = () => {
  if (selectedPipelineId.value) store.fetchStages(selectedPipelineId.value);
};

// --- QUY TRÌNH XÓA VÀ DI TẢN ---
const confirmDeletePipeline = (row: any) => {
  if (store.pipelines.length <= 1) {
    return ElMessage.error('Hệ thống phải có ít nhất một luồng hoạt động. Không thể xóa!');
  }
  pipelineToDelete.value = row;
  fallbackPipelineId.value = null;
  deleteConfirmVisible.value = true;
};

const handleFinalDelete = async () => {
  if (!pipelineToDelete.value || !fallbackPipelineId.value) return;

  const success = await store.deletePipelineAction(
    pipelineToDelete.value.id, 
    fallbackPipelineId.value
  );

  if (success) {
    deleteConfirmVisible.value = false;
    pipelineToDelete.value = null;
    if (selectedPipelineId.value === pipelineToDelete.value?.id) {
       selectedPipelineId.value = store.pipelines[0]?.id || null;
    }
  }
};

// --- MỞ MODALS THÔNG THƯỜNG ---
const openModal = (type: 'pipeline' | 'stage' | 'lostReason', data?: any) => {
  isEditMode.value = !!data;
  modalStates[type] = true;

  if (type === 'pipeline') {
    pipelineForm.id = data?.id || 0;
    pipelineForm.name = data?.name || '';
    pipelineForm.isActive = data?.isActive !== false;
  } 
  else if (type === 'stage') {
    stageForm.id = data?.id || 0;
    stageForm.pipelineId = data?.pipelineId || selectedPipelineId.value;
    stageForm.name = data?.name || '';
    stageForm.color = data?.color || '#6366f1';
    stageForm.orderIndex = data?.orderIndex || (store.stages.length + 1);
    stageForm.probability = data?.probability || 10;
  } 
  else if (type === 'lostReason') {
    lostReasonForm.id = data?.id || 0;
    lostReasonForm.name = data?.name || '';
    lostReasonForm.isActive = data?.isActive !== false;
  }
};

// --- HANDLERS LƯU DỮ LIỆU ---
const handleSavePipeline = async () => {
  if (!pipelineForm.name) return ElMessage.warning('Vui lòng nhập tên');
  const payload = { ...pipelineForm, id: pipelineForm.id || undefined };
  if (await store.savePipeline(payload)) modalStates.pipeline = false;
};

const handleSaveStage = async () => {
  if (!stageForm.name) return ElMessage.warning('Vui lòng nhập tên cột');
  const payload = { ...stageForm, id: stageForm.id || undefined };
  if (await store.saveStage(payload)) modalStates.stage = false;
};

const handleSaveLostReason = async () => {
  if (!lostReasonForm.name) return ElMessage.warning('Vui lòng nhập lý do');
  const payload = { ...lostReasonForm, id: lostReasonForm.id || undefined };
  if (await store.saveLostReason(payload)) modalStates.lostReason = false;
};
</script>

<style scoped>
:deep(.crm-settings-tabs .el-tabs__item) {
  font-weight: 800;
  color: #94a3b8;
  text-transform: uppercase;
  font-size: 12px;
  letter-spacing: 0.05em;
  height: 60px;
  line-height: 60px;
}
:deep(.crm-settings-tabs .el-tabs__item.is-active) {
  color: #4f46e5;
}
:deep(.crm-settings-tabs .el-tabs__active-bar) {
  background-color: #4f46e5;
  height: 4px;
  border-radius: 4px 4px 0 0;
}
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f1f5f9;
}
</style>