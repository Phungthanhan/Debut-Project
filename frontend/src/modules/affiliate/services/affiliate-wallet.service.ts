import request from '@/shared/services/request';

export interface WalletBalanceResponse {
  availableCredit: number;
}

export interface WalletTransactionResponse {
  id: number;
  type: string; 
  amount: number;
  date: string;
  note: string;
}

export interface WithdrawRequestPayload {
  amount: number;
  bankName: string;
  accountNumber: string;
  accountName: string;
  otp: string;
}

class AffiliateWalletService {
  // Lấy số dư hiện tại
  getMyBalance() {
    return request.get<any, any>('/wallets/me/balance');
  }

  // Lấy lịch sử giao dịch
  getTransactionHistory() {
    return request.get<any, any>('/wallets/me/transactions');
  }

  // Yêu cầu gửi mã OTP về Email
  sendOtp() {
    return request.post<any, any>('/wallets/me/withdraw/otp');
  }

  // Submit lệnh rút tiền
  requestWithdrawal(data: WithdrawRequestPayload) {
    return request.post<any, any>('/wallets/me/withdraw', data);
  }
}

export default new AffiliateWalletService();