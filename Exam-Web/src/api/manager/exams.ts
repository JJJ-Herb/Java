import { request } from '@/utils/request'
import type { Exam, ExamDetailData, ExamQuestion, PageResult } from '@/types/api'

export function fetchExams(params: { current: number; size: number }) {
  return request.get<unknown, PageResult<Exam>>('/api/manager/exams', { params })
}

export function getExamDetail(id: number) {
  return request.get<unknown, ExamDetailData>(`/api/manager/exams/${id}`)
}

export function createExam(body: {
  courseId?: number | null
  title: string
  description?: string
  durationMinutes: number
  passScore: number
}) {
  return request.post<unknown, Exam>('/api/manager/exams', body)
}

export function updateExam(
  id: number,
  body: {
    courseId?: number | null
    title: string
    description?: string
    durationMinutes: number
    passScore: number
  }
) {
  return request.put(`/api/manager/exams/${id}`, body)
}

export function deleteExam(id: number) {
  return request.delete(`/api/manager/exams/${id}`)
}

export function publishExam(id: number, published: boolean) {
  return request.post(`/api/manager/exams/${id}/publish`, {}, { params: { published } })
}

export function replaceQuestions(id: number, body: { questions: ExamQuestion[] }) {
  return request.post(`/api/manager/exams/${id}/questions`, body)
}
