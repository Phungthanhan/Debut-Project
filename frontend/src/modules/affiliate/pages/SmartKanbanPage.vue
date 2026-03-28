<template>
  <div class="h-[calc(100vh-64px)] bg-gray-50 flex flex-col overflow-hidden p-4 md:p-6">
    
    <div class="flex justify-between items-center mb-6 shrink-0">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Smart Kanban 🎯</h1>
        <p class="text-gray-500 text-sm mt-1">Kéo thả thẻ để chuyển trạng thái. Thẻ đỏ nhấp nháy là khách đang chờ quá lâu!</p>
      </div>
      <div class="flex gap-2">
        <el-button type="primary" class="font-bold shadow-md">
          <el-icon class="mr-1"><Plus /></el-icon> Tạo Khách Mới
        </el-button>
      </div>
    </div>

    <div class="flex-1 overflow-x-auto overflow-y-hidden" v-loading="kanbanStore.loading">
      <div class="flex h-full gap-4 items-start min-w-max pb-4">
        
        <div 
          v-for="stage in kanbanStore.stages" 
          :key="stage.code"
          class="w-80 h-full flex flex-col bg-gray-100 rounded-xl shadow-sm border border-gray-200"
          @dragover.prevent
          @drop="handleDrop($event, stage.code)"
        >
          <div class="p-3 border-b border-gray-200 flex justify-between items-center bg-gray-100/80 rounded-t-xl shrink-0">
            <h3 class="font-bold text-gray-700 uppercase tracking-wide text-sm">{{ stage.name }}</h3>
            <span class="bg-indigo-100 text-indigo-700 text-xs px-2 py-1 rounded-full font-bold">
              {{ stage.totalCards }}
            </span>
          </div>

          <div class="flex-1 overflow-y-auto p-2 space-y-3 custom-scrollbar">
            
            <div 
              v-for="card in stage.cards" 
              :key="card.id"
              draggable="true"
              @dragstart="handleDragStart($event, card)"
              class="bg-white p-4 rounded-lg shadow-sm cursor-grab active:cursor-grabbing hover:shadow-md transition-all border-l-4 relative"
              :class="[
                getLeadTypeColor(card.leadType), 
                card.slaStatus === 'VIOLATED' ? 'border-red-500 animate-pulse ring-2 ring-red-300' : 'border-gray-200'
              ]"
              @click="openLeadDetail(card.id)"
            >
              <div v-if="card.slaStatus === 'VIOLATED'" class="absolute -top-2 -right-2 bg-red-500 text-white w-6 h-6 rounded-full flex items-center justify-center shadow-md animate-bounce">
                <el-icon><WarningFilled /></el-icon>
              </div>

              <div class="flex items-center gap-3 mb-2">
                <div class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 font-bold flex items-center justify-center uppercase">
                  {{ card.studentName.charAt(0) }}
                </div>
                <div class="overflow-hidden">
                  <h4 class="font-bold text-gray-800 truncate text-sm">{{ card.studentName }}</h4>
                  <div class="text-xs text-gray-500 flex items-center gap-1 mt-1">
                    <el-icon><DataLine /></el-icon> Điểm: <span class="font-bold text-indigo-600">{{ card.totalScore }}</span>
                  </div>
                </div>
              </div>
              
              <div class="flex justify-between items-center mt-3">
                <el-tag size="small" :type="card.leadType === 'HOT' ? 'danger' : (card.leadType === 'WARM' ? 'warning' : 'info')">
                  {{ card.leadType }}
                </el-tag>
              </div>
            </div>

            <div v-if="stage.cards.length === 0" class="h-24 border-2 border-dashed border-gray-300 rounded-lg flex items-center justify-center text-gray-400 text-sm">
              Kéo thả thẻ vào đây
            </div>
            
          </div>
        </div>
      </div>
    </div>

    <div 
      class="mt-4 h-16 rounded-xl border-2 border-dashed flex items-center justify-center text-sm font-bold transition-all duration-300 shrink-0"
      :class="isDragging ? 'border-red-400 bg-red-50 text-red-500 shadow-[0_0_15px_rgba(239,68,68,0.2)]' : 'border-gray-300 bg-white text-gray-400'"
      @dragover.prevent
      @drop="handleDropToTrash"
    >
      <el-icon class="text-xl mr-2"><Delete /></el-icon>
      KÉO THẢ VÀO ĐÂY ĐỂ ĐÁNH RỚT (MARK LOST)
    </div>

    <el-dialog v-model="showLostModal" title="Xác nhận đánh rớt khách hàng" width="450px" destroy-on-close>
      <div v-if="cardToDrop" class="mb-4 text-gray-600">
        Bạn đang chuyển khách hàng <strong class="text-gray-800">{{ cardToDrop.studentName }}</strong> vào danh sách thất bại. Vui lòng chọn lý do:
      </div>
      <el-form label-position="top">
        <el-form-item label="Lý do thất bại (*)">
          <el-select v-model="lostForm.reasonId" class="w-full" placeholder="Chọn lý do">
            <el-option v-for="r in kanbanStore.lostReasons" :key="r.id" :label="r.reason_text" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Ghi chú thêm (Tùy chọn)">
          <el-input v-model="lostForm.note" type="textarea" rows="3" placeholder="Ghi chú chi tiết để báo cáo sau này..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLostModal = false">Hủy</el-button>
        <el-button type="danger" :loading="isLosing" @click="submitMarkLost">Xác nhận Đánh rớt</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useKanbanStore } from '../stores/kanban.store';
