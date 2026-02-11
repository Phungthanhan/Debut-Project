<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-8">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-end gap-6 mb-6">
        <div>
          <h1 class="text-3xl font-extrabold text-gray-800 tracking-tight">Lịch trình giảng dạy</h1>
          <p class="text-gray-500 mt-1">Quản lý các lớp học và phiên coaching của bạn.</p>
        </div>

        <div class="flex flex-col items-end gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-100">
           <div class="flex items-center gap-2">
              <el-radio-group v-model="viewMode" size="default" @change="handleViewModeChange">
                  <el-radio-button label="day">Theo Ngày</el-radio-button>
                  <el-radio-button label="range">Theo Kỳ</el-radio-button>
              </el-radio-group>
              
              <div class="w-px h-6 bg-gray-200 mx-1"></div>

              <template v-if="viewMode === 'day'">
                  <el-button-group>
                      <el-button :icon="ArrowLeft" @click="changeDate(-1)" />
                      <el-button @click="selectDate(new Date())" class="font-medium">Hôm nay</el-button>
                      <el-button :icon="ArrowRight" @click="changeDate(1)" />
                  </el-button-group>
                  <el-date-picker
                      v-model="selectedDate"
                      type="date"
                      :clearable="false"
                      format="DD/MM/YYYY"
                      @change="fetchSchedule"
                      style="width: 140px"
                  />
              </template>

              <template v-else>
                  <el-date-picker
                      v-model="dateRange"
                      type="daterange"
                      unlink-panels
                      range-separator="-"
                      start-placeholder="Bắt đầu"
                      end-placeholder="Kết thúc"
                      :shortcuts="rangeShortcuts"
                      format="DD/MM/YYYY"
                      @change="fetchSchedule"
                      style="width: 260px"
                  />
              </template>
              
              <el-button :loading="loading" @click="fetchSchedule" circle type="primary" plain>
                  <el-icon><Refresh /></el-icon>
              </el-button>
           </div>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-2">
          <div class="bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl p-4 text-white shadow-lg shadow-indigo-200">
              <div class="text-indigo-100 text-sm font-medium mb-1">Tổng slot dạy</div>
              <div class="text-3xl font-bold">{{ stats.total }}</div>
          </div>
          <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
              <div>
                  <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">Lớp học / Workshop</div>
                  <div class="text-2xl font-bold text-gray-800">{{ stats.classCount }}</div>
              </div>
              <div class="w-10 h-10 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center">
                  <el-icon size="20"><Reading /></el-icon>
              </div>
          </div>
          <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
              <div>
                  <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">Coaching 1-1</div>
                  <div class="text-2xl font-bold text-gray-800">{{ stats.coachingCount }}</div>
              </div>
              <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-600 flex items-center justify-center">
                  <el-icon size="20"><ChatDotRound /></el-icon>
              </div>
          </div>
          <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
              <div>
                  <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">Giờ giảng dạy</div>
                  <div class="text-2xl font-bold text-gray-800">~{{ stats.hours }}h</div>
              </div>
              <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center">
                   <el-icon size="20"><Timer /></el-icon>
              </div>
          </div>
      </div>
    </div>

    <div v-loading="loading" class="max-w-5xl mx-auto min-h-[400px]">
        
        <div v-if="!loading && schedule.length === 0" class="flex flex-col items-center justify-center py-20 bg-white rounded-2xl border border-dashed border-gray-300">
            <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mb-4">
                <el-icon class="text-4xl text-gray-300"><Calendar /></el-icon>
            </div>
            <h3 class="text-lg font-bold text-gray-700">Lịch trình trống</h3>
            <p class="text-gray-500 mb-6">Bạn không có lịch giảng dạy nào trong khoảng thời gian này.</p>
            <el-button type="primary" @click="switchToWeekView">
                Xem tuần này
            </el-button>
        </div>

        <div v-else class="space-y-8">
            <div v-for="(slots, dateKey) in groupedSchedule" :key="dateKey" class="relative">
                
                <div class="sticky top-0 z-10 bg-gray-50/95 backdrop-blur py-3 flex items-center gap-4 border-b border-gray-200/50 mb-4">
                    <div class="text-2xl font-bold text-gray-800">{{ getDayName(slots[0]!.start_time) }}</div>
                    <div class="text-sm font-medium text-gray-500 bg-white px-3 py-1 rounded-full shadow-sm border border-gray-200">
                        {{ formatDateFull(slots[0]!.start_time) }}
                    </div>
                    <div class="h-px flex-1 bg-gray-200"></div>
                </div>

                <div class="grid gap-4 pl-4 md:pl-0">
                    <div 
                        v-for="slot in slots" 
                        :key="slot.id + '-' + slot.subId"
                        class="group relative bg-white rounded-xl border border-gray-200 shadow-sm hover:shadow-lg hover:border-indigo-300 transition-all duration-300 cursor-pointer overflow-hidden"
                        @click="goToDashboard(slot.dashboard_url)"
                    >
                        <div class="absolute left-0 top-0 bottom-0 w-1.5" :class="getTypeColor(slot.type)"></div>

                        <div class="flex flex-col md:flex-row md:items-center p-5 pl-7 gap-5">
                            
                            <div class="flex flex-row md:flex-col items-center md:items-start gap-2 md:gap-0 min-w-[80px]">
                                <span class="text-xl font-bold text-gray-800">{{ formatTime(slot.start_time) }}</span>
                                <span class="text-xs text-gray-400 font-medium bg-gray-50 px-1.5 py-0.5 rounded">{{ formatTime(slot.end_time) }}</span>
                            </div>

                            <div class="flex-1">
                                <div class="flex items-center gap-2 mb-2">
                                    <el-tag :type="getTypeTag(slot.type)" effect="dark" size="small" class="font-bold border-none uppercase tracking-wider text-[10px]">
                                        {{ getTypeName(slot.type) }}
                                    </el-tag>
                                    
                                    <span v-if="slot.status === 'COMPLETED'" class="flex items-center text-xs font-bold text-green-600 bg-green-50 px-2 py-0.5 rounded-full">
                                        <el-icon class="mr-1"><CircleCheckFilled /></el-icon> Hoàn thành
                                    </span>
                                </div>

                                <h3 class="text-lg font-bold text-gray-800 group-hover:text-indigo-600 transition-colors line-clamp-1">
                                    {{ slot.title }}
                                </h3>

                                <div class="flex flex-wrap items-center gap-x-6 gap-y-2 mt-2 text-sm text-gray-500">
                                    <div class="flex items-center gap-1.5">
                                        <el-icon class="text-gray-400"><Location /></el-icon>
                                        {{ slot.location || 'Online Meeting' }}
                                    </div>
                                    <div class="flex items-center gap-1.5">
                                        <el-icon class="text-gray-400"><UserFilled /></el-icon>
                                        <span class="font-medium text-gray-700">{{ slot.subtitle }}</span>
                                    </div>
                                </div>
                            </div>

                            <div class="hidden md:flex items-center">
                                <div class="w-10 h-10 rounded-full bg-gray-50 text-gray-400 group-hover:bg-indigo-600 group-hover:text-white flex items-center justify-center transition-all duration-300 transform group-hover:scale-110">
                                    <el-icon size="18"><Right /></el-icon>
                                </div>
                            </div>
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
import { useRouter } from 'vue-router';
import { 
    Calendar, Location, UserFilled, Right, 
    CircleCheckFilled, Refresh, ArrowLeft, ArrowRight,
    Reading, ChatDotRound, Timer
} from '@element-plus/icons-vue';
import ClassPrepService, { type TeachingSlot } from '../services/class_preparation.service';
import { ElMessage } from 'element-plus';
import dayjs from 'dayjs';
import 'dayjs/locale/vi'; 

