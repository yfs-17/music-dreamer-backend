<template>
  <div class="space-y-6">
    <PageHeader title="个人资料" subtitle="这是唯一一处直接展示登录用户真实信息的地方" />

    <div class="grid gap-6 lg:grid-cols-[280px_1fr]">
      <!-- 左：资料卡 -->
      <div class="card h-fit p-6 text-center">
        <el-avatar :size="88" :src="userStore.userInfo?.avatarUrl">
          <el-icon :size="40"><UserFilled /></el-icon>
        </el-avatar>

        <p class="mt-3 truncate text-base font-medium text-gray-900">{{ userStore.displayName }}</p>

        <el-tag class="mt-2" round size="small">{{ ROLE_LABELS[userStore.role] }}</el-tag>

        <p class="mt-3 line-clamp-2 text-xs text-gray-500">
          {{ userStore.userInfo?.signature || '这个人很懒，什么都没写' }}
        </p>

        <!-- 选图后立即上传，成功后把 avatarUrl 写回用户资料 -->
        <el-upload
          class="mt-4"
          :auto-upload="false"
          :show-file-list="false"
          accept="image/jpeg,image/png,image/webp"
          :on-change="handleAvatarChange"
        >
          <el-button size="small" :loading="avatarUploading">更换头像</el-button>
        </el-upload>
      </div>

      <!-- 右：资料表单 -->
      <div class="card p-6">
        <el-form ref="formRef" :model="form" :rules="formRules" label-width="88px">
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
            <p class="mt-1 text-xs text-gray-400">用户名不可修改</p>
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱（选填）" clearable />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号（选填）" clearable />
          </el-form-item>

          <el-form-item label="生日">
            <el-date-picker
              v-model="form.birthday"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
            />
          </el-form-item>

          <el-form-item label="性别">
            <el-radio-group v-model="form.gender">
              <!-- 用 value 而不是 label：EP 2.6 起 label 变成显示文本，且 UNKNOWN 是 0 会踩 falsy 陷阱 -->
              <el-radio :value="GenderEnum.UNKNOWN">保密</el-radio>
              <el-radio :value="GenderEnum.MALE">男</el-radio>
              <el-radio :value="GenderEnum.FEMALE">女</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="个性签名">
            <el-input
              v-model="form.signature"
              type="textarea"
              :rows="3"
              maxlength="255"
              show-word-limit
              placeholder="介绍一下自己"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
            <el-button :disabled="saving" @click="fillFromStore">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadFile } from 'element-plus'

import { updateProfile } from '@/api/auth'
import { uploadAvatar } from '@/api/upload'
import PageHeader from '@/components/common/PageHeader.vue'
import { useUserStore } from '@/store/modules/user'
import { GenderEnum, ROLE_LABELS, type GenderValue } from '@/types'
import { emailRules, nicknameRules, phoneRules } from '@/utils/validate'

const userStore = useUserStore()

const formRef = ref<FormInstance>()

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  birthday: '',
  gender: GenderEnum.UNKNOWN as GenderValue,
  signature: '',
})

// 规则直接复用 utils/validate.ts 里与后端 DTO 注解对齐的那几组，不重写正则
const formRules: FormRules = {
  nickname: nicknameRules,
  email: emailRules,
  phone: phoneRules,
}

/**
 * 用登录用户的信息回填表单。
 * 用 watch 而不是 onMounted：守卫拉取 userInfo 是异步的，挂载时可能还是空的。
 */
watch(
  () => userStore.userInfo,
  (info) => {
    if (!info) {
      return
    }
    form.username = info.username
    form.nickname = info.nickname ?? ''
    form.email = info.email ?? ''
    form.phone = info.phone ?? ''
    form.birthday = info.birthday ?? ''
    form.gender = info.gender ?? GenderEnum.UNKNOWN
    form.signature = info.signature ?? ''
  },
  { immediate: true },
)

function fillFromStore() {
  const info = userStore.userInfo
  if (!info) {
    return
  }
  form.nickname = info.nickname ?? ''
  form.email = info.email ?? ''
  form.phone = info.phone ?? ''
  form.birthday = info.birthday ?? ''
  form.gender = info.gender ?? GenderEnum.UNKNOWN
  form.signature = info.signature ?? ''
}

/* ------------------------------ 头像上传 ------------------------------ */
const avatarUploading = ref(false)

async function handleAvatarChange(file: UploadFile): Promise<void> {
  const raw = file.raw
  if (!raw) {
    return
  }
  if (raw.size > 5 * 1024 * 1024) {
    ElMessage.error('头像不能超过 5MB')
    return
  }

  avatarUploading.value = true
  try {
    const record = await uploadAvatar(raw)
    // 上传只得到文件地址，还要把地址写回用户资料
    const info = await updateProfile({ avatarUrl: record.fileUrl })
    userStore.userInfo = info
    ElMessage.success('头像已更新')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    avatarUploading.value = false
  }
}

/* ------------------------------ 资料保存 ------------------------------ */
const saving = ref(false)

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  const nickname = form.nickname.trim()
  if (!nickname) {
    ElMessage.error('昵称不能为空')
    return
  }

  saving.value = true
  try {
    // PATCH 语义：空串表示清空该字段（邮箱、手机号、生日、签名）
    const info = await updateProfile({
      nickname,
      email: form.email.trim(),
      phone: form.phone.trim(),
      birthday: form.birthday,
      gender: form.gender,
      signature: form.signature,
    })
    // 用服务端返回值刷新本地缓存，避免前端状态与库里不一致
    userStore.userInfo = info
    ElMessage.success('保存成功')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}
</script>
