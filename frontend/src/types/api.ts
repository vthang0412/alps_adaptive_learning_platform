export type RoleName = 'ADMIN' | 'STUDENT' | 'ADVISOR';
export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'LOCKED';
export type RiskLevel = 'LOW' | 'MEDIUM' | 'HIGH';
export type PriorityLevel = 'LOW' | 'MEDIUM' | 'HIGH';
export type PathStatus = 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
export type GoalStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';
export type ModelStage = 'STAGING' | 'PRODUCTION' | 'ARCHIVED';

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface UserProfileResponse {
  id: number;
  username: string;
  email: string;
  role: RoleName;
  status: UserStatus;
  studentId: number | null;
  advisorId: number | null;
  lastLoginAt: string | null;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserProfileResponse;
}

export interface UserResponse {
  id: number;
  username: string;
  email: string;
  role: RoleName;
  status: UserStatus;
  lastLoginAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface StudentResponse {
  id: number;
  userId: number;
  username: string;
  email: string;
  status: UserStatus;
  studentCode: string;
  fullName: string;
  major: string;
  enrollmentYear: number;
  phone: string | null;
  advisorId: number | null;
  advisorName: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AdvisorResponse {
  id: number;
  userId: number;
  username: string;
  email: string;
  status: UserStatus;
  advisorCode: string;
  fullName: string;
  department: string | null;
  phone: string | null;
  assignedStudentCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface CourseResponse {
  id: number;
  courseCode: string;
  courseName: string;
  credits: number;
  department: string | null;
  description: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface SemesterResponse {
  id: number;
  code: string;
  name: string;
  startDate: string;
  endDate: string;
  isCurrent: boolean;
  createdAt: string;
}

export interface AcademicRecordResponse {
  id: number;
  studentId: number;
  studentCode: string;
  courseId: number;
  courseCode: string;
  courseName: string;
  credits: number;
  semesterId: number;
  semesterCode: string;
  semesterName: string;
  score: number;
  gpa: number;
  attendanceRate: number;
  studyHours: number;
  assignmentCompletion: number;
  recordedAt: string;
  updatedAt: string;
}

export interface SemesterPerformanceDto {
  semesterId: number;
  semesterCode: string;
  semesterName: string;
  semesterGpa: number;
  averageScore: number;
  averageAttendanceRate: number;
  averageStudyHours: number;
  averageAssignmentCompletion: number;
  courseCount: number;
  totalCredits: number;
}

export interface WeakCourseDto {
  courseId: number;
  courseCode: string;
  courseName: string;
  semesterCode: string;
  score: number;
  gpa: number;
}

export interface StudentPerformanceResponse {
  studentId: number;
  studentCode: string;
  fullName: string;
  cumulativeGpa: number | null;
  averageScore: number | null;
  averageAttendanceRate: number | null;
  averageStudyHours: number | null;
  averageAssignmentCompletion: number | null;
  totalCredits: number;
  semesterTrends: SemesterPerformanceDto[];
  weakCourses: WeakCourseDto[];
  records: AcademicRecordResponse[];
}

export interface LearningActivityResponse {
  id: number;
  studentId: number;
  studentCode: string;
  loginCount: number;
  resourceViews: number;
  quizAttempts: number;
  activeMinutes: number;
  activityDate: string;
  createdAt: string;
  updatedAt: string;
}

export interface PredictionResponse {
  predictionId: number;
  studentId: number;
  predictionType: 'PREDICTION' | 'CLASSIFICATION' | 'CLUSTERING';
  predictedClass: string | null;
  riskLevel: RiskLevel | null;
  clusterId: number | null;
  clusterLabel: string | null;
  confidenceScore: number | null;
  modelVersion: string;
  explanations: string[] | null;
  predictedAt: string;
}

export interface LearningGoalResponse {
  id: number;
  learningPathId: number;
  title: string;
  description: string | null;
  targetSubject: string | null;
  recommendedActivity: string | null;
  reason: string | null;
  priority: PriorityLevel;
  dueDate: string | null;
  status: GoalStatus;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface LearningPathResponse {
  id: number;
  studentId: number;
  predictionId: number | null;
  title: string;
  description: string | null;
  targetSkillOrCourse: string | null;
  recommendedActivity: string | null;
  recommendationReason: string | null;
  priority: PriorityLevel;
  startDate: string | null;
  endDate: string | null;
  status: PathStatus;
  progressPercent: number;
  goals: LearningGoalResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface StudentLearningPathsResponse {
  studentId: number;
  learningPaths: LearningPathResponse[];
}

export interface GoalStatusUpdateResponse {
  goal: LearningGoalResponse;
  pathProgressPercent: number;
  pathStatus: PathStatus;
}

export interface StudentDashboardResponse {
  profile: StudentResponse;
  currentGpa: number | null;
  averageAttendanceRate: number | null;
  averageStudyHours: number | null;
  averageAssignmentCompletion: number | null;
  semesterTrends: SemesterPerformanceDto[];
  latestPrediction: PredictionResponse | null;
  latestClassification: PredictionResponse | null;
  latestClustering: PredictionResponse | null;
  weakCourses: WeakCourseDto[];
  activeLearningPaths: LearningPathResponse[];
  overallGoalProgressPercent: number;
  recentActivities: LearningActivityResponse[];
  predictionHistory: PredictionResponse[];
}

export interface HighRiskStudentSummary {
  studentId: number;
  studentCode: string;
  fullName: string;
  major: string;
  cumulativeGpa: number | null;
  predictedClass: string | null;
  riskLevel: RiskLevel | null;
  predictedAt: string | null;
}

export interface CohortSemesterTrend {
  semesterCode: string;
  semesterName: string;
  averageGpa: number;
  studentCount: number;
}

export interface AdvisorDashboardResponse {
  advisorId: number;
  advisorCode: string;
  advisorName: string;
  totalAssignedStudents: number;
  classificationDistribution: Record<string, number>;
  riskDistribution: Record<string, number>;
  highRiskStudents: HighRiskStudentSummary[];
  semesterTrends: CohortSemesterTrend[];
}

export interface AiHealthResponse {
  status: string;
  service: string;
  detail: string | null;
  raw: Record<string, unknown> | null;
}

export interface ModelVersionResponse {
  id: number;
  modelName: string;
  algorithm: string;
  version: string;
  stage: ModelStage;
  metricsJson: string | null;
  isActive: boolean;
  registeredAt: string;
}

export interface AdminDashboardResponse {
  totalUsers: number;
  usersByRole: Record<string, number>;
  usersByStatus: Record<string, number>;
  totalStudents: number;
  totalAdvisors: number;
  totalCourses: number;
  totalAcademicRecords: number;
  totalPredictions: number;
  backendStatus: string;
  aiServiceHealth: AiHealthResponse;
  activeModels: ModelVersionResponse[];
}

export interface AuditLogResponse {
  id: number;
  actorUserId: number | null;
  actorUsername: string | null;
  action: string;
  entityType: string;
  entityId: string | null;
  oldValueJson: string | null;
  newValueJson: string | null;
  ipAddress: string | null;
  createdAt: string;
}
