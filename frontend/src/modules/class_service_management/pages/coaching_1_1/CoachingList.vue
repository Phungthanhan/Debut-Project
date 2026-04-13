<script setup lang="ts">
import { ref, onMounted, watch, computed } from "vue";
import { ElMessageBox } from "element-plus";
import { Plus, Notebook } from "@element-plus/icons-vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import CoachingFormModal from "./CoachingFormModal.vue";
import CoachingScheduleModal from "./CoachingScheduleModal.vue";
import CoachingFilter from "./CoachingFilter.vue";
import CoachingDetailModal from "./CoachingDetailModal.vue";
import { useCoachingColumns } from "../../services/coaching.config";
import {
  UserService,
  type UserShortInfo,
} from "@/modules/Profiles_roles/services/user.service";
import { useCoachingStore } from "@/modules/class_service_management/stores/coaching.store";
import { storeToRefs } from "pinia";
import { type CoachingSession } from "../../services/coaching.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const store = useCoachingStore();
const { sessions, loading, total, filters } = storeToRefs(store);

const students = ref<UserShortInfo[]>([]);
const instructors = ref<UserShortInfo[]>([]);
const operators = ref<UserShortInfo[]>([]);
const currentUser = ref<any>(null);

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
    const roleName =
      typeof r === "string"
        ? r
        : typeof r === "object" && r !== null
          ? r.name || r.authority || ""
          : "";
    return [
      "SUPER_ADMIN",
      "OFFICE_ADMIN",
      "ROLE_SUPER_ADMIN",
      "ROLE_OFFICE_ADMIN",
    ].includes(roleName.toUpperCase());
  });
});

const loadData = () => {
  store.fetchSessions(currentPage.value, pageSize.value);
};

const loadUsers = async () => {
  try {
    // Chạy song song 3 API cùng lúc để tăng tốc độ tải trang
    const [resS, resI, resO] = await Promise.allSettled([
      UserService.getByRole("STUDENT"),
      UserService.getByRole("INSTRUCTOR"),
      UserService.getAvailableOperators(),
    ]);

    // Gán dữ liệu Học viên
    if (resS.status === "fulfilled") {
      const data: any = resS.value;
      students.value =
        data?.data?.result?.content ||
        data?.result?.content ||
        data?.result ||
        [];
    }

    // Gán dữ liệu Giảng viên
    if (resI.status === "fulfilled") {
      const data: any = resI.value;
      instructors.value =
        data?.data?.result?.content ||
        data?.result?.content ||
        data?.result ||
        [];
    }

    // Gán dữ liệu Operator (Điều phối viên)
    if (resO.status === "fulfilled") {
      const data: any = resO.value;
      operators.value = data?.data?.result || data?.result || [];
    }
  } catch (error) {
    console.error("Lỗi chung khi load users:", error);
  }
};

const fetchCurrentUser = async () => {
  try {
    const res: any = await UserService.getMyInfo();
    if (res && res.result) currentUser.value = res.result;
  } catch (e) {
    console.error("Lỗi lấy thông tin user", e);
  }
};

const openCreate = () => {
  selectedSession.value = undefined;
  showFormModal.value = true;
};
const openEdit = (row: CoachingSession) => {
  selectedSession.value = row;
  showFormModal.value = true;
};
const openSchedule = (row: CoachingSession) => {
  selectedSession.value = row;
  showScheduleModal.value = true;
};
const openDetail = (row: CoachingSession) => {
  selectedSession.value = row;
  showDetailModal.value = true;
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc muốn xóa phiên này?",
      "Cảnh báo Xóa",
      { confirmButtonText: "Xóa", cancelButtonText: "Hủy", type: "warning" },
    );
    const success = await store.deleteSession(id);
    if (success && sessions.value.length === 0 && currentPage.value > 1) {
      currentPage.value--;
      loadData();
    } else if (success) {
      loadData();
    }
  } catch {}
};

const changeStatus = async (
  row: any,
  action: "confirm" | "cancel" | "complete",
) => {
  if (!row.id) return;
  try {
    let success = false;
    if (action === "confirm") {
      await ElMessageBox.confirm(
        `Duyệt và mở lịch cho phiên này?`,
        "Duyệt Phiên",
        { confirmButtonText: "Duyệt", type: "info" },
      );
      success = await store.changeStatus(row.id, "confirm");
    } else if (action === "cancel") {
      const { value } = await ElMessageBox.prompt(
        "Nhập lý do hủy phiên coaching này",
        "Xác nhận hủy",
        {
          confirmButtonText: "Hủy lịch",
          cancelButtonText: "Đóng",
          inputValidator: (val) => {
            if (!val || val.trim() === "") return "Lý do không được để trống!";
            if (val.length < 5) return "Lý do phải có ít nhất 5 ký tự!";
            if (val.length > 255) return "Lý do không được vượt quá 255 ký tự!";
            if (/[<>]/.test(val))
              return "Lý do không được chứa ký tự đặc biệt (<, >)!";
            return true;
          },
        },
      );
      success = await store.changeStatus(row.id, "cancel", value);
    } else if (action === "complete") {
      await ElMessageBox.confirm(`Xác nhận hoàn thành?`, "Hoàn thành", {
        confirmButtonText: "Xác nhận",
        type: "success",
      });
      success = await store.changeStatus(row.id, "complete");
    }
    if (success) loadData();
  } catch (e) {}
};

const columns = computed(() => {
  return useCoachingColumns(
    students.value,
    instructors.value,
    operators.value,
    {
      onEdit: openEdit,
      onDelete: handleDelete,
      onSchedule: openSchedule,
      onChangeStatus: changeStatus,
      onViewDetail: openDetail,
    },
    isAdmin.value,
    authStore.hasPermission,
  );
});

