<template>
  <el-drawer 
    :model-value="visible" 
    @update:model-value="$emit('update:visible', $event)"
    :title="editingId ? '✏️ Chỉnh Sửa Câu Hỏi' : '✨ Thêm Câu Hỏi Mới'" 
    size="550px" 
    destroy-on-close
    append-to-body
    class="strict-drawer"
  >
    <div class="space-y-5 pr-2 pb-6">
      
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="block text-sm font-bold text-slate-700 mb-1">Chủ đề <span class="text-red-500">*</span></label>
          <el-select v-model="form.categoryId" placeholder="Chọn danh mục..." class="w-full">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </div>
        <div>
          <label class="block text-sm font-bold text-slate-700 mb-1">Độ khó <span class="text-red-500">*</span></label>
          <el-select v-model="form.level" class="w-full">
            <el-option label="🟢 Dễ (EASY)" value="EASY" />
            <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
            <el-option label="🔴 Khó (HARD)" value="HARD" />
          </el-select>
        </div>
      </div>

      <div>
        <label class="block text-sm font-bold text-slate-700 mb-2">Loại câu hỏi <span class="text-red-500">*</span></label>
        <el-radio-group v-model="form.questionType" class="w-full flex" @change="handleTypeChange">
          <el-radio-button label="SINGLE_CHOICE" class="flex-1 text-center">◉ 1 Đáp án đúng</el-radio-button>
          <el-radio-button label="MULTIPLE_CHOICE" class="flex-1 text-center">☑ Nhiều đáp án đúng</el-radio-button>
        </el-radio-group>
      </div>

      <div>
        <label class="block text-sm font-bold text-slate-700 mb-1">Nội dung câu hỏi <span class="text-red-500">*</span></label>
        <el-input 
          v-model="form.content" 
          type="textarea" 
          :rows="4" 
          placeholder="Nhập nội dung câu hỏi..." 
          class="rich-text-simulate"
        />
      </div>

      <div class="bg-slate-50 p-4 rounded-xl border border-slate-200">
        <div class="flex justify-between items-center mb-4">
          <label class="block text-sm font-bold text-slate-700">Các đáp án <span class="text-red-500">*</span></label>
          <el-button size="small" type="primary" plain class="!rounded-lg" @click="addOption">+ Thêm đáp án</el-button>
        </div>

        <div class="space-y-3">
          <div v-for="(opt, index) in form.options" :key="index" class="flex items-center gap-3 bg-white p-2 pr-3 rounded-lg border border-slate-200 shadow-sm" :class="{ '!border-green-400 !bg-green-50': form.questionType === 'SINGLE_CHOICE' ? index === correctIndex : opt.isCorrect }">
            <el-radio v-if="form.questionType === 'SINGLE_CHOICE'" v-model="correctIndex" :label="index" size="large" @change="markCorrectOption(index)" class="!mr-0 ml-2">
              <span class="sr-only">Đúng</span>
            </el-radio>
            <el-checkbox v-else v-model="opt.isCorrect" size="large" class="!mr-0 ml-2"></el-checkbox>

            <el-input v-model="opt.content" placeholder="Nhập nội dung đáp án..." class="flex-1 !border-none !shadow-none bg-transparent" />
            <el-button type="danger" text circle @click="removeOption(index)">✖</el-button>
          </div>
        </div>
      </div>

      <div>
        <label class="block text-sm font-bold text-slate-700 mb-1">Giải thích đáp án <span class="text-slate-400 font-normal text-xs">(Không bắt buộc)</span></label>
        <el-input 
          v-model="form.explanation" 
          type="textarea" 
          :rows="3" 
          placeholder="Ví dụ: Theo tài liệu trang 15, quy trình chuẩn gồm 5 bước..." 
        />
        <p class="text-xs text-slate-500 mt-1.5 italic">Học viên sẽ thấy giải thích này sau khi nộp bài thi.</p>
      </div>

    </div>

    <template #footer>
      <div class="flex justify-end gap-3 w-full">
        <el-button class="!rounded-lg !h-10 !px-6 font-bold" @click="closeDrawer">Hủy bỏ</el-button>
        <el-button type="primary" class="!bg-indigo-600 !border-none !rounded-lg !h-10 !px-6 font-bold shadow-md" @click="handleSave" :loading="isSubmitting">
          💾 Lưu vào kho
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue';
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

const form = reactive({
    content: '',
    categoryId: null as number | null, 
    questionType: 'SINGLE_CHOICE', 
    level: 'EASY',
    explanation: '', // 🌟 P2: Bổ sung vào state
    options: [
        { content: '', isCorrect: true },
        { content: '', isCorrect: false }
    ]
});

