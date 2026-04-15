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

  // SỬA LẠI: Create Material
  createMaterial(data: any, file: File | null) {
    const formData = new FormData();
    formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (file) formData.append('file', file);

    return request.post<any, { code: number; result: MktMaterial }>('/admin/mkt-materials', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      transformRequest: [(d, headers) => { delete headers['Content-Type']; return d; }]
    });
  },

  // SỬA LẠI: Update Material (Dùng chung kỹ thuật Blob với Create)
  updateMaterial(id: number, data: any, file: File | null) {
    const formData = new FormData();
    formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (file) formData.append('file', file);

    return request.put<any, { code: number; result: MktMaterial }>(`/admin/mkt-materials/${id}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      transformRequest: [(d, headers) => { delete headers['Content-Type']; return d; }]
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