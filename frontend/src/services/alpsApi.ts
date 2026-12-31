import { apiClient } from './apiClient';
import type {
  AcademicRecordResponse,
  AdminDashboardResponse,
  AdvisorDashboardResponse,
  AdvisorResponse,
  AuditLogResponse,
  CourseResponse,
  GoalStatus,
  GoalStatusUpdateResponse,
  LearningActivityResponse,
  LearningPathResponse,
  LoginResponse,
  ModelStage,
  ModelVersionResponse,
  PageResponse,
  PathStatus,
  PredictionResponse,
  PriorityLevel,
  RiskLevel,
  RoleName,
  SemesterResponse,
  StudentDashboardResponse,
  StudentLearningPathsResponse,
  StudentPerformanceResponse,
  StudentResponse,
  UserProfileResponse,
  UserResponse,
  UserStatus,
} from '../types/api';

export const alpsApi = {
  // Auth
  async login(identifier: string, password: string): Promise<LoginResponse> {
    const { data } = await apiClient.post<LoginResponse>('/auth/login', { identifier, password });
    return data;
  },
  async logout(): Promise<void> {
    await apiClient.post('/auth/logout');
  },
  async getMe(): Promise<UserProfileResponse> {
    const { data } = await apiClient.get<UserProfileResponse>('/auth/me');
    return data;
  },

  // Dashboards
  async getStudentDashboard(studentId?: number): Promise<StudentDashboardResponse> {
    const url = studentId ? `/students/${studentId}/dashboard` : '/students/me/dashboard';
    const { data } = await apiClient.get<StudentDashboardResponse>(url);
    return data;
  },
  async getAdvisorDashboard(advisorId?: number): Promise<AdvisorDashboardResponse> {
    const { data } = await apiClient.get<AdvisorDashboardResponse>('/advisors/dashboard', {
      params: advisorId ? { advisorId } : undefined,
    });
    return data;
  },
  async getAdminDashboard(): Promise<AdminDashboardResponse> {
    const { data } = await apiClient.get<AdminDashboardResponse>('/admin/dashboard');
    return data;
  },

  // Students
  async listStudents(params?: {
    q?: string;
    major?: string;
    enrollmentYear?: number;
    advisorId?: number;
    riskLevel?: RiskLevel;
    page?: number;
    size?: number;
  }): Promise<PageResponse<StudentResponse>> {
    const { data } = await apiClient.get<PageResponse<StudentResponse>>('/students', { params });
    return data;
  },
  async createStudent(payload: {
    username: string;
    email: string;
    password: string;
    studentCode: string;
    fullName: string;
    major: string;
    enrollmentYear: number;
    phone?: string;
    advisorId?: number;
  }): Promise<StudentResponse> {
    const { data } = await apiClient.post<StudentResponse>('/students', payload);
    return data;
  },
  async updateStudentProfile(studentId: number, payload: { fullName: string; phone?: string }): Promise<StudentResponse> {
    const { data } = await apiClient.patch<StudentResponse>(`/students/${studentId}/profile`, payload);
    return data;
  },
  async getStudentPerformance(studentId: number): Promise<StudentPerformanceResponse> {
    const { data } = await apiClient.get<StudentPerformanceResponse>(`/students/${studentId}/performance`);
    return data;
  },
  async getStudentPredictions(studentId: number, page = 0, size = 20): Promise<PageResponse<PredictionResponse>> {
    const { data } = await apiClient.get<PageResponse<PredictionResponse>>(`/students/${studentId}/predictions`, {
      params: { page, size },
    });
    return data;
  },
  async getStudentLearningPaths(studentId: number): Promise<StudentLearningPathsResponse> {
    const { data } = await apiClient.get<StudentLearningPathsResponse>(`/students/${studentId}/learning-paths`);
    return data;
  },
  async getStudentActivities(studentId: number, page = 0, size = 20): Promise<PageResponse<LearningActivityResponse>> {
    const { data } = await apiClient.get<PageResponse<LearningActivityResponse>>(`/students/${studentId}/activities`, {
      params: { page, size },
    });
    return data;
  },

  // Advisors
  async listAdvisors(params?: { q?: string; page?: number; size?: number }): Promise<PageResponse<AdvisorResponse>> {
    const { data } = await apiClient.get<PageResponse<AdvisorResponse>>('/advisors', { params });
    return data;
  },
  async createAdvisor(payload: {
    username: string;
    email: string;
    password: string;
    advisorCode: string;
    fullName: string;
    department?: string;
    phone?: string;
  }): Promise<AdvisorResponse> {
    const { data } = await apiClient.post<AdvisorResponse>('/advisors', payload);
    return data;
  },
  async assignStudent(advisorId: number, studentId: number, notes?: string): Promise<void> {
    await apiClient.post(`/advisors/${advisorId}/assignments`, { studentId, notes });
  },
  async getAdvisorStudents(params?: {
    advisorId?: number;
    q?: string;
    riskLevel?: RiskLevel | '';
    predictedClass?: string;
    page?: number;
    size?: number;
  }): Promise<PageResponse<StudentResponse>> {
    const cleaned = Object.fromEntries(
      Object.entries(params ?? {}).filter(([, v]) => v !== '' && v !== undefined && v !== null),
    );
    const { data } = await apiClient.get<PageResponse<StudentResponse>>('/advisors/students', { params: cleaned });
    return data;
  },
  async getAdvisorStudentDetail(studentId: number): Promise<StudentDashboardResponse> {
    const { data } = await apiClient.get<StudentDashboardResponse>(`/advisors/students/${studentId}`);
    return data;
  },

  // AI & Predictions
  async runPredict(studentId: number): Promise<PredictionResponse> {
    const { data } = await apiClient.post<PredictionResponse>('/predict', { studentId });
    return data;
  },
  async runClassify(studentId: number): Promise<PredictionResponse> {
    const { data } = await apiClient.post<PredictionResponse>('/classify', { studentId });
    return data;
  },
  async runCluster(studentId: number): Promise<PredictionResponse> {
    const { data } = await apiClient.post<PredictionResponse>('/cluster', { studentId });
    return data;
  },

  // Learning Paths & Goals
  async recommendLearningPath(studentId: number): Promise<LearningPathResponse[]> {
    const { data } = await apiClient.post<LearningPathResponse[]>(`/students/${studentId}/learning-paths/recommend`);
    return data;
  },
  async createLearningPath(
    studentId: number,
    payload: {
      title: string;
      description?: string;
      targetSkillOrCourse?: string;
      recommendedActivity?: string;
      recommendationReason?: string;
      priority: PriorityLevel;
      startDate?: string;
      endDate?: string;
      goals: Array<{
        title: string;
        targetSubject?: string;
        recommendedActivity?: string;
        priority: PriorityLevel;
        dueDate?: string;
      }>;
    },
  ): Promise<LearningPathResponse> {
    const { data } = await apiClient.post<LearningPathResponse>(`/students/${studentId}/learning-paths`, payload);
    return data;
  },
  async updatePathStatus(pathId: number, status: PathStatus): Promise<LearningPathResponse> {
    const { data } = await apiClient.patch<LearningPathResponse>(`/learning-paths/${pathId}/status`, { status });
    return data;
  },
  async updateGoalStatus(goalId: number, status: GoalStatus): Promise<GoalStatusUpdateResponse> {
    const { data } = await apiClient.patch<GoalStatusUpdateResponse>(`/learning-goals/${goalId}/status`, { status });
    return data;
  },

  // Academic & LMS
  async listCourses(page = 0, size = 50): Promise<PageResponse<CourseResponse>> {
    const { data } = await apiClient.get<PageResponse<CourseResponse>>('/courses', { params: { page, size } });
    return data;
  },
  async createCourse(payload: {
    courseCode: string;
    courseName: string;
    credits: number;
    department?: string;
    description?: string;
  }): Promise<CourseResponse> {
    const { data } = await apiClient.post<CourseResponse>('/courses', payload);
    return data;
  },
  async listSemesters(page = 0, size = 50): Promise<PageResponse<SemesterResponse>> {
    const { data } = await apiClient.get<PageResponse<SemesterResponse>>('/semesters', { params: { page, size } });
    return data;
  },
  async createSemester(payload: {
    code: string;
    name: string;
    startDate: string;
    endDate: string;
    isCurrent: boolean;
  }): Promise<SemesterResponse> {
    const { data } = await apiClient.post<SemesterResponse>('/semesters', payload);
    return data;
  },
  async listAcademicRecords(params?: {
    studentId?: number;
    semesterId?: number;
    courseId?: number;
    page?: number;
    size?: number;
  }): Promise<PageResponse<AcademicRecordResponse>> {
    const { data } = await apiClient.get<PageResponse<AcademicRecordResponse>>('/academic-records', { params });
    return data;
  },
  async createAcademicRecord(payload: {
    studentId: number;
    courseId: number;
    semesterId: number;
    score: number;
    gpa?: number;
    attendanceRate: number;
    studyHours: number;
    assignmentCompletion: number;
  }): Promise<AcademicRecordResponse> {
    const { data } = await apiClient.post<AcademicRecordResponse>('/academic-records', payload);
    return data;
  },
  async deleteAcademicRecord(id: number): Promise<void> {
    await apiClient.delete(`/academic-records/${id}`);
  },
  async createLearningActivity(payload: {
    studentId: number;
    loginCount: number;
    resourceViews: number;
    quizAttempts: number;
    activeMinutes: number;
    activityDate: string;
  }): Promise<LearningActivityResponse> {
    const { data } = await apiClient.post<LearningActivityResponse>('/learning-activities', payload);
    return data;
  },

  // Admin: Users, Models, Audit
  async listUsers(params?: {
    role?: RoleName | '';
    status?: UserStatus | '';
    q?: string;
    page?: number;
    size?: number;
  }): Promise<PageResponse<UserResponse>> {
    const cleaned = Object.fromEntries(
      Object.entries(params ?? {}).filter(([, v]) => v !== '' && v !== undefined && v !== null),
    );
    const { data } = await apiClient.get<PageResponse<UserResponse>>('/users', { params: cleaned });
    return data;
  },
  async createUser(payload: {
    username: string;
    email: string;
    password: string;
    role: RoleName;
  }): Promise<UserResponse> {
    const { data } = await apiClient.post<UserResponse>('/users', payload);
    return data;
  },
  async updateUserStatus(userId: number, status: UserStatus): Promise<UserResponse> {
    const { data } = await apiClient.patch<UserResponse>(`/users/${userId}/status`, { status });
    return data;
  },
  async listModelVersions(page = 0, size = 20): Promise<PageResponse<ModelVersionResponse>> {
    const { data } = await apiClient.get<PageResponse<ModelVersionResponse>>('/model-versions', {
      params: { page, size },
    });
    return data;
  },
  async createModelVersion(payload: {
    modelName: string;
    algorithm: string;
    version: string;
    stage: ModelStage;
    metricsJson?: string;
    isActive: boolean;
  }): Promise<ModelVersionResponse> {
    const { data } = await apiClient.post<ModelVersionResponse>('/model-versions', payload);
    return data;
  },
  async activateModelVersion(id: number): Promise<ModelVersionResponse> {
    const { data } = await apiClient.patch<ModelVersionResponse>(`/model-versions/${id}/activate`);
    return data;
  },
  async listAuditLogs(params?: {
    entityType?: string;
    action?: string;
    page?: number;
    size?: number;
  }): Promise<PageResponse<AuditLogResponse>> {
    const cleaned = Object.fromEntries(
      Object.entries(params ?? {}).filter(([, v]) => v !== '' && v !== undefined && v !== null),
    );
    const { data } = await apiClient.get<PageResponse<AuditLogResponse>>('/audit-logs', { params: cleaned });
    return data;
  },
};
