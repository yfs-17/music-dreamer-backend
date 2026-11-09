<template>
  <div class="space-y-4">
    <PageHeader title="公告管理" subtitle="发布、编辑与删除站点公告">
      <template #extra>
        <el-button type="primary" @click="openCreate">
          <el-icon class="mr-1"><Plus /></el-icon>
          发布公告
        </el-button>
      </template>
    </PageHeader>

    <div class="card p-2">
      <el-table v-loading="loading" :data="notices" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="adminName" label="发布人" width="130">
          <template #default="{ row }">{{ row.adminName || '—' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="right">
          <template #default="{ row }">
            <el-button link @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '发布公告'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="72px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="150" placeholder="公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            maxlength="10000"
            show-word-limit
            placeholder="公告正文"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">发布</el-radio>
            <el-radio :value="0">草稿</el-radio>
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
} from 'element-plus'

import {
  createNotice,
  deleteNotice,
  getNoticeManagePage,
  updateNotice,
} from '@/api/admin'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Notice } from '@/types'

const loading = ref(false)
const notices = ref<Notice[]>([])

async function load(): Promise<void> {
  loading.value = true
  try {
    // 管理端列表包含草稿，一次取 100 条
    const result = await getNoticeManagePage({ pageNum: 1, pageSize: 100 })
    notices.value = result.records
  } catch {
    notices.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)

/* ------------------------------ 编辑弹窗 ------------------------------ */
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  title: '',
  content: '',
  status: 1,
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
}

function openCreate(): void {
  editingId.value = null
  form.title = ''
  form.content = ''
  form.status = 1
  dialogVisible.value = true
}

function openEdit(notice: Notice): void {
  editingId.value = notice.id
  form.title = notice.title
  form.content = notice.content
  form.status = notice.status ?? 1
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
      title: form.title.trim(),
      content: form.content,
      status: form.status,
    }
    if (editingId.value) {
      await updateNotice(editingId.value, payload)
      ElMessage.success('公告已更新')
    } else {
      await createNotice(payload)
      ElMessage.success('公告已发布')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(notice: Notice): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除公告「${notice.title}」吗？`, '删除确认', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deleteNotice(notice.id)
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
