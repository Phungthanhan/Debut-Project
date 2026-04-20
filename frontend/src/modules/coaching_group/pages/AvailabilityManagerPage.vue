<template>
  <div class="min-h-screen bg-gray-50 py-8 px-4 sm:px-6 lg:px-8 select-none">
    <div class="max-w-6xl mx-auto">
      
      <div class="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-6">
        <div>
          <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">Quản lý Lịch rảnh</h1>
          <p class="text-gray-500 mt-2">Đăng ký thời gian bạn có thể nhận lớp. Nhấn giữ chuột và kéo để chọn nhanh nhiều ô.</p>
        </div>
        <div class="flex gap-3">
          <el-button @click="loadData" icon="Refresh" :loading="store.loadingAvailability">Tải lại lịch</el-button>
          <el-button type="primary" @click="handleSave" :loading="store.savingAvailability" class="font-bold shadow-lg shadow-indigo-200">
            <el-icon class="mr-1"><Check /></el-icon> Lưu Lịch Tuần Này
          </el-button>
        </div>
      </div>

      <div class="bg-white p-4 rounded-t-3xl border border-gray-200 border-b-0 flex flex-wrap justify-between items-center gap-4">
        
        <div class="flex items-center gap-4">
          <el-button-group>
            <el-button icon="ArrowLeft" @click="changeWeek(-1)">Tuần trước</el-button>
            <el-button @click="goToCurrentWeek">Tuần này</el-button>
            <el-button @click="changeWeek(1)">Tuần sau <el-icon class="ml-1"><ArrowRight /></el-icon></el-button>
          </el-button-group>
          <span class="font-bold text-indigo-700 bg-indigo-50 px-4 py-1.5 rounded-full text-sm">
            {{ weekLabel }}
          </span>
        </div>

        <div class="flex gap-2 items-center">
          <span class="text-sm font-bold text-gray-400 mr-2">Thao tác nhanh:</span>
          <el-button size="small" @click="selectQuickly('EVENING')" round>Tối T2 - T6</el-button>
          <el-button size="small" @click="selectQuickly('WEEKEND')" round>Cuối tuần</el-button>
          <el-button size="small" type="danger" plain @click="clearAllUnlocked" round>Xóa rảnh tuần này</el-button>
        </div>
      </div>

      <div class="bg-white rounded-b-3xl shadow-sm border border-gray-200 overflow-hidden" @mouseleave="endDrag">
        <div class="p-6 overflow-x-auto">
          <div class="min-w-[800px]">
            
            <div class="grid grid-cols-8 gap-3 mb-4">
              <div class="col-span-1"></div>
              <div v-for="day in currentWeekDates" :key="day.dateStr" class="col-span-1 text-center bg-gray-50 py-3 rounded-xl border border-gray-100">
                <div class="font-bold text-gray-700">{{ day.dayName }}</div>
                <div class="text-xs mt-1" :class="day.isToday ? 'text-indigo-600 font-bold bg-indigo-100 px-2 py-0.5 rounded-full inline-block' : 'text-gray-500'">
                  {{ day.dateLabel }}
                </div>
              </div>
            </div>

            <div v-for="time in timeSlots" :key="time.id" class="grid grid-cols-8 gap-3 mb-3">
              <div class="col-span-1 flex flex-col items-center justify-center bg-indigo-50/50 rounded-xl p-2 border border-indigo-50">
                <span class="font-bold text-indigo-900">{{ time.name }}</span>
                <span class="text-[11px] font-medium text-indigo-400 mt-1">{{ time.startH.substring(0,5) }} - {{ time.endH.substring(0,5) }}</span>
              </div>
              
              <div 
                v-for="day in currentWeekDates" 
                :key="day.dateStr + time.id" 
                class="col-span-1 h-24 rounded-xl border-2 transition-all duration-150 relative overflow-hidden flex flex-col items-center justify-center"
                :class="getCellClass(day.dateStr!, time)"
                @mousedown.prevent="startDrag(day.dateStr!, time)"
                @mouseenter="onDrag(day.dateStr!, time)"
                @mouseup="endDrag"
              >
                <template v-if="isSlotLocked(day.dateStr!, time)">
                  <el-icon class="text-2xl text-red-500 mb-1"><Lock /></el-icon>
                  <span class="text-[11px] font-bold text-red-700 text-center px-1 uppercase tracking-wide">Đã có lịch</span>
                </template>

                <template v-else-if="isSlotSelected(day.dateStr!, time)">
                  <div class="absolute inset-0 bg-green-400 opacity-10"></div>
                  <el-icon class="text-2xl text-green-500 mb-1 relative z-10"><CircleCheckFilled /></el-icon>
                  <span class="text-[11px] font-bold text-green-700 relative z-10 uppercase tracking-wide">Rảnh</span>
                </template>

                <template v-else>
                  <el-icon class="text-2xl text-gray-300 mb-1"><component :is="time.icon" /></el-icon>
                  <span class="text-[11px] font-medium text-gray-400 uppercase tracking-wide">Trống</span>
                </template>
              </div>

            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { Sunrise, Sunny, Moon, CircleCheckFilled, Lock, Check, ArrowLeft, ArrowRight, Refresh } from '@element-plus/icons-vue';

