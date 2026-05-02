<template>
  <div class="space-y-6 flex flex-col w-full max-w-full overflow-hidden">
    <div
      v-if="!lesson"
      class="bg-slate-900 rounded-3xl overflow-hidden aspect-video flex flex-col items-center justify-center text-white shadow-xl w-full"
    >
      <span class="text-6xl mb-4 block animate-bounce">🎬</span>
      <p class="text-lg font-medium text-slate-300">
        Vui lòng chọn một bài giảng ở danh sách bên phải
      </p>
    </div>

    <div
      v-else-if="lessonType === 'ARTICLE'"
      class="bg-white rounded-3xl p-8 md:p-12 shadow-sm border border-slate-100 min-h-[500px] w-full overflow-hidden"
    >
      <h2
        class="text-3xl font-black text-slate-800 mb-6 border-b border-slate-100 pb-4 break-words"
      >
        {{ lesson.title }}
      </h2>
      <div
        class="prose max-w-none text-slate-700 leading-relaxed break-words whitespace-pre-wrap break-all overflow-hidden"
        style="word-break: break-word"
        v-html="lesson.content || '<p>Đang cập nhật...</p>'"
      ></div>
    </div>

    <div
      v-else-if="lessonType === 'PDF'"
      class="bg-slate-50 rounded-3xl overflow-hidden border border-slate-200 flex flex-col w-full aspect-[4/3] max-h-[800px] shadow-sm relative"
    >
      <div
        class="bg-white p-4 border-b border-slate-200 flex justify-between items-center z-10 shrink-0"
      >
        <h3 class="font-bold text-slate-700 flex items-center gap-2">
          <span class="text-xl">📄</span> Trình đọc tài liệu PDF
        </h3>
        <el-button
          tag="a"
          :href="rawVideoUrl"
          target="_blank"
          size="small"
          type="primary"
          plain
          class="font-bold"
        >
          Mở tab mới ↗
        </el-button>
      </div>
      <iframe
        :src="rawVideoUrl + '#toolbar=0'"
        class="w-full flex-1 border-none bg-slate-100"
        title="PDF Viewer"
      ></iframe>
    </div>

    <div
      v-else-if="isYouTube"
      class="bg-slate-900 rounded-3xl overflow-hidden aspect-video shadow-2xl border border-slate-800 relative flex items-center justify-center w-full"
    >
      <div id="youtube-player-container" class="w-full h-full"></div>
      <div
        class="absolute top-4 left-4 bg-red-600/90 backdrop-blur text-white text-xs font-bold px-3 py-1.5 rounded-lg flex items-center gap-2 z-10 shadow-lg pointer-events-none"
      >
        <span>▶</span> YouTube Smart Player
      </div>
    </div>

    <div
      v-else
      class="bg-slate-900 rounded-3xl overflow-hidden aspect-video relative shadow-2xl border border-slate-800 w-full"
    >
      <video
        ref="videoRef"
        class="w-full h-full object-cover"
        controls
        :src="rawVideoUrl"
        @play="onMp4Play"
        @pause="onMp4Pause"
        @ended="onMp4Ended"
      ></video>
    </div>

    <div
      class="bg-white p-6 md:px-8 rounded-2xl border border-slate-100 shadow-sm flex flex-col md:flex-row md:items-center justify-between mt-auto gap-6 w-full overflow-hidden shrink-0"
    >
      <div class="flex-1 min-w-0">
        <h2 class="text-xl font-bold text-slate-800 mb-3 truncate">
          {{ lesson?.title || "Chưa chọn bài giảng" }}
        </h2>

        <p
          v-if="targetSeconds === 9999"
          class="text-slate-400 text-sm font-bold flex items-center gap-2"
        >
          <span class="animate-spin">⏳</span> Đang tính toán tổng thời lượng...
        </p>

        <div v-else class="space-y-2 max-w-md w-full">
          <div
            class="flex items-center justify-between text-sm font-bold"
            :class="
              isUnlockable || isCompleted
                ? 'text-emerald-600'
                : 'text-slate-600'
            "
          >
            <span
              >⏱ Đã học: {{ formatTime(watchedSeconds) }} /
              {{ formatTime(targetSeconds) }}</span
            >
            <span>{{ percentWatched }}%</span>
          </div>

          <div
            class="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden flex"
          >
            <div
              class="h-full transition-all duration-1000 ease-out"
              :class="
                isUnlockable || isCompleted ? 'bg-emerald-500' : 'bg-blue-500'
              "
              :style="{ width: percentWatched + '%' }"
            ></div>
          </div>

          <p
            v-if="percentWatched < requiredPercent"
            class="text-orange-500 text-xs font-bold mt-1"
          >
            🔒 Yêu cầu đạt tối thiểu {{ requiredPercent }}% thời lượng để hoàn thành.
          </p>
          <p
            v-else-if="percentWatched >= requiredPercent && percentWatched < 100"
            class="text-indigo-600 text-xs font-bold mt-1"
          >
            ✨ Bạn đã có thể chuyển bài, hoặc xem nốt tùy ý!
          </p>
          <p v-else class="text-emerald-500 text-xs font-bold mt-1">
            🎉 Bạn đã xem trọn vẹn 100% nội dung bài học!
          </p>
        </div>
      </div>

      <div class="shrink-0">
        <el-button
          type="success"
          class="!rounded-xl !h-14 !px-8 !text-lg !font-bold transition-all duration-300 w-full"
          :class="
            isCompleted
              ? '!bg-emerald-100 !text-emerald-600 !border-emerald-200'
              : ''
          "
          @click="$emit('complete', lesson)"
          :disabled="!lesson || (!isCompleted && !isUnlockable)"
        >
          <span v-if="isCompleted">Chuyển sang bài tiếp theo ➔</span>
          <span v-else-if="!isUnlockable"
            >🔒 Đang học... ({{ percentWatched }}%)</span
          >
          <span v-else>Đánh dấu hoàn thành ➔</span>
        </el-button>
      </div>
    </div>
   <!-- Câu lệnh hiển thị dialog khi phát hiện người dùng không tương tác trong thời gian dài (anti-cheat) -->
    <el-dialog
      v-model="isIdlePromptVisible"
      title="Khóa học đang tạm dừng!"
      width="400px"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      center
      class="!rounded-2xl"
    >
      <div class="text-center flex flex-col items-center">
        <span class="text-6xl mb-4 animate-bounce">☕</span>
        <p class="text-slate-600 font-medium mb-2">
          Hệ thống nhận thấy bạn không có tương tác nào trong thời gian dài.
        </p>
        <p class="text-sm text-slate-400">
          Video đã được tạm dừng để đảm bảo bạn không bỏ lỡ nội dung quan trọng.
        </p>
      </div>
      <template #footer>
        <el-button 
          type="primary" 
          @click="resumeFromIdle" 
          class="!w-full !h-12 !rounded-xl font-bold text-lg"
        >
          Tôi vẫn đang học
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onBeforeUnmount, nextTick, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";

