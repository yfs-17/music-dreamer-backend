<template>
  <div
    class="group/cover relative overflow-hidden bg-gray-100"
    :class="[SIZE_CLASS[size], ROUNDED_CLASS[rounded], size === 'cover' ? '' : 'shrink-0']"
  >
    <img
      v-if="!showPlaceholder"
      :src="src"
      :alt="alt"
      class="h-full w-full object-cover"
      @error="failed = true"
    />

    <div v-else class="flex h-full w-full items-center justify-center">
      <el-icon :size="ICON_SIZE[size]" class="text-gray-300">
        <component :is="icon" />
      </el-icon>
    </div>

    <!--
      悬停播放按钮。没有封面图时也显示 —— 目前库里还没有任何图片，
      按"有图才显示"处理的话，这个交互在模板里根本看不到。
    -->
    <div
      v-if="playable"
      class="absolute inset-0 hidden items-center justify-center bg-black/30 group-hover/cover:flex"
      @click.stop="emit('play')"
    >
      <el-icon :size="PLAY_ICON_SIZE[size]" color="#ffffff"><VideoPlay /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

type CoverSize = 'xs' | 'sm' | 'md' | 'lg' | 'cover'
type CoverRounded = 'md' | 'lg' | 'xl' | 'full'

const props = withDefaults(
  defineProps<{
    src?: string
    alt?: string
    /** 尺寸预设。宽高一律由这个 prop 决定，不要在外层用 class 覆盖 */
    size?: CoverSize
    rounded?: CoverRounded
    /** 占位图标，值为 @element-plus/icons-vue 的组件名（已全局注册） */
    icon?: string
    /** 悬停显示播放按钮 */
    playable?: boolean
  }>(),
  {
    src: '',
    alt: '',
    size: 'md',
    rounded: 'lg',
    icon: 'Headset',
    playable: false,
  },
)

const emit = defineEmits<{ play: [] }>()

const failed = ref(false)

/**
 * 换 src 时必须复位。否则同一实例上第一张图加载失败后，
 * 后面所有图都会继续显示占位 —— 列表复用场景下这是必然出现的。
 */
watch(
  () => props.src,
  () => {
    failed.value = false
  },
)

const showPlaceholder = computed(() => !props.src || failed.value)

const SIZE_CLASS: Record<CoverSize, string> = {
  xs: 'h-10 w-10',
  sm: 'h-12 w-12',
  md: 'h-16 w-16',
  lg: 'h-20 w-20',
  cover: 'aspect-square w-full',
}

const ROUNDED_CLASS: Record<CoverRounded, string> = {
  md: 'rounded-md',
  lg: 'rounded-lg',
  xl: 'rounded-xl',
  full: 'rounded-full',
}

const ICON_SIZE: Record<CoverSize, number> = {
  xs: 18,
  sm: 20,
  md: 26,
  lg: 30,
  cover: 44,
}

const PLAY_ICON_SIZE: Record<CoverSize, number> = {
  xs: 18,
  sm: 20,
  md: 28,
  lg: 32,
  cover: 52,
}
</script>
