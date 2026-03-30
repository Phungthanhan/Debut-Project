<template>
  <el-drawer
    v-model="isVisible"
    title="Tải lên Tài nguyên mới"
    size="500px"
    destroy-on-close
    class="mkt-drawer"
  >
    <el-form 
      ref="formRef" 
      :model="form" 
      :rules="rules" 
      label-position="top" 
      class="flex flex-col h-full"
    >
      <div class="flex-1 overflow-y-auto pr-2 scrollbar-thin">
        <el-form-item label="Phân loại tài nguyên" prop="type">
          <el-select v-model="form.type" placeholder="Chọn loại tài liệu..." class="w-full" size="large">
            <el-option label="🖼️ Hình ảnh (Banner)" value="BANNER" />
            <el-option label="🎬 Video ngắn" value="VIDEO" />
            <el-option label="✍️ Bài viết mẫu (Chỉ Text)" value="SAMPLE_POST" />
            <el-option label="📚 Tài liệu PDF/Doc" value="DOCUMENT" />
          </el-select>
        </el-form-item>

        <el-form-item 
          v-if="form.type !== 'SAMPLE_POST'" 
          label="Tập tin (Media/Document)" 
          prop="file"
        >
          <el-upload
            class="w-full upload-demo"
            drag
            action="#"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :on-exceed="handleExceed"
          >
            <el-icon class="el-icon--upload text-indigo-500"><upload-filled /></el-icon>
            <div class="el-upload__text">
              Kéo thả file vào đây hoặc <em>Bấm để chọn</em>
            </div>
            <template #tip>
              <div class="el-upload__tip text-gray-500">
                Chỉ cho phép 1 file duy nhất (Tối đa 10MB)
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="Tiêu đề (Tên tài nguyên)" prop="title">
          <el-input 
            v-model="form.title" 
            placeholder="VD: Bộ Banner Tuyển Sinh Tháng 10..." 
            size="large"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="Mô tả ngắn gọn (Tùy chọn)">
          <el-input 
            v-model="form.description" 
            placeholder="Ghi chú thêm về chiến dịch..." 
          />
        </el-form-item>

        <el-form-item label="Nội dung Copy mẫu (Caption bài đăng)">
          <div class="w-full bg-gray-50 p-3 rounded-lg border border-gray-200 mb-2 text-xs text-gray-500">
            💡 Mẹo: Có thể nhập Emoji trực tiếp. Affiliate sẽ copy đoạn này để đăng lên Facebook/Tiktok.
          </div>
          <el-input 
            v-model="form.contentText" 
            type="textarea" 
            :rows="6" 
            placeholder="Nhập nội dung chốt sale vào đây..." 
          />
        </el-form-item>
      </div>

      <div class="pt-4 mt-4 border-t border-gray-100 flex justify-end gap-3">
        <el-button @click="isVisible = false">Hủy bỏ</el-button>
        <el-button type="primary" :loading="isSubmitting" @click="submitForm">
          Lưu Tài Nguyên
        </el-button>
      </div>
    </el-form>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue';
import { UploadFilled } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules, UploadFile, UploadFiles } from 'element-plus';
import { MaterialType } from '../../types/mkt_material.type';
import { MktMaterialService } from '../../services/mkt_material.service';

const props = defineProps<{
  modelValue: boolean;
}>();

const emit = defineEmits(['update:modelValue', 'success']);

const isVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

const formRef = ref<FormInstance>();
const isSubmitting = ref(false);
const selectedFile = ref<File | null>(null);

const form = reactive({
  title: '',
  description: '',
  contentText: '',
  type: MaterialType.BANNER
});

// Validation rules
const rules = reactive<FormRules>({
  type: [{ required: true, message: 'Vui lòng chọn loại tài liệu', trigger: 'change' }],
  title: [
    { required: true, message: 'Tiêu đề không được để trống', trigger: 'blur' },
    { min: 5, message: 'Tiêu đề phải dài ít nhất 5 ký tự', trigger: 'blur' }
  ]
});

// Xử lý File Upload (Lấy file thô)
const handleFileChange = (uploadFile: UploadFile) => {
  if (uploadFile.raw) {
    selectedFile.value = uploadFile.raw;
  }
};

const handleFileRemove = () => {
  selectedFile.value = null;
};

const handleExceed = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning('Chỉ được chọn 1 file duy nhất. Vui lòng xóa file cũ trước khi chọn file mới.');
};

// Gọi API Submit
const submitForm = async () => {
  if (!formRef.value) return;
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (form.type !== MaterialType.SAMPLE_POST && !selectedFile.value) {
        ElMessage.error('Vui lòng chọn 1 file để tải lên!');
        return;
      }

      isSubmitting.value = true;
      try {
        const res = await MktMaterialService.createMaterial(form, selectedFile.value);
        if (res.code === 1000) {
          ElMessage.success('Tải lên tài nguyên thành công!');
          emit('success'); // Báo cho cha reload data
          isVisible.value = false;
          if (formRef.value) {
            formRef.value.resetFields();
          }
          selectedFile.value = null;
        }
      } catch (error) {
        ElMessage.error('Có lỗi xảy ra khi lưu tài nguyên!');
        console.error(error);
      } finally {
        isSubmitting.value = false;
      }
    }
  });
};
</script>

<style scoped>
.scrollbar-thin::-webkit-scrollbar {
  width: 6px;
}
.scrollbar-thin::-webkit-scrollbar-track {
  background: transparent;
}
.scrollbar-thin::-webkit-scrollbar-thumb {
  background-color: #e5e7eb;
  border-radius: 20px;
}
/* Style nh dng cho el-upload drag */
:deep(.el-upload-dragger) {
  padding: 20px;
  border-radius: 12px;
  background-color: #f9fafb;
}
:deep(.el-upload-dragger:hover) {
  background-color: #eff6ff;
  border-color: #6366f1;
}
</style>