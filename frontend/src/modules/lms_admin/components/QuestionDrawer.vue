<template>
  <el-drawer 
    :model-value="visible" 
    @update:model-value="$emit('update:visible', $event)"
    :title="editingId ? '✨ Chỉnh sửa Câu hỏi' : '✨ Thêm Câu Hỏi Mới'" 
    size="600px" 
    class="!p-0 rounded-l-[calc(var(--radius)+10px)]"
    @closed="resetForm"
  >
    <div class="h-full flex flex-col bg-slate-50" v-loading="isSubmitting">
      <div class="flex-1 overflow-y-auto p-6 space-y-6 custom-scrollbar">
        
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="block text-xs font-bold text-slate-600 mb-1.5 uppercase tracking-wider">Chủ đề <span class="text-red-500">*</span></label>
            <el-select v-model="formData.categoryId" placeholder="Chọn danh mục..." class="w-full !rounded-xl" size="large">
              <el-option label="📁 Chưa phân loại" :value="-1" />
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </div>
          <div>
            <label class="block text-xs font-bold text-slate-600 mb-1.5 uppercase tracking-wider">Độ khó <span class="text-red-500">*</span></label>
            <el-select v-model="formData.level" placeholder="Chọn độ khó" class="w-full !rounded-xl" size="large">
              <el-option label="🟢 Dễ (EASY)" value="EASY" />
              <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
              <el-option label="🔴 Khó (HARD)" value="HARD" />
            </el-select>
          </div>
        </div>

        <div>
          <label class="block text-xs font-bold text-slate-600 mb-1.5 uppercase tracking-wider">Loại câu hỏi <span class="text-red-500">*</span></label>
          <el-radio-group v-model="formData.questionType" class="w-full flex custom-radio-group" @change="handleTypeChange">
            <el-radio-button label="SINGLE_CHOICE" class="flex-1 !mr-0">◉ 1 Đáp án đúng</el-radio-button>
            <el-radio-button label="MULTIPLE_CHOICE" class="flex-1 !mr-0">☑ Nhiều đáp án đúng</el-radio-button>
            <el-radio-button label="ESSAY" class="flex-1 !mr-0">📝 Tự luận</el-radio-button> 
          </el-radio-group>
        </div>

        <div v-if="formData.questionType === 'ESSAY'" class="bg-indigo-50 border border-indigo-100 p-4 rounded-xl animate-fade-in">
          <label class="block text-xs font-bold text-indigo-700 mb-1.5 uppercase tracking-wider">Chế độ chấm điểm <span class="text-red-500">*</span></label>
          <el-select v-model="formData.gradingMode" class="w-full !rounded-xl" size="large">
            <el-option label="⚡ Tự động (Chỉ cần có nhập nội dung là Đạt)" value="AUTO_PASS" />
            <el-option label="👨‍🏫 Chuyên gia chấm (Thủ công)" value="MANUAL" />
          </el-select>
          <p class="text-[11px] text-slate-500 mt-2 font-medium">
            <span v-if="formData.gradingMode === 'AUTO_PASS'">Hệ thống sẽ tự cộng điểm ngay khi học viên gõ bất kỳ ký tự nào và nộp bài.</span>
            <span v-else>Bài thi sẽ chuyển sang trạng thái "Chờ duyệt". Bạn cần vào mục Quản lý chấm thi để cho điểm.</span>
          </p>
        </div>

        <div>
          <label class="block text-xs font-bold text-slate-600 mb-1.5 uppercase tracking-wider">Nội dung câu hỏi <span class="text-red-500">*</span></label>
          <el-input 
            v-model="formData.content" 
            type="textarea" 
            :rows="4" 
            placeholder="Nhập nội dung câu hỏi..." 
            class="!text-base font-medium"
          />
        </div>

        <div v-if="formData.questionType !== 'ESSAY'" class="animate-fade-in">
          <div class="flex justify-between items-end mb-2">
            <label class="block text-xs font-bold text-slate-600 uppercase tracking-wider">Các đáp án <span class="text-red-500">*</span></label>
            <el-button type="primary" plain size="small" class="!rounded-lg !font-bold" @click="addOption">➕ Thêm đáp án</el-button>
          </div>
          
          <div class="space-y-3">
            <div v-for="(opt, index) in formData.options" :key="index" class="flex items-center gap-3 p-3 bg-white border border-slate-200 rounded-xl hover:border-indigo-300 transition-colors group relative shadow-sm">
              <el-radio v-if="formData.questionType === 'SINGLE_CHOICE'" v-model="correctIndex" :label="index" size="large" class="!mr-0 z-10" @change="markCorrectOption(index)">
                <span class="sr-only">Đáp án đúng</span>
              </el-radio>
              
              <el-checkbox v-else v-model="opt.isCorrect" size="large" class="z-10"></el-checkbox>

              <el-input v-model="opt.content" placeholder="Nhập nội dung đáp án..." class="flex-1 !border-none" :class="{'correct-option-input': formData.questionType === 'SINGLE_CHOICE' ? index === correctIndex : opt.isCorrect}" />
              
              <el-button type="danger" text circle class="opacity-0 group-hover:opacity-100 transition-opacity" @click="removeOption(index)">✖</el-button>
              
              <span v-if="opt.isCorrect" class="absolute -top-2.5 -left-2 text-[10px] bg-green-500 text-white px-2 py-0.5 rounded-full font-bold uppercase z-20 shadow-sm border-2 border-white">Đúng</span>
            </div>
          </div>
        </div>

        <div class="pt-2 border-t border-slate-200">
          <label class="block text-xs font-bold mb-1.5 uppercase tracking-wider" :class="formData.questionType === 'ESSAY' ? 'text-indigo-600' : 'text-slate-600'">
            {{ formData.questionType === 'ESSAY' ? 'Đáp án mẫu / Tiêu chí chấm điểm (Quan trọng)' : 'Giải thích đáp án (Không bắt buộc)' }}
          </label>
          <el-input 
            v-model="formData.explanation" 
            type="textarea" 
            :rows="3" 
            :placeholder="formData.questionType === 'ESSAY' ? 'Nhập hướng dẫn để chuyên gia dựa vào đó chấm điểm...' : 'Giải thích vì sao đáp án này đúng...'" 
            class="!text-sm"
          />
          <p class="text-[11px] text-slate-400 mt-1 italic">
             {{ formData.questionType === 'ESSAY' ? 'Chỉ hiển thị cho người chấm thi.' : 'Học viên sẽ thấy giải thích này sau khi nộp bài.' }}
          </p>
        </div>

      </div>

      <div class="p-5 border-t border-slate-200 bg-white flex justify-end gap-3 shrink-0">
        <el-button @click="$emit('update:visible', false)" class="!rounded-xl h-11 px-6 font-bold">Hủy bỏ</el-button>
        <el-button type="primary" @click="handleSave" :loading="isSubmitting" class="!rounded-xl !h-11 !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-500/30 px-8">
          💾 Lưu vào kho
        </el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, watch, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { QuestionBankService } from '../services/question-bank.service';

