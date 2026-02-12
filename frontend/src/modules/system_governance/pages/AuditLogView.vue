<template>
  <div class="p-6">
    <div class="flex justify-between mb-6">
      <h1 class="text-2xl font-bold">Nhật ký Hệ thống (Audit Logs)</h1>
      <el-button circle icon="Refresh" @click="refresh" />
    </div>

    <div class="bg-white p-4 rounded-lg shadow-sm border mb-4 flex gap-4">
      <el-input v-model="filters.keyword" placeholder="Tìm theo Email, Action..." prefix-icon="Search" class="w-1/3" @keyup.enter="handleSearch"/>
      <el-date-picker 
        v-model="filters.dateRange" 
        type="daterange" 
        range-separator="-" 
        start-placeholder="Từ ngày" 
        end-placeholder="Đến ngày"
        value-format="YYYY-MM-DD"
      />
      <el-select v-model="filters.action" placeholder="Loại hành động" clearable>
        <el-option v-for="act in store.actionTypes" :key="act" :label="act" :value="act"/>
      </el-select>
      <el-button type="primary" @click="handleSearch">Lọc</el-button>
    </div>

    <el-card shadow="never">
      <el-table :data="store.auditLogs" v-loading="store.isLoading">
        <el-table-column label="Thời gian" width="180">
          <template #default="{ row }">
            <div class="text-sm font-medium">{{ formatDate(row.createdAt) }}</div>
            <div class="text-xs text-gray-400">{{ formatTime(row.createdAt) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="Người thực hiện" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-avatar :size="28" class="bg-gray-200 text-gray-600 text-xs">{{ row.actorEmail?.charAt(0) }}</el-avatar>
              <div class="flex flex-col">
                <span class="text-sm font-medium">{{ row.actorEmail }}</span>
                <span class="text-[10px] text-gray-500 bg-gray-100 px-1 rounded w-fit">{{ row.actorRole }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="180">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)" effect="light">{{ row.action }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="targetEntity" label="Đối tượng" width="150">
          <template #default="{ row }">
            <span class="font-mono text-xs bg-gray-50 px-2 py-1 border rounded">{{ row.targetEntity }}</span>
          </template>
        </el-table-column>

        <el-table-column align="right" width="100">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewDetail(row)">Chi tiết</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination background layout="prev, pager, next" :total="store.totalLogs" @current-change="handlePageChange" />
      </div>
    </el-card>

    <el-dialog v-model="showModal" title="Chi tiết Thay đổi" width="700px">
      <div class="grid grid-cols-2 gap-4">
        <div class="border rounded p-3 bg-red-50">
          <div class="text-xs font-bold text-red-600 mb-2 uppercase">Dữ liệu Cũ (Before)</div>
          <pre class="text-xs overflow-auto max-h-60">{{ parseJson(selectedLog.beforeData) }}</pre>
        </div>
        <div class="border rounded p-3 bg-green-50">
          <div class="text-xs font-bold text-green-600 mb-2 uppercase">Dữ liệu Mới (After)</div>
          <pre class="text-xs overflow-auto max-h-60">{{ parseJson(selectedLog.afterData) }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useAuditLogStore } from '@/modules/system_governance/stores/audit-log.store';

const store = useAuditLogStore();
const filters = reactive({ keyword: "", action: "", dateRange: [] as string[] });
const showModal = ref(false);
const selectedLog = ref<any>({});

onMounted(() => {
  store.fetchAuditActions();
  handleSearch();
});

const handleSearch = () => {
  store.fetchAuditLogs({
    search: filters.keyword,
    action: filters.action,
    from_date: filters.dateRange?.[0],
    to_date: filters.dateRange?.[1],
    page: 1
  });
};

const handlePageChange = (page: number) => {
  store.fetchAuditLogs({ page, ...filters });
};

const refresh = () => handleSearch();

const viewDetail = (row: any) => {
  selectedLog.value = row;
  showModal.value = true;
};

// Utils
const formatDate = (iso: string) => iso ? new Date(iso).toLocaleDateString('vi-VN') : '';
const formatTime = (iso: string) => iso ? new Date(iso).toLocaleTimeString('vi-VN') : '';
const getActionType = (act: string) => {
  if (act.includes("CREATE")) return "success";
  if (act.includes("DELETE")) return "danger";
  return "warning";
};
const parseJson = (str: string) => {
  try { return JSON.stringify(JSON.parse(str), null, 2); } 
  catch { return str || "Không có dữ liệu"; }
};
</script>