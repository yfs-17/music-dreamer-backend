<template>
  <div class="space-y-8">
    <!-- 首页推荐位：数据来自 GET /music/banner/list -->
    <section v-if="banners.length" class="overflow-hidden rounded-xl">
      <el-carousel height="200px" :interval="5000" arrow="hover">
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <div
            class="group relative h-full cursor-pointer overflow-hidden rounded-xl bg-gray-900"
            @click="handleBannerClick(banner)"
          >
            <img
              :src="banner.imageUrl"
              :alt="banner.title"
              class="h-full w-full object-cover opacity-70 transition duration-300 group-hover:scale-105 group-hover:opacity-80"
            />
            <div
              class="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/75 to-transparent p-6 text-white"
            >
              <h2 class="text-xl font-semibold">{{ banner.title }}</h2>
              <p v-if="banner.subtitle" class="mt-1 text-sm text-white/80">
                {{ banner.subtitle }}
              </p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 没有推荐位时保留品牌占位 -->
    <section
      v-else
      class="flex h-[200px] flex-col justify-center gap-2 rounded-xl bg-gradient-to-r from-brand to-brand-400 px-10 text-white"
    >
      <h1 class="text-2xl font-semibold">音乐纯享</h1>
      <p class="text-sm text-white/80">发现属于你的下一首单曲</p>
    </section>

    <!-- 每日推荐（表格 → 空态） -->
    <section>
      <SectionHeader title="每日推荐" subtitle="根据你的口味生成" more-to="/playlist" />
      <div class="card p-2">
        <SongList
          :songs="recommendRows"
          :loading="loading"
          :skeleton-rows="10"
          show-like
          empty-text="暂无推荐歌曲"
          @play="playFromRecommend"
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

    <!-- 热门歌手（网格 → 骨架） -->
    <section>
      <SectionHeader title="热门歌手" more-to="/singer" />
      <SkeletonGrid v-if="loading" :count="8" round />
      <div v-else-if="hotSingers.length" class="cover-grid">
        <CoverCard
          v-for="item in hotSingers"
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
        <EmptyState description="暂无歌手数据" :image-size="80" />
      </div>
    </section>

    <!-- 热门歌单（网格 → 骨架） -->
    <section>
      <SectionHeader title="热门歌单" more-to="/playlist" />
      <SkeletonGrid v-if="loading" :count="8" />
      <div v-else-if="hotPlaylists.length" class="cover-grid">
        <CoverCard
          v-for="item in hotPlaylists"
          :key="item.id"
          :to="`/playlist/${item.id}`"
          :title="item.title"
          :cover="item.coverUrl"
          :subtitle="item.creatorNickname"
          :badge="formatCount(item.playCount)"
        />
      </div>
      <div v-else class="card">
        <EmptyState description="暂无歌单" :image-size="80" />
      </div>
    </section>

    <!-- 热门歌曲（表格 → 空态） -->
    <section>
      <SectionHeader title="热门歌曲" more-to="/rank" />
      <div class="card p-2">
        <SongList
          :songs="hotRows"
          :loading="loading"
          :skeleton-rows="20"
          show-like
          empty-text="暂无歌曲"
          @play="playFromHot"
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

    <AddToPlaylistDialog v-model="addDialogVisible" :song="selectedSong" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

import { getHotPlaylists } from '@/api/list'
import AddToPlaylistDialog from '@/components/common/AddToPlaylistDialog.vue'
import { getBanners, getHotSongs, getRecommendSongs, getSongDetail } from '@/api/music'
import { getHotSingers } from '@/api/singer'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { useSingerFollow } from '@/composables/useSingerFollow'
import { useSongLike } from '@/composables/useSongLike'
import { usePlayerStore } from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import type { Banner, Playlist, SingerItem, SongItem, SongRow } from '@/types'
import { formatCount } from '@/utils/format'

// 本页只有网格区用骨架（网格能预告布局节奏），表格区用空态（表头本身就是结构）。
// 两处骨架被中间的表格区隔开，避免首屏变成一片灰条。
const loading = usePageLoading(true)

const router = useRouter()
const banners = ref<Banner[]>([])
const recommendSongs = ref<SongItem[]>([])
const hotSongs = ref<SongItem[]>([])
const hotSingers = ref<SingerItem[]>([])
const hotPlaylists = ref<Playlist[]>([])

function toRow(song: SongItem): SongRow {
  return {
    id: song.id,
    songName: song.songName,
    singerName: song.singerName,
    albumName: song.albumName,
    coverUrl: song.coverUrl,
    duration: song.duration,
    liked: song.liked,
  }
}

const recommendRows = computed<SongRow[]>(() => recommendSongs.value.map(toRow))
const hotRows = computed<SongRow[]>(() => hotSongs.value.map(toRow))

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
  selectedSong.value =
    [...recommendSongs.value, ...hotSongs.value].find((song) => song.id === row.id) ?? null
  if (selectedSong.value) {
    addDialogVisible.value = true
  }
}

onMounted(async () => {
  // 四个区块互不依赖，并发请求；allSettled 保证一个区块失败不拖垮其余区块
  const [
    bannerResult,
    recommend,
    hotSongsResult,
    hotSingersResult,
    hotPlaylistsResult,
  ] = await Promise.allSettled([
    getBanners(),
    getRecommendSongs(10),
    getHotSongs(20),
    getHotSingers(8),
    getHotPlaylists(8),
  ])
  if (bannerResult.status === 'fulfilled') {
    banners.value = bannerResult.value
  }
  if (recommend.status === 'fulfilled') {
    recommendSongs.value = recommend.value
  }
  if (hotSongsResult.status === 'fulfilled') {
    hotSongs.value = hotSongsResult.value
  }
  if (hotSingersResult.status === 'fulfilled') {
    hotSingers.value = hotSingersResult.value
  }
  if (hotPlaylistsResult.status === 'fulfilled') {
    hotPlaylists.value = hotPlaylistsResult.value
  }
  // 收藏 / 关注状态来自 like 服务，列表加载完后单独补一次
  await loadLikedStates([...recommendSongs.value, ...hotSongs.value])
  await loadFollowedStates(hotSingers.value)
  loading.value = false
})

/** 推荐位点击：歌曲直接播放，歌单 / 歌手 / 专辑跳详情页 */
function handleBannerClick(banner: Banner): void {
  const targetId = banner.targetId
  if (!targetId) {
    return
  }
  switch (banner.targetType) {
    case 1:
      void playBannerSong(targetId)
      break
    case 2:
      void router.push(`/playlist/${targetId}`)
      break
    case 3:
      void router.push(`/singer/${targetId}`)
      break
    case 4:
      void router.push(`/album/${targetId}`)
      break
  }
}

async function playBannerSong(songId: number): Promise<void> {
  try {
    const song = await getSongDetail(songId)
    playerStore.playSong(song)
  } catch {
    // 歌曲可能已下架，拦截器已提示
  }
}

/** 点推荐区封面播放：整个推荐列表作为播放队列 */
function playFromRecommend(_row: SongRow, index: number): void {
  playerStore.setPlaylist(recommendSongs.value, index)
}

/** 点热门区封面播放：整个热门列表作为播放队列 */
function playFromHot(_row: SongRow, index: number): void {
  playerStore.setPlaylist(hotSongs.value, index)
}

function handleLike(row: SongRow): void {
  toggleSongLike(row.id, [...recommendSongs.value, ...hotSongs.value])
}
</script>
