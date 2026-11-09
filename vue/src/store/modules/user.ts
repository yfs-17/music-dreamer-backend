import { defineStore } from 'pinia'

import {
  getCurrentUser,
  login as loginApi,
  logout as logoutApi,
  register as registerApi,
} from '@/api/auth'
import { RoleEnum, type LoginParams, type RegisterParams, type UserInfo } from '@/types'
import { getToken, removeToken, setToken } from '@/utils/auth'

interface UserState {
  token: string
  userInfo: UserInfo | null
}

interface LoginStatePayload {
  token: string
  expiresIn?: number
  userInfo: UserInfo
  /** 是否持久化登录态；false 时存 sessionStorage，关浏览器即失效 */
  remember?: boolean
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    // 刷新页面后 store 会重建，token 从 localStorage 恢复
    token: getToken(),
    userInfo: null,
  }),

  getters: {
    isLogin: (state) => Boolean(state.token),
    role: (state) => state.userInfo?.role ?? RoleEnum.USER,
    isAdmin: (state) => state.userInfo?.role === RoleEnum.ADMIN,
    isSinger: (state) => state.userInfo?.role === RoleEnum.SINGER,
    /** 优先显示昵称，没设置就退回用户名 */
    displayName: (state) => state.userInfo?.nickname || state.userInfo?.username || '',
  },

  actions: {
    /** 写入登录态。token 同时落到 Web Storage，供 axios 拦截器在组件之外读取 */
    setLoginState({ token, expiresIn, userInfo, remember = true }: LoginStatePayload) {
      this.token = token
      this.userInfo = userInfo
      setToken(token, expiresIn, remember)
    },

    async login(params: LoginParams, remember = true) {
      const result = await loginApi(params)
      this.setLoginState({
        token: result.token,
        expiresIn: result.expiresIn,
        userInfo: result.userInfo,
        remember,
      })
      return result
    },

    /** 注册接口直接返回登录态，不需要再补一次登录请求 */
    async register(params: RegisterParams, remember = true) {
      const result = await registerApi(params)
      this.setLoginState({
        token: result.token,
        expiresIn: result.expiresIn,
        userInfo: result.userInfo,
        remember,
      })
      return result
    },

    /** 拉取当前用户。路由守卫在有 token 但 store 为空时调用 */
    async fetchUserInfo() {
      const info = await getCurrentUser()
      this.userInfo = info
      this.token = getToken()
      return info
    },

    async logout() {
      try {
        await logoutApi()
      } catch {
        // 后端不可用（或 token 已失效）不能把用户卡在"退不出去"的状态，本地照清
      }
      this.resetState()
    },

    resetState() {
      this.token = ''
      this.userInfo = null
      removeToken()
    },
  },

  /**
   * 只持久化 userInfo，用来避免刷新时头像/昵称闪一下。
   * token 由 utils/auth 单独管理，不重复存。
   */
  persist: {
    key: 'music-user',
    pick: ['userInfo'],
  },
})