const store = useCoachingGroupStore();

// ==== CẤU HÌNH THỜI GIAN ====
const timeSlots = [
  { id: 'MORNING', name: 'Sáng', startH: '08:00:00', endH: '12:00:00', icon: Sunrise },
  { id: 'AFTERNOON', name: 'Chiều', startH: '12:00:00', endH: '18:00:00', icon: Sunny }, // Sửa startH thành 12, endH thành 18
  { id: 'EVENING', name: 'Tối', startH: '18:00:00', endH: '22:00:00', icon: Moon }
];

// Hàm phụ trợ dịch giờ sang ID buổi
const mapTimeToId = (timeStr: string) => {
  const hour = parseInt(timeStr.split(':')[0]!);
  // Khớp chính xác với startH mới cấu hình ở trên
  if(hour >= 8 && hour < 12) return 'MORNING'; 
  if(hour >= 12 && hour < 18) return 'AFTERNOON'; 
  if(hour >= 18) return 'EVENING';
  return null;
}

// ==== STATE ====
const currentDate = ref(new Date()); 
const selectedSlots = ref<Set<string>>(new Set()); 
const lockedSlots = ref<Set<string>>(new Set()); 

// Logic Kéo thả
const isDragging = ref(false);
const dragMode = ref(true); // true = Bôi đen (Rảnh), false = Tẩy xóa (Bận)

// ==== LOGIC TÍNH TOÁN NGÀY THÁNG ====
const getStartOfWeek = (date: Date) => {
  const d = new Date(date);
  const day = d.getDay() || 7; 
  d.setDate(d.getDate() - day + 1);
  d.setHours(0, 0, 0, 0);
  return d;
};

const currentWeekDates = computed(() => {
  const start = getStartOfWeek(currentDate.value);
  const days = [];
  const dayNames = ['Chủ Nhật', 'Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7'];
  
  // Điều chỉnh timezone bù trừ để toISOString() không bị lệch ngày
  const offset = new Date().getTimezoneOffset() * 60000;
  const todayStr = new Date(Date.now() - offset).toISOString().split('T')[0];

  for (let i = 0; i < 7; i++) {
    const d = new Date(start);
    d.setDate(start.getDate() + i);
    const dateStr = new Date(d.getTime() - offset).toISOString().split('T')[0]; 
    
    days.push({
      dateStr,
      dayName: dayNames[d.getDay()],
      dateLabel: `${d.getDate()}/${d.getMonth() + 1}`,
      isToday: dateStr === todayStr
    });
  }
  return days;
});

const weekLabel = computed(() => {
  const days = currentWeekDates.value;
  return `${days[0]!.dateLabel} - ${days[6]!.dateLabel}`;
});

// ==== LOGIC GIAO DIỆN KÉO THẢ ====
const getCellKey = (dateStr: string, timeId: string) => `${dateStr}|${timeId}`;

const isSlotSelected = (dateStr: string, time: any) => selectedSlots.value.has(getCellKey(dateStr, time.id));
const isSlotLocked = (dateStr: string, time: any) => lockedSlots.value.has(getCellKey(dateStr, time.id));

