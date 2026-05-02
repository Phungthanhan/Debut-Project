// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabKpi.vue
<template>
  <div class="py-4">
    <div class="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 mb-6 bg-slate-50 p-4 rounded-xl border border-slate-100">
      <div class="flex flex-col sm:flex-row items-start sm:items-center gap-3 w-full xl:w-auto">
        <div class="flex items-center gap-2 font-bold text-slate-700">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-indigo-500"><path stroke-linecap="round" stroke-linejoin="round" d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 012.25-2.25h13.5A2.25 2.25 0 0121 7.5v11.25m-18 0A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75m-18 0v-7.5A2.25 2.25 0 015.25 9h13.5A2.25 2.25 0 0121 11.25v7.5m-9-6h.008v.008H12v-.008zM12 15h.008v.008H12V15zm0 2.25h.008v.008H12v-.008zM9.75 15h.008v.008H9.75V15zm0 2.25h.008v.008H9.75v-.008zM7.5 15h.008v.008H7.5V15zm0 2.25h.008v.008H7.5v-.008zm6.75-4.5h.008v.008h-.008v-.008zm0 2.25h.008v.008h-.008V15zm0 2.25h.008v.008h-.008v-.008zm2.25-4.5h.008v.008H16.5v-.008zm0 2.25h.008v.008H16.5V15z" /></svg>
          <span>Chọn Tháng giao KPI:</span>
        </div>
        <div class="w-full sm:w-48">
          <el-date-picker v-model="filterKpiValue" type="month" format="MM/YYYY" value-format="MM-YYYY" placeholder="Chọn tháng" :clearable="false" @change="loadKpis" class="w-full" />
        </div>
      </div>

      <div class="flex flex-col sm:flex-row gap-2 w-full xl:w-auto">
        <el-button type="primary" plain class="!rounded-xl font-bold border-indigo-200 text-indigo-600 w-full sm:w-auto justify-center" @click="showImportKpiModal = true">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-4 h-4 mr-2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
          Nạp File Excel
        </el-button>
        <el-button v-if="hasDraftKpis" type="success" class="!rounded-xl font-bold shadow-md shadow-emerald-200 w-full sm:w-auto justify-center" @click="handleLockKpi" :loading="store.isSubmitting">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-4 h-4 mr-2"><path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" /></svg>
          Chốt KPI (Ban Hành)
        </el-button>
      </div>
    </div>

    <div class="w-full overflow-x-auto rounded-xl border border-slate-100 shadow-sm">
      <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
        <el-table-column label="Nhân viên" min-width="150">
          <template #default="{ row }">
            <span class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Chỉ tiêu Khách chốt" min-width="160">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex items-center gap-1">
              <span class="text-slate-400 line-through text-xs font-medium">{{ getStaffKpi(row.userId)?.targetLeads }}</span>
              <span class="text-slate-300 text-xs">➔</span>
              <span class="font-black text-orange-500">{{ getStaffKpi(row.userId)?.proposedTargetLeads }}</span>
            </div>
            <span v-else class="font-bold text-blue-600">{{ getStaffKpi(row.userId)?.targetLeads || 0 }} khách</span>
          </template>
        </el-table-column>

        <el-table-column label="Chỉ tiêu Doanh thu" min-width="180">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
              <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
              <span class="font-black text-orange-500 text-sm leading-none">{{ formatCurrency(getStaffKpi(row.userId)?.proposedTargetRevenue) }}</span>
            </div>
            <span v-else class="font-bold text-emerald-600">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Deadline" min-width="120">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
              <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1">{{ formatDate(getStaffKpi(row.userId)?.deadline) }}</span>
              <span class="font-black text-orange-500 text-xs leading-none">{{ formatDate(getStaffKpi(row.userId)?.proposedDeadline) }}</span>
            </div>
            <span v-else class="text-slate-500 font-medium">{{ formatDate(getStaffKpi(row.userId)?.deadline) || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <el-tag v-if="getStaffKpi(row.userId)?.status === 'LOCKED'" type="success" effect="dark" class="!rounded-md !border-none !font-bold">ĐÃ CHỐT</el-tag>
            <el-tag v-else-if="getStaffKpi(row.userId)?.status === 'DRAFT'" type="warning" effect="light" class="!rounded-md !border-none !font-bold">BẢN NHÁP</el-tag>
            <el-tooltip v-else-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" :content="`Lý do: ${getStaffKpi(row.userId)?.reviseReason}`" placement="top">
              <el-tag type="danger" effect="light" class="!rounded-md !border-none !font-bold cursor-help">CHỜ DUYỆT SỬA</el-tag>
            </el-tooltip>
            <span v-else class="text-xs text-slate-400 italic">Chưa giao</span>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col gap-1 items-center">
              <span class="text-[10px] text-orange-400 font-bold bg-orange-50 px-2 py-0.5 rounded-md w-full text-center flex items-center justify-center gap-1">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-3 h-3"><path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                Đang chờ
              </span>
              <el-button type="danger" link class="!text-[11px] !font-black !m-0" @click="handleCancelKpiRevision(getStaffKpi(row.userId)?.id)">Hủy Yêu cầu</el-button>
            </div>
            <el-button v-else-if="getStaffKpi(row.userId)?.status === 'LOCKED'" type="danger" text bg class="!rounded-lg !text-xs !font-bold" @click="openReviseKpiModal(row.userId)">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-3.5 h-3.5 mr-1"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.89 1.147l-3.111.933.933-3.11a4.5 4.5 0 011.147-1.89l12.98-12.98z" /></svg>
              Sửa
            </el-button>
            <el-button v-else type="warning" text bg class="!rounded-lg !text-xs !font-bold" @click="openKpiModal(row.userId)">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-3.5 h-3.5 mr-1"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.89 1.147l-3.111.933.933-3.11a4.5 4.5 0 011.147-1.89l12.98-12.98z" /></svg>
              Nhập thủ công
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- DIALOG: Draft KPI -->
    <el-dialog v-model="showKpiModal" width="95%" style="max-width: 450px;" class="!rounded-2xl">
      <template #header="{ titleId, titleClass }">
        <div class="flex items-center gap-2 text-indigo-700">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.89 1.147l-3.111.933.933-3.11a4.5 4.5 0 011.147-1.89l12.98-12.98z" /></svg>
          <span :id="titleId" :class="[titleClass, 'font-bold text-lg']">Nhập Nháp KPI ({{ kpiForm.targetPeriod }})</span>
        </div>
      </template>
      <div class="bg-blue-50 text-blue-700 p-3 rounded-lg text-sm font-medium mb-4">Bạn đang tạo bản nháp KPI cho <b>Nhân viên #{{ kpiForm.salesId }}</b>. Bản nháp này Sale sẽ chưa nhìn thấy.</div>
      <el-form ref="kpiFormRef" :model="kpiForm" :rules="kpiRules" label-position="top">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <el-form-item label="Số Lead Cần Chốt" prop="targetLeads">
            <el-input-number v-model="kpiForm.targetLeads" :min="1" class="w-full" />
          </el-form-item>
          <el-form-item label="Doanh Thu (VNĐ)" prop="targetRevenue">
            <el-input-number v-model="kpiForm.targetRevenue" :min="1000000" :step="1000000" class="w-full" />
          </el-form-item>
        </div>
        <el-form-item label="Thời hạn hoàn thành (Deadline)" prop="deadline" required>
          <el-date-picker v-model="kpiForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" placeholder="Chọn ngày hết hạn" class="w-full" :disabled-date="disabledPastDates" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2 mt-2">
          <el-button @click="showKpiModal = false" class="!rounded-lg">Hủy</el-button>
          <el-button type="primary" @click="handleSaveKpi" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none">Lưu Bản Nháp</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Revise KPI -->
    <el-dialog v-model="showReviseKpiModal" width="95%" style="max-width: 450px;" class="!rounded-2xl">
      <template #header="{ titleId, titleClass }">
        <div class="flex items-center gap-2 text-rose-600">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
          <span :id="titleId" :class="[titleClass, 'font-bold text-lg']">Yêu cầu Điều chỉnh KPI ({{ reviseForm.targetPeriod }})</span>
        </div>
      </template>
      <el-alert type="error" :closable="false" class="mb-4 !rounded-xl !bg-rose-50 border border-rose-200">
        <template #title><span class="font-black text-rose-800 text-sm">Cảnh báo: Bản ghi này đã bị khóa!</span></template>
        <p class="text-xs font-medium text-rose-700 mt-1">Việc thay đổi sẽ không được áp dụng ngay. Một thông báo sẽ được gửi đến Sale để họ xác nhận đồng ý với chỉ tiêu mới này.</p>
      </el-alert>
      <el-form :model="reviseForm" label-position="top">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <el-form-item label="Số Lead MỚI"><el-input-number v-model="reviseForm.targetLeads" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="Doanh Thu MỚI (VNĐ)"><el-input-number v-model="reviseForm.targetRevenue" :min="0" :step="1000000" class="w-full" /></el-form-item>
        </div>
        <el-form-item label="Hạn chót MỚI (Deadline)" required>
          <el-date-picker v-model="reviseForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="w-full" :disabled-date="disabledPastDates" />
        </el-form-item>
        <el-form-item label="Lý do điều chỉnh (Bắt buộc)" required>
          <el-input type="textarea" v-model="reviseForm.reason" rows="3" placeholder="VD: Công ty cắt giảm ngân sách quảng cáo, giảm target xuống..." class="!font-medium" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2 mt-2">
          <el-button @click="showReviseKpiModal = false" class="!rounded-lg">Hủy</el-button>
          <el-button type="danger" @click="submitReviseKpi" :loading="store.isSubmitting" :disabled="!reviseForm.reason || reviseForm.reason.length < 5" class="!rounded-lg font-bold">Gửi Yêu Cầu Cho Sale</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- DIALOG: Import Excel -->
    <el-dialog v-model="showImportKpiModal" width="95%" style="max-width: 800px;" class="!rounded-2xl" @closed="previewKpiData = []">
      <template #header="{ titleId, titleClass }">
        <div class="flex items-center gap-2 text-indigo-700">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
          <span :id="titleId" :class="[titleClass, 'font-bold text-lg']">Nạp KPI từ Excel ({{ filterKpiValue }})</span>
        </div>
      </template>
      <div v-if="previewKpiData.length === 0" class="space-y-4">
        <div class="flex flex-col sm:flex-row items-start sm:items-center justify-between p-4 bg-indigo-50 rounded-2xl border border-indigo-100 gap-4">
          <div class="flex items-center gap-3">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-8 h-8 text-indigo-500 flex-shrink-0"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25zM6.75 12h.008v.008H6.75V12zm0 3h.008v.008H6.75V15zm0 3h.008v.008H6.75v-.008z" /></svg>
            <div>
              <p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p>
              <p class="text-xs text-indigo-500 font-medium">Bấm tải file mẫu chứa sẵn danh sách toàn bộ Sale để điền.</p>
            </div>
          </div>
          <el-button type="primary" plain class="!font-black w-full sm:w-auto" @click="downloadKpiTemplate">TẢI FILE MẪU</el-button>
        </div>
        <el-upload drag action="#" :auto-upload="false" :limit="1" :on-change="handleKpiFileChange" accept=".xlsx" class="w-full">
          <div class="flex flex-col items-center justify-center p-6 text-slate-500">
             <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-10 h-10 mb-2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 16.5V9.75m0 0l3 3m-3-3l-3 3M6.75 19.5a2.25 2.25 0 01-2.25-2.25V6.75A2.25 2.25 0 016.75 4.5h10.5a2.25 2.25 0 012.25 2.25v10.5a2.25 2.25 0 01-2.25 2.25H6.75z" /></svg>
             <div class="el-upload__text">Kéo thả file Excel vào đây hoặc <em>nhấp để chọn</em></div>
          </div>
        </el-upload>
      </div>
      <div v-else>
        <div class="flex justify-between items-center mb-2">
          <p class="text-sm font-bold text-slate-800">Xem trước Dữ liệu ({{ previewKpiData.length }} dòng hợp lệ)</p>
          <el-button link type="primary" @click="previewKpiData = []">Tải file khác</el-button>
        </div>
        <div class="w-full overflow-x-auto">
          <el-table :data="previewKpiData" max-height="300" border size="small" class="!rounded-lg shadow-sm w-full">
            <el-table-column label="Sale ID" prop="salesId" width="80" align="center" />
            <el-table-column label="Tên Nhân Viên" prop="staffName" min-width="150" />
            <el-table-column label="Số Lead" prop="targetLeads" width="100" align="center" />
            <el-table-column label="Doanh Thu" width="120" align="right">
              <template #default="{ row }"><span class="font-bold text-emerald-600">{{ formatCurrency(row.targetRevenue) }}</span></template>
            </el-table-column>
            <el-table-column label="Deadline" prop="deadline" width="120" align="center" />
          </el-table>
        </div>
      </div>
      <template #footer v-if="previewKpiData.length > 0">
        <div class="flex justify-end gap-2 mt-2">
          <el-button @click="showImportKpiModal = false" class="!rounded-lg">Hủy</el-button>
          <el-button type="primary" @click="submitBulkKpi" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none font-bold">Xác nhận Nạp (Lưu Nháp)</el-button>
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
const reviseForm = reactive({ id: 0, targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '', reason: '' });

const showImportKpiModal = ref(false);
const previewKpiData = ref<any[]>([]);

onMounted(() => {
  loadKpis();
});

const loadKpis = () => { if (filterKpiType.value && filterKpiValue.value) store.fetchKpis(filterKpiType.value, filterKpiValue.value); };

const disabledPastDates = (time: Date) => time.getTime() < Date.now() - 86400000;
const getStaffKpi = (staffId: number) => store.kpiList.find(k => k.salesId === staffId);
const hasDraftKpis = computed(() => store.kpiList.some(k => k.status === 'DRAFT'));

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
  reviseForm.id = existingKpi.id;
  reviseForm.targetPeriod = existingKpi.targetPeriod;
  reviseForm.targetLeads = existingKpi.targetLeads;
  reviseForm.targetRevenue = existingKpi.targetRevenue;
  reviseForm.deadline = existingKpi.deadline || '';
  reviseForm.reason = ''; 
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
  ElMessageBox.confirm(`Bạn có chắc chắn muốn CHỐT và BAN HÀNH KPI cho kỳ [${filterKpiValue.value}]? Sau khi chốt, các Sale sẽ thấy được mục tiêu và bạn không thể sửa trực tiếp được nữa.`, 'Xác nhận Ban hành', {
    confirmButtonText: 'Chốt & Ban Hành', cancelButtonText: 'Hủy', type: 'success'
  }).then(async () => {
    await store.lockKpisAction(filterKpiType.value, filterKpiValue.value);
  }).catch(() => {});
};

const handleCancelKpiRevision = (kpiId?: number) => {
  if (!kpiId) return; 
  ElMessageBox.confirm('Bạn có chắc chắn muốn thu hồi đề xuất thay đổi KPI này?', 'Thu hồi', {
    confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning'
  }).then(async () => {
    const success = await store.cancelKpiRevisionAction(kpiId);
    if(success) loadKpis();
  }).catch(() => {});
};

const downloadKpiTemplate = () => {
  const defaultDeadline = filterKpiType.value === 'MONTH' ? dayjs(`01-${filterKpiValue.value}`, "DD-MM-YYYY").endOf('month').format('YYYY-MM-DD') : '';
  const rows = [ ["ID Nhân Viên", "Tên Nhân Viên", "Số Lead Cần Chốt", "Doanh Thu (VNĐ)", "Hạn Chót (YYYY-MM-DD)"] ];
  store.staffList.forEach(staff => {
    rows.push([staff.userId.toString(), staff.staffName || `Nhân viên ${staff.userId}`, "50", "100000000", defaultDeadline]);
  });
  const ws = XLSX.utils.aoa_to_sheet(rows);
  ws['!cols'] = [{ wch: 15 }, { wch: 25 }, { wch: 20 }, { wch: 20 }, { wch: 25 }];
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "KPI_Template");
  XLSX.writeFile(wb, `Mau_Giao_KPI_${filterKpiValue.value}.xlsx`);
};

const handleKpiFileChange = (file: any) => {
  const reader = new FileReader();
  reader.onload = (e) => {
    const data = new Uint8Array(e.target?.result as ArrayBuffer);
    const workbook = XLSX.read(data, { type: 'array' });
    const sheetName = workbook.SheetNames[0];
    
    if (!sheetName) {
      ElNotification({ title: 'Lỗi File', message: 'File Excel rỗng!', type: 'error' });
      return;
    }
    
    const worksheet = workbook.Sheets[sheetName];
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
        salesId: salesId, staffName: row[1],
        targetLeads: targetLeads || 0, targetRevenue: targetRevenue || 0,
        deadline: row[4] || ''
      });
    }
    
    if (errors.length > 0) {
      ElNotification({
        title: '⚠️ Lỗi dữ liệu Excel',
        message: errors.join('<br>'),
        type: 'error',
        dangerouslyUseHTMLString: true,
        duration: 0
      });
      previewKpiData.value = [];
    } else {
      previewKpiData.value = parsedData;
    }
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