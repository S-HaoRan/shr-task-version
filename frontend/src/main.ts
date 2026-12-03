import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import './styles/index.css'

const app = createApp(App)

// 性能优化：不再 import * 全量注册 Element Plus 图标，
// 避免把 1200+ 图标组件打入首屏 chunk、破坏 Tree-Shaking。
// 各视图按需 `import { Search, Refresh, ... } from '@element-plus/icons-vue'` 即可。
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
