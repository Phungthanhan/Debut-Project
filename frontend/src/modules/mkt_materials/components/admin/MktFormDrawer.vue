<template>
  <el-drawer
    v-model="isVisible"
    :title="isEditMode ? 'Chỉnh sửa Tài nguyên' : 'Thêm Tài nguyên mới'"
    size="500px"
    class="custom-drawer"
    :before-close="handleClose"
    destroy-on-close
  >
    <template #header>
      <div class="flex items-center gap-2 text-gray-900 font-black text-lg">
        <FileEdit v-if="isEditMode" class="w-5 h-5 text-indigo-600" />
        <PlusCircle v-else class="w-5 h-5 text-indigo-600" />
        {{ isEditMode ? 'Chỉnh sửa Tài nguyên' : 'Thêm Tài nguyên mới' }}
      </div>
    </template>

    <div class="p-2">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        require-asterisk-position="right"
      >
        <el-form-item label="Tên tài nguyên" prop="title">
          <el-input
            v-model="formData.title"
            placeholder="Nhập tên tài liệu (VD: Banner Sale Tháng 4)..."
            size="large"
            maxlength="255"
            show-word-limit
            class="!rounded-xl"
          />
        </el-form-item>

        <el-form-item label="Mô tả ngắn" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="Giải thích ngắn gọn để Affiliate biết cách dùng..."
            class="!rounded-xl"
          />
        </el-form-item>

        <el-form-item label="Định dạng tài nguyên" prop="type">
          <el-select
            v-model="formData.type"
            placeholder="-- Chọn định dạng --"
            size="large"
            class="w-full !rounded-xl"
            @change="handleTypeChange"
          >
            <el-option label="Hình ảnh (Banner)" value="BANNER">
              <div class="flex items-center gap-2"><Image class="w-4 h-4 text-emerald-500" /> Hình ảnh (Banner)</div>
            </el-option>
            <el-option label="Video Truyền thông" value="VIDEO">
              <div class="flex items-center gap-2"><Video class="w-4 h-4 text-blue-500" /> Video Truyền thông</div>
            </el-option>
            <el-option label="Tài liệu (PDF, Word)" value="DOCUMENT">
              <div class="flex items-center gap-2"><FileText class="w-4 h-4 text-orange-500" /> Tài liệu (PDF, Word)</div>
            </el-option>
            <el-option label="Bài viết Mẫu (Text)" value="SAMPLE_POST">
              <div class="flex items-center gap-2"><Type class="w-4 h-4 text-purple-500" /> Bài viết Mẫu (Text)</div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item 
          v-if="formData.type !== 'SAMPLE_POST'" 
          label="Tải lên File đính kèm" 
          prop="file"
          :required="!isEditMode" 
        >
          <div class="w-full">
            <el-upload
              class="upload-area"
              drag
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="onFileChange"
              :accept="acceptedFileTypes"
            >
              <div v-if="selectedFile || formData.fileUrl" class="flex flex-col items-center justify-center p-6 text-indigo-600">
                <CheckCircle2 class="w-10 h-10 mb-2 text-emerald-500" />
                <div class="font-bold text-sm text-gray-800 text-center px-4 line-clamp-1">
                  {{ selectedFile ? selectedFile.name : 'Đã có file hiện tại' }}
                </div>
                <div class="text-xs text-gray-500 mt-1">Click hoặc kéo thả để chọn file khác</div>
              </div>
              <div v-else class="flex flex-col items-center justify-center p-6 text-gray-400 hover:text-indigo-500 transition-colors">
                <UploadCloud class="w-10 h-10 mb-2" />
                <div class="font-semibold text-sm">Kéo thả file vào đây hoặc <span class="text-indigo-500">Click để chọn</span></div>
                <div class="text-xs mt-2">{{ fileSizeHint }}</div>
              </div>
            </el-upload>
            <div v-if="fileError" class="text-xs text-red-500 font-medium mt-1">{{ fileError }}</div>
          </div>
        </el-form-item>

        <el-form-item 
          v-if="formData.type === 'SAMPLE_POST'" 
          label="Nội dung bài viết mẫu" 
          prop="contentText"
        >
          <el-input
            v-model="formData.contentText"
            type="textarea"
            :rows="6"
            placeholder="Nhập nội dung bài viết để Affiliate copy..."
            class="!rounded-xl"
          />
        </el-form-item>

      </el-form>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3 border-t border-gray-100 pt-4">
        <el-button @click="handleClose" class="!rounded-xl !h-11 px-6 font-semibold">Hủy bỏ</el-button>
        <el-button 
          type="primary" 
          @click="submitForm" 
          :loading="isSubmitting" 
          class="!rounded-xl !h-11 px-8 !bg-indigo-600 !border-none font-bold hover-lift shadow-md"
        >
          {{ isEditMode ? 'Lưu cập nhật' : 'Tạo mới' }}
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { 
  FileEdit, PlusCircle, Image, Video, FileText, Type, 
  UploadCloud, CheckCircle2 
} from 'lucide-vue-next';
import { useMktMaterialStore } from '../../stores/mkt-material.store';

const props = defineProps<{
  modelValue: boolean;
  editData?: any | null; // Truyền data vào nếu là Edit
}>();

const emit = defineEmits(['update:modelValue', 'submit-success']);

const store = useMktMaterialStore();
const isVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

const isEditMode = computed(() => !!props.editData);
const formRef = ref<FormInstance>();
const isSubmitting = ref(false);

