<script setup lang="ts">
import { ref, reactive, watch, computed } from "vue";
import { ElDialog, ElMessage } from "element-plus";
import { HelpCircle, Trash2, Plus } from "lucide-vue-next"; 
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseSelect from "@/shared/components/base/BaseSelect.vue";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue"; 
import type { FeedbackQuestion } from "../../../services/feedback.service";

interface ExtendedQuestion extends FeedbackQuestion {
  choiceOptions: string[];
  options?: string;
}

const props = defineProps<{
  modelValue: boolean;
  editData: FeedbackQuestion | null;
  nextOrderIndex: number;
  existingQuestions?: FeedbackQuestion[];
}>();

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void;
  (e: 'submit', payload: ExtendedQuestion): void;
}>();

const isEdit = computed(() => !!props.editData);

const qErrors = reactive({
  content: "",
  options: [] as string[]
});

const validateContent = () => {
  qErrors.content = "";
  const val = qForm.content.trim();
  const hasLetterOrNumber = /[a-zA-Z0-9À-ỹ\u0100-\u017F\u1EA0-\u1EF9]/.test(val);

  if (!val) {
    qErrors.content = "Nội dung câu hỏi không được để trống";
  } else if (val.length < 5 || val.length > 255) {
    qErrors.content = "Nội dung phải từ 5 đến 255 ký tự";
  } else if (/[<>]/.test(val)) {
    qErrors.content = "Không được chứa ký tự < hoặc >";
  } else if (!hasLetterOrNumber) {
    qErrors.content = "Nội dung câu hỏi không được chỉ chứa mỗi ký tự đặc biệt";
  } else if (props.existingQuestions) {
    const isDuplicate = props.existingQuestions.some(
      (q) => q.content.trim().toLowerCase() === val.toLowerCase() && q.id !== qForm.id
    );
    if (isDuplicate) {
      qErrors.content = "Nội dung câu hỏi này đã tồn tại trong biểu mẫu!";
    }
  }
};

const qForm = reactive<ExtendedQuestion>({
  id: undefined,
  content: "",
  questionType: "rating",
  orderIndex: 1,
  options: "",
  choiceOptions: ["", ""],
  isRequired: true,
  isActive: true
});

watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.editData) {
      // EDIT MODE
      Object.assign(qForm, props.editData);
      
      // 🔥 XỬ LÝ LỖI F12: Đảm bảo isRequired luôn là Boolean (nếu DB trả null thì thành false)
      qForm.isRequired = props.editData.isRequired ?? false;
      
      qForm.choiceOptions = ["", ""];
      const editDataWithOptions = props.editData as ExtendedQuestion;
      
      if (['multiple_choice', 'checkbox'].includes(editDataWithOptions.questionType) && editDataWithOptions.options) {
        try {
          const parsed = JSON.parse(editDataWithOptions.options);
          if (Array.isArray(parsed)) qForm.choiceOptions = parsed;
        } catch { }
      }
    } else {
      // CREATE MODE
      Object.assign(qForm, {
        id: undefined, content: "", 
        questionType: "rating", 
        orderIndex: props.nextOrderIndex, options: "", choiceOptions: ["", ""],
        isRequired: true, isActive: true // Mặc định là true khi tạo mới
      });
    }
  }
});
watch(() => qForm.content, () => { if (qErrors.content) validateContent(); });
const addOption = () => {
    if (qForm.choiceOptions.length >= 4) {
        return ElMessage.warning("Một câu hỏi trắc nghiệm chỉ được có tối đa 4 lựa chọn!");
    }
    qForm.choiceOptions.push("");
}
const removeOption = (index: number) => qForm.choiceOptions.splice(index, 1);
const getOptionLabel = (index: number) => String.fromCharCode(65 + index);

