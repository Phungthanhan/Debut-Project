<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { View, DataLine, Close, Monitor, Iphone } from '@element-plus/icons-vue';
import { useDiscStore } from '../../../stores/disc.store';
import DiscService from '../../../services/disc.service';
import DiscTestRunner from './DiscTestRunner.vue'; 

const discStore = useDiscStore();
const templateId = computed(() => discStore.currentTemplate?.id);
const loading = ref(false);
const showPreview = ref(false);
const viewMode = ref<'desktop' | 'mobile'>('desktop'); // [MỚI] Chế độ xem

const stats = ref({
  totalAttempts: 0,
  completed: 0,
  completionRate: 0,
  popularType: 'Chưa có'
});

const fetchStats = async () => {
  if (!templateId.value) return;
  loading.value = true;
  try {
    const res = await DiscService.getTemplateStats(templateId.value);
    if (res.code === 1000) stats.value = res.result;
  } catch (e) { console.error(e); } 
  finally { loading.value = false; }
};

watch(templateId, (newId) => { if (newId) fetchStats(); }, { immediate: true });

const handleTogglePreview = () => { showPreview.value = !showPreview.value; };
</script>

<template>
  <div class="py-4" v-loading="loading">
    
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
      <div class="ui-card bg-blue-50 border-blue-200 border text-center p-4 rounded-lg">
        <div class="text-3xl font-bold text-blue-600">{{ stats.totalAttempts }}</div>
        <div class="text-xs text-gray-500 uppercase font-semibold mt-1">Lượt tham gia</div>
      </div>
      <div class="ui-card bg-green-50 border-green-200 border text-center p-4 rounded-lg">
        <div class="text-3xl font-bold text-green-600">{{ stats.completed }}</div>
        <div class="text-xs text-gray-500 uppercase font-semibold mt-1">Hoàn thành</div>
      </div>
      <div class="ui-card bg-purple-50 border-purple-200 border text-center p-4 rounded-lg">
        <div class="text-3xl font-bold text-purple-600">{{ stats.completionRate }}%</div>
        <div class="text-xs text-gray-500 uppercase font-semibold mt-1">Tỷ lệ hoàn thành</div>
      </div>
      <div class="ui-card bg-yellow-50 border-yellow-200 border text-center p-4 rounded-lg">
        <div class="text-xl font-bold text-yellow-600 mt-2 truncate px-2">{{ stats.popularType || '-' }}</div>
        <div class="text-xs text-gray-500 uppercase font-semibold mt-1">Nhóm phổ biến nhất</div>
      </div>
    </div>

    <div v-if="!showPreview" class="bg-white rounded-xl border-2 border-dashed border-gray-300 flex flex-col items-center justify-center py-16 hover:border-blue-400 transition-colors cursor-pointer group" @click="handleTogglePreview">
      <div class="bg-blue-50 p-4 rounded-full mb-4 group-hover:scale-110 transition-transform duration-300">
        <el-icon :size="40" class="text-blue-500"><DataLine /></el-icon>
      </div>
      <h3 class="text-xl font-bold text-gray-700 mb-2">Xem trước bài Test</h3>
      <p class="text-gray-400 mb-6 text-center max-w-md">
        Kiểm tra giao diện và logic bài trắc nghiệm dưới góc độ người dùng thực tế.
      </p>
      <el-button type="primary" round size="large" :icon="View" class="px-8">
        Mở trình giả lập (Simulator)
      </el-button>
    </div>

    <div v-else class="bg-gray-800 rounded-xl overflow-hidden shadow-2xl ring-1 ring-gray-900/5">
      
      <div class="bg-gray-900 px-4 py-3 flex justify-between items-center border-b border-gray-700">
        <div class="flex items-center gap-4">
            <span class="text-gray-400 text-xs font-semibold uppercase tracking-wider">Device Mode:</span>
            <div class="flex bg-gray-800 rounded-lg p-1 border border-gray-700">
                <button 
                    class="p-1.5 rounded-md transition-all flex items-center gap-1 text-xs font-medium"
                    :class="viewMode === 'desktop' ? 'bg-blue-600 text-white shadow' : 'text-gray-400 hover:text-white hover:bg-gray-700'"
                    @click="viewMode = 'desktop'"
                >
                    <el-icon><Monitor /></el-icon> Desktop
                </button>
                <button 
                    class="p-1.5 rounded-md transition-all flex items-center gap-1 text-xs font-medium"
                    :class="viewMode === 'mobile' ? 'bg-blue-600 text-white shadow' : 'text-gray-400 hover:text-white hover:bg-gray-700'"
                    @click="viewMode = 'mobile'"
                >
                    <el-icon><Iphone /></el-icon> Mobile
                </button>
            </div>
        </div>
        
        <el-button type="danger" circle size="small" :icon="Close" @click="handleTogglePreview" class="!bg-red-500/20 !border-none !text-red-400 hover:!bg-red-500 hover:!text-white transition-colors" />
      </div>

      <div class="bg-gray-800/50 p-8 flex justify-center items-start min-h-[600px] max-h-[80vh] overflow-y-auto custom-scrollbar">
          
          <div 
            class="bg-white transition-all duration-500 ease-in-out shadow-2xl overflow-hidden relative"
            :class="[
                viewMode === 'mobile' 
                    ? 'w-[375px] rounded-[2rem] border-[8px] border-gray-900 h-[750px]' // Frame điện thoại
                    : 'w-full max-w-5xl rounded-lg border border-gray-200 min-h-[600px]' // Frame Desktop
            ]"
          >
              <div class="h-full w-full overflow-y-auto bg-gray-50 scroll-smooth">
                 <DiscTestRunner 
                    mode="preview" 
                    :template-id="templateId"
                    class="!min-h-0 !py-0" 
                 />
              </div>

              <div v-if="viewMode === 'mobile'" class="absolute bottom-2 left-1/2 -translate-x-1/2 w-32 h-1 bg-gray-900 rounded-full opacity-20 pointer-events-none"></div>
          </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* Custom scrollbar cho vùng tối */
.custom-scrollbar::-webkit-scrollbar {
  width: 8px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #1f2937; 
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #374151; 
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #4b5563; 
}
</style>