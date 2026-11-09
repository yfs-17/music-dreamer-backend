<template>
  <div class="mb-6 flex flex-wrap items-end justify-between gap-4">
    <div class="flex min-w-0 items-center gap-3">
      <el-button v-if="showBack" link :title="'返回'" @click="router.back()">
        <el-icon :size="18"><ArrowLeft /></el-icon>
      </el-button>

      <div class="min-w-0">
        <h1 class="truncate text-2xl font-semibold text-gray-900">{{ title }}</h1>
        <p v-if="subtitle" class="mt-1 text-sm text-gray-500">{{ subtitle }}</p>
      </div>
    </div>

    <div class="flex shrink-0 items-center gap-2">
      <slot name="extra" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

withDefaults(
  defineProps<{
    title: string
    subtitle?: string
    showBack?: boolean
  }>(),
  {
    subtitle: '',
    showBack: false,
  },
)

const router = useRouter()
</script>
