<template>
  <div class="py-4 flex flex-col h-full animate-fade-in" v-loading="store.isLoading">
    <!-- POOL SUMMARIES -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div 
        v-for="pool in store.poolSummaries" :key="pool.pipelineId"
        class="bg-white p-5 rounded-3xl border border-slate-100 shadow-sm hover:shadow-md transition-all cursor-pointer group"
        @click="filterByPool(pool.pipelineId)"
      >
        <div class="flex justify-between items-start mb-2">
          <div class="p-2.5 bg-indigo-50 text-indigo-600 rounded-xl group-hover:bg-indigo-600 group-hover:text-white transition-colors">
            <Layers class="w-5 h-5" />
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

    <!-- HEADER & ACTIONS -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 shrink-0">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <div class="p-2 bg-gradient-to-br from-indigo-600 to-indigo-500 text-white rounded-xl shadow-md">
            <Users class="w-6 h-6" />
          </div>
          Quản lý Lead Tổng
        </h1>
        <p class="text-slate-500 mt-1 font-medium ml-12">Bể chứa và điều phối dữ liệu khách hàng toàn hệ thống</p>
      </div>
      
      <div class="flex gap-3">
        <el-button size="large" class="!rounded-xl !border-slate-200 !text-slate-600 shadow-sm hover:!bg-slate-50 font-bold" @click="showImportModal = true">
          <Import class="w-4 h-4 mr-2" /> Import Excel
        </el-button>
        <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 !border-none shadow-lg shadow-indigo-200 font-bold" @click="showCreateModal = true">
          <Plus class="w-4 h-4 mr-2" /> Tạo mới
        </el-button>
      </div>
    </div>

    <!-- FILTERS -->
    <div class="bg-white p-5 rounded-3xl border border-slate-100 mb-6 shadow-sm shrink-0">
      <div class="flex flex-wrap gap-4 items-center">
        <el-input v-model="filterParams.keyword" placeholder="Tìm tên, SĐT, Email..." class="!w-72 custom-input" clearable @keyup.enter="handleSearch">
          <template #prefix><Search class="w-4 h-4 text-slate-400" /></template>
        </el-input>
        
        <el-select v-model="filterParams.pipelineId" placeholder="Tất cả Pipeline" clearable @change="handleSearch" class="!w-48">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>

        <el-select v-model="filterParams.utmSource" placeholder="Nguồn khách (Tất cả)" clearable @change="handleSearch" class="!w-48">
          <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
        </el-select>

        <el-checkbox v-model="onlyPool" label="Chỉ hiện khách vô chủ (Ao chung)" border class="!rounded-xl !h-10 !font-bold !m-0" @change="handleSearch" />

        <div class="ml-auto flex gap-2">
          <el-button @click="resetFilters" class="!rounded-xl font-bold">Đặt lại</el-button>
          <el-button type="primary" @click="handleSearch" class="!rounded-xl !bg-slate-800 !border-none font-black px-8">LỌC DỮ LIỆU</el-button>
        </div>
      </div>
    </div>

    <!-- BULK ACTIONS -->
    <div v-if="selectedLeads.length > 0" class="bg-indigo-50 border border-indigo-200 p-3 rounded-2xl mb-4 flex justify-between items-center animate-fade-in shrink-0">
      <span class="text-sm font-bold text-indigo-800 ml-2">Đã chọn: <span class="text-lg">{{ selectedLeads.length }}</span> khách hàng</span>
      <div class="flex gap-2">
        <el-button type="primary" @click="showMovePipelineModal = true" class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-200">
          <ArrowLeftRight class="w-4 h-4 mr-2" /> Chuyển sang Bể khác
        </el-button>
        <el-button v-if="onlyPool && filterParams.pipelineId" type="warning" @click="openManualDistributeModal" class="!rounded-xl !bg-orange-500 !border-none font-black shadow-md shadow-orange-200 text-white">
          <Target class="w-4 h-4 mr-2" /> Phát Bài Thủ Công ({{ selectedLeads.length }})
        </el-button>
        <el-button v-if="onlyPool && filterParams.pipelineId" type="success" @click="showAutoDistributeModal = true" class="!rounded-xl !bg-emerald-500 !border-none font-black shadow-md shadow-emerald-200">
          <Dices class="w-4 h-4 mr-2" /> Vét Ao & Chia Đều
        </el-button>
      </div>
    </div>

    <!-- MAIN TABLE -->
    <div class="bg-white border border-slate-100 rounded-3xl overflow-hidden shadow-sm flex-1 flex flex-col">
      <el-table :data="store.leads" style="width: 100%" class="flex-1 overflow-auto" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="Thông tin Khách hàng" min-width="280">
          <template #default="{ row }">
            <div class="flex items-center gap-4 py-1">
              <div class="w-11 h-11 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center font-black shrink-0 border border-indigo-100">
                {{ (row.studentName || 'U').charAt(0).toUpperCase() }}
              </div>
              <div class="min-w-0">
                <p class="font-bold text-slate-800 text-sm truncate" :title="row.studentName">{{ row.studentName || 'Chưa rõ tên' }}</p>
                <p class="text-xs text-slate-400 font-bold mt-0.5 flex items-center gap-1.5">
                  <Phone class="w-3 h-3 text-indigo-400" /> {{ row.phone || 'Không có SĐT' }}
                </p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Tình trạng" width="160" align="center">
          <template #default="{ row }">
            <div v-if="isWon(row.stageId)" class="bg-emerald-50 text-emerald-600 font-black px-2 py-1.5 rounded-lg text-[10px] border border-emerald-100 uppercase tracking-widest flex items-center justify-center gap-1">
              <Trophy class="w-3 h-3" /> Thành công
            </div>
            <div v-else-if="isLost(row.stageId)" class="bg-rose-50 text-rose-600 font-black px-2 py-1.5 rounded-lg text-[10px] border border-rose-100 uppercase tracking-widest flex items-center justify-center gap-1">
              <Ban class="w-3 h-3" /> Thất bại
            </div>
            <div v-else-if="!row.assignedTo" class="bg-amber-50 text-amber-600 font-black px-2 py-1.5 rounded-lg text-[10px] border border-amber-100 uppercase tracking-widest flex items-center justify-center gap-1">
              <Inbox class="w-3 h-3" /> Chưa chăm
            </div>
            <div v-else class="bg-indigo-50 text-indigo-600 font-black px-2 py-1.5 rounded-lg text-[10px] border border-indigo-100 uppercase tracking-widest flex items-center justify-center gap-1">
              <Flame class="w-3 h-3" /> Đang chăm sóc
            </div>
          </template>
        </el-table-column>

        <!-- 🌟 HIỂN THỊ EMAIL Ở CỘT PHỤ TRÁCH -->
        <el-table-column label="Phụ trách" width="220">
          <template #default="{ row }">
            <div v-if="row.assignedTo" class="flex items-center gap-2">
              <img :src="`https://ui-avatars.com/api/?name=${row.assigneeEmail || 'S'}&background=random`" class="w-8 h-8 rounded-lg shadow-sm" />
              <div class="flex flex-col min-w-0">
                <span class="font-bold text-slate-700 text-xs truncate" :title="row.assigneeEmail">{{ row.assigneeEmail || row.assigneeName || `Sale #${row.assignedTo}` }}</span>
                <span class="text-[10px] text-slate-400 font-bold">ID: #{{ row.assignedTo }}</span>
              </div>
            </div>
            <el-tag v-else type="warning" class="!bg-orange-50 !text-orange-600 !border-none !font-black !rounded-md uppercase tracking-wider text-[10px]">Chưa có chủ</el-tag>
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
            <el-button circle @click="openLeadDetail(row.id)" class="!bg-slate-50 !border-none hover:!bg-indigo-50 hover:!text-indigo-600 transition-colors">
              <Eye class="w-4 h-4" />
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <div class="py-20 text-center">
            <el-empty description="Không tìm thấy khách hàng nào phù hợp bộ lọc" />
          </div>
        </template>
      </el-table>

      <!-- PAGINATION -->
      <div class="p-5 border-t border-slate-50 flex justify-between items-center bg-slate-50/30">
        <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-2">Tổng cộng: {{ store.totalElements }} khách hàng</span>
        <el-pagination
          v-model:current-page="filterParams.page" v-model:page-size="filterParams.size"
          :page-sizes="[10, 20, 50, 100]" :pager-count="5" layout="total, sizes, prev, pager, next, jumper"
          :total="store.totalElements || 0" @current-change="loadData" @size-change="handleSizeChange" background
        />
      </div>
    </div>

    <!-- ================= MODALS ================= -->
    <el-dialog v-model="showCreateModal" title="Thêm Khách Hàng Mới" width="550px" class="premium-dialog" @closed="resetCreateForm">
      <div class="py-2">
        <el-alert title="Bạn đang tạo khách thủ công" type="info" description="Khách hàng này sẽ được đưa vào cột đầu tiên của Luồng chăm sóc bạn chọn." show-icon :closable="false" class="mb-6 !rounded-xl" />
        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="1. Họ và Tên" required><el-input v-model="createForm.rawName" placeholder="VD: Nguyễn Văn A..." /></el-form-item>
            <el-form-item label="2. Số điện thoại" required><el-input v-model="createForm.rawPhone" placeholder="VD: 0987654321..." /></el-form-item>
          </div>
          <el-form-item label="3. Chọn luồng (Pipeline) đổ vào" required>
            <el-select v-model="createForm.pipelineId" class="w-full" placeholder="Chọn Pipeline đích..."><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select>
          </el-form-item>
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="4. Dịch vụ quan tâm / Nhu cầu"><el-input v-model="createForm.rawDemand" placeholder="VD: Khóa DISC..." clearable /></el-form-item>
            <el-form-item label="5. Nguồn khách (UTM)" required><el-select v-model="createForm.utmSource" class="w-full" placeholder="Chọn nguồn khách..."><el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" /></el-select></el-form-item>
          </div>
        </el-form>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showCreateModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleCreateLead" :loading="store.isSubmitting" :disabled="!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8">Xác nhận tạo</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showMovePipelineModal" title="Chuyển Bể (Cross-Pipeline Transfer)" width="450px" class="premium-dialog" @closed="targetPipelineId = null">
        <div class="mb-4 text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">Bạn đang chuyển <b class="text-indigo-600">{{ selectedLeads.length }}</b> khách hàng sang một luồng khác. Khách sẽ được tự động đưa về <b class="text-rose-500">cột đầu tiên (Ao chung)</b> của luồng mới để Sale chia nhau nhận lại.</div>
        <el-form label-position="top"><el-form-item label="Chọn Luồng (Pipeline) đích" required><el-select v-model="targetPipelineId" class="w-full" placeholder="Chọn Pipeline..."><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item></el-form>
        <template #footer>
          <div class="flex justify-end gap-3">
            <el-button @click="showMovePipelineModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
            <el-button type="primary" @click="confirmMovePipeline" :loading="store.isSubmitting" :disabled="!targetPipelineId" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6">Xác nhận Chuyển</el-button>
          </div>
        </template>
    </el-dialog>

    <el-dialog v-model="showImportModal" :title="importStep === 1 ? 'Bước 1: Tải lên & Phân tích file Excel' : 'Bước 2: Duyệt trùng lặp & Chốt nạp'" :width="importStep === 1 ? '550px' : '900px'" class="premium-dialog transition-all duration-300" @closed="closeImportModal">
        <div v-if="importStep === 1" class="space-y-6">
        <div class="flex items-center justify-between p-4 bg-indigo-50 rounded-2xl border border-indigo-100">
          <div class="flex items-center gap-3">
            <ClipboardList class="w-8 h-8 text-indigo-500" />
            <div><p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p></div>
          </div>
          <el-button type="primary" link class="!font-black flex items-center gap-1" @click="downloadTemplate"><Download class="w-4 h-4" /> TẢI FILE MẪU</el-button>
        </div>
        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Pipeline đích" required><el-select v-model="importForm.pipelineId" class="w-full"><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
            <el-form-item label="Nguồn khách" required><el-select v-model="importForm.utmSource" class="w-full"><el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" /></el-select></el-form-item>
          </div>
          <el-form-item label="Tải file (.xlsx)" required>
            <el-upload drag action="#" :auto-upload="false" :limit="1" :on-change="handleFileChange" accept=".xlsx" class="upload-custom">
              <UploadCloud class="w-10 h-10 text-slate-400 mx-auto mb-2" />
              <div class="el-upload__text font-bold text-slate-500">Kéo thả file vào đây</div>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <div v-else-if="importStep === 2 && analyzeResult" class="py-2 animate-fade-in">
        <div class="grid grid-cols-3 gap-4 mb-6">
          <div class="p-4 bg-slate-50 rounded-2xl"><p class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Tổng dòng</p><p class="text-xl font-black text-slate-700">{{ analyzeResult.totalRows }}</p></div>
          <div class="p-4 bg-emerald-50 rounded-2xl"><p class="text-[10px] font-black text-emerald-400 uppercase tracking-widest">Hợp lệ</p><p class="text-xl font-black text-emerald-600">{{ analyzeResult.validRows?.length || 0 }}</p></div>
          <div class="p-4 bg-rose-50 rounded-2xl"><p class="text-[10px] font-black text-rose-400 uppercase tracking-widest">Lỗi / Trùng lặp</p><p class="text-xl font-black text-rose-600">{{ analyzeResult.conflictRows?.length || 0 }}</p></div>
        </div>
        <div v-if="analyzeResult.conflictRows?.length > 0" class="mb-4">
           <el-table :data="analyzeResult.conflictRows" max-height="350" border size="small" class="!rounded-xl overflow-hidden shadow-sm">
              <el-table-column label="Dòng" width="60" prop="rowIndex" align="center"></el-table-column>
              <el-table-column label="SĐT Trùng" width="110"><template #default="{row}"><span class="font-black text-rose-500">{{row.phone}}</span></template></el-table-column>
              <el-table-column label="Dữ liệu ĐANG CÓ"><template #default="{row}"><div class="text-xs font-bold">{{row.existingName}}</div></template></el-table-column>
              <el-table-column label="Dữ liệu MỚI EXCEL"><template #default="{row}"><div class="text-xs font-bold text-indigo-600">{{row.excelData.rawName}}</div></template></el-table-column>
              <el-table-column label="QUYẾT ĐỊNH" width="160" fixed="right"><template #default="{row}">
                <el-select v-model="conflictDecisions[row.rowIndex]" size="small" class="w-full">
                  <el-option label="❌ Bỏ qua" value="skip" />
                  <el-option label="🔄 Ghi đè" value="overwrite" />
                  <el-option label="➕ Tạo mới" value="create" />
                </el-select>
              </template></el-table-column>
           </el-table>
        </div>
      </div>
      <template #footer>
        <div v-if="importStep === 1" class="flex justify-end gap-3"><el-button @click="closeImportModal" class="!rounded-xl font-bold">Hủy bỏ</el-button><el-button type="primary" @click="startAnalyze" :loading="store.isSubmitting" :disabled="!importForm.file || !importForm.pipelineId || !importForm.utmSource" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8">Phân tích</el-button></div>
        <div v-else-if="importStep === 2" class="flex justify-between w-full"><el-button @click="importStep = 1" class="!rounded-xl font-bold">Quay lại</el-button><el-button type="success" @click="submitConfirm" :loading="store.isSubmitting" class="!rounded-xl !bg-emerald-500 !border-none font-black px-10">CHỐT & NẠP</el-button></div>
      </template>
    </el-dialog>

    <el-dialog v-model="showAutoDistributeModal" title="Vét Ao & Chia Số Tự Động" width="450px" class="premium-dialog">
      <div class="text-center py-4">
        <div class="bg-emerald-50 w-20 h-20 rounded-full flex items-center justify-center mx-auto mb-4">
          <Dices class="w-10 h-10 text-emerald-500" />
        </div>
        <h3 class="text-lg font-black text-slate-800 mb-2">
          Bạn chuẩn bị xả trạm Luồng <span class="text-indigo-600">{{ getPipelineName(filterParams.pipelineId) }}</span>
        </h3>
        <p class="text-sm text-slate-500 px-4 mb-4">Hệ thống sẽ vét toàn bộ khách hàng đang bơ vơ trong Ao chung của luồng này và tự động chia đều cho các Sale đang bật ON (nhưng chưa đầy sức chứa).</p>
      </div>
      <template #footer>
        <div class="flex justify-between">
          <el-button @click="showAutoDistributeModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="success" @click="handleAutoDistribute" :loading="isDistributing" class="!rounded-xl !bg-emerald-500 !border-none font-black px-8 shadow-md">BẮT ĐẦU CHIA SỐ</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Components Con -->
    <ManualDistributeModal ref="manualDistributeModalRef" @success="handleManualDistributeSuccess" />
    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useCrmLeadStore } from '../../../stores/crm-lead.store';
