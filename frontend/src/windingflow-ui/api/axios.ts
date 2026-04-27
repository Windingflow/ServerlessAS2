import axios, { AxiosRequestConfig, Method } from "axios"
import { Storage } from "../utils/Storage"
import { tologin, getAuthUrl } from "../utils/common"
import { showPermissionMsg } from "./error-message"
import i18n from "~/utils/locales"
import { ElMessage } from "element-plus"
import Cookies from "js-cookie"
import store from "@/store"

const { t } = i18n.global
// 定义接口
interface PendingType {
  url?: string
  method?: Method
  params: any
  data: any
  cancel: (s: string) => void
}
export interface ResType<T> {
  status: number
  message?: string
  result: T
}
// 取消重复请求
const pending: Array<PendingType> = []
const CancelToken = axios.CancelToken
// axios 实例
const instance = axios.create({
  baseURL: import.meta.env.BASE_URL,
  timeout: 60000,
  responseType: "json",
})
instance.defaults.headers.post["Content-Type"] = "application/json"
instance.defaults.headers.put["Content-Type"] = "application/json"

export function getQueryString(url: string, key: string) {
  const reg = new RegExp("(^|&)" + key + "=([^&]*)(&|$)", "i")
  const r = url.match(reg)
  if (r != null) {
    return decodeURI(r[2])
  }
  return ""
}

// 移除重复请求
const removePending = (config: AxiosRequestConfig) => {
  for (const key in pending) {
    const item: number = +key
    const list: PendingType = pending[key]
    // 当前请求在数组中存在时执行函数体
    if (list.url === config.url && list.method === config.method && JSON.stringify(list.params) === JSON.stringify(config.params) && JSON.stringify(list.data) === JSON.stringify(config.data)) {
      // 执行取消操作
      list.cancel("cancel " + config.url)
      // 从数组中移除记录
      pending.splice(item, 1)
    }
  }
}

// 添加请求拦截器
instance.interceptors.request.use(
  (request: AxiosRequestConfig & { message?: boolean }) => {
    if (!/^\/api|\/client|\/supplier|\/home/.test(request.url || "")) {
      request.url = "/api" + request.url
    }
    const token = store.state.user.token //Storage.get("token")
    let appId = getQueryString(window.location.href.split("?").pop() || "", "appId")
    if (["admin", "home"].includes(import.meta.env.VITE_APP)) {
      appId = import.meta.env.VITE_CLIENT_ID
    }
    const uid = Cookies.get("uid")
    if (import.meta.env.PROD) {
      // 判断token解析出来的结果与cookie是否一致
      try {
        const jwtClaimsJson = decodeURIComponent(atob(token.split(".")[1]))
        const jwtClaims = JSON.parse(jwtClaimsJson)
        const userId = jwtClaims.userId

        if (["admin", "home", "purchase", "warehouse"].includes(import.meta.env.VITE_APP) && (!uid || userId !== uid)) {
          ElMessage({ type: "error", message: t("common.response.userChanged"), grouping: true })
          tologin(appId)
        }
      } catch (e) {}
    }
    if (token) {
      request.headers = {
        Authorization: "Bearer " + token,
      }
    }
    if (request.method?.toLocaleLowerCase() !== "get") {
      removePending(request)
      request.cancelToken = new CancelToken((c) => {
        pending.push({
          url: request.url,
          method: request.method as Method,
          params: request.params,
          data: request.data,
          cancel: c,
        })
      })
    }
    let host = import.meta.env.VITE_SERVER_URL || ""
    if (["/api/apps", "/api/users/", "/api/signs", "/home/api"].some((item) => request.url && request.url?.indexOf(item) > -1)) {
      host = getAuthUrl()
    }
    request.url = host + request.url
    return request
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 添加响应拦截器
instance.interceptors.response.use(
  (response) => {
    removePending(response.config)
    const errorCode = response?.data?.code
    const { message = true } = response.config as AxiosRequestConfig & { message?: boolean }
    if (errorCode !== 1 && message) {
      ElMessage({ type: "error", message: response.data?.message || response?.data?.msg || t("common.response.failed"), grouping: true })
      return Promise.reject({ ...response.data })
    }
    return response
  },
  (error) => {
    const response = error.response
    if (response && response.status === 401) {
      ElMessage({ type: "error", message: t("common.response.unauthorized"), grouping: true })
      const supplierId = getQueryString(window.location.href.split("?").pop() || "", "supplierId")
      let appId = getQueryString(window.location.href.split("?").pop() || "", "appId")
      if (["admin", "home"].includes(import.meta.env.VITE_APP)) {
        appId = import.meta.env.VITE_CLIENT_ID
      }
      appId && sessionStorage.setItem("appId", appId)
      tologin(appId || undefined, supplierId)
    } else if (response && response.status === 403) {
      showPermissionMsg(response)
    } else if (!error?.message?.includes("cancel")) {
      ElMessage({ type: "error", message: error?.message || t("common.response.failed"), grouping: true })
    }
    // eslint-disabe-next-line
    return Promise.reject((response && response.data) || { message: error.message })
  }
)

export default instance
