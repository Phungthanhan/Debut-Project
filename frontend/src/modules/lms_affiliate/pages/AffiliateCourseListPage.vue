<template>
  <div class="page p-4 md:p-8 max-w-7xl mx-auto space-y-8 hide-scrollbar">
    <div
      class="relative overflow-hidden rounded-[var(--radius)] bg-gradient-to-br from-slate-900 via-indigo-900 to-blue-900 p-8 md:p-12 text-white shadow-xl transition-smooth hover:shadow-2xl"
    >
      <div class="relative z-10">
        <div
          class="inline-block bg-white/10 backdrop-blur-md px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-widest mb-4 border border-white/20 text-indigo-200"
        >
          Hệ thống đào tạo
        </div>
        <h1 class="text-3xl md:text-5xl font-black mb-4 tracking-tight">
          Lộ Trình Trở Thành Chuyên Gia
        </h1>
        <p
          class="text-indigo-200 max-w-2xl text-base md:text-lg leading-relaxed"
        >
          Hoàn thành các khóa học theo thứ tự để mở khóa toàn bộ đặc quyền
          Affiliate. Chinh phục từng bài giảng để gia tăng doanh thu của bạn!
        </p>
      </div>

      <div
        class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-80 h-80 bg-blue-500 opacity-20 rounded-full blur-3xl pointer-events-none"
      ></div>
      <div
        class="absolute bottom-0 right-1/3 translate-y-1/2 w-64 h-64 bg-purple-500 opacity-20 rounded-full blur-3xl pointer-events-none"
      ></div>
      <div
        class="absolute -bottom-8 -right-8 text-[12rem] opacity-10 rotate-12 pointer-events-none"
      >
        🎓
      </div>
    </div>

    <div v-loading="store.isLoading" class="min-h-[400px]">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold text-slate-800 flex items-center gap-2">
          <span class="w-2 h-6 bg-blue-600 rounded-full"></span>
          Danh sách khóa học
        </h2>
        <span
          class="text-sm font-medium text-slate-500 bg-white px-4 py-2 rounded-lg shadow-sm border border-slate-200"
        >
          Tổng cộng: <b>{{ store.myCourses.length }}</b> khóa
        </span>
      </div>

      <div
        class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6"
      >
        <div
          v-for="(course, index) in store.myCourses"
          :key="course.id"
          class="bg-white rounded-2xl flex flex-col p-0 overflow-hidden relative group border-2 transition-all duration-300 shadow-sm hover:shadow-xl"
          :class="
            course.is_unlocked || course.isUnlocked
              ? 'border-transparent hover:border-blue-200 hover:-translate-y-1'
              : 'border-slate-100 opacity-80'
          "
        >
          <div
            class="absolute top-3 left-3 z-20 w-8 h-8 rounded-full bg-white/90 backdrop-blur-sm text-slate-800 font-black flex items-center justify-center text-sm shadow-sm border border-white/20"
          >
            {{ index + 1 }}
          </div>

          <div
            class="h-44 bg-slate-100 relative flex items-center justify-center overflow-hidden"
          >
            <img
              v-if="course.thumbnail_url || course.thumbnailUrl"
              :src="course.thumbnail_url || course.thumbnailUrl"
              class="absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-105 z-0"
            />
            <div
              v-else
              class="absolute inset-0 bg-gradient-to-br from-indigo-100 to-blue-50 transition-transform duration-500 group-hover:scale-105 z-0"
            ></div>

            <span
              v-if="!course.thumbnail_url && !course.thumbnailUrl"
              class="text-6xl relative z-10 transition-transform duration-500 group-hover:scale-110 group-hover:rotate-3"
            >
              {{ course.is_unlocked || course.isUnlocked ? "📘" : "📓" }}
            </span>

            <div
              v-if="!(course.is_unlocked || course.isUnlocked)"
              class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm flex flex-col items-center justify-center text-white z-10 transition-all"
            >
              <div
                class="w-12 h-12 bg-white/20 rounded-full flex items-center justify-center mb-2 shadow-lg backdrop-blur-md"
              >
                <span class="text-xl">🔒</span>
              </div>
              <p
                class="text-[11px] font-extrabold uppercase tracking-widest bg-slate-900/60 px-3 py-1 rounded-full"
              >
                Chưa mở khóa
              </p>
            </div>

            <div
              v-else-if="course.progress === '100%'"
              class="absolute top-3 right-3 bg-gradient-to-r from-emerald-400 to-teal-500 text-white text-[10px] font-black px-3 py-1.5 rounded-full shadow-lg uppercase tracking-wider z-20 flex items-center gap-1 border border-emerald-300/50"
            >
              <span>✓</span> Hoàn thành
            </div>
          </div>

          <div class="p-5 flex-1 flex flex-col bg-white">
            <h3
              class="text-lg font-bold text-slate-800 mb-4 line-clamp-2 h-14 group-hover:text-blue-600 transition-colors"
            >
              {{ course.title }}
            </h3>

            <div class="mb-5 mt-auto">
              <div
                class="flex items-center justify-between text-xs mb-2 font-bold"
              >
                <span
                  :class="
                    course.is_unlocked || course.isUnlocked
                      ? 'text-blue-600'
                      : 'text-slate-400'
                  "
                  >Tiến độ</span
                >
                <span
                  :class="
                    course.progress === '100%'
                      ? 'text-emerald-500'
                      : 'text-slate-600'
                  "
                  >{{ course.progress }}</span
                >
              </div>
              <div class="w-full bg-slate-100 rounded-full h-2 overflow-hidden">
                <div
                  class="h-full rounded-full transition-all duration-1000 ease-out"
                  :class="
                    course.progress === '100%'
                      ? 'bg-gradient-to-r from-emerald-400 to-teal-500'
                      : course.is_unlocked || course.isUnlocked
                        ? 'bg-gradient-to-r from-blue-500 to-indigo-500'
                        : 'bg-slate-300'
                  "
                  :style="{ width: course.progress || '0%' }"
                ></div>
              </div>
            </div>

            <el-button
              v-if="course.is_unlocked || course.isUnlocked"
              type="primary"
              class="w-full !rounded-xl !h-12 !font-bold !text-sm transition-all shadow-sm"
              :class="
                course.progress === '100%'
                  ? '!bg-teal-50 hover:!bg-teal-100 !text-teal-700 !border-teal-200'
                  : '!bg-blue-600 hover:!bg-blue-700 !border-none hover:shadow-lg hover:shadow-blue-500/30'
              "
              @click="goToCourse(course.id)"
            >
              <span v-if="course.progress === '0%'">🚀 Bắt đầu ngay</span>
              <span v-else-if="course.progress === '100%'">🔄 Ôn tập lại</span>
              <span v-else>▶ Tiếp tục học</span>
            </el-button>

            <el-button
              v-else
              disabled
              class="w-full !rounded-xl !h-12 !font-bold !bg-slate-50 !text-slate-400 !border-slate-200"
            >
              Đang khóa
            </el-button>
          </div>
        </div>
      </div>

      <div
        v-if="!store.isLoading && store.myCourses.length === 0"
        class="flex flex-col items-center justify-center py-20 text-center border-dashed border-2 border-slate-200 bg-slate-50/50 rounded-2xl mt-6"
      >
        <div class="text-6xl mb-4 opacity-50 grayscale">📦</div>
        <h3 class="text-xl font-bold text-slate-700 mb-2">Chưa có khóa học</h3>
        <p class="text-slate-500">
          Hệ thống đang cập nhật lộ trình. Vui lòng quay lại sau nhé!
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { useLmsAffiliateStore } from "../stores/lms-affiliate.store";

const store = useLmsAffiliateStore();
const router = useRouter();

onMounted(() => {
  store.fetchMyCourses();
});

const goToCourse = (courseId: number) => {
  // Chuyển hướng tới trang bài giảng Affiliate chuẩn theo cấu hình router của bạn
  router.push(`/portal/lms-courses/${courseId}/lessons`);
};
</script>

<style scoped>
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
</style>
