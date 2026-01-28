<script setup lang="ts">
import { reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Plus, 
  Search, 
  CopyDocument, 
  Edit, 
  MoreFilled,
  View 
} from '@element-plus/icons-vue';

// 1. Import Store & Service
import { useDiscStore } from '../../stores/disc.store';
import DiscService, { 
  DiscStatus, 
  DiscAccessLevel, 
  type DiscTemplate 
} from '../../services/disc.service';

// 2. Init
const router = useRouter();
const discStore = useDiscStore(); // Dùng Store thay vì ref cục bộ

// 3. State Bộ lọc (Local State)
// Store quản lý dữ liệu trả về, còn Component quản lý tiêu chí lọc
const filter = reactive({
  page: 1,
  limit: 10,
  keyword: '',
  status: '' as DiscStatus | '', 
  accessLevel: '' as DiscAccessLevel | ''
});

// 4. Computed Data từ Store
const tableData = computed(() => discStore.templates);
const total = computed(() => discStore.totalTemplates);
const loading = computed(() => discStore.loading);

// --- ACTIONS ---

// Fetch Data thông qua Store
const fetchData = () => {
  const params = {
    page: filter.page,
    limit: filter.limit,
    keyword: filter.keyword || undefined,
    status: filter.status || undefined,
    accessLevel: filter.accessLevel || undefined
  };
  discStore.fetchTemplates(params);
};

const handleSearch = () => {
  filter.page = 1; // Reset về trang 1 khi filter
  fetchData();
};

const handlePageChange = (page: number) => {
  filter.page = page;
  fetchData();
};

// Toggle Status nhanh (Gọi Service trực tiếp để tối ưu UX)
const handleStatusChange = async (row: DiscTemplate, newVal: boolean) => {
  const oldStatus = row.status;
  const newStatus = newVal ? DiscStatus.PUBLISHED : DiscStatus.DRAFT;

  try {
    // 1. Optimistic Update (Cập nhật UI trước cho mượt)
    row.status = newStatus; 
    
    // 2. Gọi API
    await DiscService.updateStatus(row.id, newStatus);
    ElMessage.success(`Đã chuyển trạng thái sang ${newStatus}`);
  } catch (e) {
    // 3. Rollback nếu lỗi
    row.status = oldStatus;
    ElMessage.error('Cập nhật trạng thái thất bại');
  }
};

// Clone Template
// Thay thế hàm handleClone cũ bằng hàm này:

const handleClone = (row: DiscTemplate) => {
  ElMessageBox.confirm(
    `Tạo bản sao mới từ bài test "${row.title}"?`,
    'Xác nhận nhân bản',
    {
      confirmButtonText: 'Nhân bản ngay',
      cancelButtonText: 'Hủy',
      type: 'warning',
    }
  ).then(async () => {
    try {
      // --- LẦN 1: Thử nhân bản tự động ---
      const res = await DiscService.cloneTemplate(row.id);
      
      if (res.code === 1000) {
        ElMessage.success('Nhân bản thành công!');
        fetchData(); 
      }
    } catch (error: any) {
      // --- XỬ LÝ LỖI TRÙNG MÃ ---
      
      // TODO: Bạn cần check đúng mã lỗi do Backend trả về. 
      // Ví dụ: error.response?.status === 409 hoặc error.code === 1001
      const isDuplicateError = error.response?.status === 400 || error.message?.includes('exist');

      if (isDuplicateError) {
        // Hiện hộp thoại nhập mã mới
        try {
          const { value: newCode } = await ElMessageBox.prompt(
            `Mã tự sinh bị trùng. Vui lòng nhập mã mới cho bản sao:`, 
            'Xung đột mã đề thi',
            {
              confirmButtonText: 'Lưu & Nhân bản',
              cancelButtonText: 'Hủy',
              inputValue: `${row.code}_COPY_${Date.now().toString().slice(-4)}`, // Gợi ý mã mới
              inputPattern: /^[A-Za-z0-9-_]+$/, // Validate mã (tuỳ bạn)
              inputErrorMessage: 'Mã không được chứa ký tự đặc biệt hoặc để trống',
            }
          );

          // --- LẦN 2: Gọi lại API với mã mới người dùng vừa nhập ---
          if (newCode) {
            const retryRes = await DiscService.cloneTemplate(row.id, newCode);
            if (retryRes.code === 1000) {
              ElMessage.success(`Nhân bản thành công với mã: ${newCode}`);
              fetchData();
            }
          }
        } catch (promptError) {
          // Người dùng bấm Hủy ở hộp thoại nhập mã -> Không làm gì cả
          ElMessage.info('Đã hủy nhân bản');
        }
      } else {
        // Các lỗi khác (Mạng, Server sập, v.v...)
        ElMessage.error(error.message || 'Có lỗi xảy ra khi nhân bản');
      }
    }
  }).catch(() => {
    // Catch của ElMessageBox.confirm ban đầu (Người dùng hủy ngay từ đầu)
  });
};

