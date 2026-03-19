// 1. Khai báo Enums đồng bộ với Backend
export enum LeadStage {
  NEW = 'NEW',
  CONTACTING = 'CONTACTING',
  CONSIDERING = 'CONSIDERING',
  WON = 'WON',
  LOST = 'LOST'
}

export enum LeadType {
  HOT = 'HOT',
  WARM = 'WARM',
  COLD = 'COLD'
}

export enum SlaStatus {
  NORMAL = 'NORMAL',
  WARNING = 'WARNING',
  VIOLATED = 'VIOLATED'
}

// 2. Khai báo Interfaces
export interface KanbanTag {
  id: number;
  name: string;
  color: string;
}

export interface KanbanCard {
  id: number;
  studentName: string;
  avatar?: string;
  phone?: string;
  email?: string;
  totalScore: number;
  leadType: LeadType; // HOT, WARM, COLD
  slaStatus: SlaStatus; // NORMAL, WARNING, VIOLATED
  slaDeadline?: string; // ISO string, ví dụ: "2026-03-18T15:30:00Z"
  version?: number;
  tags: { id: number; name: string; color: string }[];
  isFlashing?: boolean; // 🔥 Thuộc tính tạm cho hiệu ứng flash
}
export interface KanbanStage {
  code: LeadStage | string; 
  name: string;
  totalCards: number;
  nextCursor: string | null;
  cards: KanbanCard[];
  isLoadingMore?: boolean;
}

export interface KanbanBoardData {
  stages: KanbanStage[];
}