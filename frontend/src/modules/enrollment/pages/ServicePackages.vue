<!-- frontend/src/modules/enrollment/pages/ServicePackages.vue -->
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useEnrollmentStore } from '../store';
import CompanyHeader from '../components/CompanyHeader.vue';
import FilterSidebar from '../components/FilterSidebar.vue';
import ServiceCard from '../components/ServiceCard.vue';
import BookingWizard from '../components/BookingWizard.vue';
import type { Package } from '../models';

const store = useEnrollmentStore();
const isBookingOpen = ref(false);
const selectedPackage = ref<Package | null>(null);

onMounted(() => {
  store.fetchPackages();
});

const openWizard = (pkg: Package) => {
  selectedPackage.value = pkg;
  isBookingOpen.value = true;
};

const closeWizard = () => {
  isBookingOpen.value = false;
  selectedPackage.value = null;
};
</script>

<template>
  <div class="min-h-screen bg-background font-sans pb-20">
    
    <CompanyHeader />

    <div class="container mx-auto px-4">
      <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        
        <div class="lg:col-span-3 hidden lg:block">
          <FilterSidebar />
        </div>

        <div class="lg:col-span-9">
          
          <div class="flex items-center justify-between mb-6">
            <div>
              <h2 class="text-2xl font-bold text-foreground">Dịch vụ nổi bật</h2>
              <p class="text-sm text-muted-foreground mt-1">Chọn gói phù hợp để bắt đầu hành trình của bạn</p>
            </div>
            </div>

          <div v-if="store.isLoading" class="grid gap-6">
            <div v-for="i in 3" :key="i" class="h-48 bg-muted rounded-xl animate-pulse"></div>
          </div>

          <div v-else-if="store.filteredPackages.length === 0" class="text-center py-20 bg-card border border-dashed border-border rounded-xl">
            <p class="text-muted-foreground">Không tìm thấy dịch vụ nào phù hợp với bộ lọc.</p>
            <button @click="store.setFilter('all')" class="mt-4 text-primary font-medium hover:underline">Xem tất cả</button>
          </div>

          <div v-else class="grid gap-6">
            <ServiceCard 
              v-for="pkg in store.filteredPackages" 
              :key="pkg.id" 
              :pkg="pkg"
              @book="openWizard"
            />
          </div>

        </div>
      </div>
    </div>

    <BookingWizard 
      v-if="isBookingOpen"
      :isOpen="isBookingOpen"
      :pkg="selectedPackage"
      @close="closeWizard"
    />

  </div>
</template>