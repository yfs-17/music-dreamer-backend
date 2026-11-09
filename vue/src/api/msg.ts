import request from './request'
import type { Message, Notice, PageQuery, PageResult } from '@/types'

/**
 * 消息服务，网关路由前缀 /api/msg/**（StripPrefix=1 后到服务端是 /msg/**）。
 * 全部需要登录。
 */

/** 分页查询我的消息，type 为空返回全部类型 */
export function getMessagePage(params: PageQuery & { type?: number }) {
  return request.get<PageResult<Message>>('/msg/list', { params })
}

/** 未读消息数 */
export function getUnreadCount() {
  return request.get<number>('/msg/unread/count')
}

export function markMessageRead(id: number) {
  return request.put<void>(`/msg/${id}/read`)
}

export function markAllMessagesRead() {
  return request.put<void>('/msg/read/all')
}

export function deleteMessage(id: number) {
  return request.delete<void>(`/msg/${id}`)
}

/* ------------------------------------------------------------------ */
/* 公告：t_notice 在 music_admin_db，所以由 music-admin 提供               */
/* ------------------------------------------------------------------ */

export function getNoticePage(params: PageQuery) {
  return request.get<PageResult<Notice>>('/admin/notice/list', { params })
}

export function getNoticeDetail(id: number) {
  return request.get<Notice>(`/admin/notice/${id}`)
}

/** 健康检查，用于排查网关路由是否打通 */
export function pingMsg() {
  return request.get<string>('/msg/ping')
}
