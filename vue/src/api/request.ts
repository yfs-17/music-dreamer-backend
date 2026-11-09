import axios, {
  type AxiosError,
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
} from 'axios'
import { ElMessage } from 'element-plus'

import router from '@/router'
import { ResultCode, type ApiResult } from '@/types'
import { buildAuthHeader, getToken, removeToken } from '@/utils/auth'

/** 下载 / 流式响应不套 R<T>，直接返回原始响应体 */
const RAW_RESPONSE_TYPES: readonly string[] = ['blob', 'arraybuffer']

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: Number(import.meta.env.VITE_REQUEST_TIMEOUT) || 15000,
  headers: { 'Content-Type': 'application/json;charset=UTF-8' },
})

/* ------------------------------------------------------------------ */
/* 请求拦截：注入 token                                                 */
/* ------------------------------------------------------------------ */

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    // 调用方显式传了 Authorization 就不覆盖，便于个别接口用别的凭证
    if (token && !config.headers.has('Authorization')) {
      config.headers.set('Authorization', buildAuthHeader(token))
    }

    // FormData 的 multipart 边界由浏览器生成。上面默认写了 application/json，
    // 不删掉的话请求会带着错误的 Content-Type 发出去，后端解析不到文件。
    if (config.data instanceof FormData) {
      config.headers.delete('Content-Type')
    }

    return config
  },
  (error: unknown) => Promise.reject(error),
)

/* ------------------------------------------------------------------ */
/* 401 处理                                                            */
/* ------------------------------------------------------------------ */

/** 并发请求可能同时 401，用这个标记保证只提示一次、只跳转一次 */
let unauthorizedNotified = false

function handleUnauthorized(message: string): void {
  if (unauthorizedNotified) {
    return
  }
  unauthorizedNotified = true
  removeToken()
  ElMessage.error(message)

  const current = router.currentRoute.value
  // 已经在登录页说明这次 401 来自登录/注册请求本身（账号或密码错误），
  // 只需提示，不必再 replace 到当前页——否则会清掉用户刚填的 redirect。
  if (current.path === '/login') {
    unauthorizedNotified = false
    return
  }

  // 用 replace 而不是 push，避免用户回退时又撞上失效页面
  const redirect = current.fullPath
  router
    .replace({
      path: '/login',
      query: redirect && redirect !== '/login' ? { redirect } : undefined,
    })
    .catch(() => undefined)
    .finally(() => {
      unauthorizedNotified = false
    })
}

/* ------------------------------------------------------------------ */
/* 响应拦截：业务码判定 + 错误提示                                       */
/* ------------------------------------------------------------------ */

function resolveErrorMessage(error: AxiosError<ApiResult>): string {
  const status = error.response?.status
  const serverMessage = error.response?.data?.msg

  // 后端业务异常的 message 最有信息量，优先用它
  if (serverMessage) {
    return serverMessage
  }
  if (status === ResultCode.FORBIDDEN) return '没有权限访问该资源'
  if (status === ResultCode.NOT_FOUND) return '请求的资源不存在'
  if (status && status >= 500) return '服务器开小差了，请稍后再试'
  if (error.code === 'ECONNABORTED') return '请求超时，请稍后再试'
  return error.message || '网络异常，请检查网络连接'
}

service.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    // 只有 JSON 响应才做业务码判定；下载接口的 data 是 Blob，没有 code 字段
    if (RAW_RESPONSE_TYPES.includes(response.config.responseType ?? '')) {
      return response
    }

    const result = response.data
    // 不是统一响应体（静态资源、第三方接口），原样放行交给调用方
    if (!result || typeof result.code !== 'number') {
      return response
    }

    if (result.code === ResultCode.SUCCESS) {
      return response
    }

    const message = result.msg || `请求失败（code: ${result.code}）`
    if (result.code === ResultCode.UNAUTHORIZED) {
      handleUnauthorized(message)
    } else if (result.code !== ResultCode.PARAM_ERROR) {
      // 参数错误通常由表单校验兜住，弹窗留给调用方决定是否提示，避免重复打扰
      ElMessage.error(message)
    }
    return Promise.reject(new Error(message))
  },

  (error: AxiosError<ApiResult>) => {
    // 主动取消的请求（组件卸载、切换路由）不算错误
    if (axios.isCancel(error)) {
      return Promise.reject(error)
    }

    if (error.response?.status === ResultCode.UNAUTHORIZED) {
      handleUnauthorized(error.response.data?.msg || '登录状态已失效，请重新登录')
      return Promise.reject(error)
    }

    ElMessage.error(resolveErrorMessage(error))
    return Promise.reject(error)
  },
)

/* ------------------------------------------------------------------ */
/* 对外暴露的调用入口                                                    */
/* ------------------------------------------------------------------ */

/** 调用方不该再传 url / method，由下面每个方法固定 */
type RequestConfig = Omit<AxiosRequestConfig, 'url' | 'method'>

async function send<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await service.request<ApiResult<T>>(config)

  if (RAW_RESPONSE_TYPES.includes(config.responseType ?? '')) {
    return response.data as unknown as T
  }

  const result = response.data
  // 未经 R<T> 包装的裸响应
  if (!result || typeof result.code !== 'number') {
    return result as unknown as T
  }
  return result.data
}

export const request = {
  get<T = unknown>(url: string, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'GET' })
  },

  post<T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'POST', data })
  },

  put<T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'PUT', data })
  },

  /** 局部更新，只提交请求体里出现过的字段（后端按 PATCH 语义处理） */
  patch<T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'PATCH', data })
  },

  delete<T = unknown>(url: string, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'DELETE' })
  },

  /** 文件下载：直接拿到 Blob，由调用方决定是保存还是预览 */
  download(url: string, config?: RequestConfig): Promise<Blob> {
    return send<Blob>({ ...config, url, method: 'GET', responseType: 'blob' })
  },

  /** 文件上传：Content-Type 交给浏览器生成，不要手动指定 */
  upload<T = unknown>(url: string, formData: FormData, config?: RequestConfig): Promise<T> {
    return send<T>({ ...config, url, method: 'POST', data: formData })
  },
}

export { service }
export default request
