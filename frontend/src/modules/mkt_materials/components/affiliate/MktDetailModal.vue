<template>
  <el-dialog
    v-model="isVisible"
    width="800px"
    class="rounded-2xl overflow-hidden"
    :show-close="true"
    align-center
  >
    <div v-if="material" class="flex flex-col md:flex-row gap-6 -mt-6">
      
      <div class="w-full md:w-1/2 bg-gray-50 rounded-xl overflow-hidden flex items-center justify-center border border-gray-100">
        <img 
          v-if="material.type === 'BANNER'"
          :src="material.fileUrl" 
          class="w-full h-auto max-h-[500px] object-contain"
        />
        <video v-else-if="material.type === 'VIDEO'" :src="material.fileUrl" controls class="w-full max-h-[500px]"></video>
        <div v-else class="py-20 text-gray-400 flex flex-col items-center">
          <svg class="w-16 h-16 mb-2" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path></svg>
          <p>Tài liu dng vn bn</p>
        </div>
      </div>

      <div class="w-full md:w-1/2 flex flex-col">
        <div class="mb-4">
          <span class="inline-block px-2.5 py-1 bg-indigo-50 text-indigo-600 text-xs font-bold rounded-md mb-2">
            {{ material.type }}
          </span>
          <h2 class="text-xl font-bold text-gray-900 leading-tight">{{ material.title }}</h2>
          <p class="text-sm text-gray-500 mt-2">{{ material.description }}</p>
        </div>

        <div v-if="material.contentText" class="flex-1 flex flex-col min-h-0">
          <div class="flex items-center justify-between mb-2">
            <span class="text-sm font-semibold text-gray-700">Nôi dung mu (Caption):</span>
            <el-button size="small" type="primary" plain @click="copyContent">
              <svg class="w-3.5 h-3.5 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
              Copy Text
            </el-button>
          </div>
          <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 text-sm text-gray-700 whitespace-pre-wrap overflow-y-auto max-h-[250px] scrollbar-thin">
            {{ material.contentText }}
          </div>
        </div>

        <div class="mt-6 pt-4 border-t border-gray-100">
          <el-button v-if="material.fileUrl" type="primary" size="large" class="w-full font-bold rounded-xl" @click="downloadFile">
            <svg class="w-5 h-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path></svg>
            TI XUNG TÀI LIU (DOWNLOAD)
          </el-button>
        </div>
      </div>

    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { ElMessage } from 'element-plus';
import type { MktMaterial } from '../../types/mkt_material.type';

const props = defineProps<{
  modelValue: boolean;
  material: MktMaterial | null;
}>();

const emit = defineEmits(['update:modelValue']);

const isVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

const copyContent = async () => {
  if (props.material?.contentText) {
    try {
      await navigator.clipboard.writeText(props.material.contentText);
      ElMessage.success('ã copy ni dung vào khay nh tp!');
    } catch (err) {
      ElMessage.error('Li copy. Vui lòng copy th công.');
    }
  }
};

const downloadFile = () => {
  if (props.material?.fileUrl) {
    // M link trong tab mi hc to th <a>  ép browser download
    window.open(props.material.fileUrl, '_blank');
  }
};
</script>

<style scoped>
/* Custom thanh cun cho ni dung text dài */
.scrollbar-thin::-webkit-scrollbar {
  width: 6px;
}
.scrollbar-thin::-webkit-scrollbar-track {
  background: transparent;
}
.scrollbar-thin::-webkit-scrollbar-thumb {
  background-color: #e5e7eb;
  border-radius: 20px;
}
</style>