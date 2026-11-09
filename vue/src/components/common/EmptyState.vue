<template>
  <el-empty :image-size="imageSize" :description="description">
    <!-- 操作按钮（例如「去发现音乐」） -->
    <slot />
  </el-empty>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    description?: string
    imageSize?: number
  }>(),
  {
    description: '暂无数据',
    imageSize: 90,
  },
)
</script>
