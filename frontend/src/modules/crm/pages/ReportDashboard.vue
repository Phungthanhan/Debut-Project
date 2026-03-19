<template>
  <div class="p-6 lg:p-10 bg-slate-50 min-h-screen">
    <div
      class="flex flex-col md:flex-row justify-between items-start md:items-center mb-10 gap-4"
    >
      <div>
        <div class="flex items-center gap-3 mb-1">
          <div
            class="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-200"
          >
            <span class="text-xl text-white">📊</span>
          </div>
          <h2 class="text-3xl font-extrabold text-slate-900 tracking-tighter">
            Báo cáo Chiến dịch CRM
          </h2>
        </div>
        <p class="mt-1 text-sm text-slate-500 ml-14">
          Đo lường năng lực chốt đơn, doanh thu và nguồn gốc khách hàng
          Real-time.
        </p>
      </div>

      <button
        @click="reportStore.fetchAllReports"
        class="inline-flex items-center justify-center gap-2 rounded-xl bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white shadow-lg shadow-indigo-200 hover:bg-indigo-500 transition-all active:scale-95"
      >
        <svg
          v-if="reportStore.isLoading"
          class="animate-spin -ml-1 h-4 w-4 text-white"
          fill="none"
          viewBox="0 0 24 24"
        >
          <circle
            class="opacity-25"
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            stroke-width="4"
          ></circle>
          <path
            class="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
          ></path>
        </svg>
        <svg
          v-else
          class="w-4 h-4"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2"
            d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"
          />
        </svg>
        {{ reportStore.isLoading ? "Đang tổng hợp..." : "Tải lại dữ liệu" }}
      </button>
    </div>

    <div
      v-if="reportStore.isLoading && !isFirstLoad"
      class="flex flex-col items-center justify-center py-24"
    >
      <div
        class="w-16 h-16 border-4 border-indigo-100 border-t-indigo-600 rounded-full animate-spin mb-5"
      ></div>
      <p class="text-slate-500 font-semibold text-lg">
        Hệ thống đang tổng hợp dữ liệu, vui lòng chờ trong giây lát...
      </p>
    </div>

    <div v-else>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div
          class="bg-white p-7 rounded-2xl border border-slate-100 shadow-sm flex items-center gap-5"
        >
          <div
            class="w-14 h-14 rounded-2xl bg-indigo-50 flex items-center justify-center text-indigo-600"
          >
            <svg
              class="w-8 h-8"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="1.5"
                d="M17 9V7a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2m2 4h10a2 2 0 002-2v-6a2 2 0 00-2-2H9a2 2 0 00-2 2v6a2 2 0 002 2zm7-5a2 2 0 11-4 0 2 2 0 014 0z"
              />
            </svg>
          </div>
          <div>
            <p class="text-sm font-semibold text-slate-500">
              Tổng doanh thu Real-time
            </p>
            <p class="text-3xl font-black text-slate-900 tracking-tight mt-1">
              {{ formatCurrency(totalRevenue) }}
            </p>
          </div>
        </div>
        <div
          class="bg-white p-7 rounded-2xl border border-slate-100 shadow-sm flex items-center gap-5"
        >
          <div
            class="w-14 h-14 rounded-2xl bg-emerald-50 flex items-center justify-center text-emerald-600"
          >
            <svg
              class="w-8 h-8"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="1.5"
                d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"
              />
            </svg>
          </div>
          <div>
            <p class="text-sm font-semibold text-slate-500">
              Tổng hợp đồng thành công
            </p>
            <p class="text-3xl font-black text-slate-900 tracking-tight mt-1">
              {{ totalWonLeads }}
              <span class="text-lg font-bold text-slate-500">bạn</span>
            </p>
          </div>
        </div>
        <div
          class="bg-white p-7 rounded-2xl border border-slate-100 shadow-sm flex items-center gap-5"
        >
          <div
            class="w-14 h-14 rounded-2xl bg-amber-50 flex items-center justify-center text-amber-600"
          >
            <svg
              class="w-8 h-8"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="1.5"
                d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"
              />
            </svg>
          </div>
          <div>
            <p class="text-sm font-semibold text-slate-500">
              Tỷ lệ chốt đơn trung bình
            </p>
            <p class="text-3xl font-black text-slate-900 tracking-tight mt-1">
              {{ averageWinRate }}%
            </p>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div
          class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col h-full hover:shadow-lg hover:shadow-indigo-50 transition-all duration-300"
        >
          <div
            class="flex items-center justify-between mb-8 pb-4 border-b border-slate-100"
          >
            <div class="flex items-center gap-3">
              <div
                class="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center text-indigo-600"
              >
                <svg
                  class="w-6 h-6"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M21 13.255A23.931 23.931 0 0112 15c-3.183 0-6.22-.62-9-1.745M16 6V4a2 2 0 00-2-2h-4a2 2 0 00-2 2v2m4 6h.01M5 20h14a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"
                  />
                </svg>
              </div>
              <h3 class="text-lg font-extrabold text-slate-900 tracking-tight">
                Top Sale Xuất Sắc
              </h3>
            </div>
            <span class="text-xs font-semibold text-slate-400"
              >Sắp xếp: Doanh thu</span
            >
          </div>

          <div class="flex-1 space-y-6">
            <div
              v-for="(sale, index) in reportStore.saleStats"
              :key="sale.sale_id"
              class="flex items-center gap-4 p-4 rounded-xl hover:bg-slate-50 transition-all"
            >
              <div class="text-center w-8">
                <p
                  :class="
                    index < 3
                      ? 'text-indigo-600 font-black text-xl'
                      : 'text-slate-400 font-bold text-lg'
                  "
                >
                  #{{ index + 1 }}
                </p>
              </div>
              <div
                class="w-10 h-10 rounded-full bg-indigo-50 flex items-center justify-center border border-indigo-100 shadow-sm flex-shrink-0"
              >
                <span class="text-indigo-700 font-bold text-sm">{{
                  sale.sale_name.charAt(0).toUpperCase()
                }}</span>
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-baseline mb-1">
                  <span
                    class="text-sm font-semibold text-slate-900 truncate max-w-[150px]"
                    :title="sale.sale_name"
                    >{{ sale.sale_name }}</span
                  >
                  <span class="text-xs font-black text-indigo-600"
                    >{{ sale.win_rate }}%</span
                  >
                </div>
                <div
                  class="w-full bg-slate-100 rounded-full h-1.5 overflow-hidden mb-1.5"
                >
                  <div
                    class="bg-indigo-500 h-1.5 rounded-full transition-all duration-1000"
                    :style="{ width: `${sale.win_rate}%` }"
                  ></div>
                </div>
                <div
                  class="flex justify-between items-center text-[11px] text-slate-500"
                >
                  <p>
                    Chốt: {{ sale.won_leads }}/{{ sale.total_assigned }} bạn
                  </p>
                  <p class="font-bold text-slate-700">
                    {{ formatCurrency(sale.total_revenue) }}
                  </p>
                </div>
              </div>
            </div>
            <div
              v-if="reportStore.saleStats.length === 0"
              class="text-center text-sm text-slate-400 py-10"
            >
              Chưa có dữ liệu đội Sale
            </div>
          </div>
        </div>

        <div
          class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col h-full hover:shadow-lg hover:shadow-emerald-50 transition-all duration-300"
        >
          <div
            class="flex items-center justify-between mb-8 pb-4 border-b border-slate-100"
          >
            <div class="flex items-center gap-3">
              <div
                class="w-10 h-10 rounded-lg bg-emerald-100 flex items-center justify-center text-emerald-600"
              >
                <svg
                  class="w-6 h-6"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 14l9-5-9-5-9 5 9 5zm0 0l6.16-3.422a12.083 12.083 0 01.665 6.479A11.952 11.952 0 0012 20.055a11.952 11.952 0 00-6.824-2.998 12.078 12.078 0 01.665-6.479L12 14zm-4 6v-7.5l4-2.222"
                  />
                </svg>
              </div>
              <h3 class="text-lg font-extrabold text-slate-900 tracking-tight">
                Giảng Viên Đóng Góp Lớn
              </h3>
            </div>
          </div>

          <div class="flex-1 space-y-6">
            <div
              v-for="(inst, index) in reportStore.instructorStats"
              :key="inst.instructor_id"
              class="flex items-center gap-4 p-4 rounded-xl hover:bg-slate-50 transition-all"
            >
              <div class="text-center w-8">
                <p
                  :class="
                    index < 3
                      ? 'text-emerald-600 font-black text-xl'
                      : 'text-slate-400 font-bold text-lg'
                  "
                >
                  #{{ index + 1 }}
                </p>
              </div>
              <div
                class="w-10 h-10 rounded-full bg-emerald-50 flex items-center justify-center border border-emerald-100 shadow-sm flex-shrink-0"
              >
                <span class="text-emerald-700 font-bold text-sm">{{
                  inst.instructor_name.charAt(0).toUpperCase()
                }}</span>
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-baseline mb-1">
                  <span
                    class="text-sm font-semibold text-slate-900 truncate max-w-[150px]"
                    :title="inst.instructor_name"
                    >{{ inst.instructor_name }}</span
                  >
                  <span class="text-xs font-black text-emerald-600"
                    >{{ inst.conversion_rate }}%</span
                  >
                </div>
                <div
                  class="w-full bg-slate-100 rounded-full h-1.5 overflow-hidden mb-1.5"
                >
                  <div
                    class="bg-emerald-500 h-1.5 rounded-full transition-all duration-1000"
                    :style="{ width: `${inst.conversion_rate}%` }"
                  ></div>
                </div>
                <div
                  class="flex justify-between items-center text-[11px] text-slate-500"
                >
                  <p>
                    Giới thiệu thành công:
                    <strong class="text-emerald-700"
                      >{{ inst.won_leads }} bạn</strong
                    >
                  </p>
                  <p class="font-bold text-slate-700">
                    {{ formatCurrency(inst.total_revenue) }}
                  </p>
                </div>
              </div>
            </div>
            <div
              v-if="reportStore.instructorStats.length === 0"
              class="text-center text-sm text-slate-400 py-10"
            >
              Chưa có dữ liệu Giảng viên
            </div>
          </div>
        </div>

        <div
          class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col h-full hover:shadow-lg hover:shadow-amber-50 transition-all duration-300"
        >
          <div
            class="flex items-center gap-3 mb-8 pb-4 border-b border-slate-100"
          >
            <div
              class="w-10 h-10 rounded-lg bg-amber-100 flex items-center justify-center text-amber-600"
            >
              <svg
                class="w-6 h-6"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"
                />
              </svg>
            </div>
            <h3 class="text-lg font-extrabold text-slate-900 tracking-tight">
              Phân Tích Doanh Thu THEO TAG
            </h3>
          </div>

          <div class="flex-1 space-y-4">
            <div
              v-for="(tag, index) in reportStore.tagStats"
              :key="tag.tag_id"
              class="p-5 rounded-xl border border-slate-100 bg-slate-50 hover:bg-white hover:shadow-md transition-all duration-200 flex items-center justify-between"
            >
              <div>
                <div class="flex items-center gap-2.5 mb-2">
                  <span class="text-sm font-black text-slate-400 w-5"
                    >#{{ index + 1 }}</span
                  >
                  <span
                    class="inline-flex items-center px-3 py-1 rounded-md text-xs font-bold bg-amber-100 text-amber-700 ring-1 ring-inset ring-amber-500/20"
                  >
                    {{ tag.tag_code }}
                  </span>
                </div>
                <p class="text-[12px] text-slate-500 ml-7">
                  Có {{ tag.total_leads }} khách, chốt:
                  <strong class="text-slate-700"
                    >{{ tag.won_leads }} đơn</strong
                  >
                </p>
              </div>
              <div class="text-right">
                <p class="text-xs font-semibold text-slate-400 mb-1">
                  Doanh thu thật:
                </p>
                <p class="text-lg font-bold text-slate-900 tracking-tight">
                  {{ formatCurrency(tag.total_revenue) }}
                </p>
              </div>
            </div>
            <div
              v-if="reportStore.tagStats.length === 0"
              class="text-center text-sm text-slate-400 py-10"
            >
              Chưa có dữ liệu Nhãn nhu cầu
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useCrmReportStore } from "../stores/crm-report.store";

