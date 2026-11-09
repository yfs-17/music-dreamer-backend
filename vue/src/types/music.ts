/** 对应 t_song */
export interface Song {
  id: number
  songName: string
  singerId: number
  /** 冗余字段，后端已回填，前端不需要再查歌手 */
  singerName?: string
  albumId?: number
  albumName?: string
  coverUrl?: string
  audioUrl: string
  /** .lrc 文件地址 */
  lyricUrl?: string
  /** 解析后的歌词文本 */
  lyricText?: string
  /** 时长（秒） */
  duration?: number
  /** 标签，逗号分隔 */
  tags?: string
  playCount?: number
  likeCount?: number
  commentCount?: number
  /** 状态：1正常 0下架 */
  status?: number
  createTime?: string
  updateTime?: string
}

/** 歌曲列表项，补上"当前用户是否已收藏" */
export interface SongItem extends Song {
  liked?: boolean
}

/** 对应 t_album */
export interface Album {
  id: number
  albumName: string
  singerId: number
  singerName?: string
  coverUrl?: string
  intro?: string
  /** ISO 日期，如 2024-01-01 */
  releaseDate?: string
  createTime?: string
}

/** 对应 t_playlist */
export interface Playlist {
  id: number
  userId: number
  creatorNickname?: string
  title: string
  coverUrl?: string
  description?: string
  songCount?: number
  playCount?: number
  likeCount?: number
  /** 是否公开：1公开 0私密 */
  isPublic?: number
  createTime?: string
  updateTime?: string
}

/** 对应 t_playlist_song，歌单详情里的歌曲行 */
export interface PlaylistSong {
  id: number
  playlistId: number
  songId: number
  songName?: string
  singerName?: string
  coverUrl?: string
  audioUrl?: string
  duration?: number
  /** 排序值，越小越靠前 */
  sort?: number
  createTime?: string
}

/** 对应 t_history，播放历史 */
export interface PlayHistory {
  id: number
  userId: number
  songId: number
  songName?: string
  singerName?: string
  coverUrl?: string
  /** 收听时间 */
  playTime?: string
  /** 本次收听时长（秒） */
  playDuration?: number
}

/** 对应 t_banner，首页推荐位 */
export interface Banner {
  id: number
  title: string
  subtitle?: string | null
  imageUrl: string
  /** 1歌曲 2歌单 3歌手 4专辑 */
  targetType: number
  targetId?: number | null
  sort?: number
}

/** 对应 t_download，我的下载记录 */
export interface DownloadRecord {
  id: number
  songId: number
  songName?: string
  singerName?: string
  coverUrl?: string
  audioUrl: string
  duration?: number
  createTime?: string
}

/** 收藏目标类型，对应 t_like.target_type：1歌曲 2歌单 3歌手 */
export const LikeTargetTypeEnum = {
  SONG: 1,
  PLAYLIST: 2,
  SINGER: 3,
} as const

export type LikeTargetTypeValue = (typeof LikeTargetTypeEnum)[keyof typeof LikeTargetTypeEnum]

/** 对应 t_like */
export interface LikeRecord {
  id: number
  userId: number
  targetId: number
  targetType: LikeTargetTypeValue
  targetName?: string
  targetCover?: string
  createTime?: string
}
