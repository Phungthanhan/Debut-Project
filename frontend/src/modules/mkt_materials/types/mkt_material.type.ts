export enum MaterialType {
  BANNER = 'BANNER',
  VIDEO = 'VIDEO',
  DOCUMENT = 'DOCUMENT',
  SAMPLE_POST = 'SAMPLE_POST'
}

export enum MaterialStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE'
}

export interface MktMaterial {
  id: number;
  title: string;
  description: string;
  contentText: string;
  fileUrl: string;
  type: MaterialType;
  status: MaterialStatus;
  createdAt: string;
}

export interface CreateMktMaterialRequest {
  title: string;
  description?: string;
  contentText?: string;
  type: MaterialType;
}

// Giả định Response chuẩn của Backend trả về
export interface PagedResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}