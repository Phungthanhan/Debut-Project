<template>
  <div class="p-4 md:p-6 h-[calc(100vh-64px)] flex flex-col bg-gray-50 dark:bg-[#121212] overflow-hidden">
    
    <KanbanHeader 
      title="Bảng Bán Hàng (Sale Pipeline)" 
      subtitle="Quản lý và theo dõi tiến độ chuyển đổi. Dữ liệu đồng bộ Real-time." 
    />

    <div 
      ref="boardWrapper"
      v-loading="isLoading" 
      class="flex-1 overflow-x-auto overflow-y-hidden custom-scrollbar pb-6 cursor-grab active:cursor-grabbing"
      @mousedown="startDrag"
      @mouseleave="stopDrag"
      @mouseup="stopDrag"
      @mousemove="doDrag"
    >
      <div class="flex gap-5 h-full min-w-max px-1">
        
        <div 
          v-for="stage in boardData?.stages" 
          :key="stage?.code"
          v-show="stage"
          class="flex flex-col w-[340px] shrink-0 bg-[#F4F5F7] dark:bg-[#1a1a1a] rounded-xl border border-gray-200/80 shadow-sm"
        >
          <div class="px-4 py-3 flex justify-between items-center border-b border-gray-200/80">
            <h3 class="font-bold text-gray-700 text-[13px] uppercase tracking-wider">{{ stage?.name }}</h3>
            <span class="bg-white px-2 py-0.5 rounded text-xs font-bold text-gray-500 shadow-sm">
              {{ stage?.cards ? stage.cards.length : 0 }}
            </span>
          </div>

          <div class="flex-1 overflow-y-auto p-2.5 custom-scrollbar-vertical">
            <draggable 
              v-model="stage.cards" 
              group="leads" 
              item-key="id"
              animation="200"
              ghost-class="card-ghost"
              class="min-h-[250px] h-full flex flex-col gap-3 pb-10"
              @change="onCardMoved($event, stage?.code)" 
            >
              <template #item="{ element }">
                <div v-if="element" class="kanban-card">
                  <KanbanCard 
                    :card="element" 
                    :stageCode="stage?.code"
                    @click-card="openLeadDetails"
                    @call="handleCall"
                    @message="handleMessage"
                  />
                </div>
              </template>
            </draggable>

            <div class="mt-3 text-center pb-1" v-if="stage?.nextCursor">
              <el-button 
                :loading="stage.isLoadingMore" 
                @click="handleLoadMore(stage)"
                plain size="small" class="w-full text-xs font-medium border-dashed text-gray-500 hover:text-primary"
              >
                Hiển thị thêm...
              </el-button>
            </div>
          </div>
        </div>

      </div>
    </div>

    <LeadDetailDrawer 
      v-model:visible="drawerVisible"
      :lead="selectedLead"
    />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue';
import draggable from 'vuedraggable';
import { fetchEventSource } from '@microsoft/fetch-event-source'; // Thư viện trị bệnh 401 SSE
import { crmKanbanService } from '../services/crm-kanban.service';
import type { KanbanBoardData, KanbanCard } from '../models/crm-kanban.model';
import { useAppStore } from '@/stores/app.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Import để lấy JWT Token
import { ElMessage, ElNotification } from 'element-plus';

import KanbanHeader from '../components/KanbanHeader.vue';
import KanbanCardComponent from '../components/KanbanCard.vue';
import LeadDetailDrawer from '../components/LeadDetailDrawer.vue';

const KanbanCard = KanbanCardComponent;
const appStore = useAppStore();
const authStore = useAuthStore();
const isLoading = ref(true);
const boardData = ref<KanbanBoardData>({ stages: [] });

const drawerVisible = ref(false);
const selectedLead = ref<KanbanCard | null>(null);

// --- 1. LOGIC VUỐT CHUỘT NGANG ---
const boardWrapper = ref<HTMLElement | null>(null);
let isDown = false; let startX = 0; let scrollLeft = 0;

const startDrag = (e: MouseEvent) => {
  if (!boardWrapper.value || (e.target as HTMLElement).closest('.kanban-card')) return;
  isDown = true; startX = e.pageX - boardWrapper.value.offsetLeft; scrollLeft = boardWrapper.value.scrollLeft;
};
const stopDrag = () => { isDown = false; };
const doDrag = (e: MouseEvent) => {
  if (!isDown || !boardWrapper.value) return;
  e.preventDefault();
  boardWrapper.value.scrollLeft = scrollLeft - ((e.pageX - boardWrapper.value.offsetLeft) - startX) * 1.5;
};

// --- 2. LẤY DỮ LIỆU & LOAD MORE TỐI ƯU ---
const fetchBoard = async (showLoading = true) => {
  if (showLoading) isLoading.value = true;
  try {
    const data = await crmKanbanService.getBoard();
    if (data && data.stages) {
      data.stages.forEach((s: any) => { 
        if (!s.cards) s.cards = []; 
        s.isLoadingMore = false; // Biến local để xoay icon loading của từng cột
      });
      boardData.value = data;
    }
  } catch (error) {
    if (showLoading) appStore.notifyError('Lỗi tải dữ liệu Kanban.');
  } finally {
    isLoading.value = false;
  }
};

