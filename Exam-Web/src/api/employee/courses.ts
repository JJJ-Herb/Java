import { request } from '@/utils/request'
import type { Course, CourseVideo, PageResult } from '@/types/api'

export function fetchPublishedCourses(params: { current: number; size: number }) {
  return request.get<unknown, PageResult<Course>>('/api/employee/courses', { params })
}

export function getCourseDetail(id: number) {
  return request.get<unknown, { course: Course; videos: CourseVideo[] }>(
    `/api/employee/courses/${id}`
  )
}
