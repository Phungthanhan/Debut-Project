// frontend/src/modules/coaching_group/pages/WithdrawalManagerPage.vue
<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    <div class="mb-8">
      <div class="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 mb-6">
        <div>
          <h1 class="text-2xl font-black text-gray-900 tracking-tight flex items-center gap-2">
            <el-icon class="text-indigo-600"><Money /></el-icon> Quản Trị Tài Chính & Rút Tiền
          </h1>
          <p class="text-gray-500 text-sm mt-1 font-medium">Phê duyệt rút tiền và giám sát an toàn tài chính (Maker - Checker).</p>
        </div>
        
        <div class="flex flex-wrap gap-2">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="tới"
            start-placeholder="Từ ngày"
            end-placeholder="Đến ngày"
            size="default"
            class="!w-64 shadow-sm"
            :shortcuts="dateShortcuts"
          />
          <BaseButton variant="warning" @click="handleExport">
            <el-icon class="mr-2"><Download /></el-icon> XUẤT EXCEL
          </BaseButton>
          <BaseButton variant="secondary" @click="openAuditLogs">
            <el-icon class="mr-2"><Memo /></el-icon> NHẬT KÝ HỆ THỐNG
          </BaseButton>
          <BaseButton variant="outline" size="icon" @click="loadData">
            <el-icon class="hover:rotate-180 transition-transform duration-500"><Refresh /></el-icon>
          </BaseButton>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default">
          <div class="w-12 h-12 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><Clock /></el-icon>
          </div>
          <div class="flex-1">
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Chờ xử lý</div>
            <div class="text-2xl font-black text-gray-800">{{ stats.pendingCount }}</div>
          </div>
        </BaseCard>
        
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default">
          <div class="w-12 h-12 rounded-full bg-rose-50 text-rose-500 flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><Money /></el-icon>
          </div>
          <div class="flex-1">
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng tiền chờ chi</div>
            <div class="text-2xl font-black text-rose-600">{{ formatCurrency(stats.pendingAmount) }}</div>
          </div>
        </BaseCard>
        
        <BaseCard class="p-5 flex flex-row items-center gap-4 hover:shadow-md transition-shadow cursor-default border-l-4 border-l-emerald-500">
          <div class="w-12 h-12 rounded-full bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0">
            <el-icon class="text-2xl"><CircleCheckFilled /></el-icon>
          </div>
          <div class="flex-1">
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Đã giải ngân</div>
            <div class="text-2xl font-black text-gray-800">{{ formatCurrency(stats.totalApprovedAmount) }}</div>
          </div>
        </BaseCard>
      </div>
    </div>

    <BaseCard class="p-0 border-gray-200 mb-4 overflow-hidden shadow-never">
      <div class="p-5 border-b border-gray-100 bg-white">
        <el-radio-group v-model="filterStatus" @change="loadData" size="default">
          <el-radio-button value="PENDING">Chờ NV xử lý</el-radio-button>
          <el-radio-button value="PENDING_MANAGER">Chờ Sếp duyệt</el-radio-button>
          <el-radio-button value="APPROVED">Đã chuyển</el-radio-button>
          <el-radio-button value="REJECTED">Từ chối</el-radio-button>
        </el-radio-group>
      </div>

      <el-table :data="store.withdrawals" v-loading="store.loadingFinance" style="width: 100%" :header-cell-style="{background:'#f8fafc', color:'#4b5563', fontWeight:'bold'}">
        <el-table-column label="Yêu cầu" width="160">
          <template #default="{ row }">
            <div class="font-bold text-gray-800 text-sm">#REQ-{{ row.withdraw_id }}</div>
            <div class="text-[10px] text-gray-400 mt-1 font-medium">{{ formatDate(row.created_at) }}</div>
          </template>
        </el-table-column>
        
        <el-table-column label="Người rút / Cảnh báo" min-width="260">
          <template #default="{ row }"> 
            <div class="flex items-start gap-3">
              <BaseAvatar :name="row.full_name" size="md" class="mt-1" />
              <div class="flex flex-col">
                <div class="flex items-center gap-1">
                  <span class="font-bold text-gray-900 text-sm">{{ row.full_name }}</span>
                  <el-tooltip content="Soi ví (Kiểm tra an toàn)" placement="top">
                    <BaseButton variant="ghost" size="icon" class="w-6 h-6 text-indigo-600" @click="openUserHistory(row)">
                      <el-icon><Search /></el-icon>
                    </BaseButton>
                  </el-tooltip>
                </div>
                <span class="text-[10px] text-gray-400 font-mono mb-1.5">User ID: {{ row.user_id }}</span>

                <div v-if="row.fraud_flags && row.fraud_flags.length > 0" class="flex flex-col gap-1 mt-1">
                  <el-tooltip v-for="(flag, index) in row.fraud_flags" :key="index" :content="flag" placement="right" effect="dark">
                    <div class="flex items-center gap-1 text-[10px] font-bold text-rose-600 bg-rose-50 border border-rose-200 px-1.5 py-0.5 rounded shadow-sm w-fit cursor-help">
                      <el-icon><WarningFilled /></el-icon>
                      {{ flag.includes('RÚT SIÊU TỐC') ? 'RÚT NHANH BẤT THƯỜNG' : (flag.includes('CLONE') ? 'TRÙNG STK' : 'SỐ DƯ ẢO') }}
                    </div>
                  </el-tooltip>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Số tiền rút" width="180" align="right">
          <template #default="{ row }">
            <div class="font-black text-lg text-rose-600 tracking-tight">{{ formatCurrency(row.amount) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Thụ hưởng" min-width="280">
          <template #default="{ row }">
            <div class="bg-gray-50 p-2.5 rounded-xl border border-gray-100 group">
              <div class="flex justify-between items-center mb-1">
                <BaseBadge variant="secondary" size="sm" class="uppercase">{{ row.bank_name }}</BaseBadge>
                <BaseButton variant="ghost" size="sm" class="text-indigo-600" @click="copyToClipboard(row.account_number)">
                  <el-icon class="mr-1"><DocumentCopy /></el-icon> Copy
                </BaseButton>
              </div>
              <div class="text-base font-mono font-bold text-gray-700 tracking-wider">{{ row.account_number }}</div>
              <div class="text-[10px] font-bold text-gray-400 uppercase mt-0.5">{{ row.account_name }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="220" align="right" fixed="right">
          <template #default="{ row }">
            
            <div v-if="row.status === 'PENDING'" class="flex justify-end gap-2">
              <BaseButton v-permission="'COACHING_FINANCE_MANAGE'" v-if="row.amount >= 5000000" variant="warning" size="sm" @click="handleAction(row, 'propose')">Trình Sếp</BaseButton>
              <BaseButton v-permission="'COACHING_FINANCE_MANAGE'" v-else variant="success" size="sm" @click="handleAction(row, 'approve')">Duyệt thẳng</BaseButton>
              <BaseButton v-permission="'COACHING_FINANCE_MANAGE'" variant="outline" class="text-rose-600 hover:bg-rose-50 border-rose-200" size="sm" @click="handleAction(row, 'reject')">Hủy</BaseButton>
            </div>
            
            <div v-else-if="row.status === 'PENDING_MANAGER'" class="flex justify-end gap-2">
              <BaseButton v-permission="'COACHING_FINANCE_APPROVE_HIGH_VALUE'" variant="success" size="sm" @click="handleAction(row, 'manager-approve')">Sếp Duyệt</BaseButton>
              <BaseButton v-permission="'COACHING_FINANCE_APPROVE_HIGH_VALUE'" variant="outline" class="text-rose-600 hover:bg-rose-50 border-rose-200" size="sm" @click="handleAction(row, 'reject')">Hủy</BaseButton>
            </div>
            
            <div v-else class="text-[11px] text-gray-400 italic px-2 font-medium">
              {{ row.admin_note || 'Đã xử lý xong' }}
            </div>
            
          </template>
        </el-table-column>
      </el-table>
    </BaseCard>

    <el-drawer v-model="historyDrawer" size="550px" destroy-on-close>
      <template #header>
        <div class="flex items-center gap-2 text-lg font-bold text-gray-800">
          <el-icon class="text-indigo-600"><Monitor /></el-icon> Kiểm tra an toàn: {{ inspectingUser?.full_name || 'Học viên' }}
        </div>
      </template>
      <div v-loading="loadingHistory" class="px-2 h-full flex flex-col">
        <template v-if="userWalletView">
          <div class="bg-gradient-to-r from-indigo-600 to-blue-600 p-6 rounded-2xl text-white mb-6 shadow-lg shadow-indigo-100">
            <div class="text-xs font-bold opacity-80 uppercase tracking-widest">Số dư khả dụng hiện tại</div>
            <div class="text-4xl font-black mt-1">{{ formatCurrency(userWalletView.currentBalance || 0) }}</div>
          </div>
          <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2"><el-icon><List /></el-icon> Lịch sử giao dịch gần nhất</h3>
          <div class="flex-1 overflow-y-auto space-y-3 custom-scrollbar pr-2">
            <div v-for="tx in userWalletView.transactions" :key="tx.id" class="p-4 bg-white border border-gray-100 rounded-xl flex justify-between items-center border-l-4 transition-all hover:shadow-md" :class="tx.amount > 0 ? 'border-l-emerald-500' : 'border-l-rose-400'">
              <div class="flex-1 min-w-0">
                <div class="font-bold text-gray-800 text-sm mb-1 truncate" :title="tx.note">{{ tx.note }}</div>
                <div class="text-[10px] text-gray-400 flex items-center gap-1 font-medium"><el-icon><Clock /></el-icon> {{ tx.date }}</div>
              </div>
              <div :class="tx.amount > 0 ? 'text-emerald-600' : 'text-gray-900'" class="font-black text-right ml-4 text-base">{{ tx.amount > 0 ? '+' : '' }}{{ formatCurrency(tx.amount) }}</div>
            </div>
            <el-empty v-if="!userWalletView.transactions?.length" description="Không có dữ liệu giao dịch"></el-empty>
          </div>
        </template>
      </div>
    </el-drawer>

    <el-drawer v-model="logDrawer" size="900px" destroy-on-close>
      <template #header>
        <div class="flex items-center gap-2 text-lg font-bold text-gray-800">
          <el-icon class="text-indigo-600"><Monitor /></el-icon> Trung Tâm Truy Vết Thao Tác
        </div>
      </template>
      <div class="px-4 h-full flex flex-col">
        <div class="flex gap-2 mb-6 bg-gray-50 p-4 rounded-xl border border-gray-100">
          <el-input 
            v-model="logSearch.keyword" 
            placeholder="Tìm Admin, Tên học viên, STK..." 
            :prefix-icon="Search" 
            clearable 
            @input="logSearch.keyword = logSearch.keyword.replace(/[<>]/g, '')"
            @keyup.enter="handleSearchLogs" 
            class="flex-1"
          />
          <el-select v-model="logSearch.action" placeholder="Loại hành động" clearable class="w-48">
            <el-option label="Đề xuất Sếp" value="PROPOSE_APPROVAL" />
            <el-option label="Sếp Duyệt chi" value="MANAGER_APPROVE" />
            <el-option label="NV Duyệt thẳng" value="APPROVE_WITHDRAWAL" />
            <el-option label="Từ chối" value="REJECT_WITHDRAWAL" />
          </el-select>
          <BaseButton variant="primary" @click="handleSearchLogs">TÌM KIẾM</BaseButton>
          <BaseButton variant="outline" @click="resetLogFilters"><el-icon><RefreshRight /></el-icon></BaseButton>
        </div>

        <div class="flex-1 overflow-hidden border border-gray-200 rounded-xl">
          <el-table :data="store.adminWalletLogs" v-loading="store.loadingLogs" height="100%" size="small" stripe>
            <el-table-column label="Thời gian" width="130"><template #default="{ row }"><div class="text-[11px]">{{ formatDate(row.createdAt) }}</div></template></el-table-column>
            <el-table-column label="Người thực hiện" width="150"><template #default="{ row }"><div class="font-bold text-indigo-700">{{ row.adminName }}</div><div class="text-[9px] text-gray-400 bg-gray-100 px-1 rounded w-fit mt-1 flex items-center gap-1"><el-icon size="10"><Location /></el-icon> {{ row.ipAddress }}</div></template></el-table-column>
            <el-table-column label="Thao tác" width="110" align="center">
              <template #default="{ row }">
                <BaseBadge :variant="row.action.includes('REJECT') ? 'destructive' : (row.action.includes('PROPOSE') ? 'warning' : 'success')" size="sm">
                  {{ row.action.includes('PROPOSE') ? 'ĐỀ XUẤT' : (row.action.includes('REJECT') ? 'HỦY' : 'DUYỆT CK') }}
                </BaseBadge>
              </template>
            </el-table-column>
            <el-table-column label="Thông tin Thụ hưởng" min-width="170"><template #default="{ row }"><div class="text-xs font-bold text-gray-800 uppercase">{{ row.targetUserName || 'N/A' }}</div><div class="text-[11px] font-mono text-gray-500 mt-0.5">{{ row.targetBankInfo || 'N/A' }}</div></template></el-table-column>
            <el-table-column label="Chi tiết sự kiện" min-width="250"><template #default="{ row }"><div class="text-xs font-bold text-rose-600">REQ #{{ row.withdrawalRequestId }} • {{ formatCurrency(row.amount) }}</div><div class="text-[11px] text-gray-500 italic mt-1 line-clamp-2 leading-relaxed">"{{ row.note }}"</div></template></el-table-column>
          </el-table>
        </div>
        <div class="py-4 flex justify-end">
          <el-pagination layout="total, prev, pager, next" :total="store.logTotal" v-model:current-page="logPage" :page-size="20" @current-change="fetchLogs" size="small" background />
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showConfirm" width="480px" align-center class="rounded-2xl" destroy-on-close>
      <template #header>
        <div class="font-bold text-gray-800 text-lg flex items-center gap-2 uppercase">
          <el-icon class="text-indigo-600"><Monitor /></el-icon> 
          {{ actionType === 'propose' ? 'Đề xuất lên cấp trên' : (actionType === 'reject' ? 'Từ chối yêu cầu' : 'Phê duyệt rút tiền') }}
        </div>
      </template>

      <el-form ref="actionFormRef" :model="actionForm" :rules="actionRules" @submit.prevent>
        
        <div v-if="actionType === 'propose'" class="text-center py-2">
          <div class="w-16 h-16 bg-orange-50 text-orange-500 rounded-full flex items-center justify-center mx-auto mb-4">
            <el-icon class="text-4xl"><Position /></el-icon>
          </div>
          <p class="text-gray-500 mb-2 font-medium">Số tiền vượt hạn mức, cần Sếp xác nhận</p>
          <div class="text-3xl font-black text-gray-900 mb-6 tracking-tight">{{ formatCurrency(selectedRow?.amount || 0) }}</div>
          <el-form-item prop="note" class="mb-0 text-left">
            <template #label><span class="font-bold text-gray-700">Ghi chú trình Sếp (Lưu vào Audit Log)</span></template>
            <el-input v-model="actionForm.note" placeholder="VD: Em đã check tài khoản hợp lệ..." size="large" clearable />
          </el-form-item>
        </div>

        <div v-else-if="actionType === 'approve' || actionType === 'manager-approve'" class="text-center py-2">
          <div class="w-16 h-16 bg-emerald-50 text-emerald-500 rounded-full flex items-center justify-center mx-auto mb-4">
            <el-icon class="text-4xl"><CircleCheckFilled /></el-icon>
          </div>
          <p class="text-gray-500 mb-2 font-medium">Xác nhận chuyển khoản số tiền</p>
          <div class="text-3xl font-black text-gray-900 mb-6 tracking-tight">{{ formatCurrency(selectedRow?.amount || 0) }}</div>
          
          <el-form-item prop="note" class="mb-4 text-left">
            <template #label><span class="font-bold text-gray-700">Mã giao dịch (Trace ID)</span></template>
            <el-input v-model="actionForm.note" placeholder="Dán mã giao dịch từ app ngân hàng..." size="large" class="font-mono" clearable />
          </el-form-item>

          <el-form-item prop="receiptUrl" class="mb-0 text-left">
            <template #label><span class="font-bold text-gray-700">Ảnh Ủy nhiệm chi (Bắt buộc)</span></template>
            
            <div class="border-2 border-dashed border-gray-300 rounded-xl p-4 w-full text-center hover:bg-gray-50 transition-colors relative overflow-hidden h-40 flex flex-col justify-center items-center">
              <input type="file" accept="image/*" @change="handleFileUpload" class="absolute inset-0 w-full h-full opacity-0 cursor-pointer z-10" :disabled="isUploadingImage" />
              
              <div v-if="actionForm.receiptUrl" class="flex flex-col items-center">
                <img :src="actionForm.receiptUrl" class="h-24 object-contain rounded-lg shadow-sm mb-2" />
                <span class="text-xs text-emerald-600 font-bold flex items-center gap-1"><el-icon><Check /></el-icon> Tải lên thành công</span>
              </div>
              <div v-else class="flex flex-col items-center text-gray-400">
                <el-icon class="text-3xl mb-2"><UploadFilled /></el-icon>
                <span class="text-sm font-bold">Bấm hoặc kéo thả ảnh bill vào đây</span>
                <span class="text-[10px] mt-1">(Hệ thống tự nén ảnh xuống &lt; 200KB)</span>
              </div>
              
              <div v-if="isUploadingImage" class="absolute inset-0 bg-white/90 flex flex-col items-center justify-center z-20">
                <el-icon class="is-loading text-3xl text-indigo-600 mb-2"><Loading /></el-icon>
                <span class="text-xs font-bold text-indigo-600 animate-pulse">Đang nén & Tải lên...</span>
              </div>
            </div>
          </el-form-item>
        </div>
        
        <div v-else>
          <div class="bg-rose-50 p-4 rounded-xl border border-rose-100 mb-5 flex items-start gap-3">
            <el-icon class="text-rose-500 text-xl mt-0.5"><WarningFilled /></el-icon>
            <div class="text-sm text-rose-700 font-bold leading-relaxed">Lưu ý: Tiền sẽ được HOÀN TRẢ TỰ ĐỘNG vào ví của học viên ngay sau khi bạn xác nhận hủy.</div>
          </div>
          <el-form-item prop="note" class="mb-0 text-left">
            <template #label><span class="font-bold text-gray-700">Lý do từ chối (Gửi tới học viên)</span></template>
            <el-input v-model="actionForm.note" type="textarea" rows="4" placeholder="VD: Sai thông tin chủ thẻ, số dư nghi vấn..." />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="flex gap-3 pb-2">
          <BaseButton variant="secondary" @click="showConfirm = false" class="flex-1 !h-11">Hủy bỏ</BaseButton>
          <BaseButton 
            :variant="actionType === 'reject' ? 'destructive' : (actionType === 'propose' ? 'warning' : 'success')" 
            @click="submitAction" 
            class="flex-1 !h-11 shadow-lg"
          >
            XÁC NHẬN
          </BaseButton>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { useAdminStore } from '../stores/admin.store';
import request from '@/shared/services/request';
import imageCompression from 'browser-image-compression'; // 🔥 Khai báo thư viện nén ảnh
import { 
  Refresh, Clock, Search, List, CircleCheckFilled, 
  Calendar, DocumentCopy, Download, Money, Memo, 
  Location, WarningFilled, RefreshRight, Monitor, Position,
  UploadFilled, Loading, Check // 🔥 Import icon mới dùng cho Upload
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';

const store = useAdminStore();

// --- 1. STATE CHÍNH ---
const filterStatus = ref('PENDING');
const dateRange = ref<[Date, Date] | null>(null);

const logDrawer = ref(false);
const logPage = ref(1);
const logSearch = reactive({ keyword: '', action: '' });

const historyDrawer = ref(false);
const inspectingUser = ref<any>(null);
const userWalletView = ref<any>(null);
const loadingHistory = ref(false);

// State của Modal Xác nhận
const showConfirm = ref(false);
const actionType = ref<'approve' | 'manager-approve' | 'propose' | 'reject'>('approve');
const selectedRow = ref<any>(null);

// Form Validate Modal (🔥 Bổ sung receiptUrl)
const actionFormRef = ref<FormInstance>();
const actionForm = reactive({ note: '', receiptUrl: '' });
const isUploadingImage = ref(false);

// BỘ RULES VALIDATE ANTI-XSS LINH HOẠT THEO ACTION
const actionRules = computed<FormRules>(() => {
  const antiXssRule = { pattern: /^[^<>]*$/, message: 'Không được chứa ký tự < hoặc >', trigger: 'blur' };
  
  if (actionType.value === 'reject') {
    return { note: [{ required: true, message: 'Bắt buộc nhập lý do từ chối', trigger: 'blur' }, antiXssRule] };
  }
  if (actionType.value === 'propose') {
    return { note: [{ required: true, message: 'Bắt buộc nhập ghi chú cho cấp trên', trigger: 'blur' }, antiXssRule] };
  }
  if (actionType.value === 'approve' || actionType.value === 'manager-approve') {
    return { note: [{ required: true, message: 'Bắt buộc nhập Mã giao dịch ngân hàng để đối soát!', trigger: 'blur' }, antiXssRule] };
  }

  return { note: [antiXssRule] };
});

// Reset form khi mở modal mới
watch(showConfirm, (val) => {
  if (!val && actionFormRef.value) {
    actionFormRef.value.resetFields();
    actionForm.note = '';
    actionForm.receiptUrl = ''; // 🔥 Xóa ảnh cũ
  }
});

// --- 2. LOGIC TÀI CHÍNH ---
const loadData = () => { 
  store.fetchWithdrawals(filterStatus.value); 
};

const stats = computed(() => {
  const list = store.withdrawals || [];
  return {
    pendingCount: list.filter(w => w.status === 'PENDING').length,
    pendingAmount: list.filter(w => w.status === 'PENDING').reduce((s, w) => s + w.amount, 0),
    totalApprovedAmount: list.filter(w => w.status === 'APPROVED').reduce((s, w) => s + w.amount, 0),
  };
});

const handleAction = (row: any, type: 'approve' | 'manager-approve' | 'propose' | 'reject') => {
  selectedRow.value = row;
  actionType.value = type;
  actionForm.note = '';
  actionForm.receiptUrl = '';
  showConfirm.value = true;
};

// 🔥 HÀM MỚI: XỬ LÝ UPLOAD VÀ NÉN ẢNH
const handleFileUpload = async (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;

  isUploadingImage.value = true;
  try {
    const options = { maxSizeMB: 0.2, maxWidthOrHeight: 1200, useWebWorker: true };
    const compressedFile = await imageCompression(file, options);
    
    const formData = new FormData();
    formData.append('file', compressedFile);
    
    const res: any = await request.post('/admin/wallet/upload-receipt', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    
    if (res.code === 1000) {
      actionForm.receiptUrl = res.result; 
      ElMessage.success("Đã tải ảnh lên thành công!");
    }
  } catch (error) {
    ElMessage.error("Lỗi khi tải ảnh lên hệ thống.");
  } finally {
    isUploadingImage.value = false;
  }
};

const submitAction = async () => {
  if (!actionFormRef.value) return;
  
  await actionFormRef.value.validate(async (valid) => {
    if (!valid) return;

    // 🔥 CHỐT CHẶN BẮT BUỘC CÓ ẢNH TRƯỚC KHI GỬI API (Chỉ áp dụng khi Duyệt)
    if ((actionType.value === 'approve' || actionType.value === 'manager-approve') && !actionForm.receiptUrl) {
      ElMessage.error('Bắt buộc phải tải lên ảnh Ủy nhiệm chi (Bill) trước khi duyệt!');
      return;
    }

    // Dựng Payload gửi lên Backend (Bổ sung receipt_url)
    const payload = actionType.value === 'reject' 
      ? { reason: actionForm.note } 
      : { 
          tx_code: actionForm.note, 
          receipt_url: actionForm.receiptUrl, 
          note: actionType.value === 'propose' ? "Nhân viên đề xuất Sếp duyệt" : "Đã chuyển khoản thành công" 
        };
    
    // Phân luồng API Action
    let apiAction: 'approve' | 'manager-approve' | 'reject';
    if (actionType.value === 'propose' || actionType.value === 'approve') {
        apiAction = 'approve'; 
    } else if (actionType.value === 'manager-approve') {
        apiAction = 'manager-approve'; 
    } else {
        apiAction = 'reject';
    }

    if (await store.handleWithdrawal(selectedRow.value.withdraw_id, apiAction, payload)) {
      showConfirm.value = false;
      loadData();
    }
  });
};

// --- 3. LOGIC NHẬT KÝ (AUDIT LOGS) ---
const fetchLogs = () => {
  store.fetchAdminWalletLogs({
    page: logPage.value - 1, size: 20, keyword: logSearch.keyword, action: logSearch.action
  });
};

const openAuditLogs = () => { logDrawer.value = true; logPage.value = 1; fetchLogs(); };
const handleSearchLogs = () => { logPage.value = 1; fetchLogs(); };
const resetLogFilters = () => { logSearch.keyword = ''; logSearch.action = ''; logPage.value = 1; fetchLogs(); };

// --- 4. LOGIC SOI VÍ ---
const openUserHistory = async (row: any) => {
  inspectingUser.value = row; historyDrawer.value = true; loadingHistory.value = true; userWalletView.value = null;
  try {
    userWalletView.value = await store.fetchUserWalletHistory(row.user_id);
  } catch (error) {
    ElMessage.error("Không thể lấy lịch sử ví.");
  } finally {
    loadingHistory.value = false;
  }
};

// --- 5. UTILS ---
const handleExport = async () => {
  if (!dateRange.value) return ElMessage.warning("Vui lòng chọn khoảng thời gian để xuất Excel!");
  await store.exportWithdrawalExcel(dateRange.value[0].toISOString(), dateRange.value[1].toISOString());
};

const dateShortcuts = [
  { text: 'Tháng này', value: () => [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] },
  { text: 'Tháng trước', value: () => [new Date(new Date().getFullYear(), new Date().getMonth() - 1, 1), new Date(new Date().getFullYear(), new Date().getMonth(), 0)] }
];

const copyToClipboard = (t: string) => { 
  if (!t) return; navigator.clipboard.writeText(t); ElMessage.success("Đã copy số tài khoản!"); 
};

const formatCurrency = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v);
const formatDate = (iso: string) => iso ? new Date(iso).toLocaleString('vi-VN', { hour:'2-digit', minute:'2-digit', day:'2-digit', month:'2-digit', year:'numeric'}) : 'N/A';

onMounted(() => { loadData(); });
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }

.line-clamp-2 {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  -webkit-line-clamp: 2; 
  line-clamp: 2;
}
</style>