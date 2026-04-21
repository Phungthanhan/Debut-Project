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

        <div class="flex gap-4 items-center">
          <el-radio-group v-model="inputMode" size="default" class="mr-2 shadow-sm">
            <el-radio-button label="FREE" class="font-bold text-green-600">Đăng ký Rảnh</el-radio-button>
            <el-radio-button label="BUSY" class="font-bold text-red-500">Báo Bận (Nghỉ)</el-radio-button>
          </el-radio-group>

          <span class="text-sm font-bold text-gray-400">Thao tác nhanh:</span>
          <el-button size="small" @click="selectQuickly('EVENING')" round>Tối T2 - T6</el-button>
          <el-button size="small" @click="selectQuickly('WEEKEND')" round>Cuối tuần</el-button>
          <el-button size="small" type="danger" plain @click="clearAllUnlocked" round>Xóa sạch</el-button>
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
                class="col-span-1 h-24 rounded-xl border-2 transition-all duration-150 relative overflow-hidden flex flex-col items-center justify-center select-none"
                :class="getCellClass(day.dateStr!, time)"
                @mousedown.prevent="startDrag(day.dateStr!, time)"
                @mouseenter="onDrag(day.dateStr!, time)"
                @mouseup="endDrag"
              >
                <template v-if="isSlotBusy(day.dateStr!, time)">
                  <div class="absolute inset-0 bg-red-400 opacity-10"></div>
                  <el-icon class="text-2xl text-red-500 mb-1 relative z-10"><CircleCloseFilled /></el-icon>
                  <span class="text-[11px] font-bold text-red-700 relative z-10 uppercase tracking-wide">Báo bận</span>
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
import { Sunrise, Sunny, Moon, CircleCheckFilled, CircleCloseFilled, Check, ArrowLeft, ArrowRight, Refresh } from '@element-plus/icons-vue';

const store = useCoachingGroupStore();

// ==== CẤU HÌNH THỜI GIAN ====
const timeSlots = [
  { id: 'MORNING', name: 'Sáng', startH: '08:00:00', endH: '12:00:00', icon: Sunrise },
  { id: 'AFTERNOON', name: 'Chiều', startH: '12:00:00', endH: '18:00:00', icon: Sunny }, 
  { id: 'EVENING', name: 'Tối', startH: '18:00:00', endH: '22:00:00', icon: Moon }
];

// Hàm phụ trợ dịch giờ sang ID buổi
const mapTimeToId = (timeStr: string) => {
  const hour = parseInt(timeStr.split(':')[0]!);
  if(hour >= 8 && hour < 12) return 'MORNING'; 
  if(hour >= 12 && hour < 18) return 'AFTERNOON'; 
  if(hour >= 18) return 'EVENING';
  return null;
}

// ==== STATE ====
const inputMode = ref<'FREE' | 'BUSY'>('FREE'); // Chế độ thao tác
const currentDate = ref(new Date()); 
const selectedSlots = ref<Set<string>>(new Set()); // Lưu các ô Rảnh
const busySlots = ref<Set<string>>(new Set());     // Lưu các ô Bận

// Logic Kéo thả
const isDragging = ref(false);
const dragMode = ref(true); // true = Đang bôi màu, false = Đang tẩy xóa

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
const isSlotBusy = (dateStr: string, time: any) => busySlots.value.has(getCellKey(dateStr, time.id));

const getCellClass = (dateStr: string, time: any) => {
  if (isSlotBusy(dateStr, time)) return 'bg-white border-red-400 cursor-pointer shadow-[0_0_0_2px_rgba(239,68,68,0.2)]';
  if (isSlotSelected(dateStr, time)) return 'bg-white border-green-500 cursor-pointer shadow-[0_0_0_2px_rgba(34,197,94,0.2)]';
  
  // Hover effect thay đổi theo chế độ công tắc
  return inputMode.value === 'FREE' 
    ? 'bg-white border-gray-100 hover:border-green-300 hover:bg-green-50/30 cursor-pointer'
    : 'bg-white border-gray-100 hover:border-red-300 hover:bg-red-50/30 cursor-pointer';
};

const applyDragToKey = (key: string) => {
  if (inputMode.value === 'FREE') {
    if (dragMode.value) {
      selectedSlots.value.add(key);
      busySlots.value.delete(key); // Rảnh thì đè mất Bận
    } else {
      selectedSlots.value.delete(key);
    }
  } else {
    if (dragMode.value) {
      busySlots.value.add(key);
      selectedSlots.value.delete(key); // Bận thì đè mất Rảnh
    } else {
      busySlots.value.delete(key);
    }
  }
};

const startDrag = (dateStr: string, time: any) => {
  isDragging.value = true;
  const key = getCellKey(dateStr, time.id);
  
  // Xác định xem cú click đầu tiên là bôi hay tẩy
  if (inputMode.value === 'FREE') {
    dragMode.value = !selectedSlots.value.has(key); 
  } else {
    dragMode.value = !busySlots.value.has(key);
  }
  
  applyDragToKey(key);
};

const onDrag = (dateStr: string, time: any) => {
  if (!isDragging.value) return;
  applyDragToKey(getCellKey(dateStr, time.id));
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
      
      if (action === 'EVENING' && time.id === 'EVENING' && !isWeekend) {
        applyDragQuickly(key);
      } else if (action === 'WEEKEND' && isWeekend) {
        applyDragQuickly(key);
      }
    });
  });
};

const applyDragQuickly = (key: string) => {
  if (inputMode.value === 'FREE') {
    selectedSlots.value.add(key);
    busySlots.value.delete(key);
  } else {
    busySlots.value.add(key);
    selectedSlots.value.delete(key);
  }
};

const clearAllUnlocked = () => {
  selectedSlots.value.clear();
  busySlots.value.clear();
};

// ==== TƯƠNG TÁC API ====
const loadData = async () => {
  await store.fetchMyAvailabilities(true);
  
  selectedSlots.value.clear();
  busySlots.value.clear();

  if (store.myAvailabilities && store.myAvailabilities.length > 0) {
    store.myAvailabilities.forEach((slot: any) => {
      const startTimeRaw = slot.start_time || slot.startTime; 
      if (!startTimeRaw) return;

      const [dateStr, timeStr] = startTimeRaw.split('T');
      const timeId = mapTimeToId(timeStr);

      if (timeId) {
        const key = getCellKey(dateStr, timeId);
        const isLocked = slot.is_locked || slot.isLocked;
        
        // Phân loại Rảnh / Bận từ Backend nạp lên
        if (isLocked) {
          busySlots.value.add(key);
        } else {
          selectedSlots.value.add(key);
        }
      }
    });
  }
};

const formatSlotForApi = (key: string, isLocked: boolean, reason: string) => {
  const [dateStr, timeId] = key.split('|');
  const timeDef = timeSlots.find(t => t.id === timeId);
  return {
    start_time: `${dateStr}T${timeDef?.startH}`, 
    end_time: `${dateStr}T${timeDef?.endH}`,
    is_locked: isLocked, 
    reason: `${reason} ${timeDef?.name} ngày ${dateStr}`
  };
};

const handleSave = async () => {
  // Gộp chung 2 mảng Rảnh và Bận
  const payloadAvailable = Array.from(selectedSlots.value).map(key => formatSlotForApi(key, false, 'Rảnh'));
  const payloadBusy = Array.from(busySlots.value).map(key => formatSlotForApi(key, true, 'Báo bận'));
  
  const finalPayload = [...payloadAvailable, ...payloadBusy];
  await store.saveAvailabilities(finalPayload);
};

onMounted(() => {
  loadData();
});
</script>