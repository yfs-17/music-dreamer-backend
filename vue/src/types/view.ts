/**
 * 前端视图模型：后端实体到页面展示之间的中间层，不对应任何一张表。
 *
 * 存在的理由：SongList 要同时服务「我喜欢 / 最近播放 / 我的下载 / 歌单详情」，
 * 数据源分别是 SongItem / PlayHistory / DownloadTask / PlaylistSong，字段名和可选性都不一致。
 * 与其在组件里写联合类型分支，不如定一个统一的行结构，由各页面自己映射过来。
 */

/** SongList 的统一行结构 */
export interface SongRow {
  id: number
  songName: string
  singerName?: string
  albumName?: string
  coverUrl?: string
  /** 时长（秒） */
  duration?: number
  liked?: boolean
  /** 附加列的文本：最近播放放收听时间，我的下载放文件大小 */
  extra?: string
}

/**
 * 下载状态。下载是纯前端能力，后端没有对应实体——
 * t_file 只记录已上传的文件，t_history 是播放历史，都不是下载。
 */
export const DownloadStatusEnum = {
  WAITING: 0,
  DOWNLOADING: 1,
  PAUSED: 2,
  DONE: 3,
  FAILED: 4,
} as const

export type DownloadStatusValue = (typeof DownloadStatusEnum)[keyof typeof DownloadStatusEnum]

export const DOWNLOAD_STATUS_LABELS: Record<DownloadStatusValue, string> = {
  [DownloadStatusEnum.WAITING]: '等待中',
  [DownloadStatusEnum.DOWNLOADING]: '下载中',
  [DownloadStatusEnum.PAUSED]: '已暂停',
  [DownloadStatusEnum.DONE]: '已完成',
  [DownloadStatusEnum.FAILED]: '下载失败',
}

export interface DownloadTask {
  songId: number
  songName: string
  singerName?: string
  coverUrl?: string
  /** 音源，取自 Song.audioUrl */
  audioUrl: string
  /** 字节 */
  fileSize?: number
  /** 0-100 */
  progress: number
  status: DownloadStatusValue
  createdAt: string
}
