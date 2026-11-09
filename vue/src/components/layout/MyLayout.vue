<template>
  <div class="flex flex-col gap-4 md:flex-row md:items-start md:gap-6">
    <!--
      sticky top-[76px] = 顶部导航 60px(--app-header-height) + FrontLayout 的 py-4 的 16px，
      让侧栏停靠后和右侧内容顶部对齐。改 header 高度时这个值要跟着改。
      小屏隐藏侧栏，改用下面可横向滚动的顶部菜单。
    -->
    <aside
      class="sticky top-[76px] hidden w-sidebar shrink-0 overflow-hidden rounded-xl border border-gray-200 bg-white py-2 md:block"
    >
      <el-menu :default-active="activePath" router class="!border-r-0">
        <el-menu-item v-for="item in menus" :key="item.path" :index="`/my/${item.path}`">
          <el-icon>
            <component :is="item.meta?.icon ?? 'Menu'" />
          </el-icon>
          <template #title>{{ item.meta?.title }}</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- 小屏横向菜单 -->
    <div class="overflow-x-auto md:hidden [&::-webkit-scrollbar]:hidden">
      <el-menu
        :default-active="activePath"
        mode="horizontal"
        router
        class="min-w-max !border-b-0 bg-transparent"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="`/my/${item.path}`">
          <el-icon>
            <component :is="item.meta?.icon ?? 'Menu'" />
          </el-icon>
          <template #title>{{ item.meta?.title }}</template>
        </el-menu-item>
      </el-menu>
    </div>

    <!--
      min-w-0 是必须的：flex 子项默认 min-width:auto，不加的话 el-table 会把这一栏撑破。

      这里刻意不使用 .page-container —— 它在 MyLayout 外层（FrontLayout 的 main 里）
      已经生效过，再用一次会叠加出双重 px-4，内容比其它页面窄一圈。
    -->
    <section class="relative min-w-0 flex-1">
      <!--
        FrontLayout 里的 <component :is> 没有 key，在 my 内部切页时复用的是同一个
        MyLayout 实例，那边的过渡不会触发。所以这里要自带一份过渡。
      -->
      <router-view v-slot="{ Component }">
        <transition name="fade-slide">
          <component :is="Component" />
        </transition>
      </router-view>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

import { getMyMenuRoutes } from '@/router'

// 菜单从路由表推导，新增「我的音乐」页面只需在 router/index.ts 里加一条
const menus = getMyMenuRoutes()

const route = useRoute()

// el-menu 的 default-active 是严格字符串相等，路径末尾多一个斜杠高亮就会消失
const activePath = computed(() => route.path.replace(/\/+$/, ''))
</script>
