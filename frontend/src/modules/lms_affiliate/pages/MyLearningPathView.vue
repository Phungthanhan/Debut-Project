<template>
  <div class="max-w-5xl mx-auto p-4 md:p-8">
    <div
      v-if="store.isLoadingPath"
      class="flex justify-center items-center py-20"
    >
      <div
        class="animate-spin rounded-full h-12 w-12 border-4 border-indigo-200 border-t-indigo-600"
      ></div>
    </div>

    <div
      v-else-if="!store.myLearningPath"
      class="bg-white rounded-3xl p-12 text-center shadow-sm border border-slate-100"
    >
      <span class="text-6xl mb-4 block">🏝️</span>
      <h2 class="text-2xl font-black text-slate-800 mb-2">
        Chưa có lộ trình học tập
      </h2>
      <p class="text-slate-500">
        Bạn chưa được phân bổ vào lộ trình nào. Vui lòng liên hệ Admin nhé!
      </p>
    </div>

    <div v-else class="space-y-8">
      <div
        class="bg-gradient-to-br from-indigo-900 to-slate-900 rounded-3xl p-8 md:p-12 text-white shadow-xl relative overflow-hidden"
      >
        <div class="relative z-10">
          <span
            class="bg-indigo-500/30 text-indigo-200 text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wider mb-4 inline-block border border-indigo-400/30"
          >
            Lộ trình Bắt buộc
          </span>
          <h1 class="text-3xl md:text-5xl font-black mb-4 tracking-tight">
            {{ store.myLearningPath.title }}
          </h1>
          <p class="text-indigo-200 max-w-2xl text-lg mb-8">
            {{ store.myLearningPath.description }}
          </p>
          <div
            v-if="
              !store.myLearningPath.isCompletedIntro &&
              store.myLearningPath.pathDeadlineAt
            "
            class="mb-6 inline-block"
          >
            <div
              v-if="getDaysLeft(store.myLearningPath.pathDeadlineAt) < 0"
              class="bg-rose-500 text-white px-5 py-3 rounded-2xl font-bold flex items-center gap-3 shadow-lg border border-rose-400"
            >
              <span class="text-2xl">🚨</span>
              <div>
                <p class="text-sm">ĐÃ QUÁ HẠN HOÀN THÀNH</p>
                <p class="text-xs font-normal opacity-90">
                  Hạn cuối:
                  {{ formatDate(store.myLearningPath.pathDeadlineAt) }}
                </p>
              </div>
            </div>

            <div
              v-else-if="getDaysLeft(store.myLearningPath.pathDeadlineAt) <= 2"
              class="bg-orange-500 text-white px-5 py-3 rounded-2xl font-bold flex items-center gap-3 shadow-lg border border-orange-400"
            >
              <span class="text-2xl">⚠️</span>
              <div>
                <p class="text-sm">
                  SẮP HẾT HẠN: CÒN
                  {{ getDaysLeft(store.myLearningPath.pathDeadlineAt) }} NGÀY
                </p>
                <p class="text-xs font-normal opacity-90">
                  Hạn cuối:
                  {{ formatDate(store.myLearningPath.pathDeadlineAt) }}
                </p>
              </div>
            </div>

            <div
              v-else
              class="bg-indigo-800/50 text-indigo-100 px-5 py-3 rounded-2xl font-bold flex items-center gap-3 border border-indigo-500/30"
            >
              <span class="text-2xl">⏳</span>
              <div>
                <p class="text-sm">
                  HẠN HOÀN THÀNH: CÒN
                  {{ getDaysLeft(store.myLearningPath.pathDeadlineAt) }} NGÀY
                </p>
                <p class="text-xs font-normal opacity-80">
                  Hạn cuối:
                  {{ formatDate(store.myLearningPath.pathDeadlineAt) }}
                </p>
              </div>
            </div>
          </div>
          <div
            class="bg-white/10 p-5 rounded-2xl backdrop-blur-sm border border-white/10 max-w-md"
          >
            <div class="flex justify-between items-end mb-2">
              <span class="text-sm font-bold text-indigo-100"
                >Tiến độ hoàn thành</span
              >
              <span class="text-2xl font-black text-emerald-400"
                >{{ store.myLearningPath.progressPercent }}%</span
              >
            </div>
            <div class="w-full bg-slate-800 rounded-full h-3 overflow-hidden">
              <div
                class="bg-emerald-500 h-3 rounded-full transition-all duration-1000 ease-out"
                :style="{ width: `${store.myLearningPath.progressPercent}%` }"
              ></div>
            </div>
          </div>
        </div>

        <div
          class="absolute -bottom-24 -right-24 text-[200px] opacity-10 blur-sm transform rotate-12 pointer-events-none"
        >
          🗺️
        </div>
      </div>

      <div
        class="bg-white rounded-3xl p-6 md:p-10 shadow-sm border border-slate-100 relative"
      >
        <div
          class="absolute left-[47px] md:left-[63px] top-10 bottom-10 w-1 bg-slate-100 rounded-full z-0 hidden sm:block"
        ></div>

        <div class="space-y-6 relative z-10">
          <div
            v-for="(course, index) in store.myLearningPath.courses"
            :key="course.courseId"
            class="flex flex-col sm:flex-row gap-4 sm:gap-8 items-start group"
          >
            <div
              class="w-12 h-12 md:w-16 md:h-16 rounded-full shrink-0 flex items-center justify-center border-4 font-black text-lg md:text-xl transition-all duration-300 z-10 relative"
              :class="[
                course.status === 'COMPLETED'
                  ? 'bg-emerald-100 border-emerald-500 text-emerald-600'
                  : !course.isUnlocked
                    ? 'bg-slate-100 border-slate-200 text-slate-400'
                    : 'bg-indigo-100 border-indigo-600 text-indigo-600 shadow-lg shadow-indigo-500/30',
              ]"
            >
              <span v-if="course.status === 'COMPLETED'">✓</span>
              <span v-else-if="!course.isUnlocked">🔒</span>
              <span v-else>{{ Number(index) + 1 }}</span>
            </div>

            <div
              class="flex-1 bg-white border-2 rounded-2xl p-5 flex flex-col md:flex-row gap-5 items-center transition-all duration-300 w-full"
              :class="[
                course.status === 'COMPLETED'
                  ? 'border-emerald-100 bg-emerald-50/30'
                  : !course.isUnlocked
                    ? 'border-slate-100 opacity-60 bg-slate-50'
                    : 'border-indigo-100 hover:border-indigo-300 hover:shadow-md',
              ]"
            >
              <div
                class="w-full md:w-48 aspect-video rounded-xl bg-slate-200 shrink-0 overflow-hidden relative"
              >
                <img
                  v-if="course.thumbnailUrl"
                  :src="course.thumbnailUrl"
                  class="w-full h-full object-cover"
                />
                <div
                  v-if="!course.isUnlocked"
                  class="absolute inset-0 bg-slate-900/40 backdrop-blur-[2px] flex items-center justify-center"
                >
                  <span class="text-3xl">🔒</span>
                </div>
              </div>

              <div class="flex-1 text-center md:text-left">
                <div
                  class="flex flex-wrap items-center gap-2 justify-center md:justify-start mb-2"
                >
                  <span
                    class="text-[10px] font-black uppercase tracking-wider px-2 py-1 rounded"
                    :class="
                      course.isMandatory
                        ? 'bg-rose-100 text-rose-600'
                        : 'bg-slate-200 text-slate-600'
                    "
                  >
                    {{ course.isMandatory ? "Bắt buộc" : "Tự chọn" }}
                  </span>
                  <span
                    v-if="course.status === 'COMPLETED'"
                    class="text-[10px] font-black uppercase tracking-wider px-2 py-1 rounded bg-emerald-100 text-emerald-600"
                  >
                    Hoàn thành
                  </span>
                </div>

                <h3
                  class="text-xl font-black text-slate-800 mb-1"
                  :class="{ 'text-slate-400': !course.isUnlocked }"
                >
                  {{ course.title }}
                </h3>
                <p
                  class="text-sm font-medium"
                  :class="
                    course.isUnlocked ? 'text-slate-500' : 'text-slate-400'
                  "
                >
                  {{
                    !course.isUnlocked
                      ? "Cần hoàn thành bài trước để mở khóa"
                      : "Hệ thống đã mở khóa, có thể học ngay."
                  }}
                </p>
              </div>

              <div class="shrink-0 w-full md:w-auto">
                <el-button
                  v-if="course.isUnlocked"
                  type="primary"
                  class="w-full md:w-auto !rounded-xl !h-12 !px-8 !font-bold hover-lift"
                  :class="
                    course.status === 'COMPLETED'
                      ? '!bg-emerald-500 !border-emerald-500'
                      : '!bg-indigo-600 !border-none'
                  "
                  @click="goToCourse(course.courseId)"
                >
                  {{
                    course.status === "COMPLETED"
                      ? "Ôn tập lại"
                      : "Vào học ngay ▶"
                  }}
                </el-button>
                <el-button
                  v-else
                  disabled
                  class="w-full md:w-auto !rounded-xl !h-12 !px-8 !font-bold !bg-slate-100 !text-slate-400 !border-slate-200"
                >
                  Đã bị khóa
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useRouter } from "vue-router";
// 🌟 ĐÃ SỬA: Dùng Alias @ để import chính xác từ thư mục lms_affiliate
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import dayjs from "dayjs"; // 🔥 Thêm dòng này

const store = useLmsAffiliateStore();
const router = useRouter();

onMounted(() => {
  store.fetchMyLearningPath();
});

const goToCourse = (courseId: number) => {
  // Chuyển hướng sang trang chi tiết khóa học hiện tại của dự án
  router.push(`/portal/affiliate/courses/${courseId}`);
};

// 🔥 Thêm 2 hàm này xuống dưới cùng script
const getDaysLeft = (dateString: string) => {
  if (!dateString) return 999;
  return dayjs(dateString).diff(dayjs(), "day");
};

const formatDate = (dateString: string) => {
  if (!dateString) return "";
  return dayjs(dateString).format("DD/MM/YYYY HH:mm");
};
</script>
