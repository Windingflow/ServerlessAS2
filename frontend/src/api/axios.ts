import axios, { AxiosRequestConfig, Method } from "axios"
import { Storage } from "../windingflow-ui/utils/Storage"
import { tologin } from "../windingflow-ui/utils/common"
import { showPermissionMsg } from "../windingflow-ui/api/error-message"
import i18n from "../windingflow-ui/utils/locales"
import { ElMessage } from "element-plus"
import Cookies from "js-cookie"
import store from "../store"
import router from "../router"

const { t } = i18n.global

// 处理401认证错误的公共函数
const handle401Error = (source: string) => {
  console.log(`🚨 401 Unauthorized detected from ${source}, redirecting to login...`)
  console.log("Current VITE_APP:", import.meta.env.VITE_APP)
  console.log("Current location:", window.location.href)
  console.log("Router available:", !!router)
  
  ElMessage({ type: "error", message: t("common.response.unauthorized"), grouping: true })
  
  // 清除本地存储的token和用户信息
  try {
    Storage.remove("token")
    Storage.remove("userInfo")
    store.commit("user/setToken", "")
    store.commit("user/setUser", {})
    console.log("✅ Cleared auth data from storage and store")
  } catch (clearError) {
    console.error("❌ Error clearing auth data:", clearError)
  }
  
  // 保存当前路径，登录后可以回到这里
  if (!window.location.pathname.includes("/login")) {
    sessionStorage.setItem("prevPath", window.location.pathname + window.location.search)
    console.log("💾 Saved current path:", window.location.pathname + window.location.search)
  }
  
  // 立即跳转到登录页
  console.log("🔄 Redirecting to login page...")
  window.location.href = "/login"
}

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
  baseURL: import.meta.env.VITE_SERVER_URL || import.meta.env.BASE_URL,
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
    const token = store.state.user.token
    console.log("🚀 Request interceptor - URL:", request.url, "Token:", token ? "Present" : "None") // 添加调试日志
    let headers: Record<string, string> = {}
    if (token) {
      headers.Authorization = "Bearer " + token
    }
    headers = {
      ...headers,
    }
    request.headers = headers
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
    // 在生产环境中，如果URL不是完整URL且有配置VITE_SERVER_URL，则拼接完整URL
    if (import.meta.env.PROD && import.meta.env.VITE_SERVER_URL) {
      if (request.url && !request.url.startsWith('http')) {
        const host = import.meta.env.VITE_SERVER_URL
        request.url = host + request.url
      }
    }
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
    const errorMessage = response?.data?.message || response?.data?.msg || ""
    const { message = true } = response.config as AxiosRequestConfig & { message?: boolean }
    
    // 检查HTTP状态码是否为401
    if (response.status === 401) {
      console.log("🎯 401 detected in main axios success interceptor")
      handle401Error("success response")
      return Promise.reject({ status: 401, message: "Unauthorized" })
    }
    
    // 检查业务错误码和认证相关的错误消息
    const authErrorKeywords = ["expired", "unauthorized", "invalid token", "token", "authentication"]
    const isAuthError = authErrorKeywords.some(keyword => 
      errorMessage.toLowerCase().includes(keyword)
    )
    
    if (errorCode !== "0000" && message) {
      ElMessage({ type: "error", message: errorMessage || t("common.response.failed"), grouping: true })
      
      // 如果是认证相关错误，清除token并跳转到登录页
      if (isAuthError) {
        console.log("Auth error detected in response message, redirecting to login...")
        Storage.remove("token")
        Storage.remove("userInfo")
        store.commit("user/setToken", "")
        store.commit("user/setUser", {})
        setTimeout(() => {
          tologin()
        }, 1000)
      }
      
      return Promise.reject({ ...response.data })
    }
    return response
  },
  (error) => {
    debugger
    const response = error.response
    console.log("Axios response error:", {
      status: response?.status,
      statusText: response?.statusText,
      data: response?.data,
      url: error.config?.url,
      message: error.message,
      code: error.code // 添加错误代码到日志
    }) // 添加详细的调试日志
    
    // 检查是否是网络错误，通常表示认证问题导致的CORS/网络失败
    if (error.code === 'ERR_NETWORK') {
      console.log("🎯 ERR_NETWORK detected - likely authentication issue, redirecting to login")
      handle401Error("network error")
    } else if (response && response.status === 401) {
      console.log("🎯 401 detected in main axios error interceptor")
      handle401Error("error response")
    } else if (response && response.status === 403) {
      showPermissionMsg(response)
    } else if (!error?.message?.includes("cancel")) {
      ElMessage({ type: "error", message: error?.message || t("common.response.failed"), grouping: true })
    }
    // eslint-disabe-next-line
    return Promise.reject((response && response.data) || { message: error.message })
  }
)

// 测试函数：验证拦截器是否工作
export const testInterceptors = () => {
  console.log("🧪 Testing axios interceptors...")
  // 这些属性在生产环境中可能不可用，使用try-catch包装
  try {
    console.log("Request interceptors count:", (instance.interceptors.request as any).handlers?.length || "Unknown")
    console.log("Response interceptors count:", (instance.interceptors.response as any).handlers?.length || "Unknown")
  } catch (e) {
    console.log("Interceptor handlers info not available")
  }
  
  // 测试401错误处理
  return instance.get("/test-401").catch(err => {
    console.log("Test 401 error caught:", err)
    return err
  })
}

// 测试ERR_NETWORK错误处理的函数
export const testNetworkError = () => {
  console.log("🧪 Testing ERR_NETWORK error handling...")
  const mockError = {
    code: 'ERR_NETWORK',
    message: 'Network Error',
    config: { url: '/test-network-error' },
    response: { status: 0 }
  }
  
  // 直接调用错误拦截器逻辑
  if (mockError.code === 'ERR_NETWORK') {
    console.log("🎯 ERR_NETWORK detected - likely authentication issue, redirecting to login")
    handle401Error("network error")
  }
}

// 在控制台暴露测试函数
if (typeof window !== 'undefined') {
  (window as any).testAxiosInterceptors = testInterceptors;
  (window as any).testNetworkError = testNetworkError;
  (window as any).axiosInstance = instance;
}

export default instance
