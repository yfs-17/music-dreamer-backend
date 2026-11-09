/** 文件类型，对应 t_file.file_type：1音频 2封面 3歌词 4头像 */
export const FileTypeEnum = {
  AUDIO: 1,
  COVER: 2,
  LYRIC: 3,
  AVATAR: 4,
} as const

export type FileTypeValue = (typeof FileTypeEnum)[keyof typeof FileTypeEnum]

/** 对应 t_file */
export interface FileRecord {
  id: number
  /** 原始文件名 */
  fileName: string
  /** 访问 URL */
  fileUrl: string
  fileType: FileTypeValue
  /** 字节 */
  fileSize?: number
  uploaderId?: number
  createTime?: string
}

/** 用户偏好设置，对应 t_user_setting */
export interface UserSetting {
  id: number
  userId: number
  /** 播放模式：0顺序 1单曲 2随机 */
  playMode: number
  /** 音量 0-100 */
  volume: number
  lyricFontSize: number
  theme: string
  createTime?: string
  updateTime?: string
}
