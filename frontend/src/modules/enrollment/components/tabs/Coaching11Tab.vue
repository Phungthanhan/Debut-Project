<script setup lang="ts">
import { computed, ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useEnrollmentStore } from '../../store';
import { TermService } from "@/modules/terms/service/term.service";
import { 
  Mic, X, CheckCircle2, Clock, AlertCircle, CalendarDays, BookOpen, User, CreditCard 
} from 'lucide-vue-next';
import { ElMessage } from 'element-plus';
import CoachingTimelineModal from '../../components/CoachingTimelineModal.vue';

const router = useRouter();
const store = useEnrollmentStore();

// Lọc và gộp mảng Coaching 1-1
const visibleCoachingSessions = computed(() => {
  const allCoaching = [...store.myCoachingSessions, ...store.pendingCoachingOrders];
  return Array.from(new Map(allCoaching.map((item) => [item.id, item])).values());
});

const coachingModalRef = ref<InstanceType<typeof CoachingTimelineModal> | null>(null);
const showTermDialog = ref(false);
const coachingTerm = ref<any>(null);
const pendingPaymentSession = ref<any>(null);

onMounted(async () => {
  try {
    const res: any = await TermService.getActiveTerm("COACHING_1_1");
    if (res.result) coachingTerm.value = res.result;
  } catch (error) {
    console.error("Lỗi khi tải điều khoản Coaching 1:1:", error);
  }
});

const openCoachingDetail = (session: any) => {
  coachingModalRef.value?.open(session);
};

// Xử lý Logic thanh toán và hiển thị Điều khoản
const handleOpenPayment = async (session: any) => {
  if (coachingTerm.value) {
    try {
      const res: any = await TermService.checkAcceptance("COACHING_1_1");
      if (!res.result) {
        pendingPaymentSession.value = session;
        showTermDialog.value = true;
        return; 
      }
    } catch (e) {
      console.error("Lỗi check điều khoản:", e);
    }
  }
  router.push({ name: 'PendingOrders' });
};

const handleAcceptCoachingTerm = async () => {
  try {
    await TermService.acceptTerm(coachingTerm.value.id);
    showTermDialog.value = false;
    if (pendingPaymentSession.value) router.push({ name: 'PendingOrders' });
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi xác nhận điều khoản.");
  }
};
</script>

<template>
  <div class="animate-fade-in">
    <div v-if="visibleCoachingSessions.length === 0" class="text-center py-24 bg-white rounded-3xl border border-dashed border-gray-300">
      <Mic class="w-16 h-16 text-purple-200 mx-auto mb-4" />
      <h3 class="text-lg font-bold text-purple-600">Chưa có lịch Coaching nào</h3>
      <router-link to="/coaching-guide" class="text-purple-600 font-bold hover:underline">Tìm Mentor ngay →</router-link>
    </div> 

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="session in visibleCoachingSessions" :key="session.id" class="bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-lg transition-all duration-300 flex flex-col relative overflow-hidden cursor-pointer" @click="openCoachingDetail(session)">
        <div class="absolute left-0 top-0 bottom-0 w-1.5 bg-purple-500"></div>
        <div class="p-6 flex-1 flex flex-col">
          <div class="flex justify-between items-start mb-4">
            <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">Coaching 1-1</span>
            
            <span v-if="['CANCELED', 'CANCELLED'].includes(session.status?.toUpperCase())" class="bg-red-100 text-red-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <X class="w-3 h-3 inline" /> Đã hủy
            </span>
            <span v-else-if="['COMPLETED', 'RATED'].includes(session.status?.toUpperCase())" class="bg-blue-100 text-blue-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <CheckCircle2 class="w-3 h-3 inline" /> Đã hoàn thành
            </span>
            <span v-else-if="['IN_PROGRESS', 'STUDYING'].includes(session.status?.toUpperCase())" class="bg-green-100 text-green-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <Clock class="w-3 h-3 inline" /> Đang diễn ra
            </span>
            <span v-else-if="session.paymentStatus === 'PENDING' || !session.isPaid" class="bg-orange-100 text-orange-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <AlertCircle class="w-3 h-3 inline" /> Chờ thanh toán
            </span>
            <span v-else-if="session.status?.toUpperCase() === 'SCHEDULED'" class="bg-yellow-100 text-yellow-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <Clock class="w-3 h-3 inline" /> Chờ duyệt
            </span>
            <span v-else-if="session.status?.toUpperCase() === 'CONFIRMED'" class="bg-teal-100 text-teal-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase shadow-sm">
              <CalendarDays class="w-3 h-3 inline" /> Đã thanh toán - Chờ học
            </span>
            <span v-else class="bg-green-100 text-green-600 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase">
              <CheckCircle2 class="w-3 h-3 inline" /> Đã thanh toán
            </span>
          </div>

          <h3 class="text-lg font-bold text-gray-900 mb-4">{{ session.title || "Phiên Coaching 1-1 Chuyên Sâu" }}</h3>
          
          <div class="space-y-2.5 text-sm text-gray-600">
            <div class="flex items-start gap-2">
              <Clock class="w-4 h-4 text-purple-400" /><span>Lịch học: {{ session.scheduleTime || "Lịch linh hoạt" }}</span>
            </div>
            <div class="flex items-center gap-2">
              <BookOpen class="w-4 h-4 text-purple-400" /><span>Thời lượng: {{ session.slots?.length || 0 }} buổi</span>
            </div>
            <div class="flex items-center gap-2">
              <User class="w-4 h-4 text-purple-400" /><span>Mentor: <strong class="text-purple-700">{{ session.instructorName || "Đang sắp xếp" }}</strong></span>
            </div>
          </div>
        </div>

        <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex gap-3 justify-end items-center">
          <button class="px-4 py-2 rounded-lg font-bold text-sm bg-white border border-gray-200 text-gray-700">Chi tiết</button>
          <button v-if="session.paymentStatus === 'PENDING' || !session.isPaid" @click.stop="handleOpenPayment(session)" class="px-5 py-2 rounded-lg font-bold text-sm bg-blue-600 text-white">
            <CreditCard class="w-4 h-4 inline" /> Thanh toán
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL HIỂN THỊ ĐIỀU KHOẢN -->
    <el-dialog v-model="showTermDialog" title="📜 Điều khoản Coaching 1:1" width="700px" class="premium-dialog" destroy-on-close>
      <div class="px-2" v-if="coachingTerm">
        <h3 class="text-xl font-bold text-gray-900 mb-4">{{ coachingTerm.title }}</h3>
        <div class="bg-gray-50 border border-gray-200 rounded-xl p-4 max-h-[50vh] overflow-y-auto prose prose-sm max-w-none custom-scrollbar" v-html="coachingTerm.content"></div>
        <div class="mt-4 flex items-start gap-3 bg-purple-50 p-3 rounded-lg border border-purple-100">
          <CheckCircle2 class="w-5 h-5 text-purple-600 shrink-0 mt-0.5" />
          <p class="text-sm text-purple-800">Bằng việc nhấn đồng ý, bạn xác nhận đã đọc và cam kết tuân thủ các quy định bảo mật và quy tắc ứng xử trong phiên Coaching 1:1.</p>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
          <el-button class="!rounded-xl" @click="showTermDialog = false">Hủy bỏ</el-button>
          <el-button type="primary" class="!rounded-xl !px-6 font-bold bg-purple-600 hover:bg-purple-700 border-none" @click="handleAcceptCoachingTerm">
            Tôi đã đọc và Đồng ý
          </el-button>
        </div>
      </template>
    </el-dialog>

    <CoachingTimelineModal ref="coachingModalRef" />
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f5f9; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
</style>