<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    
    <div class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl font-black text-gray-900">Quản Lý Kho Tài Nguyên MKT</h1>
        <p class="text-gray-500 text-sm mt-1">Quản lý banner, video, bài viết mẫu cung cấp cho hệ thống Affiliate.</p>
      </div>
      <el-button 
        type="primary" 
        size="large" 
        class="font-bold shadow-lg shadow-indigo-200 px-6 rounded-xl"
        @click="showDrawer = true"
      >
        <el-icon class="mr-2"><Plus /></el-icon> TẢI LÊN MỚI
      </el-button>
    </div>

    <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm mb-6 flex flex-col sm:flex-row gap-4">
      <el-input
        v-model="searchQuery"
        placeholder="Tìm kiếm theo tiêu đề..."
        class="w-full sm:max-w-md"
        clearable
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" plain @click="handleSearch">Tìm kiếm</el-button>
    </div>

    <div class="bg-white rounded-xl border border-gray-100 shadow-sm overflow-hidden">
      <el-table 
        :data="store.materials" 
        v-loading="store.loading" 
        style="width: 100%"
        row-class-name="hover:bg-gray-50 transition-colors"
      >
        <el-table-column label="Preview" width="100" align="center">
          <template #default="{ row }">
            <div class="w-12 h-12 rounded-lg bg-gray-100 overflow-hidden flex items-center justify-center border border-gray-200">
              <img v-if="row.type === 'BANNER' && row.fileUrl" :src="row.fileUrl" class="w-full h-full object-cover" />
              <el-icon v-else-if="row.type === 'VIDEO'" class="text-xl text-gray-400"><VideoPlay /></el-icon>
              <el-icon v-else-if="row.type === 'DOCUMENT'" class="text-xl text-gray-400"><Document /></el-icon>
              <el-icon v-else class="text-xl text-gray-400"><EditPen /></el-icon>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Tiêu đề & Nội dung" min-width="300">
          <template #default="{ row }">
            <div class="font-bold text-gray-900 mb-1">{{ row.title }}</div>
            <div class="text-xs text-gray-500 line-clamp-1" :title="row.description || row.contentText">
              {{ row.description || row.contentText || 'Không có mô tả' }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Loại" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" effect="light" round class="font-bold">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái (Hiển thị)" width="180" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-value="ACTIVE"
              inactive-value="INACTIVE"
              active-text="Bật"
              inactive-text="Tắt"
              inline-prompt
              style="--el-switch-on-color: #10b981; --el-switch-off-color: #9ca3af"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="160" align="center">
          <template #default="{ row }">
            <span class="text-sm text-gray-500">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="p-4 border-t border-gray-100 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="store.total"
          background
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <MktFormDrawer v-model="showDrawer" @success="reloadList" />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Plus, Search, VideoPlay, Document, EditPen } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import MktFormDrawer from '../components/admin/MktFormDrawer.vue';
import { useMktMaterialStore } from '../stores/mkt_material.store';
import { MktMaterialService } from '../services/mkt_material.service';
import { MaterialStatus, type MktMaterial } from '../types/mkt_material.type';

const store = useMktMaterialStore();

const showDrawer = ref(false);
const searchQuery = ref('');
const currentPage = ref(1);
const pageSize = 10;

// Load dữ liệu
const loadData = async () => {
  // Page ca Spring Boot bt u t 0
  await store.fetchAdminMaterials(currentPage.value - 1, pageSize, searchQuery.value);
};

const handleSearch = () => {
  currentPage.value = 1;
  loadData();
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  loadData();
};

const reloadList = () => {
  currentPage.value = 1;
  loadData();
};

// Đổi trạng thái Bật/Tắt
const handleToggleStatus = async (row: MktMaterial) => {
  try {
    const res = await MktMaterialService.toggleStatus(row.id);
    if (res.code === 1000) {
      ElMessage.success('Đã cập nhật trạng thái hiển thị');
    }
  } catch (error) {
    ElMessage.error('Lỗi khi đổi trạng thái');
    row.status = row.status === MaterialStatus.ACTIVE ? MaterialStatus.INACTIVE : MaterialStatus.ACTIVE;
  }
};

// Utilities
const getTypeTag = (type: string) => {
  switch (type) {
    case 'BANNER': return 'success';
    case 'VIDEO': return 'warning';
    case 'DOCUMENT': return 'danger';
    case 'SAMPLE_POST': return 'info';
    default: return '';
  }
};

const formatDate = (dateString: string) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
/* Tuỳ chỉnh table header cho sạch sẽ */
:deep(.el-table__header-wrapper th) {
  background-color: #f9fafb !important;
  color: #374151 !important;
  font-weight: 700 !important;
  border-bottom: 2px solid #e5e7eb;
}
</style>