<template>
  <div
    class="student-list-section mt-6 bg-white p-5 rounded shadow border border-gray-200"
  >
    <div class="flex justify-between items-center mb-4 pb-4 border-b">
      <h3 class="text-lg font-bold text-blue-700">
        2. Quản lý Học viên ({{ students.length }})
      </h3>
      <el-button type="primary" icon="Plus" @click="openAddModal">
        Thêm học viên
      </el-button>
    </div>

    <el-table
      :data="students"
      border
      stripe
      style="width: 100%"
      v-loading="loading"
    >
      <el-table-column type="index" width="50" align="center" />

      <el-table-column label="Học viên" min-width="250">
        <template #default="{ row }">
          <div class="flex items-center gap-3">
            <el-avatar
              :size="32"
              :src="row.studentAvatar"
              icon="UserFilled"
              class="bg-blue-100 text-blue-600"
            />
            <div>
              <div class="font-bold text-gray-800">
                {{ row.studentName }}
              </div>
              <div class="text-xs text-gray-500">
                {{ row.studentEmail }}
              </div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="SĐT" width="120">
        <template #default="{ row }">
          {{ row.studentPhone }}
        </template>
      </el-table-column>

      <el-table-column label="Trạng thái" width="150" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusColor(row.status)" effect="plain">{{
            row.status
          }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Ngày ĐK" width="150">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>

      <el-table-column label="Xóa" width="80" align="center">
        <template #default="{ row }">
          <div v-if="row.status !== 'CANCELLED'">
            <el-popconfirm
              title="Xóa học viên này khỏi lớp?"
              width="200"
              @confirm="handleRemove(row.studentId)"
            >
              <template #reference>
                <el-button
                  type="danger"
                  icon="Delete"
                  circle
                  size="small"
                  plain
                />
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      title="Thêm học viên vào lớp"
      width="700px"
      destroy-on-close
      append-to-body
    >
      <div class="flex gap-2 mb-4">
        <el-input
          v-model="searchQuery"
          placeholder="Tìm tên, email..."
          prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch" :loading="searching"
          >Tìm kiếm</el-button
        >
      </div>

      <el-table
        :data="userSearchResults"
        height="300"
        border
        @selection-change="handleSelectionChange"
        row-key="id"
      >
        <el-table-column type="selection" width="55" reserve-selection />
        <el-table-column label="Học viên">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-avatar
                :size="28"
                :src="getUserAvatar(row)"
                icon="UserFilled"
              />
              <div>
                <div class="font-bold">{{ getUserName(row) }}</div>
                <div class="text-xs text-gray-500">{{ row.email }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="SĐT" width="120">
          <template #default="{ row }">{{ getUserPhone(row) }}</template>
        </el-table-column>
      </el-table>

      <div
        class="mt-4 p-2 bg-blue-50 text-blue-800 text-sm rounded flex justify-between items-center"
      >
        <span
          >Đang chọn: <b>{{ multipleSelection.length }}</b> học viên</span
        >
      </div>

      <template #footer>
        <el-button @click="dialogVisible = false">Hủy</el-button>
        <el-button
          type="primary"
          @click="confirmAndSubmit"
          :loading="submitting"
          :disabled="multipleSelection.length === 0"
        >
          Thêm vào lớp
        </el-button>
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

const props = defineProps<{ classId: number | string }>();
const students = ref<any[]>([]);
const loading = ref(false);

const dialogVisible = ref(false);
const searching = ref(false);
const submitting = ref(false);
const searchQuery = ref("");
const userSearchResults = ref<any[]>([]);
const multipleSelection = ref<any[]>([]);

// --- 🔥 HÀM HELPER CHO BẢNG DANH SÁCH (Input: Profile) ---
const getStudentName = (profile: any) => {
  if (!profile) return "---";
  // Profile có fullName thì lấy
  if (profile.fullName) return profile.fullName;
  // Nếu không, moi user ra lấy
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

// --- 🔥 HÀM HELPER CHO MODAL SEARCH (Input: User) ---
// Vì API Search trả về User, không phải Profile nested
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

// --- LOGIC CHÍNH ---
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

    // 🔥 FIX: Lọc những người đã có trong lớp
    // Vì student bây giờ là studentProfile, nên phải chọc vào user.id để so sánh
    const currentIds = students.value
      .filter((s) => s.status !== "CANCELLED")
      .map((s) => s.studentProfile?.user?.id); // Lấy User ID từ Profile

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
      // Backend vẫn nhận studentId (User ID) để xử lý logic thêm Profile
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
