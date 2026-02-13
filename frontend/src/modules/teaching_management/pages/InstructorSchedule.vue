<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from 'element-plus';
import { startOfMonth, endOfMonth, format } from "date-fns";

// 👇 IMPORT STORE
import { useInstructorStore } from "@/modules/teaching_management/stores/instructor.store";
import { storeToRefs } from "pinia";

const store = useInstructorStore();
const { calendarData, loading } = storeToRefs(store);

const dateRange = ref<[Date, Date]>([startOfMonth(new Date()), endOfMonth(new Date())]);

// Format Date helper
const formatDate = (dateStr: string) => {
  if (!dateStr) return "";
  const d = new Date(dateStr);
  return d.toLocaleDateString('vi-VN') + ' ' + d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

// --- FETCH DATA ---
const loadCalendar = () => {
  if (!dateRange.value) return;
  const fromStr = format(dateRange.value[0], "yyyy-MM-dd");
  const toStr = format(dateRange.value[1], "yyyy-MM-dd");

  store.fetchCalendar(fromStr, toStr);
};

// --- ACTIONS ---
const handleConfirm = async (row: any, accepted: boolean) => {
  try {
    const actionText = accepted ? "nhận lớp" : "từ chối lớp";
    await ElMessageBox.confirm(`Bạn có chắc muốn ${actionText} này?`, "Xác nhận", {
      type: accepted ? 'info' : 'warning'
    });

    // Gọi Store Action
    const success = await store.confirmAssignment(row.id, accepted);
    if (success) loadCalendar(); // Reload để thấy trạng thái mới
  } catch (e) { }
};

const handleRequestCancel = async (row: any) => {
  try {
    const { value } = await ElMessageBox.prompt('Nhập lý do hủy buổi dạy', 'Xin hủy', {
      confirmButtonText: 'Gửi yêu cầu',
      cancelButtonText: 'Đóng',
      inputPattern: /\S+/,
      inputErrorMessage: 'Lý do không được để trống'
    });

    // Gọi Store Action
    const success = await store.requestCancel(row.id, value);
    if (success) loadCalendar();
  } catch (e) {
    // User bấm cancel dialog
  }
};

onMounted(() => loadCalendar());
</script>

<template>
  <div class="p-6 bg-white rounded-lg shadow-sm">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-bold text-gray-800">📅 Lịch Dạy Của Tôi</h2>
      <div class="flex gap-2">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="-" start-placeholder="Từ ngày"
          end-placeholder="Đến ngày" @change="loadCalendar" :clearable="false" />
        <el-button type="primary" @click="loadCalendar">Tải lại</el-button>
      </div>
    </div>

    <el-table :data="calendarData" v-loading="loading" border style="width: 100%">
      <el-table-column label="Tiêu đề" prop="title" min-width="150" />

      <el-table-column label="Thời gian" min-width="180">
        <template #default="{ row }">
          <div class="text-sm">
            <p><span class="font-bold">Bắt đầu:</span> {{ formatDate(row.startTime) }}</p>
            <p><span class="font-bold">Kết thúc:</span> {{ formatDate(row.endTime) }}</p>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Trạng thái" width="150" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'SCHEDULED'" type="success">Đã lên lịch</el-tag>
          <el-tag v-else-if="row.status === 'DRAFT'" type="warning">Chờ xác nhận</el-tag>
          <el-tag v-else-if="row.status === 'CANCELED'" type="danger">Đã hủy</el-tag>
          <el-tag v-else type="info">{{ row.status }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Hành động" width="220" align="center" fixed="right">
        <template #default="{ row }">
          <div v-if="row.status === 'DRAFT'" class="flex gap-2 justify-center">
            <el-button size="small" type="success" @click="handleConfirm(row, true)">Nhận</el-button>
            <el-button size="small" type="danger" plain @click="handleConfirm(row, false)">Từ chối</el-button>
          </div>

          <div v-else-if="row.status === 'SCHEDULED'" class="flex justify-center">
            <el-button size="small" type="warning" plain @click="handleRequestCancel(row)">Xin hủy</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>