// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabKpi.vue
<template>
  <div class="py-2 animate-fade-in">
    <!-- TOOLBAR CẤU HÌNH -->
    <div class="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 mb-6 bg-white p-5 rounded-3xl border border-slate-100 shadow-sm">
      <div class="flex flex-col sm:flex-row items-start sm:items-center gap-4 w-full xl:w-auto">
        <div class="flex items-center gap-2.5 font-black text-slate-700 uppercase tracking-widest text-xs">
          <div class="p-2 bg-indigo-50 rounded-lg text-indigo-600"><Calendar class="w-4 h-4" /></div>
          <span>Kỳ giao KPI:</span>
        </div>
        <div class="w-full sm:w-48">
          <el-date-picker v-model="filterKpiValue" type="month" format="MM/YYYY" value-format="MM-YYYY" placeholder="Chọn tháng" :clearable="false" @change="loadKpis" class="w-full custom-date-picker" />
        </div>
      </div>

      <div class="flex flex-col sm:flex-row gap-3 w-full xl:w-auto">
        <el-button type="primary" plain class="!rounded-xl font-bold border-indigo-100 text-indigo-600 w-full sm:w-auto justify-center hover:!bg-indigo-50" @click="showImportKpiModal = true">
          <UploadCloud class="w-4 h-4 mr-2" /> Nạp File Excel
        </el-button>
        <el-button v-if="hasDraftKpis" type="success" class="!rounded-xl font-black shadow-md shadow-emerald-200 w-full sm:w-auto justify-center !bg-emerald-500 !border-none" @click="handleLockKpi" :loading="store.isSubmitting">
          <Lock class="w-4 h-4 mr-2" /> Chốt KPI (Ban Hành)
        </el-button>
      </div>
    </div>

    <!-- MAIN TABLE -->
    <div class="w-full bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden flex flex-col">
      <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '800', fontSize: '12px', textTransform: 'uppercase' }" class="premium-table">
        
        <!-- 🌟 HIỂN THỊ EMAIL (THAY VÌ ID/NAME) -->
        <el-table-column label="Định danh (Email)" min-width="240">
          <template #default="{ row }">
            <div class="flex items-center gap-3 py-1">
              <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-100 to-indigo-50 text-indigo-600 flex items-center justify-center font-black shadow-sm border border-indigo-100">
                {{ row.email ? row.email.charAt(0).toUpperCase() : 'U' }}
              </div>
              <div class="flex flex-col min-w-0">
                <span class="font-bold text-slate-800 text-sm leading-none mb-1.5 truncate" :title="row.email">{{ row.email || 'Chưa cập nhật Email' }}</span>
                <div class="flex items-center gap-1.5">
                  <Hash class="w-3 h-3 text-slate-400" />
                  <span class="text-[11px] font-bold text-slate-500 tracking-wider">Sale ID: {{ row.userId }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Chỉ tiêu Khách chốt" min-width="160">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex items-center gap-2">
              <span class="text-slate-400 line-through text-xs font-medium">{{ getStaffKpi(row.userId)?.targetLeads }}</span>
              <ArrowRight class="w-3 h-3 text-slate-300" />
              <span class="font-black text-amber-500 bg-amber-50 px-2 py-0.5 rounded-md">{{ getStaffKpi(row.userId)?.proposedTargetLeads }}</span>
            </div>
            <span v-else class="font-black text-slate-700">{{ getStaffKpi(row.userId)?.targetLeads || 0 }} <span class="text-xs font-bold text-slate-400">KHÁCH</span></span>
          </template>
        </el-table-column>

        <el-table-column label="Chỉ tiêu Doanh thu" min-width="180">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
              <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1.5">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
              <span class="font-black text-amber-500 text-sm leading-none">{{ formatCurrency(getStaffKpi(row.userId)?.proposedTargetRevenue) }}</span>
            </div>
            <span v-else class="font-black text-emerald-600">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Deadline" min-width="120">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
              <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1.5">{{ formatDate(getStaffKpi(row.userId)?.deadline) }}</span>
              <span class="font-black text-amber-500 text-xs leading-none">{{ formatDate(getStaffKpi(row.userId)?.proposedDeadline) }}</span>
            </div>
            <span v-else class="text-slate-500 font-bold text-xs flex items-center gap-1.5">
              <Clock v-if="getStaffKpi(row.userId)?.deadline" class="w-3 h-3 text-slate-400" />
              {{ formatDate(getStaffKpi(row.userId)?.deadline) || '-' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'LOCKED'" class="bg-emerald-50 text-emerald-600 font-black px-2 py-1 rounded-lg text-[10px] border border-emerald-100 uppercase tracking-widest shadow-sm inline-flex items-center gap-1">
              <ShieldCheck class="w-3 h-3" /> Đã Chốt
            </div>
            <div v-else-if="getStaffKpi(row.userId)?.status === 'DRAFT'" class="bg-slate-100 text-slate-600 font-black px-2 py-1 rounded-lg text-[10px] border border-slate-200 uppercase tracking-widest shadow-sm inline-flex items-center gap-1">
              <FileEdit class="w-3 h-3" /> Bản Nháp
            </div>
            <el-tooltip v-else-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" :content="`Lý do Sale xin sửa: ${getStaffKpi(row.userId)?.reviseReason}`" placement="top">
              <div class="bg-amber-50 text-amber-600 font-black px-2 py-1 rounded-lg text-[10px] border border-amber-100 uppercase tracking-widest shadow-sm inline-flex items-center gap-1 cursor-help">
                <AlertCircle class="w-3 h-3" /> Chờ Duyệt
              </div>
            </el-tooltip>
            <span v-else class="text-[10px] text-slate-400 font-bold uppercase tracking-widest">Chưa giao</span>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col gap-1.5 items-center">
              <span class="text-[9px] text-amber-500 font-black uppercase tracking-widest bg-amber-50 px-2 py-0.5 rounded w-full text-center flex items-center justify-center gap-1">
                <Hourglass class="w-3 h-3" /> Đang đợi Sale
              </span>
              <el-button type="danger" plain class="!rounded-md !text-[10px] !font-black !h-6 !w-full !m-0 border-rose-200 text-rose-500" @click="handleCancelKpiRevision(getStaffKpi(row.userId)?.id)">
                Thu hồi Yêu cầu
              </el-button>
            </div>
            <el-button v-else-if="getStaffKpi(row.userId)?.status === 'LOCKED'" type="primary" plain class="!rounded-xl !bg-indigo-50/50 !border-indigo-100 !text-indigo-600 !font-bold text-xs" @click="openReviseKpiModal(row.userId)">
              <PenTool class="w-3.5 h-3.5 mr-1.5" /> Điều Chỉnh
            </el-button>
            <el-button v-else type="primary" class="!rounded-xl !bg-indigo-600 !border-none !text-white !font-bold text-xs shadow-md shadow-indigo-200" @click="openKpiModal(row.userId)">
              <PlusCircle class="w-3.5 h-3.5 mr-1.5" /> Giao KPI
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- DIALOG: Draft KPI -->
    <el-dialog v-model="showKpiModal" width="450px" class="premium-dialog">
      <template #header>
        <div class="flex items-center gap-2">
          <div class="p-1.5 bg-indigo-100 text-indigo-600 rounded-lg"><Target class="w-5 h-5" /></div>
          <div class="flex flex-col">
            <span class="font-black text-slate-800 text-base">Giao KPI Mới ({{ kpiForm.targetPeriod }})</span>
            <span class="text-[11px] font-bold text-slate-400 lowercase">{{ getStaffEmail(kpiForm.salesId) }}</span>
          </div>
        </div>
      </template>
      <div class="bg-indigo-50/50 border border-indigo-100 text-indigo-700 p-3 rounded-xl text-xs font-medium mb-5 flex gap-2 items-start">
        <Info class="w-4 h-4 shrink-0 mt-0.5" />
        <p>Đây là bản Nháp. Nhân viên sẽ không thấy mục tiêu này cho đến khi bạn bấm nút "Chốt & Ban Hành" ở màn hình chính.</p>
      </div>
      <el-form ref="kpiFormRef" :model="kpiForm" :rules="kpiRules" label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Số Lead Cần Chốt" prop="targetLeads">
            <el-input-number v-model="kpiForm.targetLeads" :min="1" class="w-full custom-input-number" />
          </el-form-item>
          <el-form-item label="Doanh Thu (VNĐ)" prop="targetRevenue">
            <el-input-number v-model="kpiForm.targetRevenue" :min="1000000" :step="1000000" class="w-full custom-input-number" />
          </el-form-item>
        </div>
        <el-form-item label="Thời hạn hoàn thành (Deadline)" prop="deadline" required>
          <el-date-picker v-model="kpiForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" placeholder="Chọn ngày hết hạn" class="w-full custom-date-picker" :disabled-date="disabledPastDates" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showKpiModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleSaveKpi" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6 shadow-md shadow-indigo-200">Lưu Bản Nháp</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Revise KPI -->
    <el-dialog v-model="showReviseKpiModal" width="450px" class="premium-dialog">
      <template #header>
        <div class="flex items-center gap-2 text-rose-600">
          <div class="p-1.5 bg-rose-100 text-rose-600 rounded-lg"><Settings2 class="w-5 h-5" /></div>
          <div class="flex flex-col">
            <span class="font-black text-slate-800 text-base">Điều chỉnh KPI ({{ reviseForm.targetPeriod }})</span>
            <span class="text-[11px] font-bold text-slate-400 lowercase">{{ getStaffEmail(reviseForm.salesId) }}</span>
          </div>
        </div>
      </template>
      <el-alert type="error" :closable="false" class="mb-5 !rounded-xl !bg-rose-50 border border-rose-200">
        <template #title><span class="font-black text-rose-800 text-xs uppercase tracking-widest flex items-center gap-1"><AlertTriangle class="w-3 h-3" /> CẢNH BÁO BẢN GHI ĐÃ KHÓA</span></template>
        <p class="text-xs font-medium text-rose-700 mt-1.5">Việc thay đổi không được áp dụng ngay. Hệ thống sẽ gửi một thông báo Yêu Cầu Duyệt đến thiết bị của Sale.</p>
      </el-alert>
      <el-form :model="reviseForm" label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Số Lead MỚI"><el-input-number v-model="reviseForm.targetLeads" :min="0" class="w-full custom-input-number" /></el-form-item>
          <el-form-item label="Doanh Thu MỚI (VNĐ)"><el-input-number v-model="reviseForm.targetRevenue" :min="0" :step="1000000" class="w-full custom-input-number" /></el-form-item>
        </div>
        <el-form-item label="Hạn chót MỚI (Deadline)" required>
          <el-date-picker v-model="reviseForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="w-full custom-date-picker" :disabled-date="disabledPastDates" />
        </el-form-item>
        <el-form-item label="Lý do điều chỉnh (Bắt buộc)" required>
          <el-input type="textarea" v-model="reviseForm.reason" rows="3" placeholder="VD: Giảm ngân sách quảng cáo..." class="!font-medium" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showReviseKpiModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="danger" @click="submitReviseKpi" :loading="store.isSubmitting" :disabled="!reviseForm.reason || reviseForm.reason.length < 5" class="!rounded-xl font-bold shadow-md shadow-rose-200 px-6">Gửi Yêu Cầu</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Import Excel -->
    <el-dialog v-model="showImportKpiModal" width="800px" class="premium-dialog" @closed="previewKpiData = []">
      <template #header>
        <div class="flex items-center gap-2">
          <div class="p-1.5 bg-indigo-100 text-indigo-600 rounded-lg"><FileSpreadsheet class="w-5 h-5" /></div>
          <span class="font-black text-slate-800 text-base">Nạp KPI hàng loạt từ Excel ({{ filterKpiValue }})</span>
        </div>
      </template>
      <div v-if="previewKpiData.length === 0" class="space-y-5">
        <div class="flex flex-col sm:flex-row justify-between p-4 bg-indigo-50/50 rounded-2xl border border-indigo-100 gap-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center"><DownloadCloud class="w-5 h-5 text-indigo-600" /></div>
            <div>
              <p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p>
              <p class="text-xs text-indigo-500 font-medium">Bấm tải file mẫu chứa sẵn danh sách toàn bộ Sale (kèm Email).</p>
            </div>
          </div>
          <el-button type="primary" plain class="!font-black !rounded-xl !border-indigo-200" @click="downloadKpiTemplate">TẢI FILE MẪU</el-button>
        </div>
        <el-upload drag action="#" :auto-upload="false" :limit="1" :on-change="handleKpiFileChange" accept=".xlsx" class="upload-custom">
          <div class="flex flex-col items-center justify-center p-8 text-slate-400">
             <UploadCloud class="w-12 h-12 mb-3 text-slate-300" />
             <div class="el-upload__text font-bold">Kéo thả file Excel vào đây hoặc <em>nhấp để chọn</em></div>
          </div>
        </el-upload>
      </div>
      <div v-else>
        <div class="flex justify-between items-center mb-3">
          <p class="text-sm font-bold text-slate-800">Xem trước Dữ liệu ({{ previewKpiData.length }} dòng hợp lệ)</p>
          <el-button link type="primary" class="font-bold" @click="previewKpiData = []"><RefreshCcw class="w-3 h-3 mr-1" /> Tải file khác</el-button>
        </div>
        <el-table :data="previewKpiData" max-height="300" border size="small" class="!rounded-xl overflow-hidden shadow-sm">
          <el-table-column label="Sale ID" prop="salesId" width="80" align="center" />
          <el-table-column label="Email Nhân Viên" prop="email" min-width="200">
            <template #default="{ row }"><span class="font-bold text-slate-700">{{ row.email }}</span></template>
          </el-table-column>
          <el-table-column label="Số Lead" prop="targetLeads" width="100" align="center" />
          <el-table-column label="Doanh Thu" width="140" align="right">
            <template #default="{ row }"><span class="font-black text-emerald-600">{{ formatCurrency(row.targetRevenue) }}</span></template>
          </el-table-column>
          <el-table-column label="Deadline" prop="deadline" width="120" align="center" />
        </el-table>
      </div>
      <template #footer v-if="previewKpiData.length > 0">
        <div class="flex justify-end gap-3 mt-4">
          <el-button @click="showImportKpiModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitBulkKpi" :loading="store.isSubmitting" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-md">Xác nhận Nạp (Bản Nháp)</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import dayjs from 'dayjs';
import * as XLSX from 'xlsx';
import { ElMessageBox, ElNotification } from 'element-plus';
import { 
  Calendar, UploadCloud, Lock, Hash, ArrowRight, Clock, 
  ShieldCheck, FileEdit, AlertCircle, Hourglass, PenTool, 
  PlusCircle, Target, Info, Settings2, AlertTriangle, 
  FileSpreadsheet, DownloadCloud, RefreshCcw 
} from 'lucide-vue-next';

const store = useCrmStaffManagerStore();

const filterKpiType = ref('MONTH');
const filterKpiValue = ref(dayjs().format('MM-YYYY'));

const showKpiModal = ref(false);
const currentEditKpiId = ref<number | null>(null);
const kpiFormRef = ref();
const kpiForm = reactive({ salesId: 0, periodType: '', targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '' });

const kpiRules = {
  targetLeads: [{ required: true, message: 'Vui lòng nhập số Lead mục tiêu', trigger: 'blur' }],
  targetRevenue: [{ required: true, message: 'Vui lòng nhập doanh thu mục tiêu', trigger: 'blur' }],
  deadline: [{ required: true, message: 'Bắt buộc chọn hạn chót', trigger: 'change' }]
};

const showReviseKpiModal = ref(false);
const reviseForm = reactive({ id: 0, salesId: 0, targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '', reason: '' });

const showImportKpiModal = ref(false);
const previewKpiData = ref<any[]>([]);

onMounted(() => { loadKpis(); });

const loadKpis = () => { if (filterKpiType.value && filterKpiValue.value) store.fetchKpis(filterKpiType.value, filterKpiValue.value); };
const disabledPastDates = (time: Date) => time.getTime() < Date.now() - 86400000;
const getStaffKpi = (staffId: number) => store.kpiList.find(k => k.salesId === staffId);
const hasDraftKpis = computed(() => store.kpiList.some(k => k.status === 'DRAFT'));
const getStaffEmail = (staffId: number) => { const staff = store.staffList.find(s => s.userId === staffId); return staff ? staff.email : ''; };

const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};
const formatDate = (dateStr?: string) => {
  if (!dateStr) return '';
  const [yyyy, mm, dd] = dateStr.split('-');
  return `${dd}/${mm}/${yyyy}`;
};

const openKpiModal = (staffId: number) => {
  const existingKpi = getStaffKpi(staffId);
  kpiForm.salesId = staffId; kpiForm.periodType = filterKpiType.value; kpiForm.targetPeriod = filterKpiValue.value;
  if (existingKpi) {
    currentEditKpiId.value = existingKpi.id || null;
    kpiForm.targetLeads = existingKpi.targetLeads; kpiForm.targetRevenue = existingKpi.targetRevenue; kpiForm.deadline = existingKpi.deadline || '';
  } else {
    currentEditKpiId.value = null; kpiForm.targetLeads = 0; kpiForm.targetRevenue = 0; kpiForm.deadline = '';
  }
  showKpiModal.value = true;
};

const handleSaveKpi = async () => {
  if (!kpiFormRef.value) return;
  await kpiFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      const success = await store.saveKpi({ id: currentEditKpiId.value || undefined, ...kpiForm });
      if (success) { showKpiModal.value = false; loadKpis(); }
    }
  });
};

