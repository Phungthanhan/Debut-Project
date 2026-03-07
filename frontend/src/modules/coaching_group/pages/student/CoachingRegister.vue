<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue';
import { useCoachingStore } from '../../stores/coaching.store';
import { VideoPlay, Discount, UserFilled, MagicStick, Check, EditPen, InfoFilled } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

const router = useRouter();
const store = useCoachingStore();
const formRef = ref<FormInstance>();

// Biến lưu text nhập tay cho chủ đề khác
const customTopic = ref('');

// Form Model chính
const form = reactive({
  serviceId: null as number | null,
  topicInterest: '',
  currentLevel: '',
  painPoints: '',
  priorityFactor: 'TIME_FIRST',
  availabilitySlots: [] as string[]
});

// Hiển thị phí cam kết cố định
const currentDeposit = computed(() => '500.000 ₫');

// --- Custom Validator cho Grid Lịch ---
const validateSlots = (rule: any, value: any, callback: any) => {
  if (!form.availabilitySlots || form.availabilitySlots.length === 0) {
    callback(new Error('Bạn phải chọn ít nhất một khung giờ rảnh!'));
  } else {
    callback(); // OK
  }
};

// Validation Rules
const rules = reactive<FormRules>({
  topicInterest: [{ required: true, message: 'Vui lòng chọn chủ đề quan tâm', trigger: 'change' }],
  currentLevel: [{ required: true, message: 'Vui lòng chọn trình độ hiện tại', trigger: 'change' }],
  painPoints: [
    { required: true, message: 'Hãy chia sẻ vấn đề bạn đang gặp phải', trigger: 'blur' },
    { min: 10, message: 'Vui lòng mô tả chi tiết hơn (tối thiểu 10 ký tự)', trigger: 'blur' }
  ],
  // Sử dụng validator thủ công
  availabilitySlots: [{ validator: validateSlots, trigger: 'change' }]
});

// --- Logic Grid Lịch ---
const days = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];
const sessions = ['MORNING', 'AFTERNOON', 'EVENING'];
const dayLabels: Record<string, string> = { MON: 'T2', TUE: 'T3', WED: 'T4', THU: 'T5', FRI: 'T6', SAT: 'T7', SUN: 'CN' };
const sessionLabels: Record<string, string> = { MORNING: 'Sáng', AFTERNOON: 'Chiều', EVENING: 'Tối' };
const getSlotCode = (day: string, session: string) => `${day}_${session}`;

// Logic chọn slot + Cập nhật Validation ngay lập tức
const toggleSlot = (code: string) => {
  const index = form.availabilitySlots.indexOf(code);
  
  if (index > -1) {
    form.availabilitySlots.splice(index, 1);
  } else {
    form.availabilitySlots.push(code);
  }

  // Trigger validate lại ngay lập tức để xóa lỗi đỏ nếu đã chọn
  if (form.availabilitySlots.length > 0) {
    formRef.value?.clearValidate('availabilitySlots');
  } else {
    formRef.value?.validateField('availabilitySlots', () => {});
  }
};

// Logic khi chọn Topic Dropdown
const handleTopicChange = (val: string) => {
  if (val === 'OTHER') {
    form.serviceId = null;
    return;
  }
  if (store.config?.topics) {
    // Tìm theo name vì value của option là name
    const topicObj = store.config.topics.find(t => t.name === val);
    if (topicObj) {
      form.serviceId = Number(topicObj.id);
    }
  }
};

// Submit Form
const onSubmit = async (formEl: FormInstance | undefined) => {
  if (!formEl) return;

  try {
    // 1. Validate toàn bộ form
    await formEl.validate();
    
    // 2. Validate riêng trường hợp nhập tay
    if (form.topicInterest === 'OTHER' && !customTopic.value.trim()) {
      ElMessage.warning('Vui lòng nhập tên chủ đề bạn muốn học!');
      return;
    }

    // 3. Chuẩn bị dữ liệu gửi đi
    const payload = { ...form };
    if (form.topicInterest === 'OTHER') {
      payload.topicInterest = customTopic.value;
    }

    // 4. Gọi API
    const success = await store.submitRegistration(payload);
    if (success) {
      router.push('/group-coaching/my-status');
    }

  } catch (error) {
    console.log('Validation failed:', error);
    ElMessage.error('Vui lòng điền đầy đủ các thông tin bắt buộc!');
  }
};

onMounted(() => {
  store.fetchConfig();
});
</script>

