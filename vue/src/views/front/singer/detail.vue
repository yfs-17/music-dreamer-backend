<template>
  <div class="space-y-6">
    <DetailSkeleton v-if="loading && !singer" cover-class="w-[96px]" round :rows="6" />

    <template v-else-if="singer">
      <!-- 歌手信息 -->
      <section class="card flex flex-col gap-6 p-6 md:flex-row md:items-center">
        <el-avatar :size="96" :src="singer.avatarUrl" class="shrink-0">
          <el-icon :size="36"><UserFilled /></el-icon>
        </el-avatar>

        <div class="min-w-0 flex-1">
          <h1 class="truncate text-2xl font-semibold text-gray-900">{{ singer.singerName }}</h1>
          <p class="mt-2 text-sm text-gray-500">
            {{ singer.region || '未知地区' }} · {{ singer.songCount ?? 0 }} 首作品 ·
            {{ singer.followCount ?? 0 }} 人关注
          </p>
          <p v-if="singer.intro" class="mt-3 line-clamp-3 text-sm text-gray-600">
            {{ singer.intro }}
          </p>

          <div class="mt-5 flex flex-wrap items-center gap-3">
            <el-button type="primary" :disabled="!songs.length" @click="playAll">
              <el-icon class="mr-1"><VideoPlay /></el-icon>
              播放全部
            </el-button>
            <el-button
              :type="singer.followed ? 'default' : 'primary'"
              @click="toggleFollow(singer)"
            >
              <el-icon class="mr-1">
                <component :is="singer.followed ? 'StarFilled' : 'Star'" />
              </el-icon>
              {{ singer.followed ? '已关注' : '关注歌手' }}
            </el-button>
          </div>
        </div>
      </section>

      <!-- 专辑 -->
      <section v-if="albums.length" class="space-y-3">
        <SectionHeader title="专辑" :subtitle="`共 ${albums.length} 张`" />
        <div class="cover-grid">
          <CoverCard
            v-for="item in albums"
            :key="item.id"
            :to="`/album/${item.id}`"
            :title="item.albumName"
            :cover="item.coverUrl"
            :subtitle="item.releaseDate?.slice(0, 4)"
          />
        </div>
      </section>

      <!-- 作品 -->
      <section class="card p-2">
        <SongList
          :songs="rows"
          show-like
          empty-text="该歌手还没有上架作品"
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
      <EmptyState description="歌手不存在或已下架" />
    </div>

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getAlbumPage, getSongPage } from '@/api/music'
import { getSingerDetail } from '@/api/singer'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import CoverCard from '@/components/common/CoverCard.vue'
import DetailSkeleton from '@/components/common/DetailSkeleton.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SongList from '@/components/common/SongList.vue'
import { useSingerFollow } from '@/composables/useSingerFollow'
import { useSongLike } from '@/composables/useSongLike'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import type { Album, SingerItem, SongItem, SongRow } from '@/types'

const route = useRoute()
const playerStore = usePlayerStore()
const userStore = useUserStore()
const { loadLikedStates, toggleSongLike } = useSongLike()
const { loadFollowedStates, toggleFollow } = useSingerFollow()

const loading = ref(true)
const singer = ref<SingerItem | null>(null)
const songs = ref<SongItem[]>([])
const albums = ref<Album[]>([])

const addDialogVisible = ref(false)
const selectedSong = ref<SongItem | null>(null)

const singerId = computed(() => Number(route.params.id))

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
    const [singerResult, songResult, albumResult] = await Promise.all([
      getSingerDetail(singerId.value),
      getSongPage({ singerId: singerId.value, pageNum: 1, pageSize: 50 }),
      getAlbumPage({ singerId: singerId.value, pageNum: 1, pageSize: 50 }),
    ])
    singer.value = singerResult
    songs.value = songResult.records
    albums.value = albumResult.records
    await loadLikedStates(songs.value)
    if (singerResult) {
      await loadFollowedStates([singerResult])
    }
  } catch {
    singer.value = null
    songs.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(singerId, load)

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
