// @/modules/lecturer/stores/lecturer.store.ts
import { defineStore } from "pinia";
import { uploadService } from "@/modules/Profiles_roles/services/upload.service";

export const useLecturerStore = defineStore("lecturer", {
  state: () => ({
    profile: null as any,
    loading: false,
    error: null as string | null,
  }),

  getters: {
    badgeVariant: (state) => {
      if (!state.profile?.status) return "default";
      const map: Record<string, string> = {
        ACTIVE: "success",
        PENDING: "warning",
        REJECTED: "danger",
        SUSPENDED: "danger",
      };
      return map[state.profile.status.toUpperCase()] || "default";
    },

    statusText: (state) => {
      if (!state.profile?.status) return "Chưa xác định";
      const map: Record<string, string> = {
        ACTIVE: "Đang hoạt động",
        PENDING: "Đang chờ duyệt",
        REJECTED: "Hồ sơ bị từ chối",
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
        const res = await uploadService.getProfile();

        let rawData = res.data || res;
        if (rawData.data) rawData = rawData.data;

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
      await uploadService.updateProfile(payload);
      await this.fetchProfile();
    },

    async uploadFile(file: File) {
      const formData = new FormData();
      formData.append("file", file);
      formData.append("folder", "lecturer_profiles");

      try {
        const res: any = await uploadService.uploadFile(formData);

        console.log("Dữ liệu BE trả về sau khi up ảnh:", res);

        let cloudUrl = "";

        if (typeof res === "string") {
          cloudUrl = res;
        } else if (res?.result) {
          cloudUrl = res.result;
        } else if (res?.data?.result) {
          cloudUrl = res.data.result;
        } else if (res?.url) {
          cloudUrl = res.url;
        } else if (res?.data?.url) {
          cloudUrl = res.data.url;
        } else if (typeof res?.data === "string") {
          cloudUrl = res.data;
        } else if (res?.message && res.message.startsWith("http")) {
          cloudUrl = res.message;
        } else if (res?.data?.message && res.data.message.startsWith("http")) {
          cloudUrl = res.data.message;
        }

        if (!cloudUrl || !cloudUrl.startsWith("http")) {
          console.error("Cấu trúc res không hợp lệ:", res);
          throw new Error("Không nhận được URL ảnh từ máy chủ");
        }

        return cloudUrl;
      } catch (error) {
        console.error("Lỗi upload ảnh:", error);
        throw error;
      }
    },
  },
});
