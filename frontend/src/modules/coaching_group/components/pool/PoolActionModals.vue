<template>
  <div>
    <el-drawer 
      v-model="showCellDetails" 
      :title="isScheduleMode ? `Học viên rảnh: ${formatDay(selectedCell?.day)} - Ca ${formatShift(selectedCell?.shift)}` : `Nhóm Tính Cách: ${selectedCell?.tag_key}`" 
      size="500px" 
      destroy-on-close
    >
      <div class="h-full flex flex-col px-2">
        <div class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-4 flex justify-between items-center">
          <div><span class="text-sm font-bold text-indigo-900 block">Đang chờ ghép:</span><span class="text-2xl font-black text-indigo-700">{{ cellStudents.length }} học viên</span></div>
          <BaseButton variant="primary" size="sm" @click="openManualClassDialog">Ghép Lớp Ngay</BaseButton>
        </div>

        <div v-loading="loadingCellStudents" class="flex-1 overflow-y-auto space-y-3 custom-scrollbar pr-2 pb-6">
          <div v-for="stu in cellStudents" :key="stu.studentId" class="flex items-center gap-4 p-4 border rounded-xl shadow-sm transition-colors" :class="isOverdue(stu.createdAt) ? 'bg-red-50 border-red-300' : 'bg-white border-gray-200'">
            
            <BaseAvatar :name="stu.studentName" size="lg" :class="isOverdue(stu.createdAt) ? 'ring-2 ring-red-400 ring-offset-2' : ''" />
            
            <div class="flex-1 min-w-0">
              <div class="font-bold truncate text-base" :class="isOverdue(stu.createdAt) ? 'text-red-900' : 'text-gray-900'">{{ stu.studentName }}</div>
              
              <div class="mt-1 mb-1">
                <BaseBadge v-if="stu.bookingStatus === 'PROPOSED_MATCH'" variant="warning" size="sm">🔒 Kẹt ở Lớp Nháp khác</BaseBadge>
                <BaseBadge v-else-if="stu.bookingStatus === 'CONFIRMED'" variant="success" size="sm">✅ Sẵn sàng</BaseBadge>
              </div>
              
              <div class="text-xs flex items-center gap-1 mt-1" :class="isOverdue(stu.createdAt) ? 'text-red-600 font-bold' : 'text-gray-500'">
                <el-icon><Calendar /></el-icon> Đã chờ: {{ calculateWaitDays(stu.createdAt) }}
                <span v-if="isOverdue(stu.createdAt)" class="ml-1 animate-pulse">(Quá hạn!)</span>
              </div>
            </div>
            
            <div class="shrink-0 flex flex-col items-end gap-1">
              <BaseBadge v-if="stu.discType && stu.discType !== 'N/A'" variant="destructive" size="sm">DISC_{{ stu.discType }}</BaseBadge>
              <BaseBadge v-if="stu.targetType && stu.targetType !== 'N/A'" variant="primary" size="sm">{{ stu.targetType }}</BaseBadge>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showCreateClassDialog" title="Tạo Lớp Nháp (Draft) Tùy Chỉnh" width="800px" destroy-on-close class="custom-dialog">
      <div v-loading="creatingClass" class="px-2">
        <div class="bg-gray-50 p-4 rounded-xl mb-5 border border-gray-200">
          <div class="grid grid-cols-2 gap-4 text-sm">
            <div><span class="text-gray-500 block mb-1">Phân khúc:</span><span class="font-bold text-gray-800">{{ selectedCellTargetType }}</span></div>
            <div>
              <span class="text-gray-500 block mb-1">Nhóm gốc:</span>
              <BaseBadge :variant="isScheduleMode ? 'warning' : 'secondary'" size="sm">
                {{ isScheduleMode ? 'Hỗn hợp (Theo lịch)' : selectedCell?.tag_key }}
              </BaseBadge>
            </div>
            <div class="col-span-2 border-t border-gray-200 pt-3 mt-1">
              <span class="text-gray-500 block mb-1">Lộ trình triển khai:</span>
              <span class="font-bold text-indigo-700 text-base">{{ selectedCellPathwayName }}</span>
            </div>
          </div>
        </div>
        
        <el-form ref="formRef" :model="newClassForm" :rules="rules" label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Thời gian bắt đầu (Dự kiến)" prop="startTime">
              <el-date-picker 
                v-model="newClassForm.startTime" 
                type="datetime" 
                placeholder="Chọn ngày giờ" 
                class="w-full" 
                format="DD/MM/YYYY HH:mm" 
                :disabled-date="disabledDate"
              />
            </el-form-item>
            <el-form-item label="Phân công Giảng viên (Tùy chọn)" prop="coachId">
              <el-select v-model="newClassForm.coachId" placeholder="Chọn giảng viên" clearable class="w-full">
                <el-option v-for="coach in availableCoaches" :key="coach.id" :label="coach.fullName" :value="coach.id" />
              </el-select>
            </el-form-item>
          </div>
        </el-form>

        <div class="mt-4 pt-4 border-t border-gray-100">
          <div class="flex justify-between items-end mb-3">
            <h4 class="font-bold text-gray-800">Danh sách ghép lớp ({{ draftStudentsToGraft.length }} em)</h4>
            <BaseButton variant="outline" size="sm" @click="openAddMoreStudentModal">
              <el-icon class="mr-1"><Plus /></el-icon> Vớt thêm
            </BaseButton>
          </div>
          
          <div class="border border-gray-200 rounded-xl overflow-hidden bg-white">
            <div v-if="draftStudentsToGraft.length === 0" class="p-6 text-center text-rose-500 font-medium text-sm">
              ⚠ Lớp đang trống. Vui lòng thêm ít nhất 1 học sinh!
            </div>
            <div v-else class="max-h-60 overflow-y-auto custom-scrollbar">
              <div v-for="(stu, index) in draftStudentsToGraft" :key="stu.studentId" class="flex items-center justify-between p-3 border-b border-gray-100 hover:bg-gray-50">
                <div class="flex items-center gap-3">
                  <BaseAvatar :name="stu.studentName" size="sm" />
                  <div>
                    <div class="font-bold text-gray-800 text-sm">{{ stu.studentName }}</div>
                    <BaseBadge v-if="stu.bookingStatus === 'PROPOSED_MATCH'" variant="warning" size="sm" class="mt-1">🔒 Kẹt ở Lớp Nháp</BaseBadge>
                    <BaseBadge v-else size="sm" variant="secondary" class="mt-1">Tự do</BaseBadge>
                  </div>
                </div>
                <div v-if="stu.bookingStatus === 'PROPOSED_MATCH'"><BaseButton variant="secondary" disabled size="sm"><el-icon class="mr-1"><Lock /></el-icon> Bị Khóa</BaseButton></div>
                <div v-else><BaseButton variant="ghost" class="text-rose-500 hover:text-rose-700 hover:bg-rose-50" size="icon" @click="removeStudentFromDraft(index)"><el-icon class="text-lg"><CircleClose /></el-icon></BaseButton></div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <BaseButton variant="secondary" @click="showCreateClassDialog = false" class="mr-2">Hủy bỏ</BaseButton>
        <BaseButton variant="primary" @click="submitDraftClass" :loading="creatingClass">Lưu Lớp Nháp</BaseButton>
      </template>
    </el-dialog>

    <el-dialog v-model="isSearchStudentModalVisible" title="🎣 Tìm & Vớt Học Viên Khác" width="600px" append-to-body class="custom-dialog">
      <div class="mb-4">
        <el-input v-model="searchStudentQuery" placeholder="Nhập Tên hoặc Email học viên..." clearable size="large" @keyup.enter="handleSearchPoolStudents">
          <template #append><el-button @click="handleSearchPoolStudents" :loading="loadingSearchStudents"><el-icon><Search /></el-icon> Tìm</el-button></template>
        </el-input>
      </div>
      <div v-loading="loadingSearchStudents" class="max-h-[400px] overflow-y-auto custom-scrollbar pr-2">
        <div v-for="stu in poolSearchResults" :key="stu.studentId" class="flex items-center justify-between p-3 border border-gray-200 rounded-xl bg-gray-50 hover:bg-white mb-3 shadow-sm">
          <div class="flex items-center gap-3">
            <BaseAvatar :name="stu.studentName" size="sm" />
            <div>
              <div class="font-bold text-gray-800 text-sm">{{ stu.studentName }}</div>
              <div class="flex flex-wrap gap-1 mt-1">
                <BaseBadge v-if="stu.discType && stu.discType !== 'N/A'" variant="destructive" size="sm">DISC_{{ stu.discType }}</BaseBadge>
                <BaseBadge v-if="stu.targetType && stu.targetType !== 'N/A'" variant="secondary" size="sm">{{ stu.targetType }}</BaseBadge>
              </div>
            </div>
          </div>
          <div v-if="stu.bookingStatus === 'PROPOSED_MATCH'"><BaseButton variant="secondary" disabled size="sm">🔒 Bị khóa</BaseButton></div>
          <div v-else>
            <BaseButton :variant="isStudentAlreadyInDraft(stu.studentId) ? 'secondary' : 'outline'" size="sm" @click="addStudentToDraftGraft(stu)" :disabled="isStudentAlreadyInDraft(stu.studentId)">
              {{ isStudentAlreadyInDraft(stu.studentId) ? 'Đã thêm ✔' : '+ Vớt' }}
            </BaseButton>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import AdminService from '@/modules/coaching_group/services/admin.service';
