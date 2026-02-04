<script setup lang="ts">
import { onMounted, onUnmounted, computed, ref } from 'vue';
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router';
import { useDiscExamStore } from '../stores/disc-exam.store';
import DiscQuestionItem from './components/DiscQuestionItem.vue';
import { Loading, Select, Timer } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';

const route = useRoute();
const router = useRouter();
const store = useDiscExamStore();
const sessionId = route.params.sessionId as string;

// Auto-save Interval ID
let autoSaveInterval: any = null;

onMounted(async () => {
  if (!sessionId) {
    router.push('/disc/library');
    return;
  }

  // 1. Init Data
  await store.initExam(sessionId);

  // 2. Start Auto-save (Mỗi 30s)
  autoSaveInterval = setInterval(() => {
    store.syncDraft(true); // Silent sync
  }, 30000);
});

onUnmounted(() => {
  if (autoSaveInterval) clearInterval(autoSaveInterval);
});

// Chặn user thoát trang khi chưa nộp (Optional UX)
onBeforeRouteLeave((to, from, next) => {
  if (store.progress < 100 && to.name !== 'DiscResult') {
    const answer = window.confirm('Bạn đang làm bài thi. Dữ liệu chưa nộp có thể bị mất (dù đã lưu nháp). Bạn chắc chắn muốn thoát?');
    if (answer) next();
    else next(false);
  } else {
    next();
  }
});

// Submit Handler
const handleSubmit = async () => {
  // 1. Kiểm tra đã làm hết chưa
  if (store.progress < 100) {
    ElMessageBox.alert('Bạn vui lòng hoàn thành tất cả câu hỏi trước khi nộp bài.', 'Chưa hoàn thành', {
      confirmButtonText: 'Đồng ý',
      type: 'warning'
    });
    return;
  }

  // 2. Confirm lần cuối
  try {
    await ElMessageBox.confirm('Sau khi nộp bài, bạn sẽ không thể sửa lại kết quả. Bạn chắc chắn muốn nộp?', 'Xác nhận nộp bài', {
      confirmButtonText: 'Nộp ngay',
      cancelButtonText: 'Kiểm tra lại',
      type: 'info'
    });
    
    // 3. Gọi Store Submit
    const resultId = await store.submitExam();
    if (resultId) {
      router.push({ name: 'DiscResult', params: { id: resultId } });
    }

  } catch (e) {
    // User cancel -> do nothing
  }
};
</script>

<template>
  <div class="pb-24"> <div class="sticky top-16 z-40 bg-white/95 backdrop-blur shadow-sm py-3 px-4 md:px-8 border-b border-gray-100 transition-all">
      <div class="max-w-4xl mx-auto flex items-center gap-4">
        
        <div class="flex-grow">
          <div class="flex justify-between text-xs mb-1 font-semibold text-gray-500">
            <span>Tiến độ làm bài</span>
            <span>{{ store.progress }}%</span>
          </div>
          <el-progress 
            :percentage="store.progress" 
            :status="store.progress === 100 ? 'success' : ''" 
            :stroke-width="8" 
            :show-text="false"
          />
        </div>

        <div class="flex items-center gap-2 text-xs text-gray-400 border-l pl-4 hidden sm:flex">
          <el-icon v-if="store.isSaving" class="is-loading"><Loading /></el-icon>
          <span v-if="store.isSaving">Đang lưu...</span>
          <span v-else-if="store.lastSavedTime">Đã lưu {{ store.lastSavedTime.toLocaleTimeString() }}</span>
        </div>
        
        <el-button type="primary" :disabled="store.progress < 100" @click="handleSubmit">
          Nộp bài
        </el-button>
      </div>
    </div>

    <div class="container mx-auto max-w-4xl px-4 mt-6">
      
      <div v-if="store.loading" class="space-y-4">
        <el-skeleton v-for="i in 3" :key="i" animated>
          <template #template>
            <div class="bg-white p-6 rounded-xl h-40 mb-4">
               <el-skeleton-item variant="h3" style="width: 50%" />
               <div class="mt-4 space-y-2">
                 <el-skeleton-item variant="p" />
                 <el-skeleton-item variant="p" />
               </div>
            </div>
          </template>
        </el-skeleton>
      </div>

      <div v-else>
        <DiscQuestionItem 
          v-for="(q, idx) in store.questions" 
          :key="q.id"
          :question="q"
          :index="idx"
          :model-value="store.answers[q.id]"
          @update:most="(optId) => store.setAnswer(q.id, 'most', optId)"
          @update:least="(optId) => store.setAnswer(q.id, 'least', optId)"
        />

        <div class="text-center mt-8">
           <p v-if="store.progress < 100" class="text-gray-500 mb-4">
             Bạn còn một số câu chưa hoàn thành.
           </p>
           <el-button 
             type="primary" 
             size="large" 
             class="!px-12 !h-12 !text-lg !font-bold shadow-lg shadow-blue-200"
             :disabled="store.progress < 100"
             @click="handleSubmit"
           >
             Hoàn thành & Xem kết quả
           </el-button>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng focus cho thanh header */
.sticky {
  transition: all 0.3s ease;
}
</style>