const props = defineProps<{
  visible: boolean;
  editingId: number | null;
  initialData: any;
  categories: any[];
}>();

const emit = defineEmits(['update:visible', 'refresh']);

const isSubmitting = ref(false);
const correctIndex = ref(0);

const formData = reactive({
  categoryId: -1,
  level: 'EASY',
  questionType: 'SINGLE_CHOICE',
  content: '',
  explanation: '',
  gradingMode: 'AUTO_PASS', // Mặc định tự động pass cho câu tự luận
  options: [
    { content: '', isCorrect: true },
    { content: '', isCorrect: false }
  ]
});

// Lắng nghe dữ liệu truyền vào khi Sửa (Edit)
watch(() => props.visible, (newVal) => {
  if (newVal && props.initialData) {
    const data = props.initialData;
    formData.categoryId = data.categoryId || -1;
    formData.level = data.level || 'EASY';
    formData.questionType = data.questionType || 'SINGLE_CHOICE';
    formData.content = data.content || '';
    formData.explanation = data.explanation || '';
    formData.gradingMode = data.gradingMode || 'AUTO_PASS';
    
    if (data.options && data.options.length > 0) {
      formData.options = data.options.map((o: any) => ({
        content: o.content,
        isCorrect: o.isCorrect || o.is_correct || false
      }));
      if (formData.questionType === 'SINGLE_CHOICE') {
        correctIndex.value = formData.options.findIndex(o => o.isCorrect);
        if (correctIndex.value === -1) correctIndex.value = 0;
      }
    } else {
      formData.options = [
        { content: '', isCorrect: true },
        { content: '', isCorrect: false }
      ];
      correctIndex.value = 0;
    }
  } else if (newVal) {
    resetForm();
  }
});

const resetForm = () => {
  formData.categoryId = -1;
  formData.level = 'EASY';
  formData.questionType = 'SINGLE_CHOICE';
  formData.content = '';
  formData.explanation = '';
  formData.gradingMode = 'AUTO_PASS';
  formData.options = [
    { content: '', isCorrect: true },
    { content: '', isCorrect: false }
  ];
  correctIndex.value = 0;
};

