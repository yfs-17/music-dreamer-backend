<template>
  <div>
    <!-- 播放器 store 初始为空，所以默认走这个分支 -->
    <div v-if="playerStore.isEmpty" class="card">
      <EmptyState description="还没有正在播放的歌曲" :image-size="100">
        <el-button type="primary" @click="router.push('/home')">去发现音乐</el-button>
      </EmptyState>
    </div>

    <div v-else class="space-y-8">
      <div class="grid gap-8 lg:grid-cols-[360px_1fr]">
        <!-- 左：封面 + 信息 -->
        <div>
          <CoverImage
            :src="currentSong?.coverUrl"
            :alt="currentSong?.songName"
            size="cover"
            rounded="xl"
          />

          <h1 class="mt-5 truncate text-2xl font-semibold text-gray-900">
            {{ currentSong?.songName }}
          </h1>
          <p class="mt-1 truncate text-sm text-gray-500">
            {{ currentSong?.singerName || '未知歌手' }}
            <span v-if="currentSong?.albumName"> · {{ currentSong.albumName }}</span>
          </p>

          <el-button
            class="mt-4"
            size="small"
            :type="liked ? 'primary' : 'default'"
            plain
            @click="handleToggleLike"
          >
            <el-icon class="mr-1">
              <component :is="liked ? 'StarFilled' : 'Star'" />
            </el-icon>
            {{ liked ? '已收藏' : '收藏' }}
          </el-button>

          <div class="mt-5 flex items-center gap-2">
            <span class="w-10 shrink-0 text-right text-xs tabular-nums text-gray-400">
              {{ formatDuration(playerStore.currentTime) }}
            </span>
            <el-slider
              class="flex-1"
              :model-value="playerStore.currentTime"
              :max="playerStore.duration || 1"
              :show-tooltip="false"
              @update:model-value="handleSeek"
            />
            <span class="w-10 shrink-0 text-xs tabular-nums text-gray-400">
              {{ formatDuration(playerStore.duration) }}
            </span>
          </div>
        </div>

        <!-- 右：歌词 / 纯音乐提示 -->
        <div class="card p-6">
          <h2 class="mb-4 text-sm text-gray-500">{{ hasLyric ? '歌词' : '纯音乐' }}</h2>
          <div class="h-[420px] overflow-y-auto">
            <LyricView
              :lyric="currentSong?.lyricText"
              :current-time="playerStore.currentTime"
              :font-size="playerStore.lyricFontSize"
            />
          </div>
        </div>
      </div>

      <!-- 播放列表 -->
      <section>
        <SectionHeader title="播放列表" :subtitle="`共 ${playerStore.playlist.length} 首`" />
        <div class="card p-2">
          <SongList
            :songs="playlistRows"
            :current-song-id="currentSong?.id"
            empty-text="播放列表是空的"
            @play="handlePlay"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'

import CoverImage from '@/components/common/CoverImage.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SongList from '@/components/common/SongList.vue'
import LyricView from '@/components/player/LyricView.vue'
import { useSongLike } from '@/composables/useSongLike'
import { usePlayerStore } from '@/store/modules/player'
import type { SongRow } from '@/types'
import { formatDuration } from '@/utils/format'

const router = useRouter()
const playerStore = usePlayerStore()

const currentSong = computed(() => playerStore.currentSong)

const { loadSongLikeState, toggleSongLikeById } = useSongLike()
const liked = ref(false)

watch(
  currentSong,
  async (song) => {
    liked.value = await loadSongLikeState(song)
  },
  { immediate: true },
)

async function handleToggleLike(): Promise<void> {
  const song = currentSong.value
  if (!song) {
    return
  }
  const next = await toggleSongLikeById(song)
  if (next !== undefined) {
    liked.value = next
  }
}

/** 有 LRC 文本则显示歌词；否则按纯音乐处理 */
const hasLyric = computed(() => Boolean(currentSong.value?.lyricText?.trim()))

const playlistRows = computed<SongRow[]>(() =>
  playerStore.playlist.map((song) => ({
    id: song.id,
    songName: song.songName,
    singerName: song.singerName,
    albumName: song.albumName,
    coverUrl: song.coverUrl,
    duration: song.duration,
  })),
)

function handlePlay(_row: SongRow, index: number): void {
  playerStore.playAt(index)
}

function handleSeek(value: number | number[]): void {
  if (typeof value === 'number') {
    playerStore.seek(value)
  }
}
</script>
