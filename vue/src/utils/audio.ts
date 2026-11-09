/**
 * 读取音频时长（秒）。
 *
 * 在浏览器里创建一个临时 audio 元素，只加载 metadata，不下载完整音频。
 * 返回四舍五入到秒的整数，读取失败时 reject。
 */
function loadDuration(src: string): Promise<number> {
  return new Promise((resolve, reject) => {
    const audio = document.createElement('audio')
    audio.preload = 'metadata'

    const cleanup = (): void => {
      audio.onloadedmetadata = null
      audio.onerror = null
      audio.removeAttribute('src')
    }

    audio.onloadedmetadata = () => {
      const duration = Number.isFinite(audio.duration) ? Math.round(audio.duration) : 0
      cleanup()
      resolve(duration)
    }
    audio.onerror = () => {
      cleanup()
      reject(new Error('无法读取音频时长'))
    }

    audio.src = src
  })
}

/** 读取本地文件的音频时长，适合上传前调用 */
export function readAudioDuration(file: File): Promise<number> {
  const url = URL.createObjectURL(file)
  return loadDuration(url).finally(() => URL.revokeObjectURL(url))
}

/** 读取远程音频地址的时长，受跨域与资源可访问性限制，失败时由调用方兜底 */
export function probeAudioDuration(url: string): Promise<number> {
  return loadDuration(url)
}
