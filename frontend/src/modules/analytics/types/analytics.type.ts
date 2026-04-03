export interface CourseMetrics {
  courseId: number;
  courseTitle: string;
  isMandatory: boolean;
  totalActiveUsers: number;
  totalCompleted: number;
}

export interface UserAlert {
  userId: number;
  email: string;
  failedAttempts: number;
}

export interface DashboardOverview {
  courseMetrics: CourseMetrics[];
  atRiskUsers: UserAlert[];
}