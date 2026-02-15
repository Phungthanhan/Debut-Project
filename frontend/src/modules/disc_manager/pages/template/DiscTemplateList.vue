<script setup lang="ts">
import { reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Plus, Search, CopyDocument, Edit, MoreFilled, View, Delete,
  Promotion, Check, Close, Lock
} from '@element-plus/icons-vue';

// 1. Import Store & Service
import { useDiscStore } from '../../stores/disc.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // [MỚI] Import Auth Store
import DiscService, { 
  DiscStatus, 
  DiscAccessLevel, 
  type DiscTemplate 
} from '../../services/disc.service';

// 2. Init
const router = useRouter();
const discStore = useDiscStore();
const authStore = useAuthStore(); // Init Auth

// [MỚI] Lấy thông tin User hiện tại để phân quyền hiển thị
const currentUserId = computed(() => authStore.user?.id);
// Giả sử hàm check role của bạn là hasRole hoặc check trong array roles
console.log("hello admin");
console.log(authStore.user)
const isOfficeAdmin = computed(() => authStore.user?.roles.includes('OFFICE_ADMIN'));

// 3. State Bộ lọc
const filter = reactive({
  page: 1,
  limit: 10,
  keyword: '',
  status: '' as DiscStatus | '', 
  accessLevel: '' as DiscAccessLevel | ''
});

// 4. Computed Data
const tableData = computed(() => discStore.templates);
const total = computed(() => discStore.totalTemplates);
const loading = computed(() => discStore.loading);

// --- ACTIONS ---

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
  filter.page = 1;
  fetchData();
};

const handlePageChange = (page: number) => {
  filter.page = page;
  fetchData();
};

// [MỚI] Hàm Gửi Duyệt (Dành cho Creator)
const handleSubmitReview = async (row: DiscTemplate) => {
  try {
    await ElMessageBox.confirm(
      'Sau khi gửi duyệt, bạn sẽ không thể chỉnh sửa nội dung cho đến khi Admin phản hồi. Tiếp tục?',
      'Gửi yêu cầu duyệt',
      { confirmButtonText: 'Gửi duyệt', cancelButtonText: 'Hủy', type: 'info' }
    );

    // Gọi API updateStatus -> pending_review
    await DiscService.updateStatus(row.id, DiscStatus.PENDING_REVIEW);
    ElMessage.success('Đã gửi yêu cầu duyệt thành công');
    fetchData();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Có lỗi xảy ra');
  }
};

// [MỚI] Hàm Duyệt Bài (Dành cho Office Admin)
const handleApprove = async (row: DiscTemplate, isApproved: boolean) => {
  const actionText = isApproved ? 'Duyệt & Xuất bản' : 'Từ chối & Trả về';
  
  try {
    // Nếu từ chối thì cần lý do (Optional)
    let rejectReason = '';
    if (!isApproved) {
       const { value } = await ElMessageBox.prompt('Vui lòng nhập lý do từ chối:', 'Từ chối duyệt', {
          confirmButtonText: 'Trả về',
          cancelButtonText: 'Hủy',
       });
       rejectReason = value;
    } else {
       await ElMessageBox.confirm(
          'Bài test này sẽ được công khai ngay lập tức. Nếu có bài cũ đang chạy, nó sẽ bị thay thế. Tiếp tục?',
          'Xác nhận duyệt',
          { confirmButtonText: 'Duyệt ngay', type: 'success' }
       );
    }

    // Gọi API Approval
    await DiscService.approveTemplate(row.id, { approved: isApproved, rejectReason });
    
    ElMessage.success(isApproved ? 'Đã xuất bản bài test!' : 'Đã trả bài test về nháp.');
    fetchData();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Thao tác thất bại');
  }
};

