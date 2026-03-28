<template>
  <div class="p-6 lg:p-8 bg-slate-50 min-h-screen">
    <div
      class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4"
    >
      <div>
        <h2 class="text-3xl font-extrabold text-slate-900 tracking-tight">
          Khách hàng tiềm năng
        </h2>
        <p class="mt-2 text-sm text-slate-500">
          Quản lý, theo dõi và phân bổ Leads cho đội ngũ Sales.
        </p>
      </div>
    </div>

    <div
      class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden"
    >
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-slate-200">
          <thead class="bg-slate-50/80">
            <tr>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                ID
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Thông tin Học viên
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Ngày tạo
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Trạng thái
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Điểm
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Phân loại
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Sale phụ trách
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-right text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Thao tác
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100 bg-white">
            <tr v-if="crmStore.isLoadingLeads">
              <td colspan="8" class="px-6 py-12 text-center">
                <div class="flex flex-col items-center justify-center">
                  <svg
                    class="animate-spin h-8 w-8 text-indigo-600 mb-4"
                    xmlns="http://www.w3.org/2000/svg"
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
                  <span class="text-sm font-medium text-slate-500"
                    >Đang tải dữ liệu...</span
                  >
                </div>
              </td>
            </tr>

            <tr v-else-if="crmStore.leadsList.length === 0">
              <td colspan="8" class="px-6 py-16 text-center">
                <div class="flex flex-col items-center justify-center">
                  <div
                    class="h-16 w-16 bg-slate-100 rounded-full flex items-center justify-center mb-4"
                  >
                    <svg
                      class="w-8 h-8 text-slate-400"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                      xmlns="http://www.w3.org/2000/svg"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        stroke-width="1.5"
                        d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"
                      ></path>
                    </svg>
                  </div>
                  <h3 class="text-sm font-semibold text-slate-900">
                    Không có dữ liệu
                  </h3>
                  <p class="mt-1 text-sm text-slate-500">
                    Hiện tại chưa có khách hàng tiềm năng nào trong hệ thống.
                  </p>
                </div>
              </td>
            </tr>

            <tr
              v-for="lead in crmStore.leadsList"
              :key="lead.id"
              class="hover:bg-slate-50/80 transition-colors duration-150 group"
            >
              <td
                class="px-6 py-4 whitespace-nowrap text-sm text-slate-500 font-medium"
              >
                #{{ lead.id }}
              </td>

              <td class="px-6 py-4 whitespace-nowrap">
                <div class="flex items-center gap-3">
                  <div
                    class="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center border border-indigo-200 shadow-sm"
                  >
                    <span class="text-indigo-700 font-bold text-sm">
                      {{
                        lead.studentName && lead.studentName !== "Chưa cập nhật"
                          ? lead.studentName.charAt(0).toUpperCase()
                          : "U"
                      }}
                    </span>
                  </div>
                  <div class="flex flex-col">
                    <span class="font-semibold text-slate-900">{{
                      lead.studentName
                    }}</span>
                    <span class="text-xs text-slate-500">{{
                      lead.studentEmail
                    }}</span>
                  </div>
                </div>
              </td>

              <td
                class="px-6 py-4 whitespace-nowrap text-sm text-slate-600 font-medium"
              >
                {{ formatDate(lead.createdAt) }}
              </td>

              <td class="px-6 py-4 whitespace-nowrap">
                <span
                  :class="getStageInfo(lead.currentStage).badgeClass"
                  class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold ring-1 ring-inset transition-colors"
                >
                  <span
                    :class="getStageInfo(lead.currentStage).dotClass"
                    class="w-1.5 h-1.5 rounded-full mr-1.5"
                  ></span>
                  {{ getStageInfo(lead.currentStage).label }}
                </span>
              </td>

              <td
                class="px-6 py-4 whitespace-nowrap text-sm font-bold text-slate-700"
              >
                {{ lead.totalScore }}
              </td>

              <td class="px-6 py-4 whitespace-nowrap">
                <span
                  :class="getLeadBadgeClass(lead.leadType)"
                  class="inline-flex items-center px-2.5 py-1 rounded-md text-xs font-bold ring-1 ring-inset"
                >
                  <span
                    v-html="getLeadIcon(lead.leadType)"
                    class="mr-1.5"
                  ></span>
                  {{ lead.leadType }}
                </span>
              </td>

              <td class="px-6 py-4 whitespace-nowrap">
                <div v-if="lead.assignedTo" class="flex flex-col">
                  <span class="text-sm font-semibold text-indigo-600">
                    {{
                      getSaleInfo(lead.assignedTo)?.fullName ||
                      (lead.assignedTo === 1
                        ? "Hệ thống (ID: 1)"
                        : `Mã nhân sự: ${lead.assignedTo}`)
                    }}
                  </span>
                  <span
                    class="text-xs text-slate-500 mt-0.5"
                    v-if="getSaleInfo(lead.assignedTo)?.email"
                  >
                    {{ getSaleInfo(lead.assignedTo)?.email }}
                  </span>
                </div>
                <span
                  v-else
                  class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md text-xs font-medium bg-red-50 text-red-600 ring-1 ring-inset ring-red-500/10"
                >
                  <svg
                    class="w-3.5 h-3.5"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
                    ></path>
                  </svg>
                  Chưa phân công
                </span>
              </td>

              <td
                class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium"
              >
                <button
                  @click="openAssignModal(lead)"
                  class="inline-flex items-center justify-center rounded-lg bg-white px-3 py-2 text-sm font-semibold text-slate-700 shadow-sm ring-1 ring-inset ring-slate-300 hover:bg-slate-50 transition-all active:scale-95 group-hover:ring-indigo-300 group-hover:text-indigo-600"
                >
                  <svg
                    class="w-4 h-4 mr-1.5 text-slate-400 group-hover:text-indigo-500"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"
                    ></path>
                  </svg>
                  Chỉ định Sale
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <Transition
      enter-active-class="transition duration-200 ease-out"
      enter-from-class="opacity-0"
      enter-to-class="opacity-100"
      leave-active-class="transition duration-150 ease-in"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div
        v-if="isModalOpen"
        class="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 backdrop-blur-sm p-4"
      >
        <Transition
          enter-active-class="transition duration-200 ease-out delay-75"
          enter-from-class="opacity-0 translate-y-4 sm:translate-y-0 sm:scale-95"
          enter-to-class="opacity-100 translate-y-0 sm:scale-100"
          leave-active-class="transition duration-150 ease-in"
          leave-from-class="opacity-100 translate-y-0 sm:scale-100"
          leave-to-class="opacity-0 translate-y-4 sm:translate-y-0 sm:scale-95"
        >
          <div
            v-if="isModalOpen"
            class="bg-white rounded-2xl w-full max-w-md shadow-2xl overflow-hidden border border-slate-100 transition-all"
          >
            <div
              class="px-6 py-5 border-b border-slate-100 bg-slate-50/50 flex justify-between items-center"
            >
              <div>
                <h3 class="text-lg font-bold text-slate-900">
                  {{ isConfirming ? "Xác nhận phân công" : "Phân công Sale" }}
                </h3>
                <p class="text-xs text-slate-500 mt-0.5">
                  Khách hàng: {{ selectedLead?.studentName }}
                </p>
              </div>
              <button
                @click="closeModal"
                class="text-slate-400 hover:text-slate-600 bg-white hover:bg-slate-100 rounded-full p-1.5 transition-colors"
              >
                <svg
                  class="w-5 h-5"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M6 18L18 6M6 6l12 12"
                  ></path>
                </svg>
              </button>
            </div>

            <div v-if="!isConfirming" class="p-6">
              <label class="block text-sm font-semibold text-slate-700 mb-2"
                >Chọn nhân sự phụ trách</label
              >
              <div class="relative">
                <select
                  v-model="selectedSaleId"
                  class="block w-full rounded-xl border-0 py-3 pl-4 pr-10 text-slate-900 shadow-sm ring-1 ring-inset ring-slate-300 focus:ring-2 focus:ring-inset focus:ring-indigo-600 sm:text-sm sm:leading-6 appearance-none bg-white transition-all"
                >
                  <option value="" disabled>
                    -- Nhấp để chọn nhân viên --
                  </option>
                  <option
                    v-for="sale in crmStore.salesStaffList"
                    :key="sale.id"
                    :value="sale.id"
                  >
                    {{ sale.fullName }} ({{ sale.email }})
                  </option>
                </select>
                <div
                  class="pointer-events-none absolute inset-y-0 right-0 flex items-center pr-3"
                >
                  <svg
                    class="h-5 w-5 text-slate-400"
                    viewBox="0 0 20 20"
                    fill="currentColor"
                  >
                    <path
                      fill-rule="evenodd"
                      d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z"
                      clip-rule="evenodd"
                    />
                  </svg>
                </div>
              </div>
            </div>

            <div v-else class="p-6 text-center">
              <div
                class="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-amber-100 mb-4"
              >
                <svg
                  class="h-8 w-8 text-amber-600"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke-width="1.5"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"
                  />
                </svg>
              </div>
              <h3 class="text-base font-semibold leading-6 text-gray-900 mb-2">
                Chắc chắn muốn lưu?
              </h3>
              <p class="text-sm text-gray-500">
                Bạn đang chuẩn bị giao khách hàng này cho Sale
                <strong class="text-indigo-600">{{ selectedSaleName }}</strong
                >. Hệ thống sẽ lưu thông tin này.
              </p>
            </div>

            <div
              class="px-6 py-4 bg-slate-50 border-t border-slate-100 flex justify-end gap-3"
            >
              <button
                v-if="!isConfirming"
                @click="closeModal"
                class="px-4 py-2 rounded-xl text-sm font-semibold text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 transition-all"
              >
                Hủy bỏ
              </button>
              <button
                v-if="!isConfirming"
                @click="handlePreSubmit"
                :disabled="!selectedSaleId"
                class="inline-flex items-center justify-center rounded-xl bg-indigo-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                Tiếp tục
              </button>

              <button
                v-if="isConfirming"
                @click="isConfirming = false"
                :disabled="crmStore.isSubmitting"
                class="px-4 py-2 rounded-xl text-sm font-semibold text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 transition-all disabled:opacity-50"
              >
                Quay lại
              </button>
              <button
                v-if="isConfirming"
                @click="submitAssign"
                :disabled="crmStore.isSubmitting"
                class="inline-flex items-center justify-center rounded-xl bg-indigo-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <svg
                  v-if="crmStore.isSubmitting"
                  class="animate-spin -ml-1 mr-2 h-4 w-4 text-white"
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
                {{ crmStore.isSubmitting ? "Đang lưu..." : "Xác nhận" }}
              </button>
            </div>
          </div>
        </Transition>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useCrmLeadStore } from "../stores/crm-lead.store";

