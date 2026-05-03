<template>
  <div class="py-4 animate-fade-in" v-loading="isLoadingStats || isExporting">
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
      
      <!-- CARD: PHÂN TÍCH KHÁCH RỚT -->
      <div class="bg-slate-50 p-6 rounded-3xl border border-slate-100 shadow-inner flex flex-col justify-between">
        <div>
          <h2 class="text-xl font-black text-slate-800 flex items-center gap-2 mb-2">
            <TrendingDown class="w-6 h-6 text-rose-500" /> Phân tích Khách hàng Thất bại
          </h2>
          <p class="text-sm font-medium text-slate-500 mb-4">Xem thống kê và xuất danh sách khách từ chối, rớt deal.</p>
          <div class="flex flex-col gap-2 mb-6">
            <span class="text-xs font-bold text-slate-600 uppercase tracking-widest">Kỳ báo cáo:</span>
            <el-date-picker
              v-model="lostExportDateRange" type="daterange" range-separator="Đến"
              start-placeholder="Ngày bắt đầu" end-placeholder="Ngày kết thúc"
              format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="w-full custom-date-picker"
              @change="fetchLostStats" 
            />
          </div>
        </div>
        <el-button 
          type="info" class="w-full !rounded-xl !font-black !h-12 shadow-sm border-slate-300"
          :disabled="!lostExportDateRange || lostExportDateRange.length !== 2"
          @click="handleRequestOtp('LOST')" :loading="isRequestingOtp && currentExportAction === 'LOST'"
        >
          <Lock class="w-4 h-4 mr-2" /> GỬI MÃ OTP XUẤT FILE RỚT
        </el-button>
      </div>

      <!-- CARD: ĐỐI SOÁT DOANH THU -->
      <div class="bg-emerald-50/50 p-6 rounded-3xl border border-emerald-100 shadow-inner flex flex-col justify-between">
        <div>
          <h2 class="text-xl font-black text-emerald-800 flex items-center gap-2 mb-2">
            <CircleDollarSign class="w-6 h-6 text-emerald-500" /> Đối soát Doanh Thu (Kế Toán)
          </h2>
          <p class="text-sm font-medium text-emerald-600 mb-4">Xuất file khách chốt thành công kèm Mã giao dịch để dò Sao kê.</p>
          <div class="flex flex-col gap-2 mb-6">
            <span class="text-xs font-bold text-emerald-700 uppercase tracking-widest">Kỳ đối soát:</span>
            <el-date-picker
              v-model="wonExportDateRange" type="daterange" range-separator="Đến"
              start-placeholder="Ngày bắt đầu" end-placeholder="Ngày kết thúc"
              format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="w-full custom-date-picker"
            />
          </div>
        </div>
        <el-button 
          type="success" class="w-full !rounded-xl !bg-emerald-500 !border-none !font-black !h-12 shadow-md shadow-emerald-200"
          :disabled="!wonExportDateRange || wonExportDateRange.length !== 2"
          @click="handleRequestOtp('WON')" :loading="isRequestingOtp && currentExportAction === 'WON'"
        >
          <Lock class="w-4 h-4 mr-2" /> GỬI MÃ OTP XUẤT DOANH THU
        </el-button>
      </div>

    </div>

    <!-- STATS CHART -->
    <div class="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm">
      <h3 class="text-lg font-black text-slate-800 mb-6 border-b border-slate-100 pb-4 flex justify-between items-center">
        <span class="flex items-center gap-2"><BarChart3 class="w-5 h-5 text-indigo-500" /> Top Lý do khách hàng từ chối dịch vụ</span>
        <span v-if="lostStats.length > 0" class="text-sm text-slate-400 font-medium">Cập nhật theo chu kỳ đã chọn ở thẻ "Khách Rớt"</span>
      </h3>
      
      <div v-if="lostStats.length > 0" class="space-y-5">
        <div v-for="(stat, index) in lostStats" :key="stat.reasonId" class="group">
          <div class="flex justify-between items-end mb-1">
            <div class="flex items-center gap-2">
              <span class="text-sm font-black text-slate-400">#{{ index + 1 }}</span>
              <span class="font-bold text-slate-700">{{ stat.reasonName }}</span>
            </div>
            <div class="text-right">
              <span class="font-black text-slate-800">{{ stat.count }}</span>
              <span class="text-xs font-bold text-slate-400 ml-1">khách ({{ stat.percentage }}%)</span>
            </div>
          </div>
          <el-progress 
            :percentage="stat.percentage" :show-text="false" :stroke-width="12" 
            :color="index === 0 ? '#ef4444' : (index === 1 ? '#f97316' : '#cbd5e1')" 
            class="group-hover:opacity-80 transition-opacity"
          />
        </div>
      </div>

      <div v-else class="text-center py-12 flex flex-col items-center">
        <PieChart class="w-16 h-16 text-slate-200 mb-4" />
        <p class="font-bold text-slate-400">{{ (!lostExportDateRange || lostExportDateRange.length === 0) ? 'Vui lòng chọn khoảng thời gian ở trên để xem thống kê.' : 'Không có dữ liệu khách rớt trong khoảng thời gian này.' }}</p>
      </div>
    </div>

    <!-- OTP MODAL -->
    <el-dialog v-model="showOtpModal" :title="currentExportAction === 'WON' ? 'Bảo mật cấp 2 (Kế toán)' : 'Bảo mật cấp 2 (Quản lý)'" width="400px" class="premium-dialog" @closed="otpCode = ''">
      <div class="text-center py-4">
        <div class="w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4" :class="currentExportAction === 'WON' ? 'bg-emerald-50 text-emerald-500' : 'bg-rose-50 text-rose-500'">
          <MessageSquare class="w-8 h-8" />
        </div>
        <p class="font-bold text-slate-800 mb-1">Kiểm tra Email của bạn!</p>
        <p class="text-sm text-slate-500 px-4 mb-6">Chúng tôi vừa gửi mã OTP 6 chữ số để tải file <b :class="currentExportAction === 'WON' ? 'text-emerald-600' : 'text-rose-600'">{{ currentExportAction === 'WON' ? 'Đối soát Doanh thu' : 'Phân tích Khách rớt' }}</b>.</p>
        
        <el-input v-model="otpCode" placeholder="Nhập mã 6 số..." maxlength="6" class="!w-48 !text-center text-2xl tracking-[0.5em] font-black input-otp-custom" :class="currentExportAction === 'WON' ? 'text-emerald-600' : 'text-rose-600'" clearable @keyup.enter="handleVerifyAndExport" />
      </div>
      <template #footer>
        <el-button @click="showOtpModal = false" class="!rounded-xl font-bold w-full mb-2">Hủy bỏ</el-button>
        <el-button :type="currentExportAction === 'WON' ? 'success' : 'danger'" @click="handleVerifyAndExport" :loading="isExporting" :disabled="otpCode.length !== 6" class="!rounded-xl !font-black w-full !ml-0 shadow-md">
          XÁC NHẬN & TẢI XUỐNG
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useAppStore } from '@/stores/app.store';
import { crmLeadService } from '../../../services/crm-lead.service';
import dayjs from 'dayjs';
import * as XLSX from 'xlsx';
import { TrendingDown, CircleDollarSign, Lock, BarChart3, PieChart, MessageSquare } from 'lucide-vue-next';

