import { createApp } from "vue"
import i18n from "./locales"
import App from "./App.vue"
import router from "./router"
import store from "./store"
import "element-plus/dist/index.css"
import "windingflow-ui/theme-chalk/src/index.scss"
import "windingflow-ui/theme-chalk/src/style/main.scss"
import ElementPlus from "element-plus"
import WindingflowUi from "windingflow-ui"
import "windingflow-ui/utils/common/number"
import zhCn from "element-plus/es/locale/lang/zh-cn"
import { Storage } from "windingflow-ui/utils/Storage"
const app = createApp(App)

app
  .use(ElementPlus, { locale: Storage.get("lang") == "zh" ? zhCn : undefined })
  .use(WindingflowUi)
  .use(i18n)
app.use(store).use(router).mount("#app")