// State Form
const formData = ref({
  title: '',
  description: '',
  type: '',
  contentText: '',
  fileUrl: '' // Dùng để hiển thị trạng thái khi Edit
});

// File Management
const selectedFile = ref<File | null>(null);
const fileError = ref<string>('');

// --- VALIDATE LOGIC ---
const rules = computed<FormRules>(() => ({
  title: [
    { required: true, message: 'Tên tài nguyên không được để trống', trigger: 'blur' },
    { max: 255, message: 'Tên không được vượt quá 255 ký tự', trigger: 'blur' }
  ],
  type: [
    { required: true, message: 'Vui lòng chọn định dạng', trigger: 'change' }
  ],
  contentText: [
    { 
      validator: (rule, value, callback) => {
        if (formData.value.type === 'SAMPLE_POST' && (!value || value.trim() === '')) {
          callback(new Error('Vui lòng nhập nội dung bài viết'));
        } else {
          callback();
        }
      }, 
      trigger: 'blur' 
    }
  ]
}));

// --- ĐIỀU CHỈNH GIAO DIỆN UPLOAD THEO TYPE ---
const acceptedFileTypes = computed(() => {
  if (formData.value.type === 'BANNER') return 'image/*';
  if (formData.value.type === 'VIDEO') return 'video/*';
  if (formData.value.type === 'DOCUMENT') return '.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx';
  return '*';
});

const fileSizeHint = computed(() => {
  if (formData.value.type === 'BANNER') return 'Định dạng JPG, PNG (Tối đa 5MB)';
  if (formData.value.type === 'VIDEO') return 'Định dạng MP4 (Tối đa 50MB)';
  if (formData.value.type === 'DOCUMENT') return 'Định dạng PDF, Word, Excel (Tối đa 15MB)';
  return '';
});

// Reset file khi đổi Type
const handleTypeChange = () => {
  selectedFile.value = null;
  fileError.value = '';
  // Xóa validate cũ
  if (formRef.value) formRef.value.clearValidate();
};

// VALIDATE FILE (Chống sập Server)
const onFileChange = (uploadFile: any) => {
  const file = uploadFile.raw;
  fileError.value = '';

  // 1. Check kích thước
  const isImageOrDoc = formData.value.type === 'BANNER' || formData.value.type === 'DOCUMENT';
  const isVideo = formData.value.type === 'VIDEO';
  
  const sizeLimitMB = isVideo ? 50 : (isImageOrDoc ? 15 : 5);
  if (file.size / 1024 / 1024 > sizeLimitMB) {
    fileError.value = `File quá lớn. Vui lòng chọn file dưới ${sizeLimitMB}MB!`;
    selectedFile.value = null;
    return;
  }

  // Nếu pass hết thì lưu file
  selectedFile.value = file;
};

// --- SUBMIT ---
// Hàm submitForm đã sửa lại chuẩn xác
const submitForm = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    if (formData.value.type !== 'SAMPLE_POST') {
      if (!isEditMode.value && !selectedFile.value) {
        fileError.value = 'Vui lòng chọn 1 file đính kèm!';
        return;
      }
    }

    isSubmitting.value = true;
    try {
      // 1. Tạo Object Data chứa JSON
      const payloadData = {
        title: formData.value.title,
        description: formData.value.description || '',
        type: formData.value.type,
        contentText: formData.value.type === 'SAMPLE_POST' ? formData.value.contentText : null
      };

      // 2. Truyền rời Payload (JSON) và File cho Store
      if (isEditMode.value) {
        await store.updateMaterial(props.editData.id, payloadData, selectedFile.value);
        ElMessage.success('Cập nhật tài nguyên thành công!');
      } else {
        await store.createMaterial(payloadData, selectedFile.value);
        ElMessage.success('Thêm tài nguyên mới thành công!');
      }

      emit('submit-success');
      handleClose();

    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || error.message || 'Có lỗi xảy ra khi lưu tài liệu');
    } finally {
      isSubmitting.value = false;
    }
  });
};
// --- HOOKS & UTILS ---
const resetForm = () => {
  if (formRef.value) formRef.value.resetFields();
  formData.value = { title: '', description: '', type: '', contentText: '', fileUrl: '' };
  selectedFile.value = null;
  fileError.value = '';
};

const handleClose = () => {
  resetForm();
  isVisible.value = false;
};

// Lắng nghe khi mở form để nhét data vào nếu là Edit
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    if (props.editData) {
      formData.value = {
        title: props.editData.title || '',
        description: props.editData.description || '',
        type: props.editData.type || '',
        contentText: props.editData.contentText || '',
        fileUrl: props.editData.fileUrl || ''
      };
    } else {
      resetForm();
    }
  }
});
</script>

<style scoped>
/* Tùy chỉnh Upload vùng Dropzone */
:deep(.upload-area .el-upload-dragger) {
  border-radius: 16px;
  background-color: #f8fafc;
  border: 2px dashed #e2e8f0;
  transition: all 0.3s ease;
  padding: 0;
}
:deep(.upload-area .el-upload-dragger:hover) {
  border-color: #6366f1;
  background-color: #eef2ff;
}
:deep(.custom-drawer .el-drawer__header) {
  margin-bottom: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #f1f5f9;
}
.hover-lift {
  transition: transform 0.2s, box-shadow 0.2s;
}
.hover-lift:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}
</style>