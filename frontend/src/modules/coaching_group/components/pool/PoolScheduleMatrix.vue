<template>
  <div class="animate-in fade-in duration-300 relative">
    
    <div v-if="loading" class="absolute inset-0 bg-white/60 backdrop-blur-[2px] z-20 flex items-center justify-center rounded-2xl">
      <div class="flex flex-col items-center gap-2">
        <el-icon class="is-loading text-3xl text-orange-500"><Loading /></el-icon>
        <span class="text-sm font-bold text-gray-600">Đang đồng bộ dữ liệu lịch...</span>
      </div>
    </div>

    <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
      <div class="p-6 border-b border-gray-100 bg-gray-50/50 flex flex-col md:flex-row md:justify-between md:items-center gap-4">
        <div>
          <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
            <el-icon class="text-orange-500"><Calendar /></el-icon> Ma trận Lịch rảnh Học viên
          </h3>
          <p class="text-xs text-gray-500 mt-1">Hệ thống tự động gom nhóm học viên đang chờ theo khung giờ rảnh chung.</p>
        </div>
        <div class="flex items-center gap-3 text-xs font-medium text-gray-500 bg-white px-4 py-2.5 rounded-xl border border-gray-200 shadow-sm">
          <div class="flex items-center gap-1.5"><div class="w-3.5 h-3.5 bg-gray-50 border border-dashed border-gray-300 rounded-sm"></div> Trống (0)</div>
          <div class="flex items-center gap-1.5"><div class="w-3.5 h-3.5 bg-blue-50 border border-blue-200 rounded-sm"></div> Ít (1-4)</div>
          <div class="flex items-center gap-1.5"><div class="w-3.5 h-3.5 bg-indigo-500 border border-indigo-600 rounded-sm shadow-inner"></div> Điểm nóng (5+)</div>
        </div>
      </div>
      
      <div class="overflow-x-auto p-6">
        <table class="w-full text-sm text-left">
          <thead class="text-xs text-gray-500 uppercase bg-gray-50 rounded-xl">
            <tr>
              <th class="px-6 py-4 font-bold text-center rounded-tl-xl w-32 border-b border-gray-100">Ca học</th>
              <th v-for="dayKey in weekDays" :key="dayKey" class="px-4 py-4 font-bold text-center border-b border-gray-100">
                {{ formatDay(dayKey) }}
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-50">
            <tr class="hover:bg-blue-50/30 transition-colors">
              <td class="px-6 py-4 font-bold text-gray-700 text-center border-r border-gray-50 bg-gray-50/30">
                Sáng<br><span class="text-xs font-normal text-gray-400">08:00 - 11:30</span>
              </td>
              <td v-for="dayKey in weekDays" :key="'MORNING-'+dayKey" class="p-2">
                <div 
                  class="h-[72px] rounded-xl flex flex-col items-center justify-center transition-all duration-300"
                  :class="[
                    scheduleMatrix[dayKey].MORNING === 0 ? 'bg-gray-50/50 border-2 border-dashed border-gray-200 text-gray-300 cursor-not-allowed' : getHeatmapColor(scheduleMatrix[dayKey].MORNING),
                    scheduleMatrix[dayKey].MORNING > 0 ? 'cursor-pointer hover:-translate-y-1 hover:shadow-lg active:scale-95' : ''
                  ]"
                  @click="emitOpenCell(dayKey, 'MORNING', scheduleMatrix[dayKey].MORNING)"
                >
                  <span class="text-2xl font-black leading-none tracking-tighter" :class="{'opacity-50': scheduleMatrix[dayKey].MORNING === 0}">
                    {{ scheduleMatrix[dayKey].MORNING }}
                  </span>
                  <span class="text-[9px] uppercase font-bold mt-1" :class="{'opacity-40': scheduleMatrix[dayKey].MORNING === 0, 'opacity-80': scheduleMatrix[dayKey].MORNING > 0}">Học viên</span>
                </div>
              </td>
            </tr>

            <tr class="hover:bg-blue-50/30 transition-colors">
              <td class="px-6 py-4 font-bold text-gray-700 text-center border-r border-gray-50 bg-gray-50/30">
                Chiều<br><span class="text-xs font-normal text-gray-400">13:30 - 17:00</span>
              </td>
              <td v-for="dayKey in weekDays" :key="'AFTERNOON-'+dayKey" class="p-2">
                <div 
                  class="h-[72px] rounded-xl flex flex-col items-center justify-center transition-all duration-300"
                  :class="[
                    scheduleMatrix[dayKey].AFTERNOON === 0 ? 'bg-gray-50/50 border-2 border-dashed border-gray-200 text-gray-300 cursor-not-allowed' : getHeatmapColor(scheduleMatrix[dayKey].AFTERNOON),
                    scheduleMatrix[dayKey].AFTERNOON > 0 ? 'cursor-pointer hover:-translate-y-1 hover:shadow-lg active:scale-95' : ''
                  ]"
                  @click="emitOpenCell(dayKey, 'AFTERNOON', scheduleMatrix[dayKey].AFTERNOON)"
                >
                  <span class="text-2xl font-black leading-none tracking-tighter" :class="{'opacity-50': scheduleMatrix[dayKey].AFTERNOON === 0}">
                    {{ scheduleMatrix[dayKey].AFTERNOON }}
                  </span>
                  <span class="text-[9px] uppercase font-bold mt-1" :class="{'opacity-40': scheduleMatrix[dayKey].AFTERNOON === 0, 'opacity-80': scheduleMatrix[dayKey].AFTERNOON > 0}">Học viên</span>
                </div>
              </td>
            </tr>

            <tr class="hover:bg-blue-50/30 transition-colors">
              <td class="px-6 py-4 font-bold text-gray-700 text-center border-r border-gray-50 bg-gray-50/30">
                Tối<br><span class="text-xs font-normal text-gray-400">19:00 - 21:30</span>
              </td>
              <td v-for="dayKey in weekDays" :key="'EVENING-'+dayKey" class="p-2">
                <div 
                  class="h-[72px] rounded-xl flex flex-col items-center justify-center transition-all duration-300"
                  :class="[
                    scheduleMatrix[dayKey].EVENING === 0 ? 'bg-gray-50/50 border-2 border-dashed border-gray-200 text-gray-300 cursor-not-allowed' : getHeatmapColor(scheduleMatrix[dayKey].EVENING),
                    scheduleMatrix[dayKey].EVENING > 0 ? 'cursor-pointer hover:-translate-y-1 hover:shadow-lg active:scale-95' : ''
                  ]"
                  @click="emitOpenCell(dayKey, 'EVENING', scheduleMatrix[dayKey].EVENING)"
                >
                  <span class="text-2xl font-black leading-none tracking-tighter" :class="{'opacity-50': scheduleMatrix[dayKey].EVENING === 0}">
                    {{ scheduleMatrix[dayKey].EVENING }}
                  </span>
                  <span class="text-[9px] uppercase font-bold mt-1" :class="{'opacity-40': scheduleMatrix[dayKey].EVENING === 0, 'opacity-80': scheduleMatrix[dayKey].EVENING > 0}">Học viên</span>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue';
