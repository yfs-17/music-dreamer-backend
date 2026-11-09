<template>
  <!--
    根元素必须复用和真实网格完全相同的 .cover-grid 类，
    否则骨架的列数、间距和真实内容对不上，骨架屏就白做了。
  -->
  <div class="cover-grid">
    <div v-for="i in count" :key="i">
      <el-skeleton animated>
        <template #template>
          <!-- el-skeleton-item 的 variant="image" 必须由外部给宽高，否则容器塌陷成 0 高度 -->
          <el-skeleton-item
            variant="image"
            class="aspect-square w-full"
            :class="round ? 'rounded-full' : 'rounded-xl'"
          />
          <div class="mt-2 flex flex-col gap-1.5" :class="round ? 'items-center' : 'items-start'">
            <el-skeleton-item variant="text" class="!w-4/5" />
            <el-skeleton-item v-if="showSubtitle" variant="text" class="!w-2/5" />
          </div>
        </template>
      </el-skeleton>
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    count?: number
    /** 圆形骨架，歌手网格用 */
    round?: boolean
    showSubtitle?: boolean
  }>(),
  {
    count: 10,
    round: false,
    showSubtitle: true,
  },
)
</script>
