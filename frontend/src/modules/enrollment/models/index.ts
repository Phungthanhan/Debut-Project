// FILE: src/modules/enrollment/models/index.ts

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface Package {
  id: number;
  name: string;
  code: string;
  price: number;
  description: string;
  targetStudentCount: number;
  classTypeName: string;
  isPopular: boolean;
}

// 🔥 UPDATE INTERFACE NÀY ĐỂ FIX LỖI
export interface ClassItem {
  id: number;
  title: string;
  thumbnail: string;
  price: number;
  status: string;
  instructorId: number;
  instructorName: string;
  instructorAvatar: string;
  startDate: string; 
  
  // 🔥 Thêm dòng này
  scheduleTime: string; 

  capacity: number;
  enrolledCount: number;
  remainingSlots: number;
}

export interface PackageDetail {
  id: number;
  name: string;
  description: string;
  price: number;
  targetStudentCount: number;
  classTypeName: string;
  // Map đúng tên field trả về từ backend (camelCase)
  availableClasses: ClassItem[]; 
}

export interface BookingPayload {
  classId: number;
  voucherCode?: string;
  referralCode?: string;
}

export interface BookingResponse {
  transactionId: number;
  paymentUrl: string;
  finalAmount: number;
}

export interface Voucher {
  code: string;
  description: string;
  discountValue: number;
  type: 'PERCENT' | 'FIXED';
  minOrderAmount: number;
  isEligible: boolean;
  reason?: string;
}

export interface PackageSearchParams {
  page?: number;
  limit?: number;
  type_code?: string;
  search?: string;
}

export interface MyClass {
  classId: number;
  title: string;
  thumbnail: string;
  instructorName: string;
  startTime: string;
  endTime: string;
  nextSession: string;
  participationStatus: string;
  progressPercent: number;
  isRated: boolean;
}

export interface JoinInfo {
  classId: number;       // Backend: classId
  classTitle: string;    // Backend: classTitle
  status: string;
  
  joinInfo: {            // Backend: joinInfo
    platform: string;
    meetingUrl: string;  // Backend: meetingUrl (Quan trọng nhất)
    sessionTitle: string;// Backend: sessionTitle
  };
  
  materials: {
    type: string;
    name: string;
    url: string;
  }[];
}
export interface ScheduleItem {
  id: number;
  start_time: string;
  end_time: string;
  content: string;
}

export interface ClassDetail {
  id: number;
  title: string;
  description: string;
  instructor_name: string;
  schedules: ScheduleItem[];
}