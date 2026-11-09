<template>
  <div class="space-y-4">
    <PageHeader title="歌单管理" subtitle="查看全部歌单（含私密）并删除违规内容" />

    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[300px]"
        placeholder="标题 / 创建者"
        clearable
        @keyup.enter="load"
        @clear="load"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <span class="text-sm text-gray-500">共 {{ total }} 个</span>
    </div>

    <div class="card p-2">
      <el-table v-loading="loading" :data="playlists" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="creatorNickname" label="创建者" width="140">
          <template #default="{ row }">{{ row.creatorNickname || '—' }}</template>
        </el-table-column>
        <el-table-column prop="songCount" label="歌曲数" width="100" align="right" />
        <el-table-column prop="playCount" label="播放量" width="110" align="right" />
        <el-table-column label="可见性" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isPublic === 1 ? 'success' : 'info'">
              {{ row.isPublic === 1 ? '公开' : '私密' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { deletePlaylistByAdmin, getPlaylistManagePage } from '@/api/admin'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Playlist } from '@/types'

const loading = ref(false)
const playlists = ref<Playlist[]>([])
const total = ref(0)
const keyword = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await getPlaylistManagePage({
      pageNum: 1,
      pageSize: 100,
      keyword: keyword.value.trim() || undefined,
    })
    playlists.value = result.records
    total.value = result.total
  } catch {
    playlists.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

async function handleDelete(playlist: Playlist): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除歌单「${playlist.title}」吗？`, '删除确认', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deletePlaylistByAdmin(playlist.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

function formatTime(value?: string): string {
  return value ? value.replace('T', ' ').slice(0, 16) : '—'
}
</script>
