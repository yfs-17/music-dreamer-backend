<!--
  详情页（专辑 / 歌单 / 歌手）首次加载时的骨架。
  结构与真实内容对齐：上面是信息卡片，下面是歌曲表格。
  详情页如果只放一个 v-loading 转圈，内容到达时页面会从几十像素暴涨到几百像素，
  切换路由时看起来就是"抖一下"。
-->
<template>
  <div class="space-y-6" aria-busy="true">
    <section class="card flex flex-col gap-6 p-6 md:flex-row md:items-center">
      <div class="shrink-0" :class="coverClass">
        <el-skeleton animated>
          <template #template>
            <el-skeleton-item
              variant="image"
              class="aspect-square w-full"
              :class="round ? 'rounded-full' : 'rounded-xl'"
            />
          </template>
        </el-skeleton>
      </div>

      <div class="min-w-0 flex-1">
        <el-skeleton animated>
          <template #template>
            <el-skeleton-item variant="h1" class="!w-2/5" />
            <el-skeleton-item variant="text" class="mt-3 !w-3/5" />
            <el-skeleton-item variant="text" class="mt-2 !w-4/5" />
            <el-skeleton-item variant="button" class="mt-5 !h-8 !w-24" />
          </template>
        </el-skeleton>
      </div>
    </section>

    <section class="card p-2">
      <el-skeleton animated>
        <template #template>
          <div class="space-y-3 px-4 py-3">
            <div v-for="i in rows" :key="i" class="flex items-center gap-3 py-2">
              <el-skeleton-item variant="image" class="!h-10 !w-10 !rounded-md" />
              <div class="flex-1 space-y-1.5">
                <el-skeleton-item variant="text" class="!w-1/3" />
                <el-skeleton-item variant="text" class="!w-1/5" />
              </div>
            </div>
          </div>
        </template>
      </el-skeleton>
    </section>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    /** 封面骨架宽度，与各详情页真实封面宽度保持一致 */
    coverClass?: string
    /** 圆形骨架（歌手头像） */
    round?: boolean
    /** 歌曲列表骨架行数 */
    rows?: number
  }>(),
  {
    coverClass: 'w-[200px]',
    round: false,
    rows: 6,
  },
)
</script>
