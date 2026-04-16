export interface EssayAnswerDetail {
  questionId: number;
  questionContent: string;
  sampleAnswer: string;
  studentAnswer: string;
}

export interface GradingDetailResponse {
  attemptId: number;
  userId: number;
  userName: string;
  quizTitle: string;
  objectiveScore: number;
  attemptedAt: string;
  essayAnswers: EssayAnswerDetail[];
}

export interface PendingAttempt {
  id: number;
  userId: number;
  quizId: number;
  objectiveScore: number;
  status: string;
  attemptedAt: string;
}