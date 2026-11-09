import request from './request'
import type { LoginParams, LoginResult, RegisterParams, UserInfo } from '@/types'

/**
 * 认证服务，网关路由前缀 /api/auth/**（StripPrefix=1 后到服务端是 /auth/**）。
 * 这几个接口后端已实现，见 MusicAuthController。
 */

/** 登录。只支持用户名 + 密码 */
export function login(data: LoginParams) {
  return request.post<LoginResult>('/auth/login', data)
}

/** 注册。注册成功直接返回登录态；昵称/邮箱/手机号不传时由后端随机生成 */
export function register(data: RegisterParams) {
  return request.post<LoginResult>('/auth/register', data)
}

/** 退出登录。后端会把该 token 的 jti 写入 Redis 黑名单，网关随后拒绝它 */
export function logout() {
  return request.post<void>('/auth/logout')
}

/** 获取当前登录用户。userId 由网关校验 token 后写入请求头 */
export function getCurrentUser() {
  return request.get<UserInfo>('/auth/me')
}

/**
 * 修改个人资料（局部更新）。
 * 后端接受 nickname / avatarUrl / email / phone / gender / birthday / signature，
 * 邮箱和手机号会校验格式与全局唯一性。空串表示清空字段，不传表示不改。
 */
export interface UpdateProfileParams {
  nickname?: string
  avatarUrl?: string
  email?: string
  phone?: string
  gender?: number
  birthday?: string
  signature?: string
}

export function updateProfile(data: UpdateProfileParams) {
  return request.patch<UserInfo>('/auth/profile', data)
}

/** 修改密码。成功后当前 token 被拉黑，客户端必须清掉登录态并跳登录页 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<void>('/auth/password', data)
}

/** 健康检查，用于排查网关路由是否打通 */
export function pingAuth() {
  return request.get<string>('/auth/ping')
}
