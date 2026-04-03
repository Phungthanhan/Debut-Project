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

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-4 flex-1">
      <el-table :data="store.campaigns" v-loading="store.isLoading" class="w-full">
        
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
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCrmCampaignStore } from '../stores/crm-campaign.store';
import dayjs from 'dayjs';

const router = useRouter();
const store = useCrmCampaignStore();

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