import { Calendar, Loading } from '@element-plus/icons-vue';
import AdminService from '@/modules/coaching_group/services/admin.service'; 
import { ElMessage } from 'element-plus';

const emit = defineEmits(['open-cell']);

// 🔥 BƯỚC 1: NHẬN PROPS TỪ COMPONENT CHA
const props = defineProps<{
  pathwayId?: number | null;
}>();

const loading = ref(false);

type DayKey = 'MON' | 'TUE' | 'WED' | 'THU' | 'FRI' | 'SAT' | 'SUN';
const weekDays: DayKey[] = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];

interface ShiftCount {
  MORNING: number;
  AFTERNOON: number;
  EVENING: number;
}

const scheduleMatrix = reactive<Record<DayKey, ShiftCount>>({
  'MON': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'TUE': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'WED': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'THU': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'FRI': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'SAT': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
  'SUN': { MORNING: 0, AFTERNOON: 0, EVENING: 0 },
});

// 🔥 BƯỚC 2: CẬP NHẬT HÀM FETCH ĐỂ GỬI KÈM PARAM LỌC LỘ TRÌNH
const fetchScheduleCounts = async () => {
  loading.value = true;
  
  try {
    // TRUYỀN PARAM TỪ PROPS VÀO API
    const res: any = await AdminService.getScheduleHeatmap(props.pathwayId || undefined);
    
    let realData: any[] = [];
    if (Array.isArray(res)) realData = res;
    else if (res && Array.isArray(res.result)) realData = res.result;
    else if (res?.data && Array.isArray(res.data.result)) realData = res.data.result;

    // Reset sạch dữ liệu Ma trận về 0
    weekDays.forEach(day => {
      scheduleMatrix[day].MORNING = 0;
      scheduleMatrix[day].AFTERNOON = 0;
      scheduleMatrix[day].EVENING = 0;
    });

    // Rót dữ liệu
    realData.forEach((item: any) => {
      const rawDay = String(item.dayOfWeek || item.day_of_week || '').toUpperCase();
      const rawSlot = String(item.timeSlot || item.time_slot || '').toUpperCase();
      const total = parseInt(item.studentCount || item.student_count || '0', 10);

      const validDay = weekDays.find(d => rawDay.includes(d));
      if (!validDay) return;

      let normalizedSlot: 'MORNING' | 'AFTERNOON' | 'EVENING' = 'EVENING'; 

      if (rawSlot.includes('MORNING') || rawSlot.includes('SÁNG')) {
        normalizedSlot = 'MORNING';
      } else if (rawSlot.includes('AFTERNOON') || rawSlot.includes('CHIỀU')) {
        normalizedSlot = 'AFTERNOON';
      } else if (rawSlot.includes('EVENING') || rawSlot.includes('TỐI') || rawSlot.includes('FLE_')) {
        normalizedSlot = 'EVENING';
      } else {
        const match = rawSlot.match(/^(\d{1,2}):/);
        if (match && match[1]) {
          const hour = parseInt(String(match[1]), 10);
          if (hour >= 5 && hour < 12) normalizedSlot = 'MORNING';
          else if (hour >= 12 && hour < 18) normalizedSlot = 'AFTERNOON';
          else normalizedSlot = 'EVENING';
        }
      }

      scheduleMatrix[validDay][normalizedSlot] += total;
    });

  } catch (error: any) {
    ElMessage.error('Lỗi khi lấy dữ liệu Lịch rảnh.');
  } finally {
    loading.value = false;
  }
};

