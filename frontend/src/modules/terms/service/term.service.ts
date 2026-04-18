import request from "@/shared/services/request";

export class TermService {
  // 1. Dành cho Admin
  static async getAdminTerms(type: string) {
    return request.get(`/terms/admin?type=${type}`);
  }

  static async createTerm(payload: any) {
    return request.post("/terms/admin", payload);
  }

  // 2. Dành cho Học viên / System Guard (Sẽ dùng ở các bước sau)
  static async getActiveTerm(type: string, referenceId?: number | null) {
    let url = `/terms/active?type=${type}`;
    if (referenceId) url += `&referenceId=${referenceId}`;
    return request.get(url);
  }

  static async checkAcceptance(type: string, referenceId?: number | null) {
    let url = `/terms/check-acceptance?type=${type}`;
    if (referenceId) url += `&referenceId=${referenceId}`;
    return request.get(url);
  }

  static async acceptTerm(termId: number) {
    return request.post(`/terms/${termId}/accept`);
  }
  static async getSuggestions(type: string, keyword: string) {
  return request.get(`/admin/classes/search-suggestion`, {
    params: { type, keyword }
  });
}
}