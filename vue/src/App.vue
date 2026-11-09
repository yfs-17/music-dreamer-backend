<template>
  <router-view />
  <!-- 全局唯一的 <audio>，不随路由销毁，切页时音乐不断 -->
  <AudioPlayer />
</template>

<script setup lang="ts">
import AudioPlayer from '@/components/player/AudioPlayer.vue'

// 路由出口 + 全局播放器。前台布局 / 后台布局由各自的路由记录挂载。
</script>
