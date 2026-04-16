import request from "@/shared/services/request"; // Đảm bảo đường dẫn import đúng

export const InvitationService = {
  // --- ADMIN API ---
  getAll() {
    return request.get("/admin/staff-invitations");
  },

  create(data: { email: string; roleId: number }) {
    return request.post("/admin/staff-invitations", data);
  },

  resend(id: number) {
    return request.post(`/admin/staff-invitations/${id}/resend`);
  },

  delete(id: number) {
    return request.delete(`/admin/staff-invitations/${id}`);
  },

  // --- PUBLIC API ---

  validateToken(token: string) {
    return request.get("/invitations/validate", {
      params: { token },
    });
  },

  /**
   * Chấp nhận lời mời và tạo mật khẩu
   */
  accept(data: { token: string; password: string }) {
    return request.post("/invitations/accept", data);
  },

  acceptGoogle(data: any) {
    return request.post("/invitations/accept-google", data);
  },
};
