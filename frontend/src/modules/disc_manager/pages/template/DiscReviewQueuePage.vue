<script setup lang="ts">
import { onMounted, reactive, computed } from 'vue';
import { useRouter } from 'vue-router';
// Import Disc Store
import { useDiscStore } from '../../stores/disc.store';

// LƯU Ý: Nếu đường dẫn AuthStore của bạn bị lỗi, hãy tạm comment dòng này lại 
// và sửa biến currentAdminId = 1 để test giao diện trước.
import { useAuthStore } from '@/modules/auth/stores/auth.store';

import { Edit, Refresh, Lock } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const router = useRouter();
const discStore = useDiscStore(); 
const authStore = useAuthStore(); 

const currentAdminId = computed(() => {
  return authStore.user?.id || 0; 
});

const filterForm = reactive({
  status: 'PENDING_REVIEW'
});

onMounted(() => {
  handleSearch();
});

const handleSearch = () => {
  discStore.fetchPendingReports({
    page: 1, 
    status: filterForm.status || undefined
  });
};

const handlePageChange = (newPage: number) => {
  discStore.fetchPendingReports({ page: newPage });
};

// --- LOGIC XỬ LÝ REVIEW ---
const handleReview = async (row: any) => {
  // [SỬA LỖI]: Backend trả về là id chứ không phải report_id
  const reportId = row.id || row.report_id;
  const lockedBy = row.lockedBy || row.locked_by;
  const lockedByName = row.lockedByName || row.locked_by_name;

  if (!reportId) {
    ElMessage.error('Lỗi dữ liệu: Không tìm thấy ID báo cáo!');
    return;
  }

  // Kiểm tra khóa
  if (lockedBy && lockedBy !== currentAdminId.value) {
      ElMessage.warning(`Báo cáo này đang được xử lý bởi ${lockedByName || 'Admin khác'}`);
      return;
  }

  try {
    await discStore.acquireReportLock(reportId);
    router.push({ name: 'AdminReportEdit', params: { id: reportId } });
  } catch (error: any) {
    const errorMsg = error.response?.data?.message || 'Không thể truy cập báo cáo lúc này.';
    ElMessage.error(errorMsg);
    handleSearch();
  }
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  try {
    return new Date(dateStr).toLocaleString('vi-VN', {
      hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric'
    });
  } catch (e) {
    return String(dateStr); // Fallback an toàn nếu lỗi parse
  }
};

const getStatusTag = (status: string) => {
    const map: Record<string, any> = {
        PENDING_REVIEW: { type: 'warning', label: 'Chờ duyệt' },
        PUBLISHED: { type: 'success', label: 'Hoàn thành' },
        GENERATING: { type: 'info', label: 'Đang tạo' },
        FAILED: { type: 'danger', label: 'Lỗi tạo AI' },
    };
    return map[status] || { type: 'info', label: status || 'Unknown' };
};
</script>

