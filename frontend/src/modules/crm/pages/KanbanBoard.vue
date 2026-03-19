<template>
  <div
    class="p-4 md:p-6 h-[calc(100vh-64px)] flex flex-col bg-gray-50 dark:bg-[#121212] overflow-hidden"
  >
    <KanbanHeader
      title="Bảng Bán Hàng (Real-time)"
      subtitle="Quản lý tiến độ với WebSocket. Dữ liệu đồng bộ tức thì không độ trễ."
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
          <div
            class="px-4 py-3 flex justify-between items-center border-b border-gray-200/80"
          >
            <h3
              class="font-bold text-gray-700 text-[13px] uppercase tracking-wider"
            >
              {{ stage?.name }}
            </h3>
            <span
              class="bg-white px-2 py-0.5 rounded text-xs font-bold text-gray-500 shadow-sm"
            >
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
                plain
                size="small"
                class="w-full text-xs font-medium border-dashed text-gray-500 hover:text-primary"
              >
                Hiển thị thêm...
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
import { ref, onMounted, onBeforeUnmount } from "vue";
import draggable from "vuedraggable";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

import { crmKanbanService } from "../services/crm-kanban.service";
import type { KanbanBoardData, KanbanCard } from "../models/crm-kanban.model";
import { useAppStore } from "@/stores/app.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { ElMessage } from "element-plus";

// Import các Component con
import KanbanHeader from "../components/KanbanHeader.vue";
import KanbanCardComponent from "../components/KanbanCard.vue";
import LeadDetailDrawer from "./LeadDetailDrawer.vue";

// Alias để template gọi Component cho gọn
const KanbanCard = KanbanCardComponent;

const appStore = useAppStore();
const authStore = useAuthStore();

// State
const isLoading = ref(true);
const boardData = ref<KanbanBoardData>({ stages: [] });
const drawerVisible = ref(false);
const selectedLead = ref<KanbanCard | null | undefined>(null);
let stompClient: Client | null = null;

// --- 1. LOGIC WEBSOCKET (REAL-TIME QUEUE) ---
const connectWebSocket = () => {
  const socket = new SockJS("http://localhost:8080/api/v1/ws-crm");

  stompClient = new Client({
    webSocketFactory: () => socket as any,
    connectHeaders: { Authorization: `Bearer ${authStore.accessToken}` },
    debug: (str) => {
      /* console.log(str) - Tắt log nếu không cần thiết */
    },
    onConnect: () => {
      console.log("✅ Đã kết nối WebSocket CRM Queue");

      // Lắng nghe sự thật từ Server phát sóng
      stompClient?.subscribe("/topic/board", (message) => {
        const payload = JSON.parse(message.body);
        if (payload.type === "CARD_MOVED") {
          syncCardSilently(payload.cardId, payload.newStage);
        }
      });
    },
    onStompError: (frame) => {
      console.error("Lỗi Broker:", frame.headers["message"]);
      ElMessage.error("Mất kết nối thời gian thực. Đang thử lại...");
    },
  });
  stompClient.activate();
};

// --- 2. HÀM ĐỒNG BỘ IM LẶNG (SILENT SYNC) CHUẨN TYPESCRIPT ---
const syncCardSilently = (cardId: number, trueStageCode: string) => {
  let foundCard: KanbanCard | null = null;

  // 1. Tìm và "rút" thẻ khỏi cột cũ
  boardData.value.stages.forEach((stage) => {
    if (!stage || !stage.cards) return; // Bảo vệ nếu stage bị rỗng

    const idx = stage.cards.findIndex((c) => c.id === cardId);
    if (idx !== -1) {
      // Dùng splice để cắt thẻ ra khỏi mảng, nó trả về 1 mảng chứa phần tử bị cắt
      const extractedCards = stage.cards.splice(idx, 1);
      // Ép kiểu chuẩn xác để TypeScript ngừng gạch đỏ
      foundCard = extractedCards[0] as KanbanCard;
    }
  });

  // 2. Nạp thẻ vào đầu cột mới
  if (foundCard) {
    const newStage = boardData.value.stages.find(
      (s) => s?.code === trueStageCode,
    );
    if (newStage && newStage.cards) {
      // Kiểm tra xem thẻ đã có trong cột mới chưa (chống duplicate)
      if (!newStage.cards.some((c) => c.id === cardId)) {
        newStage.cards.unshift(foundCard);
      }
    }
  }
};

