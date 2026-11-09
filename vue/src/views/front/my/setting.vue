<template>
  <div class="space-y-6">
    <PageHeader title="设置" subtitle="播放相关的设置直接读写本地播放器状态，是当前就能用的" />

    <!-- 播放设置 -->
    <section class="card p-6">
      <h2 class="mb-5 text-base font-medium text-gray-900">播放设置</h2>

      <div class="space-y-5">
        <div class="flex flex-wrap items-center gap-4">
          <span class="w-20 shrink-0 text-sm text-gray-500">播放模式</span>
          <el-radio-group :model-value="playerStore.mode" @change="handleModeChange">
            <el-radio v-for="mode in PLAY_MODE_VALUES" :key="mode" :value="mode">
              {{ PLAY_MODE_LABELS[mode] }}
            </el-radio>
          </el-radio-group>
        </div>

        <div class="flex flex-wrap items-center gap-4">
          <span class="w-20 shrink-0 text-sm text-gray-500">默认音量</span>
          <el-slider
            class="max-w-[280px]"
            :model-value="playerStore.volume"
            @update:model-value="handleVolume"
          />
          <span class="text-xs tabular-nums text-gray-400">{{ playerStore.volume }}</span>
        </div>

        <div class="flex flex-wrap items-center gap-4">
          <span class="w-20 shrink-0 text-sm text-gray-500">歌词字号</span>
          <el-slider
            v-model="lyricFontSize"
            class="max-w-[280px]"
            :min="12"
            :max="28"
            @change="handleLyricFontChange"
          />
          <span class="text-xs tabular-nums text-gray-400">{{ lyricFontSize }} px</span>
        </div>
      </div>
    </section>

    <!-- 账号安全 -->
    <section class="card p-6">
      <h2 class="mb-5 text-base font-medium text-gray-900">账号安全</h2>

      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordFormRules"
        label-width="88px"
        class="max-w-[420px]"
        @submit.prevent="handleChangePassword"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入原密码"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="6-32 位"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="再次输入新密码"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="passwordSaving">
            修改密码
          </el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <div class="max-w-[420px] space-y-3">
        <div class="flex items-center justify-between gap-4">
          <span class="text-sm text-gray-500">绑定邮箱</span>
          <div class="flex items-center gap-2">
            <span class="text-sm text-gray-900">{{ userStore.userInfo?.email || '未绑定' }}</span>
            <el-button link size="small" @click="handleBindingNotice">更换</el-button>
          </div>
        </div>

        <div class="flex items-center justify-between gap-4">
          <span class="text-sm text-gray-500">绑定手机号</span>
          <div class="flex items-center gap-2">
            <span class="text-sm text-gray-900">{{ userStore.userInfo?.phone || '未绑定' }}</span>
            <el-button link size="small" @click="handleBindingNotice">更换</el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 通知设置 -->
    <section class="card p-6">
      <h2 class="mb-5 text-base font-medium text-gray-900">通知设置</h2>

      <div class="max-w-[420px] space-y-4">
        <div
          v-for="item in NOTIFY_ITEMS"
          :key="item.key"
          class="flex items-center justify-between gap-4"
        >
          <span class="text-sm text-gray-500">{{ item.label }}</span>
          <el-switch v-model="notify[item.key]" />
        </div>
      </div>
    </section>

    <!-- 关于 -->
    <section class="card p-6">
      <h2 class="mb-5 text-base font-medium text-gray-900">关于</h2>

      <div class="space-y-3 text-sm">
        <div class="flex gap-4">
          <span class="w-20 shrink-0 text-gray-500">应用名称</span>
          <span class="text-gray-900">{{ APP_TITLE }}</span>
        </div>

        <div class="flex gap-4">
          <span class="w-20 shrink-0 text-gray-500">版本</span>
          <span class="text-gray-900">{{ APP_VERSION }}</span>
        </div>

        <div v-if="userStore.isAdmin" class="flex gap-4">
          <span class="w-20 shrink-0 text-gray-500">后台入口</span>
          <router-link to="/admin" class="text-brand hover:underline">进入后台管理</router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { changePassword } from '@/api/auth'
