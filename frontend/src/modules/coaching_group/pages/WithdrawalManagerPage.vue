<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    <div class="mb-8">
      <div class="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 mb-6">
        <div>
          <h1 class="text-2xl font-black text-gray-900 tracking-tight text-uppercase">Quản Trị Tài Chính & Rút Tiền 🏦</h1>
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
          <el-button type="warning" :icon="Download" @click="handleExport" class="font-bold shadow-sm">XUẤT EXCEL</el-button>
          <el-button type="info" :icon="Memo" @click="openAuditLogs" class="font-bold shadow-sm uppercase">Nhật ký hệ thống</el-button>
          <el-button @click="loadData" :icon="Refresh" circle class="shadow-sm hover:rotate-180 transition-transform duration-500"></el-button>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center">
            <el-icon class="text-2xl"><Clock /></el-icon>
          </div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Chờ xử lý</div>
            <div class="text-2xl font-black text-gray-800">{{ stats.pendingCount }}</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-red-50 text-red-500 flex items-center justify-center">
            <el-icon class="text-2xl"><Money /></el-icon>
          </div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng tiền chờ chi</div>
            <div class="text-2xl font-black text-red-600">{{ formatCurrency(stats.pendingAmount) }}</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4 border-l-4 border-l-green-500">
          <div class="w-12 h-12 rounded-full bg-green-50 text-green-600 flex items-center justify-center">
            <el-icon class="text-2xl"><CircleCheckFilled /></el-icon>
          </div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Đã giải ngân</div>
            <div class="text-2xl font-black text-gray-800">{{ formatCurrency(stats.totalApprovedAmount) }}</div>
          </div>
        </div>
      </div>
    </div>

    <el-card shadow="never" class="rounded-2xl border-gray-200 mb-4 overflow-hidden">
      <div class="mb-5">
        <el-radio-group v-model="filterStatus" @change="loadData" size="default" class="shadow-sm">
          <el-radio-button value="PENDING">🕒 Chờ NV xử lý</el-radio-button>
          <el-radio-button value="PENDING_MANAGER">👑 Chờ Sếp duyệt</el-radio-button>
          <el-radio-button value="APPROVED">✅ Đã chuyển</el-radio-button>
          <el-radio-button value="REJECTED">❌ Từ chối</el-radio-button>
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
              <el-avatar :size="32" class="bg-indigo-600 text-white font-bold uppercase mt-1">{{ row.full_name?.charAt(0) }}</el-avatar>
              <div class="flex flex-col">
                <div class="flex items-center gap-1">
                  <span class="font-bold text-gray-900 text-sm">{{ row.full_name }}</span>
                  <el-tooltip content="Soi ví (Chống Hack)" placement="top">
                    <el-button link type="primary" :icon="Search" @click="openUserHistory(row)"></el-button>
                  </el-tooltip>
                </div>
                <span class="text-[10px] text-gray-400 font-mono mb-1.5">User ID: {{ row.user_id }}</span>

                <div v-if="row.fraud_flags && row.fraud_flags.length > 0" class="flex flex-col gap-1 mt-1">
                  <el-tooltip v-for="(flag, index) in row.fraud_flags" :key="index" :content="flag" placement="right" effect="dark">
                    <div class="flex items-center gap-1 text-[10px] font-bold text-red-600 bg-red-50 border border-red-200 px-1.5 py-0.5 rounded shadow-sm w-fit cursor-help">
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
            <div class="font-black text-lg text-red-600 tracking-tight">{{ formatCurrency(row.amount) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Thụ hưởng" min-width="280">
          <template #default="{ row }">
            <div class="bg-gray-50 p-2.5 rounded-xl border border-gray-100 group">
              <div class="flex justify-between items-center mb-1">
                <span class="text-[10px] font-black text-indigo-700 uppercase bg-indigo-50 px-1.5 py-0.5 rounded">{{ row.bank_name }}</span>
                <el-button link type="primary" size="small" @click="copyToClipboard(row.account_number)"><el-icon class="mr-1"><DocumentCopy /></el-icon> Copy</el-button>
              </div>
              <div class="text-base font-mono font-bold text-gray-700 tracking-wider">{{ row.account_number }}</div>
              <div class="text-[10px] font-bold text-gray-400 uppercase mt-0.5">{{ row.account_name }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="190" align="right" fixed="right">
          <template #default="{ row }">
            
            <div v-if="row.status === 'PENDING'" class="flex justify-end gap-2">
              <el-button v-permission="'COACHING_FINANCE_MANAGE'" v-if="row.amount >= 5000000" type="warning" size="small" class="font-bold" @click="handleAction(row, 'propose')">Trình Sếp</el-button>
              
              <el-button v-permission="'COACHING_FINANCE_MANAGE'" v-else type="success" size="small" class="font-bold" @click="handleAction(row, 'approve')">Duyệt thẳng</el-button>
              
              <el-button v-permission="'COACHING_FINANCE_MANAGE'" type="danger" size="small" plain @click="handleAction(row, 'reject')" class="font-bold">Hủy</el-button>
            </div>
            
            <div v-else-if="row.status === 'PENDING_MANAGER'" class="flex justify-end gap-2">
              <el-button v-permission="'COACHING_FINANCE_APPROVE_HIGH_VALUE'" type="success" size="small" class="font-bold shadow-lg" @click="handleAction(row, 'manager-approve')">Sếp Duyệt</el-button>
              
              <el-button v-permission="'COACHING_FINANCE_APPROVE_HIGH_VALUE'" type="danger" size="small" plain @click="handleAction(row, 'reject')" class="font-bold">Hủy</el-button>
            </div>
            
            <div v-else class="text-[11px] text-gray-400 italic px-2 font-medium">
              {{ row.admin_note || 'Đã xử lý xong' }}
            </div>
            
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-drawer v-model="historyDrawer" :title="'🛡️ Kiểm tra an toàn: ' + (inspectingUser?.full_name || 'Học viên')" size="550px" destroy-on-close>
      <div v-loading="loadingHistory" class="px-2 h-full flex flex-col">
        <template v-if="userWalletView">
          <div class="bg-gradient-to-r from-indigo-600 to-blue-600 p-6 rounded-2xl text-white mb-6 shadow-lg shadow-indigo-100">
            <div class="text-xs font-bold opacity-80 uppercase tracking-widest">Số dư khả dụng hiện tại</div>
            <div class="text-4xl font-black mt-1">{{ formatCurrency(userWalletView.currentBalance || 0) }}</div>
          </div>
          <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2"><el-icon><List /></el-icon> Lịch sử giao dịch gần nhất</h3>
          <div class="flex-1 overflow-y-auto space-y-3 custom-scrollbar">
            <div v-for="tx in userWalletView.transactions" :key="tx.id" class="p-4 bg-white border border-gray-100 rounded-xl flex justify-between items-center border-l-4 transition-all hover:shadow-md" :class="tx.amount > 0 ? 'border-l-green-500' : 'border-l-red-400'">
              <div class="flex-1 min-w-0">
                <div class="font-bold text-gray-800 text-sm mb-1 truncate" :title="tx.note">{{ tx.note }}</div>
                <div class="text-[10px] text-gray-400 flex items-center gap-1 font-medium"><el-icon><Clock /></el-icon> {{ tx.date }}</div>
              </div>
              <div :class="tx.amount > 0 ? 'text-green-600' : 'text-gray-900'" class="font-black text-right ml-4 text-base">{{ tx.amount > 0 ? '+' : '' }}{{ formatCurrency(tx.amount) }}</div>
            </div>
            <el-empty v-if="!userWalletView.transactions?.length" description="Không có dữ liệu giao dịch"></el-empty>
          </div>
        </template>
      </div>
    </el-drawer>

    <el-drawer v-model="logDrawer" title="🕵️ Trung Tâm Truy Vết Thao Tác" size="900px" destroy-on-close>
      <div class="px-4 h-full flex flex-col">
        <div class="flex gap-2 mb-6 bg-gray-50 p-4 rounded-xl border border-gray-100">
          <el-input v-model="logSearch.keyword" placeholder="Tìm Admin, Tên học viên, STK, Mã Y/C..." :prefix-icon="Search" clearable @keyup.enter="handleSearchLogs" class="flex-1"/>
          <el-select v-model="logSearch.action" placeholder="Loại hành động" clearable class="w-48">
            <el-option label="Đề xuất Sếp" value="PROPOSE_APPROVAL" />
            <el-option label="Sếp Duyệt chi" value="MANAGER_APPROVE" />
            <el-option label="NV Duyệt thẳng" value="APPROVE_WITHDRAWAL" />
            <el-option label="Từ chối" value="REJECT_WITHDRAWAL" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="handleSearchLogs" class="font-bold">TÌM KIẾM</el-button>
          <el-button @click="resetLogFilters" :icon="RefreshRight">LÀM MỚI</el-button>
        </div>

        <div class="flex-1 overflow-hidden">
          <el-table :data="store.adminWalletLogs" v-loading="store.loadingLogs" height="100%" size="small" border stripe>
            <el-table-column label="Thời gian" width="130"><template #default="{ row }"><div class="text-[11px]">{{ formatDate(row.createdAt) }}</div></template></el-table-column>
            <el-table-column label="Người thực hiện" width="150"><template #default="{ row }"><div class="font-bold text-indigo-700">{{ row.adminName }}</div><div class="text-[9px] text-gray-400 bg-gray-100 px-1 rounded w-fit mt-1 flex items-center gap-1"><el-icon size="10"><Location /></el-icon> {{ row.ipAddress }}</div></template></el-table-column>
            <el-table-column label="Thao tác" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="row.action.includes('REJECT') ? 'danger' : (row.action.includes('PROPOSE') ? 'warning' : 'success')" size="small" effect="dark" class="font-bold text-[10px]">
                  {{ row.action.includes('PROPOSE') ? 'ĐỀ XUẤT' : (row.action.includes('REJECT') ? 'HỦY' : 'DUYỆT CK') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="Thông tin Thụ hưởng" min-width="170"><template #default="{ row }"><div class="text-xs font-bold text-gray-800 uppercase">{{ row.targetUserName || 'N/A' }}</div><div class="text-[11px] font-mono text-gray-500 mt-0.5">{{ row.targetBankInfo || 'N/A' }}</div></template></el-table-column>
            <el-table-column label="Chi tiết sự kiện" min-width="250"><template #default="{ row }"><div class="text-xs font-bold text-red-600">REQ #{{ row.withdrawalRequestId }} • {{ formatCurrency(row.amount) }}</div><div class="text-[11px] text-gray-500 italic mt-1 line-clamp-2 leading-relaxed">"{{ row.note }}"</div></template></el-table-column>
          </el-table>
        </div>
        <div class="py-4 flex justify-end">
          <el-pagination layout="total, prev, pager, next" :total="store.logTotal" v-model:current-page="logPage" :page-size="20" @current-change="fetchLogs" size="small" background />
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showConfirm" 
      :title="actionType === 'propose' ? '📤 ĐỀ XUẤT LÊN SẾP' : (actionType === 'reject' ? '🚫 TỪ CHỐI YÊU CẦU' : '🚀 PHÊ DUYỆT RÚT TIỀN')" 
      width="450px" align-center class="rounded-2xl">
      
      <div v-if="actionType === 'propose'" class="text-center py-2">
        <div class="w-16 h-16 bg-orange-50 text-orange-500 rounded-full flex items-center justify-center mx-auto mb-4">
          <el-icon class="text-4xl"><Memo /></el-icon>
        </div>
        <p class="text-gray-500 mb-2 font-medium">Số tiền vượt hạn mức, cần Sếp xác nhận</p>
        <div class="text-3xl font-black text-gray-900 mb-6 tracking-tight">{{ formatCurrency(selectedRow?.amount || 0) }}</div>
        <el-form-item label="Ghi chú trình Sếp (Sẽ lưu vào Audit Log)" label-position="top" class="font-bold">
          <el-input v-model="actionNote" placeholder="VD: Em đã check tài khoản hợp lệ..." size="large" />
        </el-form-item>
      </div>

      <div v-else-if="actionType === 'approve' || actionType === 'manager-approve'" class="text-center py-2">
        <div class="w-16 h-16 bg-green-50 text-green-500 rounded-full flex items-center justify-center mx-auto mb-4">
          <el-icon class="text-4xl"><CircleCheckFilled /></el-icon>
        </div>
        <p class="text-gray-500 mb-2 font-medium">Xác nhận chuyển khoản số tiền</p>
        <div class="text-3xl font-black text-gray-900 mb-6 tracking-tight">{{ formatCurrency(selectedRow?.amount || 0) }}</div>
        <el-form-item label="Mã giao dịch ngân hàng (Trace ID)" label-position="top" class="font-bold">
          <el-input v-model="actionNote" placeholder="Dán mã giao dịch từ app ngân hàng..." size="large" class="font-mono" />
        </el-form-item>
      </div>
      
      <div v-else>
        <div class="bg-red-50 p-4 rounded-xl border border-red-100 mb-5 flex items-start gap-3">
          <el-icon class="text-red-500 text-xl mt-0.5"><WarningFilled /></el-icon>
          <div class="text-sm text-red-700 font-bold leading-relaxed">Lưu ý: Tiền sẽ được HOÀN TRẢ TỰ ĐỘNG vào ví của học viên ngay sau khi bạn xác nhận.</div>
        </div>
        <el-form-item label="Lý do từ chối (Gửi tới học viên)" label-position="top" class="font-bold">
          <el-input v-model="actionNote" type="textarea" rows="4" placeholder="VD: Sai thông tin chủ thẻ, số dư nghi vấn..." />
        </el-form-item>
      </div>

      <template #footer>
        <div class="flex gap-3 pb-2">
          <el-button @click="showConfirm = false" class="flex-1 !h-12 font-bold rounded-xl">Hủy bỏ</el-button>
          <el-button 
            :type="actionType === 'reject' ? 'danger' : (actionType === 'propose' ? 'warning' : 'success')" 
            @click="submitAction" 
            class="flex-1 !h-12 font-bold rounded-xl shadow-lg">
            XÁC NHẬN
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useAdminStore } from '../stores/admin.store';
import { 
  Refresh, Clock, Search, List, CircleCheckFilled, 
  Calendar, DocumentCopy, Download, Money, Memo, 
  Location, WarningFilled, RefreshRight 
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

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

const showConfirm = ref(false);

// 🔥 FIX TYPE ERROR: Bổ sung propose và manager-approve vào kiểu khai báo
const actionType = ref<'approve' | 'manager-approve' | 'propose' | 'reject'>('approve');
const selectedRow = ref<any>(null);
const actionNote = ref('');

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

// 🔥 FIX TYPE ERROR Ở ĐÂY: Tham số type mở rộng 4 Action
const handleAction = (row: any, type: 'approve' | 'manager-approve' | 'propose' | 'reject') => {
  selectedRow.value = row;
  actionType.value = type;
  actionNote.value = '';
  showConfirm.value = true;
};

const submitAction = async () => {
  if (actionType.value === 'reject' && !actionNote.value) return ElMessage.warning("Vui lòng nhập lý do!");
  if ((actionType.value === 'approve' || actionType.value === 'manager-approve') && !actionNote.value) {
    // Tùy chọn: Bắt buộc nhập mã GD
    // return ElMessage.warning("Vui lòng nhập Mã Giao Dịch ngân hàng!");
  }
  
  // Dựng Payload gửi lên Backend
  const payload = actionType.value === 'reject' 
    ? { reason: actionNote.value } 
    : { 
        txCode: actionNote.value, 
        note: actionType.value === 'propose' ? "Nhân viên đề xuất Sếp duyệt" : "Đã chuyển khoản thành công" 
      };
  
  // Ánh xạ Action Type trên FE xuống API Backend
  let apiAction: 'approve' | 'manager-approve' | 'reject';
  if (actionType.value === 'propose' || actionType.value === 'approve') {
      apiAction = 'approve'; // NV gọi chung 1 API, Backend tự phân luồng theo hạn mức
  } else if (actionType.value === 'manager-approve') {
      apiAction = 'manager-approve'; // Sếp gọi API chuyên biệt
  } else {
      apiAction = 'reject';
  }

  if (await store.handleWithdrawal(selectedRow.value.withdraw_id, apiAction, payload)) {
    showConfirm.value = false;
    loadData();
  }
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
  if (!dateRange.value) return ElMessage.warning("Vui lòng chọn ngày đối soát!");
  await store.exportWithdrawalExcel(dateRange.value[0].toISOString(), dateRange.value[1].toISOString());
};

const dateShortcuts = [
  { text: 'Tháng này', value: () => [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] },
  { text: 'Tháng trước', value: () => [new Date(new Date().getFullYear(), new Date().getMonth() - 1, 1), new Date(new Date().getFullYear(), new Date().getMonth(), 0)] }
];

const copyToClipboard = (t: string) => { 
  if (!t) return; navigator.clipboard.writeText(t); ElMessage.success("Đã copy số tài khoản!"); 
};

// 🔥 UPDATE STATUS: Hỗ trợ PENDING_MANAGER hiển thị Tiếng Việt
const getStatusType = (s: string) => ({ PENDING: 'warning', PENDING_MANAGER: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info');
const formatStatusText = (s: string) => ({ PENDING: 'CHỜ NV DUYỆT', PENDING_MANAGER: 'CHỜ SẾP DUYỆT', APPROVED: 'ĐÃ CHI', REJECTED: 'TỪ CHỐI' }[s] || s);
const formatCurrency = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v);
const formatDate = (iso: string) => iso ? new Date(iso).toLocaleString('vi-VN', { hour:'2-digit', minute:'2-digit', day:'2-digit', month:'2-digit', year:'numeric'}) : 'N/A';

onMounted(() => { loadData(); });
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }

:deep(.el-drawer__header) { 
  margin-bottom: 0; padding: 20px; background: #f8fafc; 
  border-bottom: 1px solid #e2e8f0; font-weight: 800; color: #1e293b;
}

:deep(.el-radio-button__inner) {
  font-weight: bold;
}

/* line-clamp compatibility */
.line-clamp-1, .line-clamp-2 {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
.line-clamp-1 { -webkit-line-clamp: 1; line-clamp: 1; }
.line-clamp-2 { -webkit-line-clamp: 2; line-clamp: 2; }
</style>