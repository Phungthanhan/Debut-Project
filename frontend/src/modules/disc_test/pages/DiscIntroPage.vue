<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { VideoPlay, Check, Close } from "@element-plus/icons-vue";
// 1. Import Store chứa API khởi tạo bài test
import { useDiscClientStore } from "../stores/disc.store";
import { ElMessage } from "element-plus";

const router = useRouter();
const route = useRoute();
const store = useDiscClientStore(); // Khởi tạo store

const isAgreed = ref(false);
const isGenerating = ref(false);
const templateId = route.params.id;

onMounted(() => {
  window.scrollTo(0, 0);
});

// 2. Chuyển hàm startExam thành async để gọi API thật
const startExam = async () => {
  if (!isAgreed.value) return;

  isGenerating.value = true;

  try {
    // 3. Gọi API tạo session thật thông qua Store
    // Hàm này sẽ gọi Backend (POST /disc/sessions) và trả về ID của Attempt
    const realSessionId = await store.startTestSession(Number(templateId));

    if (realSessionId) {
      // Nếu Backend tạo session thành công, chuyển sang phòng thi với ID thật
      router.push({
        name: "DiscExam",
        params: { sessionId: realSessionId.toString() },
      });
    } else {
      // Nếu null (có lỗi từ backend), tắt loading
      isGenerating.value = false;
    }
  } catch (error) {
    console.error("Lỗi khi tạo session:", error);
    ElMessage.error("Có lỗi xảy ra khi tạo phòng thi. Vui lòng thử lại!");
    isGenerating.value = false;
  }
};
</script>

