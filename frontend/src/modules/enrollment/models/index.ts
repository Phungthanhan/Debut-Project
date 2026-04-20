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
  class_type_name?: string; 
  classTypeName?: string;   
  classTypeCode?: string;
  target_student_count?: number;
  targetStudentCount?: number;
  is_popular?: boolean;
  isPopular?: boolean;
  image?: string;
  thumbnailUrl?: string;
}

// 🔥 UPDATE: Thêm các trường cần thiết cho Workshop Detail
export interface ClassItem {
  id: number;
  title: string;
  thumbnail?: string; // Ảnh riêng của lớp/workshop
  price: number;
  status: string;
  instructorId?: number;
  instructorName: string;
  instructorAvatar?: string; // Avatar giảng viên
  instructorBio?: string;    // Giới thiệu giảng viên
  startDate: string; 
  endDate?: string;
  scheduleTime: string; 
  capacity: number;
  enrolledCount: number;
  remainingSlots: number;
  platform?: string; // Google Meet / Zoom
}

export interface PackageDetail {
  id: number;
  name: string;
  description: string;
  price: number;
  targetStudentCount: number;
  classTypeName: string;
  availableClasses: ClassItem[]; // GIỮ NGUYÊN KIỂU NÀY CỦA BẠN
  
  contentDetail?: string; 
  discountPrice?: number;

  // 🔥 THÊM 4 TRƯỜNG NÀY ĐỂ HỨNG UY TÍN
  thumbnailUrl?: string;
  totalEnrolled?: number;
  difficultyLevel?: string;
  topMentors?: ExpertProfile[]; 
}

// 🔥 DTO MỚI: Hứng dữ liệu từ API Workshop Detail
export interface WorkshopDetailResponse {
  id: number;          // packageId
  classId: number;     // classId thực tế
  title: string;
  description: string;
  price: number;
  thumbnail: string;
  contentDetail: string;
  targetAudience: string;
  
  startDate: string;
  endDate: string;
  duration: number;
  platform: string;
  
  maxParticipants: number;
  enrolledCount: number;
  remainingSlots: number;
  status: string; // OPEN, FULL, CLOSED
  
  instructorName: string;
  instructorAvatar: string;
  instructorBio: string;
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
  packageId?: number;
  classId: number;
  title: string;
  packageId?: number;        // 🔥 Bổ sung trường này
  participationId?: number;
  thumbnail: string;
  instructorName: string;
  classTypeName: string;
  startTime: string;
  endTime: string;
  nextSession: string;
  participationStatus: string;
  progressPercent: number;
  isRated: boolean;
  rescheduleCount?: number;
}
export interface MyLearningItem extends MyClass {
  packageId?: number;
  serviceId?: number; // 🔥 Thêm serviceId dự phòng
  participationId?: number;
}

export interface JoinInfo {
  classId: number;       
  classTitle: string;    
  status: string;
  joinInfo: {            
    platform: string;
    meetingUrl: string;  
    sessionTitle: string;
  };
  materials: {
    type: string;
    name: string;
    url: string;
  }[];
}


export interface CoachingSlot {
  id: number;
  topic: string;
  startTime: string;
  endTime: string;
  meetingLink: string;
  status: string; // 'SCHEDULED' | 'COMPLETED'
}

export interface CoachingSession {
  id: number;
  title: string;
  description: string;
  studentId: number;
  instructorId: number;
  instructorName?: string;     // Thêm trường này
  instructorAvatar?: string;
  status: string; // SCHEDULED, CONFIRMED...
  cost: number;
  startTime: string; // ISO Date String
  endTime: string;
  meetingLink: string;
  isPaid?: boolean;
  operatorStatus: string;
  slots: CoachingSlot[];
  paymentStatus?: string; // 'PENDING', 'COMPLETED'
  scheduleTime?: string;
  teachingAssistantName?: string;
}

export interface ExpertProfile {
  id: number;
  fullName: string;
  avatarUrl: string;
  specialization: string;
  experienceYears: number;
  ratingAvg: number;
}

export interface ClassScheduleDto {
  id: number;
  startTime: string; // Đổi từ start_time thành startTime theo chuẩn DTO backend
  endTime: string;   // Đổi từ end_time thành endTime
  content: string;
}

export interface ClassBasicInfo {
  id: number;
  title: string;
  thumbnail?: string;
  price: number;
  status: string;
  instructorId?: number;
  instructorName: string;
  instructorAvatar?: string;
  startDate?: string;
  scheduleTime?: string;
  capacity: number;
  enrolledCount: number;
  remainingSlots: number;
  classType?: string; // Đã thêm EClassType từ Backend (COACHING_1_1, WORKSHOP...)
}

export interface ClassDetail {
  basicInfo: ClassBasicInfo;
  description: string;
  schedules: ClassScheduleDto[];
}