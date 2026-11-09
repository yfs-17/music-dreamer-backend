import { ElMessage } from 'element-plus'

import { getLikeStatus, getLikeStatusBatch, toggleLike } from '@/api/like'
import { useUserStore } from '@/store/modules/user'
import { LikeTargetTypeEnum, type Song, type SongItem } from '@/types'

/**
 * 歌曲收藏交互。
 *
 * 歌曲列表接口不返回 liked（收藏数据在 like 服务，拆库后不跨服务 JOIN），
 * 所以列表加载完再用一次批量状态查询补上星标状态。
 */
export function useSongLike() {
  const userStore = useUserStore()

  /** 未登录直接跳过：列表照常展示，星标保持空心 */
  async function loadLikedStates(songs: SongItem[]): Promise<void> {
    if (!userStore.isLogin || !songs.length) {
      return
    }
    try {
      const map = await getLikeStatusBatch(songs.map((song) => song.id))
      songs.forEach((song) => {
        song.liked = map[String(song.id)] === true
      })
    } catch {
      // 星标状态加载失败不影响列表展示
    }
  }

  async function toggleSongLike(songId: number, songs: SongItem[]): Promise<void> {
    if (!userStore.isLogin) {
      ElMessage.warning('请先登录')
      return
    }
    const song = songs.find((item) => item.id === songId)
    if (!song) {
      return
    }
    try {
      const result = await toggleLike({
        targetId: song.id,
        targetType: LikeTargetTypeEnum.SONG,
        targetName: song.songName,
        targetCover: song.coverUrl,
      })
      song.liked = result.liked
      ElMessage.success(result.liked ? '已收藏' : '已取消收藏')
    } catch {
      // 错误提示由 axios 拦截器统一处理
    }
  }

  /** 查询单曲收藏状态；未登录或失败按未收藏处理 */
  async function loadSongLikeState(song: Song | null | undefined): Promise<boolean> {
    if (!song || !userStore.isLogin) {
      return false
    }
    try {
      const result = await getLikeStatus(song.id, LikeTargetTypeEnum.SONG)
      return result.liked
    } catch {
      return false
    }
  }

  /** 收藏 / 取消收藏单曲；返回操作后的状态，未登录时返回 undefined */
  async function toggleSongLikeById(song: Song): Promise<boolean | undefined> {
    if (!userStore.isLogin) {
      ElMessage.warning('请先登录')
      return undefined
    }
    try {
      const result = await toggleLike({
        targetId: song.id,
        targetType: LikeTargetTypeEnum.SONG,
        targetName: song.songName,
        targetCover: song.coverUrl,
      })
      ElMessage.success(result.liked ? '已收藏' : '已取消收藏')
      return result.liked
    } catch {
      return undefined
    }
  }

  return {
    loadLikedStates,
    toggleSongLike,
    loadSongLikeState,
    toggleSongLikeById,
  }
}
