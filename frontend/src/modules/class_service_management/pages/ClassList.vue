<template>
  <div class="page class-list-page">
    <div class="w-full px-4 py-4">
      <div class="header-action flex justify-between items-center mb-4">
        <div>
          <h1 class="text-2xl font-bold text-primary">Quản lý Lớp học</h1>
          <p class="text-secondary text-sm">
            Danh sách các lớp học, trạng thái và lịch trình.
          </p>
        </div>
        <el-button
          type="primary"
          size="large"
          @click="$router.push('/admin/classes/create')"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Tạo lớp mới
        </el-button>
      </div>

      <div
        class="ui-card mb-4 flex gap-3 p-3 bg-white rounded border border-gray-200"
      >
        <el-input
          v-model="filter.keyword"
          placeholder="Tìm kiếm theo tên lớp..."
          class="w-64"
          prefix-icon="Search"
          clearable
          @clear="fetchData"
          @keyup.enter="fetchData"
        />
        <el-select
          v-model="filter.status"
          placeholder="Trạng thái"
          clearable
          @change="fetchData"
          class="w-48"
        >
          <el-option label="Tất cả" value="" />
          <el-option label="⚠️ Chờ duyệt (Pending)" value="PENDING_DECISION" />
          <el-option label="Nháp (Draft)" value="DRAFT" />
          <el-option label="Đang mở (Open)" value="OPEN" />
          <el-option label="Đã chốt (Confirmed)" value="CONFIRMED" />
          <el-option label="Đã đóng (Closed)" value="CLOSED" />
          <el-option label="Đã hủy (Cancelled)" value="CANCELLED" />
        </el-select>
        <el-button @click="fetchData">Tìm kiếm</el-button>
      </div>

      <div
        class="ui-card bg-white rounded border border-gray-200 overflow-hidden"
      >
        <el-table
          v-loading="loading"
          :data="tableData"
          style="width: 100%"
          size="large"
          border
          stripe
        >
          <el-table-column
            prop="id"
            label="ID"
            width="60"
            align="center"
            sortable
            fixed="left"
          />

          <el-table-column label="Thông tin lớp học" min-width="250">
            <template #default="{ row }">
              <div class="font-bold text-primary text-base">
                {{ row.title }}
              </div>
              <div class="text-xs text-secondary truncate mt-1">
                {{ row.description }}
              </div>
              <div class="text-xs text-gray-400 mt-1">
                Deadline: {{ formatDate(row.registrationDeadline) }}
              </div>
              <div class="text-xs text-blue-500 mt-1" v-if="row.owner">
                👑 Owner: {{ row.owner.email }}
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Giảng viên" min-width="200">
            <template #default="{ row }">
              <div v-if="row.instructor" class="flex items-center gap-2">
                <el-avatar :size="30" class="flex-shrink-0" icon="UserFilled" />
                <div class="flex flex-col overflow-hidden">
                  <span class="text-sm font-semibold text-gray-700 truncate">
                    {{ row.instructor.fullName || row.instructorName }}
                  </span>
                  <span class="text-xs text-gray-500 truncate">
                    {{ row.instructor.email || row.instructorEmail }}
                  </span>
                </div>
              </div>
              <div v-else-if="row.instructorId" class="text-sm text-gray-500">
                ID: {{ row.instructorId }} (Chưa load tên)
              </div>
              <el-tag v-else type="info" size="small">Chưa phân công</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Học phí" width="130" align="right">
            <template #default="{ row }">
              <span class="font-mono font-bold">{{
                formatCurrency(row.price)
              }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Sĩ số" width="80" align="center">
            <template #default="{ row }">
              <span
                :class="{
                  'text-red-600 font-bold': row.status === 'PENDING_DECISION',
                }"
              >
                {{ row.currentStudents || 0 }}/{{ row.targetStudentCount }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="140" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusColor(row.status)" effect="light" round>
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
            fixed="right"
            label="Thao tác"
            width="250"
            align="center"
          >
            <template #default="{ row }">
              <div class="flex justify-center items-center gap-1">
                <el-tooltip
                  content="🆘 Tìm GV dạy thay"
                  placement="top"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <div>
                    <el-button
                      type="danger"
                      plain
                      size="small"
                      circle
                      @click="openSubstituteModal(row)"
                    >
                      <span class="font-bold text-xs">SOS</span>
                    </el-button>
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Xử lý hồ sơ gấp"
                  placement="top"
                  v-if="row.status === 'PENDING_DECISION'"
                >
                  <div>
                    <el-button
                      type="danger"
                      icon="Warning"
                      class="animate-pulse shadow-red-glow"
                      circle
                      size="small"
                      @click="openDecisionModal(row)"
                    />
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Chuyển Owner"
                  placement="top"
                  v-if="!['CLOSED', 'CANCELLED'].includes(row.status)"
                >
                  <div>
                    <el-button
                      link
                      type="info"
                      :icon="Switch"
                      @click="openTransferModal(row)"
                    />
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Chỉnh sửa"
                  placement="top"
                  v-if="['DRAFT', 'OPEN'].includes(row.status)"
                >
                  <div>
                    <el-button
                      link
                      type="primary"
                      icon="Edit"
                      @click="handleEdit(row.id)"
                    />
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Chốt lớp"
                  placement="top"
                  v-if="row.status === 'OPEN'"
                >
                  <div>
                    <el-popconfirm
                      title="Chốt lớp này?"
                      @confirm="handleConfirm(row.id)"
                      width="200"
                    >
                      <template #reference>
                        <el-button link type="warning" icon="CircleCheck" />
                      </template>
                    </el-popconfirm>
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Mở lớp"
                  placement="top"
                  v-if="row.status === 'DRAFT'"
                >
                  <div>
                    <el-button
                      link
                      type="success"
                      icon="VideoPlay"
                      @click="handlePublish(row.id)"
                    />
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Kết thúc"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <div>
                    <el-button
                      link
                      icon="Finished"
                      @click="handleClose(row.id)"
                      style="color: #626aef"
                    />
                  </div>
                </el-tooltip>

                <el-tooltip content="Xóa" v-if="row.status === 'DRAFT'">
                  <div>
                    <el-popconfirm
                      title="Xóa vĩnh viễn?"
                      @confirm="handleDelete(row.id)"
                      width="200"
                    >
                      <template #reference>
                        <el-button link type="danger" icon="Delete" />
                      </template>
                    </el-popconfirm>
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Hủy"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <div>
                    <el-button
                      link
                      type="danger"
                      icon="CircleClose"
                      @click="handleCancel(row.id)"
                    />
                  </div>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="flex justify-end mt-4 p-2">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="total"
            :page-size="filter.limit"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <ClassDecisionModal
      v-model:visible="decisionModal.visible"
      :class-data="decisionModal.data"
      @success="fetchData"
    />
    <TransferOwnerModal
      v-model:visible="transferModal.visible"
      :class-data="transferModal.data"
      @success="fetchData"
    />
    <SubstituteRequestModal
      v-model:visible="substituteModal.visible"
      :class-data="substituteModal.classData"
      :schedule-data="substituteModal.scheduleData"
      @success="fetchData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Plus,
  Search,
  UserFilled,
  Edit,
  VideoPlay,
  CircleClose,
  Finished,
  Delete,
  CircleCheck,
  Warning,
  Switch,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

import { ClassService } from "../services/class.service";
import ClassDecisionModal from "@/modules/class_service_management/pages/ClassDecisionModal.vue";
import TransferOwnerModal from "@/modules/class_service_management/pages/TransferOwnerModal.vue";
import SubstituteRequestModal from "@/modules/class_service_management/pages/SubstituteRequestModal.vue";

const router = useRouter();
const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const filter = reactive({ page: 1, limit: 10, keyword: "", status: "" });

const decisionModal = reactive({ visible: false, data: null });
const transferModal = reactive({ visible: false, data: null });
const substituteModal = reactive({
  visible: false,
  classData: null,
  scheduleData: null,
});

const openSubstituteModal = (row: any) => {
  substituteModal.classData = row;
  substituteModal.scheduleData = null;
  substituteModal.visible = true;
};

const fetchData = async () => {
  loading.value = true;
  try {
    const res: any = await ClassService.getClasses(filter);
    if (res.code === 1000 || res.code === 200) {
      if (res.result && res.result.content) {
        tableData.value = res.result.content;
        total.value = res.result.totalElements;
      } else if (Array.isArray(res.result)) {
        tableData.value = res.result;
        total.value = res.result.length;
      }
    }
  } catch (error) {
    ElMessage.error("Không thể tải danh sách lớp học");
  } finally {
    loading.value = false;
  }
};

const openDecisionModal = (row: any) => {
  decisionModal.data = row;
  decisionModal.visible = true;
};
const openTransferModal = (row: any) => {
  transferModal.data = row;
  transferModal.visible = true;
};

// Sửa hàm handlePublish
const handlePublish = async (id: number) => {
  try {
    await ElMessageBox.confirm("Mở tuyển sinh lớp này?", "Xác nhận", {
      type: "warning",
      confirmButtonText: "Mở lớp",
    });
    await ClassService.publishClass(id);
    ElMessage.success("Mở lớp thành công!");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi mở lớp");
    }
  }
};

