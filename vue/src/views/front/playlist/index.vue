<template>
  <div class="space-y-4">
    <PageHeader title="歌单广场" subtitle="发现大家分享的歌单" />

    <div class="toolbar">
      <el-input v-model="keyword" class="max-w-[240px]" placeholder="搜索歌单" clearable>
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-radio-group v-model="category">
        <el-radio-button v-for="item in CATEGORIES" :key="item" :value="item">
          {{ item }}
        </el-radio-button>
      </el-radio-group>

      <span class="text-sm text-gray-500">共 {{ filteredPlaylists.length }} 个歌单</span>
    </div>

    <SkeletonGrid v-if="loading" :count="10" />

    <div v-else-if="filteredPlaylists.length" class="cover-grid">
      <CoverCard
        v-for="item in filteredPlaylists"
        :key="item.id"
        :to="`/playlist/${item.id}`"
        :title="item.title"
        :cover="item.coverUrl"
        :subtitle="item.creatorNickname"
        :badge="formatCount(item.playCount)"
      />
    </div>

    <div v-else class="card">
      <EmptyState description="当前筛选下没有歌单" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

import { getPlaylistPage } from '@/api/list'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import type { Playlist } from '@/types'
import { formatCount } from '@/utils/format'

/**
 * 歌单表没有分类字段，这里按标题/描述做本地包含匹配。
 * 接分类字段后应改为接口参数。
 */
const CATEGORIES = ['全部', '深夜', '夏日', '民谣']

const loading = usePageLoading(true)
const keyword = ref('')
const category = ref(CATEGORIES[0])

const playlists = ref<Playlist[]>([])

async function load(): Promise<void> {
  loading.value = true
  try {
    // 暂未做分页器，一次取 100 个公开歌单
    const result = await getPlaylistPage({
      keyword: keyword.value.trim() || undefined,
      pageNum: 1,
      pageSize: 100,
    })
    playlists.value = result.records
  } catch {
    playlists.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)

// 输入停顿 300ms 再请求，避免每敲一个字都打一次后端
let searchTimer: ReturnType<typeof setTimeout> | undefined
watch(keyword, () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(load, 300)
})

onBeforeUnmount(() => clearTimeout(searchTimer))

const filteredPlaylists = computed(() => {
  if (category.value === '全部') {
    return playlists.value
  }
  return playlists.value.filter(
    (item) =>
      item.title.includes(category.value) || (item.description ?? '').includes(category.value),
  )
})
</script>
