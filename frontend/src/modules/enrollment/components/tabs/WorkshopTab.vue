<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../../store';
import { 
  CalendarDays, Clock, AlertTriangle, Video, BookOpen, Loader2 
} from 'lucide-vue-next';
import { ElMessage } from 'element-plus';
import ClassActionModals from '../modals/ClassActionModals.vue';

const router = useRouter();
const store = useEnrollmentStore();

// Lọc Workshop
const myWorkshops = computed(() => store.myClasses.filter((c) => 
  c.classTypeName === "WORKSHOP" || c.title.toLowerCase().includes("workshop")
));

const joiningClassId = ref<number | null>(null);
const classActionModalsRef = ref<InstanceType<typeof ClassActionModals> | null>(null);

const formatDateTime = (isoStr: string) => {
  if (!isoStr) return "Đang cập nhật";
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, "0")} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const getDay = (isoStr: string) => !isoStr ? "--" : new Date(isoStr).getDate();
const getMonth = (isoStr: string) => !isoStr ? "--" : `Tháng ${new Date(isoStr).getMonth() + 1}`;

const isTimeToLearn = (timeStr: string) => {
  if (!timeStr) return false;
  return new Date(timeStr).getTime() <= Date.now();
};

const handleJoinClass = async (classId: number) => {
  if (joiningClassId.value) return;
  joiningClassId.value = classId;
  try {
    await store.joinClass(classId);
    ElMessage.success("Đang chuyển hướng đến lớp học...");
  } catch (error) {
    ElMessage.error("Chưa tới giờ học hoặc không thể vào lớp lúc này.");
  } finally {
    joiningClassId.value = null;
  }
};

const goToWorkshopDetail = (item: any) => {
  const targetId = item.packageId || item.serviceId;
  if (!targetId) {
    ElMessage.error("Lỗi dữ liệu: Backend chưa trả về packageId/serviceId cho sự kiện này!");
    return;
  }
  router.push({ name: "WorkshopDetail", params: { id: targetId } });
};
</script>

<template>
  <div class="animate-fade-in">
    <div v-if="myWorkshops.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
      <CalendarDays class="w-16 h-16 text-gray-200 mx-auto mb-4" />
      <h3 class="text-lg font-bold text-gray-700">Chưa đăng ký Workshop nào</h3>
      <router-link to="/enrollment/packages" class="text-orange-600 font-bold hover:underline">Xem lịch Workshop →</router-link>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <div v-for="item in myWorkshops" :key="item.classId" class="relative bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden hover:shadow-xl transition-all duration-300 flex">
        <!-- Calendar Rip-off Design -->
        <div class="w-24 bg-orange-50 border-r border-dashed border-orange-200 flex flex-col items-center justify-center text-orange-600 p-2 shrink-0">
          <span class="text-xs font-bold uppercase">{{ getMonth(item.nextSession) }}</span>
          <span class="text-4xl font-extrabold">{{ getDay(item.nextSession) }}</span>
        </div>

        <div class="flex-1 p-5 flex flex-col">
          <div class="flex justify-between items-start mb-2">
            <span class="bg-gray-900 text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Workshop</span>
            <span v-if="item.participationStatus === 'PENDING_RESOLUTION'" class="text-xs text-red-600 font-bold flex items-center gap-1">Cần Quyết Định</span>
            <span v-else-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" class="text-xs text-red-600 font-bold flex items-center gap-1">Đã hủy</span>
            <span v-else-if="['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())" class="text-xs text-blue-600 font-bold flex items-center gap-1">Đã hoàn thành</span>
            <span v-else-if="item.participationStatus === 'STUDYING'" class="text-xs text-green-600 font-bold flex items-center gap-1">Đang tham gia</span>
            <span v-else class="text-xs text-green-600 font-bold flex items-center gap-1"><span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span> Sắp diễn ra</span>
          </div>
          
          <h3 class="text-lg font-bold text-gray-900 mb-2">{{ item.title }}</h3>
          
          <div class="text-sm text-gray-500 flex items-center gap-2 mb-4">
            <Clock class="w-4 h-4 text-orange-400" />
            {{ item.nextSession ? formatDateTime(item.nextSession) : "Đang cập nhật giờ" }}
          </div>

          <div class="mt-auto pt-4 border-t border-gray-100 flex justify-end">
            <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger" class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse" @click="classActionModalsRef?.openResolutionDialog(item)">
              <el-icon class="mr-2"><AlertTriangle /></el-icon> Chọn phương án
            </el-button>

            <template v-else-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())">
              <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)" :disabled="joiningClassId === item.classId" class="bg-orange-500 hover:bg-orange-600 text-white px-6 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70">
                <Video class="w-4 h-4" /> Tham gia ngay
              </button>
              <button v-else @click="goToWorkshopDetail(item)" class="bg-white border-2 border-orange-100 text-orange-600 hover:bg-orange-50 hover:border-orange-300 px-6 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                <BookOpen class="w-4 h-4" /> Xem chi tiết
              </button>
            </template>
          </div>
        </div>
      </div>
    </div>
    <ClassActionModals ref="classActionModalsRef" @refresh="store.fetchMyClasses()" />
  </div>
</template>