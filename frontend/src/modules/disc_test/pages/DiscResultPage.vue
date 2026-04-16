<script setup lang="ts">
import { onMounted, ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useDiscResultStore } from "../stores/disc-result.store";
import DiscChart from "./components/DiscChart.vue";
import { ElMessage, ElMessageBox } from "element-plus";

import {
  Download,
  Message,
  Lock,
  Unlock,
  Loading,
  DataLine,
} from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter(); // [2] Khai báo biến router ở đây
const store = useDiscResultStore();
const resultId = Number(route.params.id);

const isRedirecting = ref(false);

onMounted(() => {
  if (resultId) {
    store.loadResult(resultId);
  }
});

const isFull = computed(() => store.accessLevel === "FULL");

// --- 1. TỪ ĐIỂN DỊCH (Đã update khớp 100% với Backend mới) ---
const SECTION_LABELS: Record<string, string> = {
  // CHUNG
  executiveSummary: "Tóm tắt & Tổng quan chung",
  surveyContextAnalysis: "Phân tích vấn đề hiện tại",
  hollandCareerMatrix: "Định hướng Nghề nghiệp & Sở thích",
  actionableRoadmap: "Lộ trình hành động cá nhân hóa",

  // STUDENT
  academicAndLearning: "Hồ sơ học tập & Áp lực thi cử",
  socialAndCommunication: "Tương tác xã hội & Giao tiếp học đường",
  parentalGuide: "Góc nhìn & Lời khuyên dành cho Cha mẹ",

  // PROFESSIONAL
  behavioralProfile: "Hồ sơ hành vi & Động lực làm việc",
  leadershipAndCommunication: "Phong cách Lãnh đạo & Giao tiếp",
  blindSpotsAndRisks: "Điểm mù sự nghiệp & Rủi ro",

  // KEYS LỒNG NHAU (Sub-keys)
  coreProblem: "Nhận định vấn đề cốt lõi",
  expertPerspective: "Góc nhìn & Giải pháp từ chuyên gia",

  learningStyle: "Phong cách tiếp thu & ghi nhớ",
  examPressure: "Phản ứng với áp lực phòng thi",
  strengthsInSchool: "Thế mạnh nổi trội trong lớp",

  peerInteraction: "Cách tương tác với bạn bè",
  conflictResolution: "Xử lý mâu thuẫn & bạo lực học đường",

  hollandAnalysis: "Giải mã Đam mê / Sở thích nghề nghiệp",
  topMajors: "Top 3 Khối thi / Ngành học phù hợp",
  idealEnvironment: "Môi trường phát triển lý tưởng",

  howToUnderstand: "Cách thấu hiểu tâm lý con",
  howToMotivate: "Cách tạo động lực không áp lực",

  skillsToTrain: "Kỹ năng mềm cần rèn luyện",
  suggestedActivities: "Hoạt động ngoại khóa đề xuất",

  workStyle: "Phong cách làm việc & ra quyết định",
  intrinsicMotivation: "Động lực sâu xa bên trong",

  leadershipStyle: "Kiểu dẫn dắt & Quản lý team",
  influenceAndSales: "Năng lực thuyết phục & Bán hàng",
  officeCommunication: "Cách giao tiếp khéo léo nơi công sở",

  idealCulture: "Văn hóa doanh nghiệp chống Burnout",
  topRoles: "Top 3 Vị trí phát huy tối đa tiềm năng",

  careerBlindSpots: "Thói quen vô thức cản trở thăng tiến",
  stressTriggers: "Yếu tố gây stress & Cách phòng tránh",

  shortTerm30Days: "Kế hoạch hành động 30 ngày",
  longTermGrowth: "Định hướng phát triển dài hạn",
};

const getSectionTitle = (key: string) => {
  return SECTION_LABELS[key] || key;
};

// --- 2. HÀM LẤY ĐIỂM SỐ AN TOÀN ---
const getScore = (type: string) => {
  if (!store.result || !store.result.scores) return 0;
  const s = store.result.scores as any;
  if (s.most) return s.most[type] || 0;
  if (s.diff) return s.diff[type] || 0;
  return s[type] || 0;
};

// --- 3. HÀM XỬ LÝ THANH TOÁN VNPAY ---
// --- 3. HÀM XỬ LÝ THANH TOÁN ---
const handlePayment = async () => {
  isRedirecting.value = true;
  // Thay vì gọi store.processPayment ngay, ta chuyển hướng sang trang Payment
  // để người dùng có thể nhập Voucher
  try {
    // Điều hướng sang trang /disc/payment/:id
    router.push({ name: "DiscPayment", params: { id: resultId } });
  } catch (e) {
    console.error(e);
    isRedirecting.value = false;
  }
};

