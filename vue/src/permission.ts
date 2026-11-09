import { ElMessage } from 'element-plus'

import router from '@/router'
import pinia from '@/store'
import { useAdminStore } from '@/store/modules/admin'
import { useUserStore } from '@/store/modules/user'
import { getToken, isTokenExpired, removeToken } from '@/utils/auth'

const APP_TITLE = import.meta.env.VITE_APP_TITLE

router.beforeEach(async (to) => {
  document.title = to.meta.title ? `${to.meta.title} - ${APP_TITLE}` : APP_TITLE

  // 本地已能判定过期的 token 直接清掉，省一次必然 401 的请求
  if (getToken() && isTokenExpired()) {
    removeToken()
  }

  const token = getToken()

  if (!token) {
    // 默认公开，只有显式标了 requiresAuth 的页面才拦
    if (to.meta.requiresAuth !== true) {
      return true
    }
    return {
      path: '/login',
      query: to.fullPath === '/' ? undefined : { redirect: to.fullPath },
    }
  }

  // 已登录还想去登录页，送回首页
  if (to.path === '/login') {
    return { path: '/' }
  }

  const userStore = useUserStore(pinia)

  // 刷新页面后 store 会重建，这里用 token 换一次用户信息
  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      // 拉取失败说明 token 已不可用（过期 / 被登出），清干净再回登录页
      userStore.resetState()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  // roles 从 /admin 父路由继承下来，子路由不必重复声明
  const roles = to.meta.roles
  if (roles?.length && !roles.includes(userStore.role)) {
    ElMessage.error('没有权限访问该页面')
    return { path: '/404' }
  }

  // 进入后台时登记标签页
  if (to.path.startsWith('/admin') && to.meta.title) {
    useAdminStore(pinia).addTab({ path: to.path, title: to.meta.title })
  }

  return true
})

router.afterEach(() => {
  // 预留给顶部进度条 / 埋点
})
