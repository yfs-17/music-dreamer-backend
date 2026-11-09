# 音乐纯享 · 前端

Vue 3 + TypeScript + Vite + Pinia + Vue Router + Element Plus + TailwindCSS + Axios。

当前是**基础架构**：路由、状态、请求层、类型、样式体系、布局都已就位，页面本身只有占位组件。

## 快速开始

```bash
npm install
npm run dev          # http://localhost:5173
```

其他命令：

```bash
npm run type-check   # vue-tsc 类型检查
npm run build        # 类型检查 + 打包
npm run build:only   # 只打包，跳过类型检查
npm run preview      # 预览打包产物
```

## 与后端的对接约定

| 项 | 值 | 来源 |
| --- | --- | --- |
| 网关地址 | `http://127.0.0.1:9000` | `music-gateway/application.yml` |
| 接口前缀 | `/api/<service>/**` | 网关路由断言，`StripPrefix=1` 后转发 |
| 统一响应体 | `{ code, msg, data, timestamp }` | `com.music.common.core.R` |
| 成功码 | `200` | `ResultCode.SUCCESS` |
| 401 | 清 token 并跳登录页 | 网关鉴权过滤器 / `ResultCode.UNAUTHORIZED` |
| 认证头 | `Authorization: Bearer <token>` | `CommonConstants.TOKEN_HEADER` |
| 用户角色 | `1` 普通用户 / `2` 歌手 / `3` 管理员 | `t_user.role` |

开发环境下 `/api` 由 Vite 代理转发到网关（见 `vite.config.ts`），所以 `VITE_API_BASE_URL` 填相对路径 `/api` 即可，不需要处理跨域。

**注意**：网关白名单只放行了 `/api/auth/login` 与 `/api/auth/register`，其余接口都需要 token。因此未登录用户在首页等公开页面调用业务接口时会收到 401，被拦截器送回登录页。若希望全站强制登录，给 `router/index.ts` 里 `/` 这条路由的 meta 加上 `requiresAuth: true`。

## 目录说明

```
src/
├── main.ts                 # 入口：注册 pinia / router / Element Plus / 路由守卫
├── App.vue                 # 根组件，只有 router-view
├── permission.ts           # 路由守卫：登录态、用户信息拉取、角色校验、后台标签页
├── api/
│   ├── request.ts          # axios 实例 + 拦截器 + 拆包后的 request 调用入口
│   └── {auth,music,singer,admin,upload,msg}.ts
├── router/index.ts         # 路由表（前台 / 后台）+ 后台菜单推导
├── store/
│   ├── index.ts            # pinia 实例 + 持久化插件
│   └── modules/{user,player,admin}.ts
├── types/                  # 与后端实体 / VO / DTO 一一对应的 TS 类型
├── utils/{auth,format,validate}.ts
├── assets/styles/index.css # Tailwind 入口 + Element Plus 主题覆盖 + 全局变量
├── components/
│   ├── layout/             # FrontLayout / AdminLayout
│   ├── common/             # 通用组件（待补）
│   └── player/             # 播放器组件（待补）
└── views/                  # 页面（目前均为占位）
```

## 几个刻意的决定

**请求层不用 axios 模块增强，而是导出 `request` 对象。**
`request.get<T>()` 直接返回 `Promise<T>`：响应拦截器负责判定业务码、弹提示、处理 401，`send()` 负责把 `R<T>` 拆成 `data`。这样调用点拿到的类型是真的，不需要到处写 `as`。

```ts
import request from '@/api/request'
import type { Song } from '@/types'

const songs = await request.get<Song[]>('/music/song/hot')
```

**Element Plus 全量引入，图标全局注册。**
包体积大一些，但省掉了按需引入的一堆生成文件与样式缺失问题。后续要优化，可以引入 `unplugin-auto-import` + `unplugin-vue-components`，同时把 `main.ts` 里的 `app.use(ElementPlus)` 和全量图标注册去掉。

**Tailwind 用 v3（配置文件式）而不是 v4。**
`tailwind.config.js` 里能集中定义品牌色、间距等 token，和 Element Plus 的 CSS 变量覆盖放在一起更好对。主题色 `#ec4141` 在两处保持同步：`tailwind.config.js` 的 `colors.brand` 与 `assets/styles/index.css` 的 `--el-color-primary` 系列。

**token 存在 localStorage 而不是只放在 Pinia 里。**
axios 拦截器和路由守卫都需要在组件之外读到它，走 store 会引入循环依赖。Pinia 里的 `token` 只是这份数据的内存镜像，`utils/auth.ts` 是唯一的写入方。

**播放器状态与 `<audio>` 元素分离。**
`store/modules/player.ts` 只维护数据（列表、下标、进度、音量、模式）；真正的 `<audio>` 元素由 `components/player` 下的组件持有，监听 `currentSong` 变化后调用 `play()`，并把 `timeupdate` / `loadedmetadata` 事件回写进 store。

## 待办

- [ ] `components/common`、`components/player` 下的组件
- [ ] `views/` 下 19 个占位页面
- [ ] `api/` 里除 `auth` 外的模块：各文件头部注释列出了待实现接口的约定路径，后端补齐后照此实现
- [ ] 顶部加载进度条（`permission.ts` 的 `afterEach` 已留位）
- [ ] 后台标签页 UI（`store/modules/admin.ts` 的 `tabs` 已就绪）
