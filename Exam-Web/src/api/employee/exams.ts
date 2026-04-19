import { request } from '@/utils/request'
import type {
  Exam,
  ExamPaperData,
  ExamRecord,
  PageResult,
  StartExamData,
  SubmitResult,
} from '@/types/api'

export function fetchPublishedExams(params: { current: number; size: number }) {
  return request.get<unknown, PageResult<Exam>>('/api/employee/exams', { params })
}

export function getPaper(examId: number) {
  return request.get<unknown, ExamPaperData>(`/api/employee/exams/${examId}/paper`)
}

export function startExam(examId: number) {
  return request.post<unknown, StartExamData>(`/api/employee/exams/${examId}/start`)
}

export function submitExam(body: {
  recordId: number
  answers: { questionId: number; userChoice: string }[]
}) {
  return request.post<unknown, SubmitResult>('/api/employee/exams/submit', body)
}

export function fetchExamRecords(params: { current: number; size: number }) {
  return request.get<unknown, PageResult<ExamRecord>>('/api/employee/exam-records', { params })
}

export function getExamRecordDetail(recordId: number) {
  return request.get<
    unknown,
    {
      record: ExamRecord
      examTitle: string
      answers: Array<{
        questionId: number
        content?: string
        userChoice?: string
        gradedScore?: number | null
        type?: string
      }>
    }
  >(`/api/employee/exam-records/${recordId}`)
}
