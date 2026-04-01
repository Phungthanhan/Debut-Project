<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="isEditMode ? '⚙️ Chỉnh sửa Khóa học' : '✨ Khởi tạo Khóa học mới'"
    width="550px"
    class="!rounded-3xl !p-0 overflow-hidden"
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

      <el-form-item label="Ảnh bìa khóa học" prop="thumbnail_url">
        <el-upload
          class="w-full"
          :show-file-list="false"
          :http-request="customUpload"
          accept="image/*"
        >
          <div
            class="w-full h-40 border-2 border-dashed rounded-xl flex flex-col items-center justify-center overflow-hidden transition-colors cursor-pointer"
            :class="
              isUploading
                ? 'bg-slate-100 border-slate-300'
                : 'bg-slate-50 border-indigo-300 hover:border-indigo-500 hover:bg-indigo-50'
            "
          >
            <img
              v-if="form.thumbnail_url"
              :src="form.thumbnail_url"
              class="w-full h-full object-cover"
            />

            <div
              v-else
              class="flex flex-col items-center justify-center text-indigo-500"
            >
              <span v-if="isUploading" class="text-3xl animate-spin">⏳</span>
              <span v-else class="text-3xl mb-2">☁️</span>
              <span class="font-bold text-sm">{{
                isUploading
                  ? "Đang tải ảnh lên..."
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
          class="!rounded-xl"
        />
      </el-form-item>

      <el-form-item label="Thuộc tính khóa học">
        <div
          class="p-5 border-2 border-slate-100 rounded-xl bg-slate-50 w-full"
        >
          <el-checkbox
            v-model="form.is_mandatory"
            label="Đánh dấu là khóa học BẮT BUỘC"
            class="w-full text-lg !font-bold text-slate-700"
            size="large"
          />
          <p class="text-xs text-slate-400 mt-2 ml-7">
            Khóa bắt buộc sẽ hiện lên đầu tiên và CTV phải hoàn thành để được
            tính KPI.
          </p>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="flex justify-end gap-3 px-8 pb-8 pt-2">
        <el-button @click="handleClose" class="!rounded-xl">Hủy</el-button>
        <el-button
          type="primary"
          @click="handleSave"
          :loading="submitting || isUploading"
          class="!rounded-xl !h-12 !font-bold !bg-indigo-600 !border-none hover-lift px-6"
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
import request from "@/shared/services/request"; // Đường dẫn gọi API của project bạn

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

// --- LOGIC GỌI API UPLOAD ---
const customUpload = async (options: any) => {
  isUploading.value = true;
  const formData = new FormData();
  formData.append("file", options.file);

  try {
    // Gọi thẳng vào FileController đã có sẵn của bạn
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    // Gán link ảnh trả về từ Backend vào form
    props.form.thumbnail_url = res.url || res.data?.url;
    ElMessage.success("Tải ảnh bìa thành công!");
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
