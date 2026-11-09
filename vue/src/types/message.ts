/** 消息类型，对应 t_message.type：1系统通知 2歌曲审核 3互动消息 */
export const MessageTypeEnum = {
  SYSTEM: 1,
  SONG_AUDIT: 2,
  INTERACTION: 3,
} as const

export type MessageTypeValue = (typeof MessageTypeEnum)[keyof typeof MessageTypeEnum]

export const MESSAGE_TYPE_LABELS: Record<MessageTypeValue, string> = {
  [MessageTypeEnum.SYSTEM]: '系统通知',
  [MessageTypeEnum.SONG_AUDIT]: '歌曲审核',
  [MessageTypeEnum.INTERACTION]: '互动消息',
}

/** 对应 t_message */
export interface Message {
  id: number
  userId: number
  title: string
  content?: string
  type: MessageTypeValue
  /** 是否已读：0未读 1已读 */
  isRead: number
  createTime?: string
}

/** 对应 t_notice，站点公告 */
export interface Notice {
  id: number
  adminId: number
  adminName?: string
  title: string
  content: string
  /** 状态：1发布 0草稿 */
  status?: number
  createTime?: string
  updateTime?: string
}
