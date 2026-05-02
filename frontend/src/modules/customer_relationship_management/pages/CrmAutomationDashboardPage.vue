<template>
  <div
    class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50"
  >
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4"
    >
      <div>
        <h1
          class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-2"
        >
          <span>📡</span> Tổng đài Automation
        </h1>
        <p class="text-slate-500 font-medium mt-1">
          Trạm quan sát sức khỏe toàn bộ hệ thống Marketing Tự động.
        </p>
      </div>
      <div
        class="flex items-center gap-3 bg-white p-2 rounded-xl border border-slate-200 shadow-sm"
      >
        <div
          class="w-3 h-3 rounded-full bg-emerald-500 animate-pulse shadow-[0_0_8px_rgba(16,185,129,0.5)]"
        ></div>
        <span class="text-sm font-bold text-slate-600 mr-2"
          >Hệ thống đang hoạt động</span
        >
        <el-button
          circle
          size="small"
          @click="store.fetchDashboardData"
          :loading="store.isLoading || store.isRefreshingFeed"
          title="Làm mới ngay"
        >
          <i class="el-icon-refresh">🔄</i>
        </el-button>
      </div>
    </div>

    <div
      class="grid grid-cols-1 md:grid-cols-3 gap-6"
      v-loading="store.isLoading"
    >
      <div
        class="bg-gradient-to-br from-indigo-500 to-blue-600 rounded-3xl p-6 text-white shadow-lg shadow-blue-200 relative overflow-hidden"
      >
        <div class="absolute -right-4 -bottom-4 text-8xl opacity-20">⚙️</div>
        <h3
          class="text-indigo-100 font-bold uppercase tracking-widest text-xs mb-2"
        >
          Đang xử lý trong Phễu
        </h3>
        <div class="flex items-end gap-2">
          <span class="text-5xl font-black">{{
            store.metrics.activeLeadsInWorkflow
          }}</span>
          <span class="text-indigo-100 font-medium mb-1">tiến trình</span>
        </div>
        <p
          class="text-xs text-indigo-100 mt-4 bg-white/20 inline-block px-3 py-1 rounded-full backdrop-blur-sm"
        >
          Đang chờ gửi Mail/Zalo hoặc đợi Delay
        </p>
      </div>

      <div
        class="bg-white rounded-3xl border border-slate-100 p-6 shadow-sm relative overflow-hidden"
      >
        <div class="absolute -right-4 -top-4 text-8xl opacity-5">📤</div>
        <h3
          class="text-slate-400 font-bold uppercase tracking-widest text-xs mb-2"
        >
          Tin nhắn gửi hôm nay
        </h3>
        <div class="flex items-end gap-2">
          <span class="text-5xl font-black text-emerald-500">{{
            store.metrics.messagesSentToday
          }}</span>
          <span class="text-slate-500 font-medium mb-1">lượt</span>
        </div>
        <div class="mt-4 flex gap-2">
          <el-tag
            size="small"
            type="success"
            effect="light"
            class="!rounded-md !border-none font-bold"
            >Zalo ZNS</el-tag
          >
          <el-tag
            size="small"
            type="primary"
            effect="light"
            class="!rounded-md !border-none font-bold"
            >Email</el-tag
          >
        </div>
      </div>

      <div
        class="bg-white rounded-3xl border border-slate-100 p-6 shadow-sm relative overflow-hidden"
      >
        <div class="absolute right-0 top-0 bottom-0 w-2 bg-rose-500"></div>
        <h3
          class="text-slate-400 font-bold uppercase tracking-widest text-xs mb-2"
        >
          Blacklist / Danh sách đen
        </h3>
        <div class="flex items-end gap-2">
          <span class="text-5xl font-black text-rose-500">{{
            store.metrics.totalBlacklisted
          }}</span>
          <span class="text-slate-500 font-medium mb-1">người</span>
        </div>
        <p class="text-xs text-slate-500 mt-4">
          Khách đã Unsubscribe hoặc Email chết.
        </p>
      </div>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-100 shadow-sm flex flex-col flex-1 min-h-[500px] overflow-hidden"
    >
      <div
        class="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50/50"
      >
        <h2 class="font-black text-slate-800 text-lg flex items-center gap-2">
          <span class="w-2 h-2 rounded-full bg-red-500 animate-ping"></span>
          Live Stream Tương tác
        </h2>
        <span class="text-xs font-bold text-slate-400 uppercase tracking-widest"
          >50 Hoạt động mới nhất</span
        >
      </div>

      <div
        class="flex-1 overflow-y-auto p-6 bg-slate-50 custom-scrollbar"
        v-loading="store.isLoading && !store.isRefreshingFeed"
      >
        <div
          v-if="store.activities.length > 0"
          class="flex flex-col gap-4 max-w-4xl mx-auto"
        >
          <div
            v-for="(act, index) in store.activities"
            :key="act.id"
            class="bg-white p-4 rounded-2xl shadow-sm border border-slate-100 flex items-start gap-4 transition-all hover:shadow-md hover:-translate-y-0.5 animate-slide-in"
            :style="{ animationDelay: `${index * 50}ms` }"
          >
            <div
              class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 mt-1"
              :class="getIconStyle(act.interactionType).bg"
            >
              <span class="text-2xl">{{
                getIconStyle(act.interactionType).icon
              }}</span>
            </div>

            <div class="flex-1">
              <div class="flex justify-between items-start">
                <p class="font-bold text-slate-800">
                  <span class="text-indigo-600 hover:underline cursor-pointer">
                    {{ act.lead?.fullName || act.leadName || "Khách hàng" }}
                  </span>
                  {{ formatActionText(act.interactionType) }}
                </p>
                <span
                  class="text-xs font-bold text-slate-400 whitespace-nowrap ml-4"
                >
                  {{ timeAgo(act.interactedAt) }}
                </span>
              </div>
              <p class="text-sm text-slate-500 mt-1" v-if="act.description">
                "{{ act.description }}"
              </p>
            </div>
          </div>
        </div>

        <el-empty
          v-else
          description="Hệ thống đang im ắng. Chưa có tương tác nào diễn ra."
          :image-size="100"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted } from "vue";
