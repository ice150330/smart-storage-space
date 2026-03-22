import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as echarts from 'echarts'

import App from './App.vue'
import router from './router'
import './assets/styles/main.scss'
import './assets/styles/admin.scss'

const app = createApp(App)
const pinia = createPinia()

app.config.globalProperties.echarts = echarts

app.use(pinia)
app.use(router)
app.use(ElementPlus)

app.mount('#app')
