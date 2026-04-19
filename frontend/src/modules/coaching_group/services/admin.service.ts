import request from '@/shared/services/request';

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}
export interface TagResponse {
  id: number;
  tagKey: string;
  tagName: string;
  isSystem: boolean;
}

export interface BlueprintResponse {
  id: number;
  name: string;
  isActive: boolean; // 🔥 MỚI THÊM
  matchingTags?: string[];
  description?: string;
  durationMinutes?: number;
  surveyId?: number;
  matchingRule?: string; // 🔥 Thêm dòng này
}

export interface PathwaySessionDto {
  sessionIndex: number;
  blueprintId: number;
}
export interface PathwayDetailResponse {
  id: number;
  name: string;
  targetAgeGroup: string;
  price: number;
  totalSessions: number;
  minStudents: number;
  maxStudents: number;
  isActive: boolean;
  sessions: PathwaySessionDto[];
}
// THAY THẾ TYPE CŨ BẰNG INTERFACE MỚI NÀY
export interface PoolHeatmapResponse {
  time_slot: string;
  tag_key: string;
  waiting_count: number;
  target_type?: string;
  pathway_name?: string;
  session_index?: number;
  has_overdue?: boolean;
}

export interface AdminWithdrawalResponse {
  withdraw_id: number;
  user_id: number;
  full_name: string; // Thêm fullName
  amount: number;
  bank_name: string;
  account_number: string;
  account_name: string; // Thêm accountName
  status: string;
  created_at: string;
  admin_note: string; // Thêm adminNote
  fraud_flags?: string[]; // Sửa tên biến này
}

// THÊM MỚI: Interface cho Survey
export interface SurveyResponse {
  id: number;
  title: string;
  description?: string;
  isActive: boolean;
  isDeleted?: boolean; // THÊM CÁI NÀY
  createdAt: string;
}
export interface CoachingClassResponse {
  id: number;
  title: string;
  blueprintId: number;
  instructorId?: number;
  instructorName?: string;
  capacity: number;
  enrolledCount: number;
  startDate?: string;
  status: string; // DRAFT, OPEN, IN_PROGRESS, COMPLETED, CANCELLED
}