watch(
  () => filters.value,
  () => {
    currentPage.value = 1;
    loadData();
  },
  { deep: true },
);

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  currentPage.value = 1;
  loadData();
};
const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  loadData();
};

onMounted(() => {
  loadData();
  loadUsers();
  fetchCurrentUser();
});
</script>

<template>
  <div
    class="page min-h-screen bg-gradient-to-br from-slate-50 via-blue-50/40 to-indigo-50/60"
  >
    <div class="mx-auto max-w-[1440px] px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
      <div
        class="mb-7 overflow-hidden rounded-[28px] border border-white/70 bg-white/85 shadow-xl shadow-blue-100/60 backdrop-blur"
      >
        <div
          class="flex flex-col gap-6 px-6 py-6 md:flex-row md:items-center md:justify-between lg:px-8"
        >
          <div class="min-w-0">
            <div
              class="mb-3 inline-flex items-center gap-2 rounded-full border border-blue-100 bg-blue-50 px-3 py-1 text-xs font-bold uppercase tracking-[0.2em] text-blue-700"
            >
              <el-icon>
                <Notebook />
              </el-icon>
              Coaching Center
            </div>
            <h1
              class="flex items-center gap-3 text-2xl font-black tracking-tight text-slate-900 sm:text-3xl lg:text-4xl"
            >
              Quản Lý Coaching 1:1
            </h1>
            <p
              class="mt-3 max-w-2xl text-sm font-medium leading-6 text-slate-500 sm:text-base"
            >
              Theo dõi lịch trình, học phí, trạng thái vận hành và tiến độ đào
              tạo cá nhân trong một màn hình cân đối.
            </p>
          </div>

          <div
            class="flex w-full flex-col gap-3 sm:w-auto sm:flex-row sm:items-center"
          >
            <div
              class="rounded-2xl border border-slate-100 bg-slate-50/80 px-4 py-3 text-sm text-slate-600"
            >
              <div
                class="text-xs font-semibold uppercase tracking-wide text-slate-400"
              >
                Tổng phiên
              </div>
              <div class="mt-1 text-2xl font-black text-slate-900">
                {{ total }}
              </div>
            </div>
            <el-button
              v-permission="'COACHING_CREATE'"
              type="primary"
              size="large"
              @click="openCreate"
              class="!h-12 !rounded-2xl !px-6 !font-bold shadow-lg shadow-blue-500/25 transition-all hover:-translate-y-0.5 hover:shadow-xl hover:shadow-blue-500/30"
            >
              <el-icon class="mr-2">
                <Plus />
              </el-icon>
              Tạo Phiên Mới
            </el-button>
          </div>
        </div>
      </div>

      <div
        class="ui-card min-h-[620px] overflow-hidden rounded-[28px] border border-white/80 bg-white/95 shadow-xl shadow-slate-200/70 backdrop-blur"
      >
        <div class="border-b border-slate-100 bg-slate-50/50 p-5">
          <CoachingFilter
            v-model:search="filters.search"
            v-model:status="filters.status"
            v-model:priceRange="filters.priceRange"
            v-model:dateRange="filters.dateRange"
            v-model:studentId="filters.studentId"
            v-model:instructorId="filters.instructorId"
            v-model:operatorId="filters.operatorId"
            v-model:sortBy="filters.sortBy"
            :students="students"
            :instructors="instructors"
            :operators="operators"
          />
        </div>

        <div
          v-loading="loading"
          element-loading-text="Đang tải dữ liệu..."
          class="min-h-[360px] px-5 py-5 lg:px-6"
        >
          <DataTable
            v-if="sessions.length > 0"
            :data="sessions"
            :columns="columns"
            class="coaching-table overflow-hidden rounded-2xl border border-slate-100"
            header-cell-class-name="!bg-slate-50 !text-slate-600 !font-black !uppercase !tracking-wide !text-xs !py-4"
          />

          <el-empty
            v-else-if="!loading && sessions.length === 0"
            description="Chưa có dữ liệu nào."
            :image-size="170"
            class="py-14"
          >
            <template #extra>
              <el-button
                v-if="filters.search || filters.status"
                type="primary"
                plain
                @click="
                  () => {
                    filters.search = '';
                    filters.status = '';
                  }
                "
                >Xóa bộ lọc</el-button
              >
            </template>
          </el-empty>
        </div>

        <div
          v-if="total > 0"
          class="flex flex-col gap-3 border-t border-slate-100 bg-slate-50/80 px-5 py-4 sm:flex-row sm:items-center sm:justify-between lg:px-6"
        >
          <span class="text-sm font-medium text-slate-500"
            >Hiển thị và điều hướng danh sách phiên coaching</span
          >
          <ElPagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50, 100]"
            :background="true"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <CoachingFormModal
        v-model="showFormModal"
        :session-data="selectedSession"
        @success="loadData"
      />
      <CoachingScheduleModal
        v-model="showScheduleModal"
        :session-data="selectedSession"
        @success="loadData"
      />
      <CoachingDetailModal
        v-model="showDetailModal"
        :session-data="selectedSession"
      />
    </div>
  </div>
</template>

<style scoped>
.page {
  color: #0f172a;
}

:deep(.coaching-table .el-table__inner-wrapper::before) {
  display: none;
}

:deep(.coaching-table .el-table__row td) {
  padding: 14px 0;
}

:deep(.el-pagination.is-background .el-pager li),
:deep(.el-pagination.is-background button) {
  border-radius: 10px;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.24);
}
</style>
