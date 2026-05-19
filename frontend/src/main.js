import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import '@xlui/xux-ui/dist/index.css'
import { XCard, XSearch, XWaterfall, XChat } from '@xlui/xux-ui'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(ElementPlus)
app.component('XCard', XCard)
app.component('XSearch', XSearch)
app.component('XWaterfall', XWaterfall)
app.component('XChat', XChat)
app.use(router)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.mount('#app')
