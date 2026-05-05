import request from "@/shared/services/request";

export class TermService {
  // 1. Dành cho Admin
  static async getAdminTerms(type: string) {
    return request.get(`/terms/admin?type=${type}`);
  }

  static async createTerm(payload: any) {
    return request.post("/terms/admin", payload);
  }

  static async activateTerm(termId: number) {
    return request.put(`/terms/admin/${termId}/activate`);
  }

  // 2. Dành cho Học viên / System Guard
  static async getActiveTerm(type: string) {
    return request.get(`/terms/active?type=${type}`);
  }

  static async checkAcceptance(type: string) {
    return request.get(`/terms/check-acceptance?type=${type}`);
  }

  static async acceptTerm(termId: number) {
    return request.post(`/terms/${termId}/accept`);
  }
}