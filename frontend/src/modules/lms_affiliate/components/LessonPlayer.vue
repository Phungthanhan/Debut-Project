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
  <LessonComments v-if="lesson" :lesson-id="currentLessonId" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onBeforeUnmount, nextTick } from "vue";
import { ElMessage } from "element-plus";
import LessonComments from './LessonComments.vue';

declare global {
  interface Window {
    YT: any;
    onYouTubeIframeAPIReady: () => void;
  }
}

// 🌟 ĐÃ SỬA: Nhận thêm prop completionCondition từ component cha (Khóa học)
const props = defineProps<{ 
  lesson: any;
  completionCondition?: number; 
}>();
const emit = defineEmits(["complete", "auto-complete", "auto-next"]);

// Biến lưu % yêu cầu. Nếu cha không truyền xuống thì lấy mặc định là 90%
const requiredPercent = computed(() => props.completionCondition ?? 90);

const isCompleted = computed(() => props.lesson?.status === "COMPLETED");
const lessonType = computed(
  () => props.lesson?.content_type || props.lesson?.contentType || "VIDEO",
);
const rawVideoUrl = computed(
  () => props.lesson?.video_url || props.lesson?.videoUrl || "",
);
const isYouTube = computed(
  () =>
    lessonType.value === "VIDEO" &&
    (rawVideoUrl.value.includes("youtube.com") ||
      rawVideoUrl.value.includes("youtu.be")),
);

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

const currentLessonId = computed(
  () => props.lesson?.id || props.lesson?.lesson_id,
);
const storageKey = computed(() => `goalin_progress_${currentLessonId.value}`);

watch(watchedSeconds, (newVal) => {
  if (newVal > 0 && currentLessonId.value) {
    if (newVal >= targetSeconds.value) {
      localStorage.removeItem(storageKey.value);
    } else {
      localStorage.setItem(storageKey.value, newVal.toString());
    }
  }
});

const percentWatched = computed(() => {
  if (targetSeconds.value === 9999 || targetSeconds.value === 0) return 0;
  return Math.min(
    100,
    Math.floor((watchedSeconds.value / targetSeconds.value) * 100),
  );
});

// 🌟 ĐÃ SỬA: Đổi 80 thành requiredPercent
const isUnlockable = computed(() => percentWatched.value >= requiredPercent.value);

watch(isUnlockable, (newVal) => {
  if (newVal && !isCompleted.value) {
    emit("auto-complete", props.lesson);
  }
});

let textInterval: any = null;
let ytInterval: any = null;
let mp4Interval: any = null;

let ytPlayer: any = null;
const isYtApiLoaded = ref(false);
const videoRef = ref<HTMLVideoElement | null>(null);

const cleanupPlayer = () => {
  if (textInterval) clearInterval(textInterval);
  if (ytInterval) clearInterval(ytInterval);
  if (mp4Interval) clearInterval(mp4Interval);
  if (ytPlayer && ytPlayer.destroy) {
    try {
      ytPlayer.destroy();
    } catch (e) {}
    ytPlayer = null;
  }
};

const startTextTimer = () => {
  textInterval = setInterval(() => {
    if (
      document.visibilityState === "visible" &&
      watchedSeconds.value < targetSeconds.value
    ) {
      watchedSeconds.value++;
    }
    if (watchedSeconds.value >= targetSeconds.value)
      clearInterval(textInterval);
  }, 1000);
};

const initYoutubePlayer = () => {
  if (!isYtApiLoaded.value || !window.YT) return;
  let videoId = "";
  const url = rawVideoUrl.value;
  if (url.includes("youtu.be/"))
    videoId = url.split("youtu.be/")[1]?.split("?")[0];
  else if (url.includes("watch?v="))
    videoId = url.split("watch?v=")[1]?.split("&")[0];

  ytPlayer = new window.YT.Player("youtube-player-container", {
    videoId: videoId,
    playerVars: {
      autoplay: 0,
      rel: 0,
      modestbranding: 1,
      start: watchedSeconds.value,
    },
    events: { onStateChange: onYoutubeStateChange },
  });
};

const onYoutubeStateChange = (event: any) => {
  if (targetSeconds.value === 9999 && ytPlayer.getDuration) {
    targetSeconds.value = Math.ceil(ytPlayer.getDuration() || 0);
  }
  if (event.data === window.YT.PlayerState.PLAYING) {
    ytInterval = setInterval(() => {
      if (watchedSeconds.value < targetSeconds.value) watchedSeconds.value++;
      else clearInterval(ytInterval);
    }, 1000);
  } else if (event.data === window.YT.PlayerState.ENDED) {
    if (isUnlockable.value || isCompleted.value) {
      emit("auto-next");
    } else {
      // 🌟 ĐÃ SỬA: Hiển thị đúng số % bị thiếu
      ElMessage.warning(
        `Bạn không thể tua! Vui lòng xem tối thiểu ${requiredPercent.value}% thời lượng để qua bài.`
      );
    }
  } else {
    if (ytInterval) clearInterval(ytInterval);
  }
};

const onMp4Play = (e: any) => {
  if (targetSeconds.value === 9999)
    targetSeconds.value = Math.ceil(e.target.duration || 0);
  mp4Interval = setInterval(() => {
    if (watchedSeconds.value < targetSeconds.value) watchedSeconds.value++;
    else clearInterval(mp4Interval);
  }, 1000);
};

const onMp4Pause = () => {
  if (mp4Interval) clearInterval(mp4Interval);
};

const onMp4Ended = () => {
  if (mp4Interval) clearInterval(mp4Interval);
  if (isUnlockable.value || isCompleted.value) {
    emit("auto-next");
  } else {
    // 🌟 ĐÃ SỬA: Hiển thị đúng số % bị thiếu
    ElMessage.warning(
      `Bạn không thể tua! Vui lòng xem tối thiểu ${requiredPercent.value}% thời lượng để qua bài.`
    );
  }
};

watch(
  () => props.lesson,
  (newLesson) => {
    cleanupPlayer();
    if (!newLesson) return;

    targetSeconds.value = 9999;

    const lessonId = newLesson.id || newLesson.lesson_id;
    const savedTime = localStorage.getItem(`goalin_progress_${lessonId}`);
    watchedSeconds.value = savedTime ? parseInt(savedTime, 10) : 0;

    if (lessonType.value === "VIDEO" && !isYouTube.value) {
      nextTick(() => {
        if (videoRef.value) {
          videoRef.value.currentTime = watchedSeconds.value;
        }
      });
    }

    if (lessonType.value === "ARTICLE") {
      targetSeconds.value = Math.max(
        20,
        Math.ceil((newLesson.content?.length || 0) / 10),
      );
      startTextTimer();
    } else if (lessonType.value === "PDF") {
      targetSeconds.value = 60;
      startTextTimer();
    }

    if (isYouTube.value) setTimeout(() => initYoutubePlayer(), 500);
  },
  { immediate: true },
);

const loadYoutubeApi = () => {
  if (!window.YT) {
    const tag = document.createElement("script");
    tag.src = "https://www.youtube.com/iframe_api";
    document.head.appendChild(tag);
    window.onYouTubeIframeAPIReady = () => (isYtApiLoaded.value = true);
  } else {
    isYtApiLoaded.value = true;
  }
};
loadYoutubeApi();

onBeforeUnmount(cleanupPlayer);
</script>