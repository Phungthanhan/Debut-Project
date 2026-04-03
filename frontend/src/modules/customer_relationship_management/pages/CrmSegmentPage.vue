<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">🎯 Phân khúc Khách hàng</h1>
        <p class="text-slate-500 font-medium mt-1">Gom nhóm khách hàng tự động để chạy chiến dịch hoặc điều phối.</p>
      </div>
      <el-button type="primary" class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6" @click="openModal(null)">
        + Tạo Phân Khúc Mới
      </el-button>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-4 flex-1">
      <el-table :data="store.segments" v-loading="store.isLoading" class="w-full">
        <el-table-column prop="name" label="Tên Phân Khúc" min-width="250">
          <template #default="scope">
            <p class="font-bold text-slate-800">{{ scope.row.name }}</p>
            <p class="text-xs text-slate-500 line-clamp-1 mt-1">{{ scope.row.description }}</p>
          </template>
        </el-table-column>

        <el-table-column label="Điều kiện lọc" min-width="150">
          <template #default="scope">
            <span class="text-xs font-mono bg-indigo-50 text-indigo-600 px-2 py-1 rounded-md border border-indigo-100">
              {{ Object.keys(scope.row.filtersJson || {}).length }} điều kiện
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="isActive" label="Trạng thái" width="120">
          <template #default="scope">
            <el-switch v-model="scope.row.isActive" @change="toggleStatus(scope.row)" />
          </template>
        </el-table-column>

        <el-table-column fixed="right" width="120" align="right">
          <template #default="scope">
            <el-button circle plain type="primary" @click="openModal(scope.row)" title="Sửa"><i class="el-icon-edit">✏️</i></el-button>
            <el-popconfirm title="Xóa phân khúc này?" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button circle plain type="danger" title="Xóa"><i class="el-icon-delete">🗑️</i></el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="isModalVisible" :title="editId ? 'Sửa Phân Khúc' : 'Tạo Phân Khúc Mới'" width="900px" class="!rounded-3xl custom-dialog" top="5vh" destroy-on-close>
      
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        
        <div class="flex flex-col gap-4">
          <el-form :model="formData" :rules="rules" ref="formRef" label-position="top">
            <el-form-item label="Tên Phân Khúc" prop="name">
              <el-input v-model="formData.name" placeholder="VD: Khách hàng Facebook bỏ quên" class="!rounded-xl" />
            </el-form-item>
            <el-form-item label="Mô tả">
              <el-input type="textarea" v-model="formData.description" placeholder="Ghi chú mục đích dùng bộ lọc..." rows="2" class="!rounded-xl" />
            </el-form-item>

            <div class="bg-slate-50 border border-slate-200 rounded-2xl p-4 mt-2">
              <h3 class="text-sm font-black text-slate-700 mb-3 flex justify-between items-center">
                <span>Bộ lọc điều kiện (AND)</span>
                <el-dropdown trigger="click" @command="addRule">
                  <el-button type="primary" plain size="small" class="!rounded-lg">+ Thêm điều kiện</el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="pipelineId" :disabled="activeFilters.has('pipelineId')">Luồng Kanban</el-dropdown-item>
                      <el-dropdown-item command="stageIds" :disabled="activeFilters.has('stageIds')">Giai đoạn</el-dropdown-item>
                      <el-dropdown-item command="tagIds" :disabled="activeFilters.has('tagIds')">Nhãn (Tags)</el-dropdown-item>
                      <el-dropdown-item command="assignedTo" :disabled="activeFilters.has('assignedTo')">Người phụ trách</el-dropdown-item>
                      <el-dropdown-item command="daysInactive" :disabled="activeFilters.has('daysInactive')">Bỏ quên (Days Inactive)</el-dropdown-item>
                      <el-dropdown-item divided></el-dropdown-item>
                      <el-dropdown-item command="utmSource" :disabled="activeFilters.has('utmSource')">Nguồn khách (Source)</el-dropdown-item>
                      <el-dropdown-item command="dateRange" :disabled="activeFilters.has('dateRange')">Ngày tạo thẻ</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </h3>

              <div v-if="activeFilters.size === 0" class="text-center text-xs text-slate-400 py-4 italic">
                Chưa có điều kiện nào. Tất cả khách hàng sẽ lọt vào lưới.
              </div>

              <div class="space-y-3">
                
                <div v-if="activeFilters.has('utmSource')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Nguồn khách hàng</span>
                    <el-select v-model="filters.utmSource" placeholder="Chọn nguồn khách..." class="w-full" clearable filterable>
                      <el-option v-for="src in masterData.sources" :key="src.code" :label="src.name" :value="src.code" />
                    </el-select>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('utmSource')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('dateRange')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Thời gian tạo thẻ</span>
                    <el-date-picker v-model="filters.dateRange" type="daterange" range-separator="đến" start-placeholder="Từ ngày" end-placeholder="Đến ngày" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="!w-full" />
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('dateRange')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('pipelineId')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Luồng Kanban</span>
                    <el-select v-model="filters.pipelineId" placeholder="Chọn luồng" class="w-full" clearable filterable @change="handlePipelineChange">
                      <el-option v-for="p in masterData.pipelines" :key="p.id" :label="p.name" :value="p.id" />
                    </el-select>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('pipelineId')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('stageIds')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">
                      Giai đoạn Kanban <span v-if="!filters.pipelineId" class="text-red-400 normal-case">(Vui lòng chọn Luồng trước)</span>
                    </span>
                    <el-select v-model="filters.stageIds" multiple placeholder="Có ÍT NHẤT 1 trong các cột" class="w-full" clearable :disabled="!filters.pipelineId">
                      <el-option v-for="s in masterData.stages" :key="s.id" :label="s.name" :value="s.id" />
                    </el-select>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('stageIds')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('tagIds')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Nhãn / Thẻ (Tags)</span>
                    <el-select v-model="filters.tagIds" multiple placeholder="Có ÍT NHẤT 1 trong các thẻ" class="w-full" clearable filterable>
                      <el-option v-for="t in masterData.tags" :key="t.id" :label="t.name" :value="t.id">
                        <span :style="{ color: t.color }" class="font-bold">●</span> {{ t.name }}
                      </el-option>
                    </el-select>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('tagIds')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('assignedTo')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Người phụ trách</span>
                    <el-select v-model="filters.assignedTo" placeholder="Chọn Sale" class="w-full" clearable filterable>
                      <el-option label="-- Khách chưa chia (Trong Ao) --" :value="null" />
                      <el-option v-for="staff in masterData.staffs" :key="staff.userId" :label="staff.fullName || `Nhân viên #${staff.userId}`" :value="staff.userId" />
                    </el-select>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('assignedTo')">✖</el-button>
                </div>

                <div v-if="activeFilters.has('daysInactive')" class="flex items-start gap-2 bg-white p-2 rounded-xl border border-slate-100 shadow-sm">
                  <div class="flex-1">
                    <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1">Số ngày bỏ quên</span>
                    <div class="flex items-center gap-2">
                      <span class="text-sm font-medium">Lớn hơn</span>
                      <el-input-number v-model="filters.daysInactive" :min="1" class="!w-24" />
                      <span class="text-sm font-medium">ngày</span>
                    </div>
                  </div>
                  <el-button type="danger" text circle size="small" @click="removeRule('daysInactive')">✖</el-button>
                </div>

              </div>
            </div>
          </el-form>
        </div>

        <div class="bg-indigo-50/50 rounded-2xl border border-indigo-100 flex flex-col overflow-hidden">
          <div class="p-4 border-b border-indigo-100 bg-white flex justify-between items-center">
            <h3 class="font-black text-indigo-900 flex items-center gap-2">
              <span>👁️</span> Xem trước (Live Preview)
            </h3>
            <el-button type="success" size="small" @click="handlePreview" :loading="store.isPreviewing" class="!rounded-lg font-bold shadow-md shadow-emerald-200">
              Lọc Thử Ngay
            </el-button>
          </div>
          
          <div class="p-4 flex-1 overflow-y-auto max-h-[400px] custom-scrollbar">
            <div v-if="store.previewLeads.length > 0" class="space-y-3">
              <div v-for="lead in store.previewLeads" :key="lead.id" class="bg-white p-3 rounded-xl border border-slate-100 shadow-sm flex justify-between items-center">
                <div>
                  <p class="font-bold text-slate-800 text-sm">{{ lead.name }}</p>
                  <p class="text-[11px] text-slate-500 mt-1">SĐT: {{ lead.phone }}</p>
                </div>
                <el-tag size="small" type="info" class="!rounded-md">ID: {{ lead.id }}</el-tag>
              </div>
              <p class="text-xs text-center text-slate-400 italic mt-4">Hiển thị tối đa 20 khách hàng mẫu.</p>
            </div>
            
            <el-empty v-else-if="!store.isPreviewing" description="Bấm 'Lọc Thử Ngay' để xem kết quả" :image-size="80" />
          </div>
        </div>

      </div>

      <template #footer>
        <span class="flex justify-between w-full">
          <el-switch v-model="formData.isActive" active-text="Kích hoạt phân khúc" />
          <div>
            <el-button @click="isModalVisible = false" class="!rounded-xl !h-10">Hủy</el-button>
            <el-button type="primary" @click="submitForm" :loading="store.isSaving" class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-6 shadow-md">Lưu Phân Khúc</el-button>
          </div>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import { useCrmSegmentStore } from '../stores/crm-segment.store';
