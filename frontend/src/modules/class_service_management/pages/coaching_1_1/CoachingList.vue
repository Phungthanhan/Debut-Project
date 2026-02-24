<script setup lang="ts">
import { ref, onMounted, watch, computed } from "vue";
import { ElMessageBox } from 'element-plus';
import { Plus, Notebook } from '@element-plus/icons-vue';
import DataTable from "@/shared/components/base/BaseTable.vue";
import CoachingFormModal from "./CoachingFormModal.vue";
import CoachingScheduleModal from "./CoachingScheduleModal.vue";
import CoachingFilter from "./CoachingFilter.vue";
import CoachingDetailModal from "./CoachingDetailModal.vue";
import { useCoachingColumns } from "../../services/coaching.config";
import { UserService, type UserShortInfo } from "@/modules/user/services/user.service";

// 👇 1. Import Store
import { useCoachingStore } from "@/modules/class_service_management/stores/coaching.store";
import { storeToRefs } from "pinia";
import type { CoachingSession } from "../../services/coaching.service";

const store = useCoachingStore();
// 👇 2. Destructuring State từ Store
const { sessions, loading, total, filters } = storeToRefs(store);

const students = ref<UserShortInfo[]>([]);
const instructors = ref<UserShortInfo[]>([]);
const currentUser = ref<any>(null);

// Pagination Local (Vì Store chỉ quản lý data và filter)
const currentPage = ref(1);
const pageSize = ref(10);

const showFormModal = ref(false);
const showScheduleModal = ref(false);
const showDetailModal = ref(false);
const selectedSession = ref<CoachingSession | undefined>();

const isAdmin = computed(() => {
  if (!currentUser.value || !currentUser.value.roles) return false;
  const roles = currentUser.value.roles;
  if (!Array.isArray(roles)) return false;
  return roles.some((r: any) => {
    let roleName = typeof r === 'string' ? r : (typeof r === 'object' && r !== null ? (r.name || r.authority || '') : '');
    return ['SUPER_ADMIN', 'OFFICE_ADMIN', 'ROLE_SUPER_ADMIN', 'ROLE_OFFICE_ADMIN'].includes(roleName.toUpperCase());
  });
});

// 👇 3. Gọi Action từ Store
const loadData = () => {
  store.fetchSessions(currentPage.value, pageSize.value);
};

const loadUsers = async () => {
  try {
    const [resS, resI] = await Promise.all([
      UserService.getByRole('STUDENT') as any,
      UserService.getByRole('INSTRUCTOR') as any
    ]);
    students.value = (resS.result && Array.isArray(resS.result.content)) ? resS.result.content : (resS.result || []);
    instructors.value = (resI.result && Array.isArray(resI.result.content)) ? resI.result.content : (resI.result || []);
  } catch { }
};

const fetchCurrentUser = async () => {
  try {
    const res: any = await UserService.getMyInfo();
    if (res && res.result) currentUser.value = res.result;
  } catch (e) { console.error("Lỗi lấy thông tin user", e); }
};

// Handlers mở Modal
const openCreate = () => { selectedSession.value = undefined; showFormModal.value = true; };
const openEdit = (row: CoachingSession) => { selectedSession.value = row; showFormModal.value = true; };
const openSchedule = (row: CoachingSession) => { selectedSession.value = row; showScheduleModal.value = true; };
const openDetail = (row: CoachingSession) => { selectedSession.value = row; showDetailModal.value = true; };

// 👇 4. Refactor Delete dùng Store
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm("Bạn có chắc muốn xóa phiên này?", "Cảnh báo Xóa", { confirmButtonText: 'Xóa', cancelButtonText: 'Hủy', type: 'warning' });
    const success = await store.deleteSession(id);
    // Nếu xóa thành công và trang hiện tại trống -> lùi 1 trang
    if (success && sessions.value.length === 0 && currentPage.value > 1) {
      currentPage.value--;
      loadData();
    } else if (success) {
      // Load lại để đảm bảo phân trang đúng
      loadData();
    }
  } catch { }
};

