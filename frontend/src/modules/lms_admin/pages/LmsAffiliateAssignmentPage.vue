<template>
  <div class="p-6 max-w-7xl mx-auto hide-scrollbar">
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8 bg-white p-6 rounded-3xl border border-slate-100 shadow-sm"
    >
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">
          👥 Điều phối Lộ trình
        </h1>
        <p class="text-slate-500 text-base mt-1.5 max-w-2xl">
          Theo dõi và gán lộ trình học tập bắt buộc cho Nhân sự nội bộ.
        </p>
      </div>
      <el-button
        @click="fetchData"
        circle
        size="large"
        class="hover-lift shadow-sm"
        >🔄</el-button
      >
    </div>

    <div
      class="bg-white p-4 rounded-2xl border border-slate-100 shadow-sm mb-4 flex flex-wrap gap-4 items-center justify-between"
    >
      <div class="flex gap-4 flex-1 max-w-2xl">
        <el-input
          v-model="searchQuery"
          placeholder="🔍 Tìm theo tên hoặc SĐT..."
          class="!rounded-xl"
          size="large"
          clearable
        />
        <el-select
          v-model="filterStatus"
          placeholder="Tất cả trạng thái"
          size="large"
          class="w-48 !rounded-xl"
          clearable
        >
          <el-option label="Đã có lộ trình" value="assigned" />
          <el-option label="Chưa gán lộ trình" value="unassigned" />
        </el-select>
      </div>

      <div
        v-if="selectedUsers.length > 0"
        class="flex items-center gap-3 animate-fade-in bg-indigo-50 px-4 py-2 rounded-xl border border-indigo-100"
      >
        <span class="text-sm font-bold text-slate-600"
          >Đã chọn:
          <span class="text-indigo-600 text-lg">{{
            selectedUsers.length
          }}</span>
          Nhân sự</span
        >
        <el-button
          type="primary"
          class="!rounded-lg !bg-indigo-600 !border-none font-bold shadow-md hover-lift ml-2"
          @click="showBulkModal = true"
        >
          ⚡ Gán lộ trình chung
        </el-button>
      </div>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden p-2"
    >
      <el-table
        :data="filteredTableData"
        v-loading="store.isLoading"
        class="custom-table"
        style="width: 100%"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="Nhân sự nội bộ" min-width="220">
          <template #default="{ row }">
            <div class="flex items-center gap-4 py-2">
              <el-avatar
                :size="46"
                class="!bg-indigo-100 !text-indigo-600 font-black text-lg shadow-inner"
              >
                {{ row.fullName ? row.fullName.charAt(0).toUpperCase() : "U" }}
              </el-avatar>
              <div>
                <p class="font-black text-slate-800 text-base">
                  {{ row.fullName || "Chưa cập nhật tên" }}
                </p>
                <p
                  class="text-xs font-bold text-slate-400 mt-0.5 flex items-center gap-1"
                >
                  <span>📞</span> {{ row.phone || "Chưa có SĐT" }}
                </p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Lộ trình đang học" min-width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <span
                v-if="row.currentPathId"
                class="px-3 py-1.5 bg-indigo-50 text-indigo-700 text-xs font-black rounded-lg uppercase tracking-wider border border-indigo-200"
              >
                {{ row.currentPathName }}
              </span>
              <span
                v-else
                class="px-3 py-1.5 bg-slate-100 text-slate-500 text-xs font-black rounded-lg uppercase tracking-wider border border-slate-200"
                >Chưa gán</span
              >
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Tiến độ & Hạn chót" min-width="180">
          <template #default="{ row }">
            <template v-if="row.currentPathId">
              <div
                v-if="row.isCompletedIntro"
                class="flex items-center gap-1.5 text-emerald-600 font-bold text-sm"
              >
                <span>✅</span> Đã Tốt nghiệp
              </div>
              <div v-else-if="row.pathDeadlineAt">
                <div
                  v-if="getDaysLeft(row.pathDeadlineAt) < 0"
                  class="flex flex-col text-red-500 font-bold text-sm"
                >
                  <span>🚨 Đã Quá Hạn</span>
                  <span class="text-xs font-medium opacity-80"
                    >Hạn cũ: {{ formatDate(row.pathDeadlineAt) }}</span
                  >
                </div>
                <div
                  v-else-if="getDaysLeft(row.pathDeadlineAt) <= 2"
                  class="flex flex-col text-orange-500 font-bold text-sm"
                >
                  <span>⚠️ Còn {{ getDaysLeft(row.pathDeadlineAt) }} ngày</span>
                  <span class="text-xs font-medium opacity-80"
                    >Hạn: {{ formatDate(row.pathDeadlineAt) }}</span
                  >
                </div>
                <div
                  v-else
                  class="flex flex-col text-slate-600 font-bold text-sm"
                >
                  <span>⏳ Đang học</span>
                  <span class="text-xs font-medium opacity-80"
                    >Hạn: {{ formatDate(row.pathDeadlineAt) }}</span
                  >
                </div>
              </div>
              <div v-else class="text-slate-500 font-bold text-sm">
                ⏳ Đang học (Không giới hạn)
              </div>
            </template>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="280" align="right">
          <template #default="{ row }">
            <el-select
              v-model="row.selectedPathId"
              placeholder="-- Chọn --"
              size="large"
              class="w-full !rounded-xl font-bold"
              @change="(val: number | null) => handleSingleAssign(row.userId, val)"
              :disabled="store.isSubmitting"
            >
              <el-option
                label="❌ Gỡ lộ trình hiện tại"
                :value="null"
                class="!text-red-500 font-bold border-b border-slate-100"
              />
              <el-option
                v-for="p in store.paths"
                :key="p.id"
                :label="p.title"
                :value="p.id"
              />
            </el-select>
            <div class="flex items-center justify-end gap-2">
              <el-select
                v-model="row.selectedPathId"
                placeholder="Chọn Lộ trình"
                size="default"
                class="w-40 font-bold"
                @change="(val) => handleSingleAssign(row.userId, val)"
                :disabled="store.isSubmitting"
              >
                <el-option
                  label="❌ Gỡ lộ trình"
                  :value="null"
                  class="!text-red-500 font-bold border-b border-slate-100"
                />
                <el-option
                  v-for="p in store.paths"
                  :key="p.id"
                  :label="p.title"
                  :value="p.id"
                />
              </el-select>

              <el-button
                v-if="row.currentPathId && !row.isCompletedIntro"
                circle
                type="primary"
                plain
                title="Gia hạn thời gian"
                @click="openExtendModal(row)"
              >
                🕒
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="showExtendModal"
      title="🕒 Gia hạn Lộ trình"
      width="450px"
      class="!rounded-3xl custom-dialog"
    >
      <div class="space-y-4">
        <div class="bg-slate-50 p-4 rounded-xl border border-slate-200">
          <p class="text-sm text-slate-500 font-medium">Nhân sự:</p>
          <p class="text-lg font-black text-slate-800">
            {{ selectedUserToExtend?.fullName }}
          </p>
        </div>
        <div>
          <label class="block text-sm font-black text-slate-700 mb-2"
            >Chọn Hạn chót mới (Deadline)</label
          >
          <el-date-picker
            v-model="newDeadline"
            type="datetime"
            placeholder="Chọn ngày và giờ..."
            format="DD/MM/YYYY HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            size="large"
            class="!w-full !rounded-xl"
            :disabled-date="disabledPastDates"
          />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer flex justify-end gap-3 mt-4">
          <el-button
            @click="showExtendModal = false"
            class="!rounded-xl !h-12 px-6"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            @click="executeExtendDeadline"
            :loading="store.isSubmitting"
            class="!rounded-xl !h-12 px-8 !bg-indigo-600 !border-none font-bold hover-lift"
          >
            Lưu hạn mới
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showBulkModal"
      title="⚡ Gán Lộ trình Hàng loạt"
      width="450px"
      class="!rounded-3xl custom-dialog"
    >
      <div class="space-y-4">
        <div
          class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 text-indigo-800"
        >
          Bạn đang thao tác thay đổi lộ trình cho
          <b class="text-indigo-600 text-lg">{{ selectedUsers.length }}</b> nhân
          sự đã chọn.
        </div>
        <div>
          <label class="block text-sm font-black text-slate-700 mb-2"
            >Chọn lộ trình mới</label
          >
          <el-select
            v-model="bulkPathId"
            placeholder="-- Chọn lộ trình để gán chung --"
            size="large"
            class="w-full !rounded-xl"
          >
            <el-option
              label="❌ Gỡ lộ trình (Đưa về trạng thái chưa gán)"
              :value="null"
              class="!text-red-500 font-bold"
            />
            <el-option
              v-for="p in store.paths"
              :key="p.id"
              :label="p.title"
              :value="p.id"
            />
          </el-select>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer flex justify-end gap-3 mt-4">
          <el-button
            @click="showBulkModal = false"
            class="!rounded-xl !h-12 px-6"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            @click="executeBulkAssign"
            :loading="store.isSubmitting"
            class="!rounded-xl !h-12 px-8 !bg-indigo-600 !border-none font-bold hover-lift"
            >Xác nhận</el-button
          >
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage } from "element-plus";
import dayjs from "dayjs"; // Nhớ import dayjs

