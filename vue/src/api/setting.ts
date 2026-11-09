import request from './request'

/**
 * 用户设置服务，网关路由前缀 /api/setting/**（StripPrefix=1 后到服务端是 /setting/**）。
 * 全部需要登录；没有设置记录时后端返回一套默认值。
 */

export interface UserSetting {
  userId: number
  /** 0 顺序 1 单曲 2 随机 */
  playMode: number
  /** 音量 0-100 */
  volume: number
  lyricFontSize: number
  theme: string
  updateTime?: string
}

export interface SettingSaveParams {
  playMode?: number
  volume?: number
  lyricFontSize?: number
  theme?: string
}

export function getMySetting() {
  return request.get<UserSetting>('/setting/me')
}

/** 局部更新，只提交传了的字段 */
export function saveSetting(data: SettingSaveParams) {
  return request.put<UserSetting>('/setting/me', data)
}