declare global {
  interface Window {
    YT: any;
    onYouTubeIframeAPIReady: () => void;
  }
}

const store = useLmsAffiliateStore(); // 🌟 GỌI STORE ĐỂ DÙNG HÀM PING
const props = defineProps<{ lesson: any; completionCondition?: number; }>();
const emit = defineEmits(["complete", "auto-complete", "auto-next"]);

const requiredPercent = computed(() => props.completionCondition ?? 90);
const isCompleted = computed(() => props.lesson?.status === "COMPLETED");
const lessonType = computed(() => props.lesson?.content_type || props.lesson?.contentType || "VIDEO");
const rawVideoUrl = computed(() => props.lesson?.video_url || props.lesson?.videoUrl || "");
const isYouTube = computed(() => lessonType.value === "VIDEO" && (rawVideoUrl.value.includes("youtube.com") || rawVideoUrl.value.includes("youtu.be")));

const formatTime = (totalSeconds: number) => {
  if (totalSeconds <= 0) return "00:00";
  const h = Math.floor(totalSeconds / 3600);
  const m = Math.floor((totalSeconds % 3600) / 60);
  const s = Math.floor(totalSeconds % 60);
  const mStr = m.toString().padStart(2, "0");
  const sStr = s.toString().padStart(2, "0");
  if (h > 0) return `${h}:${mStr}:${sStr}`;
  return `${mStr}:${sStr}`;
};

const targetSeconds = ref(9999);
const watchedSeconds = ref(0);
const currentLessonId = computed(() => props.lesson?.id || props.lesson?.lesson_id);
const storageKey = computed(() => `goalin_progress_${currentLessonId.value}`);

let pingCounter = 0; // 🌟 BIẾN ĐẾM NHỊP PING ANTI-CHEAT

