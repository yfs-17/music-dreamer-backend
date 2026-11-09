import { ref } from 'vue'
import { useRoute } from 'vue-router'

/**
 * 页面数据区的加载态。
 *
 * 默认值按数据区的形态给：
 *   - 卡片网格区传 true —— 骨架屏能预告卡片网格的布局节奏，页面一眼看得出结构
 *   - 列表 / 表格区传 false —— 直接进空态，el-table 空态下仍渲染表头，同样有结构
 *
 * 开发环境访问 `?skeleton=1` 可强制进加载态，用来验收骨架屏样式
 * （否则默认值决定的那一半分支永远看不见）。
 *
 * 接口接入后改成由请求驱动，例如：
 *   const loading = usePageLoading()
 *   onMounted(async () => {
 *     loading.value = true
 *     try { list.value = await getSongList() } finally { loading.value = false }
 *   })
 */
export function usePageLoading(initial = false) {
  const route = useRoute()
  const force = import.meta.env.DEV && route.query.skeleton === '1'
  return ref(force || initial)
}
