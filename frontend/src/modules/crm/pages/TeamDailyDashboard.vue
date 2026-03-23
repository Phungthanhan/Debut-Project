<template>
  <div class="space-y-8" v-loading="isLoading">
    <div
      class="flex flex-col md:flex-row md:items-center justify-between gap-6"
    >
      <div>
        <h1 class="text-3xl font-extrabold text-slate-900 tracking-tight">
          <span v-if="!userId" class="text-indigo-600"
            >Báo cáo Ngày của Đội</span
          >
          <span v-else class="text-indigo-600"
            >Báo cáo Cá nhân: {{ currentStaff?.fullName || "---" }}</span
          >
        </h1>
        <p class="text-slate-500 mt-2 text-[15px] leading-relaxed">
          <span v-if="!userId">
            Tổng hợp KPI hiệu suất của toàn đội Sale trong ngày hôm nay. Dữ liệu
            được cập nhật theo thời gian thực.
          </span>
          <span v-else>
            KPI hiệu suất cá nhân của nhân viên:
            <b>{{ currentStaff?.fullName }}</b
            >.
          </span>
        </p>
      </div>

      <div class="flex items-center gap-4 shrink-0">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="Chọn ngày xem"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          :clearable="false"
          class="!w-[160px] custom-datepicker"
        />

        <div
          v-if="!userId"
          class="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500/20 to-purple-500/5 border border-indigo-500/10 flex items-center justify-center shadow-inner relative overflow-hidden group"
        >
          <span class="text-3xl drop-shadow-md">📊</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-2 md:grid-cols-4 gap-6">
      <div
        class="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col items-center justify-center gap-2 hover:border-indigo-100 hover:shadow-indigo-500/5 transition-all"
      >
        <div
          class="w-12 h-12 rounded-full bg-indigo-50 flex items-center justify-center text-indigo-600 text-2xl shadow-inner"
        >
          🆕
        </div>
        <p class="text-4xl font-black text-slate-800">
          {{ dashboardData.newLeads || 0 }}
        </p>
        <p class="text-xs font-bold text-slate-400 uppercase tracking-wider">
          LEAD MỚI
        </p>
      </div>

      <div
        class="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col items-center justify-center gap-2 hover:border-indigo-100 hover:shadow-indigo-500/5 transition-all"
      >
        <div
          class="w-12 h-12 rounded-full bg-amber-50 flex items-center justify-center text-amber-600 text-2xl shadow-inner"
        >
          📞
        </div>
        <p class="text-4xl font-black text-slate-800">
          {{ dashboardData.contacted || 0 }}
        </p>
        <p class="text-xs font-bold text-slate-400 uppercase tracking-wider">
          ĐANG LIÊN HỆ
        </p>
      </div>

      <div
        class="bg-white p-6 rounded-2xl shadow-sm border border-emerald-100 flex flex-col items-center justify-center gap-2 hover:border-emerald-200 hover:shadow-emerald-500/5 transition-all"
      >
        <div
          class="w-12 h-12 rounded-full bg-emerald-50 flex items-center justify-center text-emerald-600 text-2xl shadow-inner"
        >
          🏆
        </div>
        <p class="text-4xl font-black text-emerald-600">
          {{ dashboardData.won || 0 }}
        </p>
        <p
          class="text-xs font-bold text-emerald-600/80 uppercase tracking-wider"
        >
          THÀNH CÔNG
        </p>
      </div>

      <div
        class="bg-gradient-to-br from-indigo-500 to-purple-600 p-6 rounded-2xl shadow-lg text-white flex justify-between items-center relative overflow-hidden group"
      >
        <div
          class="absolute -right-4 -top-4 w-20 h-20 bg-white/10 rounded-full scale-100 group-hover:scale-110 transition-transform duration-500"
        ></div>
        <div>
          <p
            class="text-indigo-100 text-xs font-bold uppercase tracking-wider mb-2"
          >
            Tỉ lệ chốt (%)
          </p>
          <div class="text-4xl font-black">
            {{ dashboardData.winRate || 0 }}%
          </div>
        </div>
        <div
          class="w-16 h-16 bg-white/20 backdrop-blur-md rounded-full flex items-center justify-center text-3xl shadow-lg relative z-10"
        >
          📈
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="bg-white p-7 rounded-2xl shadow-sm border border-slate-100">
        <h3
          class="text-lg font-bold text-slate-800 mb-6 flex items-center gap-2"
        >
          <span class="w-2 h-6 bg-indigo-500 rounded-full"></span>
          Xu hướng chốt đơn (7 ngày gần nhất)
        </h3>
        <div
          class="h-[250px] bg-slate-50 rounded-xl flex items-center justify-center border-2 border-dashed border-slate-200 text-slate-400"
        >
          [Component Biểu đồ Line Chart]
        </div>
      </div>

      <div class="bg-white p-7 rounded-2xl shadow-sm border border-slate-100">
        <h3
          class="text-lg font-bold text-slate-800 mb-6 flex items-center gap-2"
        >
          <span class="w-2 h-6 bg-purple-500 rounded-full"></span>
          <span v-if="!userId">Tỉ lệ Lead theo Nguồn</span>
          <span v-else>Top 3 Nguồn Lead hiệu quả nhất</span>
        </h3>
        <div
          class="h-[250px] bg-slate-50 rounded-xl flex items-center justify-center border-2 border-dashed border-slate-200 text-slate-400"
        >
          [Component Biểu đồ Chart]
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";

