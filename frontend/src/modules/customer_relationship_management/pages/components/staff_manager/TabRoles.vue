// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabRoles.vue
<template>
  <div class="py-4 px-2">
    <div class="w-full overflow-x-auto mb-6">
      <el-radio-group v-model="activeRoleTab" class="crm-staff-tabs whitespace-nowrap flex-nowrap">
        <el-radio-button label="bulk">Cấp Hàng Loạt (Bulk)</el-radio-button>
        <el-radio-button label="manual">Gán Thủ Công (Tìm kiếm)</el-radio-button>
        <el-radio-button label="guide">Hướng dẫn (FAQ)</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="activeRoleTab === 'bulk'" class="animate-fade-in">
      <div class="flex flex-col md:flex-row justify-between md:items-center mb-4 bg-indigo-50 p-4 rounded-xl border border-indigo-100 gap-4">
        <div>
          <p class="font-bold text-indigo-900">Danh sách nhân sự chưa được cấp quyền CRM</p>
          <p class="text-xs text-indigo-500 font-medium">Tick chọn các User và phân quyền cho họ.</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-2 w-full md:w-auto">
          <el-button type="success" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('SALE')" class="!font-bold !rounded-lg shadow-sm w-full sm:w-auto">
            Gán quyền SALE ({{ selectedNoRoleUsers.length }})
          </el-button>
          <el-button type="primary" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('OFFICE_STAFF')" class="!bg-indigo-600 !border-none !font-bold !rounded-lg shadow-sm w-full sm:w-auto">
            Gán quyền OFFICE STAFF ({{ selectedNoRoleUsers.length }})
          </el-button>
        </div>
      </div>
      <div class="w-full overflow-x-auto rounded-xl border border-slate-100 shadow-sm">
        <el-table :data="store.noRoleUsers" @selection-change="(val) => selectedNoRoleUsers = val" class="w-full">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="ID" prop="id" width="80" align="center" />
          <el-table-column label="Tên Nhân Sự" prop="fullName" min-width="180" />
          <el-table-column label="Email" prop="email" min-width="200" />
        </el-table>
      </div>
    </div>

    <div v-if="activeRoleTab === 'manual'" class="animate-fade-in max-w-xl mx-auto md:mt-10">
      <div class="bg-white p-6 md:p-8 rounded-2xl border border-slate-200 shadow-sm">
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
                  <span class="font-bold text-slate-800 flex items-center gap-2">
                    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-blue-600"><path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" /></svg>
                    Nhân viên Tuyển Sinh (SALE)
                  </span>
                  <span class="text-xs text-slate-500 mt-1 whitespace-normal">Được cấp bàn làm việc riêng, nhận khách từ Ao chung và quản lý Kanban.</span>
                </div>
              </el-radio>
              <el-radio value="OFFICE_STAFF" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm" border>
                <div class="flex flex-col ml-2">
                  <span class="font-bold text-indigo-700 flex items-center gap-2">
                    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-indigo-500"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 21h19.5m-18-18v18m10.5-18v18m6-13.5V21M6.75 6.75h.75m-.75 3h.75m-.75 3h.75m3-6h.75m-.75 3h.75m-.75 3h.75M6.75 21v-3.375c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125V21M3 3h12m-.75 4.5H21m-3.75 3.75h.008v.008h-.008v-.008zm0 3h.008v.008h-.008v-.008zm0 3h.008v.008h-.008v-.008z" /></svg>
                    Quản trị viên Văn phòng (OFFICE STAFF)
                  </span>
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

    <div v-if="activeRoleTab === 'guide'" class="animate-fade-in max-w-3xl mx-auto">
      <el-alert type="info" :closable="false" class="mb-4 !rounded-xl border border-blue-100 bg-blue-50">
        <template #title>
          <div class="flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-5 h-5 text-blue-600"><path stroke-linecap="round" stroke-linejoin="round" d="M11.25 11.25l.041-.02a.75.75 0 011.063.852l-.708 2.836a.75.75 0 001.063.853l.041-.021M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9-3.75h.008v.008H12V8.25z" /></svg>
            <span class="font-bold text-blue-800">Tại sao phải Phân Quyền (Roles)?</span>
          </div>
        </template>
        <p class="text-xs text-blue-700 mt-2">Hệ thống CRM yêu cầu mỗi User phải có quyền tương ứng để truy cập đúng tính năng. Việc này cũng tự động tạo Không gian làm việc (Profile) cho họ.</p>
      </el-alert>
      <el-collapse class="!border-none rounded-xl overflow-hidden bg-white shadow-sm border border-slate-200">
        <el-collapse-item name="1" class="px-2 md:px-4">
          <template #title>
            <div class="flex items-center gap-2 font-bold text-slate-700">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-blue-500"><path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" /></svg>
              Quyền SALE là gì?
            </div>
          </template>
          <p class="text-sm text-slate-600 px-4">Là nhân sự trực tiếp đem lại doanh thu. Có bàn làm việc Kanban, có bảng KPI, được tự động hứng khách từ luồng Auto-Distribute.</p>
        </el-collapse-item>
        <el-collapse-item name="2" class="px-2 md:px-4 border-t border-slate-100">
          <template #title>
            <div class="flex items-center gap-2 font-bold text-slate-700">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-indigo-500"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 21h19.5m-18-18v18m10.5-18v18m6-13.5V21M6.75 6.75h.75m-.75 3h.75m-.75 3h.75m3-6h.75m-.75 3h.75m-.75 3h.75M6.75 21v-3.375c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125V21M3 3h12m-.75 4.5H21m-3.75 3.75h.008v.008h-.008v-.008zm0 3h.008v.008h-.008v-.008zm0 3h.008v.008h-.008v-.008z" /></svg>
              Quyền OFFICE STAFF khác gì?
            </div>
          </template>
          <p class="text-sm text-slate-600 px-4">Là nhân sự hỗ trợ nội bộ. Không bị áp KPI, không nhận khách tự động, nhưng được phép view dữ liệu và xem báo cáo để phục vụ Kế toán/Hành chính.</p>
        </el-collapse-item>
        <el-collapse-item name="3" class="px-2 md:px-4 border-t border-slate-100">
          <template #title>
            <div class="flex items-center gap-2 font-bold text-slate-700">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 text-rose-500"><path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" /></svg>
              Làm sao để thu hồi quyền?
            </div>
          </template>
          <p class="text-sm text-slate-600 px-4">Việc gỡ quyền trực tiếp có thể gây đứt gãy luồng Data. Hãy dùng tính năng <b>"Rút & Chuyển"</b> để bàn giao khách, sau đó <b>Tắt (OFF) Trạng thái nhận số</b> của họ ở Tab "Sức tải".</p>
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
:deep(.crm-staff-tabs .el-radio-button__inner) { font-weight: 600; border-radius: 8px !important; margin-right: 8px; border: 1px solid #e2e8f0 !important; box-shadow: none !important; }
:deep(.crm-staff-tabs .el-radio-button.is-active .el-radio-button__inner) { background-color: #4f46e5; border-color: #4f46e5 !important; }
</style>