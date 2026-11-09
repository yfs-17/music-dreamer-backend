import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

import AdminLayout from '@/components/layout/AdminLayout.vue'
import FrontLayout from '@/components/layout/FrontLayout.vue'
import MyLayout from '@/components/layout/MyLayout.vue'
import { RoleEnum, type RoleValue } from '@/types'

/**
 * 路由 meta 约定。声明在这里之后，所有 to.meta.xxx 都有类型提示。
 */
declare module 'vue-router' {
  interface RouteMeta {
    /** 页面标题，用于 document.title 和后台标签页 */
    title?: string
    /**
     * 是否必须登录。默认 false（不写即公开）。
     * 注意：网关白名单里只有 /api/auth/login 与 /api/auth/register，
     * 公开页面上的业务接口未登录时仍会 401，拦截器会把用户送回登录页。
     */
    requiresAuth?: boolean
    /** 允许访问的角色。子路由会继承父路由的 meta，/admin 下的页面不必重复写 */
    roles?: RoleValue[]
    /**
     * 侧边栏图标，值为 @element-plus/icons-vue 的组件名（已在 main.ts 全局注册）。
     * 注意图标名拼错不会编译报错，只会静默渲染成空标签。
     */
    icon?: string
    /** 不在侧边栏菜单中展示。前台「我的音乐」与后台侧边栏共用这个约定 */
    hidden?: boolean
  }
}

const routes: RouteRecordRaw[] = [
  /* ------------------------------ 前台 ------------------------------ */
  {
    path: '/',
    component: FrontLayout,
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/front/home/index.vue'),
        meta: { title: '推荐' },
      },
      {
        path: 'singer',
        name: 'Singer',
        component: () => import('@/views/front/singer/index.vue'),
        meta: { title: '歌手' },
      },
      {
        path: 'singer/:id',
        name: 'SingerDetail',
        component: () => import('@/views/front/singer/detail.vue'),
        meta: { title: '歌手详情' },
      },
      {
        path: 'album/:id',
        name: 'AlbumDetail',
        component: () => import('@/views/front/album/detail.vue'),
        meta: { title: '专辑详情' },
      },
      {
        path: 'rank',
        name: 'Rank',
        component: () => import('@/views/front/rank/index.vue'),
        meta: { title: '排行榜' },
      },
      {
        path: 'playlist',
        name: 'Playlist',
        component: () => import('@/views/front/playlist/index.vue'),
        meta: { title: '歌单' },
      },
      {
        path: 'playlist/:id',
        name: 'PlaylistDetail',
        component: () => import('@/views/front/playlist/detail.vue'),
        meta: { title: '歌单详情' },
      },
      {
        path: 'player',
        name: 'PlayerPage',
        component: () => import('@/views/front/player/index.vue'),
        meta: { title: '正在播放' },
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/front/search/index.vue'),
        meta: { title: '搜索' },
      },
      {
        // 挂 MyLayout：渲染链变成 FrontLayout → MyLayout → 子页面，
        // 子页面在 MyLayout 自己的 router-view 里渲染，左侧菜单得以常驻。
        // 菜单顺序就是下面 children 的顺序（菜单由路由表推导）。
        path: 'my',
        component: MyLayout,
        redirect: '/my/profile',
        children: [
          {
            path: 'profile',
            name: 'MyProfile',
            component: () => import('@/views/front/my/profile.vue'),
            meta: { title: '个人资料', requiresAuth: true, icon: 'Postcard' },
          },
          {
            path: 'recent',
            name: 'MyRecent',
            component: () => import('@/views/front/my/recent.vue'),
            meta: { title: '最近播放', requiresAuth: true, icon: 'Clock' },
          },
          {
            path: 'download',
            name: 'MyDownload',
            component: () => import('@/views/front/my/download.vue'),
            meta: { title: '我的下载', requiresAuth: true, icon: 'Download' },
          },
          {
            path: 'collect',
            name: 'MyCollect',
            component: () => import('@/views/front/my/myCollect.vue'),
            meta: { title: '我的收藏', requiresAuth: true, icon: 'Collection' },
          },
          {
            path: 'playlist',
            name: 'MyPlaylist',
            component: () => import('@/views/front/my/myPlaylist.vue'),
            meta: { title: '我的歌单', requiresAuth: true, icon: 'List' },
          },
          {
            path: 'message',
            name: 'MyMessage',
            component: () => import('@/views/front/my/message.vue'),
            meta: { title: '消息通知', requiresAuth: true, icon: 'Bell' },
          },
          {
            path: 'setting',
            name: 'MySetting',
            component: () => import('@/views/front/my/setting.vue'),
            meta: { title: '设置', requiresAuth: true, icon: 'Setting' },
          },
        ],
      },
    ],
  },

  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/front/login/index.vue'),
    meta: { title: '登录' },
  },

  /* ------------------------------ 后台 ------------------------------ */
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, roles: [RoleEnum.ADMIN] },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '数据统计', icon: 'DataLine' },
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' },
      },
      {
        path: 'singer',
        name: 'AdminSinger',
        component: () => import('@/views/admin/singer/index.vue'),
        meta: { title: '歌手管理', icon: 'Microphone' },
      },
      {
        path: 'album',
        name: 'AdminAlbum',
        component: () => import('@/views/admin/album/index.vue'),
        meta: { title: '专辑管理', icon: 'Files' },
      },
      {
        path: 'music',
        name: 'AdminMusic',
        component: () => import('@/views/admin/music/index.vue'),
        meta: { title: '歌曲管理', icon: 'Headset' },
      },
      {
        path: 'playlist',
        name: 'AdminPlaylist',
        component: () => import('@/views/admin/playlist/index.vue'),
        meta: { title: '歌单管理', icon: 'List' },
      },
      {
        path: 'notice',
        name: 'AdminNotice',
        component: () => import('@/views/admin/notice/index.vue'),
        meta: { title: '公告管理', icon: 'Bell' },
      },
      {
        path: 'message',
        name: 'AdminMessage',
        component: () => import('@/views/admin/message/index.vue'),
        meta: { title: '消息推送', icon: 'ChatDotRound' },
      },
    ],
  },

  /* ------------------------------ 兜底 ------------------------------ */
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
  },
]

/** 后台侧边栏菜单直接从路由表推导，避免菜单和路由两处维护 */
export function getAdminMenuRoutes(): RouteRecordRaw[] {
  const adminRoute = routes.find((route) => route.path === '/admin')
  return (adminRoute?.children ?? []).filter((route) => !route.meta?.hidden)
}

/**
 * 前台「我的音乐」左侧菜单，同样从路由表推导。
 *
 * 和 getAdminMenuRoutes 的区别：/admin 是顶层路由，path 是绝对值；
 * 而 my 嵌在 / 的 children 里，path 是相对值 'my'。
 * 照抄上面那个写法会得到空数组，菜单渲染不出来。
 */
export function getMyMenuRoutes(): RouteRecordRaw[] {
  const frontRoute = routes.find((route) => route.path === '/')
  const myRoute = frontRoute?.children?.find((route) => route.path === 'my')
  return (myRoute?.children ?? []).filter((route) => !route.meta?.hidden)
}

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_PUBLIC_PATH),
  routes,
  scrollBehavior: (_to, _from, savedPosition) => savedPosition ?? { top: 0 },
})

export default router
