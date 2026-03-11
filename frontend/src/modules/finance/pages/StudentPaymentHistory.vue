<template>
  <div class="max-w-4xl mx-auto p-4 md:p-8">
    <div class="mb-8">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Lịch sử thanh toán</h1>
      <p class="text-gray-500 text-sm mt-1">Quản lý các giao dịch và dịch vụ bạn đã tham gia tại Goalin.</p>
    </div>

    <el-skeleton :loading="isLoading" animated>
      <template #template>
        <div class="space-y-4">
          <el-skeleton-item variant="rect" class="h-20 w-full rounded-xl" v-for="i in 4" :key="i" />
        </div>
      </template>

      <template #default>
        <el-empty 
          v-if="transactions.length === 0" 
          description="Bạn chưa có giao dịch nào thành công." 
          image="https://gw.alipayobjects.com/zos/antfincdn/ZHrcdLPrvN/empty.svg"
        >
          <el-button type="primary" @click="$router.push('/courses')">Khám phá khóa học ngay</el-button>
        </el-empty>

        <div v-else class="space-y-4">
          <div 
            v-for="txn in transactions" 
            :key="txn.transactionNo"
            class="group bg-white dark:bg-[#1e1e1e] border border-gray-100 dark:border-gray-800 rounded-xl p-4 flex items-center justify-between hover:shadow-md transition-all duration-300"
          >
            <div class="flex items-center gap-4">
              <div :class="getIconWrapperClass(txn.transactionType)">
                <el-icon :size="20" :class="getIconColorClass(txn.transactionType)">
                  <component :is="getIconComponent(txn.transactionType)" />
                </el-icon>
              </div>
              
              <div>
                <h3 class="font-bold text-gray-900 dark:text-white text-base">
                  {{ txn.serviceName }}
                </h3>
                <div class="flex items-center gap-2 mt-1 text-xs text-gray-500">
                  <span>{{ formatDate(txn.paymentTime) }}</span>
                  <span class="w-1 h-1 bg-gray-300 rounded-full"></span>
                  <span class="font-mono">Mã GD: {{ txn.transactionNo }}</span>
                </div>
              </div>
            </div>

            <div class="text-right">
              <div class="font-bold text-lg text-gray-900 dark:text-white">
                {{ formatMoney(txn.amount) }} <span class="text-sm font-normal text-gray-500">{{ txn.currency }}</span>
              </div>
              <div v-if="txn.amount < txn.originalAmount" class="text-xs text-gray-400 line-through mt-0.5">
                {{ formatMoney(txn.originalAmount) }}
              </div>
              <div v-else class="mt-1">
                <span class="inline-flex items-center px-2 py-0.5 rounded text-[10px] font-medium bg-green-100 text-green-800">
                  Thành công
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="mt-8 flex justify-end" v-if="totalElements > 0">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="totalElements"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { studentFinanceService, type StudentTransaction } from '../services/student-finance.service';
import { useAppStore } from '@/stores/app.store';
import { DataAnalysis, Reading, VideoPlay, Ticket } from '@element-plus/icons-vue';
import dayjs from 'dayjs';

const appStore = useAppStore();

// State
const isLoading = ref(true);
const transactions = ref<StudentTransaction[]>([]);
const currentPage = ref(1);
const pageSize = ref(10);
const totalElements = ref(0);

// Fetch Data
const fetchTransactions = async (page: number) => {
  isLoading.value = true;
  try {
    // Spring Boot phân trang từ 0, Vue tính từ 1
    const res = await studentFinanceService.getMyHistory(page - 1, pageSize.value);
    transactions.value = res.content;
    totalElements.value = res.totalElements;
  } catch (error) {
    appStore.notifyError("Không thể tải lịch sử giao dịch.");
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  fetchTransactions(currentPage.value);
});

const handlePageChange = (val: number) => {
  currentPage.value = val;
  fetchTransactions(val);
};

// Utilities (UI/UX Format)
const formatMoney = (val: number) => {
  return new Intl.NumberFormat('vi-VN').format(val);
};

const formatDate = (dateStr: string) => {
  return dayjs(dateStr).format('HH:mm - DD/MM/YYYY');
};

// Dynamic Icons based on transaction type
const getIconComponent = (type: string) => {
  switch (type) {
    case 'DISC': return DataAnalysis;
    case 'CLASS': return Reading;
    case 'COACHING_1_1': return VideoPlay;
    case 'WORKSHOP': return Ticket;
    default: return Ticket;
  }
};

const getIconWrapperClass = (type: string) => {
  const base = "w-10 h-10 rounded-full flex items-center justify-center shrink-0";
  switch (type) {
    case 'DISC': return `${base} bg-blue-50 dark:bg-blue-900/20`;
    case 'CLASS': return `${base} bg-orange-50 dark:bg-orange-900/20`;
    case 'COACHING_1_1': return `${base} bg-purple-50 dark:bg-purple-900/20`;
    default: return `${base} bg-gray-50 dark:bg-gray-800`;
  }
};

const getIconColorClass = (type: string) => {
  switch (type) {
    case 'DISC': return "text-blue-500";
    case 'CLASS': return "text-orange-500";
    case 'COACHING_1_1': return "text-purple-500";
    default: return "text-gray-500";
  }
};
</script>