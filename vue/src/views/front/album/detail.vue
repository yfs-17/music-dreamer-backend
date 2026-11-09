<template>
  <div class="space-y-6">
    <DetailSkeleton v-if="loading && !album" cover-class="w-[200px]" :rows="6" />

    <template v-else-if="album">
      <!-- 专辑信息 -->
      <section class="card flex flex-col gap-6 p-6 md:flex-row md:items-center">
        <div class="w-[200px] shrink-0">
          <CoverImage :src="album.coverUrl" :alt="album.albumName" size="cover" rounded="xl" />
        </div>

        <div class="min-w-0 flex-1">
          <p class="text-xs uppercase tracking-wide text-gray-400">Album</p>
          <h1 class="mt-1 truncate text-2xl font-semibold text-gray-900">
            {{ album.albumName }}
          </h1>
          <p class="mt-2 text-sm text-gray-500">
            <router-link
              v-if="album.singerId"
              :to="`/singer/${album.singerId}`"
              class="text-brand hover:underline"
            >
              {{ album.singerName || '未知歌手' }}
            </router-link>
            <span v-else>{{ album.singerName || '未知歌手' }}</span>
            <span v-if="album.releaseDate"> · {{ album.releaseDate }}</span>
            · {{ songs.length }} 首
          </p>
          <p v-if="album.intro" class="mt-3 line-clamp-3 text-sm text-gray-600">
            {{ album.intro }}
          </p>

          <div class="mt-5">
            <el-button type="primary" :disabled="!songs.length" @click="playAll">
              <el-icon class="mr-1"><VideoPlay /></el-icon>
              播放全部
            </el-button>
          </div>
        </div>
      </section>

      <!-- 曲目 -->
      <section class="card p-2">
        <SongList
          :songs="rows"
          show-like
          empty-text="专辑还没有歌曲"
          @play="handlePlay"
          @like="handleLike"
        >
          <template #actions="{ row }">
            <el-button link size="small" title="加入歌单" @click.stop="openAddToPlaylist(row)">
              <el-icon :size="16"><FolderAdd /></el-icon>
            </el-button>
          </template>
        </SongList>
      </section>
    </template>

    <div v-else class="card">
      <EmptyState description="专辑不存在" />
    </div>

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getAlbumDetail, getSongPage } from '@/api/music'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import CoverImage from '@/components/common/CoverImage.vue'
import DetailSkeleton from '@/components/common/DetailSkeleton.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SongList from '@/components/common/SongList.vue'
import { useSongLike } from '@/composables/useSongLike'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import type { Album, SongItem, SongRow } from '@/types'

const route = useRoute()
const playerStore = usePlayerStore()
const userStore = useUserStore()
const { loadLikedStates, toggleSongLike } = useSongLike()

const loading = ref(true)
const album = ref<Album | null>(null)
const songs = ref<SongItem[]>([])

const addDialogVisible = ref(false)
const selectedSong = ref<SongItem | null>(null)

const albumId = computed(() => Number(route.params.id))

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

async function load(): Promise<void> {
  loading.value = true
  try {
    const [albumResult, songResult] = await Promise.all([
      getAlbumDetail(albumId.value),
      getSongPage({ albumId: albumId.value, pageNum: 1, pageSize: 50 }),
    ])
    album.value = albumResult
    songs.value = songResult.records
    await loadLikedStates(songs.value)
  } catch {
    album.value = null
    songs.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(albumId, load)

function playAll(): void {
  playerStore.setPlaylist(songs.value, 0)
}

function handlePlay(_row: SongRow, index: number): void {
  playerStore.setPlaylist(songs.value, index)
}

function handleLike(row: SongRow): void {
  toggleSongLike(row.id, songs.value)
}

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
</script>
