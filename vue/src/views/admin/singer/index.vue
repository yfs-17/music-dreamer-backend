<template>
  <div class="space-y-4">
    <PageHeader title="歌手管理" subtitle="新增、编辑与下架歌手">
      <template #extra>
        <el-button type="primary" @click="openCreate">
          <el-icon class="mr-1"><Plus /></el-icon>
          新增歌手
        </el-button>
      </template>
    </PageHeader>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[300px]"
        placeholder="歌手名 / 地区"
        clearable
        @keyup.enter="load"
        @clear="load"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <span class="text-sm text-gray-500">共 {{ total }} 位</span>
    </div>

    <div class="card p-2">
      <el-table v-loading="loading" :data="singers" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="76">
          <template #default="{ row }">
            <CoverImage :src="row.avatarUrl" :alt="row.singerName" size="xs" rounded="full" />
          </template>
        </el-table-column>
        <el-table-column prop="singerName" label="歌手名" min-width="160" />
        <el-table-column prop="region" label="地区" width="120">
          <template #default="{ row }">{{ row.region || '—' }}</template>
        </el-table-column>
        <el-table-column prop="songCount" label="作品数" width="100" align="right" />
        <el-table-column prop="followCount" label="关注数" width="110" align="right" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '正常' : '下架' }}
            </el-tag>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑歌手' : '新增歌手'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="歌手名" prop="singerName">
          <el-input v-model="form.singerName" maxlength="100" />
        </el-form-item>
        <el-form-item label="地区">
          <el-input v-model="form.region" maxlength="50" placeholder="如：北京" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="flex w-full gap-2">
            <el-input v-model="form.avatarUrl" placeholder="头像地址" maxlength="255" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleAvatarUpload"
            >
              <el-button :loading="avatarUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.intro" type="textarea" :rows="4" maxlength="5000" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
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
import { onMounted, reactive, ref } from 'vue'
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
  type UploadFile,
} from 'element-plus'

import {
  createSinger,
  deleteSinger,
  getSingerManagePage,
  updateSinger,
} from '@/api/admin'
import { uploadCover } from '@/api/upload'
import CoverImage from '@/components/common/CoverImage.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Singer } from '@/types'

const loading = ref(false)
const singers = ref<Singer[]>([])
const total = ref(0)
const keyword = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await getSingerManagePage({
      pageNum: 1,
      pageSize: 100,
      keyword: keyword.value.trim() || undefined,
    })
    singers.value = result.records
    total.value = result.total
  } catch {
    singers.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

/* ------------------------------ 表单 ------------------------------ */
const dialogVisible = ref(false)
const saving = ref(false)
const avatarUploading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  singerName: '',
  region: '',
  avatarUrl: '',
  intro: '',
  status: 1,
})

const rules: FormRules = {
  singerName: [{ required: true, message: '请输入歌手名', trigger: 'blur' }],
}

function openCreate(): void {
  editingId.value = null
  form.singerName = ''
  form.region = ''
  form.avatarUrl = ''
  form.intro = ''
  form.status = 1
  dialogVisible.value = true
}

function openEdit(singer: Singer): void {
  editingId.value = singer.id
  form.singerName = singer.singerName
  form.region = singer.region ?? ''
  form.avatarUrl = singer.avatarUrl ?? ''
  form.intro = singer.intro ?? ''
  form.status = singer.status ?? 1
  dialogVisible.value = true
}

async function handleSave(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  saving.value = true
  try {
    const payload = {
      singerName: form.singerName.trim(),
      region: form.region.trim() || undefined,
      avatarUrl: form.avatarUrl.trim() || undefined,
      intro: form.intro.trim() || undefined,
      status: form.status,
    }
    if (editingId.value) {
      await updateSinger(editingId.value, payload)
      ElMessage.success('歌手已更新')
    } else {
      await createSinger(payload)
      ElMessage.success('歌手已新增')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(singer: Singer): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除歌手「${singer.singerName}」吗？`, '删除确认', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deleteSinger(singer.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleAvatarUpload(file: UploadFile): Promise<void> {
  if (!file.raw) return
  avatarUploading.value = true
  try {
    form.avatarUrl = (await uploadCover(file.raw)).fileUrl
    ElMessage.success('头像已上传')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    avatarUploading.value = false
  }
}
</script>
