<template>
  <!-- 有 to 就渲染成 router-link，没有就退化成 div。to 为 undefined 时 Vue 会省略该属性 -->
  <component :is="to ? RouterLink : 'div'" :to="to" class="group block min-w-0">
    <div class="relative">
      <CoverImage
        :src="cover"
        :alt="title"
        size="cover"
        :rounded="round ? 'full' : 'xl'"
        :icon="round ? 'Mic' : 'Headset'"
        playable
        @play="emit('play')"
      />

      <span
        v-if="badge"
        class="absolute right-1.5 top-1.5 rounded-full bg-black/50 px-2 py-0.5 text-[11px] leading-4 text-white"
      >
        {{ badge }}
      </span>
    </div>

    <p class="mt-2 truncate text-sm text-gray-900 transition group-hover:text-brand" :class="alignClass">
      <slot name="title">{{ title }}</slot>
    </p>
    <p v-if="subtitle" class="mt-0.5 truncate text-xs text-gray-500" :class="alignClass">
      {{ subtitle }}
    </p>

    <!-- 歌手关注等额外操作；放在 RouterLink 内部时，调用方需自行 @click.stop -->
    <slot name="footer" />
  </component>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, type RouteLocationRaw } from 'vue-router'

import CoverImage from './CoverImage.vue'

const props = withDefaults(
  defineProps<{
    title: string
    subtitle?: string
    cover?: string
    /** 有值时整张卡片可点击跳转 */
    to?: RouteLocationRaw
    /** 封面右上角角标，例如播放量 */
    badge?: string
    /** 圆形封面，歌手用 */
    round?: boolean
  }>(),
  {
    subtitle: '',
    cover: '',
    to: undefined,
    badge: '',
    round: false,
  },
)

const emit = defineEmits<{ play: [] }>()

const alignClass = computed(() => (props.round ? 'text-center' : ''))
</script>
