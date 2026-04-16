import { defineStore } from "pinia";
import { InvitationService } from "../services/invitation.service";
import { ElMessage } from "element-plus";

export const useInvitationStore = defineStore("invitation", {
  state: () => ({
    invitations: [] as any[],
    loading: false,
    
    // State cho trang Accept Invitation (Public)
    tokenInfo: null as any, // Thông tin email/role khi validate token
    isTokenValid: false,
    verifyingToken: true,
  }),

  actions: {
    // --- ADMIN ACTIONS ---
    async fetchInvitations() {
      this.loading = true;
      try {
        const res: any = await InvitationService.getAll();
        this.invitations = res.result || [];
      } catch (error) {
        console.error(error);
        this.invitations = [];
      } finally {
        this.loading = false;
      }
    },

    async inviteUser(email: string, roleId: number) {
      try {
        await InvitationService.create({ email, roleId });
        ElMessage.success("Đã gửi lời mời thành công!");
        await this.fetchInvitations(); // Reload list
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi gửi lời mời");
        return false;
      }
    },

    async resendInvitation(id: number) {
      try {
        await InvitationService.resend(id);
        ElMessage.success("Đã gửi lại email kích hoạt");
      } catch (e: any) {
        ElMessage.error("Không thể gửi lại email");
      }
    },

    async deleteInvitation(id: number) {
      try {
        await InvitationService.delete(id);
        ElMessage.success("Đã hủy lời mời");
        // Xóa local luôn cho nhanh
        this.invitations = this.invitations.filter((i) => i.id !== id);
      } catch (e: any) {
        ElMessage.error("Lỗi khi hủy lời mời");
      }
    },

    // --- PUBLIC ACTIONS (Accept Invite Page) ---
    async validateInviteToken(token: string) {
      this.verifyingToken = true;
      this.isTokenValid = false;
      try {
        const res: any = await InvitationService.validateToken(token);
        if (res.result) {
            this.tokenInfo = res.result;
            this.isTokenValid = true;
        }
      } catch (e) {
        this.isTokenValid = false;
      } finally {
        this.verifyingToken = false;
      }
    },

    async acceptInvite(token: string, password: string) {
      try {
        await InvitationService.accept({ token, password });
        ElMessage.success("Kích hoạt tài khoản thành công! Đang chuyển hướng...");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi kích hoạt");
        return false;
      }
    },

    async acceptInviteGoogle(payload: any) {
      try {
        const res: any = await InvitationService.acceptGoogle(payload);
        // Lưu token đăng nhập luôn nếu BE trả về
        if (res.result?.token) {
            localStorage.setItem("token", res.result.token);
        }
        ElMessage.success("Liên kết Google thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi liên kết Google");
        return false;
      }
    }
  },
});