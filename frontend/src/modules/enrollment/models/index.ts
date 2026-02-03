// FILE: src/modules/enrollment/models/index.ts

// 1. Wrapper chung
export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

// 2. Booking
export interface BookingPayload {
  class_id: number;
  voucher_code?: string;
  referral_code?: string;
}

export interface BookingResponse {
  transaction_id: number; // Backend trả về snake_case
  final_amount: number;
  payment_url: string;    // Quan trọng: map đúng field này
}

// 3. Package & Class
export interface Package {
  id: number;
  code: string;
  name: string;
  price: number;
  description: string;
  target_student_count: number;
  class_type_name: string;
  image?: string;
  is_popular?: boolean;
}

export interface ClassItem {
  id: number;
  title: string;
  thumbnail: string;
  price: number;
  status: string;
  instructorName: string;
  startDate: string;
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
  availableClasses: ClassItem[]; // List lớp học để chọn trong Wizard
}

// 4. Search & Pagination
export interface PackageSearchParams {
  page?: number;
  limit?: number;
  search?: string;
  type_code?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

export interface MyClass {
  classId: number;         
  title: string;            
  thumbnail: string;
  instructorName: string;    
  startTime: string;       
  endTime: string;
  nextSession: string | null;
  participationStatus: 'REGISTERED' | 'STUDYING' | 'COMPLETED' ;
  progressPercent: number;  
  isRated: boolean;
}

export interface ScheduleItem {
  id: number;
  start_time: string; // ISO Date
  end_time: string;
  content: string; // Nội dung buổi học
  status?: 'completed' | 'upcoming' | 'locked'; // Frontend tự tính toán based on time
}

export interface ClassDetail {
  id: number;
  title: string;
  description: string;
  instructor_name: string;
  instructor_avatar?: string;
  thumbnail?: string;
  schedules: ScheduleItem[];
  progress: number; // % hoàn thành
}

// Interface cho API Join Info (API-043) - Đã có nhưng chuẩn hóa lại
export interface JoinInfo {
  class_id: number;
  class_title: string;
  status: string;
  join_info: {
    platform: string;
    meeting_url: string;
    password?: string;
    session_title: string;
  };
  materials: {
    type: 'drive_folder' | 'pdf' | 'video' | 'link';
    name: string;
    url: string;
  }[];
}