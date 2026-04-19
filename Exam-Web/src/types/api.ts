export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  current: number
  size: number
  total: number
  records: T[]
}

export type Role = 'MANAGER' | 'EMPLOYEE'

export interface LoginData {
  token: string
  userId: number
  username: string
  realName: string
  role: Role
}

export interface Course {
  id: number
  title: string
  description?: string
  coverUrl?: string
  published?: boolean
  creatorId?: number
  createdAt?: string
  updatedAt?: string
}

export interface CourseVideo {
  id: number
  courseId?: number
  title: string
  videoUrl: string
  durationSec?: number
  sortOrder?: number
}

export interface Exam {
  id: number
  courseId?: number | null
  title: string
  description?: string
  durationMinutes: number
  passScore: number
  totalScore?: number
  published?: boolean
  creatorId?: number
}

export type QuestionType = 'SINGLE' | 'MULTIPLE' | 'ESSAY'

export interface ExamOption {
  id?: number
  optionLabel: string
  content: string
  correct: 0 | 1
  sortOrder: number
}

export interface ExamQuestion {
  id?: number
  type: QuestionType
  content: string
  score: number
  sortOrder: number
  options: ExamOption[]
}

export interface ExamDetailData {
  exam: Exam
  questions: ExamQuestion[]
}

/** 经理端用户列表项（禁用等接口使用 userId） */
export interface ManagedUser {
  userId?: number
  id?: number
  username: string
  realName?: string
  role?: Role
}

/** @deprecated 使用 ManagedUser */
export type EmployeeUser = ManagedUser

export interface ExamRecord {
  id: number
  examId: number
  userId?: number
  score?: number | null
  passScore?: number
  passed?: boolean
  status?: string
  startTime?: string
  submitTime?: string
}

export interface PaperOption {
  id: number
  optionLabel: string
  content: string
  sortOrder: number
}

export interface PaperQuestion {
  id: number
  type: QuestionType
  content: string
  score: number
  sortOrder: number
  options: PaperOption[]
}

/** 员工端 GET /api/employee/exams/{id}/paper 解包后的 data */
export interface ExamPaperData {
  examId: number
  title: string
  description?: string
  durationMinutes?: number
  passScore?: number
  totalScore?: number
  courseId?: number | null
  questions: PaperQuestion[]
}

export interface StartExamData {
  recordId: number
  examId: number
  startTime: string
}

export interface SubmitResult {
  score: number
  passScore: number
  passed: boolean
}