const openReviseKpiModal = (staffId: number) => {
  const existingKpi = getStaffKpi(staffId);
  if(!existingKpi || !existingKpi.id) return;
  reviseForm.id = existingKpi.id; reviseForm.salesId = staffId;
  reviseForm.targetPeriod = existingKpi.targetPeriod; reviseForm.targetLeads = existingKpi.targetLeads;
  reviseForm.targetRevenue = existingKpi.targetRevenue; reviseForm.deadline = existingKpi.deadline || ''; reviseForm.reason = ''; 
  showReviseKpiModal.value = true;
};

const submitReviseKpi = async () => {
  const success = await store.reviseKpiAction(reviseForm.id, { 
    targetLeads: reviseForm.targetLeads, targetRevenue: reviseForm.targetRevenue, 
    deadline: reviseForm.deadline, reason: reviseForm.reason 
  });
  if (success) { showReviseKpiModal.value = false; loadKpis(); }
};

const handleLockKpi = () => {
  ElMessageBox.confirm(`Bạn có chắc chắn muốn CHỐT và BAN HÀNH KPI cho kỳ [${filterKpiValue.value}]?`, 'Xác nhận Ban hành', {
    confirmButtonText: 'Chốt & Ban Hành', cancelButtonText: 'Hủy', type: 'success'
  }).then(async () => { await store.lockKpisAction(filterKpiType.value, filterKpiValue.value); }).catch(() => {});
};

