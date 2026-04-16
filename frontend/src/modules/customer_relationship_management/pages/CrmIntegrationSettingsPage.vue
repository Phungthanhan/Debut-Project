<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50" v-loading="store.isLoading">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-2">
          <span>🔌</span> Cấu hình Tích hợp
        </h1>
        <p class="text-slate-500 font-medium mt-1">Kết nối hệ thống CRM với các đối tác gửi tin nhắn thứ 3.</p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      
      <div class="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden flex flex-col">
        <div class="p-5 border-b border-slate-100 bg-blue-50/50 flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-blue-600 rounded-xl flex items-center justify-center text-white text-xl shadow-md shadow-blue-200">
              📧
            </div>
            <div>
              <h3 class="font-black text-slate-800 text-lg leading-tight">Brevo (Sendinblue)</h3>
              <p class="text-xs font-medium text-slate-500 mt-0.5">Dịch vụ gửi Email Marketing</p>
            </div>
          </div>
          <el-tag type="success" effect="dark" class="!rounded-md !font-bold !border-none">Đã kích hoạt</el-tag>
        </div>
        
        <div class="p-6 flex-1 flex flex-col gap-4">
          <el-alert type="info" :closable="false" class="!bg-blue-50 !text-blue-700 !rounded-xl !border !border-blue-100 mb-2">
            <strong>Lưu ý:</strong> Cần sử dụng API Key v3 từ màn hình Settings của Brevo.
          </el-alert>

          <div>
            <label class="font-bold text-slate-700 block mb-2 text-sm">Brevo API Key v3</label>
            <el-input 
              v-model="store.configs.BREVO_API_KEY" 
              placeholder="xkeysib-xxxxxxxxxxxxxxxxx-xxxxxxxxxx" 
              show-password
              class="!rounded-xl !h-12 text-lg font-mono"
            >
              <template #prefix><i class="el-icon-key text-slate-400"></i></template>
            </el-input>
          </div>
        </div>

        <div class="p-5 bg-slate-50 border-t border-slate-100 flex justify-end gap-3">
          <el-button 
            type="warning" plain 
            @click="store.testBrevoAction(store.configs.BREVO_API_KEY)" 
            :loading="store.isTestingBrevo"
            class="!rounded-xl font-bold !h-11 shadow-sm"
          >
            ⚡ Test Kết Nối
          </el-button>
          
          <el-button 
            type="primary" 
            @click="store.saveConfigAction('BREVO_API_KEY', store.configs.BREVO_API_KEY)" 
            :loading="store.isSaving['BREVO_API_KEY']"
            class="!rounded-xl !bg-slate-800 !border-none font-bold !h-11 px-6 shadow-md"
          >
            💾 Lưu Cấu Hình
          </el-button>
        </div>
      </div>

      <div class="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden flex flex-col">
        <div class="p-5 border-b border-slate-100 bg-indigo-50/50 flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-indigo-600 rounded-xl flex items-center justify-center text-white text-xl shadow-md shadow-indigo-200">
              💬
            </div>
            <div>
              <h3 class="font-black text-slate-800 text-lg leading-tight">Zalo Official Account</h3>
              <p class="text-xs font-medium text-slate-500 mt-0.5">Gửi tin nhắn ZNS chăm sóc khách hàng</p>
            </div>
          </div>
          <el-tag type="success" effect="dark" class="!rounded-md !font-bold !border-none">Đã kích hoạt</el-tag>
        </div>
        
        <div class="p-6 flex-1 flex flex-col gap-4">
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="font-bold text-slate-700 block mb-2 text-sm">Zalo App ID</label>
              <el-input 
                v-model="store.configs.ZALO_APP_ID" 
                placeholder="Nhập App ID" 
                class="!rounded-xl !h-12 font-mono"
              />
            </div>
            <div>
              <label class="font-bold text-slate-700 block mb-2 text-sm">Zalo OA ID</label>
              <el-input 
                v-model="store.configs.ZALO_OA_ID" 
                placeholder="Nhập OA ID" 
                class="!rounded-xl !h-12 font-mono"
              />
            </div>
          </div>

          <div>
            <label class="font-bold text-slate-700 block mb-2 text-sm">Secret Key</label>
            <el-input 
              v-model="store.configs.ZALO_SECRET_KEY" 
              placeholder="Mã bí mật ứng dụng" 
              show-password
              class="!rounded-xl !h-12 font-mono"
            >
              <template #prefix><i class="el-icon-lock text-slate-400"></i></template>
            </el-input>
          </div>
          
          <p class="text-[11px] text-slate-400 font-medium">Lưu ý: Token Zalo sẽ được tự động refresh ngầm định thông qua Cronjob của hệ thống dựa trên App ID và Secret Key.</p>
        </div>

        <div class="p-5 bg-slate-50 border-t border-slate-100 flex justify-end gap-3">
          <el-button 
            type="primary" 
            @click="saveZaloConfig" 
            :loading="store.isSaving['ZALO_APP_ID']"
            class="!rounded-xl !bg-slate-800 !border-none font-bold !h-11 px-6 shadow-md"
          >
            💾 Lưu Cấu Hình Zalo
          </el-button>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useCrmIntegrationStore } from '../stores/crm-integration.store';

const store = useCrmIntegrationStore();

onMounted(() => {
  store.fetchAllConfigs();
});

// Gộp việc lưu 3 key của Zalo vào 1 hàm bấm nút cho lẹ
const saveZaloConfig = async () => {
  await store.saveConfigAction('ZALO_APP_ID', store.configs.ZALO_APP_ID);
  await store.saveConfigAction('ZALO_SECRET_KEY', store.configs.ZALO_SECRET_KEY);
  await store.saveConfigAction('ZALO_OA_ID', store.configs.ZALO_OA_ID);
};
</script>