const appStore = useAppStore();

const lostExportDateRange = ref<string[]>([]);
const wonExportDateRange = ref<string[]>([]);
const currentExportAction = ref<'LOST' | 'WON' | null>(null);

const isRequestingOtp = ref(false);
const isExporting = ref(false);
const showOtpModal = ref(false);
const otpCode = ref('');

const lostStats = ref<any[]>([]);
const isLoadingStats = ref(false);

const fetchLostStats = async () => {
  if (!lostExportDateRange.value || lostExportDateRange.value.length !== 2) { lostStats.value = []; return; }
  isLoadingStats.value = true;
  try {
    const startDate = lostExportDateRange.value[0] + 'T00:00:00';
    const endDate = lostExportDateRange.value[1] + 'T23:59:59';
    const res: any = await crmLeadService.getLostReasonStats({ startDate, endDate });
    lostStats.value = res.result || res.data || [];
  } catch (error) { appStore.notifyError("Lỗi khi tải thống kê rớt khách."); } 
  finally { isLoadingStats.value = false; }
};

const handleRequestOtp = async (actionType: 'LOST' | 'WON') => {
  const dates = actionType === 'LOST' ? lostExportDateRange.value : wonExportDateRange.value;
  if (!dates || dates.length !== 2) return;
  
  currentExportAction.value = actionType;
  isRequestingOtp.value = true;
  try {
    await crmLeadService.requestLostLeadsOtp(); 
    appStore.notifySuccess("Đã gửi mã OTP. Vui lòng kiểm tra màn hình log (DEV) hoặc Email.");
    otpCode.value = '';
    showOtpModal.value = true;
  } catch (error: any) {
    appStore.notifyError(error.response?.data?.message || "Lỗi khi yêu cầu mã OTP");
  } finally {
    isRequestingOtp.value = false;
  }
};