watch(watchedSeconds, (newVal) => {
  if (newVal > 0 && currentLessonId.value) {
    if (newVal >= targetSeconds.value) localStorage.removeItem(storageKey.value);
    else localStorage.setItem(storageKey.value, newVal.toString());
  }
});

const percentWatched = computed(() => {
  if (targetSeconds.value === 9999 || targetSeconds.value === 0) return 0;
  return Math.min(100, Math.floor((watchedSeconds.value / targetSeconds.value) * 100));
});

const isUnlockable = computed(() => percentWatched.value >= requiredPercent.value);

watch(isUnlockable, (newVal) => {
  if (newVal && !isCompleted.value) emit("auto-complete", props.lesson);
});

let textInterval: any = null; let ytInterval: any = null; let mp4Interval: any = null;
let ytPlayer: any = null; const isYtApiLoaded = ref(false); const videoRef = ref<HTMLVideoElement | null>(null);

const cleanupPlayer = () => {
  if (textInterval) clearInterval(textInterval);
  if (ytInterval) clearInterval(ytInterval);
  if (mp4Interval) clearInterval(mp4Interval);
  if (ytPlayer && ytPlayer.destroy) { try { ytPlayer.destroy(); } catch (e) {} ytPlayer = null; }
};

// 🌟 ĐÃ GẮN PING VÀO BÀI ĐỌC (TEXT/PDF)
const startTextTimer = () => {
  textInterval = setInterval(() => {
    if (document.visibilityState === "visible" && watchedSeconds.value < targetSeconds.value) {
      watchedSeconds.value++;
      pingCounter++;
      if (pingCounter >= 10) {
        store.pingLesson(currentLessonId.value, targetSeconds.value);
        pingCounter = 0;
      }
    }
    if (watchedSeconds.value >= targetSeconds.value) clearInterval(textInterval);
  }, 1000);
};

const initYoutubePlayer = () => {
  if (!isYtApiLoaded.value || !window.YT) return;
  let videoId = ""; const url = rawVideoUrl.value;
  if (url.includes("youtu.be/")) videoId = url.split("youtu.be/")[1]?.split("?")[0];
  else if (url.includes("watch?v=")) videoId = url.split("watch?v=")[1]?.split("&")[0];

  ytPlayer = new window.YT.Player("youtube-player-container", {
    videoId: videoId,
    playerVars: { autoplay: 0, rel: 0, modestbranding: 1, start: watchedSeconds.value },
    events: { onStateChange: onYoutubeStateChange },
  });
};

// 🌟 ĐÃ GẮN PING VÀO YOUTUBE
const onYoutubeStateChange = (event: any) => {
  if (targetSeconds.value === 9999 && ytPlayer.getDuration) targetSeconds.value = Math.ceil(ytPlayer.getDuration() || 0);
  if (event.data === window.YT.PlayerState.PLAYING) {
    ytInterval = setInterval(() => {
      if (watchedSeconds.value < targetSeconds.value) {
        watchedSeconds.value++;
        pingCounter++;
        if (pingCounter >= 10) {
          store.pingLesson(currentLessonId.value, targetSeconds.value);
          pingCounter = 0;
        }
      } else clearInterval(ytInterval);
    }, 1000);
  } else if (event.data === window.YT.PlayerState.ENDED) {
    if (isUnlockable.value || isCompleted.value) emit("auto-next");
    else ElMessage.warning(`Bạn không thể tua! Vui lòng xem tối thiểu ${requiredPercent.value}% thời lượng để qua bài.`);
  } else {
    if (ytInterval) clearInterval(ytInterval);
  }
};

// 🌟 ĐÃ GẮN PING VÀO MP4
const onMp4Play = (e: any) => {
  if (targetSeconds.value === 9999) targetSeconds.value = Math.ceil(e.target.duration || 0);
  mp4Interval = setInterval(() => {
    if (watchedSeconds.value < targetSeconds.value) {
      watchedSeconds.value++;
      pingCounter++;
      if (pingCounter >= 10) {
        store.pingLesson(currentLessonId.value, targetSeconds.value);
        pingCounter = 0;
      }
    } else clearInterval(mp4Interval);
  }, 1000);
};

const onMp4Pause = () => { if (mp4Interval) clearInterval(mp4Interval); };
const onMp4Ended = () => {
  if (mp4Interval) clearInterval(mp4Interval);
  if (isUnlockable.value || isCompleted.value) emit("auto-next");
  else ElMessage.warning(`Bạn không thể tua! Vui lòng xem tối thiểu ${requiredPercent.value}% thời lượng để qua bài.`);
};

