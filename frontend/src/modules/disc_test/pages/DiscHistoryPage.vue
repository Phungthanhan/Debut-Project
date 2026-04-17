<script setup lang="ts">
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { useDiscClientStore } from "../stores/disc.store";
import {
  Trophy,
  Clock,
  DataAnalysis,
  ArrowRight,
  View,
  Check,
} from "@element-plus/icons-vue";

const store = useDiscClientStore();
const router = useRouter();

onMounted(() => {
  store.fetchDashboardData();
});

// Helper: Map nhóm tính cách
const getDiscInfo = (type?: string | null) => {
  const map: Record<string, { label: string; color: string; bg: string }> = {
    D: {
      label: "Người Thống trị (Dominance)",
      color: "#DC2626",
      bg: "bg-red-50",
    },
    I: {
      label: "Người Ảnh hưởng (Influence)",
      color: "#D97706",
      bg: "bg-yellow-50",
    },
    S: {
      label: "Người Kiên định (Steadiness)",
      color: "#059669",
      bg: "bg-green-50",
    },
    C: {
      label: "Người Tuân thủ (Compliance)",
      color: "#2563EB",
      bg: "bg-blue-50",
    },
  };
  return map[type || ""] || { label: "", color: "#6B7280", bg: "bg-gray-50" };
};

