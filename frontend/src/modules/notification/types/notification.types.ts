// 1. DTO cho Thông báo (Khớp với dữ liệu trả về từ Backend và sử dụng trong Vue)
export interface NotificationItem {
  id: number;
  title: string;
  content: string;
  type: string;           // 'LEARNING', 'SYSTEM', 'PAYMENT'
  target_url?: string;    // Snake_case để khớp với Vue template
  is_read: boolean;       // Snake_case
  created_at: string;     // Snake_case
  
  // Hỗ trợ thêm camelCase nếu backend trả về lộn xộn (Optional)
  targetUrl?: string;
  isRead?: boolean;
  createdAt?: string;
}

// 2. Interface cho Response trả về (Bao gồm cả count)
export interface NotificationResponse {
  items: NotificationItem[];
  unread_count: number;
  total_items: number;
  total_pages: number;
}

// 3. Filter cho Service
export interface NotificationFilter {
  page: number;
  limit: number;
}

// 4. Wrapper chung (Nếu backend bọc trong result/data)
export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T; // Hoặc data tuỳ backend
}