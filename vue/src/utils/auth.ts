const TOKEN_KEY = 'music-dreamer-token'
const TOKEN_EXPIRE_KEY = 'music-dreamer-token-expire'

/**
 * token 用 Web Storage 存，而不是只放在 Pinia 里。
 * 原因是 axios 拦截器和路由守卫都需要在组件之外读到它，
 * 走一层 store 会引入循环依赖。Pinia 里的 token 只是这份数据的内存镜像。
 *
 * 「记住我」勾选存 localStorage（关浏览器仍在），不勾选存 sessionStorage
 * （当前标签页内刷新仍有效，关闭浏览器即失效）。
 */
const TOKEN_STORAGES: readonly Storage[] = [localStorage, sessionStorage]

/** 两个存储都可能持有旧值，读取时 localStorage 优先（setToken 会清掉另一边） */
function readItem(key: string): string | null {
  return localStorage.getItem(key) ?? sessionStorage.getItem(key)
}

export function getToken(): string {
  return readItem(TOKEN_KEY) ?? ''
}

/**
 * @param expiresIn 有效期（秒），来自 LoginVO.expiresIn
 * @param remember  是否记住登录态，对应登录页的「记住我」
 */
export function setToken(token: string, expiresIn?: number, remember = true): void {
  const storage = remember ? localStorage : sessionStorage
  const other = remember ? sessionStorage : localStorage

  // 先清掉另一侧，避免两处同时存在旧 token 时 getToken 读到过期的那一份
  other.removeItem(TOKEN_KEY)
  other.removeItem(TOKEN_EXPIRE_KEY)
  storage.removeItem(TOKEN_EXPIRE_KEY)

  storage.setItem(TOKEN_KEY, token)
  if (expiresIn && expiresIn > 0) {
    storage.setItem(TOKEN_EXPIRE_KEY, String(Date.now() + expiresIn * 1000))
  }
}

export function removeToken(): void {
  for (const storage of TOKEN_STORAGES) {
    storage.removeItem(TOKEN_KEY)
    storage.removeItem(TOKEN_EXPIRE_KEY)
  }
}

/** 本地过期预判，避免明显过期的 token 还去发一次请求。最终以服务端 401 为准 */
export function isTokenExpired(): boolean {
  const expireAt = readItem(TOKEN_EXPIRE_KEY)
  if (!expireAt) {
    return false
  }
  return Date.now() >= Number(expireAt)
}

/** 拼成后端要求的 Authorization 头值 */
export function buildAuthHeader(token = getToken()): string {
  return token ? `Bearer ${token}` : ''
}