<template>
  <div
    class="min-h-screen bg-slate-900 flex items-center justify-center p-4 relative overflow-hidden font-sans"
  >
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
      <div
        class="absolute top-[-20%] left-[-10%] w-[70vw] h-[70vw] bg-blue-600/20 rounded-full blur-[100px] mix-blend-screen animate-pulse-slow"
      ></div>
      <div
        class="absolute bottom-[-20%] right-[-10%] w-[60vw] h-[60vw] bg-indigo-600/20 rounded-full blur-[100px] mix-blend-screen animate-pulse-slow"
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
          class="text-sm font-black uppercase tracking-widest text-blue-600 mb-6 flex items-center gap-2"
        >
          <span class="w-2 h-2 rounded-full bg-blue-600 animate-ping"></span>
          Luật làm bài
        </h3>

        <div class="space-y-6 relative">
          <div
            class="absolute left-4 top-4 bottom-4 w-0.5 bg-slate-200 z-0"
          ></div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-blue-600 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              1
            </div>
            <div>
              <h4 class="font-bold text-slate-800 text-lg">Đọc 4 tính từ</h4>
              <p class="text-slate-500 text-sm mt-1">
                Mỗi câu hỏi sẽ đưa ra 4 tính từ mô tả tính cách khác nhau.
              </p>
            </div>
          </div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-emerald-500 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              2
            </div>
            <div>
              <h4
                class="font-bold text-slate-800 text-lg flex items-center gap-2"
              >
                Chọn 1 "Giống nhất"
                <el-icon class="text-emerald-500"><Check /></el-icon>
              </h4>
              <p class="text-slate-500 text-sm mt-1">
                Chọn 1 tính từ mà bạn thấy mô tả ĐÚNG NHẤT về bản thân mình.
              </p>
            </div>
          </div>

          <div class="relative z-10 flex gap-4">
            <div
              class="w-8 h-8 rounded-full bg-rose-500 text-white flex items-center justify-center font-bold shrink-0 shadow-md"
            >
              3
            </div>
            <div>
              <h4
                class="font-bold text-slate-800 text-lg flex items-center gap-2"
              >
                Chọn 1 "Khác nhất"
                <el-icon class="text-rose-500"><Close /></el-icon>
              </h4>
              <p class="text-slate-500 text-sm mt-1">
                Chọn 1 tính từ mà bạn thấy SAI NHẤT (ít giống nhất) về bạn.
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
            Bạn bắt buộc phải tick đủ 2 cột cho mỗi câu hỏi.
          </p>

          <div
            class="bg-slate-50 rounded-2xl p-5 border border-slate-200 mb-8 relative overflow-hidden pointer-events-none select-none"
          >
            <div class="flex justify-between items-center mb-4 border-b pb-2">
              <span class="font-bold text-slate-700">Câu 1</span>
              <div
                class="flex gap-4 text-xs font-bold uppercase text-slate-400"
              >
                <span class="w-16 text-center text-emerald-600"
                  >Giống nhất</span
                >
                <span class="w-16 text-center text-rose-600">Khác nhất</span>
              </div>
            </div>

            <div class="space-y-3">
              <div
                class="flex justify-between items-center bg-white p-3 rounded-lg border border-slate-100 shadow-sm"
              >
                <span class="font-medium text-slate-700"
                  >Nhiệt tình, năng nổ</span
                >
                <div class="flex gap-4">
                  <div class="w-16 flex justify-center">
                    <div
                      class="w-5 h-5 rounded-full border-4 border-emerald-500 bg-white"
                    ></div>
                  </div>
                  <div class="w-16 flex justify-center">
                    <div
                      class="w-5 h-5 rounded-full border-2 border-slate-300"
                    ></div>
                  </div>
                </div>
              </div>
              <div
                class="flex justify-between items-center bg-white p-3 rounded-lg border border-slate-100 shadow-sm"
              >
                <span class="font-medium text-slate-700"
                  >Trầm tính, cẩn thận</span
                >
                <div class="flex gap-4">
                  <div class="w-16 flex justify-center">
                    <div
                      class="w-5 h-5 rounded-full border-2 border-slate-300"
                    ></div>
                  </div>
                  <div class="w-16 flex justify-center">
                    <div
                      class="w-5 h-5 rounded-full border-4 border-rose-500 bg-white"
                    ></div>
                  </div>
                </div>
              </div>
            </div>
            <div class="absolute right-12 bottom-6 animate-bounce">
              <div
                class="bg-slate-800 text-white text-xs py-1 px-2 rounded shadow-lg flex items-center gap-1"
              >
                👆 Chọn 2 ô
              </div>
            </div>
          </div>
        </div>

        <div class="mt-auto">
          <label class="flex items-start gap-3 cursor-pointer group mb-6">
            <div class="relative flex items-start">
              <input type="checkbox" v-model="isAgreed" class="peer sr-only" />
              <div
                class="w-6 h-6 rounded border-2 border-slate-300 peer-checked:bg-blue-600 peer-checked:border-blue-600 transition-colors flex items-center justify-center"
              >
                <el-icon v-if="isAgreed" class="text-white font-bold"
                  ><Check
                /></el-icon>
              </div>
            </div>
            <span
              class="text-slate-600 font-medium group-hover:text-slate-900 transition-colors pt-0.5"
            >
              Tôi đã hiểu luật !
            </span>
          </label>

          <button
            @click="startExam"
            :disabled="!isAgreed || isGenerating || store.submitting"
            class="w-full py-4 rounded-xl font-black text-lg transition-all duration-300 flex items-center justify-center gap-2"
            :class="
              isAgreed
                ? 'bg-blue-600 hover:bg-blue-700 text-white shadow-[0_10px_30px_rgba(37,99,235,0.3)] hover:-translate-y-1'
                : 'bg-slate-200 text-slate-400 cursor-not-allowed'
            "
          >
            <el-icon
              v-if="isGenerating || store.submitting"
              class="is-loading text-xl"
              ><VideoPlay
            /></el-icon>
            <el-icon v-else class="text-xl"><VideoPlay /></el-icon>
            <span>{{
              isGenerating || store.submitting
                ? "Đang tạo phòng thi..."
                : "Vào phòng thi"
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
