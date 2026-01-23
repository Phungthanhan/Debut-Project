import request from '@/shared/services/request';

// --- Types ---
export enum DiscStatus {
  DRAFT = 'draft',
  PUBLISHED = 'published',
  DEPRECATED = 'deprecated'
}

export enum DiscAccessLevel {
  OPEN = 'open',
  INTERNAL = 'internal',
  PRIVATE_LINK = 'private_link'
}

export interface DiscTemplate {
  id: number;
  code: string;
  title: string;
  version: number;
  status: DiscStatus;
  accessLevel: DiscAccessLevel;
  price: number;
  updatedAt: string;
}

export interface DiscTemplateFilter {
  page: number;
  limit: number;
  keyword?: string;
  status?: DiscStatus;
  accessLevel?: DiscAccessLevel;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface PageResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
}

// --- Service Class ---
class DiscService {
  // 1.5. Lấy danh sách (Filter)
  getTemplates(params: DiscTemplateFilter) {
    return request.get<any, ApiResponse<PageResult<DiscTemplate>>>('/admin/disc/templates', { 
      params 
    });
  }

  // [BỔ SUNG HÀM NAY] - API 1.6: Lấy chi tiết Template
  getTemplateDetail(id: number) {
    return request.get<any, ApiResponse<DiscTemplate>>(`/admin/disc/templates/${id}`);
  }

  // 1.3. Clone Template
  cloneTemplate(id: number) {
    return request.post<any, ApiResponse<any>>(`/admin/disc/templates/${id}/clone`);
  }

  // 1.4. Cập nhật trạng thái
  updateStatus(id: number, status: DiscStatus) {
    return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${id}/status`, { 
      status 
    });
  }
}

export default new DiscService();