import { useCrmSettingsStore } from '../../../stores/crm-settings.store';
import { useAppStore } from '@/stores/app.store';
import { crmSettingService } from '../../../services/crm-settings.service';
import { crmLeadService } from '../../../services/crm-lead.service';
import { 
  Layers, Users, Import, Plus, Search, ArrowLeftRight, Target, 
  Dices, Trophy, Ban, Inbox, Flame, Phone, Eye, UploadCloud, 
  ClipboardList, Download
} from 'lucide-vue-next';
import CrmLeadDetailDrawer from '../CrmLeadDetailDrawer.vue';
import ManualDistributeModal from '../ManualDistributeModal.vue';

const store = useCrmLeadStore();
const settingsStore = useCrmSettingsStore();
const appStore = useAppStore();

const leadDetailDrawerRef = ref<any>(null);
const manualDistributeModalRef = ref<any>(null);

const onlyPool = ref(false);
const showCreateModal = ref(false);
const showImportModal = ref(false);
const showMovePipelineModal = ref(false);
const showAutoDistributeModal = ref(false);
const isDistributing = ref(false);
const targetPipelineId = ref<number | null>(null);

const filterParams = reactive({ page: 1, size: 20, keyword: '', utmSource: '', stageId: null as number | null, pipelineId: null as number | null, unassignedOnly: false, fromDate: '', toDate: '' });
const createForm = reactive({ studentId: null, rawName: '', rawPhone: '', pipelineId: null as number | null, rawDemand: null as string | null, utmSource: null as string | null });
const importStep = ref(1);
const analyzeResult = ref<any>(null);
const conflictDecisions = ref<Record<number, string>>({});
const importForm = reactive({ file: null as File | null, pipelineId: null as number | null, utmSource: null as string | null });
const selectedLeads = ref<any[]>([]);
const globalStages = ref<any[]>([]);

