// src/modules/lms_admin/components/CourseFormModal.vue
<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="isEditMode ? '⚙️ Chỉnh sửa Khóa học' : '✨ Khởi tạo Khóa học mới'"
    width="550px"
    class="!rounded-3xl !p-0 overflow-hidden custom-dialog"
    :before-close="handleClose"
  >
    <el-form
      :model="form"
      :rules="rules"
      ref="formRef"
      label-position="top"
      class="p-8"
    >
      <el-form-item label="Tên khóa học" prop="title" required>
        <el-input
          v-model="form.title"
          placeholder="Ví dụ: Kỹ năng chốt sale Pro"
          size="large"
          class="!rounded-xl"
        />
      </el-form-item>

      <el-form-item label="Ảnh bìa khóa học" prop="thumbnail_url">
        <el-upload
          class="w-full"
          :show-file-list="false"
          :http-request="customUpload"
          accept="image/*"
        >
          <div
            class="w-full h-44 border-2 border-dashed rounded-2xl flex flex-col items-center justify-center overflow-hidden transition-colors cursor-pointer relative group"
            :class="
              isUploading
                ? 'bg-slate-100 border-slate-300'
                : 'bg-slate-50 border-indigo-300 hover:border-indigo-500 hover:bg-indigo-50'
            "
          >
            <img
              v-if="form.thumbnail_url"
              :src="form.thumbnail_url"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            />
            
            <div v-if="form.thumbnail_url" class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
               <span class="text-white font-bold text-sm bg-black/50 px-3 py-1.5 rounded-lg backdrop-blur-sm">🔄 Đổi ảnh khác</span>
            </div>

            <div
              v-else
              class="flex flex-col items-center justify-center text-indigo-500"
            >
              <span v-if="isUploading" class="text-4xl animate-spin mb-2">⏳</span>
              <span v-else class="text-4xl mb-2 group-hover:-translate-y-1 transition-transform">☁️</span>
              <span class="font-bold text-sm">{{
                isUploading
                  ? "Đang tải lên Cloudinary..."
                  : "Nhấn để tải ảnh lên (Max 5MB)"
              }}</span>
            </div>
          </div>
        </el-upload>
      </el-form-item>

      <el-form-item label="Mô tả ngắn">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="Khóa học này sẽ giúp gì cho CTV?"
          class="!rounded-xl custom-textarea"
        />
      </el-form-item>

      <el-form-item label="Thuộc tính khóa học">
        <div class="p-5 border-2 border-slate-100 rounded-xl bg-slate-50 w-full hover:border-indigo-200 transition-colors cursor-pointer" @click="form.is_mandatory = !form.is_mandatory">
          <el-checkbox
            v-model="form.is_mandatory"
            label="Đánh dấu là khóa học BẮT BUỘC"
            class="w-full text-lg !font-bold text-slate-700 pointer-events-none"
            size="large"
          />
          <p class="text-xs text-slate-400 mt-2 ml-7 leading-relaxed">
            Khóa bắt buộc sẽ hiện lên đầu tiên và CTV phải hoàn thành để được tính KPI.
          </p>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="flex justify-end gap-3 px-8 pb-8 pt-2">
        <el-button @click="handleClose" class="!rounded-xl h-12 px-6">Hủy</el-button>
        <el-button
          type="primary"
          @click="handleSave"
          :loading="submitting || isUploading"
          class="!rounded-xl !h-12 !font-bold !bg-indigo-600 !border-none hover-lift px-8 shadow-lg shadow-indigo-500/30"
        >
          {{ isEditMode ? "Lưu thay đổi" : "Tạo Khóa Học" }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage } from "element-plus";
import request from "@/shared/services/request"; 

const props = defineProps<{
  visible: boolean;
  isEditMode: boolean;
  form: any;
  submitting: boolean;
}>();
const emit = defineEmits(["update:visible", "save", "close"]);

const formRef = ref<FormInstance>();
const isUploading = ref(false);

const rules: FormRules = {
  title: [
    {
      required: true,
      message: "Tên khóa học không được để trống",
      trigger: "blur",
    },
  ],
};

// =====================================
// 🔥 LOGIC GỌI API UPLOAD MỚI (CLOUDINARY)
// =====================================
const customUpload = async (options: any) => {
  isUploading.value = true;
  
  const formData = new FormData();
  formData.append("file", options.file);
  formData.append("folder", "lms_course_thumbnails");

  try {
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    // 🌟 ĐÃ SỬA: Lấy link từ res.message theo đúng log của Backend
    const uploadedUrl = res.message || res.result || res.data?.message;
    
    if (uploadedUrl && typeof uploadedUrl === 'string' && uploadedUrl.startsWith('http')) {
        props.form.thumbnail_url = uploadedUrl;
        ElMessage.success("Tải ảnh bìa lên Cloudinary thành công!");
    } else {
        ElMessage.error("Đã up ảnh nhưng không trích xuất được link!");
    }
  } catch (error: any) {
    const errorMsg = error.response?.data?.message || "Lỗi khi tải ảnh lên, vui lòng thử lại!";
    ElMessage.error(errorMsg);
  } finally {
    isUploading.value = false;
  }
};

const handleClose = () => {
  emit("update:visible", false);
  emit("close");
};

const handleSave = async () => {
  if (isUploading.value) {
    ElMessage.warning("Vui lòng chờ ảnh tải lên xong!");
    return;
  }
  await formRef.value?.validate((valid) => {
    if (valid) emit("save");
  });
};
</script>

<style scoped>
:deep(.custom-dialog .el-dialog__header) {
  margin-bottom: 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-dialog .el-dialog__title) {
  font-weight: 900;
  color: #1e293b;
}
:deep(.custom-textarea .el-textarea__inner) {
  border-radius: 12px;
}
</style>