const handleCancelKpiRevision = (kpiId?: number) => {
  if (!kpiId) return; 
  ElMessageBox.confirm('Bạn có chắc chắn muốn thu hồi đề xuất thay đổi KPI này?', 'Thu hồi', {
    confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning'
  }).then(async () => { const success = await store.cancelKpiRevisionAction(kpiId); if(success) loadKpis(); }).catch(() => {});
};

// 🌟 FIX EXCEL MẪU: Đổi Name thành Email
const downloadKpiTemplate = () => {
  const defaultDeadline = filterKpiType.value === 'MONTH' ? dayjs(`01-${filterKpiValue.value}`, "DD-MM-YYYY").endOf('month').format('YYYY-MM-DD') : '';
  const rows = [ ["ID Nhân Viên", "Email Nhân Viên", "Số Lead Cần Chốt", "Doanh Thu (VNĐ)", "Hạn Chót (YYYY-MM-DD)"] ];
  store.staffList.forEach(staff => {
    rows.push([staff.userId.toString(), staff.email || 'N/A', "50", "100000000", defaultDeadline]);
  });
  const ws = XLSX.utils.aoa_to_sheet(rows);
  ws['!cols'] = [{ wch: 15 }, { wch: 35 }, { wch: 20 }, { wch: 20 }, { wch: 25 }];
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "KPI_Template");
  XLSX.writeFile(wb, `Mau_Giao_KPI_${filterKpiValue.value}.xlsx`);
};

