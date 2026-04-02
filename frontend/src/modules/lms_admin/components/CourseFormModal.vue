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
          class="!rounded-xl"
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
            class="w-full h-44 border-2 border-dashed rounded-2xl flex flex-col items-center justify-center overflow-hidden transition-colors cursor-pointer relative group"
            :class="
              isUploading
                ? 'bg-slate-100 border-slate-300'
                : 'bg-slate-50 border-indigo-300 hover:border-indigo-500 hover:bg-indigo-50'
            "
          >
            <img
              v-if="form.thumbnail_url && !isUploading"
              :src="form.thumbnail_url"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            />

            <div
              v-if="form.thumbnail_url"
              class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center"
            >
              <span
                class="text-white font-bold text-sm bg-black/50 px-3 py-1.5 rounded-lg backdrop-blur-sm"
                >🔄 Đổi ảnh khác</span
              >
            </div>

            <div
              v-else
              class="flex flex-col items-center justify-center text-indigo-500"
            >
              <span v-if="isUploading" class="text-4xl animate-spin mb-2"
                >⏳</span
              >
              <span
                v-else
                class="text-4xl mb-2 group-hover:-translate-y-1 transition-transform"
                >☁️</span
              >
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

      <el-form-item label="Cài đặt khóa học">
        <div class="p-6 border-2 border-slate-100 rounded-2xl bg-slate-50 w-full space-y-6">

          <div class="h-px bg-slate-200 w-full"></div>

          <div>
            <div class="flex justify-between items-center mb-1">
              <label class="text-sm font-bold text-slate-700">Điều kiện hoàn thành Video</label>
              <span class="text-indigo-600 font-black text-lg">{{ form.completion_condition }}%</span>
            </div>
            <p class="text-xs text-slate-500 mb-3 leading-relaxed">
              Tỷ lệ thời lượng video mà CTV bắt buộc phải xem để được hệ thống tính là qua bài.
            </p>
            
            <div class="px-2">
              <el-slider 
                v-model="form.completion_condition" 
                :min="10" 
                :max="100" 
                :step="5" 
                show-stops
              />
            </div>
          </div>

        </div>
      </el-form-item>
      
    </el-form>

    <template #footer>
      <div class="flex justify-end gap-3 px-8 pb-8 pt-2">
        <el-button @click="handleClose" class="!rounded-xl h-12 px-6"
          >Hủy</el-button
        >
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

const customUpload = async (options: any) => {
  isUploading.value = true;
  const formData = new FormData();
  formData.append("file", options.file);
  formData.append("folder", "lms_course_thumbnails");

  try {
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    let cloudUrl = "";
    if (typeof res === "string") cloudUrl = res;
    else if (res?.result) cloudUrl = res.result;
    else if (res?.data?.result) cloudUrl = res.data.result;
    else if (res?.url) cloudUrl = res.url;
    else if (res?.data?.url) cloudUrl = res.data.url;
    else if (typeof res?.data === "string") cloudUrl = res.data;
    else if (res?.message && res.message.startsWith("http"))
      cloudUrl = res.message;
    else if (res?.data?.message && res.data.message.startsWith("http"))
      cloudUrl = res.data.message;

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
:deep(.custom-course-modal .el-dialog__header) {
  padding: 32px 32px 0 32px !important;
  margin-right: 0 !important;
}

:deep(.custom-course-modal .el-dialog__title) {
  font-size: 1.25rem !important;
  font-weight: 800 !important;
  color: #1e293b !important;
}

:deep(.custom-course-modal .el-dialog__body) {
  padding: 0 !important;
}

:deep(.custom-course-modal .el-dialog__headerbtn) {
  top: 28px !important;
  right: 28px !important;
  font-size: 20px !important;
}

/* Tùy chỉnh màu thanh trượt Element Plus cho hợp tone Indigo */
:deep(.el-slider__bar) {
  background-color: #4f46e5 !important;
}
:deep(.el-slider__button) {
  border-color: #4f46e5 !important;
}
</style>