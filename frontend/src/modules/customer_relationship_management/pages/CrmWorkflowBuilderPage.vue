<template>
  <div class="h-[calc(100vh-60px)] flex flex-col bg-slate-50/50 overflow-hidden relative">
    
    <div class="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between shrink-0 shadow-sm z-20">
      <div class="flex items-center gap-4">
        <el-button circle plain @click="$router.push({ name: 'CrmCampaignManager' })">
          <i class="el-icon-back">⬅</i>
        </el-button>
        <el-input v-model="store.campaignInfo.name" class="!w-64 !text-lg font-bold border-none shadow-none focus:ring-0" placeholder="Tên chiến dịch..." />
        <el-tag :type="store.campaignInfo.isActive ? 'success' : 'info'" effect="dark" class="!font-black !rounded-md ml-2">
          {{ store.campaignInfo.isActive ? '🟢 ĐANG CHẠY' : '⚪ BẢN NHÁP' }}
        </el-tag>
      </div>
      
      <div class="flex gap-3 items-center">
        <el-button @click="isCampaignSettingVisible = true" class="!rounded-xl font-bold !h-10" icon="el-icon-setting">
          Cấu hình Kịch bản
        </el-button>
        <el-button @click="handleSaveDraft" :loading="store.isSaving" class="!rounded-xl font-bold !h-10">
          💾 Lưu Nháp
        </el-button>
        <el-button type="success" @click="handleSaveAndPublish" :loading="store.isSaving" class="!rounded-xl !bg-emerald-600 !border-none font-bold !h-10 px-6 shadow-md shadow-emerald-200">
          🚀 LƯU & KÍCH HOẠT
        </el-button>
      </div>
    </div>

    <div class="flex-1 relative bg-slate-50/50">
      <VueFlow
        v-model="elements"
        :default-zoom="1"
        :min-zoom="0.2"
        :max-zoom="4"
        fit-view-on-init
      >
        <Background pattern-color="#cbd5e1" :gap="20" />
        <Controls position="top-left" />
        <MiniMap position="bottom-right" />

        <template #node-addNode="nodeProps">
          <Handle type="target" :position="Position.Top" class="opacity-0 pointer-events-none" />
          <el-dropdown trigger="click" @command="(cmd: string) => handleAddNode(nodeProps.data.rawNode, cmd, nodeProps.data.isFalse)">
            <div class="w-10 h-10 border-2 border-dashed border-slate-300 rounded-full bg-white/50 flex items-center justify-center hover:bg-indigo-50 hover:border-indigo-400 cursor-pointer text-slate-400 hover:text-indigo-600 transition-all shadow-sm backdrop-blur-sm">
              <span class="text-xl font-light mb-1">+</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="ACTION_SEND_EMAIL">📧 Gửi Email</el-dropdown-item>
                <el-dropdown-item command="ACTION_SEND_ZALO">💬 Gửi Zalo ZNS</el-dropdown-item>
                <el-dropdown-item command="DELAY">⏳ Trễ thời gian</el-dropdown-item>
                <el-dropdown-item command="CONDITION">🔀 Rẽ nhánh</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <Handle type="source" :position="Position.Bottom" class="opacity-0 pointer-events-none" />
        </template>

        <template #node-triggerNode="nodeProps">
           <div class="bg-amber-50 border-2 border-amber-200 p-3 rounded-xl shadow-md cursor-pointer hover:border-amber-400 hover:shadow-lg transition-all flex items-center gap-3 w-64" @click="handleEditNode(nodeProps.data.rawNode)">
             <div class="w-10 h-10 rounded-xl bg-amber-100 text-amber-600 flex items-center justify-center shrink-0"><span class="text-xl">⚡</span></div>
             <div class="flex flex-col">
                <span class="text-xs font-black text-amber-800 uppercase">Bắt đầu Kịch bản</span>
                <span class="text-[11px] text-amber-600 mt-0.5">Phân khúc ID: {{ nodeProps.data.rawNode.configJson.segmentId || store.campaignInfo.triggerCondition || 'Chưa chọn' }}</span>
             </div>
           </div>
           <Handle type="source" :position="Position.Bottom" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
        </template>

        <template #node-emailNode="nodeProps">
          <Handle type="target" :position="Position.Top" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
          <div class="flex w-fit relative group">
            <div class="w-64 bg-white rounded-xl border-2 border-transparent shadow-md hover:border-blue-400 hover:shadow-lg transition-all cursor-pointer relative" @click="handleEditNode(nodeProps.data.rawNode)">
              <div class="p-3 flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl bg-blue-100 text-blue-600 flex items-center justify-center shrink-0"><span class="text-xl">📧</span></div>
                <div class="flex flex-col">
                  <span class="text-xs font-bold text-slate-800">Gửi Email</span>
                  <span class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">Template ID: {{ nodeProps.data.rawNode.configJson.templateId || 'Chưa chọn' }}</span>
                </div>
              </div>
              <!-- <div v-if="nodeProps.data.stats" class="border-t border-slate-100 bg-slate-50/80 p-2 rounded-b-xl flex justify-between items-center text-[10px] font-bold text-slate-500">
                <div class="flex flex-col items-center w-1/3 border-r border-slate-200">
                  <span class="text-slate-400 font-normal">Đã gửi</span>
                  <span class="text-slate-700 text-xs">{{ nodeProps.data.stats.delivered }}</span>
                </div>
                <div class="flex flex-col items-center w-1/3 border-r border-slate-200">
                  <span class="text-slate-400 font-normal">Đã mở</span>
                  <span class="text-emerald-600 text-xs">{{ Math.round((nodeProps.data.stats.opened / nodeProps.data.stats.delivered) * 100) || 0 }}%</span>
                </div>
                <div class="flex flex-col items-center w-1/3">
                  <span class="text-slate-400 font-normal">Click</span>
                  <span class="text-blue-600 text-xs">{{ Math.round((nodeProps.data.stats.clicked / nodeProps.data.stats.opened) * 100) || 0 }}%</span>
                </div>
              </div> -->
            </div>
            <div class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-6 h-6 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto" @click.stop="handleDeleteNode(nodeProps.data.parentNode, nodeProps.data.isFalseBranch)" title="Xóa Node">
              <span class="text-xs font-black">✖</span>
            </div>
          </div>
          <Handle type="source" :position="Position.Bottom" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
        </template>

        <template #node-zaloNode="nodeProps">
          <Handle type="target" :position="Position.Top" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
          <div class="flex w-fit relative group">
            <div class="w-64 bg-white rounded-xl border-2 border-transparent shadow-md hover:border-indigo-400 hover:shadow-lg transition-all cursor-pointer relative" @click="handleEditNode(nodeProps.data.rawNode)">
              <div class="p-3 flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl bg-indigo-100 text-indigo-600 flex items-center justify-center shrink-0"><span class="text-xl">💬</span></div>
                <div class="flex flex-col">
                  <span class="text-xs font-bold text-slate-800">Gửi Zalo ZNS</span>
                  <span class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">Template ID: {{ nodeProps.data.rawNode.configJson.templateId || 'Chưa chọn' }}</span>
                </div>
              </div>
            </div>
            <div class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-6 h-6 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto" @click.stop="handleDeleteNode(nodeProps.data.parentNode, nodeProps.data.isFalseBranch)"><span class="text-xs font-black">✖</span></div>
          </div>
          <Handle type="source" :position="Position.Bottom" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
        </template>
        
        <template #node-delayNode="nodeProps">
           <Handle type="target" :position="Position.Top" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
           <div class="flex w-fit relative group">
             <div class="bg-white border-2 border-transparent p-3 rounded-xl shadow-md cursor-pointer hover:border-slate-400 hover:shadow-lg transition-all flex items-center gap-3 w-64" @click="handleEditNode(nodeProps.data.rawNode)">
               <div class="w-10 h-10 rounded-xl bg-slate-100 text-slate-600 flex items-center justify-center shrink-0"><span class="text-xl">⏳</span></div>
               <div class="flex flex-col">
                  <span class="text-xs font-bold text-slate-800">Trễ thời gian</span>
                  <span class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">
                    Đợi {{ nodeProps.data.rawNode.configJson.duration || 0 }} {{ nodeProps.data.rawNode.configJson.unit === 'HOURS' ? 'giờ' : (nodeProps.data.rawNode.configJson.unit === 'MINUTES' ? 'phút' : 'ngày') }}
                    <span v-if="nodeProps.data.rawNode.configJson.workingHoursOnly">🛡️</span>
                  </span>
               </div>
             </div>
             <div class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-6 h-6 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto" @click.stop="handleDeleteNode(nodeProps.data.parentNode, nodeProps.data.isFalseBranch)"><span class="text-xs font-black">✖</span></div>
           </div>
           <Handle type="source" :position="Position.Bottom" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
        </template>

        <template #node-conditionNode="nodeProps">
           <Handle type="target" :position="Position.Top" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
           <div class="flex w-fit relative group">
             <div class="bg-white border-2 border-transparent p-3 rounded-xl shadow-md cursor-pointer hover:border-purple-400 hover:shadow-lg transition-all flex items-center gap-3 w-64" @click="handleEditNode(nodeProps.data.rawNode)">
               <div class="w-10 h-10 rounded-xl bg-purple-100 text-purple-600 flex items-center justify-center shrink-0"><span class="text-xl">🔀</span></div>
               <div class="flex flex-col">
                  <span class="text-xs font-bold text-slate-800">Kiểm tra điều kiện</span>
                  <span class="text-[11px] text-slate-500 line-clamp-1 mt-0.5">{{ nodeProps.data.rawNode.configJson.conditionType || 'Chưa cấu hình tiêu chí' }}</span>
               </div>
             </div>
             <div class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-6 h-6 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto" @click.stop="handleDeleteNode(nodeProps.data.parentNode, nodeProps.data.isFalseBranch)"><span class="text-xs font-black">✖</span></div>
           </div>
           <Handle type="source" :position="Position.Bottom" class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white" />
        </template>
      </VueFlow>
    </div>

    <el-drawer v-model="isDrawerVisible" :title="`Cấu hình: ${drawerTitle}`" size="450px" class="!rounded-l-3xl">
      <div v-if="selectedNode" class="flex flex-col gap-6">
        
        <div v-if="selectedNode.nodeType === 'ACTION_SEND_EMAIL'">
          <label class="font-bold text-slate-800 block mb-2">1. Chọn Mẫu Email (Từ Brevo)</label>
          <div class="flex gap-2 mb-6">
            <el-select v-model="selectedNode.configJson.templateId" @change="handleTemplateSelect" class="flex-1" placeholder="Chọn mẫu Email..." filterable>
              <el-option v-for="tpl in store.masterData.emailTemplates" :key="tpl.id" :label="tpl.name" :value="tpl.id" />
            </el-select>
            <el-button plain type="info" :disabled="!selectedNode.configJson.templateId" class="!font-bold">👁️ Xem trước</el-button>
          </div>

          <div v-if="selectedNode.configJson.templateId" class="bg-slate-50 border border-slate-200 p-4 rounded-xl shadow-inner">
            <div class="flex items-center gap-2 mb-1">
              <label class="font-bold text-slate-800">2. Ghép nối dữ liệu cá nhân hóa</label>
              <el-tooltip content="Hệ thống tự động phát hiện các biến cần thiết từ mẫu Brevo" placement="top"><i class="el-icon-info text-slate-400"></i></el-tooltip>
            </div>
            <p class="text-xs text-slate-500 mb-4">Vui lòng chọn trường dữ liệu CRM tương ứng với từng biến.</p>

            <div v-if="currentTemplateParams.length > 0">
              <div class="flex items-center gap-2 mb-2 px-1">
                <div class="w-1/3 text-[10px] font-black text-slate-400 uppercase tracking-wider">Biến (Brevo)</div>
                <div class="w-2/3 text-[10px] font-black text-slate-400 uppercase tracking-wider">Giá trị truyền vào</div>
              </div>

              <div v-for="param in currentTemplateParams" :key="param" class="flex items-start gap-2 mb-4">
                <div class="w-1/3 mt-1 bg-white border border-slate-200 px-3 py-1.5 rounded-lg text-xs font-mono text-indigo-600 truncate shadow-sm" :title="param">{{ param }}</div>
                <div class="w-2/3 flex gap-2">
                  <el-input v-model="selectedNode.configJson.paramMapping[param]" type="textarea" autosize placeholder="VD: Nhập text hoặc chèn biến..." class="flex-1" />
                  <el-dropdown trigger="click" @command="(cmd: string) => insertVariable(param, cmd)">
                    <el-button type="primary" plain size="small" icon="el-icon-plus" title="Chèn biến CRM" class="!px-2 h-8" />
                    <template #dropdown>
                      <el-dropdown-menu>
                        <div class="px-3 py-1 text-xs font-bold text-slate-400 bg-slate-50 uppercase tracking-wider">Dữ liệu Khách hàng</div>
                        <el-dropdown-item command="{{ lead.fullName }}">👤 Họ và Tên</el-dropdown-item>
                        <el-dropdown-item command="{{ lead.phone }}">📞 Số điện thoại</el-dropdown-item>
                        <el-dropdown-item command="{{ lead.expectedRevenue }}">💰 Doanh thu</el-dropdown-item>
                        <div class="px-3 py-1 mt-2 text-xs font-bold text-slate-400 bg-slate-50 uppercase tracking-wider">Hệ thống</div>
                        <el-dropdown-item command="{{ system.currentDate }}">📅 Ngày hiện tại</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>
            </div>
            <div v-else class="text-center py-4 text-sm text-slate-400 italic">Mẫu Email này không yêu cầu biến cá nhân hóa nào.</div>
          </div>
        </div>

        <div v-if="selectedNode.nodeType === 'ACTION_SEND_ZALO'">
          <label class="font-bold text-slate-800 block mb-2">Chọn Mẫu Zalo ZNS</label>
          <el-select v-model="selectedNode.configJson.templateId" class="w-full" placeholder="Chọn mẫu..." filterable>
            <el-option v-for="tpl in store.masterData.zaloTemplates" :key="tpl.id" :label="tpl.name" :value="tpl.id" />
          </el-select>
        </div>

        <div v-if="selectedNode.nodeType === 'DELAY'">
          <label class="font-bold text-slate-800 block mb-2">Đợi trong bao lâu?</label>
          <div class="flex gap-2 mb-4">
            <el-input-number v-model="selectedNode.configJson.duration" :min="1" class="flex-1" />
            <el-select v-model="selectedNode.configJson.unit" class="w-32">
              <el-option label="Phút" value="MINUTES" />
              <el-option label="Giờ" value="HOURS" />
              <el-option label="Ngày" value="DAYS" />
            </el-select>
          </div>

          <div class="flex items-center justify-between bg-emerald-50/50 p-3 rounded-xl border border-emerald-100">
            <div>
              <span class="text-sm font-bold text-emerald-900 block mb-1">🛡️ Khung giờ an toàn</span>
              <span class="text-[10px] text-emerald-600 leading-tight block">Chỉ gửi nội dung trong giờ hành chính.<br/>Nếu quá giờ sẽ dời sang <b>08:00 sáng hôm sau</b>.</span>
            </div>
            <el-switch v-model="selectedNode.configJson.workingHoursOnly" style="--el-switch-on-color: #059669;" />
          </div>
        </div>

        <div v-if="selectedNode.nodeType === 'CONDITION'">
          <label class="font-bold text-slate-800 block mb-2">Tiêu chí Rẽ nhánh (CONDITION)</label>
          <el-select v-model="selectedNode.configJson.conditionType" class="w-full mb-3" placeholder="Chọn tiêu chí kiểm tra...">
            <el-option-group label="⚡ Tương tác (Hành vi)">
              <el-option label="Đã Mở Email trước đó" value="EMAIL_OPENED" />
              <el-option label="Đã Click Link Email" value="EMAIL_CLICKED" />
            </el-option-group>
            <el-option-group label="📊 Dữ liệu Khách hàng">
              <el-option label="Thuộc Phân khúc (Segment)" value="IN_SEGMENT" />
              <el-option label="Doanh thu dự kiến" value="EXPECTED_REVENUE" />
            </el-option-group>
          </el-select>

          <div v-if="selectedNode.configJson.conditionType === 'IN_SEGMENT'" class="bg-indigo-50/50 p-3 rounded-xl border border-indigo-100 mt-2">
            <label class="text-xs font-bold text-indigo-900 block mb-2">Chọn Phân khúc đối chiếu:</label>
            <el-select v-model="selectedNode.configJson.segmentId" class="w-full" placeholder="VD: Khách hàng VIP" filterable>
              <el-option v-for="seg in store.masterData.segments" :key="seg.id" :label="seg.name" :value="seg.id" />
            </el-select>
          </div>

          <div v-if="selectedNode.configJson.conditionType === 'EXPECTED_REVENUE'" class="bg-emerald-50/50 p-3 rounded-xl border border-emerald-100 mt-2">
            <label class="text-xs font-bold text-emerald-900 block mb-2">Điều kiện Doanh thu:</label>
            <div class="flex gap-2">
              <el-select v-model="selectedNode.configJson.operator" class="w-28" placeholder="Toán tử">
                <el-option label=">= (Từ)" value="GTE" />
                <el-option label="< (Dưới)" value="LT" />
              </el-select>
              <el-input-number v-model="selectedNode.configJson.amount" :min="0" :step="1000000" class="flex-1 w-full" placeholder="VNĐ" />
            </div>
          </div>
        </div>

      </div>
      <template #footer><el-button type="primary" class="w-full !rounded-xl !h-12 font-bold" @click="isDrawerVisible = false">Xong</el-button></template>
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
          <p class="text-xs text-rose-600 mb-3">Tự động <b>HỦY</b> kịch bản nếu khách lọt vào phân khúc này.</p>
          <el-select v-model="store.campaignInfo.exitSegmentId" class="w-full" placeholder="Chọn Phân khúc để dừng..." filterable clearable>
            <el-option v-for="seg in store.masterData.segments" :key="seg.id" :label="seg.name" :value="seg.id" />
          </el-select>
        </div>
      </div>
      <template #footer><el-button type="primary" class="w-full !rounded-xl !h-12 font-bold" @click="isCampaignSettingVisible = false">Đóng</el-button></template>
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { ElMessageBox } from 'element-plus';
import { useRoute } from 'vue-router';
import { useCrmWorkflowStore, type TreeNode } from '../stores/crm-workflow.store';

