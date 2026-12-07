import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import App from './App.vue'
import router from './router'
import './styles/fonts.css'
import './styles/theme.css'
import './styles/dashboard-dark.css'
import './styles/light-theme.css'
import './store/theme'

const app = createApp(App)
app.use(router)
app.use(ElementPlus as never)
app.mount('#app')
