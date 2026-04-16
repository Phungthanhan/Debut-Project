import { defineStore } from "pinia";
import {
  ServicePackageService,
  type ServicePackage,
} from "../services/servicePackage.service";
import { ElMessage } from "element-plus";
import request from "@/shared/services/request";

// Re-export type để component dùng
export type { ServicePackage };

// Type mở rộng cho UI (có images string[])
export interface ServicePackageExtended extends ServicePackage {
  images?: string[];
}

export const useServicePackageStore = defineStore("servicePackage", {
  state: () => ({
    services: [] as ServicePackageExtended[],
    total: 0,
    loading: false,
    // Bộ lọc lưu trong store
    filters: {
      search: "",
      priceRange: "",
      studentSize: "",
      sortDir: "desc",
    },
  }),

  actions: {
    // 1. Lấy danh sách
    async fetchPackages(page: number, size: number) {
    this.loading = true;
    try {
      const params: any = {
        page,
        size,
        class_type_id: 1,
        // 🌟 THÊM DÒNG NÀY: Gửi đúng định dạng mà Backend mong đợi (ví dụ: createdAt,desc)
        sort: `createdAt,${this.filters.sortDir}` 
      };

      if (this.filters.search && this.filters.search.trim() !== "") {
        params.search = this.filters.search.trim();
      }

        if (this.filters.priceRange) {
          params.priceRange = this.filters.priceRange;
        }
        if (this.filters.studentSize) {
          params.studentSize = this.filters.studentSize;
        }

        const res: any = await ServicePackageService.getAll(params);
        if (res && res.result) {
          this.services = res.result.content || [];
          this.total = res.result.totalElements || 0;
        } else {
          this.services = [];
          this.total = 0;
        }
      } catch (error) {
        console.error(error);
        this.services = [];
      } finally {
        this.loading = false;
      }
    },

    // 2. Tạo mới
    async createPackage(data: ServicePackageExtended) {
      try {
        await ServicePackageService.create(data);
        ElMessage.success("Tạo gói dịch vụ thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi tạo mới");
        return false;
      }
    },

    // 3. Cập nhật
    async updatePackage(id: number, data: ServicePackageExtended) {
      try {
        await ServicePackageService.update(id, data);
        ElMessage.success("Cập nhật thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi cập nhật");
        return false;
      }
    },

    // 4. Kích hoạt / Ngừng kích hoạt (Status)
    async toggleStatus(id: number, isActive: boolean) {
      try {
        if (isActive) {
          await ServicePackageService.activate(id);
          ElMessage.success("Đã kích hoạt gói dịch vụ");
        } else {
          await ServicePackageService.deactivate(id);
          ElMessage.warning("Đã ngừng kích hoạt gói dịch vụ");
        }
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi thay đổi trạng thái");
        return false;
      }
    },

    // 5. Upload Ảnh (Dùng chung cho Form)
    async uploadImage(file: File) {
      const formData = new FormData();
      formData.append("file", file);
      // Thêm tên folder để ảnh Gói dịch vụ lưu gọn vào 1 chỗ trên Cloudinary
      formData.append("folder", "goalin/service_packages");

      try {
        const res: any = await request.post("/files/upload", formData, {
          headers: { "Content-Type": "multipart/form-data" },
        });

        // Hứng URL an toàn từ mọi cấu trúc Axios
        let cloudUrl = "";
        
        if (typeof res === 'string') {
          cloudUrl = res;
        } else if (res?.result) {
          cloudUrl = res.result;
        } else if (res?.data?.result) {
          cloudUrl = res.data.result;
        } else if (res?.url) {
          cloudUrl = res.url;
        } else if (res?.data?.url) {
          cloudUrl = res.data.url;
        } else if (typeof res?.data === 'string') {
          cloudUrl = res.data;
        } else if (res?.message && res.message.startsWith("http")) {
          cloudUrl = res.message;
        } else if (res?.data?.message && res.data.message.startsWith("http")) {
          cloudUrl = res.data.message;
        }

        if (!cloudUrl || !cloudUrl.startsWith("http")) {
            console.error("Lỗi trích xuất URL:", res);
            throw new Error("Không nhận được đường dẫn ảnh từ máy chủ");
        }

        return cloudUrl;
      } catch (e) {
        console.error("Upload error", e);
        ElMessage.error("Lỗi upload ảnh! Vui lòng thử lại.");
        return null;
      }
    },
  },
});
