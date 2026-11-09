<template>
  <el-dialog v-model="visible" title="加入歌单" width="420px">
    <div v-if="loading" class="py-8 text-center text-sm text-gray-400">加载中…</div>

    <div v-else-if="playlists.length" class="max-h-[320px] space-y-2 overflow-y-auto">
      <button
        v-for="item in playlists"
        :key="item.id"
        type="button"
        class="flex w-full items-center gap-3 rounded-lg border p-2 text-left transition"
        :class="
          selectedId === item.id
            ? 'border-brand bg-brand-50'
            : 'border-gray-200 hover:bg-gray-50'
        "
        @click="selectedId = item.id"
      >
        <CoverImage :src="item.coverUrl" size="xs" rounded="md" />
        <div class="min-w-0">
          <p class="truncate text-sm text-gray-900">{{ item.title }}</p>
          <p class="text-xs text-gray-400">{{ item.songCount ?? 0 }} 首</p>
        </div>
      </button>
    </div>

    <EmptyState v-else description="还没有歌单，先去「我的歌单」创建" :image-size="70" />

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!selectedId" :loading="saving" @click="handleConfirm">
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { addSongToPlaylist, getMyPlaylists } from '@/api/list'
import type { Playlist, SongItem } from '@/types'
import CoverImage from './CoverImage.vue'
import EmptyState from './EmptyState.vue'

const props = defineProps<{
  /** 待加入的歌曲，为空时不发起请求 */
  song: SongItem | null
}>()

const visible = defineModel<boolean>({ required: true })

const loading = ref(false)
const saving = ref(false)
const playlists = ref<Playlist[]>([])
const selectedId = ref<number | null>(null)

watch(visible, async (open) => {
  if (!open) {
    return
  }
  selectedId.value = null
  loading.value = true
  try {
    const result = await getMyPlaylists({ pageNum: 1, pageSize: 100 })
    playlists.value = result.records
  } catch {
    playlists.value = []
  } finally {
    loading.value = false
  }
})

async function handleConfirm(): Promise<void> {
  if (!props.song || !selectedId.value) {
    return
  }
  saving.value = true
  try {
    await addSongToPlaylist(selectedId.value, {
      songId: props.song.id,
      songName: props.song.songName,
      singerName: props.song.singerName,
      coverUrl: props.song.coverUrl,
      audioUrl: props.song.audioUrl,
      duration: props.song.duration,
    })
    ElMessage.success('已加入歌单')
    visible.value = false
  } catch {
    // 错误提示由 axios 拦截器统一处理（例如歌曲已在歌单中）
  } finally {
    saving.value = false
  }
}
</script>