// Dùng dayjs để xử lý ngày tháng cho xịn (cần install: npm install dayjs)
dayjs.locale('vi');

const router = useRouter();
const loading = ref(false);
const schedule = ref<TeachingSlot[]>([]);

// State
const viewMode = ref<'day' | 'range'>('day');
const selectedDate = ref(new Date());
const dateRange = ref<[Date, Date]>([new Date(), new Date()]);

// --- STATS COMPUTED ---
const stats = computed(() => {
    const list = schedule.value;
    const classCount = list.filter(s => s.type !== 'COACHING').length;
    const coachingCount = list.filter(s => s.type === 'COACHING').length;
    
    // Tính sơ bộ giờ dạy (giả sử mỗi slot ~ 1.5h nếu ko tính chính xác đc)
    const totalMinutes = list.reduce((acc, curr) => {
        const start = new Date(curr.start_time).getTime();
        const end = new Date(curr.end_time).getTime();
        return acc + (end - start);
    }, 0);
    
    return {
        total: list.length,
        classCount,
        coachingCount,
        hours: (totalMinutes / (1000 * 60 * 60)).toFixed(1)
    };
});

// --- GROUPING LOGIC ---
const groupedSchedule = computed(() => {
    // Nếu không có data
    if (!schedule.value.length) return {};

    // Group by Date String (YYYY-MM-DD)
    const groups: Record<string, TeachingSlot[]> = {};
    
    schedule.value.forEach(slot => {
        const dateKey = dayjs(slot.start_time).format('YYYY-MM-DD');
        if (!groups[dateKey]) {
            groups[dateKey] = [];
        }
        groups[dateKey].push(slot);
    });

    return groups;
});

