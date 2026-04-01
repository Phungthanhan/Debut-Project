// src/modules/lms_admin/components/CourseFormModal.vue
<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="isEditMode ? '⚙️ Chỉnh sửa Khóa học' : '✨ Khởi tạo Khóa học mới'"
    width="550px"
<<<<<<< HEAD
    class="!rounded-3xl overflow-hidden custom-course-modal"
=======
    class="!rounded-3xl !p-0 overflow-hidden custom-dialog"
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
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
<<<<<<< HEAD
            class="w-full h-40 flex flex-col items-center justify-center transition-colors"
            :class="isUploading ? 'opacity-50' : 'hover:bg-indigo-50'"
=======
            class="w-full h-44 border-2 border-dashed rounded-2xl flex flex-col items-center justify-center overflow-hidden transition-colors cursor-pointer relative group"
            :class="
              isUploading
                ? 'bg-slate-100 border-slate-300'
                : 'bg-slate-50 border-indigo-300 hover:border-indigo-500 hover:bg-indigo-50'
            "
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
          >
            <img
              v-if="form.thumbnail_url && !isUploading"
              :src="form.thumbnail_url"
<<<<<<< HEAD
              class="w-full h-full object-contain p-2"
=======
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
            />
            
            <div v-if="form.thumbnail_url" class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
               <span class="text-white font-bold text-sm bg-black/50 px-3 py-1.5 rounded-lg backdrop-blur-sm">🔄 Đổi ảnh khác</span>
            </div>

<<<<<<< HEAD
            <div v-else class="flex flex-col items-center justify-center text-indigo-500">
              <span v-if="isUploading" class="text-4xl animate-spin mb-2">⏳</span>
              <span v-else class="text-4xl mb-2">☁️</span>
              <div class="el-upload__text font-bold text-sm">
                {{ isUploading ? "Đang xử lý ảnh..." : "Kéo thả hoặc Nhấn để tải ảnh lên" }}
                <div class="text-xs text-slate-400 font-normal mt-1">(Tối đa 5MB)</div>
              </div>
=======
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
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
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
<<<<<<< HEAD
=======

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
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
    </el-form>
    
    <template #footer>
      <div class="flex justify-end gap-3 px-8 pb-8 pt-2">
<<<<<<< HEAD
        
        <el-button 
          @click="handleClose" 
          class="!rounded-xl !h-12 !font-bold w-36"
        >
          Hủy
        </el-button>
        
=======
        <el-button @click="handleClose" class="!rounded-xl h-12 px-6">Hủy</el-button>
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
        <el-button
          type="primary"
          @click="handleSave"
          :loading="submitting || isUploading"
<<<<<<< HEAD
          class="!rounded-xl !h-12 !font-bold !bg-indigo-600 !border-none hover-lift w-36"
=======
          class="!rounded-xl !h-12 !font-bold !bg-indigo-600 !border-none hover-lift px-8 shadow-lg shadow-indigo-500/30"
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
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

<<<<<<< HEAD
// 🛠️ ĐÃ SỬA: Hàm Upload hứng trọn link Cloudinary
=======
// =====================================
// 🔥 LOGIC GỌI API UPLOAD MỚI (CLOUDINARY)
// =====================================
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
const customUpload = async (options: any) => {
  isUploading.value = true;
  
  const formData = new FormData();
  formData.append("file", options.file);
<<<<<<< HEAD
  formData.append("folder", "lms_course_thumbnails"); // Thêm folder cho gọn
=======
  formData.append("folder", "lms_course_thumbnails");
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a

  try {
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

<<<<<<< HEAD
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
=======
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
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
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
<<<<<<< HEAD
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
=======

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
>>>>>>> d2f29dd6d772ae03a81f9e28c29f806ccda6c60a
}
</style>