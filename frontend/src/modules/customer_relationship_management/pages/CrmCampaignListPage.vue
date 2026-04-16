<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">🕸️ Trạm Điều Khiển Kịch Bản</h1>
        <p class="text-slate-500 font-medium mt-1">Quản lý các luồng Automation (Gửi Mail, Zalo, chia Lead tự động).</p>
      </div>
      <el-button type="primary" class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6" @click="goToBuilder('new')">
        + Tạo Kịch Bản Mới
      </el-button>
    </div>

    <div class="bg-white rounded-2xl border border-slate-100 shadow-sm p-4 flex flex-col md:flex-row gap-4 items-center">
      <el-input
        v-model="searchKeyword"
        placeholder="🔍 Tìm nhanh tên Kịch bản..."
        class="!w-full md:!w-80"
        clearable
      />
      
      <div class="flex items-center gap-2 w-full md:w-auto">
        <span class="text-xs font-bold text-slate-500 whitespace-nowrap">Trạng thái:</span>
        <el-select v-model="filterStatus" class="!w-full md:!w-36">
          <el-option label="Tất cả" value="ALL" />
          <el-option label="🟢 Đang chạy" value="ACTIVE" />
          <el-option label="⚪ Đã dừng" value="INACTIVE" />
        </el-select>
      </div>

      <div class="flex items-center gap-2 w-full md:w-auto">
        <span class="text-xs font-bold text-slate-500 whitespace-nowrap">Ngòi nổ:</span>
        <el-select v-model="filterTrigger" class="!w-full md:!w-48">
          <el-option label="Tất cả" value="ALL" />
          <el-option label="🎯 Lọt vào Phân khúc" value="SEGMENT_JOINED" />
          <el-option label="🏷️ Được gắn Thẻ (Tag)" value="TAG_ADDED" />
          <el-option label="🕹️ Kích hoạt Thủ công" value="MANUAL" />
        </el-select>
      </div>
      
      <div class="flex-1"></div>
      
      <div class="text-xs font-medium text-slate-400 bg-slate-50 px-3 py-1.5 rounded-lg border border-slate-200">
        Đang hiển thị: <b class="text-indigo-600">{{ filteredCampaigns.length }}</b> / {{ store.campaigns.length }}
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
                <p class="font-bold text-slate-800 text-base leading-tight hover:text-indigo-600 cursor-pointer transition-colors" @click="goToBuilder(scope.row.id)">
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
              <el-tag v-if="scope.row.triggerType === 'SEGMENT_JOINED'" type="primary" size="small" class="!rounded-md w-fit !border-none !bg-indigo-50 font-bold">
                🎯 Lọt vào Phân khúc
              </el-tag>
              <el-tag v-else-if="scope.row.triggerType === 'TAG_ADDED' || scope.row.triggerType === 'TAG'" type="warning" size="small" class="!rounded-md w-fit !border-none !bg-amber-50 font-bold">
                🏷️ Được gắn Thẻ (Tag)
              </el-tag>
              <el-tag v-else type="info" size="small" class="!rounded-md w-fit !border-none !bg-slate-100 font-bold">
                Mặc định
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hiệu quả (Nhiệt độ)" min-width="200">
          <template #default="scope">
            <div class="flex flex-col gap-1.5 w-full pr-4">
              <div class="flex justify-between items-end text-xs mb-1">
                <span class="text-slate-500">Tham gia: <b class="text-slate-800">{{ scope.row.enrolledCount || 0 }}</b> khách</span>
              </div>
              
              <el-tooltip :content="`Tỷ lệ mở Email/Zalo: ${scope.row.openRate || 0}%`" placement="top">
                <div class="flex items-center gap-2">
                  <i class="text-[10px]">👁️</i>
                  <el-progress :percentage="scope.row.openRate || 0" :stroke-width="6" color="#10b981" :show-text="false" class="flex-1" />
                  <span class="text-[10px] font-bold text-emerald-600 w-6 text-right">{{ scope.row.openRate || 0 }}%</span>
                </div>
              </el-tooltip>

              <el-tooltip :content="`Tỷ lệ Click Link: ${scope.row.clickRate || 0}%`" placement="bottom">
                <div class="flex items-center gap-2">
                  <i class="text-[10px]">🖱️</i>
                  <el-progress :percentage="scope.row.clickRate || 0" :stroke-width="6" color="#f59e0b" :show-text="false" class="flex-1" />
                  <span class="text-[10px] font-bold text-amber-500 w-6 text-right">{{ scope.row.clickRate || 0 }}%</span>
                </div>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Hoạt động" width="120" align="center">
          <template #default="scope">
            <el-switch 
              v-model="scope.row.isActive" 
              style="--el-switch-on-color: #10b981;"
              @change="handleToggleStatus(scope.row)" 
            />
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="150">
          <template #default="scope">
            <span class="text-xs text-slate-500">{{ formatDate(scope.row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column fixed="right" width="220" align="right">
          <template #default="scope">
            <div class="flex justify-end gap-2">
              <el-tooltip content="Xem Báo Cáo" placement="top">
                <el-button circle plain type="success" @click="goToReport(scope.row.id)">
                  <i class="el-icon-data-line">📊</i>
                </el-button>
              </el-tooltip>
              
              <el-tooltip content="Chỉnh sửa Sơ đồ" placement="top">
                <el-button circle plain type="primary" @click="goToBuilder(scope.row.id)">
                  <i class="el-icon-set-up">⚙️</i>
                </el-button>
              </el-tooltip>

              <el-tooltip content="Nhân bản (Clone)" placement="top">
                <el-button circle plain type="warning" @click="handleClone(scope.row.id)" :loading="store.isProcessing">
                  <i class="el-icon-document-copy">📑</i>
                </el-button>
              </el-tooltip>

              <el-popconfirm title="Xóa kịch bản này vĩnh viễn?" @confirm="handleDelete(scope.row.id)" width="200">
                <template #reference>
                  <el-button circle plain type="danger">
                    <i class="el-icon-delete">🗑️</i>
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="Ngòi nổ (Trigger)" min-width="180">
          <template #default="scope">
            <div class="flex flex-col gap-1">
              <el-tag v-if="scope.row.triggerType === 'SEGMENT'" type="primary" size="small" class="!rounded-md w-fit !border-none !bg-indigo-50 font-bold">
                🎯 Lọt vào Phân khúc
              </el-tag>
              <el-tag v-else-if="scope.row.triggerType === 'TAG_ADDED' || scope.row.triggerType === 'TAG'" type="warning" size="small" class="!rounded-md w-fit !border-none !bg-amber-50 font-bold">
                🏷️ Được gắn Thẻ (Tag)
              </el-tag>
              <el-tag v-else-if="scope.row.triggerType === 'MANUAL'" type="danger" size="small" class="!rounded-md w-fit !border-none !bg-rose-50 font-bold">
                🕹️ Kích hoạt Thủ công
              </el-tag>
              <el-tag v-else type="info" size="small" class="!rounded-md w-fit !border-none !bg-slate-100 font-bold">
                {{ scope.row.triggerType }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCrmCampaignStore } from '../stores/crm-campaign.store';
import dayjs from 'dayjs';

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
    if (filterTrigger.value !== 'ALL') matchTrigger = campaign.triggerType === filterTrigger.value;

    // Trả về true nếu thỏa mãn CẢ 3 ĐIỀU KIỆN
    return matchName && matchStatus && matchTrigger;
  });
});

