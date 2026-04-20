<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Check, VideoPlay } from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter();

const discAttemptId = route.query.discAttemptId;
const isAgreed = ref(false);
const isGenerating = ref(false);

onMounted(() => {
  window.scrollTo(0, 0);
  if (!discAttemptId) {
    router.push("/disc/library");
  }
});

const startExam = () => {
  if (!isAgreed.value) return;

  isGenerating.value = true;
  // Giả lập loading 800ms để chuyển trang mượt mà
  setTimeout(() => {
    router.push({
      name: "HollandExam",
      query: { discAttemptId: discAttemptId }, // Truyền ID sang trang Exam thật
    });
  }, 800);
};
</script>

<template>
  <div
    class="min-h-screen bg-slate-900 flex items-center justify-center p-4 relative overflow-hidden font-sans"
  >
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
      <div
        class="absolute top-[-20%] left-[-10%] w-[70vw] h-[70vw] bg-emerald-600/20 rounded-full blur-[100px] mix-blend-screen animate-pulse-slow"
      ></div>
      <div
        class="absolute bottom-[-20%] right-[-10%] w-[60vw] h-[60vw] bg-teal-600/20 rounded-full blur-[100px] mix-blend-screen animate-pulse-slow"
        style="animation-delay: 2s"
      ></div>
      <div
        class="absolute inset-0 bg-[url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PGNpcmNsZSBjeD0iMSIgY3k9IjEiIHI9IjEiIGZpbGw9InJnYmEoMjU1LDI1NSwyNTUsMC4wNSkiLz48L3N2Zz4=')]"
      ></div>
    </div>

    <div
      class="relative z-10 w-full max-w-4xl bg-white rounded-[2rem] shadow-2xl overflow-hidden flex flex-col md:flex-row animate-scale-up"
    >
      <div
        class="w-full md:w-5/12 bg-slate-50 p-8 md:p-10 border-r border-slate-100 flex flex-col justify-center"
      >
        <h3
          class="text-sm font-black uppercase tracking-widest text-emerald-600 mb-6 flex items-center gap-2"
        >
          <span class="w-2 h-2 rounded-full bg-emerald-600 animate-ping"></span>
          Luật làm bài Holland
        </h3>

        <div class="space-y-6 relative">
          <div
            class="absolute left-4 top-4 bottom-4 w-0.5 bg-slate-200 z-0"
          ></div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-emerald-600 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              1
            </div>
            <div>
              <h4 class="font-bold text-slate-800 text-lg">Đọc hoạt động</h4>
              <p class="text-slate-500 text-sm mt-1">
                Mỗi câu hỏi sẽ mô tả một công việc hoặc hoạt động cụ thể.
              </p>
            </div>
          </div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-teal-500 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              2
            </div>
            <div>
              <h4 class="font-bold text-slate-800 text-lg">Đánh giá mức độ</h4>
              <p class="text-slate-500 text-sm mt-1">
                Chọn mức độ từ 1 (Rất ghét) đến 5 (Rất thích) dựa trên cảm nhận
                của bạn.
              </p>
            </div>
          </div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-orange-500 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              3
            </div>
            <div>
              <h4 class="font-bold text-slate-800 text-lg">
                Trả lời trung thực
              </h4>
              <p class="text-slate-500 text-sm mt-1">
                Đánh giá dựa trên <b>sở thích</b> tự nhiên, không phải dựa trên
                năng lực hiện tại của bạn.
              </p>
            </div>
          </div>
        </div>
      </div>

      <div
        class="w-full md:w-7/12 p-8 md:p-12 flex flex-col justify-between bg-white"
      >
        <div>
          <h2 class="text-3xl font-black text-slate-900 mb-2">
            Ví dụ trực quan
          </h2>
          <p class="text-slate-500 mb-8">
            Bạn cần chọn 1 mức độ yêu thích cho mỗi câu.
          </p>

          <div
            class="bg-slate-50 rounded-2xl p-6 border border-slate-200 mb-8 relative overflow-hidden pointer-events-none select-none"
          >
            <h3
              class="text-lg font-medium text-slate-800 mb-6 text-center leading-relaxed"
            >
              "Lắp ráp, sửa chữa máy móc thiết bị"
            </h3>

            <div class="flex justify-center gap-2 md:gap-4 relative z-10">
              <div
                class="w-10 h-10 rounded-full border-2 border-slate-300 bg-white flex items-center justify-center text-slate-400 font-bold"
              >
                1
              </div>
              <div
                class="w-10 h-10 rounded-full border-2 border-slate-300 bg-white flex items-center justify-center text-slate-400 font-bold"
              >
                2
              </div>
              <div
                class="w-10 h-10 rounded-full border-transparent bg-slate-400 text-white shadow-md flex items-center justify-center font-bold scale-110"
              >
                <el-icon class="text-xl"><Check /></el-icon>
              </div>
              <div
                class="w-10 h-10 rounded-full border-2 border-slate-300 bg-white flex items-center justify-center text-slate-400 font-bold"
              >
                4
              </div>
              <div
                class="w-10 h-10 rounded-full border-2 border-slate-300 bg-white flex items-center justify-center text-slate-400 font-bold"
              >
                5
              </div>
            </div>

            <div
              class="absolute left-1/2 bottom-2 transform -translate-x-1/2 translate-y-4 animate-bounce"
            >
              <div
                class="bg-slate-800 text-white text-xs py-1 px-3 rounded shadow-lg flex items-center gap-1"
              >
                👆 Chọn 1 mức độ
              </div>
            </div>
          </div>
        </div>

        <div class="mt-auto">
          <label class="flex items-start gap-3 cursor-pointer group mb-6">
            <div class="relative flex items-start">
              <input type="checkbox" v-model="isAgreed" class="peer sr-only" />
              <div
                class="w-6 h-6 rounded border-2 border-slate-300 peer-checked:bg-emerald-600 peer-checked:border-emerald-600 transition-colors flex items-center justify-center"
              >
                <el-icon v-if="isAgreed" class="text-white font-bold"
                  ><Check
                /></el-icon>
              </div>
            </div>
            <span
              class="text-slate-600 font-medium group-hover:text-slate-900 transition-colors pt-0.5"
            >
              Tôi đã hiểu luật. Sẵn sàng khám phá sở thích nghề nghiệp!
            </span>
          </label>

          <button
            @click="startExam"
            :disabled="!isAgreed || isGenerating"
            class="w-full py-4 rounded-xl font-black text-lg transition-all duration-300 flex items-center justify-center gap-2"
            :class="
              isAgreed
                ? 'bg-emerald-600 hover:bg-emerald-700 text-white shadow-[0_10px_30px_rgba(5,150,105,0.3)] hover:-translate-y-1'
                : 'bg-slate-200 text-slate-400 cursor-not-allowed'
            "
          >
            <el-icon v-if="isGenerating" class="is-loading text-xl"
              ><VideoPlay
            /></el-icon>
            <el-icon v-else class="text-xl"><VideoPlay /></el-icon>
            <span>{{
              isGenerating ? "Đang chuẩn bị phòng thi..." : "Vào phòng thi"
            }}</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes pulse-slow {
  0%,
  100% {
    transform: scale(1);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}
.animate-pulse-slow {
  animation: pulse-slow 6s infinite ease-in-out;
}
@keyframes scaleUp {
  from {
    opacity: 0;
    transform: scale(0.95) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
.animate-scale-up {
  animation: scaleUp 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
</style>
