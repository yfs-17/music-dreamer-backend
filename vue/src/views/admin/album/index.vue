<template>
  <div class="space-y-4">
    <PageHeader title="专辑管理" subtitle="创建专辑、维护封面与发行信息">
      <template #extra>
        <el-button type="primary" @click="openCreate">
          <el-icon class="mr-1"><Plus /></el-icon>
          新增专辑
        </el-button>
      </template>
    </PageHeader>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[300px]"
        placeholder="专辑名 / 歌手名"
        clearable
        @keyup.enter="load"
        @clear="load"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <span class="text-sm text-gray-500">共 {{ total }} 张</span>
    </div>

    <div class="card p-2">
      <el-table v-loading="loading" :data="albums" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="封面" width="76">
          <template #default="{ row }">
            <CoverImage :src="row.coverUrl" :alt="row.albumName" size="xs" />
          </template>
        </el-table-column>
        <el-table-column prop="albumName" label="专辑名" min-width="180" />
        <el-table-column prop="singerName" label="歌手" min-width="140">
          <template #default="{ row }">
            {{ row.singerName || `歌手 ${row.singerId}` }}
          </template>
        </el-table-column>
        <el-table-column prop="releaseDate" label="发行日期" width="130">
          <template #default="{ row }">{{ row.releaseDate || '—' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="right">
          <template #default="{ row }">
            <el-button link @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑专辑' : '新增专辑'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="专辑名" prop="albumName">
          <el-input v-model="form.albumName" maxlength="150" />
        </el-form-item>

        <el-form-item label="歌手" prop="singerId">
          <SingerSelect
            ref="singerSelectRef"
            v-model="form.singerId"
            @change="handleSingerChange"
          />
        </el-form-item>

        <el-form-item label="封面">
          <div class="flex w-full gap-2">
            <el-input v-model="form.coverUrl" placeholder="图片地址" maxlength="255" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleCoverUpload"
            >
              <el-button :loading="uploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="发行日期">
          <el-date-picker
            v-model="form.releaseDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择发行日期"
            class="!w-full"
          />
        </el-form-item>

        <el-form-item label="简介">
          <el-input v-model="form.intro" type="textarea" :rows="4" maxlength="5000" />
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
import { onMounted, reactive, ref } from 'vue'
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
  type UploadFile,
} from 'element-plus'

import {
  createAlbum,
  deleteAlbum,
  getAlbumManagePage,
  updateAlbum,
} from '@/api/admin'
import { uploadCover } from '@/api/upload'
import SingerSelect from '@/components/admin/SingerSelect.vue'
import CoverImage from '@/components/common/CoverImage.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Album, Singer } from '@/types'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const albums = ref<Album[]>([])
const total = ref(0)
const keyword = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await getAlbumManagePage({
      pageNum: 1,
      pageSize: 100,
      keyword: keyword.value.trim() || undefined,
    })
    albums.value = result.records
    total.value = result.total
  } catch {
    albums.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const singerSelectRef = ref<InstanceType<typeof SingerSelect>>()
const uploading = ref(false)

const form = reactive({
  albumName: '',
  singerId: undefined as number | undefined,
  singerName: '',
  coverUrl: '',
  releaseDate: '',
  intro: '',
})

const rules: FormRules = {
  albumName: [{ required: true, message: '请输入专辑名', trigger: 'blur' }],
  singerId: [{ required: true, message: '请选择歌手', trigger: 'change' }],
}

function resetForm(): void {
  form.albumName = ''
  form.singerId = undefined
  form.singerName = ''
  form.coverUrl = ''
  form.releaseDate = ''
  form.intro = ''
}

function openCreate(): void {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(album: Album): void {
  editingId.value = album.id
  form.albumName = album.albumName
  form.singerId = album.singerId
  form.singerName = album.singerName ?? ''
  form.coverUrl = album.coverUrl ?? ''
  form.releaseDate = album.releaseDate ?? ''
  form.intro = album.intro ?? ''
  dialogVisible.value = true
}

function handleSingerChange(singer?: Singer): void {
  form.singerName = singer?.singerName ?? ''
}

async function handleSave(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || !form.singerId) {
    return
  }

  saving.value = true
  try {
    const payload = {
      albumName: form.albumName.trim(),
      singerId: form.singerId,
      singerName: form.singerName.trim() || undefined,
      coverUrl: form.coverUrl.trim() || undefined,
      intro: form.intro.trim() || undefined,
      releaseDate: form.releaseDate || undefined,
    }
    if (editingId.value) {
      await updateAlbum(editingId.value, payload)
      ElMessage.success('专辑已更新')
    } else {
      await createAlbum(payload)
      ElMessage.success('专辑已创建')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(album: Album): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `确定删除专辑「${album.albumName}」吗？关联歌曲的专辑信息会被清空。`,
      '删除确认',
      { type: 'warning' },
    )
  } catch {
    return
  }
  try {
    await deleteAlbum(album.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleCoverUpload(file: UploadFile): Promise<void> {
  if (!file.raw) return
  uploading.value = true
  try {
    form.coverUrl = (await uploadCover(file.raw)).fileUrl
    ElMessage.success('封面已上传')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    uploading.value = false
  }
}
</script>
