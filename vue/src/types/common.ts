/**
 * 与后端 com.music.common.core.R 一一对应。
 * 网关鉴权失败时也会返回同样的结构（HTTP 401）。
 */
export interface ApiResult<T = unknown> {
  code: number
  msg: string
  data: T
  timestamp: number
}

/** 后端统一响应码，对应 com.music.common.core.ResultCode */
export const ResultCode = {
  SUCCESS: 200,
  FAIL: 500,
  PARAM_ERROR: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  BIZ_ERROR: 600,
} as const

export type ResultCodeValue = (typeof ResultCode)[keyof typeof ResultCode]

/** 分页查询入参。后端用 MyBatis-Plus，字段名为 pageNum / pageSize */
export interface PageQuery {
  pageNum?: number
  pageSize?: number
  /** 模糊搜索关键字，各业务自行决定匹配哪些列 */
  keyword?: string
  [key: string]: unknown
}

/** MyBatis-Plus IPage 的 JSON 形态，这里只声明前端会用到的字段 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