// Navigation
const goToCreate = () => router.push('/admin/disc/templates/create');
const goToEdit = (id: number) => router.push(`/admin/disc/templates/${id}`);

// Helper: Màu sắc cho Access Level (Dùng biến CSS của bạn)
const getAccessLevelStyle = (level: DiscAccessLevel) => {
  switch (level) {
    case DiscAccessLevel.OPEN:
      return { color: 'var(--color-disc-s)', borderColor: 'var(--color-disc-s)', bg: 'var(--color-disc-s-bg)' }; // Xanh lá
    case DiscAccessLevel.INTERNAL:
      return { color: 'var(--color-primary)', borderColor: 'var(--color-primary)', bg: 'var(--color-primary-bg)' }; // Xanh Royal Blue
    case DiscAccessLevel.PRIVATE_LINK:
      return { color: 'var(--color-royal)', borderColor: 'var(--color-royal)', bg: 'var(--color-royal-bg)' }; // Tím Royal
    default:
      return { color: 'var(--text-secondary)', borderColor: '#dcdfe6', bg: '#f4f4f5' };
  }
};

// Lifecycle
onMounted(() => {
  fetchData();
});
</script>

<template>
  <div class="page">
    <div class="container">
      
      <div class="flex-between mb-4">
        <div>
          <h1 class="text-2xl font-bold mb-1" style="color: var(--color-primary)">
            Danh sách Đề thi DISC
          </h1>
          <p class="text-sm" style="color: var(--text-secondary)">
            Quản lý các bài trắc nghiệm, thiết lập giá và quyền truy cập.
          </p>
        </div>
        
        <el-button 
          type="primary" 
          size="large" 
          class="hover-lift"
          @click="goToCreate"
          style="background-color: var(--color-primary); border: none;"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Tạo bài test
        </el-button>
      </div>

      <div class="ui-card mb-4">
        <div class="grid grid-cols-1 md:grid-cols-12 gap-4">
          
          <div class="md:col-span-5">
            <el-input
              v-model="filter.keyword"
              placeholder="Tìm theo Tên hoặc Mã đề (VD: DISC-01)"
              size="large"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </div>

          <div class="md:col-span-3">
            <el-select 
              v-model="filter.accessLevel" 
              placeholder="Loại truy cập" 
              size="large" 
              class="w-full"
              clearable
              @change="handleSearch"
            >
              <el-option label="Tất cả" value="" />
              <el-option label="Công khai (Open)" :value="DiscAccessLevel.OPEN" />
              <el-option label="Nội bộ (Internal)" :value="DiscAccessLevel.INTERNAL" />
              <el-option label="Link riêng (Private)" :value="DiscAccessLevel.PRIVATE_LINK" />
            </el-select>
          </div>

          <div class="md:col-span-3">
            <el-select 
              v-model="filter.status" 
              placeholder="Trạng thái" 
              size="large" 
              class="w-full"
              clearable
              @change="handleSearch"
            >
              <el-option label="Tất cả" value="" />
              <el-option label="Đang phát hành" :value="DiscStatus.PUBLISHED" />
              <el-option label="Bản nháp" :value="DiscStatus.DRAFT" />
              <el-option label="Đã ẩn" :value="DiscStatus.DEPRECATED" />
            </el-select>
          </div>
          
          </div>
      </div>

      <div class="ui-card" v-loading="loading">
        <el-table :data="tableData" style="width: 100%" row-key="id">
          
          <el-table-column label="Tên bài Test" min-width="280">
            <template #default="{ row }">
              <div class="flex flex-col py-1">
                <span 
                  class="text-base font-semibold cursor-pointer hover:underline transition-colors"
                  style="color: var(--text-primary)"
                  @click="goToEdit(row.id)"
                >
                  {{ row.title }}
                </span>
                <div class="flex items-center gap-2 mt-1">
                  <el-tag size="small" type="info" effect="plain">{{ row.code }}</el-tag>
                  <span class="text-xs" style="color: var(--text-secondary)">Ver {{ row.version }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Quyền truy cập" width="160" align="center">
            <template #default="{ row }">
              <span 
                class="px-3 py-1 rounded-full text-xs font-bold border"
                :style="{
                  color: getAccessLevelStyle(row.accessLevel).color,
                  backgroundColor: getAccessLevelStyle(row.accessLevel).bg,
                  borderColor: getAccessLevelStyle(row.accessLevel).borderColor
                }"
              >
                {{ row.accessLevel }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Giá niêm yết" width="140" :align="'right'">
            <template #default="{ row }">
              <div v-if="row.price > 0" class="font-bold" style="color: var(--color-accent)">
                {{ new Intl.NumberFormat('vi-VN').format(row.price) }} ₫
              </div>
              <div v-else class="text-xs font-semibold px-2 py-1 rounded bg-gray-100 inline-block text-gray-500">
                MIỄN PHÍ
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Phát hành" width="120" :align="'center'">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === DiscStatus.PUBLISHED"
                style="--el-switch-on-color: var(--color-disc-s); --el-switch-off-color: #dcdfe6"
                :disabled="row.status === DiscStatus.DEPRECATED"
                @change="(val : any) => handleStatusChange(row, val as boolean)"
              />
            </template>
          </el-table-column>

          <el-table-column label="Thao tác" width="140" :align="'right'" fixed="right">
            <template #default="{ row }">
              <div class="flex items-center justify-end gap-1">
                
                <el-tooltip content="Chỉnh sửa" placement="top" :show-after="500">
                  <el-button type="primary" link @click="goToEdit(row.id)">
                    <el-icon size="18"><Edit /></el-icon>
                  </el-button>
                </el-tooltip>

                <el-tooltip content="Nhân bản" placement="top" :show-after="500">
                  <el-button type="warning" link @click="handleClone(row)">
                    <el-icon size="18"><CopyDocument /></el-icon>
                  </el-button>
                </el-tooltip>

                <el-dropdown trigger="click">
                  <el-button type="info" link>
                     <el-icon size="18" class="transform rotate-90"><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item :icon="View">Xem trước đề thi</el-dropdown-item>
                      <el-dropdown-item divided class="!text-red-500">Xóa bài thi</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>

              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="flex justify-end mt-6">
          <el-pagination
            background
            layout="prev, pager, next, sizes"
            :total="total"
            :page-sizes="[10, 20, 50]"
            :page-size="filter.limit"
            :current-page="filter.page"
            @current-change="handlePageChange"
            @size-change="(size: number) => { filter.limit = size; fetchData(); }"
          />
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Override CSS riêng nếu cần chỉnh sâu vào Element Plus */
:deep(.el-table th.el-table__cell) {
  background-color: #f9fafb; /* Màu nền header bảng nhẹ nhàng */
  color: var(--text-secondary);
  font-weight: 600;
}

:deep(.el-tag) {
  border: none;
}
</style>