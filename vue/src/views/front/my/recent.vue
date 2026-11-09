<template>
  <div class="space-y-4">
    <PageHeader title="最近播放" subtitle="记录来自 t_history">
      <template #extra>
        <el-button type="primary" :disabled="!rows.length" @click="playAll">
          <el-icon class="mr-1"><VideoPlay /></el-icon>
          播放全部
        </el-button>
        <el-button :disabled="!rows.length" @click="handleClear">清空记录</el-button>
      </template>
    </PageHeader>

    <div class="toolbar">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        value-format="YYYY-MM-DD"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
      />
      <span class="text-sm text-gray-500">共 {{ rows.length }} 条记录</span>
    </div>

    <div class="card p-2">
      <SongList
        :songs="rows"
        :loading="loading"
        :show-album="false"
        extra-title="收听时间"
        empty-text="还没有播放记录"
        @play="handlePlay"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getHistoryPage, getSongDetail } from '@/api/music'
import PageHeader from '@/components/common/PageHeader.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { usePlayerStore } from '@/store/modules/player'
import type { PlayHistory, SongRow } from '@/types'
import { formatRelativeTime } from '@/utils/format'

const playerStore = usePlayerStore()

const loading = usePageLoading()
const dateRange = ref<[string, string] | null>(null)

const history = ref<PlayHistory[]>([])

onMounted(async () => {
  loading.value = true
  try {
    // 暂未做分页器，一次取最近 100 条；日期筛选在前端完成
    const result = await getHistoryPage({ pageNum: 1, pageSize: 100 })
    history.value = result.records
  } catch {
    history.value = []
  } finally {
    loading.value = false
  }
})

/** 日期范围筛选。playTime 是 ISO 字符串，取前 10 位即 yyyy-MM-dd */
const filteredHistory = computed(() => {
  const range = dateRange.value
  if (!range) {
    return history.value
  }
  const [start, end] = range
  return history.value.filter((item) => {
    const day = item.playTime?.slice(0, 10)
    return !!day && day >= start && day <= end
  })
})

// PlayHistory 没有专辑字段，所以表格要关掉专辑列，避免出现一整列 "—"
const rows = computed<SongRow[]>(() =>
  filteredHistory.value.map((item) => ({
    id: item.songId,
    songName: item.songName ?? '未知歌曲',
    singerName: item.singerName,
    coverUrl: item.coverUrl,
    duration: item.playDuration,
    extra: formatRelativeTime(item.playTime),
  })),
)

/** 历史里只有冗余字段、没有 audioUrl，播放前按 songId 拉一次详情 */
async function handlePlay(row: SongRow): Promise<void> {
  try {
    const song = await getSongDetail(row.id)
    playerStore.playSong(song)
  } catch {
    // 歌曲可能已下架，拦截器已提示
  }
}

/** 播放全部：同一首歌在历史里可能出现多次，先按 songId 去重 */
async function playAll(): Promise<void> {
  const ids = [...new Set(rows.value.map((row) => row.id))]
  try {
    const songs = await Promise.all(ids.map((id) => getSongDetail(id)))
    playerStore.setPlaylist(songs, 0)
  } catch {
    ElMessage.error('部分歌曲已下架，播放列表未能完整加载')
  }
}

function handleClear(): void {
  // 后端暂无清空接口，先给明确反馈而不是静默无响应
  ElMessage.info('清空记录功能暂未开放')
}
</script>
