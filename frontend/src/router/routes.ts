import { RouteRecordRaw } from "vue-router"
import modules from "./modules"
const excludes = (import.meta.env.VITE_ROUTE_EXCLUDE && import.meta.env.VITE_ROUTE_EXCLUDE.split(",")) || []
const routes: Array<RouteRecordRaw> = [
  {
    path: "/login/callback",
    name: "loginCallback",
    meta: { title: "Login" },
    component: () => import("@/views/public/login/LoginCallback.vue"),
  },
  {
    path: "/login",
    name: "Login",
    meta: { title: "LoginView" },
    component: () => import("@/views/public/login/IndexView.vue"),
  },
  {
    path: "/signUp",
    name: "SignUp",
    meta: { title: "SignUpView" },
    component: () => import("@/views/public/signUp/IndexView.vue"),
  },
  {
    path: "/forgetPassword",
    name: "ForgetPassword",
    meta: { title: "ForgetPasswordView" },
    component: () => import("@/views/public/forgetPassword/IndexView.vue"),
  },
  {
    path: "/verification",
    name: "Verification",
    meta: { title: "Verification" },
    component: () => import("@/views/public/verification/IndexView.vue"),
  },
  {
    path: "/",
    name: "Dashboard",
    meta: { title: "Home" },
    component: () => import("@/views/layout/BasicLayout.vue"),
    redirect: "/edigateway/as2Instance",
    children: [...modules.filter((a) => !excludes.includes(a.name)), { path: "/404app", component: () => import("@/views/public/404App.vue") }, { path: "/:pathMatch(.*)", component: () => import("@/views/public/404Page.vue") }],
  },
]
export default routes
