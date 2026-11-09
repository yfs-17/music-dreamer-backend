<template>
  <div class="flex h-full flex-col">
    <div class="flex shrink-0 items-center justify-between border-b border-gray-200 px-4 py-3">
      <span class="text-sm text-gray-900">
        播放列表
        <span class="text-xs text-gray-400">（{{ songs.length }} 首）</span>
      </span>
      <el-button v-if="songs.length" link size="small" type="danger" @click="emit('clear')">
        清空
      </el-button>
    </div>

    <div v-if="!songs.length" class="flex flex-1 items-center justify-center">
      <EmptyState description="播放列表是空的" :image-size="72" />
    </div>

    <el-scrollbar v-else class="flex-1">
      <ul>
        <li
          v-for="(song, index) in songs"
          :key="song.id"
          class="group flex cursor-pointer items-center gap-2 px-4 py-2 transition hover:bg-gray-50"
          :class="index === currentIndex ? 'bg-brand-50' : ''"
          @click="emit('select', index)"
        >
          <span class="w-5 shrink-0 text-center text-xs text-gray-400">{{ index + 1 }}</span>

          <div class="min-w-0 flex-1">
            <p class="truncate text-sm" :class="index === currentIndex ? 'text-brand' : 'text-gray-900'">
              {{ song.songName }}
            </p>
            <p class="truncate text-xs text-gray-500">{{ song.singerName || '未知歌手' }}</p>
          </div>

          <span class="shrink-0 text-xs text-gray-400">{{ formatDuration(song.duration) }}</span>

          <el-button
            link
            size="small"
            class="opacity-0 transition group-hover:opacity-100"
            :title="'从列表移除'"
            @click.stop="emit('remove', index)"
          >
            <el-icon :size="14"><Close /></el-icon>
          </el-button>
        </li>
      </ul>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import type { Song } from '@/types'
import { formatDuration } from '@/utils/format'
import EmptyState from '@/components/common/EmptyState.vue'

withDefaults(
  defineProps<{
    songs: Song[]
    currentIndex: number
  }>(),
  {
    currentIndex: -1,
  },
)

const emit = defineEmits<{
  select: [index: number]
  remove: [index: number]
  clear: []
}>()
</script>