// 1. Check xem báo cáo chi tiết đã có nội dung chưa
const isReportReady = computed(() => {
  return (
    store.result?.detailed_report &&
    Object.keys(store.result.detailed_report).length > 0
  );
});

// 2. Hàm xử lý khi bấm Tải PDF
const handleDownloadPdf = () => {
  if (!isReportReady.value) {
    ElMessage.warning(
      "Báo cáo của bạn đang được chuyên gia phân tích. Vui lòng đợi nhé!",
    );
    return;
  }
  store.downloadPdf(resultId);
};

// 3. Hàm xử lý khi bấm Gửi Email
const handleSendEmail = () => {
  if (!isReportReady.value) {
    ElMessage.warning(
      "Báo cáo chưa hoàn thiện nên chưa thể gửi email. Vui lòng đợi nhé!",
    );
    return;
  }
  store.sendEmail(resultId);
};
</script>

<template>
  <div class="bg-gray-50 min-h-screen pb-12">
    <div v-if="store.loading" class="pt-20 text-center">
      <el-icon class="is-loading text-4xl text-blue-500">
        <Loading />
      </el-icon>
      <p class="mt-4 text-gray-400">Đang tải kết quả...</p>
    </div>

    <div v-else-if="store.result" class="container mx-auto max-w-5xl px-4 py-8">
      <div
        class="bg-gradient-to-r from-indigo-600 to-purple-600 rounded-2xl p-8 text-white shadow-lg mb-8 text-center relative overflow-hidden"
      >
        <div
          class="absolute top-0 left-0 w-full h-full bg-white/5 pattern-dots"
        ></div>
        <div class="relative z-10">
          <h2 class="text-lg font-medium text-indigo-100 mb-2">
            Nhóm tính cách chủ đạo của bạn là
          </h2>
          <h1 class="text-6xl font-black text-yellow-300 tracking-wider mb-4">
            {{ store.result.dominant_type }}
          </h1>
          <p class="max-w-2xl mx-auto text-indigo-100 text-lg line-clamp-2">
            {{
              store.result.detailed_report?.executiveSummary ||
              "Khám phá tiềm năng và định hướng phát triển của bạn."
            }}
          </p>

          <div v-if="isFull" class="mt-8 flex justify-center gap-4">
            <el-button
              type="primary"
              :icon="Download"
              :loading="store.downloading"
              @click="handleDownloadPdf"
            >
              Tải PDF
            </el-button>

            <el-button
              class="!bg-transparent !text-white !border-white hover:!bg-white hover:!text-indigo-600 transition-colors"
              :icon="Message"
              @click="handleSendEmail"
            >
              Gửi Email
            </el-button>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-8 mb-8">
        <div class="md:col-span-2">
          <h3
            class="text-xl font-bold text-gray-800 mb-4 flex items-center gap-2"
          >
            <el-icon class="text-blue-500"><DataLine /></el-icon> Biểu đồ phân
            tích
          </h3>
          <div v-if="store.result.chartScores">
            <DiscChart :chart-scores="store.result.chartScores || {}" />
          </div>
          <div
            v-else
            class="h-64 bg-gray-100 rounded-xl flex items-center justify-center text-gray-400"
          >
            Chưa có dữ liệu biểu đồ
          </div>
        </div>

        <div
          class="bg-white p-6 rounded-xl border border-gray-100 shadow-sm h-full"
        >
          <h3 class="font-bold text-gray-800 mb-4">
            Điểm số (Hành vi công chúng)
          </h3>
          <div class="space-y-4">
            <div
              v-for="type in ['D', 'I', 'S', 'C']"
              :key="type"
              class="flex items-center gap-3"
            >
              <div
                class="w-10 h-10 rounded-full flex items-center justify-center font-bold text-white"
                :class="{
                  'bg-red-500': type === 'D',
                  'bg-yellow-500': type === 'I',
                  'bg-green-500': type === 'S',
                  'bg-blue-500': type === 'C',
                }"
              >
                {{ type }}
              </div>
              <div class="flex-grow">
                <el-progress
                  :percentage="getScore(type) > 100 ? 100 : getScore(type)"
                  :stroke-width="10"
                  :color="
                    type === 'D'
                      ? '#EF4444'
                      : type === 'I'
                        ? '#EAB308'
                        : type === 'S'
                          ? '#22C55E'
                          : '#3B82F6'
                  "
                  :show-text="false"
                />
              </div>
              <span class="font-bold text-gray-700 w-8 text-right">
                {{ getScore(type) }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div
        class="relative bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden min-h-[400px]"
      >
        <div
          class="p-6 border-b border-gray-100 flex justify-between items-center bg-gray-50"
        >
          <h3 class="text-xl font-bold text-gray-800 flex items-center gap-2">
            <el-icon v-if="isFull" class="text-green-500"><Unlock /></el-icon>
            <el-icon v-else class="text-gray-400"><Lock /></el-icon>
            Báo cáo chi tiết chuyên sâu
          </h3>
          <el-tag v-if="isFull" type="success">Đã mở khóa</el-tag>
          <el-tag v-else type="info">Bản giới hạn</el-tag>
        </div>

        <div class="p-8">
          <div v-if="isFull" class="prose max-w-none text-gray-600">
            <div
              v-for="(content, key) in store.result.detailed_report"
              :key="key"
              class="mb-10 break-inside-avoid"
            >
              <h4
                class="text-xl font-bold text-gray-800 border-l-4 border-indigo-500 pl-3 mb-4 uppercase"
              >
                {{ getSectionTitle(String(key)) }}
              </h4>

              <p
                v-if="typeof content === 'string'"
                class="text-justify leading-relaxed bg-gray-50 p-4 rounded-lg border border-gray-100"
              >
                {{ content }}
              </p>

              <ul v-else-if="Array.isArray(content)" class="space-y-2">
                <li
                  v-for="(item, idx) in content"
                  :key="idx"
                  class="flex items-start gap-2"
                >
                  <span class="text-indigo-500 mt-1 font-bold">●</span>
                  <span class="text-gray-700">{{ item }}</span>
                </li>
              </ul>

              <div
                v-else-if="typeof content === 'object' && content !== null"
                class="grid grid-cols-1 md:grid-cols-2 gap-4"
              >
                <div
                  v-for="(subVal, subKey) in content"
                  :key="subKey"
                  class="bg-white border border-gray-200 p-4 rounded-lg shadow-sm hover:shadow-md transition-all hover:border-indigo-200"
                >
                  <span
                    class="block font-bold text-indigo-700 mb-2 pb-2 border-b border-gray-100"
                  >
                    {{ getSectionTitle(String(subKey)) }}
                  </span>
                  <span class="text-gray-700 leading-relaxed block text-sm">
                    {{ subVal }}
                  </span>
                </div>
              </div>
            </div>
            <div
              v-if="
                !store.result.detailed_report ||
                Object.keys(store.result.detailed_report).length === 0
              "
            >
              <el-empty
                description="Báo cáo chi tiết đang chờ chuyên gia phân tích..."
              />
            </div>
          </div>

          <div v-else class="relative">
            <div
              class="prose max-w-none text-gray-400 select-none filter blur-sm"
            >
              <h4 class="text-lg font-bold">1. Tổng quan hành vi</h4>
              <p>
                Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do
                eiusmod tempor incididunt ut labore et dolore magna aliqua.
              </p>
              <h4 class="text-lg font-bold mt-6">2. Hồ sơ năng lực</h4>
              <div class="grid grid-cols-2 gap-4">
                <div class="bg-gray-100 h-24 rounded border"></div>
                <div class="bg-gray-100 h-24 rounded border"></div>
                <div class="bg-gray-100 h-24 rounded border"></div>
                <div class="bg-gray-100 h-24 rounded border"></div>
              </div>
            </div>

            <div
              class="absolute inset-0 z-10 flex flex-col items-center justify-center bg-white/60 backdrop-blur-[2px]"
            >
              <div
                class="text-center bg-white p-8 rounded-2xl shadow-xl border border-blue-100 max-w-md animate-fade-in-up"
              >
                <div
                  class="w-16 h-16 bg-yellow-100 rounded-full flex items-center justify-center mx-auto mb-4"
                >
                  <el-icon class="text-3xl text-yellow-600"><Lock /></el-icon>
                </div>
                <h3 class="text-xl font-bold text-gray-800 mb-2">
                  Mở khóa toàn bộ báo cáo
                </h3>
                <p class="text-gray-500 mb-6 text-sm">
                  Khám phá phân tích chuyên sâu về tính cách, định hướng nghề
                  nghiệp và lộ trình phát triển bản thân.
                </p>

                <el-button
                  type="primary"
                  size="large"
                  class="!w-full !font-bold !h-12 !text-lg !rounded-lg shadow-lg shadow-blue-200"
                  :loading="isRedirecting"
                  @click="handlePayment"
                >
                  {{ isRedirecting ? "Đang chuyển hướng..." : "Mở khóa ngay" }}
                </el-button>
                <p class="text-xs text-gray-400 mt-2">
                  Thanh toán an toàn qua VNPAY
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pattern-dots {
  background-image: radial-gradient(
    rgba(255, 255, 255, 0.2) 1px,
    transparent 1px
  );
  background-size: 20px 20px;
}
.animate-fade-in-up {
  animation: fadeInUp 0.5s ease-out;
}
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
