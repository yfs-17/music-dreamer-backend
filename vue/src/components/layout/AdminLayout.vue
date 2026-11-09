<template>
  <el-container class="h-screen">
    <!-- 侧边栏 -->
    <!-- 小屏隐藏侧栏，改用顶栏下拉菜单导航 -->
    <el-aside
      :width="adminStore.sidebarWidth"
      class="hidden flex-col overflow-hidden border-r border-gray-200 bg-white transition-[width] duration-200 sm:flex"
    >
      <div
        class="flex h-[60px] shrink-0 items-center justify-center border-b border-gray-200 text-base font-semibold text-brand"
      >
        {{ adminStore.sidebarCollapsed ? '后台' : '音乐纯享 · 后台' }}
      </div>

      <el-scrollbar>
        <el-menu
          :default-active="route.path"
          :collapse="adminStore.sidebarCollapsed"
          :collapse-transition="false"
          router
          class="!border-r-0"
        >
          <el-menu-item
            v-for="item in menus"
            :key="item.path"
            :index="`/admin/${item.path}`"
          >
            <el-icon>
              <component :is="item.meta?.icon ?? 'Menu'" />
            </el-icon>
            <template #title>{{ item.meta?.title }}</template>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header
        class="flex h-[60px] items-center justify-between border-b border-gray-200 bg-white"
      >
        <div class="flex items-center gap-3">
          <el-button link class="hidden sm:inline-flex" @click="adminStore.toggleSidebar()">
            <el-icon :size="18">
              <component :is="adminStore.sidebarCollapsed ? 'Expand' : 'Fold'" />
            </el-icon>
          </el-button>

          <el-dropdown class="sm:hidden" trigger="click" @command="handleMenuCommand">
            <el-button link>
              <el-icon :size="18"><Menu /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="item in menus"
                  :key="item.path"
                  :command="`/admin/${item.path}`"
                >
                  {{ item.meta?.title }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <span class="text-sm text-gray-500">{{ route.meta.title ?? '' }}</span>
        </div>

        <div class="flex items-center gap-2">
          <span class="hidden text-sm text-gray-600 sm:inline">{{ userStore.displayName }}</span>
          <el-button link type="danger" @click="handleLogout">退出</el-button>
        </div>
      </el-header>

      <el-main class="bg-gray-50">
        <div class="relative">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'

import { getAdminMenuRoutes } from '@/router'
import { useAdminStore } from '@/store/modules/admin'
import { useUserStore } from '@/store/modules/user'

// 菜单从路由表推导，新增后台页面只需在 router/index.ts 里加一条
const menus = getAdminMenuRoutes()

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()
const userStore = useUserStore()

function handleMenuCommand(path: string): void {
  router.push(path)
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  await userStore.logout()
  adminStore.clearTabs()
  router.push('/login')
}
</script>
