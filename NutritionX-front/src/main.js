import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import './index.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import router from './router'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(ElementPlus, {
  locale: zhCn,
})
app.use(router)

// 确保DOM完全加载后再挂载应用
router.isReady().then(() => {
  app.mount('#app')
}).catch((error) => {
  console.error('Router ready error:', error)
})