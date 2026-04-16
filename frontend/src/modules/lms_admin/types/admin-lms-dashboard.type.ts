export interface AdminLmsDashboardStatsResponse {
  totalLearners: number;
  activeCourses: number;
  completionRate: number;
  totalBadgesAwarded: number;
  pendingGradingCount?: number;
  overdueLearnersCount?: number;
  topCourses?: {
    courseName: string;
    enrolledCount: number;
    passRate: number;
  }[];
}