// Import Vue Flow Core và Components
import { VueFlow, BaseEdge, EdgeLabelRenderer, Handle, Position } from '@vue-flow/core';
import { Background } from '@vue-flow/background';
import { Controls } from '@vue-flow/controls';
import { MiniMap } from '@vue-flow/minimap';
import '@vue-flow/core/dist/style.css';
import '@vue-flow/core/dist/theme-default.css';

const route = useRoute();
const store = useCrmWorkflowStore();
const elements = ref<any[]>([]);

// MAP TYPE SANG VUE FLOW
const getFlowNodeType = (type: string) => {
  if (type === 'ACTION_SEND_EMAIL') return 'emailNode';
  if (type === 'ACTION_SEND_ZALO') return 'zaloNode';
  if (type === 'DELAY') return 'delayNode';
  if (type === 'CONDITION') return 'conditionNode';
  if (type === 'TRIGGER') return 'triggerNode';
  return 'defaultNode';
};

// =====================================================================
// THUẬT TOÁN TÍNH TỌA ĐỘ VÀ RẢI NODE CỦA VUE FLOW
// =====================================================================
const convertTreeToFlowElements = (rootNode: TreeNode | null | undefined, isActive: boolean) => {
  const newElements: any[] = [];
  const Y_STEP = 150; 
  const X_STEP = 350; 

  const traverse = (node: TreeNode | undefined | null, parentId: string | null = null, isFalseBranch: boolean = false, xPos: number = 250, yPos: number = 50, parentRawNode: TreeNode | null = null) => {
    if (!node) return;

    const flowNodeId = `node_${node.frontendId}`;
    let currentSourceId = parentId;

    // Xác định nhãn CÓ/KHÔNG cho nhánh vừa rẽ
    const edgeLabel = isFalseBranch ? 'KHÔNG' : (parentRawNode?.nodeType === 'CONDITION' ? 'CÓ' : '');

    // 1. Chèn Node Add ở giữa nếu có Cha
    if (parentId && parentRawNode) {
      const addNodeId = `add_mid_${parentId}_${flowNodeId}`;
      newElements.push({
        id: addNodeId, type: 'addNode', position: { x: xPos + 108, y: yPos - (Y_STEP / 2) },
        data: { rawNode: parentRawNode, isFalse: isFalseBranch }
      });
      
      // Đường từ Cha -> Nút Add (Đường này in nhãn CÓ/KHÔNG)
      newElements.push({
        id: `edge_${parentId}_${addNodeId}`, source: parentId, target: addNodeId,
        type: 'custom', label: edgeLabel, animated: isActive,
        style: { stroke: isActive ? '#10b981' : '#cbd5e1', strokeWidth: 2 }
      });
      currentSourceId = addNodeId; 
    }

    // 2. Node thực tế
    // 2. Node thực tế
    newElements.push({
      id: flowNodeId, type: getFlowNodeType(node.nodeType), position: { x: xPos, y: yPos },
      data: { rawNode: node, parentNode: parentRawNode, isFalseBranch }
    });

    // 3. Đường từ Nút Add (hoặc Cha gốc) -> Node thực tế
    if (currentSourceId) {
      newElements.push({
        id: `edge_${currentSourceId}_${flowNodeId}`, source: currentSourceId, target: flowNodeId,
        type: 'smoothstep', animated: isActive, style: { stroke: isActive ? '#10b981' : '#cbd5e1', strokeWidth: 2 }
      });
    }

    const nextY = yPos + Y_STEP;

    // 4. Nhánh TRUE / NEXT
    if (node.next) {
      traverse(node.next, flowNodeId, false, xPos, nextY, node);
    } else {
      const addNodeId = `add_true_${flowNodeId}`;
      newElements.push({ id: addNodeId, type: 'addNode', position: { x: xPos + 108, y: nextY }, data: { rawNode: node, isFalse: false } });
      newElements.push({
        id: `edge_${flowNodeId}_${addNodeId}`, source: flowNodeId, target: addNodeId,
        type: 'custom', label: node.nodeType === 'CONDITION' ? 'CÓ' : '',
        style: { stroke: '#cbd5e1', strokeWidth: 2, strokeDasharray: '5 5' }
      });
    }

    // 5. Nhánh FALSE (chỉ dùng cho CONDITION)
    if (node.nodeType === 'CONDITION') {
      const falseX = xPos + X_STEP;
      if (node.falseNext) {
        traverse(node.falseNext, flowNodeId, true, falseX, nextY, node);
      } else {
         const addNodeId = `add_false_${flowNodeId}`;
         newElements.push({ id: addNodeId, type: 'addNode', position: { x: falseX + 108, y: nextY }, data: { rawNode: node, isFalse: true } });
         newElements.push({
           id: `edge_${flowNodeId}_${addNodeId}`, source: flowNodeId, target: addNodeId,
           type: 'custom', label: 'KHÔNG', style: { stroke: '#cbd5e1', strokeWidth: 2, strokeDasharray: '5 5' }
         });
      }
    }
  };

  traverse(rootNode);
  return newElements;
};