import { Calendar, Plus, Lock, CircleClose, Search } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const props = defineProps(['availableCoaches']);
const emit = defineEmits(['refresh-heatmap']);

// Form Validation
const formRef = ref<FormInstance>();
const newClassForm = reactive({ startTime: '', coachId: null });

const disabledDate = (time: Date) => time.getTime() < Date.now() - 86400000; 

const rules = reactive<FormRules>({
  startTime: [{ required: true, message: 'Bắt buộc chọn thời gian', trigger: 'change' }]
});

// States
const showCellDetails = ref(false), selectedCell = ref<any>(null), loadingCellStudents = ref(false), cellStudents = ref<any[]>([]);
const showCreateClassDialog = ref(false), creatingClass = ref(false), selectedCellTargetType = ref(''), selectedCellPathwayName = ref('');
const draftStudentsToGraft = ref<any[]>([]);
const isSearchStudentModalVisible = ref(false), searchStudentQuery = ref(''), poolSearchResults = ref<any[]>([]), loadingSearchStudents = ref(false);

// State xác định đang ở chế độ nào
const isScheduleMode = ref(false);

// Format Text
const formatDay = (day: string) => {
  const map: Record<string, string> = { MONDAY: 'Thứ 2', TUESDAY: 'Thứ 3', WEDNESDAY: 'Thứ 4', THURSDAY: 'Thứ 5', FRIDAY: 'Thứ 6', SATURDAY: 'Thứ 7', SUNDAY: 'Chủ Nhật' };
  return map[day] || day;
};
const formatShift = (shift: string) => shift === 'MORNING' ? 'Sáng' : shift === 'AFTERNOON' ? 'Chiều' : 'Tối';

