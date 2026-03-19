<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <h1 class="text-2xl font-bold text-gray-800">Quản trị Tài chính & Rút tiền 💰</h1>
      <el-radio-group v-model="filterStatus" @change="loadData" size="large">
        <el-radio-button value="PENDING">Chờ xử lý</el-radio-button>
        <el-radio-button value="APPROVED">Đã CK</el-radio-button>
        <el-radio-button value="REJECTED">Từ chối</el-radio-button>
      </el-radio-group>
    </div>

    <el-card shadow="never" class="rounded-xl border-gray-200">
      <el-table :data="store.withdrawals" v-loading="store.loadingFinance" stripe border>
        <el-table-column label="Thời gian" width="160">
          <template #default="scope">{{ formatDate(scope.row.created_at) }}</template>
        </el-table-column>
        
        <el-table-column label="Thông tin Nhận tiền" min-width="250">
          <template #default="{ row }">
            <div class="text-sm text-gray-600 font-mono font-bold">{{ row.account_number }} - {{ row.bank_name }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Số tiền rút (VNĐ)" width="180" align="right">
          <template #default="{ row }">
            <span class="font-black text-lg text-red-600">{{ formatCurrency(row.amount) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PENDING' ? 'warning' : (row.status === 'APPROVED' ? 'success' : 'danger')" effect="dark">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="150" align="center" v-if="filterStatus === 'PENDING'">
          <template #default="{ row }">
            <div class="flex flex-col gap-2">
              <el-button type="success" size="small" @click="handleAction(row, 'approve')">Xác nhận đã CK</el-button>
              <el-button type="danger" size="small" plain @click="handleAction(row, 'reject')">Từ chối & Hoàn ví</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showConfirm" :title="actionType === 'approve' ? 'Xác nhận Đã Chuyển Khoản' : 'Từ chối Rút tiền'" width="400px">
      <div v-if="actionType === 'approve'" class="text-gray-700">
        Bạn xác nhận đã chuyển <strong class="text-red-500">{{ formatCurrency(selectedRow?.amount || 0) }}</strong> tới STK <strong>{{ selectedRow?.accountNumber }}</strong>?
        <el-input v-model="actionNote" placeholder="Mã giao dịch ngân hàng (Tùy chọn)" class="mt-4" />
      </div>
      <div v-else>
        <el-input v-model="actionNote" type="textarea" rows="3" placeholder="Lý do từ chối (Tiền sẽ hoàn về ví nội bộ của user)" />
      </div>
      <template #footer>
        <el-button @click="showConfirm = false">Hủy</el-button>
        <el-button :type="actionType === 'approve' ? 'success' : 'danger'" @click="submitAction">Xác nhận</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAdminStore } from '../stores/admin.store';

const store = useAdminStore();
const filterStatus = ref('PENDING');

const showConfirm = ref(false);
const actionType = ref<'approve' | 'reject'>('approve');
const selectedRow = ref<any>(null);
const actionNote = ref('');

const loadData = () => { store.fetchWithdrawals(filterStatus.value); };

const handleAction = (row: any, type: 'approve' | 'reject') => {
  selectedRow.value = row;
  actionType.value = type;
  actionNote.value = '';
  showConfirm.value = true;
};

const submitAction = async () => {
  // Map đúng payload backend Java yêu cầu
  const payload = actionType.value === 'approve' 
    ? { txCode: actionNote.value, note: "Đã duyệt và chuyển khoản" } 
    : { reason: actionNote.value };
    
  const success = await store.handleWithdrawal(selectedRow.value.withdraw_id, actionType.value, payload);
  if (success) showConfirm.value = false;
};

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
const formatDate = (iso: string) => new Date(iso).toLocaleString('vi-VN');

onMounted(() => { loadData(); });
</script>