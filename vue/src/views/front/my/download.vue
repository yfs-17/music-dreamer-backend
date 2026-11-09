<template>
  <div class="space-y-4">
    <PageHeader title="我的下载" subtitle="下载记录保存在 music-music 服务，登录后可在任意设备查看">
      <template #extra>
        <el-button :loading="loading" @click="load">
          <el-icon class="mr-1"><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="danger" plain :disabled="!records.length" @click="handleClear">
          清空记录
        </el-button>
      </template>
    </PageHeader>

    <div class="toolbar">
      <span class="text-sm text-gray-500">共 {{ total }} 首</span>
    </div>

    <div class="card p-2">
      <SongList
        :songs="rows"
        :loading="loading"
        show-remove
        remove-text="移除"
        extra-title="下载时间"
        empty-text="还没有下载记录"
        @play="handlePlay"
        @remove="handleRemove"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  clearDownloads,
  getDownloadPage,
  getSongDetail,
  removeDownload,
} from '@/api/music'
import PageHeader from '@/components/common/PageHeader.vue'
import SongList from '@/components/common/SongList.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { usePlayerStore } from '@/store/modules/player'
import type { DownloadRecord, SongRow } from '@/types'
import { formatDateTime } from '@/utils/format'

const loading = usePageLoading(true)
const playerStore = usePlayerStore()

const records = ref<DownloadRecord[]>([])
const total = ref(0)

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await getDownloadPage({ pageNum: 1, pageSize: 100 })
    records.value = result.records
    total.value = result.total
  } catch {
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

const rows = computed<SongRow[]>(() =>
  records.value.map((record) => ({
    id: record.songId,
    songName: record.songName ?? '未知歌曲',
    singerName: record.singerName,
    coverUrl: record.coverUrl,
    duration: record.duration,
    extra: record.createTime
      ? formatDateTime(record.createTime, 'MM-DD HH:mm')
      : '',
  })),
)

/** 下载记录只有展示快照，播放前按 songId 拉一次详情 */
async function handlePlay(row: SongRow): Promise<void> {
  try {
    const song = await getSongDetail(row.id)
    playerStore.playSong(song)
  } catch {
    // 歌曲可能已下架，拦截器已提示
  }
}

async function handleRemove(row: SongRow): Promise<void> {
  try {
    await removeDownload(row.id)
    records.value = records.value.filter((record) => record.songId !== row.id)
    total.value = Math.max(total.value - 1, 0)
    ElMessage.success('已移除下载记录')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleClear(): Promise<void> {
  try {
    await ElMessageBox.confirm('确定清空全部下载记录吗？', '清空确认', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await clearDownloads()
    records.value = []
    total.value = 0
    ElMessage.success('已清空')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}
</script>
