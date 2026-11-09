<!--
  底部播放条。

  这里只有 UI + 绑 player store，**不持有 <audio> 元素**，所以点播放不会有声音 ——
  store 里的播放状态会跟着变，是用来把交互跑通的。
  真正出声需要另一个组件持有 <audio>，监听 currentSong 变化后调 play()，
  并把 timeupdate / loadedmetadata / ended 回写进 store（见 store/modules/player.ts 的注释）。
-->
<template>
  <div class="page-container flex h-full items-center gap-2 sm:gap-4">
    <!-- 左：当前歌曲 -->
    <component
      :is="currentSong ? RouterLink : 'div'"
      :to="currentSong ? '/player' : undefined"
      class="flex w-[140px] shrink-0 items-center gap-2 sm:w-[240px] sm:gap-3"
    >
      <CoverImage :src="currentSong?.coverUrl" size="sm" rounded="md" />
      <div class="min-w-0">
        <p class="truncate text-sm" :class="currentSong ? 'text-gray-900' : 'text-gray-400'">
          {{ currentSong?.songName ?? '未在播放' }}
        </p>
        <p class="truncate text-xs text-gray-500">
          {{ currentSong?.singerName ?? '选一首歌开始' }}
        </p>
      </div>
    </component>

    <!-- 中：控制 + 进度 -->
    <div class="flex min-w-0 flex-1 flex-col items-center justify-center gap-0.5">
      <div class="flex items-center gap-1">
        <el-button link :title="PLAY_MODE_LABELS[playerStore.mode]" @click="switchMode">
          <el-icon :size="16">
            <component :is="MODE_ICON[playerStore.mode]" />
          </el-icon>
        </el-button>

        <el-button link :title="'上一首'" :disabled="playerStore.isEmpty" @click="playerStore.prev()">
          <el-icon :size="18"><DArrowLeft /></el-icon>
        </el-button>

        <button
          type="button"
          class="mx-1 flex h-9 w-9 items-center justify-center rounded-full bg-brand text-white transition hover:bg-brand-600 disabled:cursor-not-allowed disabled:bg-gray-300"
          :disabled="playerStore.isEmpty"
          :title="playerStore.playing ? '暂停' : '播放'"
          @click="playerStore.togglePlay()"
        >
          <el-icon :size="18">
            <component :is="playerStore.playing ? 'VideoPause' : 'VideoPlay'" />
          </el-icon>
        </button>

        <el-button link :title="'下一首'" :disabled="playerStore.isEmpty" @click="playerStore.next()">
          <el-icon :size="18"><DArrowRight /></el-icon>
        </el-button>

        <el-button link :title="'播放详情'" @click="router.push('/player')">
          <el-icon :size="16"><FullScreen /></el-icon>
        </el-button>
      </div>

      <div class="flex w-full max-w-[560px] items-center gap-2">
        <span class="w-10 shrink-0 text-right text-[11px] tabular-nums text-gray-400">
          {{ formatDuration(playerStore.currentTime) }}
        </span>

        <el-slider
          class="flex-1"
          :model-value="playerStore.currentTime"
          :max="playerStore.duration || 1"
          :disabled="playerStore.isEmpty"
          :show-tooltip="false"
          @update:model-value="handleSeek"
        />

        <span class="w-10 shrink-0 text-[11px] tabular-nums text-gray-400">
          {{ formatDuration(playerStore.duration) }}
        </span>
      </div>
    </div>

    <!-- 右：音量 + 播放列表 -->
    <!-- 小屏空间不够，隐藏音量与列表入口，保留播放控制 -->
    <div class="hidden w-[240px] shrink-0 items-center justify-end gap-2 sm:flex">
      <el-button
        v-if="currentSong"
        link
        :title="liked ? '取消收藏' : '收藏'"
        @click="handleToggleLike"
      >
        <el-icon :size="16">
          <component :is="liked ? 'StarFilled' : 'Star'" />
        </el-icon>
      </el-button>

      <el-button
        v-if="currentSong"
        link
        :loading="downloading"
        :title="'下载当前歌曲'"
        @click="handleDownload"
      >
        <el-icon :size="16"><Download /></el-icon>
      </el-button>

      <el-button link :title="playerStore.muted ? '取消静音' : '静音'" @click="playerStore.toggleMute()">
        <el-icon :size="16"><Mute /></el-icon>
      </el-button>

      <el-slider
        class="w-24"
        :model-value="playerStore.volume"
        :show-tooltip="false"
        @update:model-value="handleVolume"
      />

      <el-button link :title="'播放列表'" @click="drawerVisible = true">
        <el-icon :size="16"><List /></el-icon>
      </el-button>
    </div>

    <el-drawer v-model="drawerVisible" title="播放列表" direction="rtl" size="360px">
      <PlaylistPanel
        :songs="playerStore.playlist"
        :current-index="playerStore.currentIndex"
        @select="playerStore.playAt($event)"
        @remove="playerStore.removeFromPlaylist($event)"
        @clear="playerStore.clear()"
      />
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { RouterLink, useRouter } from 'vue-router'

import { recordDownload } from '@/api/music'
import CoverImage from '@/components/common/CoverImage.vue'
import { useSongLike } from '@/composables/useSongLike'
import PlaylistPanel from '@/components/player/PlaylistPanel.vue'
import {
  PLAY_MODE_LABELS,
  PLAY_MODE_VALUES,
  usePlayerStore,
  type PlayMode,
} from '@/store/modules/player'
import { formatDuration } from '@/utils/format'

const MODE_ICON: Record<PlayMode, string> = {
  order: 'Sort',
  single: 'Refresh',
  random: 'SwitchButton',
}

const router = useRouter()
const playerStore = usePlayerStore()

const drawerVisible = ref(false)
const downloading = ref(false)

const currentSong = computed(() => playerStore.currentSong)

const { loadSongLikeState, toggleSongLikeById } = useSongLike()
const liked = ref(false)

// 切歌后重新查询当前歌曲的收藏状态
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

/** 记录下载。音频文件由浏览器直接访问 OSS，后端只保存下载记录。 */
async function handleDownload(): Promise<void> {
  const song = currentSong.value
  if (!song) {
    return
  }
  downloading.value = true
  try {
    await recordDownload(song.id)
    ElMessage.success('已记录到我的下载')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    downloading.value = false
  }
}

function switchMode(): void {
  const index = PLAY_MODE_VALUES.indexOf(playerStore.mode)
  playerStore.setMode(PLAY_MODE_VALUES[(index + 1) % PLAY_MODE_VALUES.length])
}

/** el-slider 在 range 模式下会传数组，这里只用单值模式，兜一下即可 */
function handleSeek(value: number | number[]): void {
  if (typeof value === 'number') {
    playerStore.seek(value)
  }
}

function handleVolume(value: number | number[]): void {
  if (typeof value === 'number') {
    playerStore.setVolume(value)
  }
}
</script>