watch(() => props.lesson, (newLesson) => {
  cleanupPlayer(); pingCounter = 0; // Reset biến ping khi đổi bài
  if (!newLesson) return;
  targetSeconds.value = 9999;
  const lessonId = newLesson.id || newLesson.lesson_id;
  const savedTime = localStorage.getItem(`goalin_progress_${lessonId}`);
  watchedSeconds.value = savedTime ? parseInt(savedTime, 10) : 0;

  if (lessonType.value === "VIDEO" && !isYouTube.value) {
    nextTick(() => { if (videoRef.value) videoRef.value.currentTime = watchedSeconds.value; });
  }

  // =========================================================
  // 🛡️ CODE LOGIC THỰC TẾ (Đã comment lại để dành sau demo)
  // =========================================================
  // if (lessonType.value === "ARTICLE") { 
  //   targetSeconds.value = Math.max(20, Math.ceil((newLesson.content?.length || 0) / 10)); 
  //   startTextTimer(); 
  // }
  // else if (lessonType.value === "PDF") { 
  //   targetSeconds.value = 60; 
  //   startTextTimer(); 
  // }
  // =========================================================

  // 🔥 FIX CỨNG DÀNH CHO BẢN DEMO: Tất cả bài đọc và PDF đều đếm 30s
  if (lessonType.value === "ARTICLE" || lessonType.value === "PDF") {
    targetSeconds.value = 30;
    startTextTimer();
  }

  if (isYouTube.value) setTimeout(() => initYoutubePlayer(), 500);
}, { immediate: true });

const loadYoutubeApi = () => {
  if (!window.YT) {
    const tag = document.createElement("script"); tag.src = "https://www.youtube.com/iframe_api";
    document.head.appendChild(tag); window.onYouTubeIframeAPIReady = () => (isYtApiLoaded.value = true);
  } else isYtApiLoaded.value = true;
};
loadYoutubeApi();

const handleVisibilityChange = () => {
  if (document.hidden) {
    let isCheating = false;
    if (lessonType.value === "VIDEO" && !isYouTube.value && videoRef.value && !videoRef.value.paused) { videoRef.value.pause(); isCheating = true; }
    if (isYouTube.value && ytPlayer && typeof ytPlayer.getPlayerState === 'function') {
      if (ytPlayer.getPlayerState() === window.YT.PlayerState.PLAYING) { ytPlayer.pauseVideo(); isCheating = true; }
    }
    if (isCheating) ElMessage.warning({ message: "🚨 Hệ thống đã tạm dừng video vì bạn vừa chuyển sang tab khác.", duration: 6000 });
  }
};

const isIdlePromptVisible = ref(false); let idleTimer: any = null; const IDLE_TIMEOUT_MS = 10 * 60 * 1000; 

const resetIdleTimer = () => {
  if (isIdlePromptVisible.value) return;
  if (idleTimer) clearTimeout(idleTimer);
  idleTimer = setTimeout(() => { triggerIdleState(); }, IDLE_TIMEOUT_MS);
};

const triggerIdleState = () => {
  let isPlaying = false;
  if (lessonType.value === "VIDEO" && !isYouTube.value && videoRef.value && !videoRef.value.paused) { videoRef.value.pause(); isPlaying = true; }
  if (isYouTube.value && ytPlayer && typeof ytPlayer.getPlayerState === 'function') {
    if (ytPlayer.getPlayerState() === window.YT.PlayerState.PLAYING) { ytPlayer.pauseVideo(); isPlaying = true; }
  }
  if (isPlaying) isIdlePromptVisible.value = true;
};

const resumeFromIdle = () => {
  isIdlePromptVisible.value = false; resetIdleTimer();
  if (lessonType.value === "VIDEO" && !isYouTube.value && videoRef.value) videoRef.value.play();
  if (isYouTube.value && ytPlayer) ytPlayer.playVideo();
};

onMounted(() => {
  document.addEventListener("visibilitychange", handleVisibilityChange);
  const events = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart'];
  events.forEach(event => { document.addEventListener(event, resetIdleTimer); });
  resetIdleTimer();
});

onBeforeUnmount(() => {
  document.removeEventListener("visibilitychange", handleVisibilityChange);
  const events = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart'];
  events.forEach(event => { document.removeEventListener(event, resetIdleTimer); });
  if (idleTimer) clearTimeout(idleTimer);
  cleanupPlayer();
});
</script>