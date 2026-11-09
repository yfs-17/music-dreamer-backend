type DateInput = string | number | Date | null | undefined

function toDate(value: DateInput): Date | null {
  if (value === null || value === undefined || value === '') {
    return null
  }
  const date = value instanceof Date ? value : new Date(value)
  return Number.isNaN(date.getTime()) ? null : date
}

function pad(num: number): string {
  return num < 10 ? `0${num}` : String(num)
}

/**
 * 秒数格式化为播放时长。一小时以内为 mm:ss，超过则 h:mm:ss
 * 例：185 → "03:05"，3725 → "1:02:05"
 */
export function formatDuration(seconds: number | null | undefined): string {
  if (!seconds || seconds < 0 || !Number.isFinite(seconds)) {
    return '00:00'
  }
  const total = Math.floor(seconds)
  const h = Math.floor(total / 3600)
  const m = Math.floor((total % 3600) / 60)
  const s = total % 60
  return h > 0 ? `${h}:${pad(m)}:${pad(s)}` : `${pad(m)}:${pad(s)}`
}

/**
 * 按 pattern 格式化时间，支持 YYYY MM DD HH mm ss
 * 例：formatDateTime('2024-01-01T10:20:30') → "2024-01-01 10:20:30"
 */
export function formatDateTime(value: DateInput, pattern = 'YYYY-MM-DD HH:mm:ss'): string {
  const date = toDate(value)
  if (!date) {
    return ''
  }
  const map: Record<string, string> = {
    YYYY: String(date.getFullYear()),
    MM: pad(date.getMonth() + 1),
    DD: pad(date.getDate()),
    HH: pad(date.getHours()),
    mm: pad(date.getMinutes()),
    ss: pad(date.getSeconds()),
  }
  return pattern.replace(/YYYY|MM|DD|HH|mm|ss/g, (key) => map[key] ?? key)
}

export function formatDate(value: DateInput): string {
  return formatDateTime(value, 'YYYY-MM-DD')
}

/**
 * 相对时间，用于消息列表、播放历史
 * 例：刚刚 / 12分钟前 / 3小时前 / 昨天 / 2024-01-01
 */
export function formatRelativeTime(value: DateInput): string {
  const date = toDate(value)
  if (!date) {
    return ''
  }
  const diff = Date.now() - date.getTime()
  if (diff < 0) {
    return formatDateTime(date, 'YYYY-MM-DD HH:mm')
  }
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) return '刚刚'
  if (diff < hour) return `${Math.floor(diff / minute)}分钟前`
  if (diff < day) return `${Math.floor(diff / hour)}小时前`
  if (diff < 2 * day) return '昨天'
  if (diff < 30 * day) return `${Math.floor(diff / day)}天前`
  return formatDate(date)
}

/**
 * 播放量/收藏量的中文缩写
 * 例：9999 → "9999"，12345 → "1.2万"，123456789 → "1.2亿"
 */
export function formatCount(count: number | null | undefined): string {
  const num = Number(count ?? 0)
  if (!Number.isFinite(num) || num < 0) {
    return '0'
  }
  if (num < 10000) {
    return String(num)
  }
  if (num < 100000000) {
    return `${(num / 10000).toFixed(1).replace(/\.0$/, '')}万`
  }
  return `${(num / 100000000).toFixed(1).replace(/\.0$/, '')}亿`
}

/** 字节数格式化：1024 → "1 KB" */
export function formatFileSize(bytes: number | null | undefined): string {
  const size = Number(bytes ?? 0)
  if (!Number.isFinite(size) || size <= 0) {
    return '0 B'
  }
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const index = Math.min(Math.floor(Math.log(size) / Math.log(1024)), units.length - 1)
  const value = size / 1024 ** index
  return `${index === 0 ? value : Number(value.toFixed(2))} ${units[index]}`
}

export interface LyricLine {
  /** 该行歌词的起始时间（秒） */
  time: number
  text: string
}

/**
 * 解析 LRC 歌词。一行可能带多个时间标签（如 `[00:01.00][00:30.00]歌词`），会展开成多行，
 * 最后按时间升序排列，方便播放器用二分查找定位当前行。
 */
export function parseLyric(lyric: string | null | undefined): LyricLine[] {
  if (!lyric) {
    return []
  }
  const timeTag = /\[(\d{1,2}):(\d{1,2})(?:[.:](\d{1,3}))?\]/g
  const lines: LyricLine[] = []

  for (const raw of lyric.split(/\r?\n/)) {
    const tags = [...raw.matchAll(timeTag)]
    if (tags.length === 0) {
      continue
    }
    const text = raw.replace(timeTag, '').trim()
    for (const tag of tags) {
      const minute = Number(tag[1])
      const second = Number(tag[2])
      // 毫秒部分按位数补零，两位是厘秒、三位是毫秒
      const fraction = tag[3] ? Number(`0.${tag[3]}`) : 0
      lines.push({ time: minute * 60 + second + fraction, text })
    }
  }

  return lines.sort((a, b) => a.time - b.time)
}
