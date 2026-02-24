export interface RevenueByTime {
  timePeriod: string;
  totalRevenue: number;
}

export interface RevenueByType {
  transactionType: string;
  totalRevenue: number;
  totalTransactions: number;
}

export interface TransactionStatusStat {
  status: string;
  count: number;
  amount: number;
}

export interface FinanceDashboardData {
  revenueByTime: RevenueByTime[];
  revenueByType: RevenueByType[];
  statusDistribution: TransactionStatusStat[];
  totalRevenue: number;
  totalRefunded: number;
  refundRate: number;
}