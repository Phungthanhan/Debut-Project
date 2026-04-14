<template>
  <div
    class="page class-list-page min-h-screen bg-slate-50 p-4 md:p-6 lg:p-8 custom-inherit-font"
  >
    <div class="max-w-7xl mx-auto space-y-6">
      <div
        class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 transition-all hover:shadow-md"
      >
        <div class="flex items-center gap-5">
          <div
            class="w-14 h-14 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center border border-indigo-100"
          >
            <el-icon :size="28"><Platform /></el-icon>
          </div>
          <div>
            <h1
              class="text-2xl md:text-3xl font-bold text-slate-800 tracking-tight"
            >
              Quản lý Lớp học
            </h1>
            <p class="text-slate-500 mt-1 text-sm">
              Danh sách chi tiết, trạng thái và lịch trình các lớp học của bạn.
            </p>
          </div>
        </div>
        <el-button
          type="primary"
          class="!rounded-xl !h-12 !px-6 !text-base !font-semibold shadow-sm hover:shadow-md transition-all"
          color="#4f46e5"
          @click="$router.push('/admin/classes/create')"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Tạo lớp mới
        </el-button>
      </div>

      <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-5 space-y-4">
        <div class="flex flex-wrap gap-4 items-center">
            <el-input
              v-model="filter.keyword"
              placeholder="Tìm kiếm theo Tên lớp hoặc ID..."
              class="w-full md:flex-1 custom-radius"
              size="large"
              clearable
            >
              <template #prefix><el-icon class="text-slate-400"><Search /></el-icon></template>
            </el-input>

            <el-select
              v-model="filter.capacity"
              placeholder="Lọc sĩ số"
              clearable
              size="large"
              class="w-full md:w-48 custom-radius"
            >
                <el-option label="Dưới 20 học viên" value="0-19" />
                <el-option label="Từ 20 - 50 học viên" value="20-50" />
                <el-option label="Trên 50 học viên" value="51-9999" />
            </el-select>

            <el-select
              v-model="filter.status"
              placeholder="Tất cả trạng thái"
              clearable
              size="large"
              class="w-full md:w-64 custom-radius"
            >
                <el-option label="Tất cả trạng thái" value="" />
                <el-option label="⚠️ Chờ duyệt (Pending)" value="PENDING_DECISION" />
                <el-option label="📝 Nháp (Draft)" value="DRAFT" />
                <el-option label="🟢 Đang mở (Open)" value="OPEN" />
                <el-option label="🔒 Đã chốt (Confirmed)" value="CONFIRMED" />
                <el-option label="🏁 Đã đóng (Closed)" value="CLOSED" />
                <el-option label="❌ Đã hủy (Cancelled)" value="CANCELLED" />
            </el-select>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-4 pt-4 border-t border-slate-100">
    <el-select v-model="filter.sortDir" placeholder="Sắp xếp" class="w-full custom-radius">
        <el-option label="Mới nhất trước" value="desc" />
        <el-option label="Cũ nhất trước" value="asc" />
    </el-select>
            <el-select
                v-model="filter.instructorId"
                placeholder="Lọc theo Giảng viên"
                clearable filterable
                class="w-full custom-radius"
            >
                <el-option v-for="inst in instructorOptions" :key="inst.id" :label="inst.fullName || inst.email" :value="inst.id" />
            </el-select>

            <el-select
                v-model="filter.ownerId"
                placeholder="Lọc theo Owner (Người tạo)"
                clearable filterable
                class="w-full custom-radius"
            >
                <el-option v-for="owner in ownerOptions" :key="owner.id" :label="owner.fullName || owner.email" :value="owner.id" />
            </el-select>

            <el-date-picker
                v-model="filter.dateRange"
                type="daterange"
                range-separator="-"
                start-placeholder="Từ ngày tạo"
                end-placeholder="Đến ngày tạo"
                format="DD/MM/YYYY"
                value-format="YYYY-MM-DD"
                class="!w-full custom-radius"
            />
        </div>
      </div>
      <div
        class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden"
      >
        <el-table
          v-loading="loading"
          :data="tableData"
          style="width: 100%"
          class="custom-clean-table"
        >
          <el-table-column
            prop="id"
            label="ID"
            width="80"
            align="center"
            fixed="left"
          >
            <template #default="{ row }">
              <span class="text-slate-400 font-medium">#{{ row.id }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Thông tin lớp học" min-width="300">
            <template #default="{ row }">
              <div class="py-2 pr-4">
                <div
                  class="font-bold text-slate-800 text-base mb-1 hover:text-indigo-600 transition-colors cursor-pointer line-clamp-1"
                >
                  {{ row.title }}
                </div>
                <div class="text-xs text-slate-500 line-clamp-2 mb-2">
                  {{ row.description }}
                </div>
                <div class="flex flex-wrap gap-2">
                  <span
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-amber-50 text-amber-600 text-xs font-medium border border-amber-100"
                  >
                    <el-icon><Calendar /></el-icon>
                    Hạn ĐK: {{ formatDate(row.registrationDeadline) }}
                  </span>
                  <span
                    v-if="row.owner"
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-indigo-50 text-indigo-600 text-xs font-medium border border-indigo-100"
                  >
                    👑 Owner: {{ row.owner.email }}
                  </span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Giảng viên" min-width="220">
            <template #default="{ row }">
              <div v-if="row.instructor" class="flex items-center gap-3 py-1">
                <el-avatar
                  :size="38"
                  class="flex-shrink-0 bg-slate-100 text-slate-400"
                  icon="UserFilled"
                  src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
                />
                <div class="flex flex-col overflow-hidden">
                  <span class="text-sm font-semibold text-slate-700 truncate">
                    {{ row.instructor.fullName || row.instructorName }}
                  </span>
                  <span class="text-xs text-slate-400 truncate">
                    {{ row.instructor.email || row.instructorEmail }}
                  </span>
                </div>
              </div>
              <div
                v-else-if="row.instructorId"
                class="text-sm text-slate-400 italic"
              >
                ID: {{ row.instructorId }} (Đang tải...)
              </div>
              <el-tag
                v-else
                type="info"
                size="small"
                class="!rounded-md border-dashed border-slate-300 bg-slate-50 text-slate-500"
              >
                Chưa phân công
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Học phí" width="140" align="right">
            <template #default="{ row }">
              <span
                class="font-medium text-emerald-600 bg-emerald-50 px-2.5 py-1 rounded-md border border-emerald-100 text-sm"
              >
                {{ formatCurrency(row.price) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Sĩ số" width="120" align="center">
            <template #default="{ row }">
              <div
                class="flex flex-col items-center justify-center w-full px-2"
              >
                <span
                  class="text-sm font-semibold"
                  :class="
                    row.status === 'PENDING_DECISION'
                      ? 'text-rose-500'
                      : 'text-slate-700'
                  "
                >
                  {{ row.currentStudents || 0 }}
                  <span class="text-slate-400 font-normal"
                    >/ {{ row.targetStudentCount }}</span
                  >
                </span>
                <div
                  class="w-full bg-slate-100 h-1.5 rounded-full mt-1.5 overflow-hidden"
                  v-if="row.targetStudentCount > 0"
                >
                  <div
                    class="h-full rounded-full transition-all duration-500"
                    :class="
                      row.status === 'PENDING_DECISION'
                        ? 'bg-rose-400'
                        : 'bg-indigo-500'
                    "
                    :style="`width: ${Math.min(((row.currentStudents || 0) / row.targetStudentCount) * 100, 100)}%`"
                  ></div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="150" align="center">
            <template #default="{ row }">
              <el-tag
                :type="getStatusColor(row.status)"
                effect="light"
                class="!rounded-full !px-3 !border-none font-medium shadow-sm"
              >
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
            fixed="right"
            label="Thao tác"
            width="260"
            align="center"
          >
            <template #default="{ row }">
              <div class="flex justify-center items-center gap-1.5">
                <el-tooltip
                  content="🆘 Tìm GV dạy thay"
                  placement="top"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <el-button
                    type="danger"
                    plain
                    circle
                    size="small"
                    @click="openSubstituteModal(row)"
                  >
                    <span class="font-bold text-[10px]">SOS</span>
                  </el-button>
                </el-tooltip>

                <el-tooltip
                  content="Xử lý hồ sơ gấp"
                  placement="top"
                  v-if="row.status === 'PENDING_DECISION'"
                >
                  <el-button
                    type="danger"
                    icon="Warning"
                    class="animate-pulse"
                    circle
                    size="small"
                    @click="openDecisionModal(row)"
                  />
                </el-tooltip>

                <el-tooltip
                  content="Chuyển Owner"
                  placement="top"
                  v-if="!['CLOSED', 'CANCELLED'].includes(row.status)"
                >
                  <el-button
                    type="info"
                    plain
                    circle
                    size="small"
                    @click="openTransferModal(row)"
                  >
                    <el-icon><Switch /></el-icon>
                  </el-button>
                </el-tooltip>

                <el-tooltip
                  content="Chỉnh sửa"
                  placement="top"
                  v-if="['DRAFT', 'OPEN'].includes(row.status)"
                >
                  <el-button
                    type="primary"
                    plain
                    circle
                    icon="Edit"
                    size="small"
                    @click="handleEdit(row.id)"
                  />
                </el-tooltip>

                <el-tooltip
                  content="Chốt lớp"
                  placement="top"
                  v-if="row.status === 'OPEN'"
                >
                  <div class="inline-block mx-0.5"> 
                    <el-popconfirm
                      title="Chốt lớp này?"
                      @confirm="handleConfirm(row.id)"
                      width="200"
                      confirm-button-text="Chốt"
                      cancel-button-text="Hủy"
                      confirm-button-type="warning"
                    >
                      <template #reference>
                        <el-button type="warning" plain circle icon="CircleCheck" size="small" />
                      </template>
                    </el-popconfirm>
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Mở lớp"
                  placement="top"
                  v-if="row.status === 'DRAFT'"
                >
                  <el-button
                    type="success"
                    plain
                    circle
                    icon="VideoPlay"
                    size="small"
                    @click="handlePublish(row.id)"
                  />
                </el-tooltip>

                <el-tooltip
                  content="Kết thúc"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <el-button
                    plain
                    circle
                    icon="Finished"
                    size="small"
                    @click="handleClose(row.id)"
                    class="text-indigo-500 border-indigo-200 hover:bg-indigo-50 hover:text-indigo-600 hover:border-indigo-300"
                  />
                </el-tooltip>

                <el-tooltip content="Xóa" v-if="row.status === 'DRAFT'">
                  <div class="inline-block mx-0.5">
                    <el-button type="danger" plain circle icon="Delete" size="small" @click="handleDelete(row.id)" />
                  </div>
                </el-tooltip>

                <el-tooltip
                  content="Hủy"
                  v-if="['OPEN', 'CONFIRMED'].includes(row.status)"
                >
                  <el-button
                    type="danger"
                    plain
                    circle
                    icon="CircleClose"
                    size="small"
                    @click="handleCancel(row.id)"
                  />
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div
          class="flex justify-between items-center p-4 bg-white border-t border-slate-100"
        >
          <span class="text-sm text-slate-500"
            >Tổng cộng: <b class="text-slate-800">{{ total }}</b> lớp học</span
          >
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="filter.limit"
            :current-page="filter.page"
            @update:page-size="filter.limit = $event"
            @update:current-page="filter.page = $event"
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
import { ref, reactive, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox, ElDatePicker, ElSelect, ElOption } from "element-plus";
import {
  Plus,
  Search,
  Switch, 
  Calendar,
  Platform,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

import { ClassService } from "../services/class.service";
import { useClassStore } from "@/modules/class_service_management/stores/class.store"; 
import ClassDecisionModal from "@/modules/class_service_management/pages/ClassDecisionModal.vue";
import TransferOwnerModal from "@/modules/class_service_management/pages/TransferOwnerModal.vue";
import SubstituteRequestModal from "@/modules/class_service_management/pages/SubstituteRequestModal.vue";

const classStore = useClassStore();
const router = useRouter();
const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const filter = reactive({ 
  page: 1, limit: 10, keyword: "", status: "", class_type_id: 1,
  instructorId: null as number | null, ownerId: null as number | null,
  dateRange: null as any,
  capacity: "",
  sortDir: "desc" 
});

const instructorOptions = computed(() => classStore.instructors);
const ownerOptions = ref<any[]>([]);

const loadFilterOptions = async () => {
  await classStore.fetchInstructors(); // Lấy GV từ store
  try {
    const res: any = await ClassService.searchOperators(""); // Lấy Admin/Operator làm Owner
    if (res.result) ownerOptions.value = res.result;
  } catch (e) {}
};

const decisionModal = reactive({ visible: false, data: undefined as any });
const transferModal = reactive({ visible: false, data: undefined as any });
const substituteModal = reactive({
  visible: false,
  classData: undefined as any,
  scheduleData: undefined as any,
});

const openSubstituteModal = (row: any) => {
  substituteModal.classData = row;
  substituteModal.scheduleData = null;
  substituteModal.visible = true;
};

const fetchData = async () => {
  loading.value = true;
  try {
    const apiParams: any = { ...filter };

    if (apiParams.dateRange && apiParams.dateRange.length === 2) {
      apiParams.startDate = apiParams.dateRange[0] + "T00:00:00";
      apiParams.endDate = apiParams.dateRange[1] + "T23:59:59";
    }
    delete apiParams.dateRange;

    if (apiParams.capacity) {
      const [min, max] = apiParams.capacity.split('-');
      apiParams.minStudent = Number(min); 
      apiParams.maxStudent = Number(max);
    }
    delete apiParams.capacity; 

    apiParams.sort = "createdAt," + apiParams.sortDir; 
    delete apiParams.sortDir;

    const res: any = await ClassService.getClasses(apiParams);
    if (res.code === 1000 || res.code === 200) {
      tableData.value = res.result?.content || res.result || [];
      total.value = res.result?.totalElements || res.result?.length || 0;
    }
  } catch (error) {
    ElMessage.error("Không thể tải danh sách lớp học");
  } finally {
    loading.value = false;
  }
};

watch(
  () => [filter.keyword, filter.status, filter.capacity, filter.instructorId, filter.ownerId, filter.dateRange, filter.sortDir], 
  () => {
    filter.page = 1; 
    fetchData();
  },
  { deep: true }
);

const openDecisionModal = (row: any) => {
  decisionModal.data = row;
  decisionModal.visible = true;
};
const openTransferModal = (row: any) => {
  transferModal.data = row;
  transferModal.visible = true;
};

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
    const { value: reason } = await ElMessageBox.prompt(
      "Vui lòng nhập lý do xóa bản nháp này:",
      "Xác nhận xóa vĩnh viễn",
      { 
        confirmButtonText: "Xóa Lớp", 
        cancelButtonText: "Đóng",
        confirmButtonClass: "el-button--danger",
        inputValidator: (value) => {
          if (!value || value.trim() === '') return 'Lý do hủy không được để trống!';
          if (value.length < 5) return 'Lý do phải có ít nhất 5 ký tự!';
          if (value.length > 255) return 'Lý do không được vượt quá 255 ký tự!';
          if (/[<>]/.test(value)) return 'Lý do không được chứa ký tự đặc biệt (<, >)!';
          return true; 
        }
      }
    );
    await ClassService.deleteClass(id); 
    ElMessage.success("Đã xóa lớp nháp");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") ElMessage.error("Lỗi xóa lớp");
  }
};

const handleCancel = async (id: number) => {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      "Nhập lý do hủy lớp",
      "Xác nhận hủy",
      { 
        confirmButtonText: "Hủy Lớp", 
        cancelButtonText: "Đóng",
        confirmButtonClass: "el-button--danger",
        // 🌟 BỘ VALIDATE HOÀN CHỈNH CHO POPUP (Chống trống + Chống dài)
        inputValidator: (value) => {
          if (!value || value.trim() === '') return 'Lý do hủy không được để trống!';
          if (value.length < 5) return 'Lý do phải có ít nhất 5 ký tự!';
          if (value.length > 255) return 'Lý do không được vượt quá 255 ký tự!';
          if (/[<>]/.test(value)) return 'Lý do không được chứa ký tự đặc biệt (<, >)!';
          return true; 
        }
      }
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

const handleClose = async (id: number) => {
  try {
    await ElMessageBox.confirm("Kết thúc khóa học này?", "Xác nhận", {
      confirmButtonText: "Kết thúc",
      type: "warning",
    });
    await ClassService.closeClass(id);
    ElMessage.success("Đã kết thúc khóa học");
    fetchData();
  } catch (e: any) {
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
  loadFilterOptions(); 
  fetchData();
});
</script>

<style scoped>
/* 1. KẾ THỪA FONT CHỮ TOÀN BỘ TỪ SYSTEM/PORTAL CỦA BẠN */
.custom-inherit-font {
  font-family: inherit !important;
}

/* 2. CHỈNH SỬA LẠI CSS TABLE ĐỂ KHÔNG PHÁ VỠ CẤU TRÚC MẶC ĐỊNH */
:deep(.custom-clean-table.el-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f8fafc;
  --el-table-bg-color: #ffffff;
}
:deep(.custom-clean-table.el-table th.el-table__cell) {
  color: #64748b;
  font-weight: 600;
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.05em;
  border-right: none !important;
  background-color: #f8fafc !important;
}
:deep(.custom-clean-table.el-table td.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table::before) {
  display: none;
}

/* 3. INPUT VÀ SELECT BO GÓC NHẸ NHÀNG */
:deep(.custom-radius .el-input__wrapper),
:deep(.custom-radius .el-select__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #fff;
}
:deep(.custom-radius .el-input__wrapper.is-focus),
:deep(.custom-radius .el-select__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f46e5 inset;
}

/* 4. HIỆU ỨNG NHẤP NHÁY VÀ GLOW CHO NÚT CẢNH BÁO (Warning) */
.animate-pulse {
  animation: pulse 1.5s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(244, 63, 94, 0.7);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.05);
    box-shadow: 0 0 0 6px rgba(244, 63, 94, 0);
  }
}

/* Xóa viền đen ở các el-button khi active (Lỗi mặc định của trình duyệt) */
:deep(.el-button:focus) {
  outline: none;
}
</style>