import KanbanService, { type KanbanCard } from '../services/kanban.service';
import { ElMessage } from 'element-plus';
import { Plus, DataLine, Delete, WarningFilled } from '@element-plus/icons-vue';

const kanbanStore = useKanbanStore();

// Giả định bạn truyền Pipeline ID mặc định là 1 (hoặc lấy từ router query)
const PIPELINE_ID = 1; 

onMounted(async () => {
  await kanbanStore.fetchBoard(PIPELINE_ID);
  await kanbanStore.fetchLostReasons();
});

// ==========================================
// DRAG & DROP LOGIC (Kéo Thả Gốc)
// ==========================================
const isDragging = ref(false);

const handleDragStart = (event: DragEvent, card: KanbanCard) => {
  isDragging.value = true;
  // Lưu thông tin thẻ vào dataTransfer để xử lý lúc Drop
  if (event.dataTransfer) {
    event.dataTransfer.setData('cardId', card.id.toString());
    event.dataTransfer.setData('version', card.version.toString());
  }
};

const handleDrop = (event: DragEvent, targetStageCode: string) => {
  isDragging.value = false;
  if (!event.dataTransfer) return;

  const cardId = Number(event.dataTransfer.getData('cardId'));
  const version = Number(event.dataTransfer.getData('version'));

  if (cardId) {
    // Gọi store để cập nhật UI và bắn WebSocket
    kanbanStore.moveCardWs(cardId, targetStageCode, version);
  }
};

// ==========================================
// THÙNG RÁC (MARK LOST) LOGIC
// ==========================================
const showLostModal = ref(false);
const isLosing = ref(false);
const cardToDrop = ref<KanbanCard | null>(null);
const lostForm = ref({ reasonId: null as number | null, note: '' });

const handleDropToTrash = (event: DragEvent) => {
  isDragging.value = false;
  if (!event.dataTransfer) return;

  const cardId = Number(event.dataTransfer.getData('cardId'));
  
  // Tìm thẻ trong danh sách để hiển thị tên
  for (const stage of kanbanStore.stages) {
    const card = stage.cards.find(c => c.id === cardId);
    if (card) {
      cardToDrop.value = card;
      lostForm.value = { reasonId: null, note: '' };
      showLostModal.value = true;
      break;
    }
  }
};

const submitMarkLost = async () => {
  if (!lostForm.value.reasonId || !cardToDrop.value) {
    ElMessage.warning('Vui lòng chọn lý do thất bại!');
    return;
  }
  
  isLosing.value = true;
  try {
    const res = await KanbanService.markLost(cardToDrop.value.id, {
      lost_reason_id: lostForm.value.reasonId,
      note: lostForm.value.note
    });
    
    if (res.code === 1000) {
      ElMessage.success('Đã đánh rớt thẻ thành công');
      showLostModal.value = false;
      // Load lại board để loại bỏ thẻ (hoặc làm optimistic UI xóa khỏi list)
      kanbanStore.fetchBoard(PIPELINE_ID);
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Lỗi khi đánh rớt thẻ');
  } finally {
    isLosing.value = false;
  }
};

// ==========================================
// TIỆN ÍCH
// ==========================================
const getLeadTypeColor = (type: string) => {
  switch (type) {
    case 'HOT': return 'border-l-red-500';
    case 'WARM': return 'border-l-yellow-400';
    default: return 'border-l-gray-400';
  }
};

const openLeadDetail = (leadId: number) => {
  // Chuyển hướng sang màn hình Chi tiết Khách hàng
  // router.push(`/portal/leads/${leadId}`);
  console.log("Mở chi tiết thẻ:", leadId);
};
</script>

<style scoped>
/* Vuốt mượt, ẩn thanh cuộn thô kệch */
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 4px;
}
</style>