const formatDay = (day: string) => {
  const map: Record<string, string> = { 
    MON: 'Thứ 2', TUE: 'Thứ 3', WED: 'Thứ 4', 
    THU: 'Thứ 5', FRI: 'Thứ 6', SAT: 'Thứ 7', SUN: 'Chủ Nhật' 
  };
  return map[day] || day;
};

const getHeatmapColor = (count: number) => {
  if (count >= 5) return 'bg-indigo-500 text-white border-2 border-indigo-600 shadow-indigo-200/50';
  if (count >= 1) return 'bg-blue-50 text-blue-900 border-2 border-blue-200';
  return '';
};

// 🔥 BƯỚC 3: TRUYỀN CẢ PATHWAY_ID LÊN CHO THẺ CHA (Dùng cho Modal kéo thả)
const emitOpenCell = (day: string, shift: string, count: number) => {
  if (count === 0) return;
  emit('open-cell', { 
    day, 
    shift, 
    count, 
    isSchedule: true,
    pathwayId: props.pathwayId // Đưa param này lên để Admin.store có thể gọi API chi tiết học viên
  });
};

// 🔥 BƯỚC 4: THEO DÕI SỰ THAY ĐỔI CỦA PROPS
watch(() => props.pathwayId, () => {
  fetchScheduleCounts();
});

onMounted(() => {
  fetchScheduleCounts();
});
</script>