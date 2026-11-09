<template>
  <div class="space-y-4">
    <PageHeader title="歌手" subtitle="数据来自 t_singer" />

    <div class="toolbar">
      <el-radio-group v-model="region">
        <el-radio-button v-for="item in REGIONS" :key="item" :value="item">
          {{ item }}
        </el-radio-button>
      </el-radio-group>

      <span class="text-sm text-gray-500">共 {{ filteredSingers.length }} 位歌手</span>
    </div>

    <!-- 字母索引条，本页的视觉特征 -->
    <div class="flex flex-wrap gap-1">
      <button
        v-for="letter in LETTERS"
        :key="letter"
        type="button"
        class="h-7 w-7 rounded text-xs transition"
        :class="
          activeLetter === letter
            ? 'bg-brand font-medium text-white'
            : 'text-gray-500 hover:bg-gray-100 hover:text-gray-900'
        "
        @click="activeLetter = letter"
      >
        {{ letter }}
      </button>
    </div>

    <SkeletonGrid v-if="loading" :count="10" round />

    <div v-else-if="filteredSingers.length" class="cover-grid">
      <CoverCard
        v-for="item in filteredSingers"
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
      <EmptyState description="当前筛选下没有歌手" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { getSingerPage } from '@/api/singer'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { useSingerFollow } from '@/composables/useSingerFollow'
import type { SingerItem } from '@/types'

/** 区域筛选值，需与 t_singer.region 中实际存在的值一致 */
const REGIONS = ['全部', '北京', '上海', '广州']

const LETTERS = ['#', ...'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('')]

const loading = usePageLoading(true)
const region = ref(REGIONS[0])
const activeLetter = ref(LETTERS[0])

const singers = ref<SingerItem[]>([])
const { loadFollowedStates, toggleFollow } = useSingerFollow()

onMounted(async () => {
  try {
    // 歌手总量不大，一次取 100 条，区域和字母在前端筛选，避免每次点击都发请求
    const result = await getSingerPage({ pageNum: 1, pageSize: 100 })
    singers.value = result.records
    await loadFollowedStates(singers.value)
  } catch {
    singers.value = []
  } finally {
    loading.value = false
  }
})

const filteredSingers = computed(() =>
  singers.value.filter((item) => {
    if (region.value !== '全部' && item.region !== region.value) {
      return false
    }
    // 没有引入拼音库，中文歌手名统一归到 "#"，选中 "#" 时显示全部
    if (activeLetter.value === '#') {
      return true
    }
    return item.singerName.toUpperCase().startsWith(activeLetter.value)
  }),
)
</script>
