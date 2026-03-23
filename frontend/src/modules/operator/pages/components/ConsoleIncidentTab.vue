<template>
  <div class="h-full flex flex-col md:flex-row gap-6 p-4">
    
    <div class="w-full md:w-5/12 bg-white p-5 rounded-lg border shadow-sm h-fit">
      <h3 class="text-lg font-bold text-gray-800 mb-4 border-b pb-2">
        <el-icon class="mr-1 relative top-0.5"><Warning /></el-icon> Báo cáo mới
      </h3>
      
      <el-form :model="form" label-position="top" size="default">
        <div class="grid grid-cols-2 gap-3">
          <el-form-item label="Loại sự cố">
            <el-select v-model="form.type" placeholder="Chọn loại">
              <el-option label="Kỹ thuật" value="TECHNICAL" />
              <el-option label="Giảng viên" value="TEACHER" />
              <el-option label="Học viên" value="STUDENT" />
              <el-option label="Khác" value="OTHER" />
            </el-select>
          </el-form-item>

          <el-form-item label="Mức độ">
            <el-select v-model="form.severity" placeholder="Mức độ">
              <el-option label="Thấp" value="LOW" />
              <el-option label="Trung bình" value="MEDIUM" />
              <el-option label="Cao" value="HIGH" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="Mô tả chi tiết">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="4" 
            placeholder="Mô tả cụ thể sự việc..." 
          />
        </el-form-item>

        <el-button v-permission="'OPERATING_ACTION_EXECUTE'" type="warning" class="w-full font-bold" :loading="store.processing" @click="submitIncident">
          GỬI BÁO CÁO
        </el-button>
      </el-form>
    </div>

    <div class="w-full md:w-7/12 bg-gray-50 p-5 rounded-lg border h-full overflow-auto">
      <h3 class="text-lg font-bold text-gray-800 mb-4">
        <el-icon class="mr-1 relative top-0.5"><Clock /></el-icon> Lịch sử báo cáo ({{ store.incidents.length }})
      </h3>

      <div v-if="store.incidents.length === 0" class="text-center text-gray-400 py-10">
        <el-empty description="Chưa có sự cố nào được ghi nhận" :image-size="100" />
      </div>

      <el-timeline v-else>
        <el-timeline-item
          v-for="item in store.incidents"
          :key="item.id"
          :timestamp="formatTime(item.created_at)"
          placement="top"
          :type="getSeverityColor(item.severity)"
          :hollow="true"
        >
          <el-card shadow="hover" class="incident-card">
            <div class="flex justify-between items-start mb-2">
              <el-tag :type="getSeverityColor(item.severity)" effect="dark" size="small">
                {{ getTypeName(item.type) }}
              </el-tag>
            </div>
            <p class="text-gray-700 text-sm whitespace-pre-line">{{ item.description }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useOperatingStore } from '../../stores/operating.store'; // Check lại path này
import { Warning, Clock } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus'; // Import thêm để hiện thông báo
import type { ScheduleType, IncidentRequest } from '../../services/operating.service';
import dayjs from 'dayjs';

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();

const form = ref<IncidentRequest>({
  type: 'TECHNICAL',
  severity: 'LOW',
  description: ''
});

// --- UTILS ---
const formatTime = (date: string) => dayjs(date).format('HH:mm DD/MM');

const getSeverityColor = (severity: string) => {
  if (severity === 'HIGH') return 'danger';
  if (severity === 'MEDIUM') return 'warning';
  return 'info'; // LOW
};

const getTypeName = (type: string) => {
  const map: Record<string, string> = {
    'TECHNICAL': 'Kỹ thuật',
    'TEACHER': 'Giảng viên',
    'STUDENT': 'Học viên',
    'OTHER': 'Khác'
  };
  return map[type] || type;
};

// --- ACTIONS ---
const submitIncident = async () => {
  // [FIX UX] Thêm validate
  if (!form.value.description || form.value.description.trim() === '') {
    ElMessage.warning('Vui lòng nhập mô tả sự cố.');
    return;
  }
  
  await store.logIncident(props.scheduleId, props.type, form.value);
  
  // Reset form về mặc định
  form.value = {
    type: 'TECHNICAL',
    severity: 'LOW',
    description: ''
  };
};

// Init load list
onMounted(() => {
  store.fetchIncidents(props.scheduleId, props.type);
});
</script>

<style scoped>
.incident-card :deep(.el-card__body) {
  padding: 10px;
}
</style>