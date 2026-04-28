<template>
  <div class="py-4 px-2">
    <el-radio-group v-model="activeRoleTab" class="mb-6 crm-staff-tabs">
      <el-radio-button label="bulk">Cấp Hàng Loạt (Bulk)</el-radio-button>
      <el-radio-button label="manual">Gán Thủ Công (Tìm kiếm)</el-radio-button>
      <el-radio-button label="guide">Hướng dẫn (FAQ)</el-radio-button>
    </el-radio-group>

    <div v-if="activeRoleTab === 'bulk'" class="animate-fade-in">
      <div class="flex justify-between items-center mb-4 bg-indigo-50 p-4 rounded-xl border border-indigo-100">
        <div>
          <p class="font-bold text-indigo-900">Danh sách nhân sự chưa được cấp quyền CRM</p>
          <p class="text-xs text-indigo-500 font-medium">Tick chọn các User và phân quyền cho họ.</p>
        </div>
        <div class="flex gap-2">
          <el-button type="success" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('SALE')" class="!font-bold !rounded-lg shadow-sm">
            Gán quyền SALE ({{ selectedNoRoleUsers.length }})
          </el-button>
          <el-button type="primary" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('OFFICE_STAFF')" class="!bg-indigo-600 !border-none !font-bold !rounded-lg shadow-sm">
            Gán quyền OFFICE STAFF ({{ selectedNoRoleUsers.length }})
          </el-button>
        </div>
      </div>
      <el-table :data="store.noRoleUsers" @selection-change="(val) => selectedNoRoleUsers = val" border class="!rounded-xl shadow-sm">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="Tên Nhân Sự" prop="fullName" min-width="180" />
        <el-table-column label="Email" prop="email" min-width="200" />
      </el-table>
    </div>

    <div v-if="activeRoleTab === 'manual'" class="animate-fade-in max-w-xl mx-auto mt-10">
      <div class="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
        <h3 class="font-black text-slate-800 text-xl mb-6 text-center">Gán Quyền Đơn Lẻ</h3>
        <el-form label-position="top">
          <el-form-item label="1. Chọn tài khoản cần gán quyền" required>
            <el-select v-model="manualAssignForm.userId" filterable remote reserve-keyword placeholder="Gõ tên, SĐT hoặc email (ít nhất 2 ký tự)..." :remote-method="searchNoRoleUsers" :loading="isSearchingUsers" class="w-full">
              <el-option v-for="u in searchResultUsers" :key="u.id" :label="`${u.fullName || 'User'} (${u.email || u.phone})`" :value="u.id" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="2. Chọn chức danh bổ nhiệm" required>
            <el-radio-group v-model="manualAssignForm.roleName" class="w-full flex flex-col gap-3">
              <el-radio value="SALE" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm" border>
                <div class="flex flex-col ml-2">
                  <span class="font-bold text-slate-800">Nhân viên Tuyển Sinh (SALE)</span>
                  <span class="text-xs text-slate-500 mt-1 whitespace-normal">Được cấp bàn làm việc riêng, nhận khách từ Ao chung và quản lý Kanban.</span>
                </div>
              </el-radio>
              <el-radio value="OFFICE_STAFF" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm" border>
                <div class="flex flex-col ml-2">
                  <span class="font-bold text-indigo-700">Quản trị viên Văn phòng (OFFICE STAFF)</span>
                  <span class="text-xs text-slate-500 mt-1 whitespace-normal">Hỗ trợ các công việc giấy tờ, không bị đè KPI doanh thu.</span>
                </div>
              </el-radio>
            </el-radio-group>
          </el-form-item>
          <el-button type="primary" class="w-full !rounded-xl !bg-indigo-600 !border-none !font-bold mt-4" size="large" :loading="store.isAssigning" :disabled="!manualAssignForm.userId || !manualAssignForm.roleName" @click="handleManualAssign">
            Xác nhận Bổ Nhiệm
          </el-button>
        </el-form>
      </div>
    </div>

    <div v-if="activeRoleTab === 'guide'" class="animate-fade-in max-w-3xl">
      <el-alert type="info" show-icon :closable="false" class="mb-4 !rounded-xl border border-blue-100">
        <template #title><span class="font-bold text-blue-800">Tại sao phải Phân Quyền (Roles)?</span></template>
        <p class="text-xs text-blue-700 mt-1">Hệ thống Goalin yêu cầu mỗi User phải có quyền tương ứng để truy cập đúng tính năng. Việc này cũng tự động tạo Không gian làm việc (Profile) cho họ.</p>
      </el-alert>
      <el-collapse class="!border-none rounded-xl overflow-hidden bg-white shadow-sm border border-slate-200">
        <el-collapse-item title="👨‍💼 Quyền SALE là gì?" name="1" class="px-4">
          <p class="text-sm text-slate-600">Là nhân sự trực tiếp đem lại doanh thu. Có bàn làm việc Kanban, có bảng KPI, được tự động hứng khách từ luồng Auto-Distribute.</p>
        </el-collapse-item>
        <el-collapse-item title="🏢 Quyền OFFICE STAFF khác gì?" name="2" class="px-4">
          <p class="text-sm text-slate-600">Là nhân sự hỗ trợ nội bộ. Không bị áp KPI, không nhận khách tự động, nhưng được phép view dữ liệu và xem báo cáo để phục vụ Kế toán/Hành chính.</p>
        </el-collapse-item>
        <el-collapse-item title="🗑️ Làm sao để thu hồi quyền?" name="3" class="px-4">
          <p class="text-sm text-slate-600">Việc gỡ quyền trực tiếp có thể gây đứt gãy luồng Data. Hãy dùng tính năng <b>"Rút & Chuyển"</b> để bàn giao khách, sau đó <b>Tắt (OFF) Trạng thái nhận số</b> của họ ở Tab "Sức tải".</p>
        </el-collapse-item>
      </el-collapse>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useCrmStaffManagerStore } from '../../../stores/crm-staff-manager.store';