import { useCrmAutomationDashboardStore } from "../stores/crm-automation-dashboard.store";
import dayjs from "dayjs";

const store = useCrmAutomationDashboardStore();
let refreshInterval: ReturnType<typeof setInterval> | null = null;

onMounted(() => {
  store.fetchDashboardData();

  // Cứ mỗi 30 giây lại gọi API ngầm để cập nhật Feed mà không làm giật màn hình
  refreshInterval = setInterval(() => {
    store.refreshActivitiesSilently();
  }, 30000);
});

onUnmounted(() => {
  if (refreshInterval) clearInterval(refreshInterval);
});

// --- UI HELPERS ---

const getIconStyle = (type: string) => {
  if (type.includes("OPEN"))
    return { icon: "👀", bg: "bg-emerald-100 text-emerald-600" };
  if (type.includes("CLICK"))
    return { icon: "🖱️", bg: "bg-amber-100 text-amber-600" };
  if (type.includes("FAILED") || type.includes("BOUNCE"))
    return { icon: "🛑", bg: "bg-rose-100 text-rose-600" };
  if (type.includes("SPAM"))
    return { icon: "🤬", bg: "bg-purple-100 text-purple-600" };
  if (type.includes("ZALO"))
    return { icon: "💬", bg: "bg-blue-100 text-blue-600" };
  return { icon: "📤", bg: "bg-slate-100 text-slate-600" }; // Gửi Mail thành công
};

const formatActionText = (type: string) => {
  if (type.includes("OPEN")) return "vừa mở Email của bạn";
  if (type.includes("CLICK")) return "vừa nhấp vào một đường link";
  if (type.includes("FAILED")) return "bị lỗi khi gửi tin nhắn";
  if (type.includes("BOUNCE")) return "có địa chỉ Email không tồn tại";
  if (type.includes("SPAM")) return "vừa báo cáo Spam email của bạn";
  if (type.includes("ZALO")) return "đã nhận được tin nhắn Zalo";
  return "đã nhận được Email tự động";
};

// Hàm chế lại "Relative Time" (Vừa xong, 5 phút trước) thủ công để không cần cài thêm plugin dayjs
const timeAgo = (dateString?: string) => {
  if (!dateString) return "";
  const now = dayjs();
  const past = dayjs(dateString);
  const diffInSeconds = now.diff(past, "second");

  if (diffInSeconds < 60) return "Vừa xong";

  const diffInMinutes = now.diff(past, "minute");
  if (diffInMinutes < 60) return `${diffInMinutes} phút trước`;

  const diffInHours = now.diff(past, "hour");
  if (diffInHours < 24) return `${diffInHours} giờ trước`;

  const diffInDays = now.diff(past, "day");
  if (diffInDays < 7) return `${diffInDays} ngày trước`;

  return past.format("DD/MM/YYYY");
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}

/* Hiệu ứng trượt vào đẹp mắt khi có tin mới */
@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate-slide-in {
  animation: slideIn 0.3s ease-out forwards;
  opacity: 0;
}
</style>