// 🌟 ĐỌC EXCEL: Lấy cột 2 (index 1) làm Email thay vì Name
const handleKpiFileChange = (file: any) => {
  const reader = new FileReader();
  reader.onload = (e) => {
    const data = new Uint8Array(e.target?.result as ArrayBuffer);
    const workbook = XLSX.read(data, { type: 'array' });
    const sheetName = workbook.SheetNames[0];
    if (!sheetName) { ElNotification({ title: 'Lỗi File', message: 'File Excel rỗng!', type: 'error' }); return; }
    
    const worksheet = workbook.Sheets[sheetName];
    if (!worksheet) {
      ElNotification({ title: 'Lỗi File', message: 'Không tìm thấy sheet dữ liệu trong file Excel!', type: 'error' });
      return;
    }
    const sheetData = XLSX.utils.sheet_to_json(worksheet, { header: 1 });
    const parsedData: any[] = [];
    const errors: string[] = [];

    for (let i = 1; i < sheetData.length; i++) {
      const row: any = sheetData[i];
      if (row.length === 0 || !row[0]) continue; 
      
      const salesId = parseInt(row[0]);
      const targetLeads = parseInt(row[2]);
      const targetRevenue = parseFloat(row[3]);
      
      if (isNaN(salesId)) errors.push(`Dòng ${i + 1}: Thiếu ID nhân viên.`);
      if (isNaN(targetLeads)) errors.push(`Dòng ${i + 1}: Số Lead chưa hợp lệ.`);
      if (isNaN(targetRevenue)) errors.push(`Dòng ${i + 1}: Doanh thu chưa hợp lệ.`);

      parsedData.push({
        salesId: salesId, 
        email: row[1] || 'N/A', // 🌟 Lấy Email
        targetLeads: targetLeads || 0, targetRevenue: targetRevenue || 0,
        deadline: row[4] || ''
      });
    }
    
    if (errors.length > 0) {
      ElNotification({ title: '⚠️ Lỗi dữ liệu Excel', message: errors.join('<br>'), type: 'error', dangerouslyUseHTMLString: true, duration: 0 });
      previewKpiData.value = [];
    } else { previewKpiData.value = parsedData; }
  };
  reader.readAsArrayBuffer(file.raw);
};

const submitBulkKpi = async () => {
  if (previewKpiData.value.length === 0) return;
  const payload = {
    periodType: filterKpiType.value, targetPeriod: filterKpiValue.value,
    items: previewKpiData.value.map(p => ({
      salesId: p.salesId, targetLeads: p.targetLeads, targetRevenue: p.targetRevenue, deadline: p.deadline
    }))
  };
  const success = await store.importBulkKpisAction(payload);
  if (success) { showImportKpiModal.value = false; previewKpiData.value = []; }
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
:deep(.premium-table) { --el-table-border-color: #f1f5f9; border-radius: 16px; overflow: hidden; }
:deep(.premium-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.premium-dialog .el-dialog__header) { padding-top: 24px; font-weight: 900; }
</style>