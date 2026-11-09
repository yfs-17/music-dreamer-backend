<template>
  <div class="space-y-4">
    <PageHeader title="歌曲管理" subtitle="发布歌曲、编辑信息与上下架">
      <template #extra>
        <el-button type="primary" @click="openCreate">
          <el-icon class="mr-1"><Plus /></el-icon>
          发布歌曲
        </el-button>
      </template>
    </PageHeader>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[300px]"
        placeholder="歌名 / 歌手 / 专辑"
        clearable
        @keyup.enter="load"
        @clear="load"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <span class="text-sm text-gray-500">共 {{ total }} 首</span>
    </div>

    <div class="card p-2">
      <el-table v-loading="loading" :data="songs" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="songName" label="歌曲名" min-width="180" />
        <el-table-column prop="singerName" label="歌手" min-width="130">
          <template #default="{ row }">{{ row.singerName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="albumName" label="专辑" min-width="140">
          <template #default="{ row }">{{ row.albumName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放量" width="110" align="right" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(value: boolean) => handleStatusChange(row, value)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="right">
          <template #default="{ row }">
            <el-button link @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑歌曲' : '发布歌曲'"
      width="720px"
      top="6vh"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="歌曲名" prop="songName">
          <el-input v-model="form.songName" maxlength="150" />
        </el-form-item>

        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="歌手" prop="singerId">
            <SingerSelect
              ref="singerSelectRef"
              v-model="form.singerId"
              @change="handleSingerChange"
            />
          </el-form-item>
          <el-form-item label="专辑">
            <AlbumSelect
              ref="albumSelectRef"
              v-model="form.albumId"
              :singer-id="form.singerId"
              @change="handleAlbumChange"
            />
          </el-form-item>
        </div>

        <el-form-item label="封面">
          <div class="flex w-full gap-2">
            <el-input v-model="form.coverUrl" placeholder="图片地址" maxlength="255" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleCoverUpload"
            >
              <el-button :loading="uploading.cover">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="音频" prop="audioUrl">
          <div class="w-full space-y-1">
            <div class="flex w-full gap-2">
              <el-input
                v-model="form.audioUrl"
                placeholder="mp3 / flac 地址"
                maxlength="255"
                @blur="handleAudioUrlBlur"
              />
              <el-upload
                :auto-upload="false"
                :show-file-list="false"
                accept="audio/*"
                :on-change="handleAudioUpload"
              >
                <el-button :loading="uploading.audio">上传</el-button>
              </el-upload>
            </div>
            <p class="text-xs" :class="form.duration ? 'text-green-600' : 'text-gray-400'">
              {{
                form.duration
                  ? `已自动识别时长 ${formatDuration(form.duration)}`
                  : '上传音频后会自动读取歌曲时长'
              }}
            </p>
          </div>
        </el-form-item>

        <el-form-item label="歌词文件">
          <div class="flex w-full gap-2">
            <el-input v-model="form.lyricUrl" placeholder=".lrc 地址（选填）" maxlength="255" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept=".lrc,.txt"
              :on-change="handleLyricUpload"
            >
              <el-button :loading="uploading.lyric">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="歌词文本">
          <el-input
            v-model="form.lyricText"
            type="textarea"
            :rows="4"
            placeholder="可直接粘贴 LRC 文本（选填）"
          />
        </el-form-item>

        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="逗号分隔" maxlength="255" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref, watch } from 'vue'
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
  type UploadFile,
} from 'element-plus'

import {
  createSong,
  deleteSong,
  getSongManagePage,
  updateSong,
  updateSongStatus,
} from '@/api/admin'
import { uploadAudio, uploadCover, uploadLyric } from '@/api/upload'
import AlbumSelect from '@/components/admin/AlbumSelect.vue'
import SingerSelect from '@/components/admin/SingerSelect.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Album, Singer, Song } from '@/types'
import { probeAudioDuration, readAudioDuration } from '@/utils/audio'
import { formatDuration } from '@/utils/format'

