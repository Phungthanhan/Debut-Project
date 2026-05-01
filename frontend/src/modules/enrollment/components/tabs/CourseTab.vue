<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../../store';
import { 
  BookOpen, User, Clock, AlertTriangle, AlertCircle, 
  PlayCircle, Video, RefreshCcw, MessageSquare, Loader2 
} from 'lucide-vue-next';
import { ElMessage } from 'element-plus';
import ClassActionModals from '../modals/ClassActionModals.vue';

const router = useRouter();
const store = useEnrollmentStore();

// Lọc danh sách Khóa học
const myCourses = computed(() => store.myClasses.filter((c) => 
  c.classTypeName !== "WORKSHOP" && 
  c.classTypeName !== "GROUP_COACHING" && 
  !c.title.toLowerCase().includes("workshop")
));

const joiningClassId = ref<number | null>(null);
const classActionModalsRef = ref<InstanceType<typeof ClassActionModals> | null>(null);

const formatDateTime = (isoStr: string) => {
  if (!isoStr) return "Đang cập nhật";
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, "0")} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

const isTimeToLearn = (timeStr: string) => {
  if (!timeStr) return false;
  return new Date(timeStr).getTime() <= Date.now();
};

const canReschedule = (item: any) => {
  if (item.participationStatus !== 'REGISTERED') return false;
  if ((item.rescheduleCount || 0) <= 0) return false;
  if (item.startTime && new Date(item.startTime).getTime() <= Date.now()) return false;
  return true;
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

const goToCourseDetail = (item: any) => {
  if (!item.classId) {
    ElMessage.warning("Không tìm thấy ID của lớp học này!");
    return;
  }
  router.push({ name: "DetailPublicClass", params: { id: item.classId } });
};
</script>

<template>
  <div class="animate-fade-in">
    <div v-if="myCourses.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
      <BookOpen class="w-16 h-16 text-gray-200 mx-auto mb-4" />
      <h3 class="text-lg font-bold text-gray-700">Chưa có khóa học nào</h3>
      <p class="text-gray-500 mb-6">Bạn chưa đăng ký khóa học chuyên sâu nào.</p>
      <router-link to="/enrollment/packages" class="text-blue-600 font-bold hover:underline">Tìm khóa học ngay →</router-link>
    </div>

    <div v-else class="space-y-6">
      <div v-for="item in myCourses" :key="item.classId" class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-lg transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden">
        <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-blue-500 rounded-l-2xl"></div>

        <!-- Thumbnail -->
        <div class="w-full md:w-64 h-40 rounded-xl overflow-hidden bg-gray-100 shrink-0 relative cursor-pointer" @click="goToCourseDetail(item)">
          <img v-if="item.thumbnail" :src="item.thumbnail" class="w-full h-full object-cover transition-transform group-hover:scale-105" />
          <div v-else class="w-full h-full flex items-center justify-center bg-blue-50 text-blue-300 font-bold text-xl">COURSE</div>
          <div class="absolute inset-0 bg-black/20 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
            <div class="bg-white/90 p-3 rounded-full text-blue-600 shadow-lg">
              <PlayCircle class="w-8 h-8 fill-current" />
            </div>
          </div>
        </div>

        <div class="flex-1 flex flex-col justify-between">
          <div>
            <h3 class="text-xl font-bold text-gray-900 group-hover:text-blue-600 transition-colors cursor-pointer mb-2" @click="goToCourseDetail(item)">
              {{ item.title }}
            </h3>

            <div class="flex items-center gap-4 text-sm text-gray-500 mb-4">
              <span class="flex items-center gap-1.5 bg-gray-100 px-2 py-1 rounded text-gray-600">
                <User class="w-4 h-4" /> GV: {{ item.instructorName }}
              </span>

              <span v-if="item.participationStatus === 'PENDING_RESOLUTION'" class="flex items-center gap-1.5 px-2 py-1 rounded font-medium text-red-600 bg-red-50">
                <AlertTriangle class="w-4 h-4" /> Cần Quyết Định
              </span>
              <span v-else-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" class="flex items-center gap-1.5 px-2 py-1 rounded font-medium text-red-600 bg-red-50">
                <AlertCircle class="w-4 h-4" /> Đã hủy
              </span>
              <span v-else class="flex items-center gap-1.5 px-2 py-1 rounded font-medium" 
                :class="['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase()) ? 'text-blue-600 bg-blue-50' : item.participationStatus === 'STUDYING' ? 'text-green-600 bg-green-50' : 'text-gray-500 bg-gray-100'">
                {{ ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase()) ? "Đã hoàn thành" : item.participationStatus === "STUDYING" ? "Đang học" : "Sắp khai giảng" }}
              </span>
            </div>
          </div>

          <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
            <div class="flex items-center gap-2 text-sm">
              <Clock class="w-4 h-4 text-orange-500" />
              <span class="text-gray-600">Buổi tiếp: </span>
              <span class="font-bold text-gray-900">{{ item.nextSession ? formatDateTime(item.nextSession) : "Chưa có lịch" }}</span>
            </div>

            <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger" class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse" @click="classActionModalsRef?.openResolutionDialog(item)">
              <el-icon class="mr-2"><AlertTriangle /></el-icon> Chọn phương án xử lý
            </el-button>

            <template v-else>
              <template v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())">
                <button v-if="canReschedule(item)" @click="classActionModalsRef?.openRescheduleModal(item)" class="bg-white border-2 border-orange-100 text-orange-600 hover:bg-orange-50 hover:border-orange-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                  <RefreshCcw class="w-4 h-4" /> Đổi lịch (Còn {{ item.rescheduleCount }} lượt)
                </button>
                <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)" :disabled="joiningClassId === item.classId" class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-lg font-bold text-sm shadow-md shadow-blue-200 transition-all flex items-center gap-2 disabled:opacity-70">
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" /> Vào học
                </button>
                <button v-else @click="goToCourseDetail(item)" class="bg-white border-2 border-blue-100 text-blue-600 hover:bg-blue-50 hover:border-blue-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                  <BookOpen class="w-4 h-4" /> Xem chi tiết
                </button>
              </template>
            </template>
          </div>
        </div>
      </div>
    </div>
    <ClassActionModals ref="classActionModalsRef" @refresh="store.fetchMyClasses()" />
  </div>
</template>