const store = useLmsAdminStore();

const searchQuery = ref("");
const filterStatus = ref("");
const selectedUsers = ref<number[]>([]);
const showBulkModal = ref(false);
const bulkPathId = ref<number | null>(null);

// States cho chức năng Gia hạn
const showExtendModal = ref(false);
const selectedUserToExtend = ref<any>(null);
const newDeadline = ref<string>("");

const localEmployees = ref<any[]>([]);

const fetchData = async () => {
  await store.fetchPaths();
  await store.fetchEmployeesWithPaths();

  localEmployees.value = store.employees.map((e) => ({
    ...e,
    selectedPathId: e.currentPathId,
  }));
};

const filteredTableData = computed(() => {
  return localEmployees.value.filter((e) => {
    const searchLower = searchQuery.value.toLowerCase();
    const matchSearch =
      (e.fullName || "").toLowerCase().includes(searchLower) ||
      (e.phone || "").includes(searchLower);

    let matchFilter = true;
    if (filterStatus.value === "assigned") matchFilter = !!e.currentPathId;
    if (filterStatus.value === "unassigned") matchFilter = !e.currentPathId;

    return matchSearch && matchFilter;
  });
});

const handleSelectionChange = (rows: any[]) => {
  selectedUsers.value = rows.map((r) => r.userId);
};

