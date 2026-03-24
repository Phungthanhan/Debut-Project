<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="max-w-5xl mx-auto">
      <div class="mb-6">
        <h1 class="text-2xl font-bold text-gray-800">Cấu hình Luật Rẽ Nhánh (Survey Rules) 🧩</h1>
        <p class="text-gray-500 text-sm mt-1">Xây dựng cây logic: Học sinh chọn Đáp án nào thì được gắn Thẻ (Tag) gì để học buổi tiếp theo.</p>
      </div>

      <el-card shadow="never" class="rounded-xl border-gray-200">
        
        <div class="mb-8 p-4 bg-indigo-50 border border-indigo-100 rounded-lg flex items-center gap-4">
          <div class="flex-1">
            <label class="block text-sm font-bold text-indigo-900 mb-1">Cấu hình cho Bài Khảo Sát (Survey ID):</label>
            <el-input-number v-model="surveyId" :min="1" placeholder="Nhập ID Khảo sát" class="w-full max-w-xs" controls-position="right" size="large" />
          </div>
          <div class="flex-1 text-sm text-indigo-700 italic">
            *Lưu ý: Bài khảo sát này sẽ được tự động kích hoạt ở cuối các buổi học (Blueprint) có gắn Survey ID tương ứng.
          </div>
        </div>

        <div class="space-y-4">
          <div class="flex justify-between items-center border-b border-gray-100 pb-2">
            <h3 class="font-bold text-gray-700 text-lg">Cây quyết định (Decision Tree)</h3>
            <el-button v-permission="'COACHING_MAPPING_MANAGE'" type="primary" plain @click="addRule">
              <el-icon class="mr-1"><Plus /></el-icon> Thêm nhánh mới
            </el-button>
          </div>

          <div v-for="(rule, index) in rules" :key="index" class="flex flex-col md:flex-row gap-3 items-center bg-white p-4 rounded-lg border border-gray-200 shadow-sm transition-all hover:border-indigo-300">
            
            <div class="flex-1 w-full">
              <label class="block text-xs font-bold text-gray-500 mb-1">ID Câu hỏi (Question ID)</label>
              <el-input-number v-model="rule.questionId" :min="1" class="w-full" controls-position="right" />
            </div>
            
            <div class="flex-1 w-full">
              <label class="block text-xs font-bold text-gray-500 mb-1">Mã Đáp án (Option ID)</label>
              <el-input v-model="rule.optionId" placeholder="VD: opt_1, A..." class="w-full" />
            </div>

            <div class="px-2 text-indigo-400 hidden md:block mt-4"><el-icon :size="20"><ArrowRightBold /></el-icon></div>
            <div class="px-2 text-indigo-400 md:hidden"><el-icon :size="20" class="rotate-90"><ArrowRightBold /></el-icon></div>

            <div class="flex-[2] w-full">
              <label class="block text-xs font-bold text-green-600 mb-1">Thẻ sẽ được gán (Tag)</label>
              <el-select v-model="rule.assignTagId" filterable placeholder="Chọn Thẻ..." class="w-full" :loading="loadingTags">
                <el-option 
                  v-for="tag in availableTags" 
                  :key="tag.id" 
                  :label="`${tag.tagName} (${tag.tagKey})`" 
                  :value="tag.id" 
                />
              </el-select>
            </div>

            <div class="mt-4 md:mt-0">
              <el-button v-permission="'COACHING_MAPPING_MANAGE'" type="danger" circle plain @click="removeRule(index)" class="mt-4 md:mt-0">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          
          <el-empty v-if="rules.length === 0" description="Chưa có luật rẽ nhánh nào được tạo. Khảo sát hiện tại không thay đổi thẻ của học sinh." :image-size="80" />
        </div>

        <div class="mt-8 pt-6 border-t border-gray-100 text-right">
          <el-button v-permission="'COACHING_MAPPING_MANAGE'" type="primary" size="large" class="w-48 font-bold shadow-md shadow-indigo-200" :loading="isSubmitting" @click="submitRules">
            Lưu Cấu Hình
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Plus, Delete, ArrowRightBold } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import AdminService, { type TagResponse } from '../services/admin.service';

const surveyId = ref<number>(1);
const isSubmitting = ref(false);
const loadingTags = ref(false);

const availableTags = ref<TagResponse[]>([]);

const rules = ref<{ questionId: number, optionId: string, assignTagId: number | undefined }[]>([
  { questionId: 1, optionId: '1', assignTagId: undefined }
]);

const loadTags = async () => {
  loadingTags.value = true;
  try {
    const res = await AdminService.getAllTags();
    if (res.code === 1000) availableTags.value = res.result || [];
  } catch (e) {
    ElMessage.error('Không thể tải danh sách Thẻ');
  } finally {
    loadingTags.value = false;
  }
};

const addRule = () => {
  rules.value.push({ questionId: 1, optionId: '', assignTagId: undefined });
};

const removeRule = (index: number) => {
  rules.value.splice(index, 1);
};

const submitRules = async () => {
  if (rules.value.length > 0) {
    const invalid = rules.value.some(r => !r.optionId || !r.assignTagId);
    if (invalid) return ElMessage.warning('Vui lòng điền đầy đủ Mã Đáp án và chọn Thẻ sẽ gán!');
  }

  isSubmitting.value = true;
  try {
    const payload = rules.value.map(r => ({
      questionId: r.questionId,
      optionId: r.optionId, 
      assignTagId: r.assignTagId as number
    }));

    const res = await AdminService.configureSurveyRules(surveyId.value, { rules: payload });    
    if (res.code === 1000) {
      ElMessage.success('Lưu cấu hình cây rẽ nhánh thành công!');
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Lỗi cấu hình luật');
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  loadTags();
});
</script>