<script setup lang="ts">
import { ref, reactive, watch, computed, onMounted } from "vue";
import { ElDialog, ElMessage, ElUpload, type UploadProps, type UploadUserFile } from 'element-plus';
import { Plus, Box, Edit, CloudUpload, DollarSign,  Info, ClipboardList } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseTextarea from "@/shared/components/base/BaseTextarea.vue";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue";
import { useServicePackageStore, type ServicePackageExtended } from "@/modules/class_service_management/stores/servicePackage.store";
import axios from 'axios';

const store = useServicePackageStore();
const props = defineProps<{ modelValue: boolean; editData: ServicePackageExtended | null; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; (e: 'success'): void; }>();

const loading = ref(false);
const fileList = ref<UploadUserFile[]>([]);
const uploadDialogVisible = ref(false);
const dialogImageUrl = ref('');
const classTypes = ref<any[]>([]);
const feedbackForms = ref<any[]>([]);

const form = reactive<ServicePackageExtended & { feedbackFormId?: number | null }>({
  code: "", name: "", description: "", classTypeId: 1, defaultPrice: 0,
  targetStudentCount: 20, minStudentCount: 5, isPublic: true, isActive: true, images: [],
  feedbackFormId: null
});

const errors = reactive({ 
  code: "", name: "", classTypeId: "", defaultPrice: "", 
  description: "", targetStudentCount: "", minStudentCount: "", 
  feedbackFormId: "", images: "" 
});
const isEdit = computed(() => !!props.editData);

watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.editData) {
      Object.assign(form, props.editData);
      form.feedbackFormId = (props.editData as any).feedbackFormId || null;
      fileList.value = (props.editData.images || []).map((url, index) => ({ name: `Image ${index + 1}`, url: url }));
    } else {
      const defaultTypeId = classTypes.value.length > 0 ? classTypes.value[0].id : 1;
      
      Object.assign(form, { 
        id: undefined, code: "", name: "", description: "", 
        classTypeId: defaultTypeId, 
        defaultPrice: 0, targetStudentCount: 20, minStudentCount: 5, isPublic: true, isActive: true, images: [], feedbackFormId: null 
      });
      fileList.value = [];
    }
    Object.keys(errors).forEach(key => (errors as any)[key] = "");
  }
});

const loadReferenceData = async () => {
  try {
    const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
    const headers = { Authorization: `Bearer ${token}` };
    
    const resClass = await axios.get('http://localhost:8080/api/v1/admin/class-types', { headers });
    classTypes.value = resClass.data?.result || resClass.data || [];

    const resForms = await axios.get('http://localhost:8080/api/v1/admin/feedback-forms', { headers, params: { size: 100 } });
    feedbackForms.value = resForms.data?.result?.content || [];
  } catch (error) {
    console.error("Lỗi tải dữ liệu tham chiếu:", error);
  }
};

onMounted(() => {
  loadReferenceData();
}); 

const filteredFeedbackForms = computed(() => {
  return feedbackForms.value.filter(f => f.appliesTo === 'CLASS' && f.isActive);
});

const generatePackageCode = () => `PKG_${Date.now().toString().slice(-6)}`;

const normalizeText = (text: string) => text.trim().toLowerCase().replace(/\s+/g, ' ');

const validateField = (field: string) => {
  (errors as any)[field] = ""; 
  let isValid = true;

  if (field === 'name' || field === 'all') {
    if (!form.name?.trim()) {
      errors.name = "Vui lòng nhập tên gói dịch vụ!";
      isValid = false;
    } else {
      const nameRegex = /^[\p{L}0-9\s]+$/u; 
      if (!nameRegex.test(form.name)) {
        errors.name = "Tên gói không được chứa ký tự đặc biệt!";
        isValid = false;
      } else {
        const normalizedNewName = normalizeText(form.name);
        const isDuplicate = store.services.some(pkg => normalizeText(pkg.name) === normalizedNewName && pkg.id !== form.id);
        if (isDuplicate) {
          errors.name = "Tên gói dịch vụ này đã tồn tại trong hệ thống!";
          isValid = false;
        }
      }
    }
  }

  if (field === 'code' || field === 'all') {
    if (form.code?.trim()) {
      form.code = form.code.toUpperCase().replace(/\s+/g, '_');
      
      const codeRegex = /^[A-Z0-9_]+$/;
      if (!codeRegex.test(form.code)) {
        errors.code = "Mã gói chỉ được chứa CHỮ IN HOA, số và dấu '_'!";
        isValid = false;
      } else {
        const isDuplicate = store.services.some(pkg => pkg.code === form.code && pkg.id !== form.id);
        if (isDuplicate) {
          errors.code = "Mã gói này đã bị trùng, vui lòng chọn mã khác!";
          isValid = false;
        }
      }
    } else if (isEdit.value) { 
      errors.code = "Vui lòng nhập mã gói dịch vụ!";
      isValid = false;
    }
  }

  if (field === 'feedbackFormId' || field === 'all') {
    if (!form.feedbackFormId) {
      errors.feedbackFormId = "Vui lòng chọn Form Đánh giá!";
      isValid = false;
    }
  }

  if (field === 'defaultPrice' || field === 'all') {
    if (form.defaultPrice == null || String(form.defaultPrice).trim() === '' || form.defaultPrice <= 0) {
      errors.defaultPrice = "Học phí phải là số dương và lớn hơn 0!";
      isValid = false;
    }
  }

  if (field === 'images' || field === 'all') {
    if (fileList.value.length === 0) {
      errors.images = "Vui lòng tải lên ít nhất 1 hình ảnh mô tả!";
      isValid = false;
    }
  }

  return isValid;
};

const validateForm = () => {
  return validateField('all');
};

const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  if (!rawFile.type.startsWith('image/')) { ElMessage.error('Chỉ ảnh!'); return false; }
  if (rawFile.size / 1024 / 1024 > 5) { ElMessage.error('< 5MB!'); return false; }
  return true;
};

const uploadFilesToServer = async () => {
  const promises = fileList.value.map(async (file) => {
    if (file.url && !file.raw) return file.url; 
    if (file.raw) {
      return await store.uploadImage(file.raw);
    }
    return null;
  });
  return (await Promise.all(promises)).filter(url => url);
};

const submitForm = async () => {
  if (!validateForm()) return; 
  
  loading.value = true;
  try {
    const urls = await uploadFilesToServer();
    form.images = urls as string[];

    let success = false;
    if (isEdit.value && form.id) {
      success = await store.updatePackage(form.id, form);
    } else {
      if (!form.code?.trim()) form.code = generatePackageCode();
      success = await store.createPackage(form);
    }

    if (success) {
      emit('update:modelValue', false);
      emit('success');
    }
  } finally { loading.value = false; }
};
</script>

<template>
  <div>
    <ElDialog :model-value="modelValue" @update:model-value="val => emit('update:modelValue', val)" width="750px"
      append-to-body class="service-package-modal" :show-close="false">
      <template #header>
        <div class="flex items-center gap-3 py-2">
          <div class="p-2 rounded-lg"
            :class="isEdit ? 'bg-indigo-100 text-indigo-600' : 'bg-emerald-100 text-emerald-600'">
            <Edit v-if="isEdit" class="w-6 h-6" />
            <Box v-else class="w-6 h-6" />
          </div>
          <div class="flex flex-col">
            <span class="text-lg font-bold text-gray-800">{{ isEdit ? 'Cập nhật Gói dịch vụ' : 'Tạo Gói dịch vụ mới'
              }}</span>
            <span class="text-xs text-gray-500 font-normal">Điền đầy đủ thông tin bên dưới</span>
          </div>
        </div>
      </template>

      <div class="py-2 space-y-6" v-loading="loading">

        <div class="space-y-2">
          <label class="text-xs font-bold text-gray-500 uppercase tracking-wider flex items-center gap-2">
            <CloudUpload class="w-4 h-4" /> Hình ảnh mô tả (Tối đa 5)
          </label>
          <div class="bg-gray-50 p-4 rounded-xl border border-dashed" :class="errors.images ? 'border-red-400 bg-red-50' : 'border-gray-300'">
            <ElUpload v-model:file-list="fileList" action="#" list-type="picture-card" :auto-upload="false" :limit="5"
              :before-upload="beforeAvatarUpload"
              @change="validateField('images')"
              :on-preview="(f) => { dialogImageUrl = f.url!; uploadDialogVisible = true; }" accept="image/*">
              <div class="flex flex-col items-center justify-center text-gray-400">
                <Plus class="w-6 h-6" /><span class="text-xs mt-1">Thêm ảnh</span>
              </div>
            </ElUpload>
          </div>
          <span v-if="errors.images" class="text-[var(--text-xs)] text-red-500 font-bold mt-1 block">{{ errors.images }}</span>
        </div>

        <div class="bg-indigo-50/30 p-5 rounded-xl border border-indigo-100 space-y-4">
          <h3 class="text-sm font-bold text-indigo-800 flex items-center gap-2">
            <Info class="w-4 h-4" /> Thông tin cơ bản
          </h3>
          <div class="grid grid-cols-2 gap-5">
            <div class="space-y-1.5">
              <label class="text-sm font-semibold text-gray-700">Mã gói <span v-if="isEdit" class="text-red-500">*</span></label>
              <BaseInput v-model="form.code" @blur="validateField('code')" placeholder="Tự động nếu để trống" :error="errors.code" />
            </div>
            <div class="space-y-1.5">
              <label class="text-sm font-semibold text-gray-700">Tên gói <span class="text-red-500">*</span></label>
              <BaseInput v-model="form.name" @blur="validateField('name')" placeholder="VD: Khóa học Java Spring Boot" :error="errors.name" />
            </div>
          </div>
          <div class="space-y-1.5"><label class="text-sm font-semibold text-gray-700">Mô tả chi tiết</label>
            <BaseTextarea v-model="form.description" :rows="3" placeholder="Nhập nội dung mô tả gói học..." />
          </div>
        </div>

        <div class="bg-emerald-50/30 p-5 rounded-xl border border-emerald-100 space-y-4">
            <h3 class="text-sm font-bold text-emerald-800 flex items-center gap-2">
              <DollarSign class="w-4 h-4" /> Học phí & Loại lớp
            </h3>
            
            <div class="grid grid-cols-2 gap-4">
              <div class="space-y-1.5">
                <label class="text-sm font-semibold text-gray-700">Loại lớp <span class="text-red-500">*</span></label>
                
                <div class="w-full border border-gray-200 bg-gray-100 p-2 rounded-lg text-sm font-black text-blue-700 cursor-not-allowed flex items-center h-10 px-3 uppercase tracking-widest shadow-inner">
                  LỚP PUBLIC
                </div>
              </div>

              <div class="space-y-1.5">
                <label class="text-sm font-semibold text-gray-700">Giá niêm yết (VNĐ) <span class="text-red-500">*</span></label>
                
                <el-input-number 
                  v-model="form.defaultPrice" 
                  @blur="validateField('defaultPrice')" 
                  :min="0" 
                  :step="100000" 
                  :disabled="isEdit" 
                  class="!w-full !text-emerald-600 !font-bold" 
                  controls-position="right"
                />
                
                <span v-if="errors.defaultPrice" class="text-[var(--text-xs)] text-red-500 font-bold block mt-1">
                  {{ errors.defaultPrice }}
                </span>
              </div>
            </div>

            <div class="space-y-1.5 pt-2 border-t border-emerald-100/50">
              <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5">
                <ClipboardList class="w-4 h-4 text-emerald-600" /> Cài đặt Form Đánh giá <span class="text-red-500">*</span>
              </label>
              <el-select v-model="form.feedbackFormId" @change="validateField('feedbackFormId')" placeholder="Chọn form đánh giá Public..." class="!w-full" :class="{'!border-red-500 rounded-md': errors.feedbackFormId}" size="large" clearable>
                <el-option v-for="f in filteredFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
              </el-select>
              <span v-if="errors.feedbackFormId" class="text-[var(--text-xs)] text-red-500 font-bold block mt-1">{{ errors.feedbackFormId }}</span>
              <p class="text-[11px] text-gray-500 mt-1">Hệ thống chỉ hiển thị các Form Đánh Giá dành riêng cho Lớp Public.</p>
            </div>
          </div>

        <div class="flex items-center gap-8 px-2">
          <div class="flex items-center gap-3 cursor-pointer group" @click="form.isPublic = !form.isPublic">
            <BaseSwitch v-model="form.isPublic" size="sm" />
            <div class="flex flex-col">
              <span class="text-sm font-bold text-gray-800 group-hover:text-blue-600 transition-colors">Công khai gói</span>
              <span class="text-[10px] text-gray-400">Hiển thị trên trang chủ</span>
            </div>
          </div>
          <div class="p-4 bg-gray-50 rounded-lg border border-gray-100 flex items-center justify-between flex-1">
            <div class="flex items-center gap-2 text-gray-700 font-medium">
              <el-icon class="text-indigo-500"><Info /></el-icon> Trạng thái hiển thị
            </div>
            <div v-permission="'SERVICE_PACKAGE_ACTIVATE'" class="flex items-center gap-3 cursor-pointer group" @click="form.isActive = !form.isActive">
              <BaseSwitch :modelValue="form.isActive ?? false" size="sm" />
              <div class="flex flex-col">
                <span class="text-sm font-bold text-gray-800 group-hover:text-green-600 transition-colors">Đang hoạt động</span>
                <span class="text-[10px] text-gray-400">Cho phép đăng ký</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
          <BaseButton variant="outline" @click="emit('update:modelValue', false)" class="!px-6">Hủy bỏ</BaseButton>
          
          <BaseButton 
            v-if="!isEdit"
            v-permission="'SERVICE_PACKAGE_CREATE'" 
            variant="default" @click="submitForm" :disabled="loading"
            class="!bg-indigo-600 hover:!bg-indigo-700 shadow-lg shadow-indigo-200 !px-6">
            Tạo gói mới
          </BaseButton>

          <BaseButton 
            v-if="isEdit"
            v-permission="'SERVICE_PACKAGE_UPDATE'" 
            variant="default" @click="submitForm" :disabled="loading"
            class="!bg-indigo-600 hover:!bg-indigo-700 shadow-lg shadow-indigo-200 !px-6">
            Lưu cập nhật
          </BaseButton>
        </div>
      </template>
    </ElDialog>

    <ElDialog v-model="uploadDialogVisible" append-to-body width="500px">
      <img :src="dialogImageUrl" alt="Preview" class="w-full h-auto rounded-lg" />
    </ElDialog>
  </div>
</template>

<style scoped>
:deep(.service-package-modal) {
  @apply rounded-2xl overflow-hidden;
}

:deep(.el-dialog__header) {
  @apply py-4 px-6 border-b border-gray-100 bg-white;
  margin-right: 0 !important;
}

:deep(.el-dialog__body) {
  @apply p-6 bg-white;
}

:deep(.el-dialog__footer) {
  @apply py-4 px-6 bg-gray-50/50;
}
</style>