const calculateWaitDays = (createdAt: string) => {
  if (!createdAt) return '0 giờ';
  const diff = Math.abs(new Date().getTime() - new Date(createdAt).getTime());
  const hours = Math.floor(diff / (1000 * 60 * 60));
  if (hours < 24) return `${hours} giờ`;
  return `${Math.floor(hours / 24)} ngày ${hours % 24} giờ`;
};
const isOverdue = (createdAt: string) => calculateWaitDays(createdAt).includes("ngày") && parseInt(calculateWaitDays(createdAt)) >= 2;

// ==========================================
// MỞ TỪ CHẾ ĐỘ TAGS
// ==========================================
const openDrawer = async (cell: any, targetTab: string, pathwayName: string) => {
  isScheduleMode.value = false;
  selectedCell.value = cell; 
  selectedCellTargetType.value = targetTab; 
  selectedCellPathwayName.value = pathwayName;
  showCellDetails.value = true; 
  loadingCellStudents.value = true;
  try {
    const res = await AdminService.getStudentsInHeatmapCell(cell.tag_key, cell.time_slot);
    if (res.code === 1000) cellStudents.value = res.result || [];
  } catch (e) { ElMessage.error('Lỗi tải danh sách'); } finally { loadingCellStudents.value = false; }
};

// ==========================================
// MỞ TỪ CHẾ ĐỘ LỊCH RẢNH (MỚI)
// ==========================================
const openScheduleDrawer = async (cellData: any) => {
  isScheduleMode.value = true;
  selectedCell.value = cellData; 
  selectedCellTargetType.value = 'Lớp Hỗn Hợp (Theo Lịch Rảnh)'; 
  selectedCellPathwayName.value = 'Mở lớp dựa trên thời gian rảnh chung';
  showCellDetails.value = true; 
  loadingCellStudents.value = true;
  
  try {
    // Gọi API Mới
    const res = await AdminService.getStudentsBySchedule(cellData.day, cellData.shift);
    if (res.code === 1000) cellStudents.value = res.result || [];
  } catch (e) { 
    ElMessage.error('Lỗi tải danh sách theo lịch'); 
  } finally { 
    loadingCellStudents.value = false; 
  }
};

