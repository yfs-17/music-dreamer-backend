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
      v-for="singer in singers"
      :key="singer.id"
      :label="singer.singerName"
      :value="singer.id"
    >
      <div class="flex items-center justify-between gap-3">
        <span class="truncate">{{ singer.singerName }}</span>
        <span v-if="singer.status === 0" class="shrink-0 text-xs text-gray-400">已下架</span>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { getSingerOptions } from '@/api/admin'
import type { Singer } from '@/types'

/**
 * 歌手下拉框：数据来自管理端 /admin/singer/options，包含全部歌手（含下架），
 * 支持输入关键字本地过滤。选择后通过 change 事件回传完整歌手对象。
 */
const props = withDefaults(
  defineProps<{
    modelValue?: number | null
    placeholder?: string
    disabled?: boolean
  }>(),
  {
    modelValue: undefined,
    placeholder: '搜索并选择歌手',
    disabled: false,
  },
)

const emit = defineEmits<{
  'update:modelValue': [value: number | undefined]
  change: [singer: Singer | undefined]
}>()

const singers = ref<Singer[]>([])
const loading = ref(false)

const value = computed({
  get: () => props.modelValue ?? undefined,
  set: (val: number | undefined) => emit('update:modelValue', val),
})

async function reload(): Promise<void> {
  loading.value = true
  try {
    singers.value = await getSingerOptions()
  } catch {
    singers.value = []
  } finally {
    loading.value = false
  }
}

onMounted(reload)
defineExpose({ reload })

function handleChange(val: unknown): void {
  const id = typeof val === 'number' ? val : undefined
  emit('change', singers.value.find((singer) => singer.id === id))
}
</script>
