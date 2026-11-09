import request from './request'
import type { FileRecord } from '@/types'

/**
 * 上传服务，网关路由前缀 /api/upload/**（StripPrefix=1 后到服务端是 /upload/**）。
 * 全部需要登录。
 *
 * 后端按扩展名白名单校验，不信任 Content-Type：
 *   音频 mp3/flac/wav/m4a/aac/ogg ≤ 50MB
 *   封面 jpg/jpeg/png/webp/gif ≤ 5MB
 *   歌词 lrc/txt ≤ 1MB
 *   头像 jpg/jpeg/png/webp ≤ 5MB
 */

function uploadFile(url: string, file: File) {
  const formData = new FormData()
  formData.append('file', file)
  // 不要手动设置 Content-Type，multipart 边界由浏览器生成
  return request.upload<FileRecord>(url, formData)
}

export function uploadAudio(file: File) {
  return uploadFile('/upload/audio', file)
}

export function uploadCover(file: File) {
  return uploadFile('/upload/cover', file)
}

export function uploadLyric(file: File) {
  return uploadFile('/upload/lyric', file)
}

export function uploadAvatar(file: File) {
  return uploadFile('/upload/avatar', file)
}

export function deleteFile(id: number) {
  return request.delete<void>(`/upload/${id}`)
}

/** 健康检查，用于排查网关路由是否打通 */
export function pingUpload() {
  return request.get<string>('/upload/ping')
}
