import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

// 1. Import Element Plus và CSS của nó
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/styles/variables.css'
import './assets/styles/ui-utilities.css'
import vue3GoogleLogin from 'vue3-google-login' // <--- Import này

// 2. Import tất cả Icon
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

app.use(createPinia())
app.use(router)

// 3. Kích hoạt Element Plus
app.use(ElementPlus)

app.use(vue3GoogleLogin, {
  clientId: '588311571316-vp04f6hlr3eeh4qqpp6tj588ca2n22r2.apps.googleusercontent.com' 
  // Tốt nhất nên để trong import.meta.env.VITE_GOOGLE_CLIENT_ID
})

// 4. Đăng ký toàn bộ Icon (để dùng được thẻ <el-icon> khắp nơi)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')