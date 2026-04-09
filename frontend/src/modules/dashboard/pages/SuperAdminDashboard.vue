<template>
  <div class="dashboard-wrapper">
    <div class="welcome-banner">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Trung tâm Điều khiển (Command Center)</h1>
        <p class="text-sm text-gray-500 mt-1">Tổng quan tình trạng hệ thống và hiệu suất kinh doanh ngày {{ currentDate
          }}.</p>
      </div>
      <div class="system-status">
        <span class="status-dot"></span>
        <span class="text-sm font-bold text-green-700">Hệ thống hoạt động bình thường</span>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
      <el-card shadow="hover" class="kpi-card border-l-4 border-l-blue-500">
        <div class="kpi-header">
          <span class="kpi-title">Quản trị viên (Admin)</span>
          <div class="kpi-icon bg-blue-50 text-blue-600"><el-icon>
              <User />
            </el-icon></div>
        </div>
        <div class="kpi-value">{{ store.totalAdmins || 0 }} <span class="text-sm font-normal text-gray-400">tài
            khoản</span></div>
      </el-card>

      <el-card shadow="hover" class="kpi-card border-l-4 border-l-green-500">
        <div class="kpi-header">
          <span class="kpi-title">Doanh thu Referral</span>
          <div class="kpi-icon bg-green-50 text-green-600"><el-icon>
              <Money />
            </el-icon></div>
        </div>
        <div class="kpi-value">{{ formatCurrency(store.revenueStats?.totalRevenue) }}</div>
      </el-card>

      <el-card shadow="hover" class="kpi-card border-l-4 border-l-orange-500">
        <div class="kpi-header">
          <span class="kpi-title">Tổng Hoa hồng chi trả</span>
          <div class="kpi-icon bg-orange-50 text-orange-600"><el-icon>
              <Present />
            </el-icon></div>
        </div>
        <div class="kpi-value">{{ formatCurrency(store.revenueStats?.totalCommission) }}</div>
      </el-card>

      <el-card shadow="hover" class="kpi-card border-l-4 border-l-purple-500">
        <div class="kpi-header">
          <span class="kpi-title">Tỉ lệ chuyển đổi</span>
          <div class="kpi-icon bg-purple-50 text-purple-600"><el-icon>
              <DataLine />
            </el-icon></div>
        </div>
        <div class="kpi-value">{{ store.revenueStats?.conversionRate || 0 }}%</div>
      </el-card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="col-span-1 lg:col-span-2">
        <el-card shadow="never" class="border-gray-200 rounded-xl h-full">
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-bold text-gray-800">Top 10 Đối tác Giới thiệu Xuất sắc</span>
              <el-button link type="primary" @click="$router.push('/super-admin/referrals')">Xem tất cả</el-button>
            </div>
          </template>

          <el-table :data="store.topReferrers" style="width: 100%" v-loading="store.isLoading" stripe>
            <el-table-column type="index" label="Hạng" width="70" align="center">
              <template #default="scope">
                <span class="font-black text-gray-400"
                  :class="{ 'text-yellow-500': scope.$index === 0, 'text-gray-400': scope.$index === 1, 'text-orange-400': scope.$index === 2 }">
                  #{{ scope.$index + 1 }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="fullName" label="Họ tên" min-width="150" />
            <el-table-column prop="totalReferred" label="Khách hàng" width="120" align="center">
              <template #default="{ row }">
                <el-tag effect="plain" type="info"><b>{{ row.totalReferred }}</b> lượt</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalCommission" label="Hoa hồng đã nhận" align="right" min-width="150">
              <template #default="{ row }">
                <span class="font-bold text-green-600">{{ formatCurrency(row.totalCommission) }}</span>
              </template>
            </el-table-column>
            <template #empty>
              <div class="py-8 text-gray-400">Chưa có dữ liệu thống kê.</div>
            </template>
          </el-table>
        </el-card>
      </div>

      <div class="col-span-1">
        <el-card shadow="never" class="border-gray-200 rounded-xl h-full flex flex-col">
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-bold text-gray-800 flex items-center gap-2"><el-icon class="text-blue-500">
                  <Monitor />
                </el-icon> Lịch sử Audit Logs</span>
              <el-button link type="primary" @click="$router.push('/super-admin/audit-logs')">Chi tiết</el-button>
            </div>
          </template>

          <div class="flex-1 overflow-y-auto pr-2" style="max-height: 400px;" v-loading="store.isLoading">
            <div v-for="(log, index) in store.auditLogs.slice(0, 6)" :key="index"
              class="mb-4 pb-4 border-b border-gray-100 last:border-0 last:pb-0">
              <div class="flex justify-between items-start mb-1">
                <span class="text-xs font-bold text-gray-800">{{ log.actorEmail || 'Hệ thống' }}</span>
                <span class="text-[10px] text-gray-400">{{ formatTime(log.createdAt) }}</span>
              </div>
              <div class="flex items-center gap-2 mt-1">
                <el-tag size="small" :type="getActionColor(log.action)" effect="light">{{ log.action }}</el-tag>
                <span class="text-xs font-mono text-gray-500 truncate">{{ log.targetEntity }}</span>
              </div>
            </div>
            <div v-if="store.auditLogs.length === 0" class="text-center py-10 text-gray-400 text-sm">
              Không có hoạt động nào gần đây.
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useSuperAdminStore } from '@/modules/system_governance/stores/super-admin.store';
import { User, Money, Present, DataLine, Monitor } from '@element-plus/icons-vue';

const store = useSuperAdminStore();

const currentDate = computed(() => {
  return new Date().toLocaleDateString('vi-VN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' });
});

onMounted(() => {
  // Lấy dữ liệu tổng quan bằng các hàm có sẵn trong Store của bạn
  store.fetchAdmins(1, 1, ""); // Để lấy totalAdmins
  store.fetchRevenueSummary(); // Lấy doanh thu [cite: 2036, 2037]
  store.fetchTopReferrers(); // Lấy Top 10 [cite: 2043]
  store.fetchAuditLogs({ page: 1, limit: 6 }); // Lấy Logs gần nhất [cite: 2011, 2012]
});

// --- UTILS ---
const formatCurrency = (val: number | undefined) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
};

const formatTime = (isoStr: string) => {
  if (!isoStr) return '';
  const d = new Date(isoStr);
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth() + 1}`;
};

const getActionColor = (action: string) => {
  if (action?.includes("CREATE")) return "success";
  if (action?.includes("UPDATE")) return "warning";
  if (action?.includes("DELETE") || action?.includes("REVOKE")) return "danger";
  return "info";
};
</script>

<style scoped>
.dashboard-wrapper {
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
}

.welcome-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 24px;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
  border: 1px solid #e2e8f0;
}

.system-status {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #dcfce7;
  padding: 8px 16px;
  border-radius: 20px;
  border: 1px solid #bbf7d0;
}

.status-dot {
  width: 8px;
  height: 8px;
  background-color: #16a34a;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(22, 163, 74, 0.4);
  }

  70% {
    box-shadow: 0 0 0 6px rgba(22, 163, 74, 0);
  }

  100% {
    box-shadow: 0 0 0 0 rgba(22, 163, 74, 0);
  }
}

/* KPI Cards */
.kpi-card {
  border-radius: 12px;
  border-top: none;
  border-right: none;
  border-bottom: none;
}

.kpi-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.kpi-title {
  font-size: 13px;
  font-weight: 700;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.kpi-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.kpi-value {
  font-size: 28px;
  font-weight: 900;
  color: #1e293b;
}
</style>