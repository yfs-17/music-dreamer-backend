/** 角色，对应 t_user.role：1普通用户 2歌手 3管理员 */
export const RoleEnum = {
  USER: 1,
  SINGER: 2,
  ADMIN: 3,
} as const

export type RoleValue = (typeof RoleEnum)[keyof typeof RoleEnum]

export const ROLE_LABELS: Record<RoleValue, string> = {
  [RoleEnum.USER]: '普通用户',
  [RoleEnum.SINGER]: '歌手',
  [RoleEnum.ADMIN]: '管理员',
}

/** 性别，对应 t_user.gender：0未知 1男 2女 */
export const GenderEnum = {
  UNKNOWN: 0,
  MALE: 1,
  FEMALE: 2,
} as const

export type GenderValue = (typeof GenderEnum)[keyof typeof GenderEnum]

/** 账号状态，对应 t_user.status：1正常 0禁用 */
export const UserStatusEnum = {
  DISABLED: 0,
  NORMAL: 1,
} as const

/** 对外暴露的用户信息，对应 com.music.auth.vo.UserInfoVO */
export interface UserInfo {
  id: number
  username: string
  nickname?: string
  avatarUrl?: string
  email?: string
  phone?: string
  gender?: GenderValue
  /** 生日，yyyy-MM-dd */
  birthday?: string
  role: RoleValue
  signature?: string
}

/** 后台用户管理列表行，对应 t_user 全字段（不含 password） */
export interface UserItem {
  id: number
  username: string
  nickname?: string
  avatarUrl?: string
  email?: string
  phone?: string
  gender?: GenderValue
  birthday?: string
  signature?: string
  role: RoleValue
  status: number
  createTime?: string
  updateTime?: string
}

/** 对应 com.music.auth.dto.LoginDTO：登录只支持用户名 + 密码 */
export interface LoginParams {
  username: string
  password: string
}

/** 对应 com.music.auth.vo.LoginVO */
export interface LoginResult {
  token: string
  /** 固定为 Bearer */
  tokenType: string
  /** 有效期（秒） */
  expiresIn: number
  userInfo: UserInfo
}

/**
 * 对应 com.music.auth.dto.RegisterDTO。确认密码只在表单层校验，不发给后端。
 * 昵称 / 邮箱 / 手机号选填，不传时由后端随机生成。
 */
export interface RegisterParams {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
}
