// frontend/src/modules/crm/models/crm-adaptive.model.ts

export interface RadarScores {
  D: number;
  I: number;
  S: number;
  C: number;
}

export interface DiscSuggestion {
  tone: string;
  dos: string[];
  donts: string[];
}

export interface DiscSuggestionResponse {
  hasDiscResult: boolean;
  discType: string;
  radarScores: RadarScores;
  suggestion: DiscSuggestion;
}

export interface AdaptiveEmailPreview {
  appliedDiscType: string;
  previewSubject: string;
  previewContent: string;
}

export interface SendEmailPayload {
  templateId: number;
  customSubject?: string;
  customContent?: string;
}

export interface CrmTemplate {
    id: number;
    name: string;
}

export interface CrmActivity {
    id: number;
    activityType: string;
    content: string;
    createdAt: string;
}