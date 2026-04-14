<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div
      class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4"
    >
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          {{ store.insights?.class_info?.name || "Đang tải..." }}
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Chủ đề: {{ store.insights?.class_info?.session_topic }}
        </p>
        <p v-if="meetingLink" class="text-blue-600 text-sm mt-1.5 flex items-center gap-1.5 font-medium">
          <el-icon><Link /></el-icon>
          <a :href="meetingLink" target="_blank" class="hover:underline truncate max-w-md" title="Nhấn để mở">
            {{ meetingLink }}
          </a>
        </p>
      </div>

      <div class="flex gap-2 flex-wrap">
        <el-button @click="loadData(true)" :icon="Refresh">
          Làm mới dữ liệu
        </el-button>

        <el-button
          v-if="meetingLink"
          type="success"
          @click="openMeetLink"
          class="font-bold shadow-lg shadow-green-200"
        >
          <el-icon class="mr-2"><VideoCamera /></el-icon> Vào phòng học
        </el-button>

        <el-button
          v-permission="'COACHING_PREP_ACTION'"
          type="danger"
          @click="handleCompleteClass"
          :loading="store.completingSchedule"
          class="font-bold shadow-lg shadow-red-200"
        >
          <el-icon class="mr-2"><CircleCheckFilled /></el-icon> Kết thúc phiên
        </el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="lg:col-span-1 space-y-6">
        <el-card
          shadow="never"
          class="border-gray-200 rounded-xl"
          v-loading="store.loading"
        >
          <div
            v-if="currentStudent"
            class="flex flex-col items-center text-center py-4"
          >
            <el-avatar
              :size="80"
              :src="currentStudent.avatar"
              class="mb-4 text-2xl font-bold bg-indigo-100 text-indigo-600"
            >
              {{ currentStudent.full_name?.charAt(0) || "U" }}
            </el-avatar>
            <h3 class="text-xl font-bold text-gray-800 mb-1">
              {{ currentStudent.full_name }}
            </h3>
            <p class="text-gray-500 text-sm mb-4">
              {{ currentStudent.school_name }} • {{ currentStudent.grade }}
            </p>

            <div class="flex flex-col items-center gap-3 w-full">
              <el-tag
                type="primary"
                effect="dark"
                class="font-bold tracking-widest uppercase"
              >
                Nhóm {{ currentStudent.disc_type || "N/A" }}
              </el-tag>

              <el-button
                v-permission="'COACHING_PREP_ACTION'"
                size="small"
                @click="openLeadCapture"
                class="!bg-indigo-50 !border-indigo-100 !text-indigo-600 hover:!bg-indigo-500 hover:!text-white transition-colors shadow-sm font-bold w-full max-w-[200px]"
              >
                ⚡ Bắn Lead Nhanh
              </el-button>
            </div>
          </div>
          <div v-else class="text-center py-8 text-gray-400">
            Đang tải thông tin học viên...
          </div>
        </el-card>

        <CoachingHealthCheck
          :health="store.insights?.coaching_health"
          :class-info="store.insights?.class_info"
          v-loading="store.loading"
        />

        <el-card
          shadow="never"
          class="bg-indigo-50 border-indigo-100 text-center py-2"
        >
          <el-button
            type="primary"
            size="large"
            class="w-full !py-5 text-lg shadow-lg shadow-indigo-200"
            @click="openStudentProfile"
          >
            <el-icon class="mr-2"><EditPen /></el-icon> Mở hồ sơ & Ghi chú
          </el-button>
          <p class="text-xs text-indigo-400 mt-3">
            Theo dõi hành trình và đánh giá buổi học
          </p>
        </el-card>
      </div>

      <div class="lg:col-span-2">
        <el-card
          shadow="never"
          class="border-gray-200 rounded-xl h-full"
          v-loading="store.aiLoading"
        >
          <template #header>
            <div class="flex justify-between items-center">
              <h3 class="font-bold text-indigo-700 flex items-center text-lg">
                <el-icon class="mr-2"><Cpu /></el-icon> AI Cố vấn Giao tiếp
              </h3>
              <el-button
                v-permission="'COACHING_PREP_ACTION'"
                size="small"
                circle
                @click="handleRefreshAI"
                :disabled="cooldown > 0"
                :title="
                  cooldown > 0 ? `Chờ ${cooldown}s` : 'Tạo lại lời khuyên'
                "
              >
                <el-icon><Refresh /></el-icon>
              </el-button>
            </div>
          </template>

          <div v-if="store.aiLoading" class="py-10">
            <el-skeleton :rows="5" animated />
          </div>

          <div v-else-if="aiAdvice" class="space-y-5">
            <div class="bg-blue-50 p-5 rounded-xl border border-blue-100">
              <h4
                class="font-bold text-blue-800 flex items-center gap-2 mb-2 text-base"
              >
                💡 Cách tiếp cận
              </h4>
              <p class="text-gray-700 leading-relaxed text-sm">
                {{ aiAdvice.approach }}
              </p>
            </div>

            <div class="bg-emerald-50 p-5 rounded-xl border border-emerald-100">
              <h4
                class="font-bold text-emerald-800 flex items-center gap-2 mb-3 text-base"
              >
                💬 Mẹo giao tiếp & Truyền đạt
              </h4>
              <ul class="space-y-2">
                <li
                  v-for="(tip, idx) in aiAdvice.communication_tips"
                  :key="idx"
                  class="flex items-start gap-2 text-sm text-gray-700"
                >
                  <el-icon class="text-emerald-500 mt-0.5"><Check /></el-icon>
                  <span>{{ tip }}</span>
                </li>
              </ul>
            </div>

            <div class="bg-red-50 p-5 rounded-xl border border-red-100">
              <h4
                class="font-bold text-red-800 flex items-center gap-2 mb-3 text-base"
              >
                ⚠️ Tuyệt đối tránh
              </h4>
              <ul class="space-y-2">
                <li
                  v-for="(avoid, idx) in aiAdvice.things_to_avoid"
                  :key="idx"
                  class="flex items-start gap-2 text-sm text-gray-700"
                >
                  <el-icon class="text-red-500 mt-0.5"><Close /></el-icon>
                  <span>{{ avoid }}</span>
                </li>
              </ul>
            </div>
          </div>

          <div
            v-else-if="store.aiAnalysisResult"
            class="text-gray-600 bg-gray-50 p-4 rounded-lg whitespace-pre-line text-sm"
          >
            {{ store.aiAnalysisResult }}
          </div>

          <div
            v-else
            class="text-gray-400 text-center py-16 flex flex-col items-center"
          >
            <el-icon class="text-4xl mb-3 opacity-50"><Cpu /></el-icon>
            <p>Hệ thống đang chuẩn bị phân tích tâm lý học viên...</p>
          </div>
        </el-card>
      </div>
    </div>

    <StudentProfileDrawer
      v-model="showProfileDrawer"
      :student-id="currentStudentId"
      :profile="store.selectedStudentProfile"
      :loading="store.profileLoading"
      :submitting="store.noteSubmitting"
      :can-edit="canAction"
      @save="handleSaveNote"
    />

    <QuickCaptureDrawer ref="quickCaptureRef" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, onUnmounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useClassPrepStore } from "../stores/class_preparation.store";