// 🌟 Import các API Services & Store
import { crmSaleService } from "../services/crm-sale.service";
import { useCrmReportStore } from "../stores/crm-report.store";
import { storeToRefs } from "pinia";

// KHAI BÁO PROPS
const props = defineProps<{
  userId?: number;
  allStaff?: any[];
}>();

// KHỞI TẠO BIẾN
const reportStore = useCrmReportStore();
const { teamSummary } = storeToRefs(reportStore);

const isLoading = ref(false);
const selectedDate = ref(dayjs().format("YYYY-MM-DD")); // Mặc định là ngày hôm nay
const dashboardData = ref<any>({});

// TÌM NHÂN VIÊN ĐANG CHỌN (NẾU CÓ PROPS)
const currentStaff = computed(() => {
  if (!props.userId || !props.allStaff) return null;
  return (
    props.allStaff.find((s) => s.id === props.userId) || {
      id: props.userId,
      fullName: "Unknown",
    }
  );
});

// 🚀 HÀM GỌI API ĐỘNG (LẤY DỮ LIỆU)
const fetchDashboardData = async () => {
  if (!selectedDate.value) return;
  isLoading.value = true;

  try {
    if (props.userId) {
      // 🚀 GỌI API BÁO CÁO CÁ NHÂN ĐÃ CÓ SẴN
      const res: any = await crmSaleService.getSalePerformance(
        props.userId,
        selectedDate.value,
      );
      // Bóc tách đúng cấu trúc từ CrmReportServiceImpl trả về
      const result = res.result || res.data;
      if (result && result.overview) {
        dashboardData.value = {
          newLeads: result.overview.newLeadsAssigned, // Khớp với Backend
          contacted: result.overview.totalActivities, // Hoặc overview.contacted tùy bạn map
          won: result.overview.leadsWon,
          lost: result.overview.leadsLost,
          // Tự tính winRate từ số liệu Won/Lost trả về
          winRate:
            result.overview.leadsWon + result.overview.leadsLost === 0
              ? 0
              : Math.round(
                  (result.overview.leadsWon /
                    (result.overview.leadsWon + result.overview.leadsLost)) *
                    100 *
                    10,
                ) / 10,
        };
      }
    } else {
      // 2. CHẾ ĐỘ TOÀN ĐỘI: Gọi API thống kê team (Qua Pinia Store)
      await reportStore.fetchTeamSummary(selectedDate.value);

      // Tự động tính tổng số liệu của toàn đội từ mảng teamSummary
      let totalNew = 0,
        totalContacted = 0,
        totalWon = 0,
        totalLost = 0;

      if (teamSummary.value && Array.isArray(teamSummary.value)) {
        teamSummary.value.forEach((staff: any) => {
          totalNew += staff.newLeads || staff.overview?.newLeads || 0;
          totalContacted += staff.contacted || staff.overview?.contacted || 0;
          totalWon +=
            staff.won || staff.overview?.leadsWon || staff.overview?.won || 0;
          totalLost +=
            staff.lost ||
            staff.overview?.leadsLost ||
            staff.overview?.lost ||
            0;
        });
      }

      const totalResolved = totalWon + totalLost;
      const winRate =
        totalResolved === 0
          ? 0
          : Math.round((totalWon / totalResolved) * 100 * 10) / 10;

      // Gắn dữ liệu tổng cho Dashboard
      dashboardData.value = {
        newLeads: totalNew,
        contacted: totalContacted,
        won: totalWon,
        lost: totalLost,
        winRate: winRate,
      };
    }
  } catch (error) {
    console.error("Lỗi lấy báo cáo:", error);
    ElMessage.error("Không thể tải dữ liệu báo cáo");
  } finally {
    isLoading.value = false;
  }
};

// 🔄 LẮNG NGHE SỰ THAY ĐỔI
// 1. Khi đổi nhân viên trong Drawer -> Gọi lại API
watch(
  () => props.userId,
  (newId) => {
    if (newId) fetchDashboardData();
  },
);

// 2. Khi đổi Ngày trên bộ lọc -> Gọi lại API
watch(selectedDate, () => {
  fetchDashboardData();
});

// CHẠY LẦN ĐẦU KHI MỞ TRANG
onMounted(() => {
  fetchDashboardData();
});
</script>

<style scoped>
:deep(.custom-datepicker .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  padding: 8px 12px;
}
</style>
