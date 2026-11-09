import request from './request'
import type { PageQuery, PageResult, Playlist, PlaylistSong } from '@/types'

/**
 * 歌单服务，网关路由前缀 /api/list/**（StripPrefix=1 后到服务端是 /list/**）。
 *
 * 公开接口：page / hot / detail；其余需要登录，userId 由网关透传。
 * 歌曲信息冗余存储在歌单服务里，播放歌单不需要再调音乐服务。
 */

export interface PlaylistDetail {
  playlist: Playlist
  songs: PlaylistSong[]
}

export interface PlaylistSaveParams {
  title: string
  coverUrl?: string
  description?: string
  /** 1 公开 0 私密 */
  isPublic?: number
  /** 仅用于展示，拆库后 list 服务读不到 auth 库 */
  creatorNickname?: string
}

export interface PlaylistSongAddParams {
  songId: number
  songName?: string
  singerName?: string
  coverUrl?: string
  audioUrl?: string
  duration?: number
}

/** 歌单广场（只含公开歌单） */
export function getPlaylistPage(params: PageQuery) {
  return request.get<PageResult<Playlist>>('/list/page', { params })
}

/** 热门歌单 */
export function getHotPlaylists(limit = 10) {
  return request.get<Playlist[]>('/list/hot', { params: { limit } })
}

/** 歌单详情（含歌曲）。私密歌单只有创建者能看 */
export function getPlaylistDetail(id: number) {
  return request.get<PlaylistDetail>(`/list/detail/${id}`)
}

/** 我创建的歌单 */
export function getMyPlaylists(params: PageQuery) {
  return request.get<PageResult<Playlist>>('/list/mine', { params })
}

export function createPlaylist(data: PlaylistSaveParams) {
  return request.post<Playlist>('/list', data)
}

export function updatePlaylist(id: number, data: PlaylistSaveParams) {
  return request.put<Playlist>(`/list/${id}`, data)
}

export function deletePlaylist(id: number) {
  return request.delete<void>(`/list/${id}`)
}

export function addSongToPlaylist(id: number, data: PlaylistSongAddParams) {
  return request.post<PlaylistSong>(`/list/${id}/song`, data)
}

export function removeSongFromPlaylist(id: number, songId: number) {
  return request.delete<void>(`/list/${id}/song/${songId}`)
}
