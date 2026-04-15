<template>
  <div class="p-6 max-w-7xl mx-auto hide-scrollbar bg-[#F8FAFC] min-h-screen">
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8 bg-white p-6 md:p-8 rounded-3xl border border-gray-200 shadow-sm relative overflow-hidden">
      <div class="relative z-10">
        <div class="inline-flex items-center gap-2 bg-indigo-50 text-indigo-600 px-3 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-indigo-100">
          <FolderHeart class="w-4 h-4" /> Kho Lưu Trữ
        </div>
        <h1 class="text-3xl font-black text-gray-900 tracking-tight flex items-center gap-3">
          Tài nguyên Truyền thông
        </h1>
        <p class="text-gray-500 text-base mt-2 max-w-2xl leading-relaxed">
          Quản lý hình ảnh, video và tài liệu mẫu để Affiliate sử dụng trong các chiến dịch Marketing.
        </p>
      </div>
      <div class="relative z-10">
        <el-button type="primary" @click="openCreateDrawer" class="!rounded-xl !h-12 px-6 !bg-indigo-600 !border-none font-bold hover-lift shadow-md shadow-indigo-200">
          <Plus class="w-5 h-5 mr-2" /> Thêm Tài nguyên
        </el-button>
      </div>
      <div class="absolute top-0 right-0 -translate-y-1/4 translate-x-1/4 w-48 h-48 bg-gradient-to-br from-indigo-50 to-blue-50 opacity-80 rounded-full blur-3xl pointer-events-none"></div>
    </div>

    <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm mb-6 flex items-center justify-between transition-all">
      <div class="flex items-center gap-4 flex-1">
        <el-input 
          v-model="searchQuery" 
          placeholder="Tìm theo tên tài nguyên..." 
          class="!rounded-xl w-full max-w-md" 
          size="large" 
          clearable
          @input="debounceSearch"
        >
          <template #prefix><Search class="w-4 h-4 text-gray-400" /></template>
        </el-input>
      </div>
      <el-button @click="fetchData" circle size="large" class="hover-lift shadow-sm border-gray-200 text-gray-600 hover:text-indigo-600">
        <RefreshCcw class="w-5 h-5" />
      </el-button>
    </div>

    <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden p-2">
      <el-table
        :data="store.materials"
        v-loading="store.loading"
        class="custom-table"
        style="width: 100%"
        stripe
      >
        <el-table-column label="Tài nguyên" min-width="300">
          <template #default="{ row }">
            <div class="flex items-start gap-4 py-2">
              <div class="w-12 h-12 rounded-xl flex items-center justify-center shrink-0 border" :class="getIconBgColor(row.type)">
                <component :is="getIconComponent(row.type)" class="w-6 h-6" :class="getIconColor(row.type)" />
              </div>
              <div class="flex-1 min-w-0">
                <p class="font-bold text-gray-900 text-sm truncate" :title="row.title">{{ row.title }}</p>
                <p class="text-xs text-gray-500 mt-1 line-clamp-2" :title="row.description">{{ row.description || 'Chưa có mô tả' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Định dạng" width="180">
          <template #default="{ row }">
            <div class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded text-xs font-bold border" :class="getTypeBadgeClass(row.type)">
              {{ getTypeName(row.type) }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái (Hiển thị)" width="180" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-value="ACTIVE"
              inactive-value="INACTIVE"
              active-color="#10b981"
              inactive-color="#cbd5e1"
              @change="() => handleToggleStatus(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="140" align="right">
          <template #default="{ row }">
            <div class="flex items-center justify-end gap-2">
              <el-tooltip content="Chỉnh sửa" placement="top">
                <el-button circle size="small" class="hover:text-indigo-600 hover:bg-indigo-50 hover:border-indigo-200" @click="openEditDrawer(row)">
                  <Edit2 class="w-4 h-4" />
                </el-button>
              </el-tooltip>
              <el-tooltip content="Xóa tài nguyên" placement="top">
                <el-button circle size="small" type="danger" plain class="hover:bg-red-50" @click="handleDelete(row)">
                  <Trash2 class="w-4 h-4" />
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-end p-4 border-t border-gray-50">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="store.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <MktFormDrawer 
      v-model="isDrawerVisible" 
      :edit-data="selectedMaterial"
      @submit-success="fetchData"
    />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useMktMaterialStore } from '../stores/mkt-material.store';
import { ElMessage, ElMessageBox } from 'element-plus';
import MktFormDrawer from '../components/admin/MktFormDrawer.vue'; // Trỏ đúng đường dẫn

// IMPORT ICONS
import { 
  FolderHeart, Plus, Search, RefreshCcw, 
  Image as ImageIcon, Video, FileText, Type, 
  Edit2, Trash2 
} from 'lucide-vue-next';

const store = useMktMaterialStore();

// State Tìm kiếm & Phân trang
const searchQuery = ref("");
let searchTimeout: any = null;
const currentPage = ref(1);
const pageSize = ref(10);

// State Drawer
const isDrawerVisible = ref(false);
const selectedMaterial = ref<any>(null);

// ==========================
// METHODS FETCH & TÌM KIẾM
// ==========================
const fetchData = async () => {
  // Backend Spring Data JPA phân trang từ 0
  await store.fetchAdminMaterials(currentPage.value - 1, pageSize.value, searchQuery.value);
};

const debounceSearch = () => {
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    currentPage.value = 1;
    fetchData();
  }, 500); // Đợi 500ms sau khi ngừng gõ mới gọi API
};

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  currentPage.value = 1;
  fetchData();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchData();
};

