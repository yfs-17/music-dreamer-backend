import request from './request'
import type { PageQuery, PageResult, Singer } from '@/types'

/**
 * 歌手服务，网关路由前缀 /api/singer/**（StripPrefix=1 后到服务端是 /singer/**）。
 *
 * 都是公开只读接口，未登录也能访问。
 *
 * 关注 / 取消关注属于用户关系数据，归 music-like 的 t_like 表（targetType=3），
 * 不在本文件实现；歌手作品通过 /music/song/list?singerId=xxx 查询。
 */

/** 分页查询歌手，keyword 匹配歌手名 / 地区 */
export function getSingerPage(params: PageQuery) {
  return request.get<PageResult<Singer>>('/singer/list', { params })
}

/** 热门歌手，按关注数倒序 */
export function getHotSingers(limit = 10) {
  return request.get<Singer[]>('/singer/hot', { params: { limit } })
}

/** 歌手详情 */
export function getSingerDetail(id: number) {
  return request.get<Singer>(`/singer/${id}`)
}

/** 健康检查，用于排查网关路由是否打通 */
export function pingSinger() {
  return request.get<string>('/singer/ping')
}