const handleLoadMore = async (stage: any) => {
  if (!stage.nextCursor) return;
  stage.isLoadingMore = true;
  try {
    const nextPage = parseInt(stage.nextCursor.split('=')[1] || '1');
    const newCards = await crmKanbanService.loadMoreCards(stage.code, nextPage);
    stage.cards.push(...newCards);
    stage.nextCursor = newCards.length === 20 ? `page=${nextPage + 1}` : null;
  } catch (error) {
    appStore.notifyError('Không thể tải thêm dữ liệu');
  } finally {
    stage.isLoadingMore = false;
  }
};

// --- 3. KÉO THẢ & GỌI API (SILENT REVERT 409) ---
interface DragEventDetail { added?: { element: KanbanCard; newIndex: number }; }
// --- LOGIC CHỐNG SPAM API (DEBOUNCE) ---
// Tạo một bộ nhớ tạm để lưu các thẻ đang chờ gửi API
const pendingMoves = new Map<number, ReturnType<typeof setTimeout>>();

const onCardMoved = (eventDetail: DragEventDetail, targetStageCode: string) => {
  if (eventDetail.added) {
    const card = eventDetail.added.element;

    // 1. Giao diện (VueDraggable) đã tự thả thẻ vào cột mới.
    // 2. Nếu thẻ này đang có lệnh chờ gửi API trước đó, HỦY LỆNH ĐÓ NGAY!
    if (pendingMoves.has(card.id)) {
      clearTimeout(pendingMoves.get(card.id)!);
    }

    // 3. Đặt lịch mới: 800ms sau nếu không ai đụng vào thẻ này nữa thì mới gọi API
    const timeoutId = setTimeout(async () => {
      try {
        const updatedCard = await crmKanbanService.moveCard(card.id, targetStageCode, card.version);
        card.version = updatedCard.version;
        ElMessage.success({ message: `Đã lưu vị trí thẻ #${card.id}`, duration: 1500 });
      } catch (error: any) {
        if (error.response?.status === 409) {
          ElNotification({
            title: 'Đã có người sửa đổi',
            message: `Thẻ #${card.id} vừa được người khác xử lý. Đang đồng bộ lại...`,
            type: 'warning', position: 'bottom-right'
          });
        } else {
          ElMessage.error('Lỗi mạng. Vui lòng tải lại trang.');
        }
        fetchBoard(false); // Hoàn tác UI về chuẩn Server
      } finally {
        // Xóa lịch trình sau khi chạy xong
        pendingMoves.delete(card.id);
      }
    }, 800); // Thời gian chờ 800ms

    // Lưu ID của lịch trình vào Map
    pendingMoves.set(card.id, timeoutId);
  }
};

// --- 4. KÊNH SSE REAL-TIME CHỐNG LỖI 401 & 404 ---
let abortController = new AbortController();

const setupSSE = () => {
  // 🔥 Trỏ thẳng cổng 8080 để kết nối an toàn
  const url = 'http://localhost:8080/api/v1/crm/notifications/stream'; 
  
  fetchEventSource(url, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${authStore.accessToken}`, // 🔥 Truyền Token chống lỗi 401
      'Accept': 'text/event-stream'
    },
    signal: abortController.signal,
    onmessage(ev) {
      if (ev.event === 'CARD_MOVED') {
        const data = JSON.parse(ev.data);
        const { card: updatedCard, oldStage: oldStageCode, newStage: newStageCode } = data;

        // Xóa ở cột cũ
        const oldStage = boardData.value.stages.find(s => s.code === oldStageCode);
        if (oldStage) oldStage.cards = oldStage.cards.filter(c => c.id !== updatedCard.id);

        // Nạp vào cột mới
        const newStage = boardData.value.stages.find(s => s.code === newStageCode);
        if (newStage && !newStage.cards.some(c => c.id === updatedCard.id)) {
          newStage.cards.unshift(updatedCard);
        }

        ElMessage({ message: `Thẻ #${updatedCard.id} vừa được chuyển vị trí.`, type: 'info', duration: 3000 });
      }
    },
    onerror(err) {
      console.error('SSE Error:', err);
      return 5000; // Thử kết nối lại sau 5s nếu mất mạng
    }
  });
};

// --- 5. COMPONENT EVENTS ---
const openLeadDetails = (card: KanbanCard) => { selectedLead.value = card; drawerVisible.value = true; };
const handleCall = (card: KanbanCard) => { ElMessage.success(`Đang gọi ${card.studentName}...`); };
const handleMessage = (card: KanbanCard) => { ElMessage.success(`Mở chat với ${card.studentName}...`); };

onMounted(() => {
  fetchBoard();
  setupSSE();
});

onBeforeUnmount(() => {
  abortController.abort(); // Tắt kết nối SSE khi chuyển sang trang khác
});
</script>

<style scoped>
.card-ghost { opacity: 0.3; background-color: #e2e8f0; border: 2px dashed #94a3b8; border-radius: 0.75rem; }
.custom-scrollbar::-webkit-scrollbar { height: 12px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f5f9; border-radius: 6px; margin: 0 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 6px; border: 2px solid #f1f5f9; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
.custom-scrollbar-vertical::-webkit-scrollbar { width: 5px; }
.custom-scrollbar-vertical::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar-vertical::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
.custom-scrollbar-vertical:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>