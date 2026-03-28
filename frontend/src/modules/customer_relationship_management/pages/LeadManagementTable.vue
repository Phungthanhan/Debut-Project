<template>
  <div class="p-6 max-w-[1600px] mx-auto min-h-[calc(100vh-80px)] flex flex-col" v-loading="store.isLoading">
    
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div 
        v-for="pool in store.poolSummaries" :key="pool.pipelineId"
        class="bg-white p-5 rounded-3xl border border-slate-100 shadow-sm hover:shadow-md transition-all cursor-pointer group"
        @click="filterByPool(pool.pipelineId)"
      >
        <div class="flex justify-between items-start mb-2">
          <div class="p-2 bg-indigo-50 text-indigo-600 rounded-xl group-hover:bg-indigo-600 group-hover:text-white transition-colors">
            <span class="text-xl">🏝️</span>
          </div>
          <el-tag type="warning" effect="light" class="!rounded-lg !font-bold !border-none">Ao chung</el-tag>
        </div>
        <h3 class="text-xs font-black text-slate-400 uppercase tracking-widest mb-1">{{ pool.pipelineName }}</h3>
        <div class="flex items-baseline gap-2">
          <span class="text-3xl font-black text-slate-800">{{ pool.unassignedCount }}</span>
          <span class="text-xs font-bold text-slate-400">/ Tổng {{ pool.totalLeads }}</span>
        </div>
      </div>

      <div v-if="store.poolSummaries.length === 0" class="col-span-full py-4 text-center text-slate-400 text-sm italic">
        Đang tải dữ liệu các luồng vận hành...
      </div>
    </div>

    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 shrink-0">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          📇 Quản lý Lead Tổng
        </h1>
        <p class="text-slate-500 mt-1 font-medium">Bể chứa và điều phối dữ liệu khách hàng toàn hệ thống</p>
      </div>
      
      <div class="flex gap-3">
        <el-button 
          size="large" 
          class="!rounded-xl !border-slate-200 !text-slate-600 shadow-sm hover:!bg-slate-50"
          @click="showImportModal = true"
        >
          <span class="mr-2">📥</span> Import Excel
        </el-button>

        <el-button 
          type="primary" 
          size="large" 
          class="!rounded-xl !bg-indigo-600 !border-none shadow-lg shadow-indigo-100 font-bold"
          @click="showCreateModal = true"
        >
          <span class="mr-2">➕</span> Tạo mới
        </el-button>
      </div>
    </div>

    <div class="bg-white p-5 rounded-3xl border border-slate-100 mb-6 shadow-sm shrink-0">
      <div class="flex flex-wrap gap-4 items-center">
        <el-input 
          v-model="filterParams.keyword" 
          placeholder="🔍 Tìm tên, SĐT, Email..." 
          class="!w-72"
          clearable 
          @keyup.enter="handleSearch" 
        />
        
        <el-select v-model="filterParams.pipelineId" placeholder="Tất cả Pipeline" clearable @change="handleSearch" class="!w-48">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>

        <el-select v-model="filterParams.utmSource" placeholder="Nguồn khách (Tất cả)" clearable @change="handleSearch" class="!w-48">
          <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
        </el-select>

        <el-checkbox 
          v-model="onlyPool" 
          label="Chỉ hiện khách vô chủ (Ao chung)" 
          border 
          class="!rounded-xl !h-10 !font-bold !m-0" 
          @change="handleSearch" 
        />

        <div class="ml-auto flex gap-2">
          <el-button @click="resetFilters" class="!rounded-xl font-bold">Đặt lại</el-button>
          <el-button 
            type="primary" 
            @click="handleSearch" 
            class="!rounded-xl !bg-slate-800 !border-none font-black px-8"
          >
            LỌC DỮ LIỆU
          </el-button>
        </div>
      </div>
    </div>

    <div class="bg-white border border-slate-100 rounded-3xl overflow-hidden shadow-sm flex-1 flex flex-col">
      <el-table :data="store.leads" style="width: 100%" class="flex-1 overflow-auto">
        <el-table-column label="Thông tin Khách hàng" min-width="280">
          <template #default="{ row }">
            <div class="flex items-center gap-4 py-1">
              <div class="w-11 h-11 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center font-black shrink-0 border border-indigo-100">
                {{ (row.studentName || 'U').charAt(0).toUpperCase() }}
              </div>
              <div class="min-w-0">
                <p class="font-bold text-slate-800 text-sm truncate" :title="row.studentName">{{ row.studentName || 'Chưa rõ tên' }}</p>
                <p class="text-xs text-slate-400 font-bold mt-0.5 flex items-center gap-1">
                  <span class="text-indigo-400">📞</span> {{ row.phone || 'Không có SĐT' }}
                </p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Tiến độ" width="160">
          <template #default="{ row }">
            <el-tag :type="getStageTagType(row.stageId)" effect="dark" class="!rounded-lg !font-black !px-3 !border-none">
              {{ getStageName(row.stageId) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Phụ trách" width="200">
          <template #default="{ row }">
            <div v-if="row.assignedTo" class="flex items-center gap-2">
              <img :src="`https://ui-avatars.com/api/?name=S${row.assignedTo}&background=random`" class="w-6 h-6 rounded-full" />
              <span class="font-bold text-slate-600 text-xs">Sale ID: #{{ row.assignedTo }}</span>
            </div>
            <el-tag v-else type="warning" class="!bg-orange-50 !text-orange-600 !border-none !font-black !rounded-md">Chưa có chủ</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Doanh thu dự kiến" width="160" align="right">
          <template #default="{ row }">
            <span class="font-black text-slate-700 text-sm">{{ formatCurrency(row.expectedRevenue) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="utmSource" label="Nguồn" width="140" align="center">
          <template #default="{ row }">
            <span class="text-[10px] font-black text-slate-500 bg-slate-100 px-2 py-1 rounded-md uppercase tracking-tighter">
              {{ row.utmSource || 'DIRECT' }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="Thao tác" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button circle @click="openLeadDetail(row.id)" class="!bg-slate-50 !border-none hover:!bg-indigo-50 hover:!text-indigo-600">
              <el-icon><View /></el-icon>
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <div class="py-20 text-center">
            <el-empty description="Không tìm thấy khách hàng nào phù hợp bộ lọc" />
          </div>
        </template>
      </el-table>

      <div class="p-5 border-t border-slate-50 flex justify-between items-center bg-slate-50/30">
        <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-2">
          Tổng cộng: {{ store.totalElements }} khách hàng
        </span>
        <el-pagination
          v-model:current-page="filterParams.page"
          v-model:page-size="filterParams.size"
          :page-sizes="[10, 20, 50]"
          layout="prev, pager, next"
          :total="store.totalElements"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog v-model="showCreateModal" title="➕ Thêm Khách Hàng Mới" width="550px" class="!rounded-3xl" @closed="resetCreateForm">
      <div class="py-2">
        <el-alert
          title="Bạn đang tạo khách thủ công"
          type="info"
          description="Khách hàng này sẽ được đưa vào cột đầu tiên của Luồng chăm sóc bạn chọn."
          show-icon
          :closable="false"
          class="mb-6 !rounded-xl"
        />

        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="1. Họ và Tên" required>
              <el-input v-model="createForm.rawName" placeholder="VD: Nguyễn Văn A..." />
            </el-form-item>
            <el-form-item label="2. Số điện thoại" required>
              <el-input v-model="createForm.rawPhone" placeholder="VD: 0987654321..." />
            </el-form-item>
          </div>

          <el-form-item label="3. Chọn luồng (Pipeline) đổ vào" required>
            <el-select v-model="createForm.pipelineId" class="w-full" placeholder="Chọn Pipeline đích...">
              <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>

          <div class="grid grid-cols-2 gap-4">
             <el-form-item label="4. Dịch vụ quan tâm">
                <el-select v-model="createForm.serviceId" class="w-full" placeholder="Chọn dịch vụ...">
                  <el-option label="Khóa Giao tiếp Cơ bản" :value="1" />
                  <el-option label="Khóa DISC Chuyên sâu" :value="2" />
                  <el-option label="Lộ trình Career Coaching" :value="3" />
                </el-select>
              </el-form-item>

              <el-form-item label="5. Nguồn khách (UTM)" required>
                <el-select v-model="createForm.utmSource" class="w-full" placeholder="Chọn nguồn khách...">
                  <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
                </el-select>
              </el-form-item>
          </div>
        </el-form>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showCreateModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button 
            type="primary" 
            @click="handleCreateLead" 
            :loading="store.isSubmitting"
            :disabled="!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource"
            class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8"
          >
            Xác nhận tạo
          </el-button>
        </div>
      </template>
    </el-dialog>


    <el-dialog 
      v-model="showImportModal" 
      :title="importStep === 1 ? '📥 Bước 1: Tải lên & Phân tích file Excel' : '🔍 Bước 2: Duyệt trùng lặp & Chốt nạp'" 
      :width="importStep === 1 ? '550px' : '900px'" 
      class="!rounded-3xl transition-all duration-300"
      @closed="closeImportModal"
    >
      
      <div v-if="importStep === 1" class="space-y-6">
        <div class="flex items-center justify-between p-4 bg-indigo-50 rounded-2xl border border-indigo-100">
          <div class="flex items-center gap-3">
            <span class="text-2xl">📋</span>
            <div>
              <p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p>
              <p class="text-xs text-indigo-500 font-medium">Hãy dùng file mẫu để tránh lỗi dữ liệu</p>
            </div>
          </div>
          <el-button type="primary" link class="!font-black" @click="downloadTemplate">TẢI FILE MẪU</el-button>
        </div>

        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Pipeline đích (Nơi đổ vào)" required>
              <el-select v-model="importForm.pipelineId" class="w-full" placeholder="Chọn luồng...">
                <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>

            <el-form-item label="Nguồn khách (UTM Source)" required>
              <el-select v-model="importForm.utmSource" class="w-full" placeholder="Lấy từ nguồn nào?">
                <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
              </el-select>
            </el-form-item>
          </div>

          <el-form-item label="Tải file danh sách (.xlsx)" required>
            <el-upload 
              drag 
              action="#" 
              :auto-upload="false" 
              :limit="1" 
              :on-change="handleFileChange" 
              accept=".xlsx"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">Kéo thả file vào đây hoặc <em>nhấp để chọn</em></div>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>

      <div v-else-if="importStep === 2 && analyzeResult" class="py-2 animate-fade-in">
        
        <div class="grid grid-cols-3 gap-4 mb-6">
          <div class="p-4 bg-slate-50 rounded-2xl border border-slate-100">
            <p class="text-[10px] font-black text-slate-400 uppercase">Tổng dòng Excel</p>
            <p class="text-xl font-black text-slate-700">{{ analyzeResult.totalRows }}</p>
          </div>
          <div class="p-4 bg-emerald-50 rounded-2xl border border-emerald-100">
            <p class="text-[10px] font-black text-emerald-400 uppercase">Hợp lệ (Sẵn sàng nạp)</p>
            <p class="text-xl font-black text-emerald-600">{{ analyzeResult.validRows?.length || 0 }}</p>
          </div>
          <div class="p-4 bg-rose-50 rounded-2xl border border-rose-100">
            <p class="text-[10px] font-black text-rose-400 uppercase">Lỗi (Thiếu dữ liệu)</p>
            <p class="text-xl font-black text-rose-600">{{ analyzeResult.errorDetails?.length || 0 }}</p>
          </div>
        </div>

        <div v-if="analyzeResult.conflictRows?.length > 0" class="mb-4">
           <h4 class="font-black text-orange-600 mb-3 flex items-center gap-2">
             <span class="text-xl">⚠️</span> 
             PHÁT HIỆN {{analyzeResult.conflictRows.length}} KHÁCH HÀNG BỊ TRÙNG SĐT
           </h4>
           
           <el-table :data="analyzeResult.conflictRows" max-height="350" border size="small" class="!rounded-xl overflow-hidden shadow-sm">
              <el-table-column label="Dòng" width="60" align="center" prop="rowIndex">
                 <template #default="{row}">
                   <span class="text-xs font-bold text-slate-400">#{{row.rowIndex}}</span>
                 </template>
              </el-table-column>
              
              <el-table-column label="SĐT Trùng" width="110">
                 <template #default="{row}">
                   <span class="font-black text-rose-500">{{row.phone}}</span>
                 </template>
              </el-table-column>
              
              <el-table-column label="Dữ liệu ĐANG CÓ (Hệ thống)">
                 <template #default="{row}">
                   <div class="text-xs font-bold text-slate-700 mb-0.5">{{row.existingName || 'Chưa rõ tên'}}</div>
                   <div class="text-[10px] text-slate-500 bg-slate-100 px-1.5 py-0.5 rounded inline-block">
                      Đang do: <span class="font-bold text-slate-700">{{row.existingSaleId ? 'Sale #' + row.existingSaleId : 'Ao chung'}}</span> quản lý
                   </div>
                 </template>
              </el-table-column>
              
               <el-table-column label="Dữ liệu MỚI EXCEL (Chuẩn bị nạp)">
                 <template #default="{row}">
                   <div class="text-xs font-bold text-indigo-600 mb-0.5">{{row.excelData.rawName}}</div>
                   <div v-if="row.excelData.rawDemand" class="text-[10px] text-indigo-500 truncate" :title="row.excelData.rawDemand">
                      Nhu cầu: {{row.excelData.rawDemand}}
                   </div>
                 </template>
              </el-table-column>

              <el-table-column label="QUYẾT ĐỊNH CỦA BẠN" width="180" fixed="right" align="center">
                 <template #default="{row}">
                    <el-select v-model="conflictDecisions[row.rowIndex]" size="small" class="w-full !font-bold">
                       <el-option label="❌ Bỏ qua dòng này" value="skip" />
                       <el-option label="🔄 Cập nhật đè data" value="overwrite" />
                       <el-option label="➕ Tạo thành Lead mới" value="create" />
                    </el-select>
                 </template>
              </el-table-column>
           </el-table>
        </div>

        <div v-if="analyzeResult.errorDetails?.length" class="text-left mt-4 px-2">
          <p class="text-[10px] font-black text-slate-400 mb-2 uppercase ml-1">Chi tiết các dòng bị lỗi cú pháp / thiếu SĐT:</p>
          <div class="max-h-20 overflow-y-auto bg-slate-50 p-3 rounded-xl border border-slate-100">
            <p v-for="(err, i) in analyzeResult.errorDetails" :key="i" class="text-[11px] text-rose-500 font-medium mb-1">• {{ err }}</p>
          </div>
        </div>
      </div>

      <template #footer>
        <div v-if="importStep === 1" class="flex justify-end gap-3">
          <el-button @click="closeImportModal" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button 
            type="primary" 
            @click="startAnalyze" 
            :loading="store.isSubmitting" 
            :disabled="!importForm.file || !importForm.pipelineId || !importForm.utmSource" 
            class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8"
          >
            Phân tích dữ liệu
          </el-button>
        </div>

        <div v-else-if="importStep === 2" class="flex justify-between items-center w-full">
          <el-button @click="importStep = 1" class="!rounded-xl font-bold">⬅️ Quay lại Sửa File</el-button>
          <el-button 
            type="success" 
            @click="submitConfirm" 
            :loading="store.isSubmitting" 
            class="!rounded-xl !bg-emerald-500 !border-none font-black px-10 shadow-lg shadow-emerald-200 hover:!bg-emerald-600"
          >
            CHỐT & NẠP VÀO DATABASE
          </el-button>
        </div>
      </template>
    </el-dialog>

    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import * as XLSX from 'xlsx';
import { ref, reactive, onMounted } from 'vue';
import { View, UploadFilled } from '@element-plus/icons-vue';
import { useCrmLeadStore } from '../stores/crm-lead.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';

const store = useCrmLeadStore();
const settingsStore = useCrmSettingsStore();
const leadDetailDrawerRef = ref(null);

// UI States
const onlyPool = ref(false);
const showCreateModal = ref(false);
const showImportModal = ref(false);
const dateRange = ref([]);

const filterParams = reactive({
  page: 1, 
  size: 20, 
  keyword: '', 
  utmSource: '', 
  stageId: null as number | null, 
  pipelineId: null as number | null, 
  unassignedOnly: false, 
  fromDate: '', 
  toDate: ''
});

const createForm = reactive({
  studentId: null,
  rawName: '',
  rawPhone: '',
  pipelineId: null as number | null,
  serviceId: null as number | null,
  utmSource: null as string | null
});

// 🌟 UI STATES CHO WIZARD 2 BƯỚC
const importStep = ref(1); 
const analyzeResult = ref<any>(null);
const conflictDecisions = ref<Record<number, string>>({}); // Lưu trữ lựa chọn: { [rowIndex]: 'skip' | 'overwrite' | 'create' }

const importForm = reactive({
  file: null as File | null,
  pipelineId: null as number | null,
  utmSource: null as string | null
});

onMounted(async () => {
  await store.fetchPoolSummaries(); 
  await settingsStore.fetchPipelines(); 
  await settingsStore.fetchLeadSources(); 
  loadData();
});

const loadData = () => {
  filterParams.unassignedOnly = onlyPool.value;
  
  if (dateRange.value?.length === 2) {
    filterParams.fromDate = dateRange.value[0] + 'T00:00:00';
    filterParams.toDate = dateRange.value[1] + 'T23:59:59';
  } else {
    filterParams.fromDate = '';
    filterParams.toDate = '';
  }

  const apiParams = {
    ...filterParams,
    page: filterParams.page - 1
  };

  store.fetchLeads(apiParams);
};

const handleSearch = () => {
  filterParams.page = 1;
  loadData();
};

const resetFilters = () => {
  filterParams.keyword = '';
  filterParams.utmSource = '';
  filterParams.pipelineId = null;
  filterParams.stageId = null;
  onlyPool.value = false;
  dateRange.value = [];
  handleSearch();
};

const filterByPool = (pid: number) => {
  filterParams.pipelineId = pid;
  onlyPool.value = true;
  handleSearch();
};

// --- LOGIC TẠO MỚI THỦ CÔNG ---
const handleCreateLead = async () => {
  if (!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource) return;
  
  const success = await store.createNewLead({ ...createForm });
  if (success) {
    showCreateModal.value = false;
    resetCreateForm();
    loadData(); 
    store.fetchPoolSummaries(); 
  }
};

const resetCreateForm = () => {
  createForm.rawName = '';
  createForm.rawPhone = '';
  createForm.pipelineId = null;
  createForm.serviceId = null;
  createForm.utmSource = null;
};

// --- LOGIC IMPORT EXCEL WIZARD ---
const handleFileChange = (file: any) => {
  importForm.file = file.raw;
};

const downloadTemplate = () => {
  const rows = [
    ["Họ và Tên (*)", "Số điện thoại (*)", "Email", "Trường học / Đơn vị", "Quan tâm khóa nào?", "Ghi chú của Sale/PG"],
    ["Nguyễn Văn A", "0987654321", "nva@gmail.com", "THPT Lê Quý Đôn", "Giao tiếp cơ bản", "Khách khá nhát, đi cùng phụ huynh"],
    ["Trần Thị B", "0912345678", "", "ĐH Ngoại Thương", "Career Coaching", "Quan tâm định hướng việc làm, cần gọi buổi tối"]
  ];

  const ws = XLSX.utils.aoa_to_sheet(rows);
  ws['!cols'] = [{ wch: 25 }, { wch: 20 }, { wch: 25 }, { wch: 30 }, { wch: 25 }, { wch: 50 }];

  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "Mau_Import_Lead");
  XLSX.writeFile(wb, "Mau_Danh_Sach_Khach_Hang.xlsx");
};

// 🌟 BƯỚC 1: Bấm nút Phân tích
const startAnalyze = async () => {
  if (!importForm.file || !importForm.pipelineId || !importForm.utmSource) return;
  
  const res = await store.analyzeImportAction(importForm.file);
  
  if (res) {
    analyzeResult.value = res;
    
    // Đặt mặc định "skip" (Bỏ qua) cho tất cả các ca bị trùng để bảo vệ dữ liệu an toàn
    res.conflictRows?.forEach((row: any) => {
       conflictDecisions.value[row.rowIndex] = 'skip';
    });
    
    importStep.value = 2; // Lật sang Bước 2
  }
};

// 🌟 BƯỚC 2: Bấm nút Chốt nạp
const submitConfirm = async () => {
  // Gói ghém dữ liệu thành Payload chuẩn bị gửi
  const payload = {
    pipelineId: importForm.pipelineId,
    utmSource: importForm.utmSource,
    leadsToCreate: [...(analyzeResult.value.validRows || [])],
    leadsToOverwrite: [] as any[]
  };

  // Quét qua các quyết định của Admin đối với các dòng bị trùng
  analyzeResult.value.conflictRows?.forEach((row: any) => {
     const decision = conflictDecisions.value[row.rowIndex];
     
     if (decision === 'overwrite') {
        payload.leadsToOverwrite.push({ existingLeadId: row.existingLeadId, newData: row.excelData });
     } else if (decision === 'create') {
        payload.leadsToCreate.push(row.excelData);
     }
     // Bỏ qua (skip) thì không nhét vào mảng nào cả
  });

  const success = await store.confirmImportAction(payload);
  if (success) {
    closeImportModal();
    loadData(); 
  }
};

const closeImportModal = () => {
  showImportModal.value = false;
  
  // Đợi 300ms (cho modal đóng hết hiệu ứng) rồi mới reset data để không giật cục giao diện
  setTimeout(() => {
    importStep.value = 1;
    analyzeResult.value = null;
    conflictDecisions.value = {};
    importForm.file = null;
    importForm.pipelineId = null;
    importForm.utmSource = null;
  }, 300);
};

const openLeadDetail = (id: number) => {
  (leadDetailDrawerRef.value as any)?.open(id);
};

// Utils UI
const formatCurrency = (val: number) => {
  if (!val) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const getStageName = (id: number) => {
  const map: any = { 1: 'Mới', 2: 'Đang liên hệ', 3: 'Đang tư vấn', 5: 'Thành công', 6: 'Thất bại' };
  return map[id] || 'Đang xử lý';
};

const getStageTagType = (id: number) => {
  if (id === 5) return 'success';
  if (id === 6) return 'danger';
  return 'primary';
};
</script>

<style scoped>
/* Hiệu ứng Fade In mượt mà cho phần báo cáo */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Tùy chỉnh thanh cuộn cho bảng lỗi và bảng conflict */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

/* Override nhẹ CSS của bảng Element Plus để nó gọn gàng hơn */
:deep(.el-table .cell) {
  line-height: 1.4;
}
</style>