<template>
  <div class="h-[calc(100vh-60px)] flex flex-col bg-slate-50/50 overflow-hidden relative">
    
    <div class="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between shrink-0 shadow-sm z-20">
      <div class="flex items-center gap-4">
        <el-button circle plain @click="$router.push({ name: 'CrmCampaignManager' })">
          <i class="el-icon-back">⬅</i>
        </el-button>
        <el-input v-model="store.campaignInfo.name" class="!w-64 !text-lg font-bold border-none shadow-none focus:ring-0" placeholder="Tên chiến dịch..." />
      </div>
      
      <div class="flex gap-3 items-center">
        <el-button @click="isCampaignSettingVisible = true" class="!rounded-xl font-bold !h-10" icon="el-icon-setting">
          Cấu hình Kịch bản
        </el-button>
        <el-button @click="store.fetchCampaignDetail(String($route.params.id))" class="!rounded-xl font-bold !h-10">Khôi phục</el-button>
        <el-button type="primary" @click="handleSave" :loading="store.isSaving" class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-6 shadow-md shadow-slate-300">
          💾 Lưu Kịch Bản
        </el-button>
      </div>
    </div>

    <div class="flex-1 overflow-auto p-10 bg-[url('https://transparenttextures.com/patterns/grid-me.png')] relative">
      <div class="min-w-max flex justify-center pb-32">
        <CrmWorkflowNode 
          v-if="store.rootNode" 
          :node="store.rootNode"
          @add-node="handleAddNode"
          @edit-node="handleEditNode"
          @delete-node="handleDeleteNode"
        />
      </div>
    </div>

    <el-drawer v-model="isDrawerVisible" :title="`Cấu hình: ${drawerTitle}`" size="400px" class="!rounded-l-3xl">
      <div v-if="selectedNode" class="flex flex-col gap-6">
        
        <div v-if="selectedNode.nodeType === 'ACTION_SEND_EMAIL'">
          <label class="font-bold text-slate-800 block mb-2">Chọn Mẫu Email (Từ Brevo)</label>
          <el-select v-model="selectedNode.configJson.templateId" class="w-full" placeholder="Chọn mẫu..." filterable>
            <el-option v-for="tpl in store.masterData.emailTemplates" :key="tpl.id" :label="tpl.name" :value="tpl.id" />
          </el-select>
        </div>

        <div v-if="selectedNode.nodeType === 'ACTION_SEND_ZALO'">
          <label class="font-bold text-slate-800 block mb-2">Chọn Mẫu Zalo ZNS</label>
          <el-select v-model="selectedNode.configJson.templateId" class="w-full" placeholder="Chọn mẫu..." filterable>
            <el-option v-for="tpl in store.masterData.zaloTemplates" :key="tpl.id" :label="tpl.name" :value="tpl.id" />
          </el-select>
        </div>

        <div v-if="selectedNode.nodeType === 'DELAY'">
          <label class="font-bold text-slate-800 block mb-2">Đợi trong bao lâu?</label>
          <div class="flex gap-2">
            <el-input-number v-model="selectedNode.configJson.duration" :min="1" class="flex-1" />
            <el-select v-model="selectedNode.configJson.unit" class="w-32">
              <el-option label="Phút" value="MINUTES" />
              <el-option label="Giờ" value="HOURS" />
              <el-option label="Ngày" value="DAYS" />
            </el-select>
          </div>
        </div>

        <div v-if="selectedNode.nodeType === 'CONDITION'">
          <label class="font-bold text-slate-800 block mb-2">Kiểm tra hành vi (Rẽ nhánh)</label>
          <el-select v-model="selectedNode.configJson.conditionType" class="w-full mb-3" placeholder="Chọn loại điều kiện...">
            <el-option label="Đã Mở Email trước đó" value="EMAIL_OPENED" />
            <el-option label="Đã Click Link trong Email" value="EMAIL_CLICKED" />
            <el-option label="Đã Đọc Zalo trước đó" value="ZALO_READ" />
          </el-select>
          <p class="text-xs text-slate-500 italic">Hệ thống sẽ kiểm tra xem khách hàng có thực hiện hành vi này ở bước ngay trước đó không.</p>
        </div>

      </div>
      <template #footer>
        <el-button type="primary" class="w-full !rounded-xl !h-12 font-bold" @click="isDrawerVisible = false">Xong</el-button>
      </template>
    </el-drawer>

    <el-drawer v-model="isCampaignSettingVisible" title="⚙️ Cấu hình Kịch bản" size="450px" class="!rounded-l-3xl">
      <div class="flex flex-col gap-6">
        
        <div>
          <label class="font-bold text-slate-800 block mb-1">Mô tả chiến dịch</label>
          <el-input type="textarea" v-model="store.campaignInfo.description" rows="3" placeholder="Ghi chú mục đích của chiến dịch này..." />
        </div>

        <div class="bg-indigo-50/50 p-4 rounded-xl border border-indigo-100">
          <label class="font-bold text-indigo-900 block mb-1">▶️ Phân khúc Bắt đầu (Trigger)</label>
          <p class="text-xs text-indigo-600 mb-3">Khách hàng lọt vào phân khúc này sẽ tự động được chạy Kịch bản.</p>
          <el-select v-model="store.campaignInfo.triggerCondition" class="w-full" placeholder="Chọn Phân khúc để bắt đầu..." filterable>
            <el-option v-for="seg in store.masterData.segments" :key="seg.id" :label="seg.name" :value="String(seg.id)" />
          </el-select>
        </div>

        <div class="bg-rose-50/50 p-4 rounded-xl border border-rose-100">
          <label class="font-bold text-rose-900 block mb-1">🛑 Điều kiện Dừng sớm (Exit Goal)</label>
          <p class="text-xs text-rose-600 mb-3">Tự động <b>HỦY</b> kịch bản nếu khách lọt vào phân khúc này (Chống Spam).</p>
          <el-select v-model="store.campaignInfo.exitSegmentId" class="w-full" placeholder="Chọn Phân khúc để dừng..." filterable clearable>
            <el-option v-for="seg in store.masterData.segments" :key="seg.id" :label="seg.name" :value="seg.id" />
          </el-select>
        </div>

      </div>
      <template #footer>
        <el-button type="primary" class="w-full !rounded-xl !h-12 font-bold" @click="isCampaignSettingVisible = false">Đóng</el-button>
      </template>
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useCrmWorkflowStore, type TreeNode } from '../stores/crm-workflow.store';
import CrmWorkflowNode from './components/CrmWorkflowNode.vue';

