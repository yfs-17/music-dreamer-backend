<template>
  <div ref="containerRef" class="h-full">
    <!-- 没有 LRC 文本说明这首歌是纯音乐，不要显示成"接口缺失" -->
    <div v-if="!lines.length" class="flex h-full flex-col items-center justify-center gap-3">
      <el-icon :size="52" class="text-gray-300"><Headset /></el-icon>
      <p class="text-sm text-gray-500">纯音乐，请欣赏</p>
    </div>

    <div v-else class="space-y-3 py-4 text-center">
      <p
        v-for="(line, index) in lines"
        :key="`${line.time}-${index}`"
        class="transition-colors duration-200"
        :class="index === activeIndex ? 'font-medium text-brand' : 'text-gray-500'"
        :style="{ fontSize: `${fontSize}px` }"
      >
        {{ line.text || '♪' }}
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'

import { parseLyric } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    /** 原始 LRC 文本，取自 Song.lyricText */
    lyric?: string
    /** 当前播放进度（秒） */
    currentTime?: number
    fontSize?: number
  }>(),
  {
    lyric: '',
    currentTime: 0,
    fontSize: 16,
  },
)

const lines = computed(() => parseLyric(props.lyric))

/** 最后一条起始时间不晚于当前进度的歌词 */
const activeIndex = computed(() => {
  let index = -1
  for (let i = 0; i < lines.value.length; i += 1) {
    if (lines.value[i].time <= props.currentTime) {
      index = i
    } else {
      break
    }
  }
  return index
})

const containerRef = ref<HTMLElement>()

/**
 * 当前行滚动到歌词区中间。
 * 滚动容器由父组件提供（player/index.vue 里的 overflow-y-auto），
 * 这里不自己加 overflow，避免出现双层滚动条。
 */
watch(activeIndex, async (index) => {
  if (index < 0) {
    return
  }
  await nextTick()
  const line = containerRef.value?.querySelectorAll<HTMLElement>('p')[index]
  const scroller = containerRef.value?.closest<HTMLElement>('.overflow-y-auto')
  if (!line || !scroller || scroller.scrollHeight <= scroller.clientHeight) {
    return
  }
  const offset =
    line.getBoundingClientRect().top -
    scroller.getBoundingClientRect().top -
    (scroller.clientHeight - line.clientHeight) / 2
  scroller.scrollTo({ top: Math.max(0, scroller.scrollTop + offset), behavior: 'smooth' })
})
</script>
