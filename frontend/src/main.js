import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { createPinia } from 'pinia'
import router from '@/router'
import App from './App.vue'
import '@/styles/index.scss'
import { permissionDirective, hasRoleDirective } from '@/directives/permission'

const app = createApp(App)
app.use(ElementPlus, { locale: zhCn })
app.use(createPinia())
app.use(router)
app.directive('permission', permissionDirective)
app.directive('hasRole', hasRoleDirective)
app.mount('#app')
