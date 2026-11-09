<template>
  <div class="space-y-4">
    <PageHeader title="用户管理" subtitle="启用 / 禁用账号，调整用户角色" />

    <div class="toolbar">
      <el-input
        v-model="keyword"
        class="max-w-[300px]"
        placeholder="用户名 / 昵称 / 邮箱 / 手机号"
        clearable
        @keyup.enter="load"
        @clear="load"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <span class="text-sm text-gray-500">共 {{ total }} 位用户</span>
    </div>

    <div class="card p-2">
      <el-table v-loading="loading" :data="users" row-key="id">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180">
          <template #default="{ row }">{{ row.email || '—' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130">
          <template #default="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>

        <el-table-column label="角色" width="140">
          <template #default="{ row }">
            <el-select
              :model-value="row.role"
              size="small"
              @change="(value: number) => handleRoleChange(row, value)"
            >
              <el-option
                v-for="option in ROLE_OPTIONS"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(value: boolean) => handleStatusChange(row, value)"
            />
          </template>
        </el-table-column>

        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getUserPage, updateUserRole, updateUserStatus } from '@/api/admin'
import PageHeader from '@/components/common/PageHeader.vue'
import { RoleEnum, type RoleValue, type UserItem } from '@/types'

const ROLE_OPTIONS: { label: string; value: RoleValue }[] = [
  { label: '普通用户', value: RoleEnum.USER },
  { label: '歌手', value: RoleEnum.SINGER },
  { label: '管理员', value: RoleEnum.ADMIN },
]

const loading = ref(false)
const users = ref<UserItem[]>([])
const total = ref(0)
const keyword = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    // 暂未做分页器，一次取 100 条
    const result = await getUserPage({
      pageNum: 1,
      pageSize: 100,
      keyword: keyword.value.trim() || undefined,
    })
    users.value = result.records
    total.value = result.total
  } catch {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(load)

/** 失败时不改本地状态，开关会回到原位 */
async function handleStatusChange(row: UserItem, enabled: boolean): Promise<void> {
  const status = enabled ? 1 : 0
  try {
    await updateUserStatus(row.id, status)
    row.status = status
    ElMessage.success(enabled ? '已启用' : '已禁用')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleRoleChange(row: UserItem, role: number): Promise<void> {
  try {
    await updateUserRole(row.id, role)
    row.role = role as RoleValue
    ElMessage.success('角色已更新')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

/** LocalDateTime 形如 2026-10-22T11:30:00，页面只显示到分钟 */
function formatTime(value?: string): string {
  return value ? value.replace('T', ' ').slice(0, 16) : '—'
}
</script>