class AdminService {
  // 1. Tags
  getAllTags() { return request.get<any, ApiResponse<TagResponse[]>>('/admin/tags'); }
  createTag(data: { tagKey: string, tagName: string, isSystem: boolean }) {
    return request.post<any, ApiResponse<TagResponse>>('/admin/tags', data);
  }
  deleteTag(id: number) { return request.delete<any, ApiResponse<boolean>>(`/admin/tags/${id}`); }
  // 2. Blueprints
  getAllBlueprints() { return request.get<any, ApiResponse<BlueprintResponse[]>>('/admin/blueprints'); }
  createBlueprint(data: { name: string, description?: string,durationMinutes: number, surveyId?: number, matchingTags: string[], matchingRule: string }) { // Thêm matchingRule
    return request.post<any, ApiResponse<BlueprintResponse>>('/admin/blueprints', data);
  }
  // 3. Pathways
  getAllPathways() { return request.get<any, ApiResponse<PathwayDetailResponse[]>>('/admin/pathways'); }
  getPathwayDetail(id: number) { return request.get<any, ApiResponse<PathwayDetailResponse>>(`/admin/pathways/${id}`); }
  createPathway(data: { name: string, targetAgeGroup: string, price: number, totalSessions: number, minStudents: number, maxStudents: number, sessions: PathwaySessionDto[] }) {
    return request.post<any, ApiResponse<PathwayDetailResponse>>('/admin/pathways', data);
  }
  // ==========================================
  // 4. SURVEYS & RULES
  // ==========================================
  // Cấu hình luật rẽ nhánh (Dành cho SurveyRuleEnginePage)
  // Đã cập nhật optionId thành string
  configureSurveyRules(surveyId: number, data: { rules: { questionId: number, optionId: string, assignTagId: number }[] }) {
    return request.post<any, ApiResponse<boolean>>(`/admin/coaching-surveys/${surveyId}/rules`, data);
  }
  getAllSurveys() {
    return request.get<any, ApiResponse<SurveyResponse[]>>('/admin/coaching-surveys');
  }
  getSurveyDetail(id: number) {
    return request.get<any, ApiResponse<any>>(`/admin/coaching-surveys/${id}`);
  }
  createFullSurvey(data: any) {
    return request.post<any, ApiResponse<boolean>>('/admin/coaching-surveys/full', data);
  }
  deleteSurvey(id: number) {
    return request.delete<any, ApiResponse<boolean>>(`/admin/coaching-surveys/${id}`);
  }
  // Cập nhật Khảo sát
  updateFullSurvey(id: number, data: any) {
    return request.put<any, ApiResponse<boolean>>(`/admin/coaching-surveys/${id}/full`, data);
  }
  // 5. Pool & Class Launcher
  getPoolHeatmap() { 
      return request.get<any, ApiResponse<PoolHeatmapResponse[]>>('/admin/pool/deepdive-heatmap'); 
  }
  openClass(data: { blueprintId: number, timeSlot: string, coachId: number | null, maxSize: number }) {
    return request.post<any, ApiResponse<any>>('/admin/coaching-group/classes', data);
  }
  approveDraftClass(classId: number, data: { coachId: number, timeSlot: string }) {
    return request.put<any, ApiResponse<any>>(`/admin/coaching-group/classes/${classId}/approve-draft`, data);
  }
  removeStudentFromClass(classId: number, studentId: number) {
    return request.delete<any, ApiResponse<any>>(`/admin/coaching-group/classes/${classId}/students/${studentId}`);
  }
  // 6. Finance
  getWithdrawals(status?: string) { return request.get<any, ApiResponse<AdminWithdrawalResponse[]>>('/admin/wallet/withdrawals', { params: { status } }); }
  approveWithdrawal(id: number, data: { txCode: string, note: string }) { return request.put<any, ApiResponse<boolean>>(`/admin/wallet/withdrawals/${id}/approve`, data); }
  approveByManager(id: number, data: { txCode: string, note: string }) { 
    return request.put<any, ApiResponse<boolean>>(`/admin/wallet/withdrawals/${id}/manager-approve`, data); 
  }
  rejectWithdrawal(id: number, data: { reason: string }) { return request.put<any, ApiResponse<boolean>>(`/admin/wallet/withdrawals/${id}/reject`, data); }
  // 7. Cron Jobs
  private getCronHeaders() { return { headers: { 'X-Cron-Secret': 'MY_SUPER_SECRET_CRON_KEY_2026' } }; }
  runMatchJob() { return request.post<any, ApiResponse<any>>('/jobs/match-classes', {}, this.getCronHeaders()); }
  runDeadlineCheckJob() { return request.post<any, ApiResponse<any>>('/jobs/deadline-check', {}, this.getCronHeaders()); }
  runFallbackJob() { return request.post<any, ApiResponse<any>>('/jobs/fallback-logic', {}, this.getCronHeaders()); }
  getDraftClasses() {
    return request.get<any, ApiResponse<any[]>>('/admin/coaching-group/classes', { params: { status: 'DRAFT' } });
  }
  // 🔥 MỚI: Các API cho trang Quản lý Lớp
  getCoachingClasses(params?: { status?: string }) {
    return request.get<any, ApiResponse<CoachingClassResponse[]>>('/admin/coaching-group/classes', { params });
  }
  createManualClass(data: { title: string, blueprintId: number, coachId: number, capacity: number, timeSlot: string }) {
    return request.post<any, ApiResponse<boolean>>('/admin/coaching-group/classes/manual', data);
  }
  updateCoachingClass(classId: number, data: { title: string, coachId: number, capacity: number, timeSlot: string, status: string }) {
    return request.put<any, ApiResponse<boolean>>(`/admin/coaching-group/classes/${classId}`, data);
  }
  cancelCoachingClass(classId: number) {
    return request.delete<any, ApiResponse<boolean>>(`/admin/coaching-group/classes/${classId}`);
  }
  getStudentsInClass(classId: number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/coaching-group/classes/${classId}/students`);
  }
  getAvailableCoaches() {
    return request.get<any, ApiResponse<any[]>>('/admin/coaching-group/instructors');
  }
  getAvailableStudentsForClass(classId: number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/coaching-group/classes/${classId}/available-students`);
  }
  addStudentToClass(classId: number, studentId: number) {
    return request.post<any, ApiResponse<boolean>>(`/admin/coaching-group/classes/${classId}/students/${studentId}`);
  }
  getStudentsInHeatmapCell(tagKey: string, pathwayName: string, sessionIndex: number) {
    return request.get<any, ApiResponse<any[]>>('/admin/pool/deepdive-heatmap/students', {
      params: { tagKey, pathwayName, sessionIndex }
    });
  }
  // Tìm kiếm Operator
  searchCoachingOperators(keyword: string) {
    return request.get<any, ApiResponse<any[]>>('/admin/coaching-group/classes/operators/search', {
      params: { keyword }
    });
  }
  // Lấy Audit Log của Lớp
  getClassLogs(classId: number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/coaching-group/classes/${classId}/logs`);
  }
  // Thêm API thống kê
  getClassStatistics() {
    return request.get<any, ApiResponse<any>>('/admin/coaching-group/classes/statistics');
  }
  createDraftClassFromPool(data: {
    targetType: string, tagKey: string, timeSlot: string, startTime: string, coachId: number | null, studentIds: number[]
  }) {
    return request.post<any, ApiResponse<boolean>>('/admin/pool/create-draft-class', data);
  }

  searchPoolStudents(keyword: string, targetType?: string) {
    return request.get<any, ApiResponse<any[]>>('/admin/pool/search', {
      params: { keyword, targetType }
    });
  }

  // --- BLUEPRINT API ---
  updateBlueprint(id: number, data: { name: string, description?: string, durationMinutes: number, surveyId?: number, matchingTags: string[], matchingRule: string }) { // Thêm matchingRule
    return request.put<any, ApiResponse<BlueprintResponse>>(`/admin/blueprints/${id}`, data);
  }
  toggleBlueprintStatus(id: number) {
    return request.patch<any, ApiResponse<boolean>>(`/admin/blueprints/${id}/toggle-status`);
  }

  // --- PATHWAY API ---
  updatePathway(id: number, data: { name: string, targetAgeGroup: string, minStudents: number, maxStudents: number }) {
    return request.put<any, ApiResponse<PathwayDetailResponse>>(`/admin/pathways/${id}`, data);
  }
  togglePathwayStatus(id: number) {
    return request.patch<any, ApiResponse<boolean>>(`/admin/pathways/${id}/toggle-status`);
  }
  // --- REFUND RULES API ---
  getRefundRules() {
    return request.get<any, ApiResponse<any[]>>('/admin/refund-rules');
  }
  updateRefundRule(id: number, data: { feePercentage: number, description: string }) {
    return request.put<any, ApiResponse<any>>(`/admin/refund-rules/${id}`, data);
  }
  toggleRefundRuleStatus(id: number) {
    return request.patch<any, ApiResponse<boolean>>(`/admin/refund-rules/${id}/toggle-status`);
  }

  fetchUserWalletHistory(userId : number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/wallet/users/${userId}/history`);
  }

  // 🔥 BỔ SUNG: API Xuất file Excel đối soát
  exportWithdrawals(start: string, end: string) {
    return request.get('/admin/wallet/withdrawals/export', {
      params: { start, end },
      responseType: 'blob', // Bắt buộc phải có để xử lý file nhị phân
    });
  }
  // Trong class AdminService
  getAdminWalletLogs(params: { page: number, size: number, keyword?: string, action?: string }) {
    return request.get<any, ApiResponse<any>>('/admin/wallet/logs', { params });
  }
  // --- BỔ SUNG: API KÉO THẢ HỌC VIÊN ---
  moveStudent(data: { userId: number, fromPoolId?: number, toClassId: number, note: string }) {
    return request.post<any, ApiResponse<boolean>>('/admin/pool/move-student', data);
  }
  // File: frontend/src/modules/coaching_group/services/admin.service.ts

  // Thêm vào phần 7. Cron Jobs
  runSplitClassJob() { 
    return request.post<any, ApiResponse<any>>('/jobs/split-classes', {}, this.getCronHeaders()); 
  }

  // Thêm vào phần API: TẠO LỚP NHÁP & KÉO THẢ
  returnStudentToPool(studentId: number, classId: number) {
    return request.post<any, ApiResponse<boolean>>('/admin/pool/return-to-pool', null, {
      params: { studentId, classId }
    });
  }

  // Thêm vào vùng khai báo API Lớp Nháp
  deleteDraftClass(classId: number) {
    return request.delete<any, ApiResponse<boolean>>(`/admin/pool/draft-class/${classId}`);
  }

  createEmptyDraftClass(data: { blueprintId: number, title: string, timeSlot: string, capacity: number, startTime: string | null, coachId: number | null }) {
    return request.post<any, ApiResponse<boolean>>('/admin/pool/empty-draft', data);
  }

  getScheduleHeatmap(pathwayId?: number) {
    return request.get<any, ApiResponse<any>>(`/admin/pool/kickoff-heatmap`, { params: { pathwayId } }); 
  }
  
  getStudentsBySchedule(dayOfWeek: string, timeSlot: string, pathwayId?: number) {
    return request.get<any, ApiResponse<any>>('/admin/pool/kickoff-heatmap/students', {
      params: { dayOfWeek, timeSlot, pathwayId }
    });
  }

  // Gọi Smart Booking gợi ý giảng viên
  suggestCoachForDraft(startTime: string, durationMinutes: number) {
    return request.get<any, ApiResponse<any>>('/admin/pool/smart-booking/suggest-coach', {
      params: { startTime, durationMinutes }
    });
  }

  // Trong class AdminService, thêm hàm này:
  getSurveyAnalytics(surveyId: number) {
    return request.get<any, ApiResponse<any>>(`/admin/coaching-surveys/${surveyId}/analytics`);
  }
}
export default new AdminService();