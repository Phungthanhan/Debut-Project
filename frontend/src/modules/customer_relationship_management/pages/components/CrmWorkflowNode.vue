<template>
  <div class="flex flex-col items-center">
    
    <div 
      class="w-72 bg-white rounded-2xl border border-slate-200 shadow-sm hover:shadow-md hover:border-indigo-400 transition-all cursor-pointer relative group p-4"
      @click="$emit('edit-node', node)"
    >
      <div class="flex items-center gap-3">
        <div class="w-10 h-10 rounded-xl flex items-center justify-center shrink-0" :class="nodeConfig.bgClass">
          <span class="text-xl">{{ nodeConfig.icon }}</span>
        </div>
        <div>
          <h4 class="font-bold text-slate-800 text-sm">{{ nodeConfig.title }}</h4>
          <p class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">{{ getSummary(node) }}</p>
        </div>
      </div>
      
      <el-button 
        v-if="node.nodeType !== 'TRIGGER'" 
        type="danger" text circle size="small" 
        class="absolute -top-2 -right-2 opacity-0 group-hover:opacity-100 bg-white shadow-sm border border-rose-100"
        @click.stop="$emit('delete-node', parentNode, isFalseBranch)"
      >
        ✖
      </el-button>
    </div>

    <div v-if="node.nodeType !== 'CONDITION'" class="flex flex-col items-center">
      <div class="w-px h-6 bg-slate-300"></div>
      
      <el-dropdown trigger="click" @command="(type: string) => $emit('add-node', node, type, false)">
        <div class="w-6 h-6 rounded-full bg-white border border-slate-300 text-slate-500 flex items-center justify-center cursor-pointer hover:bg-indigo-50 hover:border-indigo-400 hover:text-indigo-600 z-10">
          +
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="ACTION_SEND_EMAIL">📧 Gửi Email</el-dropdown-item>
            <el-dropdown-item command="ACTION_SEND_ZALO">💬 Gửi Zalo ZNS</el-dropdown-item>
            <el-dropdown-item command="DELAY">⏳ Trờ đợi (Delay)</el-dropdown-item>
            <el-dropdown-item command="CONDITION">🔀 Điều kiện (Rẽ nhánh)</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      
      <div class="w-px h-6 bg-slate-300" v-if="node.next"></div>

      <CrmWorkflowNode 
        v-if="node.next" 
        :node="node.next" 
        :parent-node="node" 
        :is-false-branch="false"
        @add-node="(p, t, isFalse) => $emit('add-node', p, t, isFalse)"
        @edit-node="(n) => $emit('edit-node', n)"
        @delete-node="(p, isFalse) => $emit('delete-node', p, isFalse)"
      />
    </div>

    <div v-if="node.nodeType === 'CONDITION'" class="flex flex-col items-center w-full">
      <div class="w-px h-6 bg-slate-300"></div>
      
      <div class="flex items-start justify-center relative w-[500px]">
        <div class="absolute top-0 w-[250px] border-t border-slate-300"></div>

        <div class="flex-1 flex flex-col items-center relative pt-4">
          <div class="absolute top-0 w-px h-4 bg-slate-300"></div>
          <span class="text-[10px] font-black text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded border border-emerald-200 mb-2 z-10">CÓ (TRUE)</span>
          
          <el-dropdown trigger="click" @command="(type: string) => $emit('add-node', node, type, false)" v-if="!node.next">
             <div class="w-6 h-6 rounded-full bg-white border border-slate-300 text-slate-500 flex items-center justify-center cursor-pointer hover:bg-indigo-50 hover:border-indigo-400">
              +
            </div>
             <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="ACTION_SEND_EMAIL">📧 Gửi Email</el-dropdown-item>
                  <el-dropdown-item command="DELAY">⏳ Đợi</el-dropdown-item>
                </el-dropdown-menu>
             </template>
          </el-dropdown>

          <CrmWorkflowNode 
            v-if="node.next" :node="node.next" :parent-node="node" :is-false-branch="false"
            @add-node="(p, t, isFalse) => $emit('add-node', p, t, isFalse)"
            @edit-node="(n) => $emit('edit-node', n)"
            @delete-node="(p, isFalse) => $emit('delete-node', p, isFalse)"
          />
        </div>

        <div class="flex-1 flex flex-col items-center relative pt-4">
          <div class="absolute top-0 w-px h-4 bg-slate-300"></div>
          <span class="text-[10px] font-black text-rose-600 bg-rose-50 px-2 py-0.5 rounded border border-rose-200 mb-2 z-10">KHÔNG (FALSE)</span>
          
          <el-dropdown trigger="click" @command="(type: string) => $emit('add-node', node, type, true)" v-if="!node.falseNext">
             <div class="w-6 h-6 rounded-full bg-white border border-slate-300 text-slate-500 flex items-center justify-center cursor-pointer hover:bg-indigo-50 hover:border-indigo-400">
              +
            </div>
             <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="ACTION_SEND_EMAIL">📧 Gửi Email</el-dropdown-item>
                  <el-dropdown-item command="DELAY">⏳ Đợi</el-dropdown-item>
                </el-dropdown-menu>
             </template>
          </el-dropdown>

          <CrmWorkflowNode 
            v-if="node.falseNext" :node="node.falseNext" :parent-node="node" :is-false-branch="true"
            @add-node="(p, t, isFalse) => $emit('add-node', p, t, isFalse)"
            @edit-node="(n) => $emit('edit-node', n)"
            @delete-node="(p, isFalse) => $emit('delete-node', p, isFalse)"
          />
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { TreeNode } from '../../stores/crm-workflow.store';

