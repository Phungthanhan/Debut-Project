// file: frontend/src/modules/admin_promotion/models/voucher.ts
export enum VoucherStatus {
  DRAFT = 'DRAFT',
  ACTIVE = 'ACTIVE',
  PAUSED = 'PAUSED',
  DISABLED = 'DISABLED',
  EXPIRED = 'EXPIRED'
}

export enum DiscountType {
  PERCENT = 'PERCENT',
  FIXED = 'FIXED'
}

// Map đúng với JSON Condition ở Backend
export interface VoucherConditions {
  allowedPackageIds?: number[];
  allowedEmailDomains?: string[];
  allowedPaymentMethods?: string[];
  isNewUserOnly?: boolean;
}

export interface Voucher {
  id: number;
  code: string;
  discountType: DiscountType;
  discountValue: number;
  maxDiscountAmount?: number;
  minOrderAmount?: number;
  usageLimit?: number;
  usedCount: number;
  validFrom: string; // ISO String
  validTo: string;   // ISO String
  status: VoucherStatus;
  isVisible: boolean;
  conditions?: VoucherConditions; // JSON
  createdAt: string;
}

export interface VoucherStats {
  totalUsed: number;
  remainingUsage: number | null;
  totalDiscountAmount: number;
}
export interface VoucherSearchParams {
  page?: number;
  limit?: number;
  keyword?: string;
  status?: string;
}