import {
  EditPen,
  Cpu,
  Refresh,
  Check,
  Close,
  VideoCamera, 
  Link,
  CircleCheckFilled,
} from "@element-plus/icons-vue";
import { ElMessageBox, ElMessage } from "element-plus";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import CoachingHealthCheck from "./components/CoachingHealthCheck.vue";
import StudentProfileDrawer from "./components/StudentProfileDrawer.vue";

// 🌟 Import Component Drawer
import QuickCaptureDrawer from "@/modules/customer_relationship_management/pages/components/QuickCaptureDrawer.vue";

const authStore = useAuthStore();
const canAction = computed(() =>
  authStore.hasPermission("COACHING_PREP_ACTION"),
);
const route = useRoute();
const router = useRouter();
const store = useClassPrepStore();

const sessionId = Number(route.params.id);
const scheduleId = Number(route.query.scheduleId); // Lấy scheduleId từ query param

const meetingLink = computed(() => {
  const info = store.insights?.class_info;
  if (!info) return '';
  return info.meeting_url || info.meetingUrl || '';
});

// 🌟 HÀM MỞ LINK MEET TRONG TAB MỚI
const openMeetLink = () => {
  if (meetingLink.value) {
    window.open(meetingLink.value, '_blank');
  } else {
    ElMessage.warning('Chưa có link phòng học cho phiên này!');
  }
};

