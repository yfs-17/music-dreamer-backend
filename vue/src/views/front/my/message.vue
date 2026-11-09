<template>
  <div class="space-y-4">
    <PageHeader title="消息通知">
      <template #extra>
        <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99">
          <el-button :disabled="!unreadCount" @click="handleMarkAll">全部标记已读</el-button>
        </el-badge>
      </template>
    </PageHeader>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="消息" name="message">
        <div class="toolbar mb-3">
          <el-radio-group v-model="typeFilter">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button
              v-for="option in MESSAGE_TYPE_OPTIONS"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="card space-y-4 p-4">
          <div v-for="i in 4" :key="i" class="space-y-2">
            <el-skeleton-item variant="text" class="!w-1/4" />
            <el-skeleton-item variant="text" class="!w-3/4" />
          </div>
        </div>

        <!--
          消息用普通列表而不是 el-table：正文是长文本，
          在表格的列宽约束下很难看，这里也不需要排序和多选。
        -->
        <div v-else-if="filteredMessages.length" class="card divide-y divide-gray-100">
          <div
            v-for="item in filteredMessages"
            :key="item.id"
            class="group flex items-start gap-3 p-4 transition hover:bg-gray-50"
          >
            <span
              class="mt-1.5 h-2 w-2 shrink-0 rounded-full"
              :class="item.isRead === 0 ? 'bg-brand' : 'bg-gray-200'"
            />

            <div class="min-w-0 flex-1">
              <div class="flex items-center gap-2">
                <el-tag size="small" :type="tagType(item.type)">
                  {{ MESSAGE_TYPE_LABELS[item.type] }}
                </el-tag>
                <span class="truncate text-sm font-medium text-gray-900">{{ item.title }}</span>
                <span class="ml-auto shrink-0 text-xs text-gray-400">
                  {{ formatRelativeTime(item.createTime) }}
                </span>
              </div>
              <p v-if="item.content" class="mt-1 line-clamp-2 text-xs text-gray-500">
                {{ item.content }}
              </p>
            </div>

            <div class="shrink-0 opacity-0 transition group-hover:opacity-100">
              <el-button
                v-if="item.isRead === 0"
                link
                size="small"
                @click="handleMarkRead(item)"
              >
                标记已读
              </el-button>
              <el-button link size="small" type="danger" @click="handleDelete(item)">删除</el-button>
            </div>
          </div>
        </div>

        <div v-else class="card">
          <EmptyState description="暂无消息" :image-size="80" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="公告" name="notice">
        <div v-if="notices.length" class="space-y-3">
          <div
            v-for="item in notices"
            :key="item.id"
            class="card cursor-pointer p-4 transition hover:bg-gray-50"
            @click="openNotice(item)"
          >
            <div class="flex items-center justify-between gap-3">
              <span class="truncate text-sm font-medium text-gray-900">{{ item.title }}</span>
              <span class="shrink-0 text-xs text-gray-400">{{ formatDate(item.createTime) }}</span>
            </div>
            <p class="mt-2 line-clamp-3 text-xs leading-relaxed text-gray-500">{{ item.content }}</p>
            <p class="mt-2 text-xs text-gray-400">发布人：{{ item.adminName || '管理员' }}</p>
          </div>
        </div>

        <div v-else class="card">
          <EmptyState description="暂无公告" :image-size="80" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="noticeVisible"
      :title="selectedNotice?.title"
      width="560px"
      align-center
    >
      <div v-if="selectedNotice" class="space-y-3">
        <p class="text-xs text-gray-400">
          {{ selectedNotice.adminName || '管理员' }} ·
          {{ formatDate(selectedNotice.createTime) }}
        </p>
        <p class="whitespace-pre-wrap text-sm leading-relaxed text-gray-700">
          {{ selectedNotice.content }}
        </p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import {
  deleteMessage,
  getMessagePage,
  getNoticePage,
  getUnreadCount,
  markAllMessagesRead,
  markMessageRead,
} from '@/api/msg'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import {
  MESSAGE_TYPE_LABELS,
  MessageTypeEnum,
  type Message,
  type MessageTypeValue,
  type Notice,
} from '@/types'
import { formatDate, formatRelativeTime } from '@/utils/format'

type TagType = 'primary' | 'success' | 'info' | 'warning' | 'danger'

const TAG_TYPE: Record<MessageTypeValue, TagType> = {
  [MessageTypeEnum.SYSTEM]: 'info',
  [MessageTypeEnum.SONG_AUDIT]: 'warning',
  [MessageTypeEnum.INTERACTION]: 'success',
}

/** el-radio-button 的 value 需要一个数组，从 label 映射表反推出来 */
const MESSAGE_TYPE_OPTIONS = Object.entries(MESSAGE_TYPE_LABELS).map(([value, label]) => ({
  value: Number(value) as MessageTypeValue,
  label,
}))

const loading = usePageLoading(true)
const activeTab = ref('message')
const typeFilter = ref<number | 'all'>('all')

const messages = ref<Message[]>([])
const notices = ref<Notice[]>([])
const unreadCount = ref(0)

const noticeVisible = ref(false)
const selectedNotice = ref<Notice | null>(null)

function openNotice(notice: Notice): void {
  selectedNotice.value = notice
  noticeVisible.value = true
}

onMounted(async () => {
  // 消息、公告、未读数三个请求互不依赖
  const [messageResult, noticeResult, unreadResult] = await Promise.allSettled([
    // 暂未做分页器，一次取最近 100 条
    getMessagePage({ pageNum: 1, pageSize: 100 }),
    getNoticePage({ pageNum: 1, pageSize: 20 }),
    getUnreadCount(),
  ])
  messages.value = messageResult.status === 'fulfilled' ? messageResult.value.records : []
  notices.value = noticeResult.status === 'fulfilled' ? noticeResult.value.records : []
  // 未读数以后端为准：列表只加载了最近 100 条，前端 count 可能偏小
  unreadCount.value = unreadResult.status === 'fulfilled' ? unreadResult.value : 0
  loading.value = false
})

const filteredMessages = computed(() =>
  typeFilter.value === 'all'
    ? messages.value
    : messages.value.filter((item) => item.type === typeFilter.value),
)

function tagType(type: MessageTypeValue): TagType {
  return TAG_TYPE[type] ?? 'info'
}

async function handleMarkRead(item: Message): Promise<void> {
  if (item.isRead === 1) {
    return
  }
  try {
    await markMessageRead(item.id)
    item.isRead = 1
    unreadCount.value = Math.max(unreadCount.value - 1, 0)
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleMarkAll(): Promise<void> {
  try {
    await markAllMessagesRead()
    messages.value.forEach((item) => {
      item.isRead = 1
    })
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}

async function handleDelete(item: Message): Promise<void> {
  try {
    await deleteMessage(item.id)
    messages.value = messages.value.filter((message) => message.id !== item.id)
    if (item.isRead === 0) {
      unreadCount.value = Math.max(unreadCount.value - 1, 0)
    }
    ElMessage.success('已删除')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  }
}
</script>