onMounted(async () => {
  await store.fetchPoolSummaries(); 
  await settingsStore.fetchPipelines(); 
  await settingsStore.fetchLeadSources(); 
  for (const p of settingsStore.pipelines) {
    try {
      const res: any = await crmSettingService.getStages(p.id!); 
      globalStages.value.push(...(res.result || res.data || []));
    } catch (error) {}
  }
  loadData();
});

const isWon = (stageId: number) => { const s = globalStages.value.find(x => x.id === stageId); return s ? s.isWonStage : false; };
const isLost = (stageId: number) => { const s = globalStages.value.find(x => x.id === stageId); return s ? s.isLostStage : false; };

const loadData = () => {
  filterParams.unassignedOnly = onlyPool.value;
  store.fetchLeads({ ...filterParams, page: filterParams.page - 1 });
};

const handleSearch = () => { filterParams.page = 1; loadData(); };
const resetFilters = () => { filterParams.keyword = ''; filterParams.utmSource = ''; filterParams.pipelineId = null; filterParams.stageId = null; onlyPool.value = false; handleSearch(); };
const filterByPool = (pid: number) => { filterParams.pipelineId = pid; onlyPool.value = true; handleSearch(); };
const handleSelectionChange = (val: any[]) => { selectedLeads.value = val; };