import { crmMasterDataService } from '../services/crm-segment.service';
import type { FormInstance, FormRules } from 'element-plus';
import dayjs from 'dayjs';

const store = useCrmSegmentStore();

const isModalVisible = ref(false);
const editId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const formData = ref({ name: '', description: '', isActive: true });

const activeFilters = ref<Set<string>>(new Set());
const filters = reactive<Record<string, any>>({
  pipelineId: null,
  stageIds: [],
  tagIds: [],
  daysInactive: 7,
  assignedTo: undefined,
  utmSource: '',
  dateRange: []
});

// 🌟 CHỨA DỮ LIỆU ĐỔ VÀO DROPDOWN LỌC
const masterData = reactive({
  pipelines: [] as any[],
  stages: [] as any[], // Chỉ chứa stage của Pipeline đang chọn
  tags: [] as any[],
  staffs: [] as any[],
  sources: [] as any[]
});

const rules = ref<FormRules>({
  name: [{ required: true, message: 'Vui lòng nhập tên phân khúc', trigger: 'blur' }]
});

// 🌟 HÀM TẢI DỮ LIỆU THẬT TỪ DATABASE
const fetchMasterData = async () => {
  try {
    const [pipelinesRes, tagsRes, sourcesRes, staffsRes]: any = await Promise.all([
      crmMasterDataService.getPipelines(),
      crmMasterDataService.getTags(),
      crmMasterDataService.getLeadSources(),
      crmMasterDataService.getStaffs()
    ]);

    masterData.pipelines = store.extractData(pipelinesRes, []);
    masterData.tags = store.extractData(tagsRes, []);
    masterData.sources = store.extractData(sourcesRes, []);
    masterData.staffs = store.extractData(staffsRes, []);
  } catch (error) {
    console.error("Lỗi tải Master Data Phân khúc:", error);
  }
};

