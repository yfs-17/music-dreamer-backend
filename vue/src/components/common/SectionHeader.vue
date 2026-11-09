<template>
  <div class="mb-4 flex items-end justify-between gap-4">
    <div class="flex min-w-0 items-center gap-2">
      <span class="h-5 w-1 shrink-0 rounded bg-brand" />
      <h2 class="truncate text-xl font-semibold text-gray-900">{{ title }}</h2>
      <span v-if="subtitle" class="truncate text-xs text-gray-400">{{ subtitle }}</span>
    </div>

    <div class="flex shrink-0 items-center gap-2">
      <slot name="extra" />

      <router-link
        v-if="moreTo"
        :to="moreTo"
        class="inline-flex items-center gap-0.5 text-xs text-gray-500 transition hover:text-brand"
      >
        {{ moreText }}
        <el-icon :size="12"><ArrowRight /></el-icon>
      </router-link>

      <el-button v-else-if="showMore" link size="small" @click="emit('more')">
        {{ moreText }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'

withDefaults(
  defineProps<{
    title: string
    subtitle?: string
    moreText?: string
    /** 有值时渲染成链接，"更多"跳转到该路由 */
    moreTo?: RouteLocationRaw
    /** 没有 moreTo 时，用它渲染成触发 more 事件的按钮 */
    showMore?: boolean
  }>(),
  {
    subtitle: '',
    moreText: '更多',
    moreTo: undefined,
    showMore: false,
  },
)

const emit = defineEmits<{ more: [] }>()
</script>