const openManualDistributeModal = () => {
  if (!filterParams.pipelineId) { appStore.notifyError("Vui lòng chọn 1 Pipeline cụ thể trên bộ lọc trước khi Phát bài."); return; }
  const leadIds = selectedLeads.value.map((l: any) => l.id);
  manualDistributeModalRef.value?.open(leadIds, filterParams.pipelineId);
};

const handleManualDistributeSuccess = () => {
  selectedLeads.value = []; loadData(); store.fetchPoolSummaries(); 
};

const confirmMovePipeline = async () => {
  if (!targetPipelineId.value || selectedLeads.value.length === 0) return;
  const success = await store.moveLeadsPipelineAction(targetPipelineId.value, selectedLeads.value.map(l => l.id));
  if (success) { showMovePipelineModal.value = false; selectedLeads.value = []; loadData(); }
};

const handleCreateLead = async () => {
  if (!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource) return;
  const success = await store.createNewLead({ ...createForm });
  if (success) { showCreateModal.value = false; resetCreateForm(); loadData(); store.fetchPoolSummaries(); }
};
const resetCreateForm = () => { createForm.rawName = ''; createForm.rawPhone = ''; createForm.pipelineId = null; createForm.rawDemand = null; createForm.utmSource = null; };

const handleFileChange = (file: any) => { importForm.file = file.raw; };
const downloadTemplate = async () => {
  try {
    const response: any = await crmLeadService.downloadImportTemplate();
    const url = window.URL.createObjectURL(new Blob([response]));
    const link = document.createElement('a'); link.href = url; link.setAttribute('download', 'Template_Import_Lead.xlsx');
    document.body.appendChild(link); link.click(); document.body.removeChild(link); window.URL.revokeObjectURL(url);
  } catch (error) { appStore.notifyError("Lỗi khi tải file Excel mẫu từ hệ thống!"); }
};

