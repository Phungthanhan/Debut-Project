<template>
  <div class="p-4 md:p-8 max-w-7xl mx-auto min-h-screen">
    
    <div class="mb-8 text-center md:text-left">
      <h1 class="text-3xl font-black text-gray-900 tracking-tight">Kho Tư Liệu Marketing 🚀</h1>
      <p class="text-gray-500 mt-2">Toàn bộ Banner, Video, Content mẫu chọn lọc được cập nhật liên tục tại đây.</p>
    </div>

    <MktLockedState v-if="store.isLocked" />

    <div v-else>
      <MktFilterTabs v-model="currentFilter" @update:modelValue="handleFilterChange" class="mb-8" />

      <div v-if="store.loading && store.materials.length === 0" class="py-20 text-center text-gray-400 flex flex-col items-center">
        <el-icon class="is-loading text-4xl mb-4 text-indigo-500"><Loading /></el-icon>
        <p>Đang tải dữ liệu...</p>
      </div>

      <div v-else-if="store.materials.length === 0" class="py-20 text-center">
        <el-empty description="Hiện tại chưa có tài nguyên nào." />
      </div>

      <div v-else class="columns-1 sm:columns-2 md:columns-3 lg:columns-4 gap-6">
        <MktMasonryCard 
          v-for="item in store.materials" 
          :key="item.id" 
          :material="item"
          @click="openDetailModal"
        />
      </div>

      <div v-if="hasMore" class="mt-12 text-center">
        <el-button round size="large" @click="loadMore" :loading="store.loading" class="px-8 font-semibold">
          Xem thêm tài liệu
        </el-button>
      </div>
    </div>

    <MktDetailModal 
      v-model="showDetailModal" 
      :material="selectedMaterial" 
    />
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useMktMaterialStore } from '../stores/mkt_material.store';
import type { MktMaterial } from '../types/mkt_material.type';

// Components
import MktFilterTabs from '../components/affiliate/MktFilterTabs.vue';
import MktMasonryCard from '../components/affiliate/MktMasonryCard.vue';
import MktDetailModal from '../components/affiliate/MktDetailModal.vue';
import MktLockedState from '../components/affiliate/MktLockedState.vue';
import { Loading } from '@element-plus/icons-vue';

const store = useMktMaterialStore();

const currentFilter = ref('ALL');
const currentPage = ref(0);
const pageSize = 20;

const showDetailModal = ref(false);
const selectedMaterial = ref<MktMaterial | null>(null);

// Kiem tra con data de load hay khong
const hasMore = computed(() => store.materials.length < store.total);

const loadData = async (isLoadMore = false) => {
  const typeParam = currentFilter.value === 'ALL' ? undefined : currentFilter.value;
  
  if (!isLoadMore) {
    currentPage.value = 0;
    // Nu ch mun load li t u, ta s clear danh sách trc t trong store (tuỳ logic ca bn)
  }
  
  await store.fetchAffiliateMaterials(currentPage.value, pageSize, typeParam);
};

const handleFilterChange = (newVal: string) => {
  currentFilter.value = newVal;
  loadData(false);
};

const loadMore = () => {
  currentPage.value += 1;
  // Gi fetch d liu trang tip theo và append vào store (b cn update store cho load more nu cn thi)
  loadData(true); 
};

const openDetailModal = (material: MktMaterial) => {
  selectedMaterial.value = material;
  showDetailModal.value = true;
};

onMounted(() => {
  loadData();
});
</script>