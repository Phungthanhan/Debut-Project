<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Quản lý Giáo Trình (Blueprints) 📚</h1>
        <p class="text-gray-500 text-sm mt-1">Định nghĩa nội dung từng buổi học, thẻ yêu cầu và bài khảo sát cuối buổi.</p>
      </div>
      <el-button @click="loadBlueprints" :loading="loadingList" icon="Refresh">Làm mới danh sách</el-button>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <div class="lg:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200 sticky top-6">
          <template #header><h3 class="font-bold text-gray-800">Tạo Giáo trình mới</h3></template>
          
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="Tên Giáo trình / Buổi học">
              <el-input v-model="form.name" placeholder="VD: Buổi 1: Khám phá bản thân" />
            </el-form-item>

            <el-form-item label="Mô tả chi tiết">
              <el-input v-model="form.description" type="textarea" :rows="2" placeholder="Nội dung sẽ giảng dạy..." />
            </el-form-item>

            <el-form-item label="ID Bài Khảo sát (Làm sau khi học xong)">
              <el-input-number v-model="form.surveyId" :min="1" class="w-full" controls-position="right" placeholder="Nhập ID Survey..." />
              <div class="text-xs text-gray-400 mt-1">Hệ thống sẽ tự động bắn bài này khi Giảng viên kết thúc lớp.</div>
            </el-form-item>

            <el-form-item label="Thẻ bắt buộc (Required Tags)">
              <el-select v-model="form.requiredTags" multiple placeholder="Gắn thẻ điều kiện..." class="w-full" :loading="loadingTags">
                <el-option 
                  v-for="tag in availableTags" 
                  :key="tag.id" 
                  :label="`${tag.tagName} (${tag.tagKey})`" 
                  :value="tag.tagKey" 
                />
              </el-select>
            </el-form-item>

            <div class="bg-blue-50 text-blue-700 p-3 rounded-lg text-xs mb-4 border border-blue-100">
              Học sinh phải sở hữu <strong>tất cả</strong> các thẻ trên mới được AI xếp vào lớp dùng giáo trình này.
            </div>

            <el-button type="primary" size="large" class="w-full font-bold" :loading="isSubmitting" @click="submitBlueprint">
              <el-icon class="mr-2"><Monitor /></el-icon> Lưu Giáo Trình
            </el-button>
          </el-form>
        </el-card>
      </div>

      <div class="lg:col-span-2">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table :data="blueprints" v-loading="loadingList" stripe border height="600px">
            <el-table-column label="ID" prop="id" width="70" align="center" />
            
            <el-table-column label="Tên Giáo trình" prop="name" min-width="250">
              <template #default="{ row }">
                <div class="font-bold text-gray-800">{{ row.name }}</div>
              </template>
            </el-table-column>
            
            <el-table-column label="Trạng thái" width="100" align="center">
              <template #default>
                <el-tag type="success" size="small" effect="dark">Đang mở</el-tag>
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="80" align="center">
              <template #default>
                <el-button type="primary" link size="small" disabled>Sửa</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Monitor, Refresh } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import AdminService, { type TagResponse, type BlueprintResponse } from '../services/admin.service';

const isSubmitting = ref(false);
const loadingTags = ref(false);
const loadingList = ref(false);

const availableTags = ref<TagResponse[]>([]);
const blueprints = ref<BlueprintResponse[]>([]);

const form = ref({
  name: '',
  description: '',
  surveyId: undefined as number | undefined,
  requiredTags: [] as string[]
});

const loadTags = async () => {
  loadingTags.value = true;
  try {
    const res = await AdminService.getAllTags();
    if (res.code === 1000) availableTags.value = res.result || [];
  } catch (e) {
    console.error(e);
  } finally {
    loadingTags.value = false;
  }
};

const loadBlueprints = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getAllBlueprints();
    if (res.code === 1000) blueprints.value = res.result || [];
  } catch (e) {
    ElMessage.error('Không thể tải danh sách giáo trình');
  } finally {
    loadingList.value = false;
  }
};

const submitBlueprint = async () => {
  if (!form.value.name) return ElMessage.warning('Vui lòng nhập tên Giáo trình');
  
  isSubmitting.value = true;
  try {
    const res = await AdminService.createBlueprint(form.value);
    if (res.code === 1000) {
      ElMessage.success('Đã tạo Giáo trình thành công!');
      form.value = { name: '', description: '', surveyId: undefined, requiredTags: [] };
      loadBlueprints(); 
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Lỗi khi tạo Giáo trình');
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  loadTags();
  loadBlueprints();
});
</script>