// Helper: Format ngày tháng
const formatDate = (dateStr: string) => {
  if (!dateStr) return "";
  return new Date(dateStr).toLocaleDateString("vi-VN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
};

// [ĐÃ SỬA LỖI Ở ĐÂY] - Kiểm tra an toàn id trước khi push router
const viewResult = (id?: number | string) => {
  if (!id) {
    console.error(
      "Lỗi: Không tìm thấy ID của kết quả. Vui lòng kiểm tra lại cấu trúc dữ liệu API trả về.",
    );
    // Có thể thêm ElMessage.error('Không tìm thấy dữ liệu bài test!'); vào đây nếu bạn muốn hiện thông báo
    return;
  }
  router.push({ name: "DiscResult", params: { id } });
};

const goToLibrary = () => {
  router.push({ name: "DiscLibrary" });
};
</script>

<template>
  <div
    class="relative min-h-screen bg-[#F8FAFC] py-10 overflow-hidden font-sans"
  >
    <div
      class="absolute top-[-10%] left-[-5%] w-[500px] h-[500px] bg-indigo-200/40 rounded-full mix-blend-multiply filter blur-[100px] animate-pulse pointer-events-none"
    ></div>
    <div
      class="absolute bottom-[-10%] right-[-5%] w-[400px] h-[400px] bg-blue-200/40 rounded-full mix-blend-multiply filter blur-[100px] animate-pulse pointer-events-none animation-delay-2000"
    ></div>

    <div class="relative z-10 container mx-auto px-4 sm:px-6 lg:px-8 max-w-6xl">
      <div
        class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-10"
      >
        <div>
          <h1
            class="text-3xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-gray-900 to-gray-600 mb-1"
          >
            Dashboard Cá Nhân
          </h1>
          <p class="text-gray-500 text-base">
            Theo dõi hành trình thấu hiểu bản thân của bạn.
          </p>
        </div>
        <el-button
          type="primary"
          size="large"
          class="custom-primary-btn !rounded-xl !px-6 shadow-blue-500/30 shadow-lg hover:shadow-blue-500/50 transition-all duration-300 transform hover:-translate-y-0.5"
          @click="goToLibrary"
        >
          Làm bài test mới
        </el-button>
      </div>

      <div v-if="store.loading" class="space-y-8">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <el-skeleton animated>
            <template #template>
              <div
                class="h-40 bg-white rounded-2xl shadow-sm border border-gray-100 p-6"
              ></div>
            </template>
          </el-skeleton>
          <el-skeleton animated class="md:col-span-2">
            <template #template>
              <div
                class="h-40 bg-white rounded-2xl shadow-sm border border-gray-100 p-6"
              ></div>
            </template>
          </el-skeleton>
        </div>
        <el-skeleton
          animated
          :rows="6"
          class="bg-white rounded-2xl p-6 shadow-sm border border-gray-100"
        />
      </div>

      <div v-else class="space-y-8">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div
            class="bg-white/80 backdrop-blur-xl p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-5 hover:shadow-md transition-shadow duration-300 group"
          >
            <div
              class="w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-50 to-blue-50 flex items-center justify-center text-indigo-600 group-hover:scale-110 transition-transform duration-300 shadow-inner"
            >
              <el-icon size="32"><DataAnalysis /></el-icon>
            </div>
            <div>
              <div class="text-4xl font-extrabold text-gray-800 tracking-tight">
                {{ store.summary?.total_tests || 0 }}
              </div>
              <div
                class="text-sm font-medium text-gray-500 mt-1 uppercase tracking-wider"
              >
                Bài test đã làm
              </div>
            </div>
          </div>

          <div
            class="md:col-span-2 bg-gradient-to-br from-blue-600 via-indigo-600 to-purple-700 rounded-2xl shadow-xl shadow-indigo-200 text-white p-6 relative overflow-hidden group"
          >
            <div
              class="absolute top-0 right-0 opacity-[0.07] transform translate-x-8 -translate-y-8 group-hover:rotate-12 transition-transform duration-700"
            >
              <el-icon size="240"><Trophy /></el-icon>
            </div>
            <div
              class="absolute -top-24 -left-24 w-48 h-48 bg-white opacity-20 rounded-full filter blur-[50px]"
            ></div>

            <div
              v-if="store.summary?.latest_result"
              class="relative z-10 flex flex-col sm:flex-row justify-between items-start sm:items-center h-full gap-6"
            >
              <div class="flex-1">
                <div
                  class="inline-block px-3 py-1 bg-white/20 backdrop-blur-md rounded-full text-blue-50 text-xs font-semibold mb-4 tracking-widest uppercase border border-white/20"
                >
                  Kết quả mới nhất
                </div>

                <div class="flex items-center gap-4 mb-3">
                  <div
                    class="w-14 h-14 bg-white/10 backdrop-blur-lg rounded-xl flex items-center justify-center border border-white/20 shadow-inner"
                  >
                    <span
                      class="text-4xl font-black text-yellow-300 drop-shadow-md"
                    >
                      {{ store.summary.latest_result.dominant_type || "?" }}
                    </span>
                  </div>
                  <div class="flex flex-col">
                    <span class="text-2xl font-bold tracking-tight">
                      {{
                        getDiscInfo(store.summary.latest_result.dominant_type)
                          .label
                      }}
                    </span>
                    <p
                      class="text-blue-100/80 text-sm flex items-center gap-1.5 mt-1 font-medium"
                    >
                      <el-icon><Clock /></el-icon>
                      {{ formatDate(store.summary.latest_result.created_at) }}
                    </p>
                  </div>
                </div>
              </div>

              <el-button
                class="!bg-white !text-indigo-700 !border-none !rounded-xl font-bold shadow-lg hover:shadow-xl transform hover:-translate-y-1 transition-all duration-300 px-6 py-5"
                @click="
                  viewResult(
                    store.summary?.latest_result?.id || store.history?.[0]?.id,
                  )
                "
              >
                Xem chi tiết
                <el-icon class="ml-2 font-bold"><ArrowRight /></el-icon>
              </el-button>
            </div>

            <div
              v-else
              class="relative z-10 flex flex-col justify-center h-full"
            >
              <h3 class="text-2xl font-bold mb-2">Bạn chưa có kết quả nào!</h3>
              <p class="text-blue-100 text-base mb-6 max-w-md">
                Hãy dành ra vài phút để bắt đầu bài trắc nghiệm đầu tiên, khám
                phá những điểm mạnh ẩn sâu bên trong bạn.
              </p>
              <div>
                <el-button
                  class="!bg-white !text-indigo-700 !border-none !rounded-xl font-bold shadow-lg px-6 py-5 hover:-translate-y-1 transition-transform"
                  @click="goToLibrary"
                >
                  Khám phá bản thân ngay
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div
          class="bg-white/90 backdrop-blur-xl rounded-2xl shadow-sm border border-gray-100 overflow-hidden"
        >
          <div
            class="px-6 py-5 border-b border-gray-100/80 flex justify-between items-center bg-white/50"
          >
            <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
              <span
                class="w-1.5 h-6 bg-indigo-500 rounded-full inline-block"
              ></span>
              Lịch sử làm bài
            </h3>
          </div>

          <div class="p-2">
            <el-table
              :data="store.history"
              style="width: 100%"
              empty-text="Bạn chưa có lịch sử làm bài nào"
              class="custom-table"
              :header-cell-style="{
                background: 'transparent',
                color: '#6B7280',
                fontWeight: '600',
                borderBottom: '1px solid #F3F4F6',
              }"
            >
              <el-table-column label="Thông tin bài Test" min-width="280">
                <template #default="{ row }">
                  <div class="flex items-center gap-3 py-1">
                    <div
                      class="w-10 h-10 rounded-full bg-gray-50 border border-gray-100 flex items-center justify-center text-gray-400"
                    >
                      <el-icon><Check /></el-icon>
                    </div>
                    <div>
                      <div class="font-semibold text-gray-800 text-sm">
                        {{ row.test_title }}
                      </div>
                      <div
                        class="text-xs text-gray-400 mt-1 flex items-center gap-1"
                      >
                        <el-icon><Clock /></el-icon>
                        {{ formatDate(row.created_at) }}
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Kết quả sơ bộ" width="200" align="center">
                <template #default="{ row }">
                  <div
                    v-if="row.dominant_type"
                    class="inline-flex items-center px-3 py-1 rounded-full text-xs font-bold border"
                    :style="{
                      backgroundColor:
                        getDiscInfo(row.dominant_type).color + '15',
                      color: getDiscInfo(row.dominant_type).color,
                      borderColor: getDiscInfo(row.dominant_type).color + '30',
                    }"
                  >
                    Nhóm {{ row.dominant_type }} -
                    {{ getDiscInfo(row.dominant_type).label.split(" ")[1] }}
                  </div>
                  <span
                    v-else
                    class="text-gray-400 text-xs italic bg-gray-50 px-3 py-1 rounded-full border border-gray-100"
                    >Đang xử lý...</span
                  >
                </template>
              </el-table-column>

              <el-table-column label="Loại báo cáo" width="180" align="center">
                <template #default="{ row }">
                  <div
                    v-if="row.result_level === 'FULL'"
                    class="inline-flex items-center gap-1 text-emerald-600 bg-emerald-50 px-3 py-1 rounded-lg text-xs font-semibold border border-emerald-100"
                  >
                    <div class="w-1.5 h-1.5 rounded-full bg-emerald-500"></div>
                    Full Report
                  </div>
                  <div
                    v-else
                    class="inline-flex items-center gap-1 text-gray-600 bg-gray-50 px-3 py-1 rounded-lg text-xs font-semibold border border-gray-200"
                  >
                    <div class="w-1.5 h-1.5 rounded-full bg-gray-400"></div>
                    Basic Report
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="120" align="right">
                <template #default="{ row }">
                  <el-button
                    link
                    type="primary"
                    @click="viewResult(row.id)"
                    class="hover:bg-indigo-50 !px-3 !py-1.5 !rounded-lg transition-colors font-semibold"
                  >
                    <el-icon class="mr-1.5"><View /></el-icon> Xem
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Ghi đè CSS Table của Element Plus cho xịn hơn */
:deep(.custom-table) {
  --el-table-border-color: transparent;
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
}

:deep(.custom-table .el-table__inner-wrapper::before) {
  display: none; /* Bỏ border bottom mặc định của table */
}

:deep(.custom-table .el-table__row) {
  transition: all 0.2s ease;
}

:deep(.custom-table .el-table__row:hover > td.el-table__cell) {
  background-color: #f8fafc !important; /* Màu hover dòng sáng đẹp */
}

:deep(.custom-table td.el-table__cell) {
  border-bottom: 1px solid #f3f4f6;
  padding: 12px 0;
}

:deep(.custom-table .el-table__row:last-child td.el-table__cell) {
  border-bottom: none;
}
</style>
