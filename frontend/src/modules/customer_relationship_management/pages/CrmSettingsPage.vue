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
                  <el-tag :type="row.isActive !== false ? 'success' : 'info'" effect="dark" class="!rounded-lg !font-black !border-none px-3">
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
              <el-table-column label="Tích hợp (Webhook)" min-width="150" align="center">
                <template #default="{ row }">
                  <el-button 
                    plain 
                    size="small" 
                    type="success" 
                    class="!font-bold !rounded-lg"
                    @click="store.copyWebhookAction(row.id, row.webhookToken)"
                  >
                    <i class="el-icon-link mr-1"></i> Copy URL Hứng Data
                  </el-button>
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
                  <div class="w-8 h-8 rounded-xl bg-slate-100 flex items-center justify-center font-black text-slate-500 mx-auto text-xs border border-slate-200">
                    {{ row.orderIndex }}
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column label="Tên cột Kanban" min-width="200">
                <template #default="{ row }">
                  <div class="flex items-center gap-3">
                    <span class="w-4 h-4 rounded-full shadow-sm border border-white" :style="{ backgroundColor: row.color }"></span>
                    <span class="font-bold text-slate-800">{{ row.name }}</span>
                    <el-tag v-if="row.isWonStage" type="success" size="small" effect="plain" class="!rounded-full !border-none !bg-emerald-50 !text-emerald-600 font-bold ml-2 text-[10px]">
                      🏆 THÀNH CÔNG (WON)
                    </el-tag>
                    <el-tag v-if="row.isLostStage" type="danger" size="small" effect="plain" class="!rounded-full !border-none !bg-rose-50 !text-rose-600 font-bold ml-2 text-[10px]">
                      🚫 THẤT BẠI (LOST)
                    </el-tag>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Xác suất chốt (%)" width="150" align="center">
                <template #default="{ row }">
                  <span class="font-black text-amber-500">{{ row.probability || 0 }}%</span>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="160" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link class="!font-black" @click="openModal('stage', row)">SỬA</el-button>
                  <el-button type="danger" link class="!font-black ml-2" @click="handleDeleteStage(row)">XÓA</el-button>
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
              <el-table-column prop="id" label="Mã ID" width="100" align="center">
                <template #default="{ row }"><span class="text-xs font-bold text-slate-400">#{{ row.id }}</span></template>
              </el-table-column>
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

        <el-tab-pane name="tags">
          <template #label><span class="px-4 py-2 block">🏷️ Nhãn (Tags)</span></template>
          <div class="p-6">
            <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-6">
              <p class="text-sm text-slate-500 font-medium">Tạo danh mục Nhãn để Sale có thể đánh dấu, phân loại khách hàng nhanh.</p>
              
              <div class="flex gap-4 w-full sm:w-auto">
                <el-input 
                  v-model="searchTagKeyword" 
                  placeholder="🔍 Tìm kiếm tên nhãn hoặc mã..." 
                  clearable 
                  class="!w-64" 
                />
                <el-button type="primary" @click="openModal('tag')" class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100 whitespace-nowrap">
                  ➕ Thêm Nhãn
                </el-button>
              </div>
            </div>

            <el-table :data="filteredTags" class="border border-slate-50 rounded-2xl overflow-hidden">
              <el-table-column prop="code" label="Mã Code (Hệ thống)" width="150" align="center">
                <template #default="{ row }"><span class="text-xs font-mono font-black text-slate-400 bg-slate-100 px-2 py-1 rounded-md">{{ row.code }}</span></template>
              </el-table-column>
              
              <el-table-column label="Hiển thị thực tế (Giao diện)">
                <template #default="{ row }">
                  <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-md font-black text-xs border" 
                        :style="{ backgroundColor: row.color + '1A', color: row.color, borderColor: row.color + '33' }">
                    <span class="w-2 h-2 rounded-full" :style="{ backgroundColor: row.color }"></span>
                    {{ row.name }}
                  </span>
                </template>
              </el-table-column>

              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-switch 
                    v-model="row.isActive" 
                    inline-prompt active-text="BẬT" inactive-text="TẮT"
                    @change="handleToggleTag(row)" 
                    class="!scale-110"
                  />
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link class="!font-black" @click="openModal('tag', row)">SỬA</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        <el-tab-pane name="auditLogs">
          <template #label><span class="px-4 py-2 block">🛡️ Nhật ký Hệ thống</span></template>
          <div class="p-6 bg-slate-50 min-h-[500px]">
            <CrmAuditLogList />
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
              <el-option v-for="p in availableFallbacks" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="flex gap-3 justify-end">
          <el-button @click="deleteConfirmVisible = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="danger" @click="handleFinalDelete" :loading="store.isSubmitting" :disabled="!fallbackPipelineId" class="!rounded-xl !bg-rose-600 !border-none font-bold px-8">
            Di tản & Xóa vĩnh viễn
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.pipeline" :title="formTitle" width="400px" class="!rounded-3xl">
      <el-form label-position="top">
        <el-form-item label="Tên Luồng Bán Hàng" required>
          <el-input v-model="pipelineForm.name" placeholder="VD: Bán lẻ, Doanh nghiệp..." class="!font-bold" />
        </el-form-item>
        <div class="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex justify-between items-center mt-6">
          <span class="text-sm font-bold text-slate-700">Trạng thái vận hành</span>
          <el-switch v-model="pipelineForm.isActive" active-color="#10b981" inactive-color="#cbd5e1" />
        </div>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.pipeline = false" class="!rounded-xl font-bold">Hủy</el-button>
        <el-button type="primary" @click="handleSavePipeline" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold">Lưu Thay Đổi</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.stage" :title="formTitle" width="500px" class="!rounded-3xl">
      <el-form label-position="top">
        <el-form-item label="Tên cột Kanban" required>
          <el-input v-model="stageForm.name" placeholder="VD: Mới, Đang tư vấn, Chốt..." class="!font-bold" />
        </el-form-item>
        
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Thứ tự hiển thị (Từ Trái -> Phải)" required>
            <el-input-number v-model="stageForm.orderIndex" :min="1" class="w-full" />
          </el-form-item>
          <el-form-item label="Xác suất chốt đơn (%)">
            <el-input-number v-model="stageForm.probability" :min="0" :max="100" class="w-full" />
          </el-form-item>
        </div>

        <el-form-item label="Màu sắc đại diện thẻ">
          <div class="flex items-center gap-3">
            <el-color-picker v-model="stageForm.color" :predefine="['#6366f1', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6']" />
            <span class="text-sm font-mono font-bold text-slate-500 uppercase">{{ stageForm.color }}</span>
          </div>
        </el-form-item>

        <div class="mt-6 border-t border-slate-100 pt-4 space-y-3">
          <p class="text-xs font-black text-slate-400 uppercase tracking-widest mb-2">Đặc tính cột</p>
          
          <el-checkbox v-model="stageForm.isWonStage" border class="w-full !rounded-xl !h-12 !flex !items-center !mr-0 hover:border-emerald-300 transition-colors" :class="{'!bg-emerald-50 !border-emerald-500': stageForm.isWonStage}">
            <span class="font-bold ml-1" :class="stageForm.isWonStage ? 'text-emerald-700' : 'text-slate-600'">🏆 Đây là cột khách CHỐT DEAL THÀNH CÔNG (WON)</span>
          </el-checkbox>

          <el-checkbox v-model="stageForm.isLostStage" border class="w-full !rounded-xl !h-12 !flex !items-center !mr-0 hover:border-rose-300 transition-colors" :class="{'!bg-rose-50 !border-rose-500': stageForm.isLostStage}">
            <span class="font-bold ml-1" :class="stageForm.isLostStage ? 'text-rose-700' : 'text-slate-600'">🚫 Đây là cột khách THẤT BẠI / TỪ CHỐI (LOST)</span>
          </el-checkbox>
        </div>

      </el-form>
      <template #footer>
        <el-button @click="modalStates.stage = false" class="!rounded-xl font-bold">Hủy</el-button>
        <el-button type="primary" @click="handleSaveStage" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold">Lưu Thông Số</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.lostReason" :title="formTitle" width="400px" class="!rounded-3xl">
      <el-form label-position="top">
        <el-form-item label="Nội dung lý do thất bại" required>
          <el-input v-model="lostReasonForm.name" placeholder="VD: Khách chê đắt..." class="!font-bold" />
        </el-form-item>
        <div class="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex justify-between items-center mt-6">
          <span class="text-sm font-bold text-slate-700">Cho phép chọn lý do này</span>
          <el-switch v-model="lostReasonForm.isActive" active-color="#10b981" inactive-color="#cbd5e1" />
        </div>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.lostReason = false" class="!rounded-xl font-bold">Hủy</el-button>
        <el-button type="primary" @click="handleSaveLostReason" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold">Lưu Lý Do</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modalStates.tag" :title="formTitle" width="450px" class="!rounded-3xl">
      <el-form label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Tên hiển thị (Sale thấy)" required>
            <el-input v-model="tagForm.name" placeholder="VD: Khách VIP..." class="!font-bold" />
          </el-form-item>
          <el-form-item label="Mã hệ thống (Code)" required>
            <el-input v-model="tagForm.code" placeholder="VD: VIP..." class="!font-mono uppercase" :disabled="isEditMode" />
          </el-form-item>
        </div>

        <el-form-item label="Màu sắc đại diện nhãn">
          <div class="flex items-center gap-4 bg-slate-50 p-4 rounded-2xl border border-slate-100 w-full">
            <el-color-picker v-model="tagForm.color" :predefine="['#ef4444', '#f97316', '#f59e0b', '#10b981', '#3b82f6', '#6366f1', '#8b5cf6', '#ec4899', '#64748b']" />
            <div class="ml-auto">
              <span class="text-xs font-bold text-slate-400 block mb-1">Xem trước:</span>
              <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-md font-black text-xs border" 
                    :style="{ backgroundColor: tagForm.color + '1A', color: tagForm.color, borderColor: tagForm.color + '33' }">
                <span class="w-2 h-2 rounded-full" :style="{ backgroundColor: tagForm.color }"></span>
                {{ tagForm.name || 'Tên Nhãn' }}
              </span>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalStates.tag = false" class="!rounded-xl font-bold">Hủy</el-button>
        <el-button type="primary" @click="handleSaveTag" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8">Lưu Nhãn</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { ElMessage, ElMessageBox } from 'element-plus';
