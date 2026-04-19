/** 将后端返回的 videoUrl 转为浏览器可播放的绝对地址 */
export function resolveMediaUrl(videoUrl: string): string {
  if (!videoUrl) return ''
  if (videoUrl.startsWith('http://') || videoUrl.startsWith('https://')) {
    return videoUrl
  }
  const base = import.meta.env.VITE_API_BASE || ''
  if (videoUrl.startsWith('/')) {
    return `${base.replace(/\/$/, '')}${videoUrl}`
  }
  return `${base.replace(/\/$/, '')}/${videoUrl}`
}
