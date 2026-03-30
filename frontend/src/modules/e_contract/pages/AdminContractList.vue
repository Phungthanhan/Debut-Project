<template>
  <div class="p-4 md:p-8 bg-gray-50 min-h-screen">
    <div class="mb-8 flex justify-between items-end">
      <div>
        <h1 class="text-3xl font-black text-gray-900 tracking-tight">Quản lý Hồ sơ Ký kết</h1>
        <p class="text-gray-500 mt-2 text-sm">Theo dõi trạng thái hợp đồng, xem lịch sử và quản lý rủi ro pháp lý.</p>
      </div>
      <el-button type="primary" @click="fetchContracts" :loading="loading">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới
      </el-button>
    </div>

    <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden">
      <el-table :data="contractList" v-loading="loading" style="width: 100%" size="large" stripe>
        
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="templateCode" label="Mẫu Hợp Đồng" min-width="150">
          <template #default="scope">
            <span class="font-bold text-gray-800">{{ scope.row.templateCode }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="userId" label="User ID" width="100" align="center">
          <template #default="scope">
            <el-tag effect="plain" type="info">UID: {{ scope.row.userId }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="Trạng thái" width="150" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 'SIGNED'" type="success" effect="dark" round>
              <el-icon class="mr-1"><Select /></el-icon> ĐÃ KÝ
            </el-tag>
            <el-tag v-else type="warning" effect="dark" round>
              <el-icon class="mr-1"><Timer /></el-icon> CHỜ KÝ
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="signedAt" label="Thời gian ký" min-width="180">
          <template #default="scope">
            <span v-if="scope.row.signedAt" class="text-sm text-gray-600">
              {{ new Date(scope.row.signedAt).toLocaleString('vi-VN') }}
            </span>
            <span v-else class="text-sm text-gray-400 italic">Chưa xác định</span>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="150" align="center" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'SIGNED' && scope.row.pdfUrl" 
              type="primary" 
              link 
              @click="viewPdf(scope.row.pdfUrl)"
            >
              Xem bản gốc PDF
            </el-button>
            <span v-else class="text-xs text-gray-400">Đang chờ User</span>
          </template>
        </el-table-column>

      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Refresh, Select, Timer } from '@element-plus/icons-vue';
import request from '@/shared/services/request';
import { ElMessage } from 'element-plus';

const loading = ref(false);
const contractList = ref([]);

const fetchContracts = async () => {
  loading.value = true;
  try {
    const res = await request.get('/admin/e-contracts/list');
    const data = res.data || res;
    contractList.value = data.result || [];
  } catch (error) {
    ElMessage.error('Không tải được danh sách hồ sơ!');
  } finally {
    loading.value = false;
  }
};

const viewPdf = (url: string) => {
  window.open(url, '_blank'); // Mở tab mới xem PDF
};

onMounted(() => {
  fetchContracts();
});
</script>