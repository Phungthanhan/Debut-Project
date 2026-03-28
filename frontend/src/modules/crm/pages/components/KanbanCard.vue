<template>
  <div 
    v-if="card"
    @click="$emit('click-card', card)"
    class="bg-white rounded-[12px] p-5 border border-gray-200 hover:shadow-lg transition-all duration-200 cursor-pointer relative"
    :class="{'ring-2 ring-red-400': isViolated, 'flash-highlight': card.isFlashing}"
  >
    <div class="flex justify-between items-start">
      <div class="flex items-center gap-3">
        <img v-if="card.avatar" :src="card.avatar" class="w-10 h-10 rounded-full object-cover shadow-sm" />
        <div v-else class="w-10 h-10 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center font-bold text-sm shadow-sm">
          {{ getInitials(card.studentName) }}
        </div>
        <div>
          <h4 class="font-bold text-[14px] text-gray-900 leading-tight">{{ card.studentName || 'Khách hàng ẩn' }}</h4>
          <span class="text-[11px] font-medium" :class="isViolated ? 'text-red-500' : 'text-gray-400'">
            SLA: {{ slaCountdown }}
          </span>
        </div>
      </div>
      <button class="text-gray-400 hover:text-gray-600"><el-icon><MoreFilled /></el-icon></button>
    </div>

    <div class="mt-4 space-y-2">
      <div class="flex items-center gap-2.5 text-[13px] text-gray-500">
        <el-icon class="text-gray-400"><Phone /></el-icon>
        <span>{{ card.phone || 'Chưa cập nhật SĐT' }}</span>
      </div>
      <div class="flex items-center gap-2.5 text-[13px] text-gray-500">
        <el-icon class="text-gray-400"><Message /></el-icon>
        <span class="truncate">{{ card.email || 'Chưa cập nhật Email' }}</span>
      </div>
    </div>

    <div class="mt-4 flex flex-wrap items-center gap-2">
      <span class="px-2.5 py-1 text-[11px] font-bold rounded-md" :class="getLabelColor(card.leadType)">
        {{ getLabelText(card.leadType) }}
      </span>
      
      <div class="ml-auto flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
        <el-tooltip content="Gọi điện" placement="top">
          <button @click.stop="$emit('call', card)" class="p-1.5 rounded bg-green-50 text-green-600 hover:bg-green-500 hover:text-white transition-colors"><el-icon><Phone /></el-icon></button>
        </el-tooltip>
        <el-tooltip content="Nhắn Zalo/Email" placement="top">
          <button @click.stop="$emit('message', card)" class="p-1.5 rounded bg-blue-50 text-blue-600 hover:bg-blue-500 hover:text-white transition-colors"><el-icon><ChatDotRound /></el-icon></button>
        </el-tooltip>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onBeforeUnmount } from 'vue';
import { MoreFilled, Phone, Message, ChatDotRound } from '@element-plus/icons-vue';
// 🔥 Xóa LeadStage
import { LeadType, SlaStatus, type KanbanCard } from '../../services/crm-kanban.service';

// 🔥 props.stageCode giờ đây là kiểu String (ID cột) thay vì Enum
const props = defineProps<{ card?: KanbanCard; stageCode?: string; }>();
defineEmits<{ (e: 'click-card', c: KanbanCard): void; (e: 'call', c: KanbanCard): void; (e: 'message', c: KanbanCard): void; }>();

const isViolated = computed(() => props.card?.slaStatus === SlaStatus.VIOLATED);
const getInitials = (name?: string) => name ? name.trim().charAt(0).toUpperCase() : 'U';

// Việt hóa Label
const getLabelColor = (type?: LeadType) => {
  if (type === LeadType.HOT) return 'bg-orange-50 text-orange-600'; 
  if (type === LeadType.WARM) return 'bg-cyan-50 text-cyan-600'; 
  return 'bg-gray-100 text-gray-600'; 
};
const getLabelText = (type?: LeadType) => {
  if (type === LeadType.HOT) return 'Ưu tiên cao';
  if (type === LeadType.WARM) return 'Đang chăm sóc';
  return 'Chưa phản hồi';
};

// Đếm ngược SLA
const slaCountdown = ref('--:--');
let timerInterval: ReturnType<typeof setInterval> | null = null;

const updateSlaCountdown = () => {
  // 🔥 FIX: Nếu thẻ không có slaDeadline (thường là khi chốt xong backend sẽ set null), thì không đếm nữa.
  if (!props.card?.slaDeadline) { 
    slaCountdown.value = 'Không có/Hoàn thành'; 
    return; 
  }
  
  const distance = new Date(props.card.slaDeadline).getTime() - new Date().getTime();
  const isPast = distance < 0;
  const absDistance = Math.abs(distance);
  
  const hours = Math.floor(absDistance / (1000 * 60 * 60));
  const minutes = Math.floor((absDistance % (1000 * 60 * 60)) / (1000 * 60));
  
  slaCountdown.value = isPast ? `Quá hạn ${hours}h ${minutes}p` : `Còn ${hours}h ${minutes}p`;
};

onMounted(() => { updateSlaCountdown(); timerInterval = setInterval(updateSlaCountdown, 60000); });
onBeforeUnmount(() => { if (timerInterval) clearInterval(timerInterval); });
</script>

<style scoped>
/* 🔥 YÊU CẦU 1: HIỆU ỨNG CHỚP SÁNG (FLASH GREEN) */
.flash-highlight { animation: flashEffect 3s cubic-bezier(0.4, 0, 0.2, 1); }
@keyframes flashEffect {
  0% { background-color: #dcfce7; border-color: #22c55e; transform: scale(1.02); box-shadow: 0 10px 25px rgba(34, 197, 94, 0.3); }
  100% { background-color: white; border-color: #e5e7eb; transform: scale(1); box-shadow: none; }
}
</style>