// State
const showProfileDrawer = ref(false);
const currentStudentId = ref<number | null>(null);
const COOLDOWN_SECONDS = 30;
const cooldown = ref(0);
let intervalId: any = null;

// 🌟 Khai báo Ref cho Drawer
const quickCaptureRef = ref<InstanceType<typeof QuickCaptureDrawer>>();

// Lấy thông tin học viên hiện tại từ Store (Vì Coaching chỉ có 1 HV)
const currentStudent = computed(() => {
  return store.participants.length > 0 ? store.participants[0] : null;
});

// PARSE JSON TỪ AI
const aiAdvice = computed(() => {
  if (!store.aiAnalysisResult) return null;
  try {
    let cleanStr = store.aiAnalysisResult
      .replace(/```json/g, "")
      .replace(/```/g, "")
      .trim();
    return JSON.parse(cleanStr);
  } catch (error) {
    console.error("Không thể parse JSON từ AI:", error);
    return null;
  }
});

const loadData = async (forceRefresh = false) => {
  if (!sessionId) return;

  // 1. Load Insights & Participants
  store.fetchInsights(sessionId, "COACHING");
  await store.fetchParticipants(sessionId, "COACHING");

  // 2. Load LocalStorage
  store.loadFromStorage(sessionId);

  // 3. Auto Generate AI nếu chưa có
  if (!store.aiAnalysisResult || forceRefresh) {
    await store.generateAnalysis(sessionId, "COACHING");
  }
};

const handleRefreshAI = () => {
  if (cooldown.value > 0) return;
  store.generateAnalysis(sessionId, "COACHING", true);

  cooldown.value = COOLDOWN_SECONDS;
  intervalId = setInterval(() => {
    cooldown.value--;
    if (cooldown.value <= 0) clearInterval(intervalId);
  }, 1000);
};

const openStudentProfile = () => {
  const student = currentStudent.value;
  if (student) {
    currentStudentId.value = student.student_id;
    store.fetchStudentProfile(sessionId, student.student_id, "COACHING");
    showProfileDrawer.value = true;
  } else {
    console.warn("Chưa tìm thấy thông tin học viên");
    store.fetchParticipants(sessionId, "COACHING");
  }
};

const handleSaveNote = async (noteData: any) => {
  if (currentStudentId.value) {
    await store.submitNote(
      sessionId,
      currentStudentId.value,
      noteData,
      "COACHING",
    );
  }
};

const handleCompleteClass = async () => {
  if (!scheduleId) {
    ElMessage.error("Không tìm thấy thông tin lịch học hợp lệ.");
    return;
  }

  await ElMessageBox.confirm(
    "Bạn có chắc chắn muốn kết thúc phiên Coaching này? Thao tác này sẽ ghi nhận hoàn thành và tính công giảng dạy cho bạn.",
    "Xác nhận kết thúc",
    {
      confirmButtonText: "Kết thúc ngay",
      cancelButtonText: "Hủy",
      type: "warning",
    },
  );

  const success = await store.completeClassSchedule(scheduleId);
  if (success) {
    // Văng về màn hình lịch dạy sau khi chốt xong
    router.push("/class-preparation/schedule");
  }
};

// 🌟 Hàm gọi Drawer Bắn Lead
const openLeadCapture = () => {
  if (!sessionId) {
    ElMessage.error("Không xác định được ID phiên Coaching!");
    return;
  }

  if (currentStudent.value) {
    // Truyền vào contextId (sessionId), studentId, và mảng participants
    if (quickCaptureRef.value) {
      quickCaptureRef.value.open(
        sessionId,
        currentStudent.value.student_id,
        store.participants,
      );
    }
  } else {
    ElMessage.warning(
      "Hệ thống chưa tải xong thông tin học viên, vui lòng thử lại!",
    );
  }
};

onMounted(() => {
  loadData();
});

onUnmounted(() => {
  if (intervalId) clearInterval(intervalId);
});
</script>
