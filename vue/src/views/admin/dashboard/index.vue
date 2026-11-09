<template>
  <div class="space-y-6">
    <PageHeader title="数据统计" subtitle="实时聚合自用户、歌曲、歌单等业务数据库">
      <template #extra>
        <el-radio-group v-model="range" size="small">
          <el-radio-button :value="7">近 7 天</el-radio-button>
          <el-radio-button :value="30">近 30 天</el-radio-button>
        </el-radio-group>
        <span v-if="updatedAt" class="text-xs text-gray-400">更新于 {{ updatedAt }}</span>
        <el-button :loading="loading" @click="load">
          <el-icon class="mr-1"><Refresh /></el-icon>
          刷新
        </el-button>
      </template>
    </PageHeader>

    <!-- 核心指标 -->
    <div v-loading="loading" class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <div v-for="card in metricCards" :key="card.label" class="card p-5">
        <div class="flex items-start justify-between gap-3">
          <div class="min-w-0">
            <p class="text-sm text-gray-500">{{ card.label }}</p>
            <p class="mt-2 text-3xl font-semibold tabular-nums text-gray-900">
              {{ formatCount(card.value) }}
            </p>
            <p class="mt-1 truncate text-xs text-gray-400">{{ card.hint }}</p>
          </div>
          <div
            class="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl"
            :class="card.bgClass"
          >
            <el-icon :size="22" :class="card.iconClass">
              <component :is="card.icon" />
            </el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 趋势 -->
    <div class="grid gap-4 xl:grid-cols-2">
      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">用户注册趋势</h2>
          <p class="mt-1 text-xs text-gray-500">
            近 {{ range }} 天新增
            <span class="font-medium text-gray-700">{{ sumCount(visibleTrend(overview?.userTrend)) }}</span>
            人 · 来源 t_user
          </p>
        </div>
        <EChart v-if="overview" :option="userTrendOption" height="280px" />
      </section>

      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">播放趋势</h2>
          <p class="mt-1 text-xs text-gray-500">
            近 {{ range }} 天播放
            <span class="font-medium text-gray-700">{{ sumCount(visibleTrend(overview?.playTrend)) }}</span>
            次 · 来源 t_history 真实播放记录
          </p>
        </div>
        <EChart v-if="overview" :option="playTrendOption" height="280px" />
      </section>
    </div>

    <!-- 排行 -->
    <div class="grid gap-4 xl:grid-cols-2">
      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">热门歌曲 Top 10</h2>
          <p class="mt-1 text-xs text-gray-500">按累计播放量排序 · 来源 t_song</p>
        </div>
        <EChart
          v-if="(overview?.topSongs.length ?? 0) > 0"
          :option="topSongsOption"
          height="340px"
        />
        <el-empty v-else description="暂无歌曲数据" :image-size="76" />
      </section>

      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">歌手作品排行</h2>
          <p class="mt-1 text-xs text-gray-500">按作品数排序，悬停可查看总播放量</p>
        </div>
        <EChart
          v-if="(overview?.topSingers.length ?? 0) > 0"
          :option="topSingersOption"
          height="340px"
        />
        <el-empty v-else description="暂无歌手数据" :image-size="76" />
      </section>
    </div>

    <!-- 歌单 / 内容分布 / 最近用户 -->
    <div class="grid gap-4 xl:grid-cols-3">
      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">热门歌单</h2>
          <p class="mt-1 text-xs text-gray-500">
            共 {{ overview?.totalPlaylistCount ?? 0 }} 个，公开
            {{ overview?.publicPlaylistCount ?? 0 }} 个
          </p>
        </div>
        <ul v-if="(overview?.topPlaylists.length ?? 0) > 0" class="space-y-3">
          <li
            v-for="(item, index) in overview?.topPlaylists"
            :key="item.id"
            class="flex items-center gap-3"
          >
            <span
              class="flex h-6 w-6 shrink-0 items-center justify-center rounded-md text-xs font-semibold"
              :class="
                index < 3 ? 'bg-brand-50 text-brand-600' : 'bg-gray-100 text-gray-500'
              "
            >
              {{ index + 1 }}
            </span>
            <img
              v-if="item.coverUrl"
              :src="item.coverUrl"
              alt=""
              class="h-9 w-9 shrink-0 rounded-lg object-cover"
            />
            <div class="min-w-0 flex-1">
              <p class="truncate text-sm font-medium text-gray-900">{{ item.title }}</p>
              <p class="truncate text-xs text-gray-400">
                {{ item.creatorNickname || '未知创建者' }} · {{ item.songCount }} 首
              </p>
            </div>
            <span class="shrink-0 text-sm tabular-nums text-gray-600">
              {{ formatCount(item.playCount) }}
            </span>
          </li>
        </ul>
        <el-empty v-else description="暂无歌单数据" :image-size="72" />
      </section>

      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">内容概况</h2>
          <p class="mt-1 text-xs text-gray-500">上架率与公开率均为实时占比</p>
        </div>
        <div class="space-y-5">
          <div v-for="item in contentOverview" :key="item.label">
            <div class="mb-1.5 flex items-center justify-between text-sm">
              <span class="text-gray-600">{{ item.label }}</span>
              <span class="tabular-nums text-gray-900">
                {{ percent(item.value, item.total) }}%
                <span class="ml-1 text-xs text-gray-400">{{ item.value }} / {{ item.total }}</span>
              </span>
            </div>
            <el-progress
              :percentage="percent(item.value, item.total)"
              :stroke-width="8"
              :show-text="false"
              :color="item.color"
            />
          </div>
        </div>

        <dl class="mt-6 grid grid-cols-2 gap-4 border-t border-gray-100 pt-4 text-sm">
          <div>
            <dt class="text-gray-400">歌曲</dt>
            <dd class="mt-0.5 font-medium text-gray-900">
              {{ overview?.totalSongCount ?? 0 }} 首
              <span class="ml-1 text-xs text-gray-400">下架 {{ overview?.disabledSongCount ?? 0 }}</span>
            </dd>
          </div>
          <div>
            <dt class="text-gray-400">专辑</dt>
            <dd class="mt-0.5 font-medium text-gray-900">{{ overview?.albumCount ?? 0 }} 张</dd>
          </div>
          <div>
            <dt class="text-gray-400">站内消息</dt>
            <dd class="mt-0.5 font-medium text-gray-900">{{ overview?.messageCount ?? 0 }} 条</dd>
          </div>
          <div>
            <dt class="text-gray-400">公告</dt>
            <dd class="mt-0.5 font-medium text-gray-900">{{ overview?.noticeCount ?? 0 }} 条</dd>
          </div>
        </dl>
      </section>

      <section class="card p-5">
        <div class="mb-4">
          <h2 class="text-base font-semibold text-gray-900">最近注册用户</h2>
          <p class="mt-1 text-xs text-gray-500">最近 8 位注册用户</p>
        </div>
        <ul v-if="(overview?.recentUsers.length ?? 0) > 0" class="space-y-3">
          <li
            v-for="user in overview?.recentUsers"
            :key="user.id"
            class="flex items-center gap-3"
          >
            <div
              class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-brand-50 text-sm font-semibold text-brand-600"
            >
              {{ (user.nickname || user.username || '?').slice(0, 1).toUpperCase() }}
            </div>
            <div class="min-w-0 flex-1">
              <p class="truncate text-sm font-medium text-gray-900">
                {{ user.nickname || user.username }}
              </p>
              <p class="truncate text-xs text-gray-400">@{{ user.username }}</p>
            </div>
            <span class="shrink-0 text-xs text-gray-400">
              {{ formatDateTime(user.createTime, 'MM-DD HH:mm') }}
            </span>
          </li>
        </ul>
        <el-empty v-else description="暂无用户数据" :image-size="72" />
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  Bell,
  Collection,
  Files,
  Headset,
  Microphone,
  Refresh,
  Star,
  User,
  VideoPlay,
} from '@element-plus/icons-vue'
import type { EChartsCoreOption } from 'echarts/core'
import { computed, markRaw, onMounted, ref } from 'vue'

