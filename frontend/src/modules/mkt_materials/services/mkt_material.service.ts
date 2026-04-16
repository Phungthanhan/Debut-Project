// frontend/src/modules/lms_admin/services/mkt_material.service.ts
import request from '@/shared/services/request';
import type { CreateMktMaterialRequest, MktMaterial, PagedResult } from '../types/mkt_material.type';

export const MktMaterialService = {
  getAffiliateMaterials(page: number, size: number, type?: string) {
    return request.get<any, { code: number; result: PagedResult<MktMaterial> }>('/affiliates/mkt-materials', {
      params: { page, size, type }
    });
  },

  getAdminMaterials(page: number, size: number, search?: string) {
    return request.get<any, { code: number; result: PagedResult<MktMaterial> }>('/admin/mkt-materials', {
      params: { page, size, search }
    });
  },

  createMaterial(data: any, file: File | null) {
    const formData = new FormData();
    formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (file) {
      formData.append('file', file);
    }

    // 🔥 CHỈ CẦN TRUYỀN formData, ĐỂ AXIOS TỰ ĐỘNG XỬ LÝ HEADERS BÊN DƯỚI
    return request.post<any, { code: number; result: MktMaterial }>('/admin/mkt-materials', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },
  updateMaterial(id: number, data: any, file: File | null) {
    const formData = new FormData();
    formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (file) {
      formData.append('file', file);
    }

    // 🔥 TƯƠNG TỰ VỚI HÀM UPDATE
    return request.put<any, { code: number; result: MktMaterial }>(`/admin/mkt-materials/${id}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  toggleStatus(id: number) {
    return request.patch<any, { code: number; message: string }>(`/admin/mkt-materials/${id}/toggle-status`);
  },

  getMaterialDetails(id: number) {
    return request.get<any, { code: number; result: MktMaterial }>(`/affiliates/mkt-materials/${id}/details`);
  },

  deleteMaterial(id: number) {
    return request.delete(`/admin/mkt-materials/${id}`);
  },
};