/** 对应 t_singer */
export interface Singer {
  id: number
  /** 关联用户 ID（逻辑关联，可能为空） */
  userId?: number
  singerName: string
  avatarUrl?: string
  intro?: string
  region?: string
  followCount?: number
  /** 作品数（冗余字段） */
  songCount?: number
  /** 状态：1正常 0下架 */
  status?: number
  createTime?: string
  updateTime?: string
}

/** 歌手列表项，在实体基础上补上"当前用户是否已关注"，由后端聚合后返回 */
export interface SingerItem extends Singer {
  followed?: boolean
}
