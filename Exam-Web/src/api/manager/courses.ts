import { request } from '@/utils/request'
import type { Course, CourseVideo, PageResult } from '@/types/api'

export function fetchCourses(params: { current: number; size: number }) {
  return request.get<unknown, PageResult<Course>>('/api/manager/courses', { params })
}

export function getCourse(id: number) {
  return request.get<unknown, Course>(`/api/manager/courses/${id}`)
}

export function createCourse(body: { title: string; description?: string; coverUrl?: string }) {
  return request.post<unknown, Course>('/api/manager/courses', body)
}

export function updateCourse(
  id: number,
  body: { title: string; description?: string; coverUrl?: string }
) {
  return request.put(`/api/manager/courses/${id}`, body)
}

export function deleteCourse(id: number) {
  return request.delete(`/api/manager/courses/${id}`)
}

export function publishCourse(id: number, published: boolean) {
  return request.post(`/api/manager/courses/${id}/publish`, {}, { params: { published } })
}

export function fetchVideos(courseId: number) {
  return request.get<unknown, CourseVideo[]>(`/api/manager/courses/${courseId}/videos`)
}

export function createVideo(
  courseId: number,
  body: { title: string; videoUrl: string; durationSec?: number; sortOrder?: number }
) {
  return request.post<unknown, CourseVideo>(`/api/manager/courses/${courseId}/videos`, body)
}

export function updateVideo(
  courseId: number,
  videoId: number,
  body: { title: string; videoUrl: string; durationSec?: number; sortOrder?: number }
) {
  return request.put(`/api/manager/courses/${courseId}/videos/${videoId}`, body)
}

export function deleteVideo(courseId: number, videoId: number) {
  return request.delete(`/api/manager/courses/${courseId}/videos/${videoId}`)
}