// --- 2. LOGIC LẤY DỮ LIỆU & TẢI THÊM ---
const fetchBoard = async () => {
  isLoading.value = true;
  try {
    const data = await crmKanbanService.getBoard();
    if (data && data.stages) {
      data.stages.forEach((s: any) => {
        if (!s.cards) s.cards = [];
        s.isLoadingMore = false;
      });
      boardData.value = data;
    }
  } catch (error) {
    appStore.notifyError("Lỗi tải dữ liệu Kanban.");
  } finally {
    isLoading.value = false;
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
  } catch (error) {
    appStore.notifyError("Không thể tải thêm dữ liệu");
  } finally {
    stage.isLoadingMore = false;
  }
};

// --- 3. KÉO THẢ (GỬI LỆNH WEBSOCKET) ---
interface DragEventDetail {
  added?: { element: KanbanCard; newIndex: number };
}

const onCardMoved = (eventDetail: DragEventDetail, targetStageCode: string) => {
  if (eventDetail.added) {
    const card = eventDetail.added.element;

    if (stompClient && stompClient.connected) {
      stompClient.publish({
        destination: `/app/move-card/${card.id}`,
        // 🔥 Gửi cả 2 định dạng chữ để Spring Boot không thể trượt được
        body: JSON.stringify({
          target_stage_code: targetStageCode,
          targetStageCode: targetStageCode,
        }),
      });
    } else {
      ElMessage.warning("Đang mất mạng. Không thể chuyển thẻ.");
    }
  }
};

// --- 4. VUỐT CHUỘT NGANG ---
const boardWrapper = ref<HTMLElement | null>(null);
let isDown = false;
let startX = 0;
let scrollLeft = 0;

const startDrag = (e: MouseEvent) => {
  if (!boardWrapper.value || (e.target as HTMLElement).closest(".kanban-card"))
    return;
  isDown = true;
  startX = e.pageX - boardWrapper.value.offsetLeft;
  scrollLeft = boardWrapper.value.scrollLeft;
};
const stopDrag = () => {
  isDown = false;
};
const doDrag = (e: MouseEvent) => {
  if (!isDown || !boardWrapper.value) return;
  e.preventDefault();
  boardWrapper.value.scrollLeft =
    scrollLeft - (e.pageX - boardWrapper.value.offsetLeft - startX) * 1.5;
};

// --- 5. SỰ KIỆN TỪ COMPONENT CON ---
const openLeadDetails = (card: KanbanCard) => {
  selectedLead.value = card;
  drawerVisible.value = true;
};
const handleCall = (card: KanbanCard) => {
  ElMessage.success(`Đang mở tổng đài gọi cho ${card.studentName}...`);
};
const handleMessage = (card: KanbanCard) => {
  ElMessage.success(`Mở khung chat Zalo/Email cho ${card.studentName}...`);
};

// --- LIFECYCLE ---
onMounted(() => {
  fetchBoard();
  connectWebSocket();
});

onBeforeUnmount(() => {
  if (stompClient) stompClient.deactivate(); // Tắt WS khi rời trang
});
</script>

<style scoped>
.card-ghost {
  opacity: 0.3;
  background-color: #e2e8f0;
  border: 2px dashed #94a3b8;
  border-radius: 0.75rem;
  transform: scale(0.98);
}
.custom-scrollbar::-webkit-scrollbar {
  height: 12px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 6px;
  margin: 0 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 6px;
  border: 2px solid #f1f5f9;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
.custom-scrollbar-vertical::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar-vertical::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar-vertical::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}
.custom-scrollbar-vertical:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>