import { crmStaffManagerService } from '../../../services/crm-staff-manager.service';
import { ElMessageBox } from 'element-plus';

const store = useCrmStaffManagerStore();

const activeRoleTab = ref('bulk');
const selectedNoRoleUsers = ref<any[]>([]);
const manualAssignForm = reactive({ userId: null, roleName: '' });
const isSearchingUsers = ref(false);
const searchResultUsers = ref<any[]>([]);

onMounted(() => {
  store.fetchNoRoleUsers();
});

const searchNoRoleUsers = async (query: string) => {
  if (query && query.length >= 2) {
    isSearchingUsers.value = true;
    try {
      const res: any = await crmStaffManagerService.searchUsersNoRole(query);
      searchResultUsers.value = res.data?.result || res.result || [];
    } catch (e) { console.error(e); } 
    finally { isSearchingUsers.value = false; }
  } else {
    searchResultUsers.value = [];
  }
};

const handleBulkAssign = (roleName: string) => {
  if (selectedNoRoleUsers.value.length === 0) return;
  const userIds = selectedNoRoleUsers.value.map(u => u.id);
  ElMessageBox.confirm(`Bạn có chắc chắn muốn cấp quyền ${roleName} cho ${userIds.length} tài khoản này? Việc này sẽ tự động tạo Không gian làm việc CRM cho họ.`, 'Xác nhận cấp quyền', {
    confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning'
  }).then(async () => {
    const success = await store.assignRolesAction(userIds, roleName);
    if (success) {
      selectedNoRoleUsers.value = [];
      store.fetchNoRoleUsers(); 
      store.fetchStaffStatus(); 
    }
  }).catch(() => {});
};

const handleManualAssign = async () => {
  if (!manualAssignForm.userId || !manualAssignForm.roleName) return;
  const success = await store.assignRolesAction([manualAssignForm.userId], manualAssignForm.roleName);
  if (success) {
    manualAssignForm.userId = null;
    manualAssignForm.roleName = '';
    store.fetchNoRoleUsers(); 
    store.fetchStaffStatus(); 
  }
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
/* Cấu hình nút Tab con bên trong Roles */
:deep(.crm-staff-tabs .el-radio-button__inner) { font-weight: 600; border-radius: 8px !important; margin-right: 8px; border: 1px solid #e2e8f0 !important; box-shadow: none !important; }
:deep(.crm-staff-tabs .el-radio-button.is-active .el-radio-button__inner) { background-color: #4f46e5; border-color: #4f46e5 !important; }
</style>