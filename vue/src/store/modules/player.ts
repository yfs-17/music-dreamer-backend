import { defineStore } from 'pinia'

import type { Song } from '@/types'

/** 播放模式，与 t_user_setting.play_mode 对应：0顺序 1单曲 2随机 */
export type PlayMode = 'order' | 'single' | 'random'

export const PLAY_MODE_VALUES: PlayMode[] = ['order', 'single', 'random']

export const PLAY_MODE_TO_CODE: Record<PlayMode, number> = {
  order: 0,
  single: 1,
  random: 2,
}

export const PLAY_MODE_LABELS: Record<PlayMode, string> = {
  order: '顺序播放',
  single: '单曲循环',
  random: '随机播放',
}

/** 从 0 到 length-1 中取一个与 current 不同的下标 */
function pickRandomIndex(length: number, current: number): number {
  if (length <= 1) {
    return 0
  }
  let index = current
  while (index === current) {
    index = Math.floor(Math.random() * length)
  }
  return index
}

interface PlayerState {
  /** 当前播放列表 */
  playlist: Song[]
  /** 当前歌曲在 playlist 中的下标，-1 表示还没选歌 */
  currentIndex: number
  playing: boolean
  /** 当前播放进度（秒） */
  currentTime: number
  /** 当前歌曲总时长（秒）。音频元数据加载完成后以它为准 */
  duration: number
  /** 音量 0-100 */
  volume: number
  muted: boolean
  mode: PlayMode
  /** 歌词字号（px），设置页可调，播放器歌词区实时生效 */
  lyricFontSize: number
  /** 是否展开播放详情页 */
  showDetail: boolean
}

/**
 * 播放器状态。这里只维护数据，真正的 <audio> 元素由 components/player 下的组件持有，
 * 组件监听 currentSong 变化后调用 play()，并把 timeupdate 事件回写到这里。
 */
export const usePlayerStore = defineStore('player', {
  state: (): PlayerState => ({
    playlist: [],
    currentIndex: -1,
    playing: false,
    currentTime: 0,
    duration: 0,
    volume: 70,
    muted: false,
    mode: 'order',
    lyricFontSize: 16,
    showDetail: false,
  }),

  getters: {
    currentSong(state): Song | null {
      return state.playlist[state.currentIndex] ?? null
    },
    isEmpty: (state) => state.playlist.length === 0,
    /** 已选歌但处于暂停态 */
    isPaused: (state) => !state.playing && state.currentIndex >= 0,
    /** 播放进度 0-1，给进度条用 */
    progress: (state) => (state.duration > 0 ? state.currentTime / state.duration : 0),
    /** 静音时返回 0，交给 <audio>.volume 使用 */
    effectiveVolume: (state) => (state.muted ? 0 : state.volume / 100),
  },

  actions: {
    /** 整体替换播放列表并从 startIndex 开始播放 */
    setPlaylist(list: Song[], startIndex = 0) {
      this.playlist = [...list]
      if (this.playlist.length === 0) {
        this.clear()
        return
      }
      this.playAt(Math.min(Math.max(startIndex, 0), this.playlist.length - 1))
    },

    /** 播放列表中的第 index 首 */
    playAt(index: number) {
      if (index < 0 || index >= this.playlist.length) {
        return
      }
      this.currentIndex = index
      this.currentTime = 0
      // 先用歌曲自带时长占位，音频加载出元数据后会覆盖
      this.duration = this.playlist[index]?.duration ?? 0
      this.playing = true
    },

    /**
     * 播放单曲。
     * 传了 list 就以它作为新的播放列表（例如从歌单详情点进去）；
     * 否则歌曲不在列表里就追加到末尾。
     */
    playSong(song: Song, list?: Song[]) {
      if (list && list.length > 0) {
        this.playlist = [...list]
        const index = this.playlist.findIndex((item) => item.id === song.id)
        this.playAt(index >= 0 ? index : 0)
        return
      }

      const existed = this.playlist.findIndex((item) => item.id === song.id)
      if (existed >= 0) {
        this.playAt(existed)
        return
      }

      this.playlist.push(song)
      this.playAt(this.playlist.length - 1)
    },

    /**
     * 下一首。
     * @param auto 是否为播放自然结束触发：单曲循环只在自动结束时重播本首，
     *             用户手动点"下一首"仍然切歌。
     */
    next(auto = false) {
      const total = this.playlist.length
      if (total === 0) {
        return
      }
      if (auto && this.mode === 'single') {
        this.currentTime = 0
        this.playing = true
        return
      }
      const nextIndex =
        this.mode === 'random'
          ? pickRandomIndex(total, this.currentIndex)
          : (this.currentIndex + 1) % total
      this.playAt(nextIndex)
    },

    prev() {
      const total = this.playlist.length
      if (total === 0) {
        return
      }
      this.playAt((this.currentIndex - 1 + total) % total)
    },

    /** 从列表移除一首，并修正 currentIndex 使当前歌曲不变 */
    removeFromPlaylist(index: number) {
      if (index < 0 || index >= this.playlist.length) {
        return
      }
      this.playlist.splice(index, 1)

      if (this.playlist.length === 0) {
        this.clear()
        return
      }
      if (index < this.currentIndex) {
        this.currentIndex -= 1
      } else if (index === this.currentIndex) {
        // 删掉的正是当前播放的歌：原位接上后面的，越界则回到第一首
        this.currentIndex = Math.min(this.currentIndex, this.playlist.length - 1)
        this.currentTime = 0
        this.duration = this.playlist[this.currentIndex]?.duration ?? 0
      }
    },

    togglePlay() {
      if (!this.currentSong) {
        return
      }
      this.playing = !this.playing
    },

    setPlaying(playing: boolean) {
      this.playing = playing
    },

    /** 由 <audio> 的 timeupdate 事件回写 */
    setCurrentTime(seconds: number) {
      this.currentTime = Number.isFinite(seconds) ? seconds : 0
    },

    /** 由 loadedmetadata 或 ended 事件回写 */
    setDuration(seconds: number) {
      this.duration = Number.isFinite(seconds) && seconds > 0 ? seconds : 0
    },

    seek(seconds: number) {
      const clamped = Math.min(Math.max(seconds, 0), this.duration || 0)
      this.currentTime = clamped
    },

    setVolume(volume: number) {
      this.volume = Math.min(Math.max(Math.round(volume), 0), 100)
      // 调音量即视为取消静音，否则用户会发现拖了半天没声音
      if (this.volume > 0) {
        this.muted = false
      }
    },

    toggleMute() {
      this.muted = !this.muted
    },

    setMode(mode: PlayMode) {
      this.mode = mode
    },

    setLyricFontSize(size: number) {
      this.lyricFontSize = Math.min(Math.max(Math.round(size), 12), 28)
    },

    toggleDetail(show?: boolean) {
      this.showDetail = show ?? !this.showDetail
    },

    clear() {
      this.playlist = []
      this.currentIndex = -1
      this.playing = false
      this.currentTime = 0
      this.duration = 0
    },
  },

  /** 音量和播放模式是用户偏好，刷新后应当保留 */
  persist: {
    key: 'music-player',
    pick: ['volume', 'muted', 'mode', 'lyricFontSize'],
  },
})
