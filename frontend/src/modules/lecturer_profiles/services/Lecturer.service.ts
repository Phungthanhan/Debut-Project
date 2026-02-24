// @/modules/lecturer/services/lecturer.service.ts
import request from "@/shared/services/request";

export const lecturerService = {
  // Lấy thông tin hồ sơ
  getProfile() {
    return request.get("/lecturer/profile");
  },

  // Cập nhật thông tin hồ sơ
  updateProfile(payload: any) {
    return request.put("/lecturer/profile", payload);
  },

  // Upload file (Avatar hoặc CV)
  uploadFile(formData: FormData) {
    return request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },
};
