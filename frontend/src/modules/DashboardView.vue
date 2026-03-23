<script setup lang="ts">
import { ref } from "vue";
import { User, Money, Goods, ShoppingCart } from "@element-plus/icons-vue";

// --- Mock Data cho Table ---
interface Transaction {
  id: string;
  user: string;
  amount: string;
  status: "Success" | "Pending" | "Failed";
  date: string;
}

const tableData = ref<Transaction[]>([
  {
    id: "#1234",
    user: "Nguyễn Văn A",
    amount: "5.000.000 đ",
    status: "Success",
    date: "2024-03-20",
  },
  {
    id: "#1235",
    user: "Trần Thị B",
    amount: "2.500.000 đ",
    status: "Pending",
    date: "2024-03-19",
  },
  {
    id: "#1236",
    user: "Lê Văn C",
    amount: "1.200.000 đ",
    status: "Failed",
    date: "2024-03-18",
  },
  {
    id: "#1237",
    user: "Phạm Thị D",
    amount: "8.900.000 đ",
    status: "Success",
    date: "2024-03-18",
  },
]);

// Hàm xử lý màu badge cho status
const getStatusType = (status: string) => {
  if (status === "Success") return "success";
  if (status === "Pending") return "warning";
  return "danger";
};
</script>

<template>
  <div class="dashboard-container">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-gray-800 dark:text-white">
        Tổng quan
      </h2>
      <p class="text-gray-500 text-sm mt-1">
        Chào mừng quay trở lại, đây là báo cáo ngày hôm nay.
      </p>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="6" class="mb-4">
        <el-card shadow="hover" class="stat-card">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-xs font-medium uppercase">
                Tổng Doanh Thu
              </p>
              <h3 class="text-2xl font-bold mt-1 text-gray-800 dark:text-white">
                120.5M
              </h3>
            </div>
            <div class="icon-wrapper bg-blue-50 text-blue-500">
              <el-icon :size="24"><Money /></el-icon>
            </div>
          </div>
          <div class="mt-3 text-xs text-green-500 font-medium">
            +12%
            <span class="text-gray-400 font-normal">so với tháng trước</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6" class="mb-4">
        <el-card shadow="hover" class="stat-card">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-xs font-medium uppercase">
                Khách hàng mới
              </p>
              <h3 class="text-2xl font-bold mt-1 text-gray-800 dark:text-white">
                3,400
              </h3>
            </div>
            <div class="icon-wrapper bg-green-50 text-green-500">
              <el-icon :size="24"><User /></el-icon>
            </div>
          </div>
          <div class="mt-3 text-xs text-green-500 font-medium">
            +5% <span class="text-gray-400 font-normal">so với tuần trước</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6" class="mb-4">
        <el-card shadow="hover" class="stat-card">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-xs font-medium uppercase">
                Đơn hàng
              </p>
              <h3 class="text-2xl font-bold mt-1 text-gray-800 dark:text-white">
                8,200
              </h3>
            </div>
            <div class="icon-wrapper bg-purple-50 text-purple-500">
              <el-icon :size="24"><ShoppingCart /></el-icon>
            </div>
          </div>
          <div class="mt-3 text-xs text-red-500 font-medium">
            -2.4% <span class="text-gray-400 font-normal">so với hôm qua</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6" class="mb-4">
        <el-card shadow="hover" class="stat-card">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-xs font-medium uppercase">
                Sản phẩm
              </p>
              <h3 class="text-2xl font-bold mt-1 text-gray-800 dark:text-white">
                1,250
              </h3>
            </div>
            <div class="icon-wrapper bg-orange-50 text-orange-500">
              <el-icon :size="24"><Goods /></el-icon>
            </div>
          </div>
          <div class="mt-3 text-xs text-gray-400">Đang hoạt động</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-2">
      <el-col :xs="24" :lg="16" class="mb-4">
        <el-card shadow="never" class="h-full">
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-bold text-gray-700 dark:text-gray-200"
                >Biểu đồ doanh thu</span
              >
              <el-button size="small">Tuần này</el-button>
            </div>
          </template>
          <div
            class="h-[300px] flex items-center justify-center bg-gray-50 dark:bg-[#1a1a1a] rounded text-gray-400"
          >
            Khu vực hiển thị Chart (Chart.js / ECharts)
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8" class="mb-4">
        <el-card shadow="never" class="h-full">
          <template #header>
            <span class="font-bold text-gray-700 dark:text-gray-200"
              >Trạng thái hệ thống</span
            >
          </template>
          <div class="space-y-6">
            <div>
              <div
                class="flex justify-between text-sm mb-1 text-gray-600 dark:text-gray-400"
              >
                <span>CPU Usage</span>
                <span>58%</span>
              </div>
              <el-progress :percentage="58" status="warning" />
            </div>
            <div>
              <div
                class="flex justify-between text-sm mb-1 text-gray-600 dark:text-gray-400"
              >
                <span>Memory</span>
                <span>32%</span>
              </div>
              <el-progress :percentage="32" status="success" />
            </div>
            <div>
              <div
                class="flex justify-between text-sm mb-1 text-gray-600 dark:text-gray-400"
              >
                <span>Disk Space</span>
                <span>90%</span>
              </div>
              <el-progress :percentage="90" status="exception" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row class="mt-2">
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>
            <span class="font-bold text-gray-700 dark:text-gray-200"
              >Giao dịch gần đây</span
            >
          </template>

          <el-table :data="tableData" style="width: 100%" stripe>
            <el-table-column prop="id" label="Mã GD" width="120" />
            <el-table-column prop="user" label="Khách hàng" />
            <el-table-column prop="amount" label="Số tiền" />
            <el-table-column prop="date" label="Ngày" />
            <el-table-column label="Trạng thái">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
/* Card Styling */
.stat-card {
  transition: all 0.3s;
  border: none;
  border-radius: 8px;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Dark mode tweaks (nếu muốn override thêm) */
:global(.dark) .stat-card {
  background: #1d1e1f;
  border: 1px solid #333;
}
</style>
