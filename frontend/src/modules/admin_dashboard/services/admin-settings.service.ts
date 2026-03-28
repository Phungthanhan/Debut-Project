import request from '@/shared/services/request';

export interface ApiResponse<T> { code: number; message: string; result: T; }

class AdminSettingsService {
  // ==========================================
  // TAB 1: CẤU HÌNH CRM
  // ==========================================
  createPipeline(data: { name: string }) {
    return request.post<any, ApiResponse<any>>('/admin/crm/pipelines', data);
  }
  createStage(data: { pipeline_id: number, name: string, color: string }) {
    return request.post<any, ApiResponse<any>>('/admin/crm/stages', data);
  }
  reorderStages(pipelineId: number, data: { stage_orders: { stage_id: number, order_index: number }[] }) {
    return request.put<any, ApiResponse<any>>(`/admin/crm/pipelines/${pipelineId}/stages/reorder`, data);
  }
  createLostReason(data: { reason_text: string }) {
    return request.post<any, ApiResponse<any>>('/admin/crm/lost-reasons', data);
  }

  // ==========================================
  // TAB 2: CẤU HÌNH LMS
  // ==========================================
  createCourse(data: { title: string, description: string, is_mandatory: boolean }) {
    return request.post<any, ApiResponse<any>>('/admin/lms/courses', data);
  }
  createLesson(data: { course_id: number, title: string, video_url: string, content_type: string }) {
    return request.post<any, ApiResponse<any>>('/admin/lms/lessons', data);
  }
  getQuizConfig(courseId: number) {
    return request.get<any, ApiResponse<any>>(`/admin/lms/courses/${courseId}/quiz`);
  }

  // ==========================================
  // TAB 3: CẤU HÌNH HOA HỒNG & KPI
  // ==========================================
  createPolicy(data: { name: string, start_date: string, end_date?: string, is_active: boolean }) {
    return request.post<any, ApiResponse<any>>('/admin/commissions/policies', data);
  }
  getPolicyTiers(policyId: number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/commissions/policies/${policyId}/tiers`);
  }
  getKpiDefinitions() {
    return request.get<any, ApiResponse<any[]>>('/admin/kpi-definitions');
  }
}

export default new AdminSettingsService();