// =====================================================================

watch(() => store.rootNode, (newRoot: TreeNode | null | undefined) => {
  if (newRoot) {
    elements.value = convertTreeToFlowElements(newRoot, store.campaignInfo.isActive);
  }
}, { deep: true });

const isDrawerVisible = ref(false);
const isCampaignSettingVisible = ref(false);
const selectedNode = ref<TreeNode | null>(null);

const currentTemplateParams = ref<string[]>([]);

const drawerTitle = computed(() => {
  if (!selectedNode.value) return '';
  const type = selectedNode.value.nodeType;
  if (type === 'DELAY') return 'Trễ thời gian';
  if (type === 'CONDITION') return 'Rẽ nhánh Hành vi';
  if (type === 'ACTION_SEND_EMAIL') return 'Gửi Email';
  return 'Gửi Thông báo';
});

onMounted(() => {
  store.fetchMasterData();
  const id = String(route.params.id);
  store.fetchCampaignDetail(id);
});

const loadTemplateParams = (templateId?: number) => {
  if (!templateId) {
    currentTemplateParams.value = [];
    return;
  }
  const tpl = store.masterData.emailTemplates.find(t => t.id === templateId);
  currentTemplateParams.value = tpl?.requiredVariables || [];

  if (!selectedNode.value) return;
  if (!selectedNode.value.configJson.paramMapping) {
    selectedNode.value.configJson.paramMapping = {};
  }
  currentTemplateParams.value.forEach(param => {
    if (typeof selectedNode.value!.configJson.paramMapping[param] !== 'string') {
      selectedNode.value!.configJson.paramMapping[param] = '';
    }
  });
};

