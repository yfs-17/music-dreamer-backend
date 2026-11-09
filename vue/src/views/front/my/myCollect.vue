<template>
  <div class="space-y-4">
    <PageHeader title="我的收藏" subtitle="收藏记录来自 t_like，按 targetType 分为歌曲 / 歌单 / 歌手" />

    <!-- 三个 tab 与 LikeTargetTypeEnum 一一对应：歌曲=1 歌单=2 歌手=3 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="歌曲" name="song">
        <div class="card p-2">
          <SongList
            :songs="songRows"
            :loading="loading"
            show-like
            show-album
            empty-text="还没有收藏的歌曲"
            @play="handlePlay"
            @like="handleUnlike"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="歌单" name="playlist">
        <SkeletonGrid v-if="loading" :count="5" />
        <div v-else-if="playlistLikes.length" class="cover-grid">
          <CoverCard
            v-for="item in playlistLikes"
            :key="item.id"
            :title="item.targetName ?? '未知歌单'"
            :cover="item.targetCover"
          >
            <template #footer>
              <el-button
                size="small"
                class="mt-2 w-full"
                @click.stop="handleUnlikeTarget(item, LikeTargetTypeEnum.PLAYLIST)"
              >
                取消收藏
              </el-button>
            </template>
          </CoverCard>
        </div>
        <div v-else class="card">
          <EmptyState
            description="还没有收藏的歌单"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="歌手" name="singer">
        <SkeletonGrid v-if="loading" :count="5" round />
        <div v-else-if="singerLikes.length" class="cover-grid">
          <CoverCard
            v-for="item in singerLikes"
            :key="item.id"
            :title="item.targetName ?? '未知歌手'"
            :cover="item.targetCover"
            round
          >
            <template #footer>
              <el-button
                size="small"
                class="mt-2 w-full"
                @click.stop="handleUnlikeTarget(item, LikeTargetTypeEnum.SINGER)"
              >
                取消收藏
              </el-button>
            </template>
          </CoverCard>
        </div>
        <div v-else class="card">
          <EmptyState
            description="还没有收藏的歌手"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getLikes, toggleLike } from '@/api/like'
import { getSongsByIds } from '@/api/music'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { usePlayerStore } from '@/store/modules/player'
import {
  LikeTargetTypeEnum,
  type LikeRecord,
  type LikeTargetTypeValue,
  type Song,
  type SongRow,
} from '@/types'

const loading = usePageLoading(true)
const activeTab = ref('song')
const playerStore = usePlayerStore()

const likes = ref<LikeRecord[]>([])
const songMap = ref<Map<number, Song>>(new Map())

onMounted(async () => {
  try {
    // 三个 tab 共用一次查询结果，按 targetType 在前端分组
    const result = await getLikes({ pageNum: 1, pageSize: 100 })
    likes.value = result.records

    // 歌曲 tab 需要音频地址、歌手、专辑、时长，批量从音乐服务补齐
    const ids = result.records
      .filter((item) => item.targetType === LikeTargetTypeEnum.SONG)
      .map((item) => item.targetId)
    const songs = ids.length ? await getSongsByIds(ids) : []
    songMap.value = new Map(songs.map((song) => [song.id, song]))
  } catch {
    likes.value = []
    songMap.value = new Map()
  } finally {
    loading.value = false
  }
})

function handlePlay(row: SongRow): void {
  const song = songMap.value.get(row.id)
  if (song) {
    playerStore.playSong(song)
  }
}

/** 点击已收藏歌曲的星标 = 取消收藏，直接从当前列表移除 */
async function handleUnlike(row: SongRow): Promise<void> {
  try {
    await toggleLike({
      targetId: row.id,
      targetType: LikeTargetTypeEnum.SONG,
    })
    likes.value = likes.value.filter(
      (item) =>
        !(
          item.targetType === LikeTargetTypeEnum.SONG && item.targetId === row.id
        ),
    )
    songMap.value.delete(row.id)
    ElMessage.success('已取消收藏')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

/** 歌单 / 歌手 tab 的取消收藏 */
async function handleUnlikeTarget(
  item: LikeRecord,
  targetType: LikeTargetTypeValue,
): Promise<void> {
  try {
    await toggleLike({ targetId: item.targetId, targetType })
    likes.value = likes.value.filter((record) => record.id !== item.id)
    ElMessage.success('已取消收藏')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

const songRows = computed<SongRow[]>(() =>
  likes.value
    .filter((item) => item.targetType === LikeTargetTypeEnum.SONG)
    .map((item) => songMap.value.get(item.targetId))
    .filter((song): song is Song => Boolean(song))
    .map((song) => ({
      id: song.id,
      songName: song.songName,
      singerName: song.singerName,
      albumName: song.albumName,
      coverUrl: song.coverUrl,
      duration: song.duration,
      liked: true,
    })),
)

const playlistLikes = computed(() =>
  likes.value.filter((item) => item.targetType === LikeTargetTypeEnum.PLAYLIST),
)

const singerLikes = computed(() =>
  likes.value.filter((item) => item.targetType === LikeTargetTypeEnum.SINGER),
)
</script>