import CrmAuditLogList from './components/CrmAuditLogList.vue';

const store = useCrmSettingsStore();

// --- STATE QUẢN LÝ ---
const activeTab = ref('pipelines');
const selectedPipelineId = ref<number | null>(null);
const modalStates = reactive({ pipeline: false, stage: false, lostReason: false, tag: false }); 
const isEditMode = ref(false);

// --- TÌM KIẾM NHÃN ---
const searchTagKeyword = ref('');
const filteredTags = computed(() => {
  if (!searchTagKeyword.value) return store.tags;
  const keyword = searchTagKeyword.value.toLowerCase();
  return store.tags.filter(tag => 
    tag.name.toLowerCase().includes(keyword) || 
    tag.code.toLowerCase().includes(keyword)
  );
});

// --- DI TẢN LOGIC ---
const deleteConfirmVisible = ref(false);
const pipelineToDelete = ref<any>(null);
const fallbackPipelineId = ref<number | null>(null);

const availableFallbacks = computed(() => {
  return store.pipelines.filter(p => p.id !== pipelineToDelete.value?.id);
});

const formTitle = computed(() => isEditMode.value ? '✏️ Chỉnh sửa thông tin' : '➕ Thêm mới dữ liệu');

// --- FORMS CHUẨN ---
const pipelineForm = reactive({ id: 0, name: '', isActive: true });
const stageForm = reactive({ id: 0, pipelineId: 0, name: '', color: '#6366f1', orderIndex: 1, probability: 10, isWonStage: false, isLostStage: false });
const lostReasonForm = reactive({ id: 0, name: '', isActive: true });
const tagForm = reactive({ id: 0, code: '', name: '', color: '#ef4444', isActive: true });

