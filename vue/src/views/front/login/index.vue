<!--
  登录 / 注册页。

  对接后端 /auth/login、/auth/register（见 api/auth.ts、MusicAuthController）。
  登录成功后跳回 redirect 指定的站内地址（由路由守卫写入），否则回首页。

  注意：已登录状态下访问本页会被路由守卫重定向到首页（见 permission.ts），
  开发时要看这一页，需要先清掉 localStorage / sessionStorage 里的 music-dreamer-token。
-->
<template>
  <div
    class="grid min-h-screen place-items-center bg-gradient-to-br from-brand-50 via-white to-gray-50 px-4 py-10"
  >
    <div
      class="grid w-full max-w-[900px] overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm md:grid-cols-2"
    >
      <!-- 左：品牌宣传 -->
      <div
        class="hidden flex-col justify-center gap-4 bg-gradient-to-br from-brand to-brand-400 p-10 text-white md:flex"
      >
        <h1 class="text-3xl font-semibold">音乐纯享</h1>
        <p class="text-sm text-white/80">发现、收藏、分享你喜欢的音乐</p>
        <ul class="mt-4 space-y-2 text-sm text-white/90">
          <li v-for="item in FEATURES" :key="item" class="flex items-center gap-2">
            <el-icon><Select /></el-icon>
            {{ item }}
          </li>
        </ul>
      </div>

      <!-- 右：表单 -->
      <div class="p-8">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="登录" name="login">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              size="large"
              @submit.prevent="handleLogin"
            >
              <el-form-item prop="username">
                <el-input v-model="loginForm.username" placeholder="请输入用户名">
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <div class="mb-4 flex items-center justify-between">
                <el-checkbox v-model="rememberMe">记住我</el-checkbox>
                <el-button link type="primary" @click="handleForgotPassword">忘记密码？</el-button>
              </div>

              <el-button
                type="primary"
                class="w-full"
                native-type="submit"
                :loading="loginLoading"
              >
                登录
              </el-button>

              <p class="mt-4 text-center text-xs text-gray-500">
                还没有账号？
                <el-button link type="primary" @click="activeTab = 'register'">去注册</el-button>
              </p>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              size="large"
              @submit.prevent="handleRegister"
            >
              <el-form-item prop="username">
                <el-input v-model="registerForm.username" placeholder="用户名" />
              </el-form-item>

              <el-form-item prop="nickname">
                <el-input v-model="registerForm.nickname" placeholder="昵称" />
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  show-password
                  placeholder="密码"
                />
              </el-form-item>

              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  show-password
                  placeholder="确认密码"
                />
              </el-form-item>

              <el-form-item prop="email">
                <el-input v-model="registerForm.email" placeholder="邮箱" />
              </el-form-item>

              <el-form-item prop="phone">
                <el-input v-model="registerForm.phone" placeholder="手机号" />
              </el-form-item>

              <el-button
                type="primary"
                class="w-full"
                native-type="submit"
                :loading="registerLoading"
              >
                注册
              </el-button>

              <p class="mt-4 text-center text-xs text-gray-500">
                已有账号？
                <el-button link type="primary" @click="activeTab = 'login'">去登录</el-button>
              </p>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { useUserStore } from '@/store/modules/user'
import {
  confirmPasswordRules,
  emailRules,
  loginPasswordRules,
  loginUsernameRules,
  nicknameRules,
  passwordRules,
  phoneRules,
  usernameRules,
} from '@/utils/validate'

const FEATURES = ['千万曲库', '无损音质', '个性化推荐']

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('login')
const rememberMe = ref(true)

/* ------------------------------ 登录 ------------------------------ */
const loginFormRef = ref<FormInstance>()
const loginForm = reactive({ username: '', password: '' })

// 规则全部复用 utils/validate.ts —— 那里的正则与后端 DTO 上的校验注解逐条对齐
const loginRules: FormRules = {
  username: loginUsernameRules,
  password: loginPasswordRules,
}

const loginLoading = ref(false)

async function handleLogin() {
  if (loginLoading.value) {
    return
  }
  const valid = await loginFormRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  loginLoading.value = true
  try {
    await userStore.login(
      {
        username: loginForm.username.trim(),
        password: loginForm.password,
      },
      rememberMe.value,
    )

    ElMessage.success('登录成功')

    // 只允许站内路径，避免 redirect 被构造成 //evil.com 这类开放重定向；
    // /login 本身没有意义（已登录时守卫会再跳走），按“无 redirect”处理
    const redirect = route.query.redirect
    const redirectTarget =
      typeof redirect === 'string' &&
      redirect.startsWith('/') &&
      !redirect.startsWith('//') &&
      redirect !== '/login'
        ? redirect
        : null

    // 管理员默认进后台；被后台守卫重定向过来的则优先回原目标
    const target = redirectTarget ?? (userStore.isAdmin ? '/admin' : '/')

    // 用 replace：登录页不该留在浏览器历史里，否则登录后按返回又回到登录页
    await router.replace(target)
  } catch {
    // 失败提示由 axios 拦截器统一处理（账号密码错误、网络异常等）
  } finally {
    loginLoading.value = false
  }
}

function handleForgotPassword() {
  ElMessage.info('暂未开放找回密码，请联系管理员')
}

/* ------------------------------ 注册 ------------------------------ */
const registerFormRef = ref<FormInstance>()
const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
})

const registerRules: FormRules = {
  username: usernameRules,
  nickname: nicknameRules,
  password: passwordRules,
  // 确认密码要拿到原始密码才能比对，所以传一个 getter 进去
  confirmPassword: confirmPasswordRules(() => registerForm.password),
  email: emailRules,
  phone: phoneRules,
}

const registerLoading = ref(false)

async function handleRegister() {
  if (registerLoading.value) {
    return
  }
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  registerLoading.value = true
  try {
    // confirmPassword 只在表单层比对，不发给后端。
    // 选填项空串转 undefined：后端对 null 与空串都能处理，但少传字段语义更清晰。
    await userStore.register(
      {
        username: registerForm.username.trim(),
        password: registerForm.password,
        nickname: registerForm.nickname.trim() || undefined,
        email: registerForm.email.trim() || undefined,
        phone: registerForm.phone.trim() || undefined,
      },
      rememberMe.value,
    )

    ElMessage.success('注册成功，已自动登录')
    await router.replace('/')
  } catch {
    // 失败提示由 axios 拦截器统一处理（用户名/邮箱/手机号已占用等）
  } finally {
    registerLoading.value = false
  }
}
</script>
