import request from '@/shared/services/request';

export const InvitationService = {
  // --- ADMIN API ---
  getAll() {
    // Giả sử bạn đã viết API get list
    return request.get('/admin/staff-invitations');
  },
  
  create(data: { email: string; roleId: number }) {
    return request.post('/admin/staff-invitations', data);
  },
  
  resend(id: number) {
    return request.post(`/admin/staff-invitations/${id}/resend`);
  },
  
  delete(id: number) {
    return request.delete(`/admin/staff-invitations/${id}`);
  },

  // --- PUBLIC API ---
  validateToken(token: string) {
    return request.get(`/invitations/validate?token=${token}`);
  },
  
  accept(data: { token: string; password: string }) {
    return request.post('/invitations/accept', data);
  },
  acceptGoogle(data: any) {
    return request.post('/invitations/accept-google', data);
}
  
};