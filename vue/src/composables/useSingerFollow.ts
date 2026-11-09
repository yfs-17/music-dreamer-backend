import { ElMessage } from 'element-plus'

import { getLikeStatusBatch, toggleLike } from '@/api/like'
import { useUserStore } from '@/store/modules/user'
import { LikeTargetTypeEnum, type SingerItem } from '@/types'

/**
 * 歌手关注。关注关系复用 t_like（targetType=3），不额外建表。
 */
export function useSingerFollow() {
  const userStore = useUserStore()

  async function loadFollowedStates(singers: SingerItem[]): Promise<void> {
    if (!userStore.isLogin || !singers.length) {
      return
    }
    try {
      const map = await getLikeStatusBatch(
        singers.map((singer) => singer.id),
        LikeTargetTypeEnum.SINGER,
      )
      singers.forEach((singer) => {
        singer.followed = map[String(singer.id)] === true
      })
    } catch {
      // 关注状态加载失败不影响列表展示
    }
  }

  async function toggleFollow(singer: SingerItem): Promise<void> {
    if (!userStore.isLogin) {
      ElMessage.warning('请先登录')
      return
    }
    try {
      const result = await toggleLike({
        targetId: singer.id,
        targetType: LikeTargetTypeEnum.SINGER,
        targetName: singer.singerName,
        targetCover: singer.avatarUrl,
      })
      singer.followed = result.liked
      ElMessage.success(result.liked ? '已关注' : '已取消关注')
    } catch {
      // 错误提示由 axios 拦截器统一处理
    }
  }

  return { loadFollowedStates, toggleFollow }
}
