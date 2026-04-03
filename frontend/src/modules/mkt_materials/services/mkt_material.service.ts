import request from '@/shared/services/request';
import type { CreateMktMaterialRequest, MktMaterial, PagedResult } from '../types/mkt_material.type';

export const MktMaterialService = {
  // 1. Lấy danh sách cho CTV (Bị chặn 403 nếu chưa tốt nghiệp)
  getAffiliateMaterials(page: number, size: number, type?: string) {
    return request.get<any, { code: number; result: PagedResult<MktMaterial> }>('/affiliates/mkt-materials', {
      params: { page, size, type }
    });
  },

  // 2. Lấy danh sách cho Admin (Có search)
  getAdminMaterials(page: number, size: number, search?: string) {
    return request.get<any, { code: number; result: PagedResult<MktMaterial> }>('/admin/mkt-materials', {
      params: { page, size, search }
    });
  },

  // 3. Admin Upload File & Data
 createMaterial(data: CreateMktMaterialRequest, file: File | null) {
    const formData = new FormData();
    
    // 1. Bọc object data thành Blob JSON để Spring Boot @RequestPart hiểu được
    formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    
    // 2. Thêm file (Hỗ trợ JPG, PNG, PDF, MP4...)
    if (file) {
      formData.append('file', file);
    }

    // 3. Gọi API với thủ thuật ép Axios tự tạo Multipart + Boundary
    return request.post<any, { code: number; result: MktMaterial }>('/admin/mkt-materials', formData, {
      headers: {
        // Ghi đè cái application/json của hệ thống
        'Content-Type': 'multipart/form-data' 
      },
      // Đảm bảo Axios bóc tách FormData chính xác
      transformRequest: [function (data, headers) {
        // Xóa header cứng để trình duyệt tự động thêm boundary
        delete headers['Content-Type'];
        return data;
      }]
    });
  },

  // 4. Admin Bật/Tắt trạng thái
  toggleStatus(id: number) {
    return request.patch<any, { code: number; message: string }>(`/admin/mkt-materials/${id}/toggle-status`);
  },
  getMaterialDetails(id: number) {
    return request.get<any, { code: number; result: MktMaterial }>(`/affiliates/mkt-materials/${id}/details`);
  },
};