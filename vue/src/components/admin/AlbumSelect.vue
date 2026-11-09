<template>
  <el-select
    v-model="value"
    :placeholder="placeholder"
    :disabled="disabled"
    :loading="loading"
    filterable
    clearable
    class="!w-full"
    @change="handleChange"
  >
    <el-option
      v-for="album in visibleAlbums"
      :key="album.id"
      :label="album.albumName"
      :value="album.id"
    >
      <div class="flex items-center justify-between gap-3">
        <span class="truncate">{{ album.albumName }}</span>
        <span class="shrink-0 text-xs text-gray-400">
          {{ album.singerName || `歌手 ${album.singerId}` }}
        </span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { getAlbumOptions } from '@/api/admin'
import type { Album } from '@/types'

/**
 * 专辑下拉框：数据来自 /admin/album/options。
 * 传入 singerId 后只展示该歌手的专辑，为空时展示全部。
 */
const props = withDefaults(
  defineProps<{
    modelValue?: number | null
    /** 指定后只显示该歌手的专辑；为空则显示全部 */
    singerId?: number | null
    placeholder?: string
    disabled?: boolean
  }>(),
  {
    modelValue: undefined,
    singerId: undefined,
    placeholder: '搜索并选择专辑（可不选）',
    disabled: false,
  },
)

const emit = defineEmits<{
  'update:modelValue': [value: number | undefined]
  change: [album: Album | undefined]
}>()

const albums = ref<Album[]>([])
const loading = ref(false)

const value = computed({
  get: () => props.modelValue ?? undefined,
  set: (val: number | undefined) => emit('update:modelValue', val),
})

const visibleAlbums = computed(() =>
  props.singerId
    ? albums.value.filter((album) => album.singerId === props.singerId)
    : albums.value,
)

async function reload(): Promise<void> {
  loading.value = true
  try {
    albums.value = await getAlbumOptions()
  } catch {
    albums.value = []
  } finally {
    loading.value = false
  }
}

onMounted(reload)
defineExpose({ reload })

function handleChange(val: unknown): void {
  const id = typeof val === 'number' ? val : undefined
  emit('change', albums.value.find((album) => album.id === id))
}
</script>
