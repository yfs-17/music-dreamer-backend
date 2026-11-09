<!--
  全局唯一的 <audio> 元素，挂在 App.vue 里，不随路由销毁。

  player store 只维护状态，真正出声靠这里：
    store.currentSong / playing / currentTime  → 同步到 <audio>
    <audio> 的 timeupdate / loadedmetadata / ended → 回写 store

  切歌时顺带上报一次收听记录；未登录不发请求。
-->
<template>
  <audio
    ref="audioRef"
    class="hidden"
    preload="metadata"
    @timeupdate="handleTimeUpdate"
    @loadedmetadata="handleLoadedMetadata"
    @ended="handleEnded"
    @error="handleError"
  />
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'

import { recordPlay } from '@/api/music'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'

/** 差值超过这个秒数才认为是用户拖动，而不是 timeupdate 的正常回写 */
const SEEK_THRESHOLD = 1.5

const audioRef = ref<HTMLAudioElement>()
const player = usePlayerStore()
const userStore = useUserStore()

function audio(): HTMLAudioElement | undefined {
  return audioRef.value
}

/** 换源。同一首歌重播时 src 不变，不做无谓的 load() */
function syncSource(): void {
  const element = audio()
  if (!element) {
    return
  }
  const song = player.currentSong
  if (!song?.audioUrl) {
    element.pause()
    element.removeAttribute('src')
    element.load()
    return
  }
  if (element.getAttribute('src') !== song.audioUrl) {
    element.src = song.audioUrl
    element.load()
  }
  syncPlayState()
}

function syncPlayState(): void {
  const element = audio()
  if (!element || !player.currentSong?.audioUrl) {
    return
  }
  if (player.playing) {
    // 浏览器自动播放策略可能拒绝，拒绝时把状态纠正回来，避免按钮显示“播放中”却没声音
    element.play().catch(() => player.setPlaying(false))
  } else {
    element.pause()
  }
}

function reportPlay(songId: number): void {
  if (!userStore.isLogin) {
    return
  }
  // 上报失败不影响播放，错误无需打扰用户
  recordPlay({ songId }).catch(() => undefined)
}

watch(
  () => player.currentSong,
  (song) => {
    syncSource()
    if (song) {
      reportPlay(song.id)
    }
  },
  { immediate: true },
)

watch(() => player.playing, syncPlayState)

// watch 的 immediate 跑在挂载前，此时拿不到 <audio>，初始音量要在这里补一次
onMounted(() => {
  const element = audio()
  if (element) {
    element.volume = player.effectiveVolume
  }
})

watch(
  () => player.effectiveVolume,
  (volume) => {
    const element = audio()
    if (element) {
      element.volume = volume
    }
  },
  { immediate: true },
)

// 拖动进度条时 store 先变，这里把 <audio> 跟上；正常播放的差值很小，不会反复 seek
watch(
  () => player.currentTime,
  (time) => {
    const element = audio()
    if (!element || !Number.isFinite(time)) {
      return
    }
    if (Math.abs(element.currentTime - time) > SEEK_THRESHOLD) {
      element.currentTime = time
    }
  },
)

function handleTimeUpdate(): void {
  const element = audio()
  if (element) {
    player.setCurrentTime(element.currentTime)
  }
}

function handleLoadedMetadata(): void {
  const element = audio()
  if (element) {
    player.setDuration(element.duration)
  }
}

function handleEnded(): void {
  player.next(true)
}

function handleError(): void {
  // 音频地址失效 / 跨域失败时不让 UI 停在“播放中”
  if (player.currentSong?.audioUrl) {
    player.setPlaying(false)
  }
}
</script>