const startAnalyze = async () => {
  if (!importForm.file || !importForm.pipelineId || !importForm.utmSource) return;
  const result = await store.analyzeImportAction(importForm.file);
  if (result) {
    analyzeResult.value = result;
    conflictDecisions.value = {};
    if (result.conflictRows && result.conflictRows.length > 0) {
      result.conflictRows.forEach((row: any) => { conflictDecisions.value[row.rowIndex] = 'skip'; });
    }
    importStep.value = 2; 
  }
};

const submitConfirm = async () => {
  const leadsToCreate: any[] = []; const leadsToOverwrite: any[] = [];
  if (analyzeResult.value?.validRows) leadsToCreate.push(...analyzeResult.value.validRows);
  if (analyzeResult.value?.conflictRows && analyzeResult.value.conflictRows.length > 0) {
    analyzeResult.value.conflictRows.forEach((row: any) => {
      const decision = conflictDecisions.value[row.rowIndex];
      if (decision === 'create') leadsToCreate.push(row.excelData);
      else if (decision === 'overwrite') leadsToOverwrite.push({ existingLeadId: row.existingId || row.existingLeadId || row.id, newData: row.excelData });
    });
  }
  const payload = { pipelineId: importForm.pipelineId, utmSource: importForm.utmSource, leadsToCreate: leadsToCreate.length > 0 ? leadsToCreate : null, leadsToOverwrite: leadsToOverwrite.length > 0 ? leadsToOverwrite : null };
  const success = await store.confirmImportAction(payload);
  if (success) { closeImportModal(); loadData(); store.fetchPoolSummaries(); }
};
const closeImportModal = () => { showImportModal.value = false; setTimeout(() => { importStep.value = 1; analyzeResult.value = null; conflictDecisions.value = {}; importForm.file = null; importForm.pipelineId = null; importForm.utmSource = null; }, 300); };

const openLeadDetail = (id: number) => { leadDetailDrawerRef.value?.open(id); };
const formatCurrency = (val: number) => { if (!val) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val); };
const getPipelineName = (pid: number | null) => { if (!pid) return ''; const p = settingsStore.pipelines.find(x => x.id === pid); return p ? p.name : ''; };

const handleAutoDistribute = async () => {
  if (!filterParams.pipelineId) return;
  isDistributing.value = true;
  try {
    const res: any = await crmLeadService.distributeAuto(filterParams.pipelineId);
    appStore.notifySuccess(typeof (res.result || res.data || res) === 'string' ? (res.result || res.data || res) : 'Đã chia số tự động thành công!');
    showAutoDistributeModal.value = false; selectedLeads.value = []; loadData(); store.fetchPoolSummaries(); 
  } catch (error: any) { appStore.notifyError(error.response?.data?.message || 'Lỗi khi chia số tự động'); } 
  finally { isDistributing.value = false; }
};

const handleSizeChange = (newSize: number) => { filterParams.size = newSize; filterParams.page = 1; loadData(); };
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
:deep(.premium-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.premium-dialog .el-dialog__header) { padding-top: 24px; font-weight: 900; }
</style>