defineExpose({ openDrawer, openScheduleDrawer });

const openManualClassDialog = () => { 
  draftStudentsToGraft.value = JSON.parse(JSON.stringify(cellStudents.value)); 
  newClassForm.startTime = ''; newClassForm.coachId = null; 
  if (formRef.value) formRef.value.clearValidate();
  showCreateClassDialog.value = true; 
};

const removeStudentFromDraft = (idx: number) => { draftStudentsToGraft.value.splice(idx, 1); };
const openAddMoreStudentModal = () => { isSearchStudentModalVisible.value = true; searchStudentQuery.value = ''; poolSearchResults.value = []; handleSearchPoolStudents(); };
const handleSearchPoolStudents = async () => { 
  loadingSearchStudents.value = true; 
  try { 
    // Nếu ở chế độ Lịch rảnh, ta search toàn bộ (bỏ trống targetType)
    const targetQuery = isScheduleMode.value ? '' : selectedCellTargetType.value;
    const res = await AdminService.searchPoolStudents(searchStudentQuery.value, targetQuery); 
    if (res.code === 1000) poolSearchResults.value = res.result || []; 
  } catch (e) {} finally { loadingSearchStudents.value = false; } 
};

const isStudentAlreadyInDraft = (id: number) => draftStudentsToGraft.value.some(s => s.studentId === id);
const addStudentToDraftGraft = (stu: any) => { 
  if (!isStudentAlreadyInDraft(stu.studentId)) {
    draftStudentsToGraft.value.push({ ...stu, targetType: stu.targetType || selectedCellTargetType.value, isInOtherDraft: false, isAlreadyMatched: false });
  } 
};

const submitDraftClass = async () => {
  if (!formRef.value) return;
  try {
    const valid = await formRef.value.validate();
    if (!valid) return;

    if (draftStudentsToGraft.value.length === 0) {
      return ElMessage.error('Không thể tạo lớp trống! Vui lòng vớt ít nhất 1 học viên.');
    }

    creatingClass.value = true;
    try {
      // Dữ liệu linh hoạt tùy theo chế độ
      const payload = { 
        targetType: isScheduleMode.value ? 'MIXED' : selectedCellTargetType.value, 
        tagKey: isScheduleMode.value ? 'MIXED_SCHEDULE' : selectedCell.value.tag_key, 
        timeSlot: isScheduleMode.value ? selectedCell.value.shift : selectedCell.value.time_slot, 
        startTime: newClassForm.startTime, 
        coachId: newClassForm.coachId, 
        studentIds: draftStudentsToGraft.value.map(s => s.studentId) 
      };
      
      const res = await AdminService.createDraftClassFromPool(payload);
      if (res.code === 1000) { 
        ElMessage.success('Đã lưu thành công Lớp Nháp!'); 
        showCreateClassDialog.value = false; 
        showCellDetails.value = false; 
        emit('refresh-heatmap'); 
      }
    } catch (e: any) { ElMessage.error(e.response?.data?.message || 'Lỗi tạo lớp'); } finally { creatingClass.value = false; }
  } catch (e) {
    // Validation failed
  }
};
</script>