<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    
    <div class="mb-6 bg-white p-5 rounded-xl shadow-sm border border-gray-100">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Quản lý Báo cáo DISC</h1>
          <p class="text-sm text-gray-500 mt-1">Danh sách các bài test cần rà soát hoặc đã hoàn thành.</p>
        </div>

        <div class="flex gap-3 items-center">
            <el-select 
                v-model="filterForm.status" 
                placeholder="Trạng thái" 
                class="!w-40" 
                @change="handleSearch"
                clearable
            >
                <el-option label="Chờ duyệt" value="PENDING_REVIEW" />
                <el-option label="Đã hoàn thành" value="PUBLISHED" />
                <el-option label="Failed" value="FAILED" />
                <el-option label="Đang tạo" value="GENERATING" />
                <el-option label="Tất cả" value="" />
            </el-select>
            <el-button :icon="Refresh" circle @click="handleSearch" title="Làm mới danh sách" />
        </div>
      </div>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden flex flex-col min-h-[500px]">
      <el-table 
        v-loading="discStore.loading"
        :data="discStore.pendingReports" 
        style="width: 100%; flex-grow: 1;"
        :header-cell-style="{ background: '#f9fafb', color: '#374151', fontWeight: '600' }"
        row-key="id" 
      >
        <el-table-column prop="id" label="ID" width="80" align="center">
            <template #default="{ row }">
                <span class="font-mono text-xs text-gray-500 font-bold">#{{ row.id || row.report_id }}</span>
            </template>
        </el-table-column>

        <el-table-column label="Học viên" min-width="250">
          <template #default="{ row }">
            <div class="flex items-center gap-3 py-2">
              <el-avatar :size="36" class="!bg-indigo-50 !text-indigo-600 font-bold border border-indigo-100">
                 {{ (row.userName || row.user_name || 'U').charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="flex flex-col">
                <span class="font-bold text-gray-800 text-sm">{{ row.userName || row.user_name || 'Unknown User' }}</span>
                <span class="text-xs text-gray-500">{{ row.email }}</span>
                <div class="mt-1">
                     <el-tag size="small" effect="plain" type="info" class="!text-[10px] !h-5 !px-1">
   {{ 
      (row.targetType || row.target_type) === 'student' ? 'Học sinh' : 
      (row.targetType || row.target_type) === 'undergraduate' ? 'Sinh viên ĐH' : 
      'Người đi làm' 
   }}
</el-tag>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Kết quả" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.dominantType || row.dominant_type" effect="dark" color="#6366f1" class="!border-none !font-bold tracking-widest shadow-sm">
               {{ row.dominantType || row.dominant_type }}
            </el-tag>
            <span v-else class="text-xs text-gray-300 italic">Đang tạo...</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="180" align="center">
          <template #default="{ row }">
             <div class="flex flex-col items-center gap-1">
                 <el-tag :type="getStatusTag(row.status).type" effect="light" round size="small">
                    {{ getStatusTag(row.status).label }}
                 </el-tag>

                 <div v-if="row.lockedBy || row.locked_by" 
                      class="flex items-center gap-1 text-[11px] text-amber-700 bg-amber-50 px-2 py-0.5 rounded-full border border-amber-200 mt-1 transition-all"
                      :class="{'animate-pulse': (row.lockedBy || row.locked_by) !== currentAdminId}"
                 >
                    <el-icon :size="12"><Lock /></el-icon>
                    <span class="font-semibold max-w-[100px] truncate" :title="row.lockedByName || row.locked_by_name">
                        {{ (row.lockedBy || row.locked_by) === currentAdminId ? 'Bạn đang sửa' : (row.lockedByName || row.locked_by_name) }}
                    </span>
                 </div>
             </div>
          </template>
        </el-table-column>

        <el-table-column label="Thời gian nộp" width="160" align="right">
          <template #default="{ row }">
            <span class="text-xs text-gray-600 font-mono">{{ formatDate(row.createdAt || row.created_at) }}</span>
          </template>
        </el-table-column>

        <el-table-column fixed="right" label="Thao tác" width="120" align="center">
          <template #default="{ row }">
            <el-tooltip 
                :content="(row.lockedBy || row.locked_by) && (row.lockedBy || row.locked_by) !== currentAdminId 
                    ? `Đang bị khóa bởi: ${row.lockedByName || row.locked_by_name}` 
                    : 'Xem & Duyệt báo cáo'" 
                placement="top"
            >
                <el-button 
                  v-if="authStore.hasPermission('DISC_REPORT_EDIT_DRAFT')"
                  :type="(row.lockedBy || row.locked_by) && (row.lockedBy || row.locked_by) !== currentAdminId ? 'info' : 'primary'" 
                  size="small" 
                  :icon="(row.lockedBy || row.locked_by) && (row.lockedBy || row.locked_by) !== currentAdminId ? Lock : Edit" 
                  class="!rounded-lg transition-all"
                  :disabled="!!((row.lockedBy || row.locked_by) && (row.lockedBy || row.locked_by) !== currentAdminId)"
                  @click="handleReview(row)"
                >
                  {{ (row.lockedBy || row.locked_by) && (row.lockedBy || row.locked_by) !== currentAdminId ? 'Locked' : 'Review' }}
                </el-button>
            </el-tooltip>
          </template>
        </el-table-column>

        <template #empty>
            <div class="py-10 text-center">
                <el-empty description="Không tìm thấy dữ liệu phù hợp" :image-size="100" />
            </div>
        </template>
      </el-table>

      <div class="p-4 border-t border-gray-100 bg-gray-50 flex justify-end">
        <el-pagination
          v-model:current-page="discStore.reportFilter.page"
          v-model:page-size="discStore.reportFilter.size"
          :total="discStore.totalReports"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="handlePageChange"
          @size-change="handleSearch"
        />
      </div>
    </div>
  </div>
</template>