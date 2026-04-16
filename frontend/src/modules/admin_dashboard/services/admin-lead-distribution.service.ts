import request from '@/shared/services/request';

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface SaleStaff {
  id: number;
  email: string;
  full_name: string;
  is_auto_receive?: boolean;
}

export interface LeadDistributionData {
  id: number;
  student_id: number | null;
  student_name: string;
  student_email: string;
  current_stage: string; // Tên cột động
  lead_type: string;
  total_score: number;
  assigned_to: number | null;
  created_at: string;
}

class AdminLeadDistributionService {
  // Lấy toàn bộ Lead (Để quản lý soi xem cái nào kẹt)
  getAllLeads() {
    return request.get<any, ApiResponse<LeadDistributionData[]>>('/admin/crm/leads');
  }

  // Lấy danh sách nhân viên Sale
  getSalesStaffList() {
    return request.get<any, ApiResponse<SaleStaff[]>>('/admin/crm/sales-staff');
  }

  // Điều chuyển Lead (API 2.15)
  assignLead(leadId: number, data: { assignee_id: number }) {
    return request.post<any, ApiResponse<any>>(`/admin/crm/leads/${leadId}/assign`, data);
  }
}

export default new AdminLeadDistributionService();