// ==========================
// ACTIONS: THÊM, SỬA, XÓA, TOGGLE
// ==========================
const openCreateDrawer = () => {
  selectedMaterial.value = null; // Reset để Form biết là tạo mới
  isDrawerVisible.value = true;
};

const openEditDrawer = (row: any) => {
  selectedMaterial.value = { ...row }; // Clone data truyền vào form
  isDrawerVisible.value = true;
};

const handleToggleStatus = async (row: any) => {
  try {
    await store.toggleStatus(row.id);
    ElMessage.success(`Đã đổi trạng thái thành ${row.status === 'ACTIVE' ? 'Hiển thị' : 'Ẩn'}!`);
  } catch (error) {
    ElMessage.error("Lỗi khi thay đổi trạng thái!");
    row.status = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'; // Revert UI
  }
};

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn xóa vĩnh viễn tài nguyên "${row.title}" không?`,
      'Cảnh báo xóa',
      {
        confirmButtonText: 'Xóa vĩnh viễn',
        cancelButtonText: 'Hủy',
        type: 'error',
        confirmButtonClass: '!bg-red-500 !border-red-500 hover:!bg-red-600',
      }
    );
    
    await store.deleteMaterial(row.id);
    ElMessage.success("Xóa tài nguyên thành công!");
    fetchData();
  } catch (e) {
    // User bấm Hủy
  }
};

// ==========================
// UTILS (RENDER UI ICONS)
// ==========================
const getIconComponent = (type: string) => {
  switch (type) {
    case 'BANNER': return ImageIcon;
    case 'VIDEO': return Video;
    case 'POST_CONTENT': return Type;
    default: return FileText;
  }
};

const getIconBgColor = (type: string) => {
  switch (type) {
    case 'BANNER': return 'bg-emerald-50 border-emerald-100';
    case 'VIDEO': return 'bg-blue-50 border-blue-100';
    case 'POST_CONTENT': return 'bg-purple-50 border-purple-100';
    default: return 'bg-orange-50 border-orange-100';
  }
};

const getIconColor = (type: string) => {
  switch (type) {
    case 'BANNER': return 'text-emerald-500';
    case 'VIDEO': return 'text-blue-500';
    case 'POST_CONTENT': return 'text-purple-500';
    default: return 'text-orange-500';
  }
};

const getTypeName = (type: string) => {
  switch (type) {
    case 'BANNER': return 'Hình ảnh (Banner)';
    case 'VIDEO': return 'Video ngắn';
    case 'POST_CONTENT': return 'Bài viết mẫu';
    case 'DOCUMENT': return 'Tài liệu (PDF)';
    default: return 'Khác';
  }
};

const getTypeBadgeClass = (type: string) => {
  switch (type) {
    case 'BANNER': return 'bg-emerald-50 text-emerald-700 border-emerald-200';
    case 'VIDEO': return 'bg-blue-50 text-blue-700 border-blue-200';
    case 'POST_CONTENT': return 'bg-purple-50 text-purple-700 border-purple-200';
    case 'DOCUMENT': return 'bg-orange-50 text-orange-700 border-orange-200';
    default: return 'bg-gray-50 text-gray-700 border-gray-200';
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
/* Table Styling - Chuẩn Apple */
.custom-table {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #64748b;
  border-radius: 12px;
}
:deep(.el-table th.el-table__cell) {
  font-weight: 800 !important;
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.05em;
  padding: 16px 0;
}
:deep(.el-table__row) {
  transition: background-color 0.2s ease;
}
:deep(.el-table__row:hover > td.el-table__cell) {
  background-color: #f8fafc !important;
}

/* Animations */
.hover-lift {
  transition: transform 0.2s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.hover-lift:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 15px -3px rgba(79, 70, 229, 0.2), 0 4px 6px -2px rgba(79, 70, 229, 0.1);
}
</style>