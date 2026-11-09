<template>
  <div class="flex min-h-screen flex-col items-center justify-center gap-4 bg-gray-50">
    <p class="text-6xl font-semibold text-brand">404</p>
    <p class="text-gray-500">页面不存在或已被移除</p>
    <div class="flex gap-3">
      <el-button type="primary" @click="router.replace('/')">回到首页</el-button>
      <el-button @click="router.back()">返回上一页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
