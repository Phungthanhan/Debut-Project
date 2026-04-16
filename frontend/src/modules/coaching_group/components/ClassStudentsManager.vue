<template>
  <div>
    <el-drawer :model-value="visible" @update:model-value="$emit('update:visible', $event)" :title="`👥 Sĩ số Lớp học: ${classTitle}`" size="450px">
      <div v-loading="loading" class="h-full flex flex-col">
        <div class="bg-blue-50 p-3 rounded-lg border border-blue-100 mb-4 flex justify-between items-center">
          <span class="text-sm font-bold text-blue-900 block">Tổng học viên: <span class="text-lg font-black text-blue-700 ml-1">{{ students.length }}</span></span>
          <BaseButton variant="primary" size="sm" @click="isAddModalVisible = true">
            + Thêm Học Viên
          </BaseButton>
        </div>

        <div v-if="students.length === 0" class="flex-1 flex flex-col items-center justify-center text-center p-6 bg-gray-50 border-2 border-dashed border-gray-200 rounded-xl">
          <p class="text-gray-500 font-medium">Lớp đang trống.<br/>Chưa có học sinh nào.</p>
        </div>
        
        <div v-else class="flex-1 overflow-y-auto space-y-3 pr-2 pb-6">
          <div v-for="stu in students" :key="stu.studentId" class="flex items-center gap-3 p-3 bg-white border border-gray-200 rounded-xl shadow-sm group">
            <BaseAvatar :name="stu.studentName" size="md" />
            <div class="flex-1 min-w-0">
              <div class="font-bold text-gray-900 truncate text-sm">{{ stu.studentName }}</div>
              <div class="flex gap-1.5 mt-1">
                <BaseBadge :variant="stu.bookingStatus === 'CONFIRMED' ? 'success' : 'warning'" size="sm">
                  {{ stu.bookingStatus === 'CONFIRMED' ? '✅ Đã chốt suất' : '⏳ Đang chờ' }}
                </BaseBadge>
              </div>
            </div>
            <el-popconfirm title="Đá học viên về Bể chờ?" @confirm="$emit('remove', stu.studentId)">
              <template #reference>
                <BaseButton variant="destructive" size="icon" class="opacity-0 group-hover:opacity-100"><el-icon><Delete /></el-icon></BaseButton>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="isAddModalVisible" title="🎣 Vớt Học Viên Từ Bể Chờ" width="500px" append-to-body>
      <div v-if="poolStudents.length === 0" class="text-center py-10 text-gray-500">
        Bể chờ đang trống.
      </div>
      <div v-else class="space-y-3 max-h-[400px] overflow-y-auto pr-2">
        <div v-for="poolStu in poolStudents" :key="poolStu.studentId" class="flex items-center justify-between p-3 border border-gray-200 rounded-xl bg-gray-50">
          <div class="flex items-center gap-3">
            <BaseAvatar :name="poolStu.studentName" size="sm" />
            <div>
              <div class="font-bold text-gray-800 text-sm">{{ poolStu.studentName }}</div>
              <div class="text-[10px] text-gray-500">ID: {{ poolStu.studentId }}</div>
            </div>
          </div>
          <BaseButton variant="outline" size="sm" @click="handleAdd(poolStu.studentId)">+ Chọn</BaseButton>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { Delete } from '@element-plus/icons-vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';

const props = defineProps(['visible', 'classTitle', 'students', 'poolStudents', 'loading']);
const emit = defineEmits(['update:visible', 'remove', 'add', 'open-pool']);

const isAddModalVisible = ref(false);

// Trigger fetch pool khi mở modal
watch(isAddModalVisible, (val) => {
  if (val) emit('open-pool');
});

const handleAdd = (id: number) => {
  emit('add', id);
  isAddModalVisible.value = false;
};
</script>