<template>
  <div class="space-y-6">
    <PageHeader title="消息推送" subtitle="给指定用户或全体用户发送站内消息" />

    <div class="card max-w-[600px] p-6">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="推送范围">
          <el-radio-group v-model="form.broadcast">
            <el-radio :value="false">指定用户</el-radio>
            <el-radio :value="true">全体用户</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="!form.broadcast" label="接收用户" prop="userIds">
          <el-select
            v-model="form.userIds"
            multiple
            filterable
            remote
            reserve-keyword
            clearable
            collapse-tags
            collapse-tags-tooltip
            :max-collapse-tags="3"
            :remote-method="searchUsers"
            :loading="userLoading"
            placeholder="搜索昵称 / 用户名，可多选"
            no-data-text="没有匹配的用户"
            class="!w-full"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="userLabel(user)"
              :value="user.id"
            >
              <div class="flex items-center justify-between gap-3">
                <span class="truncate">{{ user.nickname || user.username }}</span>
                <span class="shrink-0 text-xs text-gray-400">
                  @{{ user.username }} · ID {{ user.id }}
                </span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="消息类型" prop="type">
          <el-select v-model="form.type" class="!w-[180px]">
            <el-option label="系统通知" :value="1" />
            <el-option label="歌曲审核" :value="2" />
            <el-option label="互动消息" :value="3" />
          </el-select>
        </el-form-item>

        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="150" placeholder="消息标题" />
        </el-form-item>

        <el-form-item label="内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            maxlength="5000"
            show-word-limit
            placeholder="消息正文"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
          <span v-if="form.broadcast" class="ml-3 text-xs text-gray-400">
            广播会为每个用户各生成一条消息
          </span>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { getUserPage, pushMessage } from '@/api/admin'
import PageHeader from '@/components/common/PageHeader.vue'
import type { UserItem } from '@/types'

const formRef = ref<FormInstance>()
const sending = ref(false)

const form = reactive({
  broadcast: false,
  userIds: [] as number[],
  type: 1,
  title: '',
  content: '',
})

/* ------------------------------ 用户搜索 ------------------------------ */
const userLoading = ref(false)
const userOptions = ref<UserItem[]>([])
let searchTimer: number | undefined

function userLabel(user: UserItem): string {
  return user.nickname ? `${user.nickname}（${user.username}）` : user.username
}

async function loadUsers(keyword: string): Promise<void> {
  userLoading.value = true
  try {
    const result = await getUserPage({
      pageNum: 1,
      pageSize: 20,
      keyword: keyword.trim() || undefined,
    })
    userOptions.value = result.records
  } catch {
    userOptions.value = []
  } finally {
    userLoading.value = false
  }
}

/** el-select 远程搜索随输入频繁触发，做一次简单防抖 */
function searchUsers(keyword: string): void {
  window.clearTimeout(searchTimer)
  searchTimer = window.setTimeout(() => {
    void loadUsers(keyword)
  }, 250)
}

onMounted(() => {
  void loadUsers('')
})

const rules: FormRules = {
  userIds: [
    {
      validator: (_rule, _value, callback) => {
        // 只有指定用户推送才要求至少选择一人；广播时整个表单项不渲染
        if (!form.broadcast && form.userIds.length === 0) {
          callback(new Error('请选择至少一位接收用户'))
          return
        }
        callback()
      },
      trigger: 'change',
    },
  ],
  title: [{ required: true, message: '请输入消息标题', trigger: 'blur' }],
}

async function handleSend(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  sending.value = true
  try {
    const sent = await pushMessage({
      broadcast: form.broadcast,
      userIds: form.broadcast ? undefined : form.userIds,
      type: form.type,
      title: form.title.trim(),
      content: form.content.trim() || undefined,
    })
    ElMessage.success(
      form.broadcast ? `广播成功，共 ${sent} 位用户` : `已推送给 ${sent} 位用户`,
    )
    form.title = ''
    form.content = ''
    if (!form.broadcast) {
      form.userIds = []
    }
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    sending.value = false
  }
}
</script>