const props = defineProps<{
  node: TreeNode;
  parentNode?: TreeNode;
  isFalseBranch?: boolean;
}>();

const emit = defineEmits<{
  (e: 'add-node', parentNode: TreeNode, type: string, isFalseBranch: boolean): void;
  (e: 'edit-node', node: TreeNode): void;
  (e: 'delete-node', parentNode: TreeNode | undefined, isFalseBranch: boolean | undefined): void;
}>();

// Ánh xạ UI cho từng loại Node
const nodeConfig = computed(() => {
  switch (props.node.nodeType) {
    case 'TRIGGER': return { title: 'Bắt đầu Kịch bản', icon: '⚡', bgClass: 'bg-amber-100 text-amber-600' };
    case 'ACTION_SEND_EMAIL': return { title: 'Gửi Email', icon: '📧', bgClass: 'bg-blue-100 text-blue-600' };
    case 'ACTION_SEND_ZALO': return { title: 'Gửi Zalo ZNS', icon: '💬', bgClass: 'bg-indigo-100 text-indigo-600' };
    case 'DELAY': return { title: 'Thời gian trễ', icon: '⏳', bgClass: 'bg-slate-100 text-slate-600' };
    case 'CONDITION': return { title: 'Điều kiện rẽ nhánh', icon: '🔀', bgClass: 'bg-purple-100 text-purple-600' };
    default: return { title: 'Hành động', icon: '⚙️', bgClass: 'bg-gray-100 text-gray-600' };
  }
});

// Tạo dòng chữ tóm tắt hiển thị trên Card
const getSummary = (n: TreeNode) => {
  if (n.nodeType === 'DELAY') {
    // 🌟 SỬA ĐOẠN NÀY ĐỂ HIỂN THỊ ICON KHIÊN AN TOÀN
    const unitStr = n.configJson.unit === 'MINUTES' ? 'phút' : (n.configJson.unit === 'HOURS' ? 'giờ' : 'ngày');
    const safeModeIcon = n.configJson.workingHoursOnly ? ' 🛡️ (Giờ HC)' : '';
    return `Chờ ${n.configJson.duration || 0} ${unitStr}${safeModeIcon}`;
  }
  if (n.nodeType === 'ACTION_SEND_EMAIL') return `Template ID: ${n.configJson.templateId || 'Chưa chọn'}`;
  
  if (n.nodeType === 'CONDITION') {
    const type = n.configJson.conditionType;
    if (type === 'IN_SEGMENT') return `Nằm trong Phân khúc ID: ${n.configJson.segmentId || '?'}`;
    if (type === 'EXPECTED_REVENUE') {
      const op = n.configJson.operator === 'GTE' ? '>=' : '<';
      const amt = n.configJson.amount ? (n.configJson.amount / 1000000) + ' Triệu' : '0';
      return `Doanh thu ${op} ${amt}`;
    }
    if (type === 'EMAIL_OPENED' || type === 'EMAIL_CLICKED') return 'Check Hành vi Email';
    if (type === 'ZALO_READ') return 'Check Hành vi Zalo';
    return 'Chưa cấu hình tiêu chí';
  }
  
  if (n.nodeType === 'TRIGGER') return 'Khách hàng lọt vào phễu';
  return 'Chưa cấu hình';
};
</script>