import {
  getDashboardOverview,
  type DashboardOverview,
  type TrendPoint,
} from '@/api/admin'
import EChart from '@/components/common/EChart.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { formatCount, formatDateTime } from '@/utils/format'

const loading = ref(false)
const overview = ref<DashboardOverview | null>(null)
const range = ref<number>(30)
const updatedAt = ref('')

async function load(): Promise<void> {
  loading.value = true
  try {
    // 一次取满 30 天，切换 7 天时直接切片，避免重复请求
    overview.value = await getDashboardOverview(30)
    updatedAt.value = formatDateTime(new Date(), 'HH:mm:ss')
  } catch {
    // 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(load)

/* ------------------------------ 指标卡 ------------------------------ */

const icons = {
  user: markRaw(User),
  song: markRaw(Headset),
  singer: markRaw(Microphone),
  playlist: markRaw(Collection),
  play: markRaw(VideoPlay),
  like: markRaw(Star),
  album: markRaw(Files),
  notice: markRaw(Bell),
}

const metricCards = computed(() => {
  const data = overview.value
  return [
    {
      label: '用户总数',
      value: data?.userCount ?? 0,
      hint: `禁用 ${data?.disabledUserCount ?? 0} · 管理员 ${data?.adminCount ?? 0}`,
      icon: icons.user,
      iconClass: 'text-blue-600',
      bgClass: 'bg-blue-50',
    },
    {
      label: '上架歌曲',
      value: data?.songCount ?? 0,
      hint: `共 ${data?.totalSongCount ?? 0} 首 · 下架 ${data?.disabledSongCount ?? 0}`,
      icon: icons.song,
      iconClass: 'text-brand-600',
      bgClass: 'bg-brand-50',
    },
    {
      label: '累计播放量',
      value: data?.playCount ?? 0,
      hint: '来自歌曲累计播放字段',
      icon: icons.play,
      iconClass: 'text-orange-500',
      bgClass: 'bg-orange-50',
    },
    {
      label: '收藏记录',
      value: data?.likeCount ?? 0,
      hint: '来自 t_like 真实收藏',
      icon: icons.like,
      iconClass: 'text-amber-500',
      bgClass: 'bg-amber-50',
    },
    {
      label: '上架歌手',
      value: data?.singerCount ?? 0,
      hint: '来自歌手服务',
      icon: icons.singer,
      iconClass: 'text-violet-600',
      bgClass: 'bg-violet-50',
    },
    {
      label: '公开歌单',
      value: data?.playlistCount ?? 0,
      hint: `共 ${data?.totalPlaylistCount ?? 0} 个 · 私密 ${data?.privatePlaylistCount ?? 0}`,
      icon: icons.playlist,
      iconClass: 'text-cyan-600',
      bgClass: 'bg-cyan-50',
    },
    {
      label: '专辑数',
      value: data?.albumCount ?? 0,
      hint: '来自歌曲服务',
      icon: icons.album,
      iconClass: 'text-emerald-600',
      bgClass: 'bg-emerald-50',
    },
    {
      label: '公告数',
      value: data?.noticeCount ?? 0,
      hint: `站内消息 ${data?.messageCount ?? 0} 条`,
      icon: icons.notice,
      iconClass: 'text-rose-600',
      bgClass: 'bg-rose-50',
    },
  ]
})

/* ------------------------------ 趋势 ------------------------------ */

function visibleTrend(trend: TrendPoint[] | undefined): TrendPoint[] {
  const list = trend ?? []
  return range.value === 7 ? list.slice(-7) : list
}

function sumCount(points: TrendPoint[]): number {
  return points.reduce((total, point) => total + point.count, 0)
}

const userTrendOption = computed<EChartsCoreOption>(() => {
  const points = visibleTrend(overview.value?.userTrend)
  return {
    grid: { left: 8, right: 16, top: 20, bottom: 8, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category',
      data: points.map((point) => point.date.slice(5)),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    series: [
      {
        name: '新增用户',
        type: 'bar',
        data: points.map((point) => point.count),
        barMaxWidth: 18,
        itemStyle: { color: '#ec4141', borderRadius: [4, 4, 0, 0] },
      },
    ],
  }
})

const playTrendOption = computed<EChartsCoreOption>(() => {
  const points = visibleTrend(overview.value?.playTrend)
  return {
    grid: { left: 8, right: 16, top: 20, bottom: 8, containLabel: true },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: points.map((point) => point.date.slice(5)),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    series: [
      {
        name: '播放次数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        data: points.map((point) => point.count),
        lineStyle: { color: '#ec4141', width: 2 },
        itemStyle: { color: '#ec4141' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(236, 65, 65, 0.22)' },
              { offset: 1, color: 'rgba(236, 65, 65, 0.02)' },
            ],
          },
        },
      },
    ],
  }
})

/* ------------------------------ 排行 ------------------------------ */

const topSongsOption = computed<EChartsCoreOption>(() => {
  const songs = overview.value?.topSongs ?? []
  return {
    grid: { left: 8, right: 52, top: 8, bottom: 8, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: songs.map((song) => song.songName),
      axisTick: { show: false },
      axisLine: { show: false },
      axisLabel: { color: '#4b5563', fontSize: 12, width: 96, overflow: 'truncate' },
    },
    series: [
      {
        name: '播放量',
        type: 'bar',
        data: songs.map((song) => song.playCount),
        barMaxWidth: 14,
        itemStyle: { color: '#ec4141', borderRadius: [0, 4, 4, 0] },
        label: {
          show: true,
          position: 'right',
          color: '#9ca3af',
          fontSize: 11,
          formatter: '{c}',
        },
      },
    ],
  }
})

const topSingersOption = computed<EChartsCoreOption>(() => {
  const singers = overview.value?.topSingers ?? []
  return {
    grid: { left: 8, right: 52, top: 8, bottom: 8, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: singers.map((singer) => singer.singerName || `歌手 ${singer.singerId}`),
      axisTick: { show: false },
      axisLine: { show: false },
      axisLabel: { color: '#4b5563', fontSize: 12, width: 96, overflow: 'truncate' },
    },
    series: [
      {
        name: '作品数',
        type: 'bar',
        data: singers.map((singer) => singer.songCount),
        barMaxWidth: 14,
        itemStyle: { color: '#3b82f6', borderRadius: [0, 4, 4, 0] },
        label: {
          show: true,
          position: 'right',
          color: '#9ca3af',
          fontSize: 11,
          formatter: '{c} 首',
        },
      },
    ],
  }
})

/* ------------------------------ 内容概况 ------------------------------ */

const contentOverview = computed(() => {
  const data = overview.value
  return [
    {
      label: '歌曲上架率',
      value: data?.songCount ?? 0,
      total: data?.totalSongCount ?? 0,
      color: '#ec4141',
    },
    {
      label: '歌单公开率',
      value: data?.publicPlaylistCount ?? 0,
      total: data?.totalPlaylistCount ?? 0,
      color: '#3b82f6',
    },
    {
      label: '用户正常率',
      value: Math.max((data?.userCount ?? 0) - (data?.disabledUserCount ?? 0), 0),
      total: data?.userCount ?? 0,
      color: '#10b981',
    },
  ]
})

function percent(value: number, total: number): number {
  return total > 0 ? Math.round((value / total) * 100) : 0
}
</script>
