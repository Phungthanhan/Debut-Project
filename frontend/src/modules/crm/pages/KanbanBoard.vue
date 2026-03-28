<template>
  <div class="h-[calc(100vh-80px)] flex flex-col p-8 bg-[#F8FAFC]">
    
    <KanbanHeader 
      title="Bảng Bán Hàng" 
      :isConnected="isConnected" 
      @filter-change="handleFilters" 
    />

    <div class="flex-1 mt-8 overflow-x-auto overflow-y-hidden custom-scrollbar pb-6 cursor-grab active:cursor-grabbing">
      <div class="flex gap-6 h-full min-w-max">
        
        <div v-for="stage in boardData?.stages" :key="stage?.code" v-show="stage" class="flex flex-col w-[320px] shrink-0">
          
          <div class="flex items-center justify-between mb-4 border-b border-gray-200 pb-3">
            <div class="flex items-center gap-2">
              <span class="w-2.5 h-2.5 rounded-full shadow-sm" :class="getStageColor(stage?.code)"></span>
              <h3 class="text-[14px] font-bold text-gray-700 uppercase tracking-wide">{{ stage?.name }}</h3>
            </div>
            <span class="bg-white border border-gray-200 text-gray-600 px-2 py-0.5 rounded text-[11px] font-bold shadow-sm">
              {{ stage?.cards?.length || 0 }} Thẻ
            </span>
          </div>

          <div class="flex-1 overflow-y-auto custom-scrollbar-vertical pr-2 pb-10">
            <draggable 
              v-model="stage.cards" 
              group="leads" 
              item-key="id" 
              animation="200" 
              ghost-class="card-ghost" 
              class="min-h-[200px] h-full flex flex-col gap-4" 
              @change="onCardMoved($event, stage?.code)"
            >
              <template #item="{ element }">
                <div v-show="isCardVisible(element)">
                  <KanbanCard 
                    :card="element" 
                    :stageCode="stage?.code" 
                    @click-card="selectedLead = $event; drawerVisible = true" 
                    @call="handleCall"
                    @message="handleMessage"
                  />
                </div>
              </template>
            </draggable>

            <div class="mt-4 text-center" v-if="stage?.nextCursor">
              <el-button :loading="stage.isLoadingMore" @click="handleLoadMore(stage)" size="small" class="w-full text-xs text-gray-500 bg-white border-dashed">
                Tải thêm...
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <LeadDetailDrawer v-model:visible="drawerVisible" :lead="selectedLead" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue';
import draggable from 'vuedraggable';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { ElMessage } from 'element-plus';
import { crmKanbanService } from '../services/crm-kanban.service';
import type { KanbanBoardData, KanbanCard } from '../services/crm-kanban.service';
import KanbanCardComponent from '../components/KanbanCard.vue';
import LeadDetailDrawer from '@/modules/crm/pages/LeadDetailDrawer.vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

// GIỮ NGUYÊN IMPORT KANBAN HEADER
import KanbanHeader from '@/modules/crm/components/KanbanHeader.vue';

const KanbanCard = KanbanCardComponent;
const boardData = ref<KanbanBoardData>({ stages: [] });
const drawerVisible = ref(false);
const selectedLead = ref<KanbanCard | null>(null);
const authStore = useAuthStore();

// --- 1. YÊU CẦU 4: LOGIC BỘ LỌC AN TOÀN ---
const currentFilters = ref({ search: '', status: '', source: '' });

const handleFilters = (filters: any) => { currentFilters.value = filters; };

const isCardVisible = (card: KanbanCard) => {
  const f = currentFilters.value;
  // Lọc Search
  if (f.search) {
    const q = f.search.toLowerCase();
    const matchSearch = card.studentName.toLowerCase().includes(q) || String(card.id).includes(q) || card.phone?.includes(q);
    if (!matchSearch) return false;
  }
  // Lọc Trạng thái (HOT/WARM/COLD)
  if (f.status && card.leadType !== f.status) return false;
  
  // Lọc Nguồn (Mở rộng sau nếu Backend có trường Source)
  // if (f.source && card.source !== f.source) return false;
  
  return true;
};


// --- 2. YÊU CẦU 2 & WEBSOCKET REAL-TIME ---
const isConnected = ref(false);
let stompClient: Client | null = null;

