<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../../store';
import { useCoachingGroupStore } from '../../../coaching_group/stores/coaching_group.store';
import { 
  ClipboardList, Sparkles, CheckCircle2, CreditCard, 
  Search, Users, User, AlertTriangle, X, Clock, Video, BookOpen, Loader2 
} from 'lucide-vue-next';
import { ElMessage } from 'element-plus';
import ClassActionModals from '../modals/ClassActionModals.vue';

const router = useRouter();
const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();

const journeyStatus = computed(() => coachingStore.journeyStatus);
const myGroupCoaching = computed(() => store.myClasses.filter((c) => c.classTypeName === "GROUP_COACHING"));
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

const goToCoachingGroupDetail = (item: any) => {
  if (!item.classId) {
    ElMessage.warning("Không tìm thấy ID của lớp học này!");
    return;
  }
  router.push({ name: "DetailCoachingGroup", params: { id: item.classId } });
};
</script>

<template>
  <div class="animate-fade-in">
    <!-- 1. BANNER: NỢ KHẢO SÁT -->
    <div v-if="store.pendingSurvey" class="mb-6 bg-gradient-to-r from-red-50 to-orange-50 border border-red-200 rounded-2xl p-5 flex flex-col md:flex-row items-center justify-between gap-4 shadow-sm">
      <div class="flex items-center gap-4">
        <div class="w-12 h-12 bg-red-100 rounded-full flex items-center justify-center shrink-0">
          <ClipboardList class="w-6 h-6 text-red-600" />
        </div>
        <div>
          <h3 class="text-red-800 font-bold text-lg">
            Bạn có bài đánh giá cần hoàn thành!
          </h3>
          <p class="text-red-600 text-sm mt-1">
            Hoàn thành bài test
            <strong>"{{ store.pendingSurvey.title }}"</strong> để AI xếp lớp tiếp theo.
          </p>
        </div>
      </div>
      <button @click="$router.push('/enrollment/survey-submit')" class="bg-red-600 hover:bg-red-700 text-white px-6 py-2.5 rounded-xl font-bold whitespace-nowrap shadow-md transition-all">
        Làm bài ngay
      </button>
    </div>

    <!-- 2. BANNER: AI GHÉP LỚP THÀNH CÔNG (MATCHED) -->
    <div v-if="journeyStatus?.currentStage === 'MATCHED'" class="mb-6 bg-gradient-to-r from-indigo-600 to-blue-700 rounded-2xl p-6 shadow-lg text-white flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
      <Sparkles class="absolute top-2 right-2 w-24 h-24 text-white opacity-10" />
      <div class="flex items-start gap-4 relative z-10">
        <div class="w-14 h-14 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center border border-white/30">
          <CheckCircle2 class="w-8 h-8 text-white" />
        </div>
        <div>
          <h3 class="font-extrabold text-xl mb-1">
            AI Đã ghép lớp thành công!
          </h3>
          <p class="text-indigo-100 text-sm leading-relaxed max-w-xl">
            Lớp học
            <strong class="text-white">"{{ journeyStatus.className || "Phân loại tự động" }}"</strong>
            đã sẵn sàng. Vui lòng thanh toán phần học phí còn lại.
          </p>
        </div>
      </div>
      <button @click="$router.push({ name: 'MatchedCheckout', params: { id: journeyStatus.matchedClassId } })" class="bg-white text-indigo-600 hover:bg-indigo-50 px-8 py-3 rounded-xl font-bold whitespace-nowrap shadow-md transition-all flex items-center gap-2 relative z-10">
        <CreditCard class="w-5 h-5" /> Thanh toán ngay
      </button>
    </div>

    <!-- 3. BANNER: ĐANG CHỜ AI GHÉP LỚP (WAITING POOL) -->
    <div v-else-if="journeyStatus?.currentStage === 'WAITING_POOL'" class="mb-6 bg-white border border-indigo-100 rounded-2xl p-6 flex flex-col md:flex-row gap-6 items-center">
      <div class="relative w-20 h-20 flex items-center justify-center">
        <div class="absolute inset-0 border-4 border-indigo-100 rounded-full"></div>
        <div class="absolute inset-0 border-4 border-indigo-500 rounded-full border-t-transparent animate-spin"></div>
        <Search class="w-8 h-8 text-indigo-600" />
      </div>
      <div class="flex-1 text-center md:text-left">
        <h3 class="text-lg font-bold text-gray-900">
          AI Đang tìm kiếm đồng đội...
        </h3>
        <p class="text-gray-500 text-sm mt-1">
          Đang chờ lớp cho <strong>{{ journeyStatus.pathwayName }}</strong>.
        </p>
      </div>
      <button @click="$router.push({ name: 'WaitingPool' })" class="bg-indigo-50 hover:bg-indigo-100 text-indigo-700 px-6 py-2.5 rounded-xl font-bold border border-indigo-200">
        Xem Bể chờ
      </button>
    </div>

    <!-- 4. EMPTY STATE: CHƯA ĐĂNG KÝ -->
    <div v-if="myGroupCoaching.length === 0 && (!journeyStatus || ['NO_PACKAGE', 'READY_TO_BOOK'].includes(journeyStatus.currentStage))" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
      <Users class="w-16 h-16 text-indigo-200 mx-auto mb-4" />
      <h3 class="text-lg font-bold text-gray-700">Chưa có lớp Coaching Nhóm nào</h3>
      <router-link :to="{ name: 'CoachingOrientation' }" class="text-indigo-600 font-bold hover:underline">Làm khảo sát ngay →</router-link>
    </div>

    <!-- 5. DANH SÁCH CÁC LỚP COACHING ĐANG HỌC/ĐÃ HỌC -->
    <div v-else class="space-y-6 mt-6">
      <div v-for="item in myGroupCoaching" :key="item.classId" class="group bg-white border border-gray-200 rounded-2xl p-5 hover:shadow-xl hover:border-indigo-300 transition-all duration-300 flex flex-col md:flex-row gap-6 relative overflow-hidden">
        <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-indigo-500 rounded-l-2xl"></div>
        
        <div class="flex-1 flex flex-col justify-between pl-2">
          <div>
            <div class="flex justify-between items-start mb-2">
              <h3 class="text-xl font-bold text-gray-900">{{ item.title }}</h3>
              <span class="bg-indigo-50 text-indigo-600 text-xs font-bold px-3 py-1 rounded-full border border-indigo-100">LỘ TRÌNH CHUYÊN SÂU</span>
            </div>
            
            <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500 mb-4">
              <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1.5 rounded-lg border border-gray-100">
                <User class="w-4 h-4 text-indigo-500" /> Mentor:
                <strong class="text-gray-800">{{ item.instructorName || "Đang cập nhật" }}</strong>
              </span>

              <span v-if="item.participationStatus === 'PENDING_RESOLUTION'" class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium text-red-600 bg-red-50 border border-red-100">
                <AlertTriangle class="w-4 h-4" /> Cần Quyết Định
              </span>
              <span v-else-if="['CANCELED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())" class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium text-red-600 bg-red-50 border border-red-100">
                <X class="w-4 h-4" /> Đã hủy
              </span>
              <span v-else class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-medium border transition-colors" 
                :class="item.participationStatus?.toUpperCase() === 'STUDYING'
                  ? 'text-green-600 bg-green-50 border-green-100'
                  : ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                  ? 'text-blue-600 bg-blue-50 border-blue-100'
                  : 'text-gray-600 bg-gray-50 border-gray-200'
              ">
                <CheckCircle2 class="w-4 h-4" v-if="['STUDYING', 'COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())" />
                {{
                  item.participationStatus?.toUpperCase() === "STUDYING"
                    ? "Đang tham gia"
                    : ['COMPLETED', 'RATED'].includes(item.participationStatus?.toUpperCase())
                    ? "Hoàn thành"
                    : "Chờ khai giảng"
                }}
              </span>
            </div>
          </div>

          <div class="flex items-center justify-between mt-4 pt-4 border-t border-gray-100">
            <div class="flex items-center gap-2 text-sm">
              <Clock class="w-4 h-4 text-indigo-500" />
              <span class="text-gray-600">Lịch học tiếp theo: </span>
              <span class="font-bold text-gray-900 bg-indigo-50 px-2 py-0.5 rounded">{{ item.nextSession ? formatDateTime(item.nextSession) : "Đang sắp xếp" }}</span>
            </div>

            <el-button v-if="item.participationStatus === 'PENDING_RESOLUTION'" type="danger" class="!rounded-xl !font-bold shadow-lg shadow-red-200 animate-pulse" @click="classActionModalsRef?.openResolutionDialog(item)">
              <el-icon class="mr-2"><AlertTriangle /></el-icon> Chọn phương án xử lý
            </el-button>

            <template v-else>
              <template v-if="!['COMPLETED', 'RATED', 'CANCELLED'].includes(item.participationStatus?.toUpperCase())">
                <button v-if="isTimeToLearn(item.nextSession)" @click="handleJoinClass(item.classId)" :disabled="joiningClassId === item.classId || !item.nextSession" class="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2 disabled:opacity-70">
                  <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" /> Vào phòng Meet
                </button>

                <button v-else @click="goToCoachingGroupDetail(item)" class="bg-white border-2 border-indigo-100 text-indigo-600 hover:bg-indigo-50 hover:border-indigo-300 px-5 py-2 rounded-lg font-bold text-sm transition-all flex items-center gap-2">
                  <BookOpen class="w-4 h-4" /> Xem chi tiết
                </button>
              </template>
            </template>
          </div>
        </div>
      </div>
    </div>

    <!-- COMPONENT MODAL -->
    <ClassActionModals ref="classActionModalsRef" @refresh="store.fetchMyClasses()" />
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>