const handleSingleAssign = async (userId: number, newPathId: number | null) => {
  const success = await store.assignPathToEmployee(userId, newPathId);
  if (success) fetchData();
  else fetchData();
};

const executeBulkAssign = async () => {
  if (selectedUsers.value.length === 0) return;
  const success = await store.bulkAssignPathToEmployees(
    selectedUsers.value,
    bulkPathId.value,
  );
  if (success) {
    showBulkModal.value = false;
    bulkPathId.value = null;
    fetchData();
  }
};

// 🔥 CÁC HÀM XỬ LÝ NGÀY THÁNG & GIA HẠN
const formatDate = (dateString: string) => {
  if (!dateString) return "";
  return dayjs(dateString).format("DD/MM/YYYY HH:mm");
};

const getDaysLeft = (dateString: string) => {
  if (!dateString) return 999;
  return dayjs(dateString).diff(dayjs(), "day");
};

const disabledPastDates = (time: Date) => {
  return time.getTime() < Date.now() - 8.64e7; // Chặn chọn ngày trong quá khứ
};

const openExtendModal = (user: any) => {
  selectedUserToExtend.value = user;
  newDeadline.value =
    user.pathDeadlineAt || dayjs().add(7, "day").format("YYYY-MM-DDTHH:mm:ss");
  showExtendModal.value = true;
};

const executeExtendDeadline = async () => {
  if (!newDeadline.value) {
    ElMessage.warning("Vui lòng chọn ngày hạn chót mới!");
    return;
  }
  const success = await store.extendDeadline(
    selectedUserToExtend.value.userId,
    newDeadline.value,
  );
  if (success) {
    showExtendModal.value = false;
    fetchData();
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.custom-table {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #475569;
  border-radius: 12px;
}
:deep(.el-table th.el-table__cell) {
  font-weight: 900 !important;
  text-transform: uppercase;
  font-size: 12px;
  letter-spacing: 0.05em;
  padding: 16px 0;
}
:deep(.el-select .el-input__wrapper) {
  border-radius: 12px;
}
:deep(.custom-dialog .el-dialog__header) {
  margin-bottom: 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-dialog .el-dialog__title) {
  font-weight: 900;
  color: #1e293b;
}
</style>