const reportStore = useCrmReportStore();
const isFirstLoad = ref(true);

// =========================================================================
// 🌟 THÊM MỚI: CÁC COMPUTED CHỐT DATA CHO THẺ SUMMARY (TRỰC QUAN NHẤT)
// =========================================================================

// 1. Tổng doanh thu Real-time
const totalRevenue = computed(() => {
  // Cộng tổng total_revenue từ danh sách Sale (Vì danh sách Sale cover hết các Lead được assigned)
  if (!reportStore.saleStats) return 0;
  return reportStore.saleStats.reduce(
    (sum, item) => sum + (item.total_revenue || 0),
    0,
  );
});

// 2. Tổng Số Đơn Chốt Thành Công
const totalWonLeads = computed(() => {
  if (!reportStore.saleStats) return 0;
  return reportStore.saleStats.reduce(
    (sum, item) => sum + (item.won_leads || 0),
    0,
  );
});

// 3. Tỷ lệ Winrate trung bình toàn đội
const averageWinRate = computed(() => {
  if (!reportStore.saleStats || reportStore.saleStats.length === 0) return 0;

  const totalAssigned = reportStore.saleStats.reduce(
    (sum, item) => sum + (item.total_assigned || 0),
    0,
  );
  if (totalAssigned === 0) return 0;

  // Tính: (Tổng chốt / Tổng giao) * 100
  const rate = (totalWonLeads.value / totalAssigned) * 100;
  return Math.round(rate * 100) / 100; // Làm đẹp 2 chữ số thập phân
});

// Hàm format tiền Việt Nam Đồng: 1.000.000 đ
const formatCurrency = (value: number) => {
  if (!value) return "0 đ";
  // Dùng bộ format chuẩn quốc tế cho VND
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" })
    .format(value)
    .replace("₫", "đ"); // Thay đổi ký hiệu đ cho gần gũi
};

// =========================================================================

onMounted(async () => {
  await reportStore.fetchAllReports();
  isFirstLoad.value = false; // Đánh dấu đã load xong lần đầu
});
</script>

<style scoped>
/* Không cần CSS tùy chỉnh nhiều, Tailwind đã xử lý hết cho Giao diện Xịn xò này! */
</style>