const connectWebSocket = () => {
  stompClient = new Client({
    webSocketFactory: () => new SockJS('http://localhost:8080/api/v1/ws-crm') as any,
    connectHeaders: {
      Authorization: `Bearer ${authStore.accessToken}` 
    },
    onConnect: () => {
      isConnected.value = true;
      stompClient?.subscribe('/topic/board', (msg) => {
        const payload = JSON.parse(msg.body);
        if (payload.type === 'CARD_MOVED') syncCardSilently(payload.cardId, payload.newStage, payload.version);
      });
    },
    onDisconnect: () => isConnected.value = false
  });
  stompClient.activate();
};

// --- 1. SỬA LỖI TYPE 'NEVER' CỦA TYPESCRIPT ---
const syncCardSilently = (cardId: number, trueStageCode: string, newVersion: number) => {
  const targetStage = boardData.value.stages.find(s => s?.code === trueStageCode);
  if (targetStage?.cards?.some(c => c.id === cardId)) return; 
  
  // Dùng kiểu 'any' để TypeScript bỏ qua kiểm tra thuộc tính động
  let foundCard: any = undefined;
  
  boardData.value.stages.forEach(stage => {
    if (!stage.cards) return; // Bảo vệ nếu mảng rỗng
    const idx = stage.cards.findIndex(c => c.id === cardId);
    if (idx !== -1) {
      // Cắt thẻ ra
      const removedCards = stage.cards.splice(idx, 1);
      foundCard = removedCards[0]; 
    }
  });

  if (foundCard && targetStage && targetStage.cards) {
    // Không còn lỗi property does not exist nữa
    foundCard.version = newVersion;
    foundCard.isFlashing = true; 
    
    targetStage.cards.unshift(foundCard);

    // Tắt flash sau 3s (Tìm lại thẻ trong mảng để thao tác an toàn)
    setTimeout(() => { 
      const cardInStage: any = targetStage.cards?.find(c => c.id === cardId);
      if (cardInStage) cardInStage.isFlashing = false; 
    }, 3000);
  }
};


// --- 3. FETCH DATA & KÉO THẢ ---
const fetchBoard = async () => { 
  try {
    const data = await crmKanbanService.getBoard(); 
    if (data && data.stages) {
      // Đảm bảo các mảng rỗng không bị lỗi
      data.stages.forEach(s => { if (!s.cards) s.cards = []; });
      boardData.value = data; 
    }
  } catch (error) {
    ElMessage.error('Không thể tải dữ liệu Kanban');
  }
};

const handleLoadMore = async (stage: any) => {
  if (!stage.nextCursor) return;
  stage.isLoadingMore = true;
  try {
    const nextPage = parseInt(stage.nextCursor.split("=")[1] || "1");
    const newCards = await crmKanbanService.loadMoreCards(stage.code, nextPage);
    stage.cards.push(...newCards);
    stage.nextCursor = newCards.length === 20 ? `page=${nextPage + 1}` : null;
  } catch (error) { } finally { stage.isLoadingMore = false; }
};

const onCardMoved = (evt: any, targetStageCode?: string) => {
  if (evt.added && stompClient?.connected && targetStageCode) {
    const card = evt.added.element; 
    const cardId = card.id;
    
    // Gửi cả 2 định dạng để đảm bảo Spring Boot (Jackson) đọc được
    const payload = {
      target_stage_id: targetStageCode, // Snake case cho chắc ăn
      targetStageId: targetStageCode,   // Camel case cho chắc ăn
      version: card.version    
    };

    stompClient.publish({ 
      destination: `/app/move-card/${cardId}`, 
      body: JSON.stringify(payload) 
    });
  }
};


// --- 4. TIỆN ÍCH KHÁC ---
const getStageColor = (code?: string) => ({ 'NEW': 'bg-orange-500', 'CONTACTING': 'bg-blue-500', 'CONSIDERING': 'bg-yellow-400', 'WON': 'bg-green-500', 'LOST': 'bg-gray-400' }[code || ''] || 'bg-gray-400');
const handleCall = (c: KanbanCard) => ElMessage.success(`Đang quay số: ${c.phone || 'Không có SĐT'}`);
const handleMessage = (c: KanbanCard) => ElMessage.success(`Mở khung chat Zalo cho: ${c.studentName}`);

onMounted(() => { fetchBoard(); connectWebSocket(); });
onBeforeUnmount(() => { stompClient?.deactivate(); });
</script>

<style scoped>
.card-ghost { opacity: 0.2; background-color: #f8fafc; border: 2px dashed #94a3b8; }
.custom-scrollbar::-webkit-scrollbar { height: 8px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #CBD5E1; border-radius: 4px; }
.custom-scrollbar-vertical::-webkit-scrollbar { width: 5px; }
.custom-scrollbar-vertical::-webkit-scrollbar-thumb { background: #E2E8F0; border-radius: 4px; }
</style>