const handleClone = (row: DiscTemplate) => {
  // ... (Giữ nguyên logic Clone xịn xò của bạn ở đây) ...
  // Để ngắn gọn tôi không paste lại đoạn clone trùng mã ở trên, bạn cứ giữ nguyên nhé.
   ElMessageBox.confirm(`Nhân bản "${row.title}"?`, 'Xác nhận', { type: 'warning' })
    .then(async () => {
        await DiscService.cloneTemplate(row.id);
        ElMessage.success('Nhân bản thành công');
        fetchData();
    });
};

const handleDelete = async (row: DiscTemplate) => {
    // ... (Giữ nguyên logic Delete) ...
    await ElMessageBox.confirm('Chắc chắn xóa (ẩn)?', 'Warning', { type: 'warning' });
    await DiscService.updateStatus(row.id, DiscStatus.DEPRECATED);
    ElMessage.success('Đã xóa');
    fetchData();
};

const goToCreate = () => router.push('/admin/disc/templates/create');
const goToEdit = (id: number) => router.push(`/admin/disc/templates/${id}`);

// Helper Styles
const getStatusTag = (status: DiscStatus) => {
    switch (status) {
        case DiscStatus.PUBLISHED: return { type: 'success', label: 'Đang chạy' };
        case DiscStatus.PENDING_REVIEW: return { type: 'warning', label: 'Chờ duyệt' };
        case DiscStatus.DRAFT: return { type: 'info', label: 'Bản nháp' };
        case DiscStatus.DEPRECATED: return { type: 'danger', label: 'Đã ẩn' };
        default: return { type: '', label: status };
    }
};

const getAccessLevelStyle = (level: DiscAccessLevel) => {
  // ... (Giữ nguyên style đẹp của bạn) ...
  switch (level) {
    case DiscAccessLevel.OPEN: return { color: '#10b981', borderColor: '#10b981', bg: '#ecfdf5' };
    case DiscAccessLevel.INTERNAL: return { color: '#3b82f6', borderColor: '#3b82f6', bg: '#eff6ff' };
    default: return { color: '#6b7280', borderColor: '#dcdfe6', bg: '#f9fafb' };
  }
};

// Lifecycle
onMounted(async () => {
  // 1. Kiểm tra nếu mất user do F5 thì lấy lại
  if (!authStore.user) {
     // console.log("Mất user do F5, đang lấy lại...");
     
     // ⚠️ QUAN TRỌNG: Hãy thay 'getMyInfo()' bằng tên hàm đúng trong auth.store.ts của bạn
     // Ví dụ: await authStore.getProfile(); hoặc await authStore.init();
     try {
         await authStore.fetchUserProfile(); 
     } catch (e) {
         console.error("Không lấy được thông tin user:", e);
     }
  }

  // 2. Sau khi có user rồi thì mới load dữ liệu bảng
  fetchData();
});
</script>

