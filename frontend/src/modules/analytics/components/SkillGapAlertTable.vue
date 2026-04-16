<template>
  <div class="w-full h-[350px] relative">
    
    <div v-if="!users || users.length === 0" class="absolute inset-0 flex flex-col items-center justify-center p-8 text-center text-green-600 bg-white">
      <div class="w-16 h-16 bg-green-50 rounded-full flex items-center justify-center mb-3">
        <el-icon class="text-3xl"><CircleCheckFilled /></el-icon>
      </div>
      <h3 class="font-bold text-lg">Hệ thống khỏe mạnh</h3>
      <p class="text-sm text-green-600/70 mt-1">Không phát hiện nhân sự hổng kiến thức.</p>
    </div>

    <el-table 
      v-else 
      :data="users" 
      style="width: 100%" 
      height="100%"
      :row-class-name="'hover:bg-red-50/50 transition-colors'"
    >
      <el-table-column label="Thông tin nhân sự" min-width="180">
        <template #default="{ row }">
          <div class="flex items-center gap-3">
            <el-avatar :size="32" class="bg-red-100 text-red-600 font-bold">
              {{ row.email ? row.email.charAt(0).toUpperCase() : 'U' }}
            </el-avatar>
            <div>
              <div class="font-bold text-gray-800 text-sm truncate w-32" :title="row.email">
                {{ row.email ? row.email.split('@')[0] : 'Unknown' }}
              </div>
              <div class="text-xs text-gray-400">ID: {{ row.userId || row.userid }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      
      <el-table-column label="Số lần rớt" width="100" align="center">
        <template #default="{ row }">
          <el-tag type="danger" effect="dark" round class="font-bold font-mono shadow-sm">
            {{ row.failedAttempts || row.failedattempts || 0 }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="" width="90" align="right">
        <template #default="{ row }">
          <el-button type="danger" size="small" plain @click="pokeUser(row.email)" class="font-semibold">
            <el-icon class="mr-1"><Bell /></el-icon> Nhắc
          </el-button>
        </template>
      </el-table-column>
    </el-table>

  </div>
</template>

<script setup lang="ts">
import { CircleCheckFilled, Bell } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

defineProps<{ users: any[] }>();

const pokeUser = (email: string) => {
  ElMessage.warning(`Đã gửi thông báo yêu cầu học lại tới: ${email || 'Nhân viên'}`);
};
</script>

<style scoped>
:deep(.el-table th.el-table__cell) {
  background-color: #f8fafc; color: #475569; font-weight: 700; text-transform: uppercase; font-size: 12px;
}
:deep(.el-table::before) { display: none; }
</style>