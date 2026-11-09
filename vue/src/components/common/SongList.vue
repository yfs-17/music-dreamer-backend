<template>
  <!--
    用 el-table 而不是 flex 行：数据为空时表头仍然渲染，页面立刻呈现"有结构的空"，
    这正是模板阶段想要的效果；排序、斑马纹、多选也都是现成的。
  -->
  <el-table
    :data="songs"
    row-key="id"
    :max-height="maxHeight"
    :row-class-name="rowClassName"
    @selection-change="handleSelectionChange"
  >
    <el-table-column v-if="selectable" type="selection" width="44" />

    <el-table-column v-if="showIndex" label="#" width="56" align="center">
      <template #default="{ $index }">
        <slot name="index" :index="$index">
          <span class="text-xs text-gray-400">{{ $index + 1 + indexOffset }}</span>
        </slot>
      </template>
    </el-table-column>

    <!-- 主列用 min-width 自适应；下面几列是窄列，用 width 固定，避免右侧留白 -->
    <el-table-column label="歌曲" min-width="240">
      <template #default="{ row, $index }">
        <slot name="title" :row="row" :index="$index">
          <div class="flex items-center gap-3">
            <CoverImage
              :src="row.coverUrl"
              :alt="row.songName"
              size="xs"
              rounded="md"
              playable
              @play="emit('play', row, $index)"
            />
            <div class="min-w-0">
              <p class="truncate text-sm text-gray-900">{{ row.songName }}</p>
              <p class="truncate text-xs text-gray-500">{{ row.singerName || '未知歌手' }}</p>
            </div>
          </div>
        </slot>
      </template>
    </el-table-column>

    <el-table-column v-if="showAlbum" label="专辑" min-width="140">
      <template #default="{ row }">
        <span class="block truncate text-sm text-gray-500">{{ row.albumName || '—' }}</span>
      </template>
    </el-table-column>

    <el-table-column v-if="extraTitle" :label="extraTitle" width="140">
      <template #default="{ row }">
        <span class="block truncate text-xs text-gray-500">{{ row.extra || '—' }}</span>
      </template>
    </el-table-column>

    <el-table-column v-if="showDuration" label="时长" width="90" align="right">
      <template #default="{ row }">
        <span class="text-xs text-gray-500">{{ formatDuration(row.duration) }}</span>
      </template>
    </el-table-column>

    <el-table-column v-if="hasActionsColumn" width="200" align="right">
      <template #default="{ row, $index }">
        <!--
          内置按钮必须放在约定插槽之外：页面传了 #actions 时插槽会整体替换默认内容，
          以前收藏按钮写在插槽 fallback 里，导致所有自定义操作列的页面都看不到收藏入口。
        -->
        <el-button
          v-if="showLike"
          link
          size="small"
          :title="row.liked ? '取消收藏' : '收藏'"
          @click="emit('like', row, $index)"
        >
          <el-icon :size="16">
            <component :is="row.liked ? 'StarFilled' : 'Star'" />
          </el-icon>
        </el-button>

        <slot name="actions" :row="row" :index="$index" />

        <el-button v-if="showRemove" link size="small" type="danger" @click="emit('remove', row, $index)">
          {{ removeText }}
        </el-button>
      </template>
    </el-table-column>

    <template #empty>
      <!-- 加载中在表体内放骨架行，表头保留 —— 整张表换成骨架会闪一下，很突兀 -->
      <div v-if="loading" class="space-y-3 py-2">
        <div v-for="i in skeletonRows" :key="i" class="flex items-center gap-3">
          <el-skeleton-item variant="image" class="!h-10 !w-10 !rounded-md" />
          <div class="flex-1 space-y-1.5">
            <el-skeleton-item variant="text" class="!w-1/3" />
            <el-skeleton-item variant="text" class="!w-1/5" />
          </div>
        </div>
      </div>

      <template v-else>
        <slot name="empty">
          <EmptyState :description="emptyText" :image-size="80" />
        </slot>
      </template>
    </template>
  </el-table>
</template>

<script setup lang="ts">
import { computed, useSlots } from 'vue'

import type { SongRow } from '@/types'
import { formatDuration } from '@/utils/format'
import CoverImage from './CoverImage.vue'
import EmptyState from './EmptyState.vue'

const props = withDefaults(
  defineProps<{
    songs: SongRow[]
    loading?: boolean
    emptyText?: string
    showIndex?: boolean
    showAlbum?: boolean
    showDuration?: boolean
    showLike?: boolean
    showRemove?: boolean
    removeText?: string
    selectable?: boolean
    /** 附加列的标题，有值才渲染这一列 */
    extraTitle?: string
    /** 正在播放的歌曲 id，对应的行会高亮 */
    currentSongId?: number
    maxHeight?: number | string
    /** 榜单 / 分页场景的序号偏移 */
    indexOffset?: number
    /** 加载态骨架行数。按列表预期的条数传，避免数据到达时页面突然长高一大截 */
    skeletonRows?: number
  }>(),
  {
    loading: false,
    emptyText: '暂无歌曲',
    showIndex: true,
    showAlbum: true,
    showDuration: true,
    showLike: false,
    showRemove: false,
    removeText: '移除',
    selectable: false,
    extraTitle: '',
    currentSongId: undefined,
    maxHeight: undefined,
    indexOffset: 0,
    skeletonRows: 6,
  },
)

const emit = defineEmits<{
  play: [row: SongRow, index: number]
  like: [row: SongRow, index: number]
  remove: [row: SongRow, index: number]
  'selection-change': [rows: SongRow[]]
}>()

const slots = useSlots()

// 父组件没传 actions 插槽，也没有内置按钮时，整列都不渲染
const hasActionsColumn = computed(
  () => props.showLike || props.showRemove || Boolean(slots.actions),
)

function rowClassName({ row }: { row: SongRow }): string {
  return row.id === props.currentSongId ? 'is-playing' : ''
}

function handleSelectionChange(rows: SongRow[]): void {
  emit('selection-change', rows)
}
</script>
