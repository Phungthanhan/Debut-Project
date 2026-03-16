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
  avatar: string;
  totalScore: number;
  leadType: LeadType;      // 🔥 Sử dụng Enum
  slaStatus: SlaStatus;    // 🔥 Sử dụng Enum
  version: number;
  tags: KanbanTag[];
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