const getCellClass = (dateStr: string, time: any) => {
  if (isSlotLocked(dateStr, time)) return 'bg-red-50 border-red-200 cursor-not-allowed opacity-90';
  if (isSlotSelected(dateStr, time)) return 'bg-white border-green-500 cursor-pointer shadow-[0_0_0_2px_rgba(34,197,94,0.2)]';
  return 'bg-white border-gray-100 hover:border-indigo-300 hover:bg-indigo-50/30 cursor-pointer';
};

const startDrag = (dateStr: string, time: any) => {
  if (isSlotLocked(dateStr, time)) return; 
  
  isDragging.value = true;
  const key = getCellKey(dateStr, time.id);
  dragMode.value = !selectedSlots.value.has(key); 
  
  if (dragMode.value) selectedSlots.value.add(key);
  else selectedSlots.value.delete(key);
};

const onDrag = (dateStr: string, time: any) => {
  if (!isDragging.value || isSlotLocked(dateStr, time)) return;
  const key = getCellKey(dateStr, time.id);
  
  if (dragMode.value) selectedSlots.value.add(key);
  else selectedSlots.value.delete(key);
};

const endDrag = () => { isDragging.value = false; };
window.addEventListener('mouseup', endDrag);

// ==== THAO TÁC NHANH ====
const changeWeek = (offset: number) => {
  const d = new Date(currentDate.value);
  d.setDate(d.getDate() + offset * 7);
  currentDate.value = d;
  loadData();
};
const goToCurrentWeek = () => { currentDate.value = new Date(); loadData(); };

const selectQuickly = (action: string) => {
  currentWeekDates.value.forEach(day => {
    const isWeekend = day.dayName === 'Thứ 7' || day.dayName === 'Chủ Nhật';
    
    timeSlots.forEach(time => {
      const key = getCellKey(day.dateStr!, time.id);
      if (lockedSlots.value.has(key)) return;

      if (action === 'EVENING' && time.id === 'EVENING' && !isWeekend) {
        selectedSlots.value.add(key);
      } else if (action === 'WEEKEND' && isWeekend) {
        selectedSlots.value.add(key);
      }
    });
  });
};

const clearAllUnlocked = () => {
  const newSet = new Set<string>();
  selectedSlots.value.forEach(key => {
    if (lockedSlots.value.has(key)) newSet.add(key);
  });
  selectedSlots.value = newSet;
};

// ==== TƯƠNG TÁC API ====
const loadData = async () => {
  await store.fetchMyAvailabilities(true);
  
  selectedSlots.value.clear();
  lockedSlots.value.clear();

  // Parse dữ liệu từ Backend đẩy lên UI
  if (store.myAvailabilities && store.myAvailabilities.length > 0) {
    store.myAvailabilities.forEach((slot: any) => {
      const startTimeRaw = slot.start_time || slot.startTime; // Bắt cả camelCase và snake_case
      if (!startTimeRaw) return;

      const [dateStr, timeStr] = startTimeRaw.split('T');
      const timeId = mapTimeToId(timeStr);

      if (timeId) {
        const key = getCellKey(dateStr, timeId);
        selectedSlots.value.add(key);
        
        const isLocked = slot.is_locked || slot.isLocked;
        if (isLocked) {
          lockedSlots.value.add(key);
        }
      }
    });
  }
};

const handleSave = async () => {
  // Biến Set UI thành mảng DTO cho Backend
  const payload = Array.from(selectedSlots.value).map(key => {
    const [dateStr, timeId] = key.split('|');
    const timeDef = timeSlots.find(t => t.id === timeId);
    
    return {
      start_time: `${dateStr}T${timeDef?.startH}`, 
      end_time: `${dateStr}T${timeDef?.endH}`,
      is_locked: false,
      reason: `Rảnh ${timeDef?.name} ngày ${dateStr}`
    };
  });

  // Gọi Store để Save (Store sẽ tự fetch lại data sau khi lưu xong)
  await store.saveAvailabilities(payload);
};

onMounted(() => {
  loadData();
});
</script>