<template>
  <div class="space-y-4">
    <PageHeader title="排行榜" subtitle="各榜单每日更新" />

    <div class="grid gap-6 lg:grid-cols-[220px_1fr]">
      <!-- 榜单导航 -->
      <aside class="card h-fit overflow-hidden py-2">
        <button
          v-for="item in RANKS"
          :key="item.name"
          type="button"
          class="flex w-full items-center gap-3 px-3 py-2 text-left transition"
          :class="activeRank === item.name ? 'bg-brand-50' : 'hover:bg-gray-50'"
          @click="activeRank = item.name"
        >
          <CoverImage size="sm" rounded="md" />
          <div class="min-w-0">
            <p
              class="truncate text-sm"
              :class="activeRank === item.name ? 'font-medium text-brand' : 'text-gray-900'"
            >
              {{ item.name }}
            </p>
            <p class="truncate text-xs text-gray-400">{{ item.desc }}</p>
          </div>
        </button>
      </aside>

      <!-- 榜单内容 -->
      <div class="min-w-0">
        <SectionHeader :title="activeRank" :subtitle="`共 ${rows.length} 首`" />

        <div class="card p-2">
          <SongList
            :songs="rows"
            :loading="loading"
            :skeleton-rows="10"
            show-like
            empty-text="该榜单暂无数据"
            @play="handlePlay"
            @like="handleLike"
          >
            <template #actions="{ row }">
              <el-button link size="small" title="加入歌单" @click.stop="openAddToPlaylist(row)">
                <el-icon :size="16"><FolderAdd /></el-icon>
              </el-button>
            </template>
            <!-- 前三名用品牌色突出，这是排行榜的视觉特征 -->
            <template #index="{ index }">
              <span :class="index < 3 ? 'font-semibold text-brand' : 'text-xs text-gray-400'">
                {{ index + 1 }}
              </span>
            </template>
          </SongList>
        </div>
      </div>
    </div>

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { getSongRank } from '@/api/music'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import CoverImage from '@/components/common/CoverImage.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { useSongLike } from '@/composables/useSongLike'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import type { SongItem, SongRow } from '@/types'

const RANKS = [
  { name: '热歌榜', desc: '播放量最高', type: 'hot' as const },
  { name: '新歌榜', desc: '最新上架', type: 'new' as const },
  { name: '收藏榜', desc: '收藏最多', type: 'like' as const },
]

const loading = usePageLoading(true)
const activeRank = ref(RANKS[0].name)

const songs = ref<SongItem[]>([])
const playerStore = usePlayerStore()
const userStore = useUserStore()
const { loadLikedStates, toggleSongLike } = useSongLike()

const addDialogVisible = ref(false)
const selectedSong = ref<SongItem | null>(null)

function openAddToPlaylist(row: SongRow): void {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  const song = songs.value.find((item) => item.id === row.id) ?? null
  if (!song) {
    return
  }
  selectedSong.value = song
  addDialogVisible.value = true
}

async function load(): Promise<void> {
  const rank = RANKS.find((item) => item.name === activeRank.value) ?? RANKS[0]
  loading.value = true
  try {
    songs.value = await getSongRank(rank.type, 50)
    await loadLikedStates(songs.value)
  } catch {
    songs.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(activeRank, load)

const rows = computed<SongRow[]>(() =>
  songs.value.map((song) => ({
    id: song.id,
    songName: song.songName,
    singerName: song.singerName,
    albumName: song.albumName,
    coverUrl: song.coverUrl,
    duration: song.duration,
    liked: song.liked,
  })),
)

function handlePlay(_row: SongRow, index: number): void {
  playerStore.setPlaylist(songs.value, index)
}

function handleLike(row: SongRow): void {
  toggleSongLike(row.id, songs.value)
}
</script>