<template>
  <div class="page p-6">
    <div class="bg-white p-6 rounded-lg shadow-sm">
      
      <div class="flex justify-between items-center mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Quản lý Đề thi DISC</h1>
          <p class="text-gray-500 text-sm">Phân quyền, phê duyệt và xuất bản đề thi.</p>
        </div>
        <el-button type="primary" size="large" @click="goToCreate">
          <el-icon class="mr-2"><Plus /></el-icon> Tạo đề mới
        </el-button>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6 bg-gray-50 p-4 rounded-lg">
          <el-input v-model="filter.keyword" placeholder="Tìm kiếm..." clearable @change="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="filter.status" placeholder="Trạng thái" clearable @change="handleSearch">
              <el-option label="Đang chạy (Published)" :value="DiscStatus.PUBLISHED" />
              <el-option label="Chờ duyệt (Pending)" :value="DiscStatus.PENDING_REVIEW" />
              <el-option label="Bản nháp (Draft)" :value="DiscStatus.DRAFT" />
              <el-option label="Đã ẩn (Deprecated)" :value="DiscStatus.DEPRECATED" />
          </el-select>
          <el-select v-model="filter.accessLevel" placeholder="Phạm vi" clearable @change="handleSearch">
             <el-option label="Công khai" :value="DiscAccessLevel.OPEN" />
             <el-option label="Nội bộ" :value="DiscAccessLevel.INTERNAL" />
             <el-option label="Riêng tư" :value="DiscAccessLevel.PRIVATE_LINK" />
          </el-select>
      </div>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
          
          <el-table-column label="Thông tin đề thi" min-width="280">
            <template #default="{ row }">
              <div class="flex flex-col gap-1">
                <div class="font-bold text-gray-800 text-base hover:text-blue-600 cursor-pointer" @click="goToEdit(row.id)">
                    {{ row.title }}
                </div>
                
                <div class="flex items-center gap-2">
                    <el-tag size="small" type="info" effect="plain" class="font-mono">{{ row.code }}</el-tag>
                    
                    <div v-if="row.createdBy" class="flex items-center gap-1 text-xs text-gray-500 bg-gray-100 px-2 py-0.5 rounded-full">
                        <span class="font-semibold">👤 {{ row.createdBy }}</span>
                    </div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="150" align="center">
            <template #default="{ row }">
              <div v-if="row.status === DiscStatus.PENDING_REVIEW" class="animate-pulse">
                  <el-tag type="warning" effect="dark" round>Chờ duyệt</el-tag>
              </div>
              <el-tag v-else :type="getStatusTag(row.status).type" effect="light" round>
                 {{ getStatusTag(row.status).label }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Phạm vi" width="140" align="center">
             <template #default="{ row }">
                 <span class="text-xs font-bold px-2 py-1 rounded border" 
                    :style="getAccessLevelStyle(row.accessLevel)">
                    {{ row.accessLevel }}
                 </span>
             </template>
          </el-table-column>

          <el-table-column label="Hành động" width="220" align="right" fixed="right">
            <template #default="{ row }">
              <div class="flex justify-end items-center gap-2">
                
                <el-tooltip v-if="!isOfficeAdmin && row.status === DiscStatus.DRAFT" content="Gửi duyệt">
                    <el-button type="success" plain size="small" @click="handleSubmitReview(row)">
                        <el-icon class="mr-1"><Promotion /></el-icon> Gửi
                    </el-button>
                </el-tooltip>

                <div v-if="isOfficeAdmin && row.status === DiscStatus.PENDING_REVIEW" class="flex bg-orange-50 px-2 py-1 rounded border border-orange-200">
                    <el-tooltip content="Duyệt & Xuất bản">
                        <el-button type="success" size="small" circle @click="handleApprove(row, true)">
                             <el-icon><Check /></el-icon>
                        </el-button>
                    </el-tooltip>
                    <el-tooltip content="Từ chối / Trả về">
                        <el-button type="danger" size="small" circle @click="handleApprove(row, false)">
                             <el-icon><Close /></el-icon>
                        </el-button>
                    </el-tooltip>
                </div>

                <template v-else>
                    <el-tooltip content="Chỉnh sửa">
                      <el-button 
                        v-if="(row.createdBy === currentUserId && row.status !== DiscStatus.PUBLISHED) || !isOfficeAdmin"
                        type="primary" link 
                        @click="goToEdit(row.id)"
                      >
                        <el-icon size="18"><Edit /></el-icon>
                      </el-button>
                    </el-tooltip>

                    <el-button type="warning" link @click="handleClone(row)">
                        <el-icon size="18"><CopyDocument /></el-icon>
                    </el-button>

                    <el-dropdown trigger="click">
                        <el-button link><el-icon size="18" class="rotate-90"><MoreFilled /></el-icon></el-button>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item :icon="View">Xem trước</el-dropdown-item>
                                <el-dropdown-item :icon="Delete" class="!text-red-500" @click="handleDelete(row)">Xóa</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </template>

              </div>
            </template>
          </el-table-column>

      </el-table>
      
      <div class="flex justify-end mt-4">
         <el-pagination 
            background layout="total, prev, pager, next" 
            :total="total" 
            :page-size="filter.limit" 
            @current-change="handlePageChange" 
         />
      </div>

    </div>
  </div>
</template>