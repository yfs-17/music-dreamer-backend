<template>
  <div class="space-y-6">
    <DetailSkeleton v-if="loading && !detail" cover-class="w-[220px]" :rows="6" />

    <template v-else-if="detail">
      <!-- 歌单信息 -->
      <section class="card flex flex-col gap-6 p-6 md:flex-row">
        <div class="w-[220px] shrink-0">
          <CoverImage :src="detail.playlist.coverUrl" :alt="detail.playlist.title" size="cover" rounded="xl" />
        </div>

        <div class="min-w-0 flex-1">
          <h1 class="truncate text-2xl font-semibold text-gray-900">
            {{ detail.playlist.title }}
          </h1>
          <p class="mt-2 text-sm text-gray-500">
            {{ detail.playlist.creatorNickname || '匿名用户' }} · {{ songs.length }} 首
            <span v-if="detail.playlist.playCount">
              · {{ formatCount(detail.playlist.playCount) }} 次播放
            </span>
          </p>
          <p v-if="detail.playlist.description" class="mt-3 line-clamp-3 text-sm text-gray-600">
            {{ detail.playlist.description }}
          </p>

          <div class="mt-5 flex flex-wrap items-center gap-3">
            <el-button type="primary" :disabled="!playableSongs.length" @click="playAll">
              <el-icon class="mr-1"><VideoPlay /></el-icon>
              播放全部
            </el-button>

            <el-button
              v-if="userStore.isLogin"
              :type="liked ? 'warning' : 'default'"
              @click="handleToggleLike"
            >
              <el-icon class="mr-1">
                <component :is="liked ? 'StarFilled' : 'Star'" />
              </el-icon>
              {{ liked ? '已收藏' : '收藏歌单' }}
            </el-button>
          </div>
        </div>
      </section>

      <!-- 歌曲列表 -->
      <section class="card p-2">
        <SongList
          :songs="rows"
          show-like
          :show-remove="isOwner"
          remove-text="移除"
          empty-text="歌单里还没有歌曲"
          @play="handlePlay"
          @like="handleLike"
          @remove="handleRemoveSong"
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
      <EmptyState description="歌单不存在或无权查看" />
    </div>

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getLikeStatus, toggleLike } from '@/api/like'
import {
  getPlaylistDetail,
  removeSongFromPlaylist,
  type PlaylistDetail,
} from '@/api/list'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import CoverImage from '@/components/common/CoverImage.vue'
import DetailSkeleton from '@/components/common/DetailSkeleton.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SongList from '@/components/common/SongList.vue'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import { useSongLike } from '@/composables/useSongLike'
import {
  LikeTargetTypeEnum,
  type PlaylistSong,
  type SongItem,
  type SongRow,
} from '@/types'
import { formatCount } from '@/utils/format'

const route = useRoute()
const playerStore = usePlayerStore()
const userStore = useUserStore()
const { loadLikedStates, toggleSongLike } = useSongLike()

const loading = ref(true)
const detail = ref<PlaylistDetail | null>(null)
const liked = ref(false)

/** 只有创建者能移除歌单里的歌曲 */
const isOwner = computed(
  () => detail.value?.playlist.userId === userStore.userInfo?.id,
)

const addDialogVisible = ref(false)
const selectedSong = ref<SongItem | null>(null)

const playlistId = computed(() => Number(route.params.id))

async function load(): Promise<void> {
  loading.value = true
  try {
    detail.value = await getPlaylistDetail(playlistId.value)
    if (userStore.isLogin) {
      const status = await getLikeStatus(playlistId.value, LikeTargetTypeEnum.PLAYLIST)
      liked.value = status.liked
    }
    await loadLikedStates(songs.value)
  } catch {
    detail.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(playlistId, load)

/** 歌单里的歌曲是冗余存储，转成播放器需要的 Song 结构 */
const songs = computed<SongItem[]>(() =>
  (detail.value?.songs ?? []).map((item: PlaylistSong) => ({
    id: item.songId,
    songName: item.songName ?? '未知歌曲',
    singerId: 0,
    singerName: item.singerName,
    coverUrl: item.coverUrl,
    audioUrl: item.audioUrl ?? '',
    duration: item.duration,
  })),
)

/** 没有音频地址的歌曲不能播放，从列表中过滤掉 */
const playableSongs = computed(() => songs.value.filter((song) => song.audioUrl))

const rows = computed<SongRow[]>(() =>
  playableSongs.value.map((song) => ({
    id: song.id,
    songName: song.songName,
    singerName: song.singerName,
    albumName: song.albumName,
    coverUrl: song.coverUrl,
    duration: song.duration,
  })),
)

function playAll(): void {
  playerStore.setPlaylist(playableSongs.value, 0)
}

function handlePlay(_row: SongRow, index: number): void {
  playerStore.setPlaylist(playableSongs.value, index)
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

async function handleRemoveSong(row: SongRow): Promise<void> {
  try {
    await removeSongFromPlaylist(playlistId.value, row.id)
    ElMessage.success('已从歌单移除')
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleToggleLike(): Promise<void> {
  try {
    const result = await toggleLike({
      targetId: playlistId.value,
      targetType: LikeTargetTypeEnum.PLAYLIST,
      // 收藏记录展示用冗余字段，like 服务查不到歌单库
      targetName: detail.value?.playlist.title,
      targetCover: detail.value?.playlist.coverUrl,
    })
    liked.value = result.liked
    ElMessage.success(result.liked ? '已收藏' : '已取消收藏')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}
</script>
