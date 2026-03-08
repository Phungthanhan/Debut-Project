<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useAdminCoachingStore } from '../../stores/admin-coaching.store';
import { 
  Search, Filter, User, Timer, Refresh 
} from '@element-plus/icons-vue';

const store = useAdminCoachingStore();

// Mapping hiển thị Status cho đẹp
const statusMap: Record<string, any> = {
  PENDING_DEPOSIT: { text: 'Chờ cọc', type: 'warning' },
  DEPOSITED_WAITING: { text: 'Đã cọc - Chờ ghép', type: 'primary' }, // 🔥 Quan trọng nhất
  MATCHED: { text: 'Đã ghép lớp', type: 'success' },
  CONFIRMED: { text: 'Đã chốt', type: 'success' },
  CANCELLED: { text: 'Đã hủy', type: 'info' }
};

// Mapping Level
const levelMap: Record<string, string> = {
  BEGINNER: 'Mới bắt đầu',
  INTERMEDIATE: 'Có kinh nghiệm',
  ADVANCED: 'Chuyên gia'
};

const handleFilter = () => {
  store.fetchRequests();
};

const resetFilter = () => {
  store.filter.status = '';
  store.filter.topic = '';
  store.fetchRequests();
};

onMounted(() => {
  store.fetchRequests();
});
</script>

<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    
    <div class="flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Hàng chờ ghép lớp (Waiting Pool)</h1>
        <p class="text-slate-500 text-sm">Quản lý danh sách học viên đang chờ xếp lớp.</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="store.fetchRequests" :loading="store.loading">
        Làm mới
      </el-button>
    </div>

    <div class="bg-white p-4 rounded-xl shadow-sm mb-6 flex flex-wrap gap-4 items-end">
      
      <div class="w-64">
        <p class="text-xs font-bold text-slate-500 mb-1 uppercase">Trạng thái</p>
        <el-select v-model="store.filter.status" placeholder="Tất cả trạng thái" clearable @change="handleFilter" class="w-full">
          <el-option label="🔥 Đã cọc - Chờ ghép" value="DEPOSITED_WAITING" />
          <el-option label="Chờ đóng tiền cọc" value="PENDING_DEPOSIT" />
          <el-option label="Đã có lớp" value="MATCHED" />
          <el-option label="Đã hủy" value="CANCELLED" />
        </el-select>
      </div>

      <div class="w-64">
        <p class="text-xs font-bold text-slate-500 mb-1 uppercase">Chủ đề</p>
        <el-input 
          v-model="store.filter.topic" 
          placeholder="VD: Sales B2B..." 
          :prefix-icon="Search" 
          clearable 
          @keyup.enter="handleFilter"
        />
      </div>

      <el-button :icon="Filter" @click="handleFilter" type="primary" plain>Lọc dữ liệu</el-button>
      <el-button @click="resetFilter" plain>Mặc định</el-button>
    </div>

    <div class="bg-white rounded-xl shadow-sm overflow-hidden">
      <el-table :data="store.requests" v-loading="store.loading" style="width: 100%" size="large" stripe>
        
        <el-table-column prop="request_id" label="ID" width="80" align="center">
          <template #default="{ row }">
            <span class="font-mono text-slate-400">#{{ row.request_id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Học viên" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <div class="bg-indigo-50 p-2 rounded-full text-indigo-600">
                <el-icon><User /></el-icon>
              </div>
              <div>
                <p class="font-bold text-slate-800">{{ row.user_name || 'Không tên' }}</p>
                <p class="text-xs text-slate-500">{{ row.email }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Nhu cầu học" min-width="200">
          <template #default="{ row }">
            <p class="font-bold text-indigo-700">{{ row.topic }}</p>
            <el-tag size="small" type="info" class="mt-1">{{ levelMap[row.level] || row.level }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Lịch rảnh" min-width="200">
          <template #default="{ row }">
            <div class="flex flex-wrap gap-1">
              <el-tag v-for="slot in row.slots" :key="slot" size="small" effect="plain">
                {{ slot }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Đã chờ" width="150" align="center" sortable prop="waiting_days">
          <template #default="{ row }">
            <div class="flex items-center justify-center gap-1" :class="row.waiting_days > 7 ? 'text-red-600 font-bold' : 'text-slate-600'">
              <el-icon><Timer /></el-icon>
              <span>{{ row.waiting_days }} ngày</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="180" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" effect="dark" round>
              {{ statusMap[row.status]?.text || row.status }}
            </el-tag>
          </template>
        </el-table-column>

      </el-table>

      <div v-if="!store.loading && store.requests.length === 0" class="p-10 text-center">
        <el-empty description="Không tìm thấy yêu cầu nào phù hợp" />
      </div>
    </div>
  </div>
</template>