// frontend/src/modules/finance/services/student-finance.service.ts
import request from '@/shared/services/request';

export interface StudentTransaction {
  transactionNo: string;
  serviceName: string;
  transactionType: 'DISC' | 'CLASS' | 'COACHING_1_1' | 'WORKSHOP' | string;
  amount: number;
  originalAmount: number;
  currency: string;
  paymentTime: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const studentFinanceService = {
  async getMyHistory(page: number = 0, size: number = 10): Promise<PaginatedResponse<StudentTransaction>> {
    const res: any = await request.get('/student/finance/my-history', {
      params: { page, size }
    });
    return res.result || res.data;
  }
};