onMounted(() => {
  store.fetchSegments();
  fetchMasterData(); // Gọi một lần lúc vào trang
});

// 🌟 HÀM CẬP NHẬT STAGE KHI ĐỔI PIPELINE
const handlePipelineChange = async (newPipelineId: number | null) => {
  filters.stageIds = [];
  if (newPipelineId) {
    try {
      const res: any = await crmMasterDataService.getStagesByPipeline(newPipelineId);
      masterData.stages = store.extractData(res, []);
    } catch (e) {
      console.error(e);
    }
  } else {
    masterData.stages = [];
  }
};

const addRule = (command: string) => {
  activeFilters.value.add(command);
};

const removeRule = (command: string) => {
  activeFilters.value.delete(command);
  if (command === 'stageIds' || command === 'tagIds') filters[command] = [];
  else if (command === 'daysInactive') filters[command] = 7;
  else if (command === 'dateRange') filters[command] = [];
  else if (command === 'utmSource') filters[command] = '';
  else filters[command] = null;
};

const buildFiltersJson = () => {
  const json: Record<string, any> = {};
  if (activeFilters.value.has('pipelineId')) json.pipelineId = filters.pipelineId;
  if (activeFilters.value.has('stageIds')) json.stageIds = filters.stageIds;
  if (activeFilters.value.has('tagIds')) json.tagIds = filters.tagIds;
  if (activeFilters.value.has('daysInactive')) json.daysInactive = filters.daysInactive;
  if (activeFilters.value.has('assignedTo')) json.assignedTo = filters.assignedTo;
  if (activeFilters.value.has('utmSource') && filters.utmSource) json.utmSource = filters.utmSource;
  if (activeFilters.value.has('dateRange') && filters.dateRange?.length === 2) json.dateRange = filters.dateRange;
  return json;
};

