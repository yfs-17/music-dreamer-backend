import { createApp } from 'vue'

import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import 'element-plus/dist/index.css'
import '@/assets/styles/index.css'

import App from './App.vue'
import router from './router'
import pinia from './store'

// 路由守卫：必须在 app.use(router) 之前完成注册
import './permission'

const app = createApp(App)

// 图标全量注册，模板里直接写 <el-icon><Search /></el-icon> 即可
// 若后续在意包体积，可改为按需引入
for (const [name, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(name, component)
}

// pinia 必须先于 router 安装：路由守卫里会用到 store
app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