import { getMySetting, saveSetting, type SettingSaveParams } from '@/api/setting'
import PageHeader from '@/components/common/PageHeader.vue'
import {
  PLAY_MODE_LABELS,
  PLAY_MODE_TO_CODE,
  PLAY_MODE_VALUES,
  usePlayerStore,
  type PlayMode,
} from '@/store/modules/player'
import { useUserStore } from '@/store/modules/user'
import { confirmPasswordRules, loginPasswordRules, passwordRules } from '@/utils/validate'

const APP_TITLE = import.meta.env.VITE_APP_TITLE
// 与 package.json 的 version 保持一致
const APP_VERSION = '0.1.0'

const NOTIFY_ITEMS = [
  { key: 'privateMsg', label: '私信通知' },
  { key: 'comment', label: '评论通知' },
  { key: 'notice', label: '系统公告' },
] as const

const router = useRouter()
const playerStore = usePlayerStore()
const userStore = useUserStore()

const lyricFontSize = ref(16)

/* ------------------------------ 播放设置持久化 ------------------------------ */

let saveTimer: ReturnType<typeof setTimeout> | undefined

/** 拖动滑块会高频触发，防抖后再写后端 */
function persistSetting(patch: SettingSaveParams): void {
  if (!userStore.isLogin) {
    return
  }
  clearTimeout(saveTimer)
  saveTimer = setTimeout(() => {
    // 设置保存失败不影响本地操作，错误无需打扰用户
    saveSetting(patch).catch(() => undefined)
  }, 300)
}

onMounted(async () => {
  if (!userStore.isLogin) {
    return
  }
  try {
    // 后端设置优先于本地缓存，保证换设备后体验一致
    const setting = await getMySetting()
    playerStore.setVolume(setting.volume)
    const mode = PLAY_MODE_VALUES[setting.playMode]
    if (mode) {
      playerStore.setMode(mode)
    }
    lyricFontSize.value = setting.lyricFontSize
    playerStore.setLyricFontSize(setting.lyricFontSize)
  } catch {
    // 拉取失败时沿用本地默认值
  }
})

onBeforeUnmount(() => clearTimeout(saveTimer))

/* ------------------------------ 修改密码 ------------------------------ */
const passwordFormRef = ref<FormInstance>()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})
const passwordSaving = ref(false)

const passwordFormRules: FormRules = {
  // 原密码只要求非空：老账号的密码可能不满足当前的 6-32 位规则
  oldPassword: loginPasswordRules,
  newPassword: passwordRules,
  confirmPassword: confirmPasswordRules(() => passwordForm.newPassword),
}

async function handleChangePassword(): Promise<void> {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  passwordSaving.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    ElMessage.success('密码修改成功，请重新登录')
    // 后端已把当前 token 拉黑，本地必须同步清掉，否则下一个请求必然 401
    userStore.resetState()
    await router.replace('/login')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    passwordSaving.value = false
  }
}

const notify = reactive({
  privateMsg: true,
  comment: true,
  notice: true,
})

function handleModeChange(value: string | number | boolean | undefined): void {
  if (typeof value === 'string') {
    const mode = value as PlayMode
    playerStore.setMode(mode)
    persistSetting({ playMode: PLAY_MODE_TO_CODE[mode] })
  }
}

function handleVolume(value: number | number[]): void {
  if (typeof value === 'number') {
    playerStore.setVolume(value)
    persistSetting({ volume: playerStore.volume })
  }
}

function handleLyricFontChange(value: number | number[]): void {
  if (typeof value === 'number') {
    playerStore.setLyricFontSize(value)
    persistSetting({ lyricFontSize: value })
  }
}

function handleBindingNotice(): void {
  // 更换绑定需要短信/邮件验证码，后端暂无对应接口
  ElMessage.info('更换绑定暂未开放，请联系管理员')
}
</script>