const openModal = async (row: any = null) => {
  store.previewLeads = []; 
  activeFilters.value.clear();
  masterData.stages = []; // Reset list cột

  if (row) {
    editId.value = row.id;
    formData.value = { name: row.name, description: row.description || '', isActive: row.isActive };
    
    const json = row.filtersJson || {};
    if (json.pipelineId !== undefined) { 
      activeFilters.value.add('pipelineId'); 
      filters.pipelineId = json.pipelineId; 
      await handlePipelineChange(json.pipelineId); // Tải trước danh sách Stage để hiển thị đúng
    }
    if (json.stageIds) { activeFilters.value.add('stageIds'); filters.stageIds = json.stageIds; }
    if (json.tagIds) { activeFilters.value.add('tagIds'); filters.tagIds = json.tagIds; }
    if (json.daysInactive !== undefined) { activeFilters.value.add('daysInactive'); filters.daysInactive = json.daysInactive; }
    if (json.assignedTo !== undefined) { activeFilters.value.add('assignedTo'); filters.assignedTo = json.assignedTo; }
    if (json.utmSource) { activeFilters.value.add('utmSource'); filters.utmSource = json.utmSource; }
    if (json.dateRange) { activeFilters.value.add('dateRange'); filters.dateRange = json.dateRange; }
  } else {
    editId.value = null;
    formData.value = { name: '', description: '', isActive: true };
    filters.pipelineId = null; filters.stageIds = []; filters.tagIds = []; 
    filters.daysInactive = 7; filters.assignedTo = null; filters.utmSource = ''; filters.dateRange = [];
  }
  isModalVisible.value = true;
};

const handlePreview = () => {
  store.previewAction(buildFiltersJson());
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      const payload = { ...formData.value, filtersJson: buildFiltersJson() };
      const success = await store.saveSegmentAction(editId.value, payload);
      if (success) { isModalVisible.value = false; store.fetchSegments(); }
    }
  });
};

const toggleStatus = async (row: any) => {
  await store.saveSegmentAction(row.id, { ...row });
};

const handleDelete = async (id: number) => {
  const success = await store.deleteSegmentAction(id);
  if (success) store.fetchSegments();
};

const formatDateTime = (dateString?: string) => {
  return dateString ? dayjs(dateString).format('DD/MM/YYYY HH:mm') : '';
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>