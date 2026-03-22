<template>
  <div
    class="relative min-h-screen p-6 lg:p-10 overflow-hidden bg-slate-50 z-0"
  >
    <div
      class="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] rounded-full bg-indigo-500/10 blur-[120px] -z-10 pointer-events-none"
    ></div>
    <div
      class="absolute bottom-[-10%] right-[-5%] w-[30%] h-[40%] rounded-full bg-purple-500/10 blur-[120px] -z-10 pointer-events-none"
    ></div>

    <div class="max-w-7xl mx-auto space-y-8 relative z-10">
      <div
        class="flex flex-col md:flex-row md:items-center justify-between gap-6 p-8 rounded-3xl shadow-sm border border-white/40 bg-white/80 backdrop-blur-xl"
      >
        <div class="flex items-start gap-5">
          <div
            class="flex-shrink-0 w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-500/20 to-purple-500/5 border border-indigo-500/10 flex items-center justify-center shadow-inner"
          >
            <span class="text-3xl drop-shadow-md">👥</span>
          </div>
          <div>
            <h1 class="text-3xl font-extrabold text-slate-900 tracking-tight">
              Quản lý Đội ngũ Sale
            </h1>
            <p
              class="text-slate-500 mt-2 text-[15px] max-w-2xl leading-relaxed"
            >
              Dùng để quản lý, theo dõi hiệu suất và bật/tắt chế độ tự động gán
              lead cho đội ngũ nhân viên của bạn. Click vào nhân viên để xem báo
              cáo chi tiết.
            </p>
          </div>
        </div>
        <div class="flex items-center gap-3 shrink-0">
          <el-button
            @click="store.fetchSalesStaff()"
            :loading="store.isLoading"
            class="!rounded-xl !h-12 !px-5 !border-slate-200 !text-slate-700 hover:!bg-slate-100 transition-all"
          >
            <span class="text-lg mr-2">🔄</span> Làm mới danh sách
          </el-button>
        </div>
      </div>

      <div
        class="bg-white rounded-[24px] p-2 shadow-sm border border-slate-200 hover:shadow-md transition-all duration-300"
      >
        <div class="overflow-x-auto rounded-[20px]">
          <table class="min-w-full divide-y divide-slate-100">
            <thead class="bg-slate-50/80 sticky top-0 z-10">
              <tr>
                <th
                  scope="col"
                  class="px-6 py-5 text-left text-xs font-bold text-slate-500 uppercase tracking-wider"
                >
                  Thông tin Nhân viên
                </th>
                <th
                  scope="col"
                  class="px-6 py-5 text-center text-xs font-bold text-slate-500 uppercase tracking-wider"
                >
                  Trạng thái Nhận lead
                </th>
              </tr>
            </thead>
            <tbody
              class="bg-white divide-y divide-slate-50"
              v-loading="store.isLoading"
            >
              <tr v-if="store.salesList.length === 0 && !store.isLoading">
                <td
                  colspan="2"
                  class="px-6 py-12 text-center text-slate-500 font-medium bg-slate-50/50 rounded-b-[20px]"
                >
                  Chưa có nhân viên nào được cấp quyền Sale.
                </td>
              </tr>
              <tr
                v-for="sale in store.salesList"
                :key="sale.id"
                @click="openPerformance(sale)"
                class="hover:bg-slate-50/50 cursor-pointer transition-colors duration-200 group"
              >
                <td class="px-6 py-4 whitespace-nowrap">
                  <div class="flex items-center gap-4">
                    <div
                      class="w-12 h-12 rounded-xl bg-gradient-to-br from-indigo-100 to-purple-100 border border-indigo-200 flex items-center justify-center text-indigo-700 font-bold text-lg shadow-inner group-hover:scale-105 transition-transform duration-300"
                    >
                      {{ sale.fullName.charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <div
                        class="font-bold text-slate-900 text-base tracking-tight"
                      >
                        {{ sale.fullName }}
                      </div>
                      <div class="text-sm text-slate-500 font-medium">
                        {{ sale.email }}
                      </div>
                    </div>
                  </div>
                </td>

                <td class="px-6 py-4 whitespace-nowrap text-center">
                  <div class="flex items-center justify-center gap-4">
                    <span
                      class="px-3 py-1 text-xs font-bold rounded-full border transition-all"
                      :class="
                        sale.isAutoReceive
                          ? 'bg-emerald-50 text-emerald-600 border-emerald-200'
                          : 'bg-rose-50 text-rose-600 border-rose-200'
                      "
                    >
                      {{
                        sale.isAutoReceive
                          ? "Sẵn sàng nhận khách"
                          : "Đang tạm ngưng"
                      }}
                    </span>
                    <el-switch
                      v-model="sale.isAutoReceive"
                      @change="
                        (val: boolean) => store.toggleSaleAutoReceive(sale, val)
                      "
                      @click.stop
                      style="
                        --el-switch-on-color: #10b981;
                        --el-switch-off-color: #f43f5e;
                      "
                      size="large"
                    />
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <el-drawer
        v-model="isDrawerOpen"
        direction="rtl"
        size="800px"
        :with-header="false"
        class="premium-report-drawer"
      >
        <div class="flex flex-col h-full bg-slate-50">
          <div
            class="p-6 bg-white border-b border-slate-100 flex justify-between items-center shadow-sm relative z-10"
          >
            <div class="flex items-center gap-4">
              <div
                class="w-12 h-12 rounded-xl bg-gradient-to-br from-indigo-100 to-purple-100 flex items-center justify-center text-indigo-700 font-bold text-lg"
              >
                {{ selectedSale?.fullName.charAt(0).toUpperCase() }}
              </div>
              <div>
                <h2
                  class="text-xl font-extrabold text-slate-800 tracking-tight"
                >
                  Báo cáo Năng suất Cá nhân
                </h2>
                <p class="text-sm font-semibold text-slate-500">
                  {{ selectedSale?.fullName }}
                </p>
              </div>
            </div>
            <el-button
              circle
              @click="isDrawerOpen = false"
              class="!bg-slate-100 hover:!bg-slate-200 !border-none"
            >
              <span class="text-slate-500 font-bold">✕</span>
            </el-button>
          </div>

          <div class="flex-1 overflow-y-auto p-8 custom-scrollbar">
            <TeamDailyDashboard
              v-if="selectedSale"
              :user-id="selectedSale.id"
              :all-staff="store.salesList"
            />
          </div>
        </div>
      </el-drawer>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useCrmSaleStore } from "../stores/crm-sale.store";

// 🌟 Import trang Dashboard của bạn vào đây
import TeamDailyDashboard from "./TeamDailyDashboard.vue";

const store = useCrmSaleStore();

onMounted(() => {
  store.fetchSalesStaff();
});

// Các biến quản lý Drawer
const isDrawerOpen = ref(false);
const selectedSale = ref<any>(null);

// Hàm mở Drawer khi click vào một hàng nhân viên
const openPerformance = (sale: any) => {
  selectedSale.value = sale;
  isDrawerOpen.value = true;
};
</script>

<style scoped>
:deep(.premium-report-drawer .el-drawer__body) {
  padding: 0 !important;
}
/* Style cho Scrollbar mượt mà */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #e2e8f0; /* slate-200 */
  border-radius: 3px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: #cbd5e1; /* slate-300 */
}
</style>