const route = useRoute();
const store = useCrmWorkflowStore();

const isDrawerVisible = ref(false);
const isCampaignSettingVisible = ref(false); // 🌟 Thêm state cho Drawer cấu hình
const selectedNode = ref<TreeNode | null>(null);

const drawerTitle = computed(() => {
  if (!selectedNode.value) return '';
  const type = selectedNode.value.nodeType;
  if (type === 'DELAY') return 'Trễ thời gian';
  if (type === 'CONDITION') return 'Rẽ nhánh Hành vi';
  return 'Gửi Thông báo';
});

onMounted(() => {
  store.fetchMasterData(); // 🌟 Gọi tải danh sách Segments/Templates
  const id = String(route.params.id);
  store.fetchCampaignDetail(id);
});

const handleAddNode = (parentNode: TreeNode, nodeType: string, isFalseBranch: boolean) => {
  const type = nodeType as TreeNode['nodeType'];
  const newNode = store.createEmptyNode(type);
  if (isFalseBranch) {
    newNode.falseNext = parentNode.falseNext;
    parentNode.falseNext = newNode;
  } else {
    newNode.next = parentNode.next;
    parentNode.next = newNode;
  }
  handleEditNode(newNode);
};

const handleEditNode = (node: TreeNode) => {
  if (node.nodeType === 'TRIGGER') {
    // 🌟 Click vào Node Trigger sẽ mở Drawer cấu hình Campaign
    isCampaignSettingVisible.value = true;
    return;
  }
  selectedNode.value = node;
  isDrawerVisible.value = true;
};

const handleDeleteNode = (parentNode: TreeNode | undefined, isFalseBranch: boolean | undefined) => {
  if (!parentNode) return;
  if (isFalseBranch && parentNode.falseNext) {
    parentNode.falseNext = parentNode.falseNext.next;
  } else if (!isFalseBranch && parentNode.next) {
    parentNode.next = parentNode.next.next;
  }
};

const handleSave = async () => {
  const id = String(route.params.id);
  await store.saveWorkflowAction(id === 'new' ? 'new' : parseInt(id));
};
</script>