const insertVariable = (param: string, variableTag: string) => {
  if (!selectedNode.value) return;
  const currentValue = selectedNode.value.configJson.paramMapping[param] || '';
  selectedNode.value.configJson.paramMapping[param] = currentValue + variableTag;
};

const handleTemplateSelect = (val: number) => {
  if (selectedNode.value) {
    selectedNode.value.configJson.paramMapping = {}; 
  }
  loadTemplateParams(val);
};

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
    isCampaignSettingVisible.value = true;
    return;
  }
  selectedNode.value = node;
  isDrawerVisible.value = true;

  if (node.nodeType === 'ACTION_SEND_EMAIL' && node.configJson.templateId) {
    loadTemplateParams(node.configJson.templateId);
  }
};

const handleDeleteNode = (parentNode: TreeNode | undefined, isFalseBranch: boolean | undefined) => {
  if (!parentNode) return;
  if (isFalseBranch && parentNode.falseNext) {
    parentNode.falseNext = parentNode.falseNext.next;
  } else if (!isFalseBranch && parentNode.next) {
    parentNode.next = parentNode.next.next;
  }
};

const handleSaveDraft = async () => {
  const id = String(route.params.id);
  await store.saveWorkflowAction(id === 'new' ? 'new' : parseInt(id), false);
};

const handleSaveAndPublish = async () => {
  ElMessageBox.confirm(
    'Khi kích hoạt, khách hàng thỏa mãn điều kiện sẽ bắt đầu nhận tin nhắn/email ngay lập tức. Bạn có chắc chắn sơ đồ đã hoàn chỉnh và an toàn không?',
    '⚠️ Chú ý Kích hoạt',
    {
      confirmButtonText: 'Kích hoạt ngay',
      cancelButtonText: 'Hủy bỏ',
      type: 'warning',
      confirmButtonClass: '!bg-emerald-600 !border-none',
    }
  ).then(async () => {
    const id = String(route.params.id);
    await store.saveWorkflowAction(id === 'new' ? 'new' : parseInt(id), true);
  }).catch(() => {});
};
</script>