const handleDelete = async (id: number) => {
  try {
    await ClassService.deleteClass(id);
    ElMessage.success("Đã xóa lớp nháp");
    fetchData();
  } catch (e) {
    ElMessage.error("Lỗi xóa");
  }
};

// Sửa hàm handleCancel
const handleCancel = async (id: number) => {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      "Nhập lý do hủy lớp",
      "Xác nhận hủy",
      { confirmButtonText: "Hủy Lớp", confirmButtonClass: "el-button--danger" },
    );
    await ClassService.cancelClass(id, reason);
    ElMessage.success("Đã hủy lớp");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi hủy lớp");
    }
  }
};

// Sửa hàm handleClose
const handleClose = async (id: number) => {
  try {
    await ElMessageBox.confirm("Kết thúc khóa học này?", "Xác nhận", {
      confirmButtonText: "Kết thúc",
      type: "warning", // Thêm type cho đẹp
    });
    await ClassService.closeClass(id);
    ElMessage.success("Đã kết thúc khóa học");
    fetchData();
  } catch (e: any) {
    // Chỉ bỏ qua nếu user bấm Cancel, còn lỗi API thì phải hiện
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi khi kết thúc lớp");
    }
  }
};
const handleConfirm = async (id: number) => {
  try {
    await ClassService.confirmClass(id);
    ElMessage.success("Đã chốt lớp!");
    fetchData();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi chốt lớp");
  }
};

