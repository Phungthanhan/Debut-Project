// @/modules/lecturer/stores/lecturer.store.ts
import { defineStore } from "pinia";
import { lecturerService } from "@/modules/lecturer_profiles/services/Lecturer.service";

export const useLecturerStore = defineStore("lecturer", {
  state: () => ({
    profile: null as any,
    loading: false,
    error: null as string | null,
  }),

  getters: {
    // Logic màu Badge chuyển từ computed của Vue sang getter của Store
    badgeVariant: (state) => {
      if (!state.profile?.status) return "default";
      const map: Record<string, string> = {
        ACTIVE: "success",
        PENDING: "warning",
        SUSPENDED: "danger",
      };
      return map[state.profile.status.toUpperCase()] || "default";
    },

    // Logic text hiển thị trạng thái
    statusText: (state) => {
      if (!state.profile?.status) return "Chưa xác định";
      const map: Record<string, string> = {
        ACTIVE: "Đang hoạt động",
        PENDING: "Chờ duyệt",
        SUSPENDED: "Đang tạm khóa",
      };
      return map[state.profile.status.toUpperCase()] || state.profile.status;
    },
  },

  actions: {
    async fetchProfile() {
      this.loading = true;
      this.error = null;
      try {
        const res = await lecturerService.getProfile();

        // Xử lý chuẩn hóa dữ liệu
        let rawData = res.data || res;
        if (rawData.data) rawData = rawData.data;

        // Đảm bảo certificates luôn là mảng
        if (!Array.isArray(rawData.certificates)) {
          rawData.certificates = [];
        }

        this.profile = rawData;
      } catch (err) {
        console.error("Lỗi:", err);
        this.error = "Không thể tải hồ sơ.";
      } finally {
        this.loading = false;
      }
    },

    async updateProfile(payload: any) {
      await lecturerService.updateProfile(payload);
      // Sau khi update xong thì fetch lại data mới nhất
      await this.fetchProfile();
    },

    async uploadFile(file: File) {
      const formData = new FormData();
      formData.append("file", file);

      const res: any = await lecturerService.uploadFile(formData);
      // Xử lý logic lấy URL an toàn
      return res?.url || res?.data?.url;
    },
  },
});