const handleSubmit = () => {
 validateContent();
  if (qErrors.content) return;

  let finalOptions = null;
  if (['multiple_choice', 'checkbox'].includes(qForm.questionType)) {
    const validOptions = qForm.choiceOptions.map(opt => opt.trim()).filter(opt => opt !== "");
    
    const uniqueOptions = new Set(validOptions);
    if (uniqueOptions.size !== validOptions.length) {
        return ElMessage.error("Các lựa chọn đáp án không được trùng lặp nội dung!");
    }
    if (validOptions.length < 2) return ElMessage.warning("Nhập ít nhất 2 lựa chọn khác nhau");
    
    finalOptions = JSON.stringify(validOptions);
  }

  const payload: any = {
    content: qForm.content,
    questionType: qForm.questionType,
    orderIndex: qForm.orderIndex,
    isRequired: qForm.isRequired,
    isActive: true,
    options: finalOptions
  };

  if (isEdit.value && qForm.id) payload.id = qForm.id;

  emit('submit', payload);
  emit('update:modelValue', false);
};
</script>

<template>
  <ElDialog 
    :model-value="modelValue" 
    @update:model-value="val => emit('update:modelValue', val)"
    :title="isEdit ? 'Cập nhật câu hỏi' : 'Thêm câu hỏi mới'" 
    width="600px"
    class="question-modal"
  >
    <div class="py-4 space-y-5">
      <BaseInput 
        v-model="qForm.content" 
        label="Nội dung câu hỏi" 
        placeholder="VD: Giảng viên truyền đạt có dễ hiểu không?"
        :error="qErrors.content"
        @blur="validateContent"
      />

      <div class="grid grid-cols-2 gap-5">
          <BaseSelect v-model="qForm.questionType" label="Loại câu hỏi">
            <option value="rating">Đánh giá (1-5 sao)</option>
            <option value="text">Văn bản (Text)</option>
            <option value="multiple_choice">Trắc nghiệm (1 đáp án)</option>
            <option value="checkbox">Hộp kiểm (Nhiều đáp án)</option>
          </BaseSelect>
          
          <BaseInput v-model="qForm.orderIndex" type="number" label="Thứ tự hiển thị" />
      </div>

      <div v-if="['multiple_choice', 'checkbox'].includes(qForm.questionType)" class="bg-gray-50 p-4 rounded-md border border-gray-200 space-y-3">
        <div class="flex justify-between items-center">
          <label class="text-sm font-bold text-gray-700">Danh sách lựa chọn</label>
          <button @click="addOption" class="text-xs text-blue-600 font-bold hover:underline flex items-center"><Plus class="w-3 h-3 mr-1"/> Thêm dòng</button>
        </div>

        <div class="space-y-2 max-h-[200px] overflow-y-auto pr-1">
          <div v-for="(opt, index) in qForm.choiceOptions" :key="index" class="flex items-center gap-3">
            <div class="w-8 h-8 flex items-center justify-center bg-white border rounded text-xs font-bold text-gray-500">
              {{ getOptionLabel(index) }}
            </div>
            <div class="flex-1">
              <BaseInput v-model="qForm.choiceOptions[index]" placeholder="Nhập nội dung lựa chọn..." />
            </div>
            <button @click="removeOption(index)" class="w-8 h-8 flex items-center justify-center text-gray-400 hover:text-red-600 hover:bg-red-50 rounded transition-colors"><Trash2 class="w-4 h-4"/></button>
          </div>
        </div>
      </div>

      <div class="flex items-center gap-2 pt-2">
         <BaseSwitch v-model="qForm.isRequired" size="sm" />
         <span class="text-sm font-medium text-gray-700 cursor-pointer" @click="qForm.isRequired = !qForm.isRequired">
            Bắt buộc trả lời
         </span>
      </div>
    </div>
    
    <template #footer>
      <div class="flex justify-end gap-3 px-2 pt-2">
        <BaseButton variant="outline" @click="emit('update:modelValue', false)">Hủy</BaseButton>
        <BaseButton v-permission="'FEEDBACK_FORM_UPDATE'" variant="default" @click="handleSubmit" class="!bg-blue-600 !text-white shadow-md">
          {{ isEdit ? 'Lưu thay đổi' : 'Xác nhận tạo' }}
        </BaseButton>
      </div>
    </template>
  </ElDialog>
</template>