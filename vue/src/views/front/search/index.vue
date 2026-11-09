<template>
  <div class="space-y-4">
    <PageHeader :title="pageTitle" subtitle="搜索歌曲名、歌手或专辑" />

    <!-- 搜索框常驻，方便在结果页上改词重搜 -->
    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[420px]"
        size="large"
        placeholder="搜索音乐 / 歌手 / 歌单"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 还没输入关键词：整页一个空态，比在四个 tab 里各摆一个空态干净 -->
    <div v-if="!activeKeyword" class="card">
      <EmptyState
        description="输入关键词开始搜索"
      />
    </div>

    <el-tabs v-else v-model="activeTab">
      <el-tab-pane label="综合" name="all">
        <div class="space-y-8">
          <section>
            <SectionHeader title="单曲" />
            <div class="card p-2">
              <SongList
                :songs="songRows"
                :loading="loading"
                show-like
                :empty-text="noResultText('歌曲')"
                @play="handlePlay"
                @like="handleLike"
              >
                <template #actions="{ row }">
                  <el-button link size="small" title="加入歌单" @click.stop="openAddToPlaylist(row)">
                    <el-icon :size="16"><FolderAdd /></el-icon>
                  </el-button>
                </template>
              </SongList>
            </div>
          </section>

          <section>
            <SectionHeader title="歌手" />
            <SkeletonGrid v-if="loading" :count="5" round />
            <div v-else-if="singers.length" class="cover-grid">
              <CoverCard
                v-for="item in singers"
                :key="item.id"
                :to="`/singer/${item.id}`"
                :title="item.singerName"
                :cover="item.avatarUrl"
                :subtitle="`${item.songCount ?? 0} 首作品`"
                round
              >
                <template #footer>
                  <el-button
                    size="small"
                    class="mt-2 w-full"
                    :type="item.followed ? 'default' : 'primary'"
                    @click.stop="toggleFollow(item)"
                  >
                    {{ item.followed ? '已关注' : '关注' }}
                  </el-button>
                </template>
              </CoverCard>
            </div>
            <div v-else class="card">
              <EmptyState
                :description="noResultText('歌手')"
                :image-size="80"
              />
            </div>
          </section>

          <section>
            <SectionHeader title="歌单" />
            <SkeletonGrid v-if="loading" :count="5" />
            <div v-else-if="playlists.length" class="cover-grid">
              <CoverCard
                v-for="item in playlists"
                :key="item.id"
                :to="`/playlist/${item.id}`"
                :title="item.title"
                :cover="item.coverUrl"
                :subtitle="item.creatorNickname"
                :badge="formatCount(item.playCount)"
              />
            </div>
            <div v-else class="card">
              <EmptyState
                :description="noResultText('歌单')"
                :image-size="80"
              />
            </div>
          </section>
        </div>
      </el-tab-pane>

      <el-tab-pane label="单曲" name="song">
        <div class="card p-2">
          <SongList
            :songs="songRows"
            :loading="loading"
            show-like
            :empty-text="noResultText('歌曲')"
            @play="handlePlay"
            @like="handleLike"
          >
            <template #actions="{ row }">
              <el-button link size="small" title="加入歌单" @click.stop="openAddToPlaylist(row)">
                <el-icon :size="16"><FolderAdd /></el-icon>
              </el-button>
            </template>
          </SongList>
        </div>
      </el-tab-pane>

      <el-tab-pane label="歌手" name="singer">
        <SkeletonGrid v-if="loading" :count="10" round />
        <div v-else-if="singers.length" class="cover-grid">
          <CoverCard
            v-for="item in singers"
            :key="item.id"
            :title="item.singerName"
            :cover="item.avatarUrl"
            :subtitle="`${item.songCount ?? 0} 首作品`"
            round
          />
        </div>
        <div v-else class="card">
          <EmptyState
            :description="noResultText('歌手')"
            :image-size="80"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="歌单" name="playlist">
        <SkeletonGrid v-if="loading" :count="10" />
        <div v-else-if="playlists.length" class="cover-grid">
          <CoverCard
            v-for="item in playlists"
            :key="item.id"
            :to="`/playlist/${item.id}`"
            :title="item.title"
            :cover="item.coverUrl"
            :subtitle="item.creatorNickname"
            :badge="formatCount(item.playCount)"
          />
        </div>
        <div v-else class="card">
          <EmptyState
            :description="noResultText('歌单')"
            :image-size="80"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getPlaylistPage } from '@/api/list'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import { searchSongs } from '@/api/music'
import { getSingerPage } from '@/api/singer'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import { useSingerFollow } from '@/composables/useSingerFollow'
import { useSongLike } from '@/composables/useSongLike'
import type { Playlist, SingerItem, SongItem, SongRow } from '@/types'
import { formatCount } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const loading = usePageLoading()
const activeTab = ref('all')

/** 真正生效的关键词来自 URL，直接改地址栏也能搜 */
const activeKeyword = computed(() =>
  typeof route.query.keyword === 'string' ? route.query.keyword : '',
)

const keyword = ref(activeKeyword.value)

// 从顶部搜索框再搜一次时路由会变，输入框要跟着同步
watch(activeKeyword, (value) => {
  keyword.value = value
})

const pageTitle = computed(() =>
  activeKeyword.value ? `搜索「${activeKeyword.value}」` : '搜索',
)

const songs = ref<SongItem[]>([])
const singers = ref<SingerItem[]>([])
const playlists = ref<Playlist[]>([])

const songRows = computed<SongRow[]>(() =>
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

function noResultText(what: string): string {
  return `没有找到与「${activeKeyword.value}」相关的${what}`
}

function handleSearch(): void {
  const value = keyword.value.trim()
  if (!value) {
    return
  }
  router.push({ path: '/search', query: { keyword: value } })
}

const playerStore = usePlayerStore()
const { loadLikedStates, toggleSongLike } = useSongLike()
const { loadFollowedStates, toggleFollow } = useSingerFollow()
const userStore = useUserStore()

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

/**
 * 关键词来自 URL，直接改地址栏也会触发搜索。
 * immediate 保证从顶部搜索框跳进来时立刻发请求。
 */
watch(
  activeKeyword,
  async (value) => {
    if (!value) {
      songs.value = []
      singers.value = []
      playlists.value = []
      return
    }
    loading.value = true
    // 歌曲 / 歌手 / 歌单来自三个服务，并发请求；一边失败不影响其他结果展示
    const [songResult, singerResult, playlistResult] = await Promise.allSettled([
      // 暂未做分页器，先取前 50 条覆盖常规搜索量
      searchSongs({ keyword: value, pageNum: 1, pageSize: 50 }),
      getSingerPage({ keyword: value, pageNum: 1, pageSize: 20 }),
      getPlaylistPage({ keyword: value, pageNum: 1, pageSize: 20 }),
    ])
    songs.value = songResult.status === 'fulfilled' ? songResult.value.records : []
    singers.value = singerResult.status === 'fulfilled' ? singerResult.value.records : []
    playlists.value = playlistResult.status === 'fulfilled' ? playlistResult.value.records : []
    await loadLikedStates(songs.value)
    await loadFollowedStates(singers.value)
    loading.value = false
  },
  { immediate: true },
)

function handlePlay(_row: SongRow, index: number): void {
  playerStore.setPlaylist(songs.value, index)
}

function handleLike(row: SongRow): void {
  toggleSongLike(row.id, songs.value)
}
</script>
