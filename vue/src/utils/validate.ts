import type { FormItemRule } from 'element-plus'

/**
 * 这里的正则与后端 DTO 上的校验注解保持一致
 * （见 com.music.auth.dto.RegisterDTO），前端只做即时反馈，
 * 真正的兜底以服务端为准。
 */

const PHONE_RE = /^1[3-9]\d{9}$/
const EMAIL_RE = /^[\w.-]+@[\w-]+(\.[\w-]+)+$/
const USERNAME_RE = /^[a-zA-Z0-9_]{4,20}$/

export function isPhone(value: string): boolean {
  return PHONE_RE.test(value)
}

export function isEmail(value: string): boolean {
  return EMAIL_RE.test(value)
}

export function isUsername(value: string): boolean {
  return USERNAME_RE.test(value)
}

/** 用户名：4-20 位字母、数字或下划线 */
export const usernameRules: FormItemRule[] = [
  { required: true, message: '请输入用户名', trigger: 'blur' },
  {
    pattern: USERNAME_RE,
    message: '用户名为 4-20 位字母、数字或下划线',
    trigger: 'blur',
  },
]

/** 密码：6-32 位 */
export const passwordRules: FormItemRule[] = [
  { required: true, message: '请输入密码', trigger: 'blur' },
  { min: 6, max: 32, message: '密码长度为 6-32 位', trigger: 'blur' },
]

/** 登录密码。登录时不校验长度，避免老账号被前端规则挡住 */
export const loginPasswordRules: FormItemRule[] = [
  { required: true, message: '请输入密码', trigger: 'blur' },
]

/** 登录用户名：只校验非空，不在登录时卡 4-20 位的格式，避免老账号被前端挡住 */
export const loginUsernameRules: FormItemRule[] = [
  { required: true, message: '请输入用户名', trigger: 'blur' },
]

/** 昵称：最长 50 位 */
export const nicknameRules: FormItemRule[] = [
  { max: 50, message: '昵称最长 50 个字符', trigger: 'blur' },
]

/** 邮箱：选填，最长 100 位 */
export const emailRules: FormItemRule[] = [
  { type: 'email', message: '邮箱格式不正确', trigger: 'blur' },
  { max: 100, message: '邮箱最长 100 个字符', trigger: 'blur' },
]

/** 手机号：选填，为空时放行 —— 与后端 `^$|^1[3-9]\d{9}$` 的行为一致 */
export const phoneRules: FormItemRule[] = [
  {
    validator: (_rule, value: string, callback) => {
      if (!value || isPhone(value)) {
        callback()
        return
      }
      callback(new Error('手机号格式不正确'))
    },
    trigger: 'blur',
  },
]

/** 确认密码，需要传入取原密码的 getter，因为校验时机不受控 */
export function confirmPasswordRules(getPassword: () => string): FormItemRule[] {
  return [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value: string, callback) => {
        if (value !== getPassword()) {
          callback(new Error('两次输入的密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ]
}
