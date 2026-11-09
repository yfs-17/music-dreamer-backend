<template>
  <div class="flex min-h-screen flex-col bg-gray-50">
    <!-- 顶部导航。内容变多后抽成 components/layout/FrontHeader.vue -->
    <header
      class="sticky top-0 z-header h-[60px] shrink-0 border-b border-gray-200 bg-white/95 backdrop-blur"
    >
      <div class="page-container flex h-full items-center justify-between gap-2 sm:gap-4">
        <!-- 左：品牌 + 搜索。搜索框窄屏隐藏，避免和导航挤在一起 -->
        <div class="flex min-w-0 shrink-0 items-center gap-4">
          <router-link to="/home" class="shrink-0 text-base font-semibold text-brand sm:text-lg">
            音乐纯享
          </router-link>

          <el-input
            v-model="keyword"
            class="hidden w-[220px] md:block"
            placeholder="搜索音乐 / 歌手 / 歌单"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <!-- 窄屏导航横向滚动，不换行、不显示滚动条 -->
        <nav
          class="flex min-w-0 items-center gap-1 overflow-x-auto whitespace-nowrap text-sm [&::-webkit-scrollbar]:hidden"
        >
          <router-link
            v-for="item in NAV_ITEMS"
            :key="item.path"
            :to="item.path"
            class="rounded px-2 py-1.5 transition sm:px-3"
            :class="
              isNavActive(item.path)
                ? 'bg-brand-50 font-medium text-brand'
                : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
            "
          >
            {{ item.title }}
          </router-link>
        </nav>

        <div class="flex shrink-0 items-center gap-2 text-sm">
          <template v-if="userStore.isLogin">
            <router-link
              to="/my/profile"
              class="flex items-center gap-2 text-gray-600 transition hover:text-brand"
            >
              <el-avatar :size="28" :src="userStore.userInfo?.avatarUrl">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="hidden max-w-[120px] truncate md:inline">{{ userStore.displayName }}</span>
            </router-link>
            <el-button link type="danger" @click="handleLogout">退出</el-button>
          </template>

          <router-link v-else to="/login" class="text-brand">登录 / 注册</router-link>
        </div>
      </div>
    </header>

    <main class="flex-1 pb-[88px]">
      <div class="page-container py-4">
        <!-- relative 给离场页的 position:absolute 提供定位参照，避免切页时高度塌陷 -->
        <div class="relative">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </div>
    </main>

    <!-- 高度由 h-player(72px) 决定，main 的 pb-[88px] 就是按它 + 16px 余量算的 -->
    <footer class="fixed inset-x-0 bottom-0 z-player h-player border-t border-gray-200 bg-white">
      <PlayerBar />
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'

import PlayerBar from '@/components/player/PlayerBar.vue'
import { useUserStore } from '@/store/modules/user'

const NAV_ITEMS = [
  { path: '/home', title: '推荐' },
  { path: '/rank', title: '排行榜' },
  { path: '/playlist', title: '歌单' },
  { path: '/singer', title: '歌手' },
]

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const keyword = ref('')

/**
 * 搜索框只负责跳转到搜索页并带上关键词，真正的查询由搜索页发起。
 * el-input 没有把 keyup 声明成 emit，所以 @keyup.enter 是冒泡到组件根元素生效的。
 */
function handleSearch(): void {
  const value = keyword.value.trim()
  if (!value) {
    return
  }
  router.push({ path: '/search', query: { keyword: value } })
}

/** 顶部导航高亮：当前路径与导航项完全一致才高亮 */
function isNavActive(path: string): boolean {
  return route.path === path
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  } catch {
    // 用户点了取消
    return
  }
  await userStore.logout()
  router.push('/login')
}
</script>