// Ràng buộc cờ Won/Lost
watch(() => stageForm.isWonStage, (newVal) => { if (newVal) stageForm.isLostStage = false; });
watch(() => stageForm.isLostStage, (newVal) => { if (newVal) stageForm.isWonStage = false; });

onMounted(async () => {
  await store.fetchPipelines();
  if (store.pipelines.length > 0) {
    selectedPipelineId.value = store.pipelines[0]!.id!;
  }
});

const handleTabChange = (tabName: any) => {
  if (tabName === 'stages' && selectedPipelineId.value) loadStages();
  if (tabName === 'lostReasons' && store.lostReasons.length === 0) store.fetchLostReasons();
  if (tabName === 'tags' && store.tags.length === 0) store.fetchAllTags(); 
};

const loadStages = () => {
  if (selectedPipelineId.value) store.fetchStages(selectedPipelineId.value);
};

// --- LOGIC XÓA PIPELINE THÔNG MINH ---
const confirmDeletePipeline = async (row: any) => {
  if (store.pipelines.length <= 1) {
    return ElMessage.error('Hệ thống phải có ít nhất một luồng hoạt động. Không thể xóa!');
  }
  
  pipelineToDelete.value = row;
  fallbackPipelineId.value = null;

  // Gọi hàm đếm số lượng Lead trước khi quyết định
  const leadCount = await store.countLeadsInPipelineAction(row.id);

  if (leadCount > 0) {
    deleteConfirmVisible.value = true;
  } else {
    ElMessageBox.confirm(
      `Luồng "${row.name}" hiện đang không có khách hàng nào. Bạn có chắc chắn muốn xóa vĩnh viễn không?`, 
      'Xác nhận xóa', 
      { type: 'warning', confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy' }
    ).then(async () => {
      const success = await store.deletePipelineAction(row.id); 
      if (success) {
         if (selectedPipelineId.value === row.id) {
           selectedPipelineId.value = store.pipelines[0]?.id || null;
         }
         pipelineToDelete.value = null;
      }
    }).catch(() => {});
  }
};

const handleFinalDelete = async () => {
  if (!pipelineToDelete.value || !fallbackPipelineId.value) return;
  const success = await store.deletePipelineAction(pipelineToDelete.value.id, fallbackPipelineId.value);
  if (success) {
    deleteConfirmVisible.value = false;
    if (selectedPipelineId.value === pipelineToDelete.value?.id) {
       selectedPipelineId.value = store.pipelines[0]?.id || null;
    }
    pipelineToDelete.value = null;
  }
};

// --- LOGIC XÓA CỘT (STAGE) ---
const handleDeleteStage = (row: any) => {
  ElMessageBox.confirm(
    `Bạn có chắc chắn muốn xóa bước "${row.name}"?`, 
    'Cảnh báo', 
    { type: 'error', confirmButtonText: 'Xóa', cancelButtonText: 'Hủy' }
  ).then(() => {
    store.deleteStageAction(row.id, row.pipelineId);
  }).catch(() => {});
};

const openModal = (type: 'pipeline' | 'stage' | 'lostReason' | 'tag', data?: any) => {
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
    stageForm.isWonStage = data?.isWonStage || false;
    stageForm.isLostStage = data?.isLostStage || false;
  } 
  else if (type === 'lostReason') {
    lostReasonForm.id = data?.id || 0;
    lostReasonForm.name = data?.name || '';
    lostReasonForm.isActive = data?.isActive !== false;
  }
  else if (type === 'tag') {
    tagForm.id = data?.id || 0;
    tagForm.code = data?.code || '';
    tagForm.name = data?.name || '';
    tagForm.color = data?.color || '#ef4444';
    tagForm.isActive = data?.isActive !== false;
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

const handleSaveTag = async () => {
  if (!tagForm.name || !tagForm.code) return ElMessage.warning('Vui lòng điền đủ Tên và Mã Code');
  const payload = { ...tagForm, id: tagForm.id || undefined };
  if (await store.saveTagAction(payload)) modalStates.tag = false;
};

const handleToggleTag = async (row: any) => {
  const success = await store.toggleTagStatusAction(row.id);
  if (!success) row.isActive = !row.isActive;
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
:deep(.crm-settings-tabs .el-tabs__item.is-active) { color: #4f46e5; }
:deep(.crm-settings-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 4px; border-radius: 4px 4px 0 0; }
:deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: #f1f5f9; }
</style>