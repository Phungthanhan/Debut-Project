import request from "@/shared/services/request"; // Hoặc đường dẫn request của bạn

export interface ServicePackage {
  id?: number;
  code: string;
  name: string;
  description: string;
  classTypeId: number;
  defaultPrice: number;
  targetStudentCount: number;
  minStudentCount: number;
  isPublic: boolean;
  isActive?: boolean;
  classType?: any;
  feedbackFormId?: number | null; 
}

export const ServicePackageService = {
  getAll(params: any & { page: number; size: number; search: string; priceRange: string; studentSize: string; }) {
    return request.get("/admin/service-packages", { params });
  },
  create(data: ServicePackage) {
    return request.post("/admin/service-packages", data);
  },
  update(id: number, data: ServicePackage) {
    return request.put(`/admin/service-packages/${id}`, data);
  },
  getDetail(id: number) {
    return request.get(`/admin/service-packages/${id}`);
  },
  activate(id: number) {
    return request.patch(`/admin/service-packages/${id}/activate`);
  },
  deactivate(id: number) {
    return request.patch(`/admin/service-packages/${id}/deactivate`);
  },
};