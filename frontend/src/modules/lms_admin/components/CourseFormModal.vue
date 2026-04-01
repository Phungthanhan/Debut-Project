<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="isEditMode ? '⚙️ Chỉnh sửa Khóa học' : '✨ Khởi tạo Khóa học mới'"
    width="550px"
    class="!rounded-3xl overflow-hidden custom-course-modal"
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
        />
      </el-form-item>

      <el-form-item label="Danh mục khóa học" prop="category_id">
        <el-select 
          v-model="form.category_id" 
          placeholder="Chọn danh mục phân loại..." 
          size="large" 
          class="w-full !rounded-xl"
          clearable
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="Ảnh bìa khóa học" prop="thumbnail_url">
        <el-upload
          class="w-full text-center"
          drag
          :show-file-list="false"
          :http-request="customUpload"
          accept="image/*"
        >
          <div
            class="w-full h-40 flex flex-col items-center justify-center transition-colors"
            :class="isUploading ? 'opacity-50' : 'hover:bg-indigo-50'"
          >
            <img
              v-if="form.thumbnail_url && !isUploading"
              :src="form.thumbnail_url"
              class="w-full h-full object-contain p-2"
            />

            <div v-else class="flex flex-col items-center justify-center text-indigo-500">
              <span v-if="isUploading" class="text-4xl animate-spin mb-2">⏳</span>
              <span v-else class="text-4xl mb-2">☁️</span>
              <div class="el-upload__text font-bold text-sm">
                {{ isUploading ? "Đang xử lý ảnh..." : "Kéo thả hoặc Nhấn để tải ảnh lên" }}
                <div class="text-xs text-slate-400 font-normal mt-1">(Tối đa 5MB)</div>
              </div>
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
          class="!rounded-xl"
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <div class="flex justify-end gap-3 px-8 pb-8 pt-2">
        
        <el-button 
          @click="handleClose" 
          class="!rounded-xl !h-12 !font-bold w-36"
        >
          Hủy
        </el-button>
        
        <el-button
          type="primary"
          @click="handleSave"
          :loading="submitting || isUploading"
          class="!rounded-xl !h-12 !font-bold !bg-indigo-600 !border-none hover-lift w-36"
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
  categories: any[];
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

// 🛠️ ĐÃ SỬA: Hàm Upload hứng trọn link Cloudinary
const customUpload = async (options: any) => {
  isUploading.value = true;
  const formData = new FormData();
  formData.append("file", options.file);
  formData.append("folder", "lms_course_thumbnails"); // Thêm folder cho gọn

  try {
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    // Bắt link Cloudinary an toàn
    let cloudUrl = "";
    if (typeof res === 'string') cloudUrl = res;
    else if (res?.result) cloudUrl = res.result;
    else if (res?.data?.result) cloudUrl = res.data.result;
    else if (res?.url) cloudUrl = res.url;
    else if (res?.data?.url) cloudUrl = res.data.url;
    else if (typeof res?.data === 'string') cloudUrl = res.data;
    else if (res?.message && res.message.startsWith("http")) cloudUrl = res.message;
    else if (res?.data?.message && res.data.message.startsWith("http")) cloudUrl = res.data.message;

    if (cloudUrl) {
        props.form.thumbnail_url = cloudUrl;
        ElMessage.success("Tải ảnh bìa thành công!");
    } else {
        throw new Error("Không lấy được link ảnh");
    }
  } catch (error) {
    ElMessage.error("Lỗi khi tải ảnh lên, vui lòng thử lại!");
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
/* 🛠️ CSS Căn lề cho Modal Khóa Học */
:deep(.custom-course-modal .el-dialog__header) {
  padding: 32px 32px 0 32px !important; /* Tạo khoảng cách rộng rãi 2 bên và phía trên */
  margin-right: 0 !important;
}

:deep(.custom-course-modal .el-dialog__title) {
  font-size: 1.25rem !important; /* Chữ to hơn */
  font-weight: 800 !important; /* Chữ in đậm hẳn lên */
  color: #1e293b !important; /* Màu chữ đen xám sang trọng */
}

:deep(.custom-course-modal .el-dialog__body) {
  padding: 0 !important; /* Xóa khoảng trắng thừa giữa Header và Form */
}

:deep(.custom-course-modal .el-dialog__headerbtn) {
  top: 28px !important; /* Chỉnh lại vị trí nút X cho cân với tiêu đề */
  right: 28px !important;
  font-size: 20px !important;
}
</style>