type RangeShortcutItem = {
  text: string;
  value: () => [Date, Date]; // <--- QUAN TRỌNG: Bắt buộc trả về Tuple 2 phần tử
};

// Shortcuts
const rangeShortcuts: RangeShortcutItem[] = [
  {
    text: 'Tuần này',
    // Thêm (): [Date, Date] vào sau hàm value
    value: (): [Date, Date] => { 
      const start = dayjs().startOf('week').add(1, 'day').toDate();
      const end = dayjs().endOf('week').add(1, 'day').toDate();
      return [start, end];
    },
  },
  {
    text: 'Tháng này',
    value: (): [Date, Date] => {
      const start = dayjs().startOf('month').toDate();
      const end = dayjs().endOf('month').toDate();
      return [start, end];
    },
  },
  {
    text: '7 ngày tới',
    value: (): [Date, Date] => {
      const start = new Date();
      const end = dayjs().add(7, 'day').toDate();
      return [start, end];
    },
  },
];

const switchToWeekView = () => {
    viewMode.value = 'range';
    // Gọi hàm value() của shortcut đầu tiên (Tuần này)
    const weekRange = rangeShortcuts[0]!.value();
    dateRange.value = weekRange;
    fetchSchedule();
};

// --- API ---
const fetchSchedule = async () => {
    loading.value = true;
    try {
        let params = { from: '', to: '' };
        if (viewMode.value === 'day') {
            const str = dayjs(selectedDate.value).format('YYYY-MM-DD');
            params = { from: str, to: str };
        } else {
            if (!dateRange.value) return;
            params = {
                from: dayjs(dateRange.value[0]).format('YYYY-MM-DD'),
                to: dayjs(dateRange.value[1]).format('YYYY-MM-DD')
            };
        }
        
        const res = await ClassPrepService.getInstructorSchedule(params);
        if (res.code === 1000) {
            schedule.value = res.result || [];
        }
    } catch (e) {
        console.error(e);
        ElMessage.error('Không thể tải lịch.');
    } finally {
        loading.value = false;
    }
};

// --- EVENTS ---
const handleViewModeChange = () => {
    if (viewMode.value === 'range') {
        // Default: Tuần này
        const start = dayjs().startOf('week').add(1, 'day').toDate(); // Thứ 2
        const end = dayjs().endOf('week').add(1, 'day').toDate();   // Chủ nhật
        dateRange.value = [start, end];
    }
    fetchSchedule();
};

const changeDate = (diff: number) => {
    selectedDate.value = dayjs(selectedDate.value).add(diff, 'day').toDate();
    fetchSchedule();
};

const selectDate = (date: Date) => {
    selectedDate.value = date;
    fetchSchedule();
};

const goToDashboard = (url: string) => router.push(url);

// --- FORMATTERS ---
const getDayName = (isoStr: string) => {
    const d = dayjs(isoStr);
    if (d.isSame(dayjs(), 'day')) return 'Hôm nay';
    // Format: "Thứ Hai", "Chủ Nhật"
    const dayIndex = d.day(); // 0 is Sunday
    const days = ['Chủ Nhật', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy'];
    return days[dayIndex];
};

const formatDateFull = (isoStr: string) => dayjs(isoStr).format('DD/MM/YYYY');
const formatTime = (isoStr: string) => dayjs(isoStr).format('HH:mm');

const getTypeColor = (type: string) => {
    if (type === 'COACHING') return 'bg-orange-500';
    if (type === 'WORKSHOP') return 'bg-purple-500';
    return 'bg-blue-600'; 
};

const getTypeName = (type: string) => {
    if (type === 'COACHING') return 'Coaching 1-1';
    if (type === 'WORKSHOP') return 'Workshop';
    return 'Class';
};

const getTypeTag = (type: string) => {
    if (type === 'COACHING') return 'warning'; 
    if (type === 'WORKSHOP') return 'danger';
    return ''; 
};

onMounted(() => {
    fetchSchedule();
});
</script>

<style scoped>
/* Custom scrollbar ẩn bớt cho gọn */
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-thumb {
  background: #e5e7eb; 
  border-radius: 4px;
}
</style>