const handleEdit = (id: number) => {
  router.push(`/admin/classes/${id}/edit`);
};
const handlePageChange = (page: number) => {
  filter.page = page;
  fetchData();
};

const formatCurrency = (value: number) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(
    value,
  );
const formatDate = (date: string) =>
  date ? dayjs(date).format("DD/MM/YYYY HH:mm") : "--";

const getStatusColor = (status: string) => {
  switch (status) {
    case "DRAFT":
      return "info";
    case "OPEN":
      return "success";
    case "CONFIRMED":
      return "primary";
    case "PENDING_DECISION":
      return "danger";
    case "CLOSED":
      return "info";
    case "CANCELLED":
      return "danger";
    default:
      return "info";
  }
};

const getStatusLabel = (status: string) => {
  switch (status) {
    case "PENDING_DECISION":
      return "Chờ duyệt";
    case "CONFIRMED":
      return "Đã chốt";
    case "DRAFT":
      return "Nháp";
    case "OPEN":
      return "Đang mở";
    case "CLOSED":
      return "Đã đóng";
    case "CANCELLED":
      return "Đã hủy";
    default:
      return status;
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.text-primary {
  color: var(--color-primary);
}
.text-secondary {
  color: var(--text-secondary);
}
.font-mono {
  font-family: "Roboto Mono", monospace;
  font-weight: 500;
}
.truncate {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.animate-pulse {
  animation: pulse 1.5s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
.shadow-red-glow {
  box-shadow: 0 0 0 0 rgba(220, 38, 38, 0.7);
  animation: red-glow 1.5s infinite;
}
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}
@keyframes red-glow {
  0% {
    box-shadow: 0 0 0 0 rgba(220, 38, 38, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(220, 38, 38, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(220, 38, 38, 0);
  }
}
</style>
