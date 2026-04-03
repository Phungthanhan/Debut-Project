// frontend/src/modules/mkt_materials/components/affiliate/MktDetailModal.vue
<template>
  <el-dialog v-model="isVisible" width="850px" class="rounded-2xl" align-center>
    <div v-if="material" class="flex flex-col md:flex-row gap-8 -mt-6">
      
      <div class="w-full md:w-1/2 bg-gray-50 rounded-xl overflow-hidden flex items-center justify-center border border-gray-100">
        <img v-if="material.type === 'BANNER'" :src="material.fileUrl" class="w-full h-auto max-h-[500px] object-contain" /> 
        <video v-else-if="material.type === 'VIDEO'" :src="material.fileUrl" controls class="w-full max-h-[500px]"></video> 
        <div v-else class="py-20 text-gray-400 flex flex-col items-center">
          <el-icon class="text-6xl mb-2"><Document /></el-icon>
          <p>Tài liệu văn bản</p> 
        </div>
      </div>

      <div class="w-full md:w-1/2 flex flex-col">
        <div class="mb-4">
          <el-tag size="small" type="primary" effect="dark" class="mb-2">{{ material.type }}</el-tag> 
          <h2 class="text-xl font-bold text-gray-900">{{ material.title }}</h2> 
          <p class="text-sm text-gray-500 mt-2">{{ material.description }}</p> 
        </div>

        <div v-if="material.contentText" class="flex-1 flex flex-col min-h-0">
          <div class="flex items-center justify-between mb-2">
            <span class="text-sm font-bold text-gray-700">Caption cá nhân hóa:</span>
            <el-button size="small" type="primary" link @click="copyContent">
              <el-icon class="mr-1"><CopyDocument /></el-icon> Copy Text
            </el-button>
          </div>
          <div class="bg-indigo-50/50 p-4 rounded-xl border border-indigo-100 text-sm text-gray-700 whitespace-pre-wrap overflow-y-auto max-h-[200px] scrollbar-thin">
            {{ processedContent }}
          </div>
        </div>

        <div class="mt-6 pt-4 border-t border-gray-100 flex flex-col gap-3">
          <el-button v-if="material.fileUrl" type="primary" size="large" class="w-full font-bold rounded-xl h-12" @click="downloadFile">
            <el-icon class="mr-2"><Download /></el-icon> TẢI TÀI NGUYÊN GỐC
          </el-button> 

          <div class="grid grid-cols-3 gap-2">
            <el-tooltip content="Sao chép link tải tài nguyên">
              <el-button @click="handleShare('resource')" plain class="rounded-lg">Link File</el-button>
            </el-tooltip>
            <el-tooltip content="Sao chép link bài viết">
              <el-button @click="handleShare('content')" plain class="rounded-lg">Link Text</el-button>
            </el-tooltip>
            <el-tooltip content="Link tổng hợp cả file và text">
              <el-button @click="handleShare('all')" type="success" plain class="rounded-lg">Share All</el-button>
            </el-tooltip>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { ElMessage } from 'element-plus'; 
import { Document, Download, CopyDocument } from '@element-plus/icons-vue';
import { useMktMaterialStore } from '../../stores/mkt_material.store';
import type { MktMaterial } from '../../types/mkt_material.type';

const props = defineProps<{
  modelValue: boolean;
  material: MktMaterial | null; 
}>();

const emit = defineEmits(['update:modelValue']);
const store = useMktMaterialStore();

const isVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val) 
});

const processedContent = computed(() => {
  if (!props.material?.contentText) return '';
  const user = store.currentUserInfo;
  return props.material.contentText
    .replace(/{{fullName}}/g, user.fullName)
    .replace(/{{phone}}/g, user.phone)
    .replace(/{{affiliateCode}}/g, user.affiliateCode);
});

const copyContent = async () => {
  try {
    await navigator.clipboard.writeText(processedContent.value); 
    ElMessage.success('Đã copy nội dung cá nhân hóa!');
  } catch (err) {
    ElMessage.error('Lỗi khi copy!'); 
  }
};

const downloadFile = () => {
  if (props.material?.fileUrl) {
    window.open(props.material.fileUrl, '_blank'); 
  }
};
const handleShare = (shareType: 'resource' | 'content' | 'all') => {
  const baseUrl = window.location.origin;
  const materialId = props.material?.id;
  const affiliateId = store.currentUserInfo.affiliateCode; // Đây đã là string
  let shareLink = '';

  switch (shareType) {
    case 'resource':
      shareLink = props.material?.fileUrl || '';
      break;
    case 'content':
      // Sử dụng đường dẫn khớp với prefix của module
      shareLink = `${baseUrl}/affiliates/mkt-materials/${materialId}/details?ref=${affiliateId}`;
      break;
    case 'all':
      shareLink = `${baseUrl}/affiliates/mkt-materials/${materialId}/details?full=true&ref=${affiliateId}`;
      break;
  }

  navigator.clipboard.writeText(shareLink);
  ElMessage.success('Đã copy link chia sẻ!');
};
</script>