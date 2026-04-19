<template>
  <div
    class="student-list-section h-full flex flex-col custom-inherit-font bg-white rounded-2xl p-2"
  >
    <div class="flex justify-between items-center mb-5 px-2">
      <div class="flex items-center gap-3">
        <div
          class="w-10 h-10 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center border border-blue-100 shadow-inner"
        >
          <el-icon :size="20"><UserFilled /></el-icon>
        </div>
        <div>
          <h3 class="text-lg font-extrabold text-slate-800 tracking-tight">
            Học viên chính thức
          </h3>
          <p class="text-xs font-medium text-slate-500 mt-0.5">
            Sĩ số hiện tại: <b class="text-blue-600">{{ students.length }}</b>
          </p>
        </div>
      </div>
      <el-button
        type="primary"
        class="!rounded-xl !font-bold shadow-sm"
        @click="openAddModal"
      >
        <el-icon class="mr-1.5"><Plus /></el-icon> Thêm học viên
      </el-button>
    </div>

    <div
      class="flex-1 overflow-hidden border border-slate-100 rounded-2xl shadow-sm"
    >
      <el-table
        :data="students"
        style="width: 100%; height: 100%"
        v-loading="loading"
        class="custom-clean-table"
        :header-cell-style="{
          background: '#f8fafc',
          color: '#64748b',
          fontWeight: '700',
          textTransform: 'uppercase',
          fontSize: '11px',
          letterSpacing: '0.05em',
          borderBottom: '1px solid #f1f5f9',
        }"
        :cell-style="{ borderBottom: '1px solid #f1f5f9' }"
      >
        <el-table-column type="index" width="60" align="center">
          <template #default="scope">
            <span class="text-slate-400 font-bold text-xs">{{
              scope.$index + 1
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thông tin Học viên" min-width="280">
          <template #default="{ row }">
            <div class="flex items-center gap-3 py-1">
              <el-avatar
                :size="40"
                :src="row.studentAvatar"
                icon="UserFilled"
                class="bg-blue-50 text-blue-500 ring-2 ring-blue-50/50"
              />
              <div class="flex flex-col">
                <span class="font-extrabold text-slate-800">{{
                  row.studentName || "---"
                }}</span>
                <span class="text-xs text-slate-500 font-medium">{{
                  row.studentEmail || "---"
                }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Số điện thoại" width="160">
          <template #default="{ row }">
            <span class="font-mono text-slate-700 font-medium">{{
              row.studentPhone || "---"
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Ngày đăng ký" width="150">
          <template #default="{ row }">
            <span class="text-sm text-slate-600">{{
              formatDate(row.createdAt)
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getStatusColor(row.status)"
              effect="light"
              class="!rounded-md !px-3 font-bold border-none shadow-sm"
            >
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Xóa" width="80" align="center">
          <template #default="{ row }">
            <div v-if="['REGISTERED', 'STUDYING'].includes(row.status) && props.classStatus !== 'CONFIRMED'">
              <el-popconfirm
                title="Xóa học viên khỏi lớp?"
                width="200"
                confirm-button-type="danger"
                @confirm="handleRemove(row.studentId)"
              >
                <template #reference>
                  <el-button
                    type="danger"
                    plain
                    circle
                    size="small"
                    icon="Delete"
                    class="hover:!bg-rose-50"
                  />
                </template>
              </el-popconfirm>
            </div>
            
            <div v-else>
               <el-tooltip content="Không thể thao tác ở trạng thái này" placement="top">
                  <el-button
                    disabled
                    type="info"
                    plain
                    circle
                    size="small"
                    icon="Lock"
                  />
                </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      title="🧑‍🎓 Thêm học viên vào lớp"
      width="750px"
      destroy-on-close
      append-to-body
      class="premium-dialog custom-inherit-font"
    >
      <div class="px-2">
        <div class="flex gap-3 mb-5">
          <el-input
            v-model="searchQuery"
            placeholder="Nhập tên, email để tìm kiếm người dùng hệ thống..."
            clearable
            class="flex-1 premium-input"
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #prefix
              ><el-icon class="text-slate-400"><Search /></el-icon
            ></template>
          </el-input>
          <el-button
            type="primary"
            size="large"
            class="!rounded-xl !px-6 !font-bold"
            @click="handleSearch"
            :loading="searching"
          >
            Tìm kiếm
          </el-button>
        </div>

        <div
          class="border border-slate-200 rounded-xl overflow-hidden shadow-sm"
        >
          <el-table
            :data="userSearchResults"
            height="320"
            @selection-change="handleSelectionChange"
            row-key="id"
            class="custom-clean-table"
            :header-cell-style="{
              background: '#f8fafc',
              color: '#64748b',
              fontWeight: '700',
              fontSize: '12px',
            }"
          >
            <el-table-column
              type="selection"
              width="55"
              align="center"
              reserve-selection
            />
            <el-table-column label="Học viên khả dụng">
              <template #default="{ row }">
                <div class="flex items-center gap-3">
                  <el-avatar
                    :size="32"
                    :src="getUserAvatar(row)"
                    icon="UserFilled"
                    class="bg-slate-100 text-slate-400"
                  />
                  <div>
                    <div class="font-bold text-slate-800 text-sm">
                      {{ getUserName(row) }}
                    </div>
                    <div class="text-xs text-slate-500">{{ row.email }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="SĐT" width="140">
              <template #default="{ row }">
                <span class="font-mono text-sm text-slate-600">{{
                  getUserPhone(row)
                }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div
          class="mt-5 p-4 bg-indigo-50 border border-indigo-100 rounded-xl flex justify-between items-center shadow-inner"
        >
          <div class="flex items-center gap-2 text-indigo-800">
            <el-icon class="text-lg"><UserFilled /></el-icon>
            <span class="text-sm font-medium"
              >Đã chọn:
              <b class="text-base font-extrabold">{{
                multipleSelection.length
              }}</b>
              học viên</span
            >
          </div>
          <span class="text-xs text-indigo-500"
            >Người dùng đã có trong lớp sẽ bị ẩn khỏi kết quả tìm kiếm.</span
          >
        </div>
      </div>

      <template #footer>
        <div
          class="flex justify-end gap-3 pt-4 border-t border-slate-100 mt-2 custom-inherit-font"
        >
          <el-button
            size="large"
            class="!rounded-xl hover:bg-slate-50"
            @click="dialogVisible = false"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            size="large"
            class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none"
            style="
              background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
            "
            @click="confirmAndSubmit"
            :loading="submitting"
            :disabled="multipleSelection.length === 0"
          >
            Thêm vào lớp
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/shared/services/request";
import dayjs from "dayjs";
import { UserFilled, Search, Delete, Plus } from "@element-plus/icons-vue";

const props = defineProps<{ 
  classId: number | string,
  classStatus?: string 
}>();
const students = ref<any[]>([]);
const loading = ref(false);

const dialogVisible = ref(false);
const searching = ref(false);
const submitting = ref(false);
const searchQuery = ref("");
const userSearchResults = ref<any[]>([]);
const multipleSelection = ref<any[]>([]);

const getStudentName = (profile: any) => {
  if (!profile) return "---";
  if (profile.fullName) return profile.fullName;
  if (profile.user && profile.user.fullName) return profile.user.fullName;
  return "---";
};
const getStudentPhone = (profile: any) => {
  if (!profile) return "---";
  if (profile.phone) return profile.phone;
  if (profile.user && profile.user.phone) return profile.user.phone;
  return "---";
};
const getStudentAvatar = (profile: any) => {
  if (profile?.avatar) return profile.avatar;
  if (profile?.user?.avatar) return profile.user.avatar;
  return "";
};

const getUserName = (user: any) => {
  if (user.studentProfile && user.studentProfile.fullName)
    return user.studentProfile.fullName;
  return user.fullName || user.username;
};
const getUserAvatar = (user: any) => {
  return user.studentProfile?.avatar || user.avatar || "";
};
const getUserPhone = (user: any) => {
  return user.studentProfile?.phone || user.phone || "";
};

const loadClassStudents = async () => {
  if (!props.classId) return;
  loading.value = true;
  try {
    const res: any = await request.get(
      `/admin/classes/${props.classId}/registrations`,
    );
    students.value = res.result || [];
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

defineExpose({ reload: loadClassStudents });

const openAddModal = () => {
  dialogVisible.value = true;
  searchQuery.value = "";
  userSearchResults.value = [];
  multipleSelection.value = [];
  handleSearch();
};

const handleSearch = async () => {
  searching.value = true;
  try {
    const res: any = await request.get("/admin/users/search", {
      params: { q: searchQuery.value },
    });
    const currentIds = students.value
      .filter((s) => s.status !== "CANCELLED")
      .map((s) => s.studentProfile?.user?.id);
    userSearchResults.value = (res.result || []).filter(
      (u: any) => !currentIds.includes(u.id),
    );
  } catch (e) {
  } finally {
    searching.value = false;
  }
};

const handleSelectionChange = (val: any[]) => {
  multipleSelection.value = val;
};

const confirmAndSubmit = () => {
  ElMessageBox.confirm(
    `Thêm ${multipleSelection.value.length} học viên vào lớp?`,
    "Xác nhận",
    { confirmButtonText: "Thêm ngay", cancelButtonText: "Hủy", type: "info" },
  )
    .then(() => {
      submitBulkAdd();
    })
    .catch(() => {});
};

const submitBulkAdd = async () => {
  submitting.value = true;
  let success = 0,
    fail = 0;
  for (const user of multipleSelection.value) {
    try {
      await request.post(`/admin/classes/${props.classId}/registrations`, {
        studentId: user.id,
      });
      success++;
    } catch (e) {
      fail++;
    }
  }
  submitting.value = false;
  dialogVisible.value = false;
  if (success > 0) {
    ElMessage.success(`Đã thêm ${success} học viên!`);
    loadClassStudents();
  }
  if (fail > 0)
    ElMessage.warning(
      `${fail} người không thêm được (Có thể chưa có Profile).`,
    );
};

const handleRemove = async (studentId: number) => {
  if (!studentId) return ElMessage.error("Lỗi dữ liệu học viên");
  try {
    await request.delete(
      `/admin/classes/${props.classId}/registrations/${studentId}`,
    );
    ElMessage.success("Đã xóa học viên");
    loadClassStudents();
  } catch (e) {
    ElMessage.error("Lỗi xóa học viên");
  }
};

const getStatusColor = (s: string) =>
  ({
    REGISTERED: "success",
    PENDING_PAYMENT: "warning",
    STUDYING: "primary",
    CANCELLED: "danger",
  })[s] || "info";
const formatDate = (d: string) => (d ? dayjs(d).format("DD/MM/YYYY") : "");

watch(
  () => props.classId,
  (newVal) => {
    if (newVal) loadClassStudents();
  },
  { immediate: true },
);
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-indigo-glow {
  box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
}

/* Custom Inputs Premium */
:deep(.premium-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset;
  background-color: #fff;
}

/* Custom Dialog Premium */
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
  font-weight: 800;
  font-family: inherit !important;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  font-family: inherit !important;
}

/* Custom Table không viền cứng */
:deep(.custom-clean-table.el-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-bg-color: transparent;
}
:deep(.custom-clean-table.el-table th.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table td.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table::before),
:deep(.custom-clean-table.el-table::after) {
  display: none;
}
</style>
