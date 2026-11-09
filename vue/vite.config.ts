import { fileURLToPath, URL } from 'node:url'

import vue from '@vitejs/plugin-vue'
import { defineConfig, loadEnv } from 'vite'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())

  const apiPrefix = env.VITE_API_PREFIX || '/api'
  const proxyTarget = env.VITE_PROXY_TARGET || 'http://127.0.0.1:9000'

  return {
    base: env.VITE_PUBLIC_PATH || '/',

    plugins: [vue()],

    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },

    server: {
      host: '0.0.0.0',
      port: Number(env.VITE_PORT) || 5173,
      // 启动后自动打开浏览器，避免"命令跑完了但不知道起没起来"
      open: true,
      proxy: {
        // 网关的路由断言本身就带 /api 前缀（Path=/api/auth/**），所以这里只做转发、不做 rewrite
        [apiPrefix]: {
          target: proxyTarget,
          changeOrigin: true,
        },
      },
    },

    build: {
      outDir: 'dist',
      assetsDir: 'assets',
      sourcemap: mode !== 'production',
      chunkSizeWarningLimit: 1500,
      rollupOptions: {
        output: {
          // 把体积大且很少变动的依赖单独拆包，利于浏览器长期缓存
          manualChunks: {
            vue: ['vue', 'vue-router', 'pinia'],
            elementPlus: ['element-plus', '@element-plus/icons-vue'],
          },
        },
      },
    },
  }
})
