<template>
  <div class="p-6 min-h-screen bg-slate-50">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-end mb-8 gap-4">
      <div>
        <div class="flex items-center gap-3 mb-1">
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-[#0092ff] to-[#01b5ff] flex items-center justify-center shadow-lg shadow-blue-200">
            <span class="text-xl text-white">📧</span>
          </div>
          <h1 class="text-2xl font-black text-slate-800 tracking-tight">
            Quản Lý Mẫu Truyền Thông
          </h1>
        </div>
        <p class="text-slate-500 text-sm ml-14">
          Tất cả các mẫu Email được thiết kế và quản lý tập trung trên hệ thống Brevo.
        </p>
      </div>

      <el-button
        type="primary"
        @click="handleSync"
        :loading="automationStore.isSyncing"
        class="!rounded-xl !px-6 !h-11 !font-bold !bg-[#0092ff] hover:!bg-[#007acc] !border-none shadow-xl shadow-blue-200 transition-all hover:-translate-y-0.5 flex items-center"
      >
        <span class="text-lg mr-2" :class="{'animate-spin': automationStore.isSyncing}">🔄</span> 
        Đồng bộ từ Brevo ngay
      </el-button>
    </div>

    <div class="mb-6 p-4 rounded-2xl bg-blue-50/50 border border-blue-100 flex items-start gap-4">
      <div class="text-blue-500 text-2xl mt-1">💡</div>
      <div>
        <h4 class="font-bold text-blue-900 mb-1">Quy trình làm việc mới</h4>
        <p class="text-sm text-blue-700/80 leading-relaxed">
          1. Truy cập <strong>Brevo (Sendinblue)</strong> để thiết kế bằng trình kéo thả (Drag & Drop).<br/>
          2. Tại các vị trí cần cá nhân hóa, bạn gõ <code v-pre class="bg-white px-1 py-0.5 rounded text-indigo-600 font-bold">{{params.student_name}}</code>.<br/>
          3. Lưu mẫu trên Brevo, sau đó quay lại trang này và nhấn nút <strong>Đồng bộ</strong> ở góc phải.
        </p>
      </div>
    </div>

    <el-card shadow="never" class="!rounded-2xl !border-slate-200">
      <div class="flex items-center gap-2 mb-6">
        <span class="text-lg">📋</span>
        <h3 class="font-bold text-slate-800">Danh sách Mẫu hiện có ({{ dbTemplates.length }})</h3>
      </div>

      <el-table 
        v-loading="isLoadingData" 
        :data="dbTemplates" 
        style="width: 100%" 
        class="custom-table"
        :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 'bold' }"
      >
        <el-table-column prop="brevoTemplateId" label="ID Brevo" width="100" align="center">
          <template #default="scope">
            <el-tag type="info" class="!font-mono !font-bold">{{ scope.row.brevoTemplateId || scope.row.id }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="Tên Mẫu Email" min-width="250">
          <template #default="scope">
            <span class="font-semibold text-slate-700">{{ scope.row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="subject" label="Tiêu đề (Subject)" min-width="300">
          <template #default="scope">
            <span class="text-slate-500 italic">{{ scope.row.subject || 'Không có tiêu đề' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="isActive" label="Trạng thái" width="150" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isActive !== false ? 'success' : 'danger'" class="!rounded-lg">
              {{ scope.row.isActive !== false ? '🟢 Active' : '🔴 Inactive' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="lastSyncedAt" label="Lần đồng bộ cuối" width="180" align="right">
          <template #default="scope">
            <span class="text-xs text-slate-400 font-medium">
              {{ formatDate(scope.row.lastSyncedAt) }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useCrmAutomationStore } from '@/modules/crm/stores/crm-automation.store';
import { crmAutomationService } from '@/modules/crm/services/crm-automation.service';

const automationStore = useCrmAutomationStore();

const dbTemplates = ref<any[]>([]);
const isLoadingData = ref(false);

const fetchTemplates = async () => {
  isLoadingData.value = true;
  try {
    const res = await crmAutomationService.getTemplates();
    const data = res.data || res;
    dbTemplates.value = data.result || data.data || data || [];
  } catch (error) {
    console.error('Lỗi khi tải danh sách mẫu:', error);
  } finally {
    isLoadingData.value = false;
  }
};

const handleSync = async () => {
  await automationStore.syncTemplates();
  await fetchTemplates();
};

const formatDate = (dateString?: string) => {
  if (!dateString) return 'Vừa xong';
  const date = new Date(dateString);
  return date.toLocaleString('vi-VN', { 
    hour: '2-digit', minute: '2-digit', 
    day: '2-digit', month: '2-digit', year: 'numeric' 
  });
};

onMounted(() => {
  fetchTemplates();
});
</script>

<style scoped>
.custom-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.custom-table :deep(.el-table__cell) {
  padding: 16px 0;
  border-bottom: 1px dashed #e2e8f0;
}
</style>