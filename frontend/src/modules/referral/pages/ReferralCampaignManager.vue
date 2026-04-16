<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800">Cấu hình Chiến dịch Referral</h1>
      <p class="text-sm text-gray-500 mt-1">Quản lý các đợt phát thưởng và luật tính hoa hồng cho hệ thống.</p>
    </div>

    <div class="grid grid-cols-12 gap-6">
      
      <div class="col-span-12 lg:col-span-4">
        <CampaignList @select="handleSelectCampaign" />
      </div>

      <div class="col-span-12 lg:col-span-8">
        <RuleConfig :campaign="selectedCampaign" />
      </div>
      
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import CampaignList from '../components/CampaignList.vue';
import RuleConfig from '../components/RuleConfig.vue';

// State chứa chiến dịch đang được user click chọn ở Component con (CampaignList)
const selectedCampaign = ref<any>(null);

// Hàm hứng sự kiện khi user click vào 1 chiến dịch
const handleSelectCampaign = (camp: any) => {
  selectedCampaign.value = camp;
};
</script>