// 👇 5. Refactor Change Status dùng Store
const changeStatus = async (row: any, action: 'confirm' | 'cancel' | 'complete') => {
  if (!row.id) return;
  try {
    let success = false;
    if (action === 'confirm') {
      await ElMessageBox.confirm(`Duyệt và mở lịch cho phiên này?`, "Duyệt Phiên", { confirmButtonText: 'Duyệt', type: 'info' });
      success = await store.changeStatus(row.id, 'confirm');
    } else if (action === 'cancel') {
      const { value } = await ElMessageBox.prompt('Nhập lý do hủy', 'Xác nhận hủy', { confirmButtonText: 'Hủy lịch', inputPattern: /\S+/, inputErrorMessage: 'Lý do không được để trống' });
      success = await store.changeStatus(row.id, 'cancel', value);
    } else if (action === 'complete') {
      await ElMessageBox.confirm(`Xác nhận hoàn thành?`, "Hoàn thành", { confirmButtonText: 'Xác nhận', type: 'success' });
      success = await store.changeStatus(row.id, 'complete');
    }

    if (success) loadData();
  } catch (e) {
    // User bấm cancel dialog thì không làm gì
  }
};

const columns = computed(() => useCoachingColumns(students.value, instructors.value, { onEdit: openEdit, onDelete: handleDelete, onSchedule: openSchedule, onChangeStatus: changeStatus, onViewDetail: openDetail }, isAdmin.value));

// Watch Filters thay đổi trong Store (vì v-model bind trực tiếp vào filters của store)
watch(() => filters.value, () => { currentPage.value = 1; loadData(); }, { deep: true });

const handleSizeChange = (val: number) => { pageSize.value = val; currentPage.value = 1; loadData(); };
const handleCurrentChange = (val: number) => { currentPage.value = val; loadData(); };

onMounted(() => { loadData(); loadUsers(); fetchCurrentUser(); });
</script>

<template>
  <div class="page bg-gray-50 min-h-screen">
    <div class="container mx-auto py-8 px-4">

      <div class="mb-8 flex flex-col md:flex-row justify-between items-end md:items-center gap-6">
        <div>
          <h1
            class="text-3xl font-bold tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600 flex items-center gap-3">
            <el-icon class="text-blue-600">
              <Notebook />
            </el-icon> Quản Lý Coaching 1:1
          </h1>
          <p class="text-gray-500 mt-2 text-base font-medium">
            Theo dõi lịch trình, học phí và tiến độ đào tạo cá nhân.
          </p>
        </div>

        <el-button type="primary" size="large" @click="openCreate"
          class="!rounded-full !font-bold !px-8 !py-5 transition-transform hover:scale-105 shadow-lg shadow-blue-500/30">
          <el-icon class="mr-2">
            <Plus />
          </el-icon> Tạo Phiên Mới
        </el-button>
      </div>

      <div class="ui-card bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden min-h-[600px]">
        <div class="p-1">
          <CoachingFilter v-model:search="filters.search" v-model:status="filters.status"
            v-model:priceRange="filters.priceRange" v-model:dateRange="filters.dateRange" />
        </div>

        <div v-loading="loading" element-loading-text="Đang tải dữ liệu..." class="px-5 pb-5 min-h-[300px]">
          <DataTable v-if="sessions.length > 0" :data="sessions" :columns="columns"
            class="coaching-table rounded-lg border border-gray-100 overflow-hidden"
            header-cell-class-name="!bg-gray-50 !text-gray-700 !font-bold !uppercase !text-xs !py-4"
            row-class-name="hover:bg-blue-50/30 transition-colors" />

          <el-empty v-else-if="!loading && sessions.length === 0" description="Chưa có dữ liệu nào." :image-size="160">
            <template #extra>
              <el-button v-if="filters.search || filters.status"
                @click="() => { filters.search = ''; filters.status = '' }">Xóa bộ lọc</el-button>
            </template>
          </el-empty>
        </div>

        <div v-if="total > 0" class="flex justify-end border-t border-gray-100 py-4 px-6 bg-gray-50">
          <ElPagination v-model:current-page="currentPage" v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50, 100]" :background="true" layout="total, sizes, prev, pager, next, jumper"
            :total="total" @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>

      <CoachingFormModal v-model="showFormModal" :session-data="selectedSession" @success="loadData" />
      <CoachingScheduleModal v-model="showScheduleModal" :session-data="selectedSession" @success="loadData" />
      <CoachingDetailModal v-model="showDetailModal" :session-data="selectedSession" />

    </div>
  </div>
</template>

<style scoped>

</style>