const loading = ref(false)
const songs = ref<Song[]>([])
const total = ref(0)
const keyword = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await getSongManagePage({
      pageNum: 1,
      pageSize: 100,
      keyword: keyword.value.trim() || undefined,
    })
    songs.value = result.records
    total.value = result.total
  } catch {
    songs.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

async function handleStatusChange(row: Song, enabled: boolean): Promise<void> {
  const status = enabled ? 1 : 0
  try {
    await updateSongStatus(row.id, status)
    row.status = status
    ElMessage.success(enabled ? '已上架' : '已下架')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleDelete(row: Song): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除歌曲「${row.songName}」吗？`, '删除确认', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deleteSong(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

/* ------------------------------ 表单 ------------------------------ */
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const singerSelectRef = ref<InstanceType<typeof SingerSelect>>()
const albumSelectRef = ref<InstanceType<typeof AlbumSelect>>()

/** 编辑回填期间不触发"切换歌手清空专辑"的联动 */
let hydrating = false

const form = reactive({
  songName: '',
  singerId: undefined as number | undefined,
  singerName: '',
  albumId: undefined as number | undefined,
  albumName: '',
  coverUrl: '',
  audioUrl: '',
  lyricUrl: '',
  lyricText: '',
  duration: undefined as number | undefined,
  tags: '',
  status: 1,
})

const rules: FormRules = {
  songName: [{ required: true, message: '请输入歌曲名', trigger: 'blur' }],
  singerId: [{ required: true, message: '请选择歌手', trigger: 'change' }],
  audioUrl: [{ required: true, message: '请上传音频或填写音频地址', trigger: 'change' }],
}

// 切换歌手后，之前选的专辑通常不属于新歌手，清空避免脏关联
watch(
  () => form.singerId,
  (newId, oldId) => {
    if (hydrating || newId === oldId || newId === undefined) {
      return
    }
    form.albumId = undefined
    form.albumName = ''
  },
)

function handleSingerChange(singer?: Singer): void {
  form.singerName = singer?.singerName ?? ''
}

function handleAlbumChange(album?: Album): void {
  form.albumName = album?.albumName ?? ''
  // 未选歌手时，根据专辑反推出歌手，减少一次手动选择
  if (album && !form.singerId) {
    form.singerId = album.singerId
    form.singerName = album.singerName ?? ''
  }
}

function refreshOptions(): void {
  void singerSelectRef.value?.reload()
  void albumSelectRef.value?.reload()
}

const uploading = reactive({ cover: false, audio: false, lyric: false })

function resetForm(): void {
  form.songName = ''
  form.singerId = undefined
  form.singerName = ''
  form.albumId = undefined
  form.albumName = ''
  form.coverUrl = ''
  form.audioUrl = ''
  form.lyricUrl = ''
  form.lyricText = ''
  form.duration = undefined
  form.tags = ''
  form.status = 1
}

function openCreate(): void {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
  void nextTick(refreshOptions)
}

function openEdit(song: Song): void {
  editingId.value = song.id
  // 回填期间跳过歌手联动，否则刚设置的 albumId 会被 watch 清空
  hydrating = true
  form.songName = song.songName
  form.singerId = song.singerId
  form.singerName = song.singerName ?? ''
  form.albumId = song.albumId
  form.albumName = song.albumName ?? ''
  form.coverUrl = song.coverUrl ?? ''
  form.audioUrl = song.audioUrl
  form.lyricUrl = song.lyricUrl ?? ''
  form.lyricText = song.lyricText ?? ''
  form.duration = song.duration
  form.tags = song.tags ?? ''
  form.status = song.status ?? 1
  dialogVisible.value = true
  void nextTick(() => {
    hydrating = false
    refreshOptions()
  })

  // 老数据可能没有时长，打开编辑时尝试从音频地址补一次
  if (!song.duration && song.audioUrl) {
    void probeAudioDuration(song.audioUrl)
      .then((duration) => {
        if (
          duration > 0 &&
          !form.duration &&
          editingId.value === song.id &&
          dialogVisible.value
        ) {
          form.duration = duration
        }
      })
      .catch(() => undefined)
  }
}

async function handleSave(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || !form.singerId) {
    return
  }

  saving.value = true
  try {
    const payload = {
      songName: form.songName.trim(),
      singerId: form.singerId,
      singerName: form.singerName.trim() || undefined,
      albumId: form.albumId,
      albumName: form.albumName.trim() || undefined,
      coverUrl: form.coverUrl.trim() || undefined,
      audioUrl: form.audioUrl.trim(),
      lyricUrl: form.lyricUrl.trim() || undefined,
      lyricText: form.lyricText || undefined,
      duration: form.duration ?? 0,
      tags: form.tags.trim() || undefined,
      status: form.status,
    }
    if (editingId.value) {
      await updateSong(editingId.value, payload)
      ElMessage.success('歌曲已更新')
    } else {
      await createSong(payload)
      ElMessage.success('歌曲已发布')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

/* ------------------------------ 上传 ------------------------------ */
async function handleCoverUpload(file: UploadFile): Promise<void> {
  if (!file.raw) return
  uploading.cover = true
  try {
    form.coverUrl = (await uploadCover(file.raw)).fileUrl
    ElMessage.success('封面已上传')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    uploading.cover = false
  }
}

async function handleAudioUpload(file: UploadFile): Promise<void> {
  if (!file.raw) return
  uploading.audio = true
  try {
    // 上传与读取本地音频时长并行，时长以音频文件本身为准
    const [result, duration] = await Promise.all([
      uploadAudio(file.raw),
      readAudioDuration(file.raw).catch(() => 0),
    ])
    form.audioUrl = result.fileUrl
    if (duration > 0) {
      form.duration = duration
    }
    ElMessage.success(
      duration > 0
        ? `音频已上传，自动识别时长 ${formatDuration(duration)}`
        : '音频已上传',
    )
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    uploading.audio = false
  }
}

/** 手动粘贴音频地址后，尝试读取远程音频时长（受跨域限制，失败静默） */
async function handleAudioUrlBlur(): Promise<void> {
  const url = form.audioUrl.trim()
  if (!url || form.duration) {
    return
  }
  const duration = await probeAudioDuration(url).catch(() => 0)
  if (duration > 0) {
    form.duration = duration
    ElMessage.success(`已自动识别时长 ${formatDuration(duration)}`)
  }
}

async function handleLyricUpload(file: UploadFile): Promise<void> {
  if (!file.raw) return
  uploading.lyric = true
  try {
    form.lyricUrl = (await uploadLyric(file.raw)).fileUrl
    ElMessage.success('歌词已上传')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    uploading.lyric = false
  }
}
</script>
