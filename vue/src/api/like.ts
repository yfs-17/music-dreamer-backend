import request from './request'
import type { LikeRecord, LikeTargetTypeValue, PageQuery, PageResult } from '@/types'

/**
 * 收藏服务，网关路由前缀 /api/like/**（StripPrefix=1 后到服务端是 /like/**）。
 * 所有接口都需要登录。
 */

export interface LikeToggleParams {
  targetId: number
  /** 1 歌曲 2 歌单 3 歌手 */
  targetType: LikeTargetTypeValue
  targetName?: string
  targetCover?: string
}

export interface LikeStatus {
  liked: boolean
}

/** 切换收藏状态，返回操作后的状态 */
export function toggleLike(data: LikeToggleParams) {
  return request.post<LikeStatus>('/like/toggle', data)
}

/** 我的收藏，targetType 为空时返回全部类型 */
export function getLikes(params: PageQuery & { targetType?: number }) {
  return request.get<PageResult<LikeRecord>>('/like/list', { params })
}

/** 查询某个目标是否已收藏 */
export function getLikeStatus(targetId: number, targetType: LikeTargetTypeValue) {
  return request.get<LikeStatus>('/like/status', { params: { targetId, targetType } })
}

/**
 * 批量查询收藏状态，返回 targetId -> 是否已收藏。
 * 用于歌曲列表一次性渲染星标，后端上限 100 个 ID。
 */
export function getLikeStatusBatch(targetIds: number[], targetType: LikeTargetTypeValue = 1) {
  if (!targetIds.length) {
    return Promise.resolve<Record<string, boolean>>({})
  }
  return request.get<Record<string, boolean>>('/like/status/batch', {
    params: { targetIds: targetIds.join(','), targetType },
  })
}