// Xử lý tự động set lại đáp án đúng khi chuyển đổi qua lại giữa Single và Multiple
const handleTypeChange = () => {
  if (formData.questionType === 'SINGLE_CHOICE') {
    const firstCorrect = formData.options.findIndex(o => o.isCorrect);
    correctIndex.value = firstCorrect !== -1 ? firstCorrect : 0;
    markCorrectOption(correctIndex.value);
  }
};

const markCorrectOption = (idx: number) => {
  if (formData.questionType === 'SINGLE_CHOICE') {
    formData.options.forEach((opt, i) => { opt.isCorrect = (i === idx); });
  }
};

const addOption = () => {
  if (formData.options.length >= 4) {
    ElMessage.warning('Chỉ được tạo tối đa 4 đáp án!');
    return;
  }
  formData.options.push({ content: '', isCorrect: false });
};

const removeOption = (idx: number) => {
  if (formData.options.length <= 2) {
    ElMessage.warning('Cần ít nhất 2 đáp án!');
    return;
  }
  formData.options.splice(idx, 1);
  if (formData.questionType === 'SINGLE_CHOICE' && correctIndex.value === idx) {
    correctIndex.value = 0;
    markCorrectOption(0);
  } else if (formData.questionType === 'SINGLE_CHOICE' && correctIndex.value > idx) {
    correctIndex.value--;
  }
};

const handleSave = async () => {
  const content = formData.content.trim();
  // 1. Validate chung
  if (!formData.content.trim()) {
    ElMessage.warning('Vui lòng nhập nội dung câu hỏi!');
    return;
  }

  if (content.length > 2000) {
    ElMessage.warning('Nội dung câu hỏi quá dài (Tối đa 2000 ký tự)!');
    return;
  }

  // Hỗ trợ mọi ngôn ngữ (Tiếng Việt, Trung, Nhật, Hàn, v.v...)
  const hasTextOrNumber = /[\p{L}0-9]/u;
  if (!hasTextOrNumber.test(content)) {
    ElMessage.warning('Nội dung câu hỏi không hợp lệ (Phải chứa ít nhất một chữ cái hoặc chữ số)!');
    return;
  }

  // Validate độ dài ô Giải thích
  if (formData.explanation && formData.explanation.length > 2000) {
    ElMessage.warning('Giải thích đáp án quá dài (Tối đa 2000 ký tự)!');
    return;
  }

  // 2. Validate riêng cho Trắc nghiệm
  if (formData.questionType !== 'ESSAY') {
    if (formData.options.some(o => !o.content.trim())) {
      ElMessage.warning('Vui lòng nhập đầy đủ nội dung các đáp án!');
      return;
    }
    if (formData.questionType === 'MULTIPLE_CHOICE' && formData.options.filter(o => o.isCorrect).length === 0) {
      ElMessage.warning('Câu hỏi Nhiều đáp án phải có ít nhất 1 đáp án đúng!');
      return;
    }
  }

  isSubmitting.value = true;
  try {
    const payload = {
      content: formData.content,
      questionType: formData.questionType,
      level: formData.level,
      categoryId: formData.categoryId === -1 ? null : formData.categoryId,
      explanation: formData.explanation,
      // 🌟 Gửi gradingMode nếu là tự luận, ngược lại gán mặc định AUTO
      gradingMode: formData.questionType === 'ESSAY' ? formData.gradingMode : 'AUTO',
      // 🌟 Nếu là Tự luận thì KHÔNG gửi options lên Backend
      options: formData.questionType === 'ESSAY' ? [] : formData.options.map(o => ({ content: o.content, isCorrect: o.isCorrect }))
    };

    if (props.editingId) {
      await QuestionBankService.updateQuestion(props.editingId, payload);
      ElMessage.success('Cập nhật câu hỏi thành công!');
    } else {
      await QuestionBankService.createQuestion(payload);
      ElMessage.success('Đã thêm câu hỏi vào kho!');
    }

    emit('refresh');
    emit('update:visible', false);
  } catch (error: any) {
    console.error(error);
    ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu câu hỏi!');
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 10px; }

:deep(.custom-radio-group .el-radio-button__inner) { width: 100%; height: 44px; display: flex; align-items: center; justify-content: center; font-weight: bold; font-size: 13px; }
:deep(.custom-radio-group .el-radio-button__original-radio:checked + .el-radio-button__inner) { background-color: #4f46e5; border-color: #4f46e5; box-shadow: none; color: #ffffff; }

:deep(.correct-option-input .el-input__wrapper) { box-shadow: 0 0 0 1px #10b981 !important; background-color: #ecfdf5; }
.correct-option-input :deep(.el-input__inner) { font-weight: bold; color: #065f46; }

/* Thêm animation mượt mà khi đổi loại câu hỏi */
.animate-fade-in {
  animation: fadeIn 0.3s ease-in-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-5px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>