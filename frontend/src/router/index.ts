import { Storage } from "windingflow-ui/utils/Storage"
import { tologin } from "windingflow-ui/utils/common"
import { createRouter, createWebHistory } from "vue-router"
import routes from "./routes"
import store from "../store"
import Cookies from "js-cookie"

import NProgress from "nprogress"
import "nprogress/nprogress.css"
const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  NProgress.start()
  const whiteList = ["/login/callback", "/404", "/404app"] // 不需要重定向白名单
  if (whiteList.indexOf(to.path) != -1 || to.path.indexOf("login") > -1) {
    // 在免登录白名单，直接进入
    next()
  } else {
    const token = store.state.user.token
    if (!token) {
      // 保存当前要访问的路径，登录后可以跳转回来
      if (to.path !== "/login") {
        sessionStorage.setItem("prevPath", to.fullPath)
      }
      tologin()
    } else {
      next()
    }
  }
})
router.afterEach(() => {
  NProgress.done()
})
export default router
