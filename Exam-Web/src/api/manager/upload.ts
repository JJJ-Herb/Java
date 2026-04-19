import { ElMessage } from 'element-plus'
import { uploadRequest } from '@/utils/request'
import { clearAuthStorage } from '@/utils/storage'
import type { ApiResult } from '@/types/api'

export type UploadVideoResult = { id: number; videoUrl: string; title: string }

export async function uploadCourseVideo(courseId: number, formData: FormData) {
  const res = await uploadRequest.post<ApiResult<UploadVideoResult>>(
    `/api/manager/courses/${courseId}/videos/upload`,
    formData
  )
  const payload = res.data
  if (payload.code === 0) {
    return payload.data
  }
  if (payload.code === 403) {
    ElMessage.error(payload.message || '无权限')
    throw new Error(payload.message || '无权限')
  }
  ElMessage.error(payload.message || '上传失败')
  if (payload.code === 401) {
    clearAuthStorage()
    window.location.assign('/login')
  }
  throw new Error(payload.message || '上传失败')
}
