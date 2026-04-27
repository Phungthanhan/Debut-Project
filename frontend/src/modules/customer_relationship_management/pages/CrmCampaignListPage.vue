<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <span class="p-2.5 bg-indigo-600 text-white rounded-xl shadow-lg shadow-indigo-200 flex items-center justify-center">
            <el-icon :size="24"><Share /></el-icon>
          </span>
          Trạm Điều Khiển Kịch Bản
        </h1>
        <p class="text-slate-500 font-medium mt-2 ml-1">
          Quản lý các luồng Automation (Gửi Mail, Zalo, chia Lead tự động).
        </p>
      </div>
      <el-button 
        type="primary" 
        class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6 flex items-center gap-2" 
        @click="goToBuilder('new')"
      >
        <el-icon><Plus /></el-icon> Tạo Kịch Bản Mới
      </el-button>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-5 flex flex-col md:flex-row gap-5 items-center">
      <el-input
        v-model="searchKeyword"
        placeholder="Tìm nhanh tên Kịch bản..."
        class="!w-full md:!w-80 !rounded-xl"
        clearable
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      
      <div class="flex items-center gap-3 w-full md:w-auto">
        <span class="text-xs font-bold text-slate-500 whitespace-nowrap">Trạng thái:</span>
        <el-select v-model="filterStatus" class="!w-full md:!w-40">
          <el-option label="Tất cả" value="ALL" />
          <el-option label="Đang chạy" value="ACTIVE" />
          <el-option label="Đã dừng" value="INACTIVE" />
        </el-select>
      </div>

      <div class="flex items-center gap-3 w-full md:w-auto">
        <span class="text-xs font-bold text-slate-500 whitespace-nowrap">Ngòi nổ:</span>
        <el-select v-model="filterTrigger" class="!w-full md:!w-56">
          <el-option label="Tất cả" value="ALL" />
          <el-option label="Lọt vào Phân khúc" value="SEGMENT_JOINED" />
          <el-option label="Được gắn Thẻ (Tag)" value="TAG_ADDED" />
          <el-option label="Kích hoạt Thủ công" value="MANUAL" />
        </el-select>
      </div>
      
      <div class="flex-1"></div>
      
      <div class="text-xs font-bold text-slate-400 bg-slate-50 px-4 py-2 rounded-xl border border-slate-200">
        Đang hiển thị: <b class="text-indigo-600 text-sm">{{ filteredCampaigns.length }}</b> / {{ store.campaigns.length }}
      </div>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-4 flex-1">
      <el-table :data="filteredCampaigns" v-loading="store.isLoading" class="w-full">
        <el-table-column label="Thông tin Kịch bản" min-width="280">
          <template #default="scope">
            <div class="flex items-start gap-3">
              <div class="mt-1">
                <span v-if="scope.row.isActive" class="w-3 h-3 rounded-full bg-emerald-500 shadow-[0_0_8px_rgba(16,185,129,0.5)] block animate-pulse"></span>
                <span v-else class="w-3 h-3 rounded-full bg-slate-300 block"></span>
              </div>
              <div>
                <p class="font-black text-slate-800 text-base leading-tight hover:text-indigo-600 cursor-pointer transition-colors" @click="goToBuilder(scope.row.id)">
                  {{ scope.row.name }}
                </p>
                <p class="text-xs text-slate-500 line-clamp-1 mt-1">{{ scope.row.description || 'Không có mô tả' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Ngòi nổ (Trigger)" min-width="180">
          <template #default="scope">
            <div class="flex flex-col gap-1">
              <span v-if="scope.row.triggerType === 'SEGMENT_JOINED' || scope.row.triggerType === 'SEGMENT'" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md w-fit border border-indigo-100 bg-indigo-50 text-indigo-600 text-[11px] font-black uppercase tracking-wide">
                <el-icon :size="14"><Aim /></el-icon> Phân khúc
              </span>
              <span v-else-if="scope.row.triggerType === 'TAG_ADDED' || scope.row.triggerType === 'TAG'" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md w-fit border border-amber-100 bg-amber-50 text-amber-600 text-[11px] font-black uppercase tracking-wide">
                <el-icon :size="14"><CollectionTag /></el-icon> Gắn thẻ
              </span>
              <span v-else-if="scope.row.triggerType === 'MANUAL'" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md w-fit border border-rose-100 bg-rose-50 text-rose-600 text-[11px] font-black uppercase tracking-wide">
                <el-icon :size="14"><Pointer /></el-icon> Thủ công
              </span>
              <span v-else class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md w-fit border border-slate-200 bg-slate-100 text-slate-500 text-[11px] font-black uppercase tracking-wide">
                Mặc định
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hiệu quả (Nhiệt độ)" min-width="200">
          <template #default="scope">
            <div class="flex flex-col gap-2 w-full pr-4">
              <div class="flex justify-between items-end text-xs">
                <span class="text-slate-500 font-medium">Tham gia: <b class="text-slate-800">{{ scope.row.enrolledCount || 0 }}</b> khách</span>
              </div>
              
              <el-tooltip :content="`Tỷ lệ mở Email/Zalo: ${scope.row.openRate || 0}%`" placement="top">
                <div class="flex items-center gap-2">
                  <el-icon class="text-emerald-500"><View /></el-icon>
                  <el-progress :percentage="scope.row.openRate || 0" :stroke-width="6" color="#10b981" :show-text="false" class="flex-1" />
                  <span class="text-[10px] font-black text-emerald-600 w-8 text-right">{{ scope.row.openRate || 0 }}%</span>
                </div>
              </el-tooltip>

              <el-tooltip :content="`Tỷ lệ Click Link: ${scope.row.clickRate || 0}%`" placement="bottom">
                <div class="flex items-center gap-2">
                  <el-icon class="text-amber-500"><Mouse /></el-icon>
                  <el-progress :percentage="scope.row.clickRate || 0" :stroke-width="6" color="#f59e0b" :show-text="false" class="flex-1" />
                  <span class="text-[10px] font-black text-amber-500 w-8 text-right">{{ scope.row.clickRate || 0 }}%</span>
                </div>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hoạt động" width="120" align="center">
          <template #default="scope">
            <el-switch 
              v-model="scope.row.isActive" 
              class="!scale-110"
              style="--el-switch-on-color: #10b981;"
              @change="handleToggleStatus(scope.row)" 
            />
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="150" align="center">
          <template #default="scope">
            <span class="text-xs font-bold text-slate-400">{{ formatDate(scope.row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column fixed="right" width="220" align="right">
          <template #default="scope">
            <div class="flex justify-end gap-2">
              <el-tooltip content="Xem Báo Cáo" placement="top">
                <el-button circle plain type="success" @click="goToReport(scope.row.id)" class="!shadow-sm">
                  <el-icon><DataLine /></el-icon>
                </el-button>
              </el-tooltip>
              
              <el-tooltip content="Chỉnh sửa Sơ đồ" placement="top">
                <el-button circle plain type="primary" @click="goToBuilder(scope.row.id)" class="!shadow-sm">
                  <el-icon><EditPen /></el-icon>
                </el-button>
              </el-tooltip>

              <el-tooltip content="Nhân bản (Clone)" placement="top">
                <el-button circle plain type="warning" @click="handleClone(scope.row)" :loading="store.isProcessing" class="!shadow-sm">
                  <el-icon><DocumentCopy /></el-icon>
                </el-button>
              </el-tooltip>

              <el-popconfirm title="Xóa kịch bản này vĩnh viễn?" @confirm="handleDelete(scope.row.id)" width="220" confirm-button-text="Xóa" cancel-button-text="Hủy">
                <template #reference>
                  <el-button circle plain type="danger" class="!shadow-sm">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="Chưa có kịch bản nào được tạo" />
        </template>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCrmCampaignStore } from '../stores/crm-campaign.store';
import dayjs from 'dayjs';
import { ElMessageBox, ElMessage } from 'element-plus';

// --- IMPORT ICONS TỪ ELEMENT PLUS ---
import { 
  Share, Plus, Search, Aim, CollectionTag, Pointer, 
  View, Mouse, DataLine, EditPen, DocumentCopy, Delete 
} from '@element-plus/icons-vue';

const router = useRouter();
const store = useCrmCampaignStore();

const searchKeyword = ref('');
const filterStatus = ref('ALL');
const filterTrigger = ref('ALL');

const filteredCampaigns = computed(() => {
  return store.campaigns.filter(campaign => {
    // 1. Lọc theo tên (Không phân biệt hoa thường)
    const matchName = campaign.name.toLowerCase().includes(searchKeyword.value.toLowerCase());

    // 2. Lọc theo Trạng thái
    let matchStatus = true;
    if (filterStatus.value === 'ACTIVE') matchStatus = campaign.isActive === true;
    if (filterStatus.value === 'INACTIVE') matchStatus = campaign.isActive === false;

    // 3. Lọc theo Ngòi nổ
    let matchTrigger = true;
    if (filterTrigger.value !== 'ALL') {
      if (filterTrigger.value === 'SEGMENT_JOINED') {
        matchTrigger = campaign.triggerType === 'SEGMENT' || campaign.triggerType === 'SEGMENT_JOINED';
      } else if (filterTrigger.value === 'TAG_ADDED') {
        matchTrigger = campaign.triggerType === 'TAG' || campaign.triggerType === 'TAG_ADDED';
      } else {
        matchTrigger = campaign.triggerType === filterTrigger.value;
      }
    }

    return matchName && matchStatus && matchTrigger;
  });
});

onMounted(() => {
  store.fetchCampaigns();
});

// --- ACTIONS ---

// 🌟 ĐÃ FIX: THÊM XÁC NHẬN KHI BẬT/TẮT CÔNG TẮC
const handleToggleStatus = async (row: any) => {
  const actionText = row.isActive ? 'KÍCH HOẠT' : 'TẠM DỪNG';
  const typeConfirm = row.isActive ? 'success' : 'warning';

  try {
    // 1. Hiển thị Popup xác nhận
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} kịch bản "${row.name}" không?`,
      'Xác nhận trạng thái',
      {
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy bỏ',
        type: typeConfirm,
        confirmButtonClass: row.isActive ? '!bg-emerald-600 !border-none font-bold' : '!bg-amber-500 !border-none font-bold',
      }
    );

    // 2. Nếu User bấm Đồng ý -> Gọi API lưu
    const success = await store.toggleStatusAction(row.id, row.isActive);
    if (!success) {
      row.isActive = !row.isActive; // Revert nếu API lỗi
    } else {
      ElMessage.success(`Đã ${actionText.toLowerCase()} kịch bản thành công!`);
    }
  } catch (error) {
    // 3. Nếu User bấm Hủy -> Trả lại nút gạt về chỗ cũ ngay lập tức
    row.isActive = !row.isActive;
  }
};

const handleClone = async (row: any) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn nhân bản kịch bản "${row.name}" không? Toàn bộ cấu trúc sẽ được sao chép.`,
      'Xác nhận Nhân bản',
      {
        confirmButtonText: 'Nhân bản ngay',
        cancelButtonText: 'Hủy bỏ',
        type: 'info',
        confirmButtonClass: '!bg-indigo-600 !border-none font-bold',
      }
    );
    await store.cloneAction(row.id);
    ElMessage.success('Nhân bản thành công!');
  } catch (error) {
    // User bấm Hủy, không làm gì cả
  }
};

const handleDelete = async (id: number) => {
  await store.deleteAction(id);
};

// --- NAVIGATION ---
const goToBuilder = (id: number | 'new') => {
  if (id === 'new') {
    router.push({ name: 'CrmWorkflowBuilder', params: { id: 'new' } });
  } else {
    router.push({ name: 'CrmWorkflowBuilder', params: { id: id.toString() } });
  }
};

const goToReport = (id: number) => {
  router.push({ name: 'CrmCampaignReport', params: { id: id.toString() } });
};

// --- UTILS ---
const formatDate = (dateString?: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY');
};
</script>

<style scoped>
/* Ẩn bớt border mặc định của Input Element Plus để cho đẹp */
:deep(.el-input__wrapper) {
  box-shadow: none !important;
  border: 1px solid #e2e8f0;
}
:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) {
  border-color: #818cf8;
}
:deep(.el-select .el-input__wrapper) {
  border-radius: 0.75rem;
}
</style>