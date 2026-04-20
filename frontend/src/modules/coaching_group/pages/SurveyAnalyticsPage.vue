// frontend/src/modules/coaching_group/pages/SurveyAnalyticsPage.vue
<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    <div class="max-w-4xl mx-auto pb-24">
      
      <div class="mb-6 flex flex-col md:flex-row md:justify-between md:items-end gap-4">
        <div>
          <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight flex items-center gap-3">
            <el-icon class="text-indigo-600"><PieChart /></el-icon> Thống kê Khảo sát
          </h1>
          <p class="text-gray-500 text-sm mt-2 font-medium">
            Tên bài: <strong class="text-gray-800 text-base">{{ analyticsData?.title || 'Đang tải...' }}</strong>
          </p>
          <div class="mt-1 flex items-center gap-2">
            <span class="text-sm text-gray-500">Tổng số lượt phản hồi:</span>
            <BaseBadge variant="primary" size="lg" class="text-base px-3 py-1 shadow-sm">
              {{ analyticsData?.totalResponses || 0 }} lượt
            </BaseBadge>
          </div>
        </div>
        <BaseButton variant="secondary" size="lg" @click="$router.push('/admin/coaching-group/surveys')" class="shadow-sm">
          <el-icon class="mr-2"><Back /></el-icon> Quay lại danh sách
        </BaseButton>
      </div>

      <div v-loading="loading" class="space-y-8">
        <div v-if="!loading && (!analyticsData || analyticsData.questions.length === 0)" class="text-center py-16 bg-white rounded-2xl border-2 border-dashed border-gray-200">
          <el-icon class="text-6xl text-gray-300 mb-4"><DataAnalysis /></el-icon>
          <h3 class="text-xl font-bold text-gray-400">Chưa có dữ liệu thống kê</h3>
          <p class="text-sm text-gray-400 mt-2">Chưa có học viên nào làm bài khảo sát này.</p>
        </div>

        <BaseCard v-for="(question, qIdx) in analyticsData?.questions" :key="question.questionId" class="p-0 border-gray-200 overflow-hidden shadow-sm hover:shadow-md transition-shadow">
          <div class="bg-gray-50/80 px-6 py-4 border-b border-gray-100 flex items-start gap-3">
            <div class="bg-indigo-100 text-indigo-700 font-black px-2.5 py-1 rounded-md text-sm shrink-0 mt-0.5 shadow-inner">
              Câu {{ Number(qIdx) + 1 }}
            </div>
            <div class="font-bold text-lg text-gray-800 leading-tight">
              {{ question.questionText }}
            </div>
          </div>

          <div class="p-6 space-y-5">
            <div v-for="opt in question.options" :key="opt.optionId" class="relative group">
              
              <div class="flex items-center justify-between mb-2 gap-4">
                <div class="flex items-center gap-2 text-sm font-medium text-gray-700 flex-1">
                  <span class="font-black text-gray-400 w-6 shrink-0">{{ opt.optionId }}.</span>
                  <span class="break-words leading-snug">{{ opt.content }}</span>
                  
                  <el-tooltip v-if="opt.tagKey" content="Học viên chọn đáp án này sẽ được gắn thẻ phân luồng" placement="top">
                    <BaseBadge variant="warning" size="sm" class="ml-2 shrink-0 border border-orange-200/50 shadow-sm flex items-center gap-1 cursor-default">
                      <el-icon><Discount /></el-icon> {{ opt.tagKey }}
                    </BaseBadge>
                  </el-tooltip>
                </div>
                
                <div class="text-sm font-bold text-gray-700 shrink-0 text-right min-w-[100px]">
                  {{ opt.count }} <span class="text-xs text-gray-400 font-normal">lượt</span>
                  <span class="ml-2 text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded">{{ opt.percentage }}%</span>
                </div>
              </div>
              
              <div class="w-full bg-gray-100 rounded-full h-3 mb-1 overflow-hidden flex shadow-inner">
                <div 
                  class="h-3 rounded-full transition-all duration-1000 ease-out"
                  :class="opt.tagKey ? 'bg-gradient-to-r from-orange-400 to-orange-500 shadow-[0_0_10px_rgba(249,115,22,0.4)]' : 'bg-gradient-to-r from-indigo-400 to-indigo-500'"
                  :style="{ width: `${opt.percentage}%` }"
                ></div>
              </div>
              
            </div>
          </div>
        </BaseCard>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import AdminService from '../services/admin.service';
import { ElMessage } from 'element-plus';
import { Back, PieChart, DataAnalysis, Discount } from '@element-plus/icons-vue';

import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';

const route = useRoute();
const loading = ref(false);
const analyticsData = ref<any>(null);

const fetchAnalytics = async () => {
  const surveyId = route.params.id;
  if (!surveyId) return;

  loading.value = true;
  try {
    const res = await AdminService.getSurveyAnalytics(Number(surveyId));
    if (res.code === 1000) {
      analyticsData.value = res.result;
    }
  } catch (e) {
    ElMessage.error('Không thể tải dữ liệu thống kê');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchAnalytics();
});
</script>