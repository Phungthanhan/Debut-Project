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
          Theo dõi và gán lộ trình học tập bắt buộc cho từng Cộng tác viên.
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
          CTV</span
        >
        <el-button
          type="primary"
          size="default"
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

        <el-table-column label="Cộng tác viên" min-width="250">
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

        <el-table-column label="Lộ trình đang học" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <span
                v-if="row.currentPathId"
                class="px-3 py-1.5 bg-emerald-50 text-emerald-600 text-xs font-black rounded-lg uppercase tracking-wider border border-emerald-200 flex items-center gap-1.5"
              >
                <span
                  class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"
                ></span>
                {{ row.currentPathName }}
              </span>
              <span
                v-else
                class="px-3 py-1.5 bg-slate-100 text-slate-500 text-xs font-black rounded-lg uppercase tracking-wider border border-slate-200"
              >
                Chưa gán lộ trình
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hành động (Gán lẻ)" width="250" align="right">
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
          </template>
        </el-table-column>
      </el-table>
    </div>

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
          <b class="text-indigo-600 text-lg">{{ selectedUsers.length }}</b> cộng
          tác viên đã chọn.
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

const store = useLmsAdminStore();

// --- Trạng thái ---
const searchQuery = ref("");
const filterStatus = ref("");

const selectedUsers = ref<number[]>([]);
const showBulkModal = ref(false);
const bulkPathId = ref<number | null>(null);

// Clone data để bind v-model vào ô select lẻ mà không làm hư data store gốc
const localAffiliates = ref<any[]>([]);

const fetchData = async () => {
  await store.fetchPaths();
  await store.fetchAffiliatesWithPaths();

  // Ánh xạ data từ store sang biến local để xử lý chọn lẻ
  localAffiliates.value = store.affiliates.map((a) => ({
    ...a,
    selectedPathId: a.currentPathId,
  }));
};

// --- Logic Tìm kiếm & Lọc ở Frontend ---
const filteredTableData = computed(() => {
  return localAffiliates.value.filter((a) => {
    // Lọc theo text
    const searchLower = searchQuery.value.toLowerCase();
    const matchSearch =
      (a.fullName || "").toLowerCase().includes(searchLower) ||
      (a.phone || "").includes(searchLower);

    // Lọc theo status
    let matchFilter = true;
    if (filterStatus.value === "assigned") matchFilter = !!a.currentPathId;
    if (filterStatus.value === "unassigned") matchFilter = !a.currentPathId;

    return matchSearch && matchFilter;
  });
});

// --- Xử lý sự kiện bảng ---
const handleSelectionChange = (rows: any[]) => {
  selectedUsers.value = rows.map((r) => r.userId);
};

// --- Gọi API Gán Lẻ ---
const handleSingleAssign = async (userId: number, newPathId: number | null) => {
  const success = await store.assignPathToAffiliate(userId, newPathId);
  if (success) {
    fetchData(); // Cập nhật lại badge trạng thái
  } else {
    fetchData(); // Reset lại ô select nếu lỗi
  }
};

// --- Gọi API Gán Hàng Loạt ---
const executeBulkAssign = async () => {
  if (selectedUsers.value.length === 0) return;

  const success = await store.bulkAssignPathToAffiliates(
    selectedUsers.value,
    bulkPathId.value,
  );
  if (success) {
    showBulkModal.value = false;
    bulkPathId.value = null; // Reset ô chọn trong modal
    fetchData(); // Refresh lại bảng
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
