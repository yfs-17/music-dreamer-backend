<template>
  <div class="space-y-8">
    <PageHeader title="我的歌单">
      <template #extra>
        <el-button type="primary" @click="openCreate">
          <el-icon class="mr-1"><Plus /></el-icon>
          新建歌单
        </el-button>
      </template>
    </PageHeader>

    <!-- 我创建的 -->
    <section>
      <SectionHeader title="我创建的" />

      <SkeletonGrid v-if="loading" :count="5" />

      <template v-else>
        <div class="cover-grid">
          <!-- 第一格固定是「新建歌单」占位卡，所以这一块不需要空态 -->
          <button
            type="button"
            class="flex aspect-square w-full flex-col items-center justify-center gap-2 rounded-xl border-2 border-dashed border-gray-300 text-gray-400 transition hover:border-brand hover:text-brand"
            @click="openCreate"
          >
            <el-icon :size="28"><Plus /></el-icon>
            <span class="text-xs">新建歌单</span>
          </button>

          <CoverCard
            v-for="item in createdPlaylists"
            :key="item.id"
            :to="`/playlist/${item.id}`"
            :title="item.title"
            :cover="item.coverUrl"
            :subtitle="`${item.songCount ?? 0} 首`"
            :badge="item.isPublic ? '' : '私密'"
          />
        </div>

        <p v-if="!createdPlaylists.length" class="mt-3 text-center text-xs text-gray-400">
          还没有创建歌单，点击「新建歌单」开始
        </p>
      </template>
    </section>

    <!-- 我收藏的 -->
    <section>
      <SectionHeader title="我收藏的歌单" more-to="/playlist" more-text="去歌单广场" />

      <SkeletonGrid v-if="loading" :count="5" />

      <div v-else-if="collectedPlaylists.length" class="cover-grid">
        <CoverCard
          v-for="item in collectedPlaylists"
          :key="item.id"
          :to="`/playlist/${item.id}`"
          :title="item.title"
          :cover="item.coverUrl"
          :subtitle="item.creatorNickname"
          :badge="formatCount(item.playCount)"
        />
      </div>

      <div v-else class="card">
        <EmptyState description="还没有收藏的歌单" :image-size="80" />
      </div>
    </section>

    <!-- 新建歌单 -->
    <el-dialog v-model="createVisible" title="新建歌单" width="440px">
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-width="72px"
        @submit.prevent="handleCreate"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" maxlength="150" placeholder="给歌单起个名字" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="选填"
          />
        </el-form-item>
        <el-form-item label="封面">
          <div class="flex w-full gap-2">
            <el-input v-model="createForm.coverUrl" maxlength="255" placeholder="图片地址（选填）" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleCoverUpload"
            >
              <el-button :loading="coverUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="公开">
          <el-switch v-model="createForm.isPublic" :active-value="1" :inactive-value="0" />
          <span class="ml-2 text-xs text-gray-400">关闭后仅自己可见</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  ElMessage,
  type FormInstance,
  type FormRules,
  type UploadFile,
} from 'element-plus'

import { getLikes } from '@/api/like'
import { createPlaylist, getMyPlaylists } from '@/api/list'
import { uploadCover } from '@/api/upload'
import CoverCard from '@/components/common/CoverCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import SectionHeader from '@/components/common/SectionHeader.vue'
import SkeletonGrid from '@/components/common/SkeletonGrid.vue'
import { usePageLoading } from '@/composables/usePageLoading'
import { useUserStore } from '@/store/modules/user'
import { LikeTargetTypeEnum, type LikeRecord, type Playlist } from '@/types'
import { formatCount } from '@/utils/format'

const loading = usePageLoading(true)
const userStore = useUserStore()

const createdPlaylists = ref<Playlist[]>([])
const collectedPlaylists = ref<Playlist[]>([])

async function load(): Promise<void> {
  loading.value = true
  // 我创建的 + 我收藏的来自两个服务，互不影响
  const [mine, likes] = await Promise.allSettled([
    getMyPlaylists({ pageNum: 1, pageSize: 100 }),
    getLikes({ pageNum: 1, pageSize: 100, targetType: LikeTargetTypeEnum.PLAYLIST }),
  ])
  createdPlaylists.value = mine.status === 'fulfilled' ? mine.value.records : []
  collectedPlaylists.value =
    likes.status === 'fulfilled' ? likes.value.records.map(toPlaylist) : []
  loading.value = false
}

/** 收藏记录只有冗余的名称/封面，转成列表卡能用的最小 Playlist 结构 */
function toPlaylist(record: LikeRecord): Playlist {
  return {
    id: record.targetId,
    userId: record.userId,
    title: record.targetName ?? '未知歌单',
    coverUrl: record.targetCover,
    songCount: 0,
    playCount: 0,
  }
}

onMounted(load)

/* ------------------------------ 新建歌单 ------------------------------ */
const createVisible = ref(false)
const creating = ref(false)
const coverUploading = ref(false)
const createFormRef = ref<FormInstance>()

const createForm = reactive({
  title: '',
  description: '',
  coverUrl: '',
  isPublic: 1,
})

const createRules: FormRules = {
  title: [
    { required: true, message: '请输入歌单标题', trigger: 'blur' },
    { max: 150, message: '标题最长 150 个字符', trigger: 'blur' },
  ],
}

function openCreate(): void {
  createForm.title = ''
  createForm.description = ''
  createForm.coverUrl = ''
  createForm.isPublic = 1
  createVisible.value = true
}

async function handleCoverUpload(file: UploadFile): Promise<void> {
  if (!file.raw) {
    return
  }
  coverUploading.value = true
  try {
    createForm.coverUrl = (await uploadCover(file.raw)).fileUrl
    ElMessage.success('封面上传成功')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    coverUploading.value = false
  }
}

async function handleCreate(): Promise<void> {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  creating.value = true
  try {
    const created = await createPlaylist({
      title: createForm.title.trim(),
      description: createForm.description.trim() || undefined,
      coverUrl: createForm.coverUrl.trim() || undefined,
      isPublic: createForm.isPublic,
      // 昵称仅用于列表展示；拆库后 list 服务读不到 auth 库
      creatorNickname: userStore.displayName || undefined,
    })
    createdPlaylists.value.unshift(created)
    createVisible.value = false
    ElMessage.success('歌单创建成功')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    creating.value = false
  }
}
</script>