onMounted(() => {
  store.fetchCampaigns();
});

// --- ACTIONS ---
const handleToggleStatus = async (row: any) => {
  // Trạng thái (isActive) trên UI đã tự đổi nhờ v-model, ta lấy nó truyền xuống làm 'currentStatus'
  const success = await store.toggleStatusAction(row.id, row.isActive);
  if (!success) {
    // Nếu API lỗi, revert lại switch trên UI
    row.isActive = !row.isActive;
  }
};

const handleClone = async (id: number) => {
  await store.cloneAction(id);
};

const handleDelete = async (id: number) => {
  await store.deleteAction(id);
};

// --- NAVIGATION ---
const goToBuilder = (id: number | 'new') => {
  if (id === 'new') {
    // Chuyển sang màn hình Builder ở chế độ tạo mới
    router.push({ name: 'CrmWorkflowBuilder', params: { id: 'new' } });
  } else {
    // Chuyển sang màn hình Builder để edit
    router.push({ name: 'CrmWorkflowBuilder', params: { id: id.toString() } });
  }
};

const goToReport = (id: number) => {
  // Chuyển sang màn hình Dashboard Báo cáo chiến dịch
  router.push({ name: 'CrmCampaignReport', params: { id: id.toString() } });
};

// --- UTILS ---
const formatDate = (dateString?: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY');
};
</script>