const crmStore = useCrmLeadStore();

const isModalOpen = ref(false);
const isConfirming = ref(false);
const selectedLead = ref<any>(null);
const selectedSaleId = ref<number | "">("");

// Lấy tên Sale để hiện ra ở màn hình xác nhận
const selectedSaleName = computed(() => {
  if (!selectedSaleId.value || !crmStore.salesStaffList) return "";
  const sale = crmStore.salesStaffList.find(
    (s: any) => s.id === selectedSaleId.value,
  );
  return sale ? sale.fullName : "";
});

// Hàm trợ giúp dò tìm thông tin Tên và Email của Sale dựa trên Sale ID
const getSaleInfo = (saleId: number) => {
  if (!saleId || !crmStore.salesStaffList) return null;
  return crmStore.salesStaffList.find((s: any) => s.id === saleId) || null;
};

// Format Ngày giờ: dd/MM/yyyy HH:mm
const formatDate = (dateString: string) => {
  if (!dateString) return "N/A";
  const date = new Date(dateString);
  return new Intl.DateTimeFormat("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
};

// Hàm map Trạng thái sang Tiếng Việt và set màu sắc UI tương ứng
const getStageInfo = (stage: string) => {
  const stageMap: Record<
    string,
    { label: string; badgeClass: string; dotClass: string }
  > = {
    NEW: {
      label: "Mới tạo",
      badgeClass: "bg-blue-50 text-blue-700 ring-blue-600/20",
      dotClass: "bg-blue-600",
    },
    CONTACTING: {
      label: "Đang tư vấn",
      badgeClass: "bg-amber-50 text-amber-700 ring-amber-600/20",
      dotClass: "bg-amber-500",
    },
    CONSIDERING: {
      label: "Đang cân nhắc",
      badgeClass: "bg-purple-50 text-purple-700 ring-purple-600/20",
      dotClass: "bg-purple-500",
    },
    WON: {
      label: "Chốt thành công",
      badgeClass: "bg-emerald-50 text-emerald-700 ring-emerald-600/20",
      dotClass: "bg-emerald-500",
    },
    LOST: {
      label: "Thất bại",
      badgeClass: "bg-slate-100 text-slate-700 ring-slate-500/20",
      dotClass: "bg-slate-500",
    },
  };
  return (
    stageMap[stage] || {
      label: stage || "Không rõ",
      badgeClass: "bg-gray-50 text-gray-700 ring-gray-600/20",
      dotClass: "bg-gray-600",
    }
  );
};

// 🌟 1. SỬA MÀU SẮC (Tập trung màu Xanh Băng cho COLD)
const getLeadBadgeClass = (type: string) => {
  if (type === 'HOT') return 'bg-red-50 text-red-700 ring-red-600/10';
  if (type === 'WARM') return 'bg-orange-50 text-orange-700 ring-orange-600/20';
  return 'bg-sky-50 text-sky-700 ring-sky-500/20'; 
};

// 🌟 2. SỬA ICON (Dùng luôn Emoji cho giống hệt ảnh cài đặt)
const getLeadIcon = (type: string) => {
  if (type === 'HOT') return '<span class="mr-1.5 text-sm">🔥</span>';
  if (type === 'WARM') return '<span class="mr-1.5 text-sm">☀️</span>';
  return '<span class="mr-1.5 text-sm">❄️</span>'; 
};

const openAssignModal = async (lead: any) => {
  selectedLead.value = lead;
  selectedSaleId.value = lead.assignedTo || "";
  isModalOpen.value = true;
  isConfirming.value = false;

  if (!crmStore.salesStaffList || crmStore.salesStaffList.length === 0) {
    await crmStore.fetchSalesStaff();
  }
};

const closeModal = () => {
  isModalOpen.value = false;
  setTimeout(() => {
    selectedLead.value = null;
    selectedSaleId.value = "";
    isConfirming.value = false;
  }, 200);
};

const handlePreSubmit = () => {
  if (!selectedSaleId.value) return;
  isConfirming.value = true;
};

const submitAssign = async () => {
  if (!selectedLead.value || !selectedSaleId.value) return;

  try {
    await crmStore.assignLeadManually(
      selectedLead.value.id,
      Number(selectedSaleId.value),
    );
    closeModal();
    await crmStore.fetchAllLeads();
  } catch (error) {
    console.error(error);
  }
};

// Tải danh sách Nhân viên Sale về máy ngay khi trang vừa load
onMounted(async () => {
  await crmStore.fetchSalesStaff();
  await crmStore.fetchAllLeads();
});
</script>

<style lang="postcss" scoped>
/* CSS Tùy chỉnh cho select tag để bo góc đẹp hơn */
.custom-select {
  @apply block w-full rounded-xl border-0 py-3 pl-4 pr-10 text-slate-900 shadow-sm ring-1 ring-inset ring-slate-300 focus:ring-2 focus:ring-inset focus:ring-indigo-600 sm:text-sm sm:leading-6 appearance-none bg-white transition-all;
}
</style>