<template>
  <div class="min-h-screen bg-slate-50 py-10 px-4">
    <div class="max-w-4xl mx-auto bg-white rounded-xl shadow-xl border border-slate-100 overflow-hidden">
      
      <div class="p-8 md:p-10 border-b border-slate-100 text-center">
        <div class="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-indigo-100 text-indigo-700 font-bold text-xs uppercase tracking-wider mb-4">
          <el-icon><MagicStick /></el-icon> Group Coaching AI
        </div>
        <h1 class="text-3xl md:text-4xl font-extrabold text-slate-800 mb-3">Đăng ký Ghép nhóm Thực chiến</h1>
        <p class="text-slate-500 max-w-2xl mx-auto">
          Điền thông tin bên dưới, hệ thống AI sẽ phân tích và tìm kiếm đồng đội phù hợp nhất với bạn.
        </p>
      </div>

      <div v-if="store.loading" class="p-10 text-center">
        <el-skeleton :rows="8" animated />
        <p class="text-slate-400 mt-4 text-sm">Đang tải dữ liệu cấu hình...</p>
      </div>

      <div v-else-if="store.config" class="p-6 md:p-10">
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          label-position="top" 
          size="large"
          class="space-y-8"
        >
          
          <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
            <div class="flex flex-col gap-2">
              <el-form-item label="Chủ đề quan tâm" prop="topicInterest" class="!mb-0">
                <el-select 
                  v-model="form.topicInterest" 
                  placeholder="Chọn kỹ năng muốn học..." 
                  class="w-full"
                  filterable
                  @change="handleTopicChange"
                >
                  <template #prefix><el-icon><VideoPlay /></el-icon></template>
                  
                  <el-option 
                    v-for="item in store.config.topics" 
                    :key="item.id" 
                    :label="item.name" 
                    :value="item.name" 
                  />
                  <el-option label="✨ Chủ đề khác (Tôi muốn đề xuất)" value="OTHER" class="!text-indigo-600 font-bold border-t border-slate-100" />
                </el-select>
              </el-form-item>

              <div v-if="form.topicInterest === 'OTHER'" class="animate-fade-in-down">
                <el-input 
                  v-model="customTopic" 
                  placeholder="Nhập chủ đề bạn muốn học..." 
                  class="!w-full shadow-sm"
                >
                   <template #prefix><el-icon class="text-indigo-500"><EditPen /></el-icon></template>
                </el-input>
              </div>
            </div>

            <el-form-item label="Trình độ hiện tại" prop="currentLevel">
              <el-select v-model="form.currentLevel" placeholder="Tự đánh giá..." class="w-full">
                 <template #prefix><el-icon><UserFilled /></el-icon></template>
                 <el-option 
                  v-for="item in store.config.levels" 
                  :key="item.id" 
                  :label="item.name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </div>

          <el-form-item label="Vấn đề lớn nhất bạn đang gặp phải (Pain Points)" prop="painPoints">
            <div class="bg-orange-50 p-4 rounded-xl border border-orange-100 mb-3 text-xs text-orange-700 flex gap-2 items-start">
               <el-icon class="text-lg mt-0.5"><MagicStick /></el-icon>
               <span>
                 <strong>Mẹo:</strong> Hãy mô tả càng chi tiết càng tốt. AI sẽ dựa vào đây để tìm những người có "nỗi đau" giống bạn để ghép nhóm.
               </span>
            </div>
            <el-input 
              v-model="form.painPoints" 
              type="textarea" 
              :rows="4" 
              placeholder="VD: Tôi rất sợ gọi điện lạnh (Cold Call), thường bị khách từ chối ngay 30s đầu..."
              class="!rounded-xl"
            />
          </el-form-item>

          <el-form-item label="Tiêu chí ưu tiên khi xếp lớp" prop="priorityFactor">
            <el-radio-group v-model="form.priorityFactor" class="grid grid-cols-1 md:grid-cols-2 gap-4 w-full">
              <div 
                v-for="p in store.config.priorities" :key="p.id"
                class="border rounded-xl p-4 cursor-pointer transition-all hover:border-indigo-500 hover:bg-slate-50"
                :class="form.priorityFactor === String(p.id) ? 'border-indigo-600 bg-indigo-50 ring-1 ring-indigo-600' : 'border-slate-200'"
                @click="form.priorityFactor = String(p.id)"
              >
                <el-radio :value="String(p.id)" :label="String(p.id)" class="!mr-0 w-full flex items-start">
                  <div class="flex flex-col items-start ml-2">
                    <span class="font-bold text-slate-800 text-base">{{ p.name }}</span>
                    <span class="text-xs text-slate-500 mt-1 font-normal whitespace-normal text-left leading-relaxed">
                       {{ p.id === 'TIME_FIRST' ? 'Hệ thống sẽ tìm nhóm rảnh cùng giờ với bạn (Quan trọng nhất).' : 'Hệ thống sẽ tìm nhóm cùng chủ đề/trình độ (Giờ học có thể thương lượng sau).' }}
                    </span>
                  </div>
                </el-radio>
              </div>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="Khung giờ có thể học (Chọn càng nhiều càng dễ ghép lớp)" prop="availabilitySlots">
            <div class="border rounded-xl overflow-hidden w-full text-sm shadow-sm">
              <div class="grid grid-cols-8 bg-slate-100 border-b">
                <div class="p-3 text-center text-xs font-bold text-slate-500 uppercase tracking-wider">Ca / Thứ</div>
                <div v-for="day in days" :key="day" class="p-3 text-center text-xs font-bold text-slate-700">
                  {{ dayLabels[day] }}
                </div>
              </div>

              <div v-for="sess in sessions" :key="sess" class="grid grid-cols-8 border-b last:border-0 divide-x divide-slate-100">
                <div class="p-2 flex flex-col justify-center items-center bg-slate-50 text-xs font-bold text-slate-500">
                  <span>{{ sessionLabels[sess] }}</span>
                  <span class="text-[10px] font-normal text-slate-400 mt-1">
                    {{ sess === 'MORNING' ? '08:30' : sess === 'AFTERNOON' ? '13:30' : '19:00' }}
                  </span>
                </div>
                
                <div 
                  v-for="day in days" 
                  :key="day" 
                  class="relative h-14 flex items-center justify-center cursor-pointer transition-all duration-200 hover:bg-indigo-50 group"
                  :class="form.availabilitySlots.includes(getSlotCode(day, sess)) ? 'bg-indigo-600 hover:!bg-indigo-700' : ''"
                  @click="toggleSlot(getSlotCode(day, sess))"
                >
                  <el-icon v-if="form.availabilitySlots.includes(getSlotCode(day, sess))" class="text-white font-bold text-xl animate-bounce-in">
                    <Check />
                  </el-icon>
                  <div v-else class="hidden group-hover:block w-2 h-2 rounded-full bg-indigo-200"></div>
                </div>
              </div>
            </div>
            </el-form-item>

          <div class="pt-8 border-t border-slate-100 flex flex-col md:flex-row items-center justify-between gap-4">
            <div class="text-sm text-slate-600 bg-blue-50 px-4 py-3 rounded-lg border border-blue-100">
              <div class="flex items-center gap-2 mb-1">
                 <el-icon class="text-blue-600 text-lg"><InfoFilled /></el-icon>
                 <span class="font-bold text-slate-800">Cơ chế đặt cọc:</span>
              </div>
              <ul class="list-disc pl-5 space-y-1 text-xs">
                <li>Đây là <b>Phí cam kết thiện chí</b> để hệ thống bắt đầu ghép nhóm.</li>
                <li>Số tiền: <b class="text-indigo-600 text-base">{{ currentDeposit }}</b> (Cố định).</li>
                <li>Số tiền này sẽ được <b>trừ vào học phí</b> khi lớp chính thức mở.</li>
                <li>Hoàn tiền <b>100%</b> nếu không tìm được nhóm phù hợp sau 14 ngày.</li>
              </ul>
            </div>
            
            <el-button 
              type="primary" 
              size="large" 
              :loading="store.submitting" 
              @click="onSubmit(formRef)"
              class="!px-10 !rounded-full !font-bold !text-lg shadow-lg shadow-indigo-200 hover:!scale-105 transition-transform w-full md:w-auto"
            >
              Gửi Đăng Ký
            </el-button>
          </div>

        </el-form>
      </div>

      <div v-else class="text-center py-20 text-slate-500">
        <el-icon class="text-5xl text-red-200 mb-4 block mx-auto"><Discount /></el-icon>
        <h3 class="font-bold text-slate-700 mb-2">Không tải được dữ liệu</h3>
        <p class="mb-6 text-sm">Vui lòng kiểm tra kết nối mạng và thử lại.</p>
        <el-button @click="store.fetchConfig()" plain>Tải lại trang</el-button>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* CSS styles */
:deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px;
  box-shadow: none;
  border: 1px solid #e2e8f0;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.el-textarea__inner:focus) {
  background-color: #fff;
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  border-radius: 12px;
  padding: 4px 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset !important;
}
:deep(.el-input__wrapper.is-focus), :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 2px #4f46e5 inset !important;
}

@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in-down {
  animation: fadeInDown 0.3s ease-out forwards;
}

@keyframes bounceIn {
  0% { transform: scale(0); opacity: 0; }
  60% { transform: scale(1.2); opacity: 1; }
  100% { transform: scale(1); }
}
.animate-bounce-in {
  animation: bounceIn 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

:deep(.el-radio__input) { display: none; }
:deep(.el-radio__label) { width: 100%; padding-left: 0; }
</style>