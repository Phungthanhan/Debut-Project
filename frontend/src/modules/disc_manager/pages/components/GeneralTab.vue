<script setup lang="ts">
import { ref, reactive, watch } from 'vue';
import { ElMessage, type FormInstance } from 'element-plus';
import { useDiscStore } from '../../stores/disc.store';
import DiscService from '../../services/disc.service';

const props = defineProps<{ isCreate: boolean }>();
const emit = defineEmits(['saved']);
const discStore = useDiscStore();

const formRef = ref<FormInstance>();
const loading = ref(false);

const form = reactive({
  code: '',
  title: '',
  description: '',
  // [SỬA] Mặc định chữ thường
  targetType: 'individual', 
  accessLevel: 'open',      
  price: 0
});

// Sync data từ Store vào Form khi Store thay đổi (lúc Edit)
watch(() => discStore.currentTemplate, (newVal) => {
  if (newVal && !props.isCreate) {
    form.code = newVal.code;
    form.title = newVal.title;
    form.description = newVal.description || '';
    
    // [SỬA] Giữ nguyên giá trị từ Backend (đã là chữ thường)
    form.targetType = newVal.targetType; 
    form.accessLevel = newVal.accessLevel || 'open'; 
    form.price = newVal.price || 0;
  }
}, { immediate: true });

const handleSave = async (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  await formEl.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // [SỬA] Payload gửi đi giữ nguyên chữ thường, KHÔNG .toUpperCase() nữa
        const payload = {
            ...form,
            targetType: form.targetType, 
            accessLevel: form.accessLevel 
        };

        if (props.isCreate) {
          const res = await DiscService.createTemplate(payload); 
          if (res.code === 1000) {
            ElMessage.success('Tạo mới thành công');
            emit('saved', res.result.id); 
          }
        } else {
          if (!discStore.currentTemplate?.id) return;
          const res = await DiscService.updateTemplate(discStore.currentTemplate.id, payload);
          if (res.code === 1000) {
            ElMessage.success('Cập nhật thành công');
            discStore.fetchTemplateDetail(discStore.currentTemplate.id); 
          }
        }
      } catch (e: any) {
        const msg = e.response?.data?.message || 'Lỗi khi lưu thông tin';
        ElMessage.error(msg);
      } finally {
        loading.value = false;
      }
    }
  });
};
</script>

<template>
  <div class="max-w-3xl mx-auto py-4">
    <el-form ref="formRef" :model="form" label-position="top" :disabled="loading">
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item 
            label="Mã đề thi (Code)" 
            prop="code"
            :rules="{ required: true, message: 'Vui lòng nhập mã', trigger: 'blur' }"
          >
            <el-input v-model="form.code" placeholder="VD: DISC-STD-01" />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="Đối tượng (Target Type)" prop="targetType">
            <el-select v-model="form.targetType" class="w-full">
              <el-option label="Cá nhân (Individual)" value="individual" />
              <el-option label="Sinh viên (Student)" value="student" />
              <el-option label="Doanh nghiệp (Company)" value="company" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item 
            label="Quyền truy cập (Access Level)" 
            prop="accessLevel"
            :rules="{ required: true, message: 'Bắt buộc chọn', trigger: 'change' }"
          >
            <el-select v-model="form.accessLevel" class="w-full" :disabled="!props.isCreate" 
              placeholder="Chỉ có thể sửa ở tab Cài đặt">
              <el-option label="Công khai (Open)" value="open" />
              <el-option label="Nội bộ (Internal)" value="internal" />
              <el-option label="Link riêng (Private Link)" value="private_link" />
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="Giá niêm yết (VNĐ)" prop="price">
            <el-input-number 
              v-model="form.price" 
              :min="0" 
              :step="10000" 
              class="w-full"
              controls-position="right"
              :disabled="!props.isCreate"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item 
        label="Tiêu đề bài Test" 
        prop="title"
        :rules="{ required: true, message: 'Tiêu đề là bắt buộc', trigger: 'blur' }"
      >
        <el-input v-model="form.title" placeholder="Nhập tên bài kiểm tra..." size="large" />
      </el-form-item>

      <el-form-item label="Mô tả / Hướng dẫn">
        <el-input 
          v-model="form.description" 
          type="textarea" 
          :rows="6" 
          placeholder="Mô tả về bài test này..." 
        />
      </el-form-item>

      <div class="flex justify-end mt-4">
        <el-button type="primary" :loading="loading" @click="handleSave(formRef)" class="hover-lift">
          {{ isCreate ? 'Tạo bài Test' : 'Lưu thay đổi' }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>