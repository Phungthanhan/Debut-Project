// frontend/src/modules/customer_relationship_management/pages/components/staff_manager/TabRoles.vue
<template>
  <div class="py-4 px-2">
    <div class="w-full overflow-x-auto mb-6 pb-2">
      <el-radio-group v-model="activeRoleTab" class="crm-staff-tabs whitespace-nowrap flex-nowrap">
        <el-radio-button label="bulk">Cấp Hàng Loạt (Bulk)</el-radio-button>
        <el-radio-button label="manual">Gán Thủ Công (Tìm kiếm)</el-radio-button>
        <el-radio-button label="guide">Hướng dẫn (FAQ)</el-radio-button>
      </el-radio-group>
    </div>

    <!-- TAB 1: CẤP QUYỀN HÀNG LOẠT -->
    <div v-if="activeRoleTab === 'bulk'" class="animate-fade-in">
      <div class="flex flex-col md:flex-row justify-between md:items-center mb-6 bg-indigo-50/50 p-5 rounded-2xl border border-indigo-100 gap-4">
        <div class="flex items-center gap-3">
          <div class="w-12 h-12 bg-white rounded-xl shadow-sm border border-indigo-50 flex items-center justify-center">
            <Users class="w-6 h-6 text-indigo-600" />
          </div>
          <div>
            <p class="font-black text-indigo-900 text-lg">Danh sách nhân sự trống quyền CRM</p>
            <p class="text-xs text-indigo-500 font-medium mt-0.5">Tick chọn các User dưới đây để cấp quyền truy cập hệ thống kinh doanh.</p>
          </div>
        </div>
        
        <el-button 
          type="primary" 
          :disabled="selectedNoRoleUsers.length === 0" 
          :loading="store.isAssigning" 
          @click="handleBulkAssign('SALE')" 
          class="!bg-indigo-600 !border-none !font-black !rounded-xl shadow-md shadow-indigo-200 w-full sm:w-auto px-6 h-11"
        >
          <UserPlus class="w-4 h-4 mr-2" />
          GÁN QUYỀN SALE ({{ selectedNoRoleUsers.length }})
        </el-button>
      </div>

      <div class="w-full overflow-hidden rounded-2xl border border-slate-100 shadow-sm">
        <el-table 
          :data="store.noRoleUsers" 
          @selection-change="(val) => selectedNoRoleUsers = val" 
          class="w-full"
          :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '800', fontSize: '12px', textTransform: 'uppercase' }"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="ID" prop="id" width="80" align="center">
            <template #default="{ row }"><span class="font-bold text-slate-500">#{{ row.id }}</span></template>
          </el-table-column>
          <el-table-column label="Thông tin Tài khoản (Email)" min-width="280">
            <template #default="{ row }">
              <div class="flex items-center gap-3 py-1">
                <div class="w-10 h-10 rounded-xl bg-slate-100 text-slate-500 flex items-center justify-center font-black shadow-sm">
                  {{ row.email ? row.email.charAt(0).toUpperCase() : 'U' }}
                </div>
                <div class="flex flex-col min-w-0">
                  <span class="font-bold text-slate-800 text-sm leading-none mb-1.5 truncate">{{ row.email || 'Chưa cập nhật Email' }}</span>
              
                </div>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- TAB 2: GÁN QUYỀN ĐƠN LẺ THỦ CÔNG -->
    <div v-if="activeRoleTab === 'manual'" class="animate-fade-in max-w-xl mx-auto md:mt-10">
      <div class="bg-white p-6 md:p-8 rounded-[24px] border border-slate-200 shadow-sm relative overflow-hidden">
        <div class="absolute -right-8 -top-8 opacity-[0.03]">
          <Briefcase class="w-48 h-48" />
        </div>
        
        <div class="relative z-10">
          <div class="flex flex-col items-center mb-8">
            <div class="w-16 h-16 bg-indigo-50 rounded-2xl flex items-center justify-center mb-4">
              <UserCheck class="w-8 h-8 text-indigo-600" />
            </div>
            <h3 class="font-black text-slate-800 text-2xl text-center tracking-tight">Gán Quyền Đơn Lẻ</h3>
            <p class="text-slate-500 text-sm font-medium mt-1">Tìm kiếm và chỉ định nhân sự nhanh chóng</p>
          </div>
          
          <el-form label-position="top">
            <el-form-item required>
              <template #label>
                <div class="flex items-center gap-2 font-black text-slate-700 uppercase tracking-widest text-[11px] mb-1">
                  <Search class="w-3.5 h-3.5" /> 1. Chọn tài khoản cần gán quyền
                </div>
              </template>
              <el-select 
                v-model="manualAssignForm.userId" 
                filterable remote reserve-keyword 
                placeholder="Gõ tên, SĐT hoặc email (ít nhất 2 ký tự)..." 
                :remote-method="searchNoRoleUsers" 
                :loading="isSearchingUsers" 
                class="w-full custom-select"
                size="large"
              >
                <el-option v-for="u in searchResultUsers" :key="u.id" :label="`${u.email || u.phone} - ${u.fullName || 'User'}`" :value="u.id" />
              </el-select>
            </el-form-item>
            
            <el-form-item required class="mt-6">
              <template #label>
                <div class="flex items-center gap-2 font-black text-slate-700 uppercase tracking-widest text-[11px] mb-1">
                  <Award class="w-3.5 h-3.5" /> 2. Chức danh sẽ được bổ nhiệm
                </div>
              </template>
              
              <!-- CHỈ CÒN DUY NHẤT LỰA CHỌN SALE -->
              <div class="w-full flex flex-col gap-3">
                <div class="relative p-5 border-2 border-indigo-600 bg-indigo-50/50 rounded-2xl w-full mx-0 shadow-sm cursor-default">
                  <div class="absolute top-4 right-4 bg-indigo-600 text-white w-5 h-5 rounded-full flex items-center justify-center">
                    <Check class="w-3 h-3" stroke-width="3" />
                  </div>
                  <div class="flex flex-col ml-2 pr-8">
                    <span class="font-black text-indigo-900 flex items-center gap-2 text-base">
                      Nhân viên Tuyển Sinh (SALE)
                    </span>
                    <span class="text-sm text-indigo-700/80 mt-1.5 font-medium leading-relaxed">
                      Được cấp bàn làm việc riêng, nhận khách từ Ao chung và quản lý dữ liệu trên bảng Kanban.
                    </span>
                  </div>
                </div>
              </div>
            </el-form-item>
            
            <el-button 
              type="primary" 
              class="w-full !rounded-xl !bg-indigo-600 !border-none !font-black mt-8 h-12 shadow-lg shadow-indigo-200" 
              :loading="store.isAssigning" 
              :disabled="!manualAssignForm.userId" 
              @click="handleManualAssign"
            >
              XÁC NHẬN BỔ NHIỆM
            </el-button>
          </el-form>
        </div>
      </div>
    </div>

    <!-- TAB 3: HƯỚNG DẪN FAQ -->
    <div v-if="activeRoleTab === 'guide'" class="animate-fade-in max-w-3xl mx-auto">
      <el-alert type="info" :closable="false" class="mb-6 !rounded-2xl border border-blue-100 bg-blue-50/80 p-4">
        <template #title>
          <div class="flex items-center gap-2">
            <div class="p-1 bg-blue-200 text-blue-700 rounded-md"><HelpCircle class="w-4 h-4" /></div>
            <span class="font-black text-blue-900 text-base">Tại sao phải Phân Quyền (Roles)?</span>
          </div>
        </template>
        <p class="text-sm text-blue-800 mt-2 font-medium leading-relaxed">
          Hệ thống CRM yêu cầu mỗi User phải có quyền tương ứng để truy cập đúng tính năng. Việc này cũng sẽ kích hoạt luồng tự động khởi tạo Không gian làm việc (Profile sức chứa, bảng thành tích) riêng biệt cho nhân sự đó.
        </p>
      </el-alert>
      
      <el-collapse class="!border-none rounded-2xl overflow-hidden bg-white shadow-sm border border-slate-200">
        <el-collapse-item name="1" class="px-2 md:px-4">
          <template #title>
            <div class="flex items-center gap-2.5 font-bold text-slate-800 text-sm">
              <Briefcase class="w-4 h-4 text-indigo-500" />
              Quyền SALE là gì?
            </div>
          </template>
          <p class="text-sm text-slate-600 px-6 pb-2 leading-relaxed">
            Là nhân sự trực tiếp đem lại doanh thu. Hệ thống sẽ tự động cấp cho tài khoản này: Bàn làm việc Kanban, Bảng đánh giá KPI cá nhân, và đặc quyền hứng khách tự động từ luồng Auto-Distribute (Vét Ao Chung).
          </p>
        </el-collapse-item>
        
        <el-collapse-item name="3" class="px-2 md:px-4 border-t border-slate-100">
          <template #title>
            <div class="flex items-center gap-2.5 font-bold text-slate-800 text-sm">
              <UserMinus class="w-4 h-4 text-rose-500" />
              Làm sao để thu hồi quyền?
            </div>
          </template>
          <p class="text-sm text-slate-600 px-6 pb-2 leading-relaxed">
            Việc gỡ quyền trực tiếp có thể gây đứt gãy luồng Data. Quy trình chuẩn xác nhất: Hãy dùng tính năng <b class="text-indigo-600">"Rút & Chuyển"</b> để bàn giao toàn bộ khách hàng đang chăm dở, sau đó chuyển <b class="text-rose-500">Trạng thái nhận số sang OFF</b> ở Tab "Sức tải".
          </p>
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
import { 
  Users, UserPlus, User, Briefcase, UserCheck, 
  Search, Award, Check, HelpCircle, UserMinus 
} from 'lucide-vue-next';

const store = useCrmStaffManagerStore();

const activeRoleTab = ref('bulk');
const selectedNoRoleUsers = ref<any[]>([]);
// Mặc định luôn là SALE
const manualAssignForm = reactive({ userId: null, roleName: 'SALE' });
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
    store.fetchNoRoleUsers(); 
    store.fetchStaffStatus(); 
  }
};
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

/* Style cho thanh Tabs */
:deep(.crm-staff-tabs .el-radio-button__inner) { 
  font-weight: 700; 
  border-radius: 12px !important; 
  margin-right: 12px; 
  border: 1px solid #e2e8f0 !important; 
  box-shadow: none !important; 
  padding: 10px 20px;
  color: #64748b;
  transition: all 0.2s ease;
}
:deep(.crm-staff-tabs .el-radio-button.is-active .el-radio-button__inner) { 
  background-color: #4f46e5; 
  border-color: #4f46e5 !important; 
  color: white;
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2) !important;
}

/* Ẩn bớt giao diện border-left của select element */
:deep(.custom-select .el-input__wrapper) {
  padding-top: 4px;
  padding-bottom: 4px;
  border-radius: 12px;
}
</style>