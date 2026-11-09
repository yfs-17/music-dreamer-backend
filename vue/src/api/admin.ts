import request from './request'
import type {
  Album,
  Notice,
  PageQuery,
  PageResult,
  Playlist,
  Singer,
  Song,
  UserItem,
} from '@/types'

/**
 * 后台管理接口，网关路由前缀 /api/admin/**（StripPrefix=1 后到服务端是 /admin/**）。
 *
 * 由 music-admin 提供；用户数据通过服务间内部接口从 music-auth 读取，
 * 不跨库直连。所有接口都要求管理员角色（由 JWT 中的 role 透传）。
 *
 * 已实现：看板、用户管理、歌手管理、歌曲管理、歌单管理、公告管理、消息推送。
 */

/** 趋势图上的一个点 */
export interface TrendPoint {
  /** yyyy-MM-dd */
  date: string
  count: number
}

export interface TopSong {
  id: number
  songName: string
  singerName?: string | null
  coverUrl?: string | null
  playCount: number
}

export interface TopSinger {
  singerId: number
  singerName?: string | null
  songCount: number
  playCount: number
}

export interface TopPlaylist {
  id: number
  title: string
  creatorNickname?: string | null
  coverUrl?: string | null
  playCount: number
  songCount: number
}

export interface RecentUser {
  id: number
  username: string
  nickname?: string | null
  createTime: string
}

/**
 * 后台数据总览。
 * 所有字段均由各业务服务从自己的库实时聚合，前端不做任何兜底假数据。
 */
export interface DashboardOverview {
  /* 核心指标 */
  userCount: number
  /** 上架歌曲数 */
  songCount: number
  /** 上架歌手数 */
  singerCount: number
  /** 公开歌单数 */
  playlistCount: number
  /** 累计播放量 */
  playCount: number
  /** 真实收藏记录数 */
  likeCount: number
  albumCount: number
  messageCount: number
  noticeCount: number

  /* 明细分布 */
  disabledUserCount: number
  adminCount: number
  totalSongCount: number
  disabledSongCount: number
  totalPlaylistCount: number
  publicPlaylistCount: number
  privatePlaylistCount: number

  /* 图表数据 */
  /** 近 N 天注册趋势，缺失日期已由后端补 0 */
  userTrend: TrendPoint[]
  /** 近 N 天真实播放趋势（t_history），缺失日期已由后端补 0 */
  playTrend: TrendPoint[]
  topSongs: TopSong[]
  topSingers: TopSinger[]
  topPlaylists: TopPlaylist[]
  recentUsers: RecentUser[]
}

export interface NoticeSaveParams {
  title: string
  content: string
  /** 1 发布 0 草稿 */
  status?: number
}

export interface MessagePushParams {
  /** 指定接收用户，可多选；广播时忽略 */
  userIds?: number[]
  /** true 表示发给全体用户 */
  broadcast?: boolean
  title: string
  content?: string
  /** 1 系统通知 2 歌曲审核 3 互动消息 */
  type?: number
}

/* ------------------------------ 数据统计 ------------------------------ */

/** days 控制趋势图区间（1-90 天），后端默认 30 天 */
export function getDashboardOverview(days = 30) {
  return request.get<DashboardOverview>('/admin/dashboard/overview', {
    params: { days },
  })
}

/* ------------------------------ 用户管理 ------------------------------ */

export function getUserPage(params: PageQuery) {
  return request.get<PageResult<UserItem>>('/admin/user/list', { params })
}

export function updateUserStatus(id: number, status: 0 | 1) {
  return request.put<void>(`/admin/user/${id}/status`, undefined, { params: { status } })
}

export function updateUserRole(id: number, newRole: number) {
  return request.put<void>(`/admin/user/${id}/role`, undefined, { params: { newRole } })
}

/* ------------------------------ 公告管理 ------------------------------ */

/** 管理端公告列表，包含草稿 */
export function getNoticeManagePage(params: PageQuery) {
  return request.get<PageResult<Notice>>('/admin/notice/manage/list', { params })
}

export function createNotice(data: NoticeSaveParams) {
  return request.post<Notice>('/admin/notice', data)
}

export function updateNotice(id: number, data: NoticeSaveParams) {
  return request.put<Notice>(`/admin/notice/${id}`, data)
}

export function deleteNotice(id: number) {
  return request.delete<void>(`/admin/notice/${id}`)
}

/* ------------------------------ 消息推送 ------------------------------ */

/** 返回实际推送的用户数 */
export function pushMessage(data: MessagePushParams) {
  return request.post<number>('/admin/message/push', data)
}

/* ------------------------------ 歌手管理 ------------------------------ */

export interface AdminSingerSaveParams {
  singerName: string
  userId?: number
  avatarUrl?: string
  intro?: string
  region?: string
  status?: number
}

/** 管理端歌手列表，包含下架 */
export function getSingerManagePage(params: PageQuery) {
  return request.get<PageResult<Singer>>('/admin/singer/list', { params })
}

export function createSinger(data: AdminSingerSaveParams) {
  return request.post<Singer>('/admin/singer', data)
}

export function updateSinger(id: number, data: AdminSingerSaveParams) {
  return request.put<Singer>(`/admin/singer/${id}`, data)
}

export function deleteSinger(id: number) {
  return request.delete<void>(`/admin/singer/${id}`)
}

/** 歌手下拉选项：全部歌手（含下架） */
export function getSingerOptions() {
  return request.get<Singer[]>('/admin/singer/options')
}

/* ------------------------------ 专辑管理 ------------------------------ */

export interface AdminAlbumSaveParams {
  albumName: string
  singerId: number
  singerName?: string
  coverUrl?: string
  intro?: string
  /** yyyy-MM-dd */
  releaseDate?: string
}

/** 管理端专辑列表，支持按专辑名 / 歌手名搜索 */
export function getAlbumManagePage(params: PageQuery) {
  return request.get<PageResult<Album>>('/admin/album/list', { params })
}

/** 专辑下拉选项：全部专辑，按专辑名排序 */
export function getAlbumOptions() {
  return request.get<Album[]>('/admin/album/options')
}

export function createAlbum(data: AdminAlbumSaveParams) {
  return request.post<Album>('/admin/album', data)
}

export function updateAlbum(id: number, data: AdminAlbumSaveParams) {
  return request.put<Album>(`/admin/album/${id}`, data)
}

export function deleteAlbum(id: number) {
  return request.delete<void>(`/admin/album/${id}`)
}

/* ------------------------------ 歌曲管理 ------------------------------ */

export interface AdminSongSaveParams {
  songName: string
  singerId: number
  singerName?: string
  albumId?: number
  albumName?: string
  coverUrl?: string
  audioUrl: string
  lyricUrl?: string
  lyricText?: string
  duration?: number
  tags?: string
  /** 1 上架 0 下架 */
  status?: number
}

/** 管理端歌曲列表，包含下架 */
export function getSongManagePage(params: PageQuery) {
  return request.get<PageResult<Song>>('/admin/music/list', { params })
}

export function createSong(data: AdminSongSaveParams) {
  return request.post<Song>('/admin/music', data)
}

export function updateSong(id: number, data: AdminSongSaveParams) {
  return request.put<Song>(`/admin/music/${id}`, data)
}

export function updateSongStatus(id: number, status: 0 | 1) {
  return request.put<void>(`/admin/music/${id}/status`, undefined, { params: { status } })
}

export function deleteSong(id: number) {
  return request.delete<void>(`/admin/music/${id}`)
}

/* ------------------------------ 歌单管理 ------------------------------ */

/** 管理端歌单列表，包含私密 */
export function getPlaylistManagePage(params: PageQuery) {
  return request.get<PageResult<Playlist>>('/admin/playlist/list', { params })
}

export function deletePlaylistByAdmin(id: number) {
  return request.delete<void>(`/admin/playlist/${id}`)
}