const handleVerifyAndExport = async () => {
  if (otpCode.value.length !== 6) return;

  isExporting.value = true;
  try {
    const isLost = currentExportAction.value === 'LOST';
    const dates = isLost ? lostExportDateRange.value : wonExportDateRange.value;
    const startDate = dates[0] + 'T00:00:00';
    const endDate = dates[1] + 'T23:59:59';

    const apiCall = isLost 
      ? crmLeadService.downloadLostLeads({ startDate, endDate, otp: otpCode.value })
      : crmLeadService.downloadWonLeads({ startDate, endDate, otp: otpCode.value });

    const res: any = await apiCall;
    const data = res.result || res.data;

    if (!data || data.length === 0) {
      appStore.notifyError(isLost ? "Không có khách rớt!" : "Không có khách chốt đơn trong ngày này!");
      showOtpModal.value = false; return;
    }

    let excelData = [];
    if (isLost) {
      excelData = data.map((lead: any, index: number) => ({
        "STT": index + 1,
        "Tên Khách Hàng": lead.studentName || 'Chưa rõ',
        "Số Điện Thoại": lead.phone || 'Chưa rõ',
        "Nguồn Khách": lead.utmSource || 'N/A',
        "Giá trị hụt (VNĐ)": lead.expectedRevenue || 0,
        "Ngày Báo Rớt": dayjs(lead.lostDate).format('DD/MM/YYYY HH:mm'),
        "Người Phụ Trách": lead.assigneeEmail || lead.assigneeName || 'N/A', // 🌟 Ưu tiên xuất kèm Email vào file Excel
        "Lý Do Thất Bại": lead.lostReason || 'Không ghi rõ lý do' 
      }));
    } else {
      excelData = data.map((lead: any, index: number) => ({
        "STT": index + 1,
        "Tên Khách Hàng": lead.studentName || 'Chưa rõ',
        "Số Điện Thoại": lead.phone || 'Chưa rõ',
        "Nguồn Khách": lead.utmSource || 'N/A',
        "Sale Phụ Trách": lead.assigneeEmail || (lead.saleId ? `Sale #${lead.saleId}` : 'N/A'), // 🌟 Ưu tiên Email
        "Doanh Thu Thực Tế (VNĐ)": lead.actualRevenue || 0,
        "Mã Giao Dịch": lead.transactionCode || 'Bỏ qua',
        "Ngày Chốt Đơn": lead.closingDate ? dayjs(lead.closingDate).format('DD/MM/YYYY HH:mm') : 'N/A',
      }));
    }

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    worksheet['!cols'] = [{ wch: 5 }, { wch: 25 }, { wch: 15 }, { wch: 15 }, { wch: 20 }, { wch: 20 }, { wch: 25 }, { wch: 40 }];
    const workbook = XLSX.utils.book_new();
    
    const sheetName = isLost ? "Khach_Rot" : "Doanh_Thu_Chot";
    const fileNamePrefix = isLost ? "Phan_Tich_Khach_Rot" : "Doi_Soat_Doanh_Thu";

    XLSX.utils.book_append_sheet(workbook, worksheet, sheetName);
    XLSX.writeFile(workbook, `${fileNamePrefix}_${dayjs(startDate).format('MM_YYYY')}_Den_${dayjs(endDate).format('MM_YYYY')}.xlsx`);
    appStore.notifySuccess("Xác minh thành công! Đang tải file Excel...");
    showOtpModal.value = false;

  } catch (error: any) {
    appStore.notifyError(error.response?.data?.message || "Sai mã OTP hoặc lỗi lấy dữ liệu.");
  } finally {
    isExporting.value = false;
  }
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
:deep(.input-otp-custom .el-input__inner) { text-align: center; letter-spacing: 0.5em; font-weight: 900; font-size: 1.5rem; }
:deep(.premium-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.premium-dialog .el-dialog__header) { padding-top: 24px; font-weight: 900; }
</style>