watch(() => props.visible, (newVal) => {
  if (newVal) {
    if (props.editingId && props.initialData) {
      const row = props.initialData;
      form.content = row.content;
      form.level = row.level || 'EASY';
      form.categoryId = row.categoryId || row.category_id || null;
      form.questionType = row.questionType || row.question_type || 'SINGLE_CHOICE';
      form.explanation = row.explanation || ''; // 🌟 P2: Lấy dữ liệu cũ

      if (row.options && row.options.length > 0) {
        form.options = row.options.map((opt: any) => ({
          content: opt.content,
          isCorrect: opt.isCorrect !== undefined ? opt.isCorrect : opt.is_correct
        }));
        
        if (form.questionType === 'SINGLE_CHOICE') {
          const idx = form.options.findIndex((o: any) => o.isCorrect);
          correctIndex.value = idx !== -1 ? idx : 0;
          markCorrectOption(correctIndex.value);
        }
      }
    } else {
      form.content = '';
      form.categoryId = null;
      form.level = 'EASY';
      form.questionType = 'SINGLE_CHOICE';
      form.explanation = ''; // 🌟 P2: Reset
      form.options = [ { content: '', isCorrect: true }, { content: '', isCorrect: false } ];
      correctIndex.value = 0;
    }
  }
});

const closeDrawer = () => { emit('update:visible', false); };

const handleTypeChange = (val: string) => {
  if (val === 'SINGLE_CHOICE') {
    const firstCorrect = form.options.findIndex(o => o.isCorrect);
    correctIndex.value = firstCorrect !== -1 ? firstCorrect : 0;
    markCorrectOption(correctIndex.value);
  }
};

const addOption = () => { form.options.push({ content: '', isCorrect: false }); };
const removeOption = (index: number) => {
  if (form.options.length <= 2) { ElMessage.warning('Phải có ít nhất 2 đáp án!'); return; }
  form.options.splice(index, 1);
  if (form.questionType === 'SINGLE_CHOICE' && correctIndex.value === index) {
      correctIndex.value = 0;
      markCorrectOption(0);
  } else if (form.questionType === 'SINGLE_CHOICE' && correctIndex.value > index) {
      correctIndex.value -= 1;
  }
};

const markCorrectOption = (selectedIndex: number) => {
  if (form.questionType === 'SINGLE_CHOICE') {
    form.options.forEach((opt, idx) => { opt.isCorrect = (idx === selectedIndex); });
  }
};

const handleSave = async () => {
  if (!form.content.trim() || form.categoryId === null || form.options.some(o => !o.content.trim())) {
    ElMessage.warning('Vui lòng nhập đầy đủ Chủ đề, Câu hỏi và các Đáp án!');
    return;
  }

  if (form.questionType === 'MULTIPLE_CHOICE') {
      const correctCount = form.options.filter(o => o.isCorrect).length;
      if (correctCount === 0) {
          ElMessage.warning('Bạn chưa chọn đáp án đúng nào cả!');
          return;
      }
  }

  isSubmitting.value = true;
  try {
    if (props.editingId) {
      await QuestionBankService.updateQuestion(props.editingId, form as any);
      ElMessage.success('Cập nhật câu hỏi thành công!');
    } else {
      await QuestionBankService.createQuestion(form as any);
      ElMessage.success('Đã thêm câu hỏi thành công!');
    }
    closeDrawer();
    emit('refresh');
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu câu hỏi!');
  } finally { isSubmitting.value = false; }
};
</script>

<style scoped>
:deep(.el-input__wrapper) { box-shadow: none !important; border-bottom: 1px solid #e2e8f0; border-radius: 0; padding-left: 0; background: transparent; }
:deep(.el-input__wrapper.is-focus) { border-bottom-color: #4f46e5; }

/* 🌟 Mô phỏng Rich Text Editor bằng CSS */
.rich-text-simulate :deep(.el-textarea__inner) {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 12px;
  font-size: 15px;
  line-height: 1.6;
  background-color: #f8fafc;
  transition: all 0.3s;
}
.rich-text-simulate :deep(.el-textarea__inner:focus) {
  background-color: #fff;
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}
</style>

<style>
.strict-drawer .el-drawer__body {
  overflow-y: auto !important; 
  padding: 24px !important;
}
.strict-drawer .el-drawer__footer {
  margin: 0 !important;
  padding: 16px 24px !important;
  border-top: 1px solid #e2e8f0;
  background-color: #fff;
}
</style>