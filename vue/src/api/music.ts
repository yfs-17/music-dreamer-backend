import request from './request'
import type {
  Album,
  Banner,
  DownloadRecord,
  PageQuery,
  PageResult,
  PlayHistory,
  Song,
} from '@/types'

/**
 * 音乐服务，网关路由前缀 /api/music/**（StripPrefix=1 后到服务端是 /music/**）。
 *
 * 公开只读接口（song/album）已在网关白名单里，未登录也能浏览；
 * history 相关接口需要登录，userId 由网关校验 token 后写入 X-User-Id。
 */

/** 首页推荐位（公开） */
export function getBanners() {
  return request.get<Banner[]>('/music/banner/list')
}

/** 分页查询上架歌曲；可按歌手 / 专辑精确过滤 */
export function getSongPage(params: PageQuery & { singerId?: number; albumId?: number }) {
  return request.get<PageResult<Song>>('/music/song/list', { params })
}

/** 搜索歌曲（歌名 / 歌手 / 专辑） */
export function searchSongs(params: PageQuery) {
  return request.get<PageResult<Song>>('/music/song/search', { params })
}

/** 热门歌曲，按播放量倒序 */
export function getHotSongs(limit = 20) {
  return request.get<Song[]>('/music/song/hot', { params: { limit } })
}

/** 每日推荐（当前为随机推荐） */
export function getRecommendSongs(limit = 10) {
  return request.get<Song[]>('/music/song/recommend', { params: { limit } })
}

/** 榜单：hot 播放量 / new 上架时间 / like 收藏数 */
export function getSongRank(type: 'hot' | 'new' | 'like' = 'hot', limit = 20) {
  return request.get<Song[]>('/music/song/rank', { params: { type, limit } })
}

/** 歌曲详情，含 lyricText / lyricUrl */
export function getSongDetail(id: number) {
  return request.get<Song>(`/music/song/${id}`)
}

/**
 * 按 ID 批量查询歌曲。
 * 我的收藏先拿收藏记录，再用它一次性取齐播放所需字段。
 */
export function getSongsByIds(ids: number[]) {
  return request.get<Song[]>('/music/song/batch', {
    params: { ids: ids.join(',') },
  })
}

/** 分页查询专辑；可按歌手过滤 */
export function getAlbumPage(params: PageQuery & { singerId?: number }) {
  return request.get<PageResult<Album>>('/music/album/list', { params })
}

/** 专辑详情 */
export function getAlbumDetail(id: number) {
  return request.get<Album>(`/music/album/${id}`)
}

/** 我的收听历史（需要登录） */
export function getHistoryPage(params: PageQuery) {
  return request.get<PageResult<PlayHistory>>('/music/history/list', { params })
}

/** 上报一次收听记录（需要登录）。歌名/歌手/封面由服务端回填 */
export function recordPlay(data: { songId: number; playDuration?: number }) {
  return request.post<void>('/music/history/record', data)
}

/* ------------------------------ 我的下载 ------------------------------ */

/** 我的下载记录（需要登录） */
export function getDownloadPage(params: PageQuery) {
  return request.get<PageResult<DownloadRecord>>('/music/download/list', { params })
}

/** 记录一次下载；同一首歌重复下载只刷新时间 */
export function recordDownload(songId: number) {
  return request.post<DownloadRecord>('/music/download', { songId })
}

/** 移除一条下载记录 */
export function removeDownload(songId: number) {
  return request.delete<void>(`/music/download/${songId}`)
}

/** 清空当前用户的全部下载记录 */
export function clearDownloads() {
  return request.delete<void>('/music/download')
}

/** 健康检查，用于排查网关路由是否打通 */
export function pingMusic() {
  return request.get<string>('/music/ping')
}
