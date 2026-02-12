<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscStore } from '../../stores/disc.store';
import { Back } from '@element-plus/icons-vue';

// Import các Tab con
import GeneralTab from '../components/GeneralTab.vue';
import QuestionTab from '../components/QuestionTab.vue';
import ScoringTab from '../components/ScoringTab.vue';
import SettingTab from '../components/SettingTab.vue';
import StatsTab from '../components/StatsTab.vue';

// Init
const route = useRoute();
const router = useRouter();
const discStore = useDiscStore();

const activeTab = ref('general');
const templateId = computed(() => route.params.id as string);
const isCreateMode = computed(() => templateId.value === 'create');

const loadData = async () => {
  if (!isCreateMode.value) {
    // Nếu là chế độ Edit -> Load dữ liệu vào Store
    await discStore.fetchTemplateDetail(Number(templateId.value));
  } else {
    // Nếu là Create -> Reset Store
    discStore.resetState();
  }
};

onMounted(() => {
  loadData();
});

// Lifecycle
watch(templateId, async (newId, oldId) => {
  if (newId !== oldId) {
    await loadData(); // Load lại dữ liệu mới ngay lập tức
  }
});

onUnmounted(() => {
  discStore.resetState(); 
});

const goBack = () => router.push('/admin/disc/templates');
</script>

<template>
  <div class="page">
    <div class="container mx-auto">
      
      <div class="flex items-center gap-4 mb-4">
        <el-button circle :icon="Back" @click="goBack" />
        <div>
          <h1 class="text-xl font-bold">
            {{ isCreateMode ? 'Tạo bài Test mới' : `Cập nhật: ${discStore.currentTemplate?.title || '...'}` }}
          </h1>
        </div>
      </div>

      <div class="ui-card min-h-[600px]">
        <el-tabs v-model="activeTab" class="demo-tabs">
          
          <el-tab-pane label="Thông tin chung" name="general">
            <GeneralTab :is-create="isCreateMode" @saved="(id : number) => router.replace(`/admin/disc/templates/${id}`)" />
          </el-tab-pane>

          <el-tab-pane label="Soạn câu hỏi" name="questions" :disabled="isCreateMode">
            <QuestionTab v-if="!isCreateMode" />
          </el-tab-pane>

          <el-tab-pane label="Cấu hình điểm" name="scoring" :disabled="isCreateMode">
            <ScoringTab v-if="!isCreateMode" />
          </el-tab-pane>

          <el-tab-pane label="Cài đặt & Chia sẻ" name="settings" :disabled="isCreateMode">
            <SettingTab v-if="!isCreateMode" />
          </el-tab-pane>

          <el-tab-pane label="Thống kê & Preview" name="stats" :disabled="isCreateMode">
            <StatsTab v-if="!isCreateMode" />
          </el-tab-pane>

        </el-tabs>
      </div>

    </div>
  </div>
</template>