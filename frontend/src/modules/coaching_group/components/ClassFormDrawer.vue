<template>
  <el-drawer 
    :model-value="visible" 
    @update:model-value="$emit('update:visible', $event)"
    :title="formMode === 'CREATE' ? 'KHỞI TẠO LỚP MỚI' : 'CÀI ĐẶT LỚP HỌC'" 
    size="500px" 
    destroy-on-close
  >
    <div class="px-2 h-full flex flex-col">
      <div v-if="formMode === 'EDIT'" class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-6 flex justify-between items-center">
        <div>
          <div class="text-xs font-bold text-indigo-400 uppercase">Đang thao tác trên lớp</div>
          <div class="text-lg font-black text-indigo-900 leading-tight mt-1">{{ localForm.title }}</div>
        </div>
        <BaseBadge :variant="localForm.operatorStatus === 'ACCEPTED' ? 'default' : 'secondary'">
          OPERATOR: {{ localForm.operatorStatus || 'PENDING' }}
        </BaseBadge>
      </div>

      <el-form ref="formRef" :model="localForm" :rules="rules" label-position="top" class="flex-1 space-y-2">
        <el-form-item label="Tên Lớp (Hiển thị cho học viên)" prop="title">
          <el-input v-model="localForm.title" placeholder="VD: Coaching Lãnh Đạo K1 - Chặng 2" size="large" />
        </el-form-item>

        <el-form-item label="Chọn Gói Lộ Trình & Chặng học" prop="blueprintId" v-if="formMode === 'CREATE'">
          <el-select v-model="localForm.blueprintId" @change="onBlueprintChange" placeholder="Tìm kiếm Lộ trình..." class="w-full" filterable size="large">
            <el-option-group v-for="pw in pathways" :key="pw.id" :label="`${pw.name}`">
              <el-option v-for="session in pw.sessions" :key="session.blueprintId" :label="`Chặng ${session.sessionIndex}`" :value="session.blueprintId" class="!h-auto py-2">
                <div class="flex items-center justify-between w-full border-b border-gray-50 pb-1 last:border-0">
                  <div class="flex flex-col leading-tight">
                    <span class="font-bold text-indigo-700 text-sm">Chặng {{ session.sessionIndex }}</span>
                    <span class="text-[10px] text-gray-500">ID: {{ session.blueprintId }}</span>
                  </div>
                </div>
              </el-option>
            </el-option-group>
          </el-select>
        </el-form-item>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Phân công Mentor" prop="coachId">
            <div class="flex w-full gap-2">
              <el-select v-model="localForm.coachId" placeholder="🔍 Tìm Mentor..." class="flex-1" filterable size="large" :filter-method="onFilterCoach">
                <el-option v-for="coach in filteredCoaches" :key="coach.id" :label="coach.fullName" :value="coach.id" class="!h-auto py-2">
                  <div class="flex items-center gap-3">
                    <BaseAvatar :name="coach.fullName" size="sm" />
                    <div class="flex flex-col leading-tight">
                      <span class="font-bold text-gray-800 text-sm">{{ coach.fullName }}</span>
                      <span class="text-xs text-gray-500">{{ coach.email || 'Không có email' }}</span>
                    </div>
                    <BaseBadge v-if="coach.discType" variant="outline" size="sm" class="ml-auto">{{ coach.discType }}</BaseBadge>
                  </div>
                </el-option>
              </el-select>
              
              <el-tooltip content="AI tìm Giảng viên rảnh & rating cao nhất" placement="top">
                <BaseButton variant="outline" size="lg" class="shrink-0 !px-3" @click="handleSmartBooking" :loading="isBookingCoach">
                  <el-icon class="text-orange-500 text-lg"><MagicStick /></el-icon>
                </BaseButton>
              </el-tooltip>
            </div>
          </el-form-item>

          <el-form-item label="Vận Hành (Operator)" prop="operatorId">
            <el-select 
              v-model="localForm.operatorId" 
              placeholder="Nhập Email hoặc Tên Operator..." 
              class="w-full" 
              filterable 
              remote 
              :remote-method="searchOp" 
              size="large"
            >
              <el-option 
                v-for="op in operators" 
                :key="op.id" 
                :label="`${op.fullName} - ${op.email}`" 
                :value="op.id" 
                class="!h-auto py-2"
              >
                <div class="flex items-center gap-3">
                  <BaseAvatar :name="op.fullName" size="sm" />
                  <div class="flex flex-col leading-tight">
                    <span class="font-bold text-gray-800 text-sm">{{ op.fullName }}</span>
                    <span class="text-xs text-gray-500">{{ op.email }}</span>
                  </div>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Sĩ số tối đa" prop="capacity">
            <el-input-number v-model="localForm.capacity" :min="1" :max="50" class="w-full" controls-position="right" size="large" />
          </el-form-item>
          
          <el-form-item label="Lịch khai giảng" prop="timeSlot">
            <el-date-picker 
              v-model="localForm.timeSlot" 
              type="datetime" 
              placeholder="Chọn ngày giờ" 
              format="DD/MM/YYYY HH:mm"
              value-format="YYYY-MM-DDTHH:mm:ss"
              :disabled-date="disabledDate"
              :shortcuts="dateShortcuts"
              size="large" 
              class="w-full" 
            />
          </el-form-item>
        </div>
      </el-form>

      <div class="mt-auto pt-6 border-t border-gray-100 flex gap-3">
        <BaseButton variant="secondary" size="lg" @click="$emit('update:visible', false)">Đóng</BaseButton>
        <template v-if="formMode === 'EDIT'">
          <BaseButton variant="outline" size="lg" class="flex-1" @click="submit('SAVE')">Lưu Nháp</BaseButton>
          <BaseButton 
            variant="primary" 
            size="lg" 
            class="flex-1" 
            :disabled="localForm.operatorStatus !== 'ACCEPTED' || localForm.status === 'OPEN'"
            @click="submit('PUBLISH')"
          >
            {{ localForm.status === 'OPEN' ? 'ĐÃ MỞ' : 'MỞ LỚP' }}
          </BaseButton>
        </template>
        <BaseButton v-else variant="primary" size="lg" class="flex-1" :loading="isSubmitting" @click="submit('CREATE')">
          TẠO LỚP & GỬI YÊU CẦU
        </BaseButton>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { FormInstance } from 'element-plus';
import { MagicStick } from '@element-plus/icons-vue'; // Import thêm icon
import { ElMessage } from 'element-plus'; // Thêm để báo lỗi
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';

const props = defineProps(['visible', 'formMode', 'initialData', 'pathways', 'filteredCoaches', 'operators', 'isSubmitting']);
const emit = defineEmits(['update:visible', 'submit', 'blueprint-change', 'filter-coach', 'search-op', 'smart-booking']);

const isBookingCoach = ref(false);

const formRef = ref<FormInstance>();
const localForm = ref({ ...props.initialData });

// Đồng bộ data khi mở modal
watch(() => props.initialData, (newVal) => {
  localForm.value = { ...newVal };
}, { deep: true });

// --- GIẢI QUYẾT LỖI XSS & NHẬP BẬY BẰNG RULES ---
const rules = {
  title: [
    { required: true, message: 'Vui lòng nhập tên lớp', trigger: 'blur' },
    { min: 5, max: 100, message: 'Tên lớp từ 5 - 100 ký tự', trigger: 'blur' },
    // Chỉ cho phép chữ, số, khoảng trắng và các ký tự cơ bản, CHẶN THẺ HTML/SCRIPT
    { pattern: /^[\p{L}\p{N}\s\-:_.,()]+$/u, message: 'Tên lớp chứa ký tự không hợp lệ', trigger: 'blur' }
  ],
  blueprintId: [{ required: true, message: 'Bắt buộc chọn lộ trình', trigger: 'change' }],
  coachId: [{ required: true, message: 'Bắt buộc phân công Mentor', trigger: 'change' }],
  operatorId: [{ required: true, message: 'Bắt buộc chọn Operator', trigger: 'change' }],
  timeSlot: [{ required: true, message: 'Bắt buộc chọn Lịch', trigger: 'change' }],
  capacity: [
    { required: true, message: 'Bắt buộc nhập sĩ số', trigger: 'blur' },
    { type: 'number', min: 1, max: 50, message: 'Sĩ số tối đa 50 người/lớp', trigger: 'blur' }
  ]
};

// --- GIẢI QUYẾT LỖI CHỌN NGÀY ---
const disabledDate = (time: Date) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const threeMonthsLater = new Date();
  threeMonthsLater.setMonth(threeMonthsLater.getMonth() + 3);
  // Disable ngày trước hôm nay VÀ ngày sau 3 tháng
  return time.getTime() < today.getTime() || time.getTime() > threeMonthsLater.getTime();
};

const dateShortcuts = [
  { text: 'Hôm nay', value: new Date() },
  { text: 'Ngày mai', value: () => { const d = new Date(); d.setTime(d.getTime() + 3600 * 1000 * 24); return d; } },
  { text: 'Tuần sau', value: () => { const d = new Date(); d.setTime(d.getTime() + 3600 * 1000 * 24 * 7); return d; } },
];

const onBlueprintChange = (val: number) => emit('blueprint-change', val);
const onFilterCoach = (val: string) => emit('filter-coach', val);
const searchOp = (val: string) => emit('search-op', val);

const submit = async (actionType: string) => {
  if (!formRef.value) return;
  await formRef.value.validate((valid) => {
    if (valid) emit('submit', actionType, localForm.value);
  });
};

const handleSmartBooking = () => {
  if (!localForm.value.timeSlot) {
    ElMessage.warning("Vui lòng chọn Ngày giờ khai giảng trước khi tìm Giảng viên!");
    return;
  }
  
  if (!localForm.value.blueprintId) {
    ElMessage.warning("Chưa có thông tin Giáo trình để tính thời lượng học!");
    return;
  }

  isBookingCoach.value = true;
  
  // Phát sự kiện lên component cha (AdminClassManagerPage) kèm dữ liệu
  emit('smart-booking', {
    startTime: localForm.value.timeSlot,
    blueprintId: localForm.value.blueprintId,
    // Callback để component cha báo lại khi tìm xong
    onComplete: (coachId: number | null) => {
      isBookingCoach.value = false;
      if (coachId) {
        localForm.value.coachId = coachId